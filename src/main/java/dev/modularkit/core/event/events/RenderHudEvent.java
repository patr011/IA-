package dev.modularkit.core.event.events;

import dev.modularkit.core.event.Event;

import net.minecraft.client.gui.DrawContext;

/**
 * Dibujado del HUD (espacio de pantalla 2D).
 *
 * <p>Lo emite {@code RenderManager} desde el callback de HUD de Fabric API, de
 * modo que no hace falta un mixin sobre {@code InGameHud}.
 */
public final class RenderHudEvent extends Event {

    private final DrawContext context;
    private final float tickDelta;

    public RenderHudEvent(DrawContext context, float tickDelta) {
        this.context = context;
        this.tickDelta = tickDelta;
    }

    /** Contexto de dibujado del frame actual. */
    public DrawContext getContext() {
        return context;
    }

    /** Progreso parcial [0,1] dentro del tick actual, para interpolar. */
    public float getTickDelta() {
        return tickDelta;
    }
}
