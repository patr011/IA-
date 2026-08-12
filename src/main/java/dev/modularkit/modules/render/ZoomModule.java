package dev.modularkit.modules.render;

import dev.modularkit.core.event.Subscribe;
import dev.modularkit.core.event.events.TickEvent;
import dev.modularkit.core.module.Category;
import dev.modularkit.core.module.Module;
import dev.modularkit.core.setting.BooleanSetting;
import dev.modularkit.core.setting.DoubleSetting;

/**
 * Zoom optico: divide el campo de vision por un factor configurable.
 *
 * <p>Con la transicion suave activada el factor se interpola a lo largo de
 * varios ticks en lugar de saltar de golpe. La interpolacion solo se aplica al
 * entrar: al desactivar el modulo, el mixin deja de intervenir en el mismo frame
 * y la vista vuelve de inmediato.
 */
public final class ZoomModule extends Module {

    private final DoubleSetting factor = register(new DoubleSetting(
            "Factor",
            "Cuanto se amplia la imagen",
            4.0, 1.5, 20.0, 0.5));

    private final BooleanSetting smooth = register(new BooleanSetting(
            "Transicion suave",
            "Interpola el zoom en lugar de aplicarlo de golpe",
            true));

    private final DoubleSetting speed = register(new DoubleSetting(
            "Velocidad",
            "Rapidez de la transicion",
            0.4, 0.05, 1.0, 0.05));

    /** Factor efectivo del frame actual; converge hacia {@link #factor}. */
    private float currentFactor = 1.0f;

    public ZoomModule() {
        super("Zoom", "Amplia la vista sin mover la camara", Category.RENDER);

        // Si el usuario apaga la transicion a mitad de un zoom, saltamos ya al
        // valor final para que el cambio se note al instante.
        smooth.onChange(value -> {
            if (!value) currentFactor = factor.getValue().floatValue();
        });
    }

    @Override
    protected void onEnable() {
        if (!smooth.getValue()) currentFactor = factor.getValue().floatValue();
    }

    @Override
    protected void onDisable() {
        currentFactor = 1.0f;
    }

    @Subscribe
    public void onTick(TickEvent.Pre event) {
        float target = factor.getValue().floatValue();

        if (!smooth.getValue()) {
            currentFactor = target;
            return;
        }

        float delta = target - currentFactor;
        if (Math.abs(delta) < 0.01f) {
            currentFactor = target;
        } else {
            currentFactor += delta * speed.getValue().floatValue();
        }
    }

    /** Factor que aplica {@code GameRendererMixin} sobre el FOV. */
    public float getCurrentFactor() {
        return currentFactor;
    }
}
