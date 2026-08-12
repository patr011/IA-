package dev.modularkit.mixins;

import dev.modularkit.ModularKit;
import dev.modularkit.core.event.events.MouseButtonEvent;

import net.minecraft.client.Mouse;
import net.minecraft.client.MinecraftClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Equivalente de {@link KeyboardMixin} para los botones del raton.
 */
@Mixin(Mouse.class)
public abstract class MouseMixin {

    @Inject(method = "onMouseButton", at = @At("HEAD"), cancellable = true)
    private void modularkit$onMouseButton(long window, int button, int action,
                                          int modifiers, CallbackInfo ci) {
        if (!ModularKit.isInitialized()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getWindow() == null || window != client.getWindow().getHandle()) return;

        MouseButtonEvent event = ModularKit.getEventBus()
                .post(new MouseButtonEvent(button, action, modifiers));

        if (event.isCancelled()) ci.cancel();
    }
}
