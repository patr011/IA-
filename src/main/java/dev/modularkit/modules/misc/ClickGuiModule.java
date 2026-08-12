package dev.modularkit.modules.misc;

import dev.modularkit.core.module.Category;
import dev.modularkit.core.module.Module;
import dev.modularkit.gui.ClickGuiScreen;

import org.lwjgl.glfw.GLFW;

/**
 * Abre la interfaz de configuracion.
 *
 * <p>Es un modulo "de accion": se apaga solo justo despues de abrir la pantalla,
 * de modo que su tecla funciona como un pulsador y no como un interruptor.
 */
public final class ClickGuiModule extends Module {

    public ClickGuiModule() {
        super("ClickGUI", "Abre el panel de configuracion", Category.MISC,
                0, GLFW.GLFW_KEY_RIGHT_SHIFT);
    }

    @Override
    protected void onEnable() {
        if (mc != null) mc.setScreen(new ClickGuiScreen());

        // Volvemos a estado apagado: el modulo no representa nada persistente.
        setEnabled(false);
    }
}
