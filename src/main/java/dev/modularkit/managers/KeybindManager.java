package dev.modularkit.managers;

import dev.modularkit.ModularKit;
import dev.modularkit.core.event.Subscribe;
import dev.modularkit.core.event.events.KeyEvent;
import dev.modularkit.core.module.Module;
import dev.modularkit.core.setting.KeybindSetting;

import net.minecraft.client.MinecraftClient;

import org.lwjgl.glfw.GLFW;

/**
 * Traduce pulsaciones de tecla en acciones sobre modulos.
 *
 * <p>Escucha {@link KeyEvent} con prioridad alta para poder consumir la tecla
 * antes que el resto del mod cuando la GUI esta esperando una reasignacion.
 *
 * <p>Regla importante: los modulos solo se conmutan si no hay ninguna pantalla
 * abierta. De lo contrario escribir en un chat o en un cartel activaria modulos
 * sin querer.
 */
public final class KeybindManager {

    private final MinecraftClient mc = MinecraftClient.getInstance();

    /** Ajuste que la GUI ha puesto a la escucha de una tecla nueva, si lo hay. */
    private KeybindSetting pendingBind;

    public KeybindManager() {
        ModularKit.getEventBus().register(this);
    }

    /**
     * Pone un keybind a la escucha: la siguiente tecla pulsada se le asigna.
     * La invoca el componente de tecla de la ClickGUI.
     */
    public void startListening(KeybindSetting setting) {
        if (pendingBind != null) pendingBind.setListening(false);

        pendingBind = setting;
        setting.setListening(true);
    }

    public void cancelListening() {
        if (pendingBind == null) return;

        pendingBind.setListening(false);
        pendingBind = null;
    }

    public boolean isListening() {
        return pendingBind != null;
    }

    @Subscribe(priority = 1000)
    public void onKey(KeyEvent event) {
        if (!event.isPress()) return;

        if (pendingBind != null) {
            handleRebind(event);
            return;
        }

        // Con una pantalla abierta la tecla pertenece a esa pantalla.
        if (mc.currentScreen != null) return;

        for (Module module : ModularKit.getModuleManager().getModules()) {
            KeybindSetting keybind = module.getKeybind();
            if (keybind.isBound() && keybind.getValue() == event.getKey()) {
                module.toggle();
            }
        }
    }

    private void handleRebind(KeyEvent event) {
        int key = event.getKey();

        if (key == GLFW.GLFW_KEY_ESCAPE) {
            // Escape cancela sin tocar la asignacion previa.
            cancelListening();
        } else if (key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE) {
            pendingBind.setValue(GLFW.GLFW_KEY_UNKNOWN);
            cancelListening();
        } else {
            pendingBind.setValue(key);
            cancelListening();
        }

        // La tecla se consume: no debe llegar ni al juego ni a la pantalla.
        event.cancel();
    }
}
