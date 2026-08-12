package dev.modularkit.core.event.events;

import dev.modularkit.core.event.Event;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;

/**
 * Dibujado en el espacio del mundo (3D).
 *
 * <p>Lo emite {@code RenderManager} desde {@code WorldRenderEvents.LAST}, la API
 * publica de Fabric para render de mundo. Usarla en lugar de un mixin propio
 * sobre {@code WorldRenderer} evita romper el mod en cada version del juego.
 */
public final class RenderWorldEvent extends Event {

    private final WorldRenderContext context;

    public RenderWorldEvent(WorldRenderContext context) {
        this.context = context;
    }

    /**
     * Contexto de Fabric: expone la {@code MatrixStack}, la camara, el
     * {@code VertexConsumerProvider} y el frustum del frame actual.
     */
    public WorldRenderContext getContext() {
        return context;
    }
}
