package dev.modularkit.mixins;

import dev.modularkit.ModularKit;
import dev.modularkit.modules.render.FullbrightModule;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Permite que el modulo Fullbright supere el limite de gamma de las opciones.
 *
 * <p>El juego acota el brillo a 1.0 al asignarlo, asi que en lugar de escribir
 * la opcion interceptamos su lectura: cuando quien pregunta es exactamente la
 * opcion de gamma y Fullbright esta activo, devolvemos el valor del modulo. El
 * ajuste del usuario en el menu de video no se toca, de modo que al desactivar
 * el modulo el brillo original vuelve solo.
 *
 * <p>VERIFICAR EN 26.2: el mixin depende de que {@code SimpleOption#getValue}
 * conserve ese nombre.
 */
@Mixin(SimpleOption.class)
public abstract class SimpleOptionMixin {

    @Inject(method = "getValue", at = @At("HEAD"), cancellable = true)
    private void modularkit$overrideGamma(CallbackInfoReturnable<Object> cir) {
        if (!ModularKit.isInitialized()) return;

        FullbrightModule fullbright =
                ModularKit.getModuleManager().get(FullbrightModule.class);
        if (fullbright == null || !fullbright.isEnabled()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options == null) return;

        // Identidad, no equals: solo la instancia concreta de gamma nos interesa.
        if ((Object) this != client.options.getGamma()) return;

        cir.setReturnValue(fullbright.getTargetGamma());
    }
}
