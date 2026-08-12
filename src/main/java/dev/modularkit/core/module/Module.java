package dev.modularkit.core.module;

import java.util.ArrayList;
import java.util.List;

import dev.modularkit.ModularKit;
import dev.modularkit.core.setting.KeybindSetting;
import dev.modularkit.core.setting.Setting;

import net.minecraft.client.MinecraftClient;

import org.lwjgl.glfw.GLFW;

/**
 * Unidad funcional del mod.
 *
 * <p>Ciclo de vida: un modulo empieza desactivado. Al activarse se registra
 * automaticamente en el {@link dev.modularkit.core.event.EventBus}, de modo que
 * sus metodos {@code @Subscribe} solo reciben eventos mientras esta activo; al
 * desactivarse se desregistra. Eso evita que cada listener tenga que comprobar
 * {@code isEnabled()} en su primera linea.
 *
 * <p>Para crear un modulo nuevo basta con heredar de esta clase, declarar los
 * ajustes con {@link #register(Setting)} y registrarlo en
 * {@link ModuleManager#registerDefaults()}.
 */
public abstract class Module {

    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    private final String name;
    private final String description;
    private final Category category;

    /**
     * Orden de ejecucion dentro del tick: a mayor prioridad, antes se ejecuta.
     * Solo afecta al despacho que hace {@link ModuleManager}; los listeners del
     * bus usan la prioridad de su propia anotacion {@code @Subscribe}.
     */
    private final int priority;

    private final List<Setting<?>> settings = new ArrayList<>();

    private final KeybindSetting keybind;

    private boolean enabled;

    /** Si es false el modulo no aparece en la ClickGUI (modulos internos). */
    private boolean visible = true;

    protected Module(String name, String description, Category category) {
        this(name, description, category, 0, GLFW.GLFW_KEY_UNKNOWN);
    }

    protected Module(String name, String description, Category category, int priority) {
        this(name, description, category, priority, GLFW.GLFW_KEY_UNKNOWN);
    }

    /**
     * @param priority   orden de tick; a mayor valor, antes se ejecuta
     * @param defaultKey tecla GLFW asignada de fabrica, o
     *                   {@link GLFW#GLFW_KEY_UNKNOWN} para dejarla libre
     */
    protected Module(String name, String description, Category category,
                     int priority, int defaultKey) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.keybind = new KeybindSetting("Tecla",
                "Tecla que activa o desactiva el modulo", defaultKey);

        register(keybind);
    }

    // ------------------------------------------------------------------
    // Ciclo de vida
    // ------------------------------------------------------------------

    /** Se invoca al activar el modulo, despues de registrarlo en el bus. */
    protected void onEnable() {
    }

    /** Se invoca al desactivar el modulo, antes de sacarlo del bus. */
    protected void onDisable() {
    }

    /**
     * Logica de tick del modulo, despachada por {@link ModuleManager} en orden
     * de prioridad. Solo se llama mientras el modulo esta activo y hay mundo y
     * jugador cargados.
     */
    public void onTick() {
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean value) {
        if (this.enabled == value) return;

        this.enabled = value;

        if (value) {
            ModularKit.getEventBus().register(this);
            onEnable();
        } else {
            onDisable();
            ModularKit.getEventBus().unregister(this);
        }
    }

    /**
     * Aplica un estado sin disparar los callbacks de activacion. Lo usa
     * {@code ConfigManager} al cargar, para que un modulo restaurado como activo
     * pase por {@link #onEnable()} una unica vez y en el momento adecuado.
     */
    public void setEnabledSilently(boolean value) {
        this.enabled = value;
    }

    // ------------------------------------------------------------------
    // Ajustes
    // ------------------------------------------------------------------

    /** Declara un ajuste del modulo. Devuelve el mismo ajuste, encadenable. */
    protected <T, S extends Setting<T>> S register(S setting) {
        settings.add(setting);
        return setting;
    }

    public List<Setting<?>> getSettings() {
        return settings;
    }

    /** Busca un ajuste por nombre; devuelve null si no existe. */
    public Setting<?> getSetting(String settingName) {
        for (Setting<?> setting : settings) {
            if (setting.getName().equalsIgnoreCase(settingName)) return setting;
        }
        return null;
    }

    // ------------------------------------------------------------------
    // Accesores
    // ------------------------------------------------------------------

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public int getPriority() {
        return priority;
    }

    public KeybindSetting getKeybind() {
        return keybind;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isVisible() {
        return visible;
    }

    protected void setVisible(boolean visible) {
        this.visible = visible;
    }

    /** True si hay mundo y jugador cargados; atajo para los listeners. */
    protected boolean inGame() {
        return mc.player != null && mc.world != null;
    }
}
