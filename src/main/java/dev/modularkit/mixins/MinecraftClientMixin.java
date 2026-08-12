package dev.modularkit.mixins;

import dev.modularkit.ModularKit;
import dev.modularkit.core.event.events.TickEvent;

import net.minecraft.client.MinecraftClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Emite los eventos de tick del cliente.
 *
 * <p>Es el latido del mod: {@code TickEvent.Pre} en HEAD para la logica que debe
 * correr antes que el juego, y {@code TickEvent.Post} en TAIL para la que
 * necesita ver el estado ya actualizado.
 */
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void modularkit$onTickPre(CallbackInfo ci) {
        if (!ModularKit.isInitialized()) return;

        TickEvent.Pre.INSTANCE.reset();
        ModularKit.getEventBus().post(TickEvent.Pre.INSTANCE);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void modularkit$onTickPost(CallbackInfo ci) {
        if (!ModularKit.isInitialized()) return;

        TickEvent.Post.INSTANCE.reset();
        ModularKit.getEventBus().post(TickEvent.Post.INSTANCE);
    }
}
