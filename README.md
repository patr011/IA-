# ModularKit

Base modular para un mod de cliente de Minecraft con Fabric: sistema de módulos
activables por tecla, ajustes tipados y persistentes en JSON, event bus propio y
una GUI de paneles arrastrables para configurarlo todo en tiempo real.

El objetivo del repositorio es la **infraestructura**: añadir un módulo nuevo
debe costar una clase y una línea de registro.

---

## Estructura

```
src/main/java/dev/modularkit/
├── ModularKit.java              Fachada estática: bus + managers, orden de arranque
├── ModularKitClient.java        Entrypoint ClientModInitializer
│
├── core/
│   ├── event/                   Event, EventBus, @Subscribe
│   │   └── events/              TickEvent, KeyEvent, MouseButtonEvent, RenderHudEvent, RenderWorldEvent
│   ├── module/                  Module, Category, ModuleManager
│   └── setting/                 Setting<T> + Boolean/Double/Int/Enum/Color/Keybind
│
├── config/ConfigManager.java    Perfiles JSON con escritura atómica
├── managers/                    KeybindManager, RenderManager
│
├── gui/
│   ├── ClickGuiScreen.java      Pantalla, orden de paneles, guardado al cerrar
│   ├── Panel.java               Panel arrastrable por categoría
│   ├── ModuleButton.java        Fila de módulo + despliegue de ajustes
│   ├── Theme.java               Paleta y métricas centralizadas
│   └── component/               Un componente por tipo de Setting
│
├── mixins/                      Tick, input de teclado y ratón, FOV, gamma
├── modules/                     Módulos de ejemplo (render, hud, misc)
└── utils/Color.java             Color RGBA/HSB sin dependencia de AWT
```

---

## Cómo funciona

**Event bus.** `EventBus` escanea por reflexión los métodos anotados con
`@Subscribe` y cachea el resultado por clase, así que registrar y desregistrar
módulos en caliente no cuesta nada. Los eventos cancelables permiten que un
módulo consuma una tecla antes de que el juego la vea.

**Módulos.** Un módulo se registra en el bus **al activarse** y se desregistra al
desactivarse, de modo que sus listeners solo corren mientras está activo — no
hace falta comprobar `isEnabled()` en cada listener. El tick se despacha aparte,
desde `ModuleManager`, respetando la prioridad declarada por cada módulo.

**Ajustes.** Cada `Setting<T>` sabe serializarse a JSON, así que `ConfigManager`
no conoce los tipos concretos y la GUI elige el componente visual según la
subclase. La carga es tolerante: un ajuste nuevo conserva su valor por defecto y
uno eliminado se ignora, así que actualizar el mod nunca invalida la config del
usuario. Los perfiles se escriben de forma atómica (`.tmp` + `move`).

**GUI.** Los componentes no calculan su posición: el panel se la asigna cada
frame con `setBounds` y los manejadores de ratón usan esos mismos límites. El
layout queda en un solo sitio.

### Controles

| Acción | Resultado |
|---|---|
| `Shift derecho` | Abre el panel de configuración |
| Clic izquierdo en un módulo | Activa / desactiva |
| Clic derecho en un módulo | Despliega sus ajustes |
| Arrastrar la cabecera | Mueve el panel |
| Clic derecho en la cabecera | Pliega el panel |
| Clic en el keybind → tecla | Reasigna (`Esc` cancela, `Supr` desasigna) |

El atajo del juego (`Opciones → Controles → ModularKit`) va **sin asignar** por
defecto para no chocar con la tecla propia del módulo ClickGUI.

---

## Añadir un módulo

```java
public final class MiModulo extends Module {

    private final BooleanSetting opcion = register(new BooleanSetting(
            "Opcion", "Descripcion que ve el usuario", true));

    public MiModulo() {
        super("Mi modulo", "Que hace", Category.RENDER);
    }

    @Override
    public void onTick() {
        if (!inGame()) return;
        // ...
    }

    @Subscribe
    public void onRenderHud(RenderHudEvent event) {
        // solo se recibe mientras el modulo esta activo
    }
}
```

Y una línea en `ModuleManager#registerDefaults()`:

```java
add(new MiModulo());
```

El keybind, la persistencia y la fila en la GUI salen solos. Para un tipo de
ajuste nuevo, basta con crear su `Setting` y su `Component` y añadir el `case`
en `ModuleButton#createComponent`.

---

## Compilar

```bash
gradle wrapper          # solo la primera vez, el repo no incluye el wrapper
./gradlew build         # el jar queda en build/libs/
./gradlew runClient     # cliente de desarrollo
```

Java 21.

---

## Antes del primer build: verificar versiones

**Las versiones de `gradle.properties` son placeholders.** Sustitúyelas por las
que indique <https://fabricmc.net/develop> para tu versión objetivo; `yarn_mappings`
debe corresponder exactamente a `minecraft_version` o los mixins no resolverán.

No he podido verificar las mappings de Yarn para 26.2, así que estos puntos
están marcados con un comentario `VERIFICAR EN 26.2` en el propio código. Si el
build falla, casi con seguridad es en uno de ellos:

| Punto | Fichero | Riesgo |
|---|---|---|
| `GameRenderer#getFov` | `mixins/GameRendererMixin.java` | **Alto** — nombre, descriptor y tipo de retorno han cambiado varias veces, y puede estar sobrecargado |
| `RenderTickCounter#getTickProgress` | `managers/RenderManager.java` | Medio — se llamó `getTickDelta` antes |
| Categoría de `KeyBinding` | `ModularKitClient.java` | Medio — pasó de `String` a `KeyBinding.Category` |
| `SimpleOption#getValue` | `mixins/SimpleOptionMixin.java` | Bajo |
| `HudRenderCallback` | `managers/RenderManager.java` | Bajo — sustituido por `HudLayerRegistrationCallback` en versiones recientes |
| `MinecraftClient#getCurrentFps` | `modules/hud/HudInfoModule.java` | Bajo |

Los mixins de tick, teclado y ratón (`MinecraftClientMixin`, `KeyboardMixin`,
`MouseMixin`) apuntan a firmas estables y no deberían dar problemas.

El render de mundo y de HUD usa la API pública de Fabric en lugar de mixins
propios sobre `WorldRenderer` e `InGameHud`, precisamente para no depender de
targets que cambian en cada versión.
