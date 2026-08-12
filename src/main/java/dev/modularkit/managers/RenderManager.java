package dev.modularkit.managers;

import dev.modularkit.ModularKit;
import dev.modularkit.core.event.events.RenderHudEvent;
import dev.modularkit.core.event.events.RenderWorldEvent;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

/**
 * Puente entre los callbacks de render de Fabric API y el bus de eventos propio.
 *
 * <p>Se usan las APIs publicas de Fabric en vez de mixins sobre
 * {@code InGameHud} y {@code WorldRenderer} porque son mucho mas estables entre
 * versiones del juego; los mixins de este mod quedan reservados para lo que la
 * API no cubre (tick, input y FOV).
 */
public final class RenderManager {

    public void initialize() {
        HudRenderCallback.EVENT.register((context, tickCounter) ->
                ModularKit.getEventBus().post(
                        new RenderHudEvent(context, resolveTickProgress(tickCounter))));

        WorldRenderEvents.LAST.register(context ->
                ModularKit.getEventBus().post(new RenderWorldEvent(context)));
    }

    /**
     * Extrae el progreso parcial del tick del contador de render.
     *
     * <p>VERIFICAR EN 26.2: el nombre de este metodo ha cambiado varias veces
     * ({@code getTickDelta} -> {@code getTickProgress}). Es la unica linea del
     * mod que depende de el; si el build falla aqui, corrige solo esta llamada.
     *
     * @param tickCounter contador de render del frame actual
     */
    private float resolveTickProgress(net.minecraft.client.render.RenderTickCounter tickCounter) {
        return tickCounter.getTickProgress(false);
    }
}
