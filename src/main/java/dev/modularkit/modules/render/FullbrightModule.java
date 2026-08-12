package dev.modularkit.modules.render;

import dev.modularkit.core.module.Category;
import dev.modularkit.core.module.Module;
import dev.modularkit.core.setting.DoubleSetting;

/**
 * Iluminacion completa: eleva el gamma del cliente por encima del maximo que
 * permite el menu de video.
 *
 * <p>El modulo no escribe la opcion del juego; solo expone el valor deseado y
 * {@code SimpleOptionMixin} lo devuelve cuando el motor lee el gamma. Asi la
 * preferencia real del usuario queda intacta y se restaura sola al desactivar.
 */
public final class FullbrightModule extends Module {

    private final DoubleSetting intensity = register(new DoubleSetting(
            "Intensidad",
            "Nivel de brillo aplicado. 1.0 equivale al maximo del menu de video",
            15.0, 1.0, 20.0, 0.5));

    public FullbrightModule() {
        super("Fullbright", "Iluminacion completa del mundo", Category.RENDER);
    }

    /** Valor de gamma que {@code SimpleOptionMixin} debe devolver. */
    public Double getTargetGamma() {
        return intensity.getValue();
    }
}
