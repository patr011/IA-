package dev.modularkit.mixins;

import dev.modularkit.ModularKit;
import dev.modularkit.core.event.events.KeyEvent;

import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Captura las pulsaciones de tecla en bruto, antes de que el cliente decida que
 * hacer con ellas.
 *
 * <p>Inyectar aqui (y no en un callback de Fabric) es lo que permite que un
 * modulo o la ClickGUI consuman una tecla: si el listener cancela el evento,
 * cancelamos tambien la llamada vanilla.
 */
@Mixin(Keyboard.class)
public abstract class KeyboardMixin {

    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    private void modularkit$onKey(long window, int key, int scanCode, int action,
                                  int modifiers, CallbackInfo ci) {
        if (!ModularKit.isInitialized()) return;

        // Solo nos interesan los eventos de la ventana principal del juego.
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getWindow() == null || window != client.getWindow().getHandle()) return;

        KeyEvent event = ModularKit.getEventBus()
                .post(new KeyEvent(key, scanCode, action, modifiers));

        if (event.isCancelled()) ci.cancel();
    }
}
