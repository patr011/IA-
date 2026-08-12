package dev.modularkit.mixins;

import dev.modularkit.ModularKit;
import dev.modularkit.modules.render.ZoomModule;

import net.minecraft.client.render.GameRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Aplica el factor de zoom sobre el campo de vision calculado por el juego.
 *
 * <p>VERIFICAR EN 26.2: {@code getFov} es de los metodos que mas ha cambiado
 * entre versiones, tanto en firma como en tipo de retorno ({@code double} en
 * versiones antiguas, {@code float} despues) y puede estar sobrecargado. Si el
 * mixin no resuelve:
 * <ol>
 *   <li>comprueba el nombre y descriptor reales en las mappings de Yarn 26.2;</li>
 *   <li>ajusta el {@code method =} con el descriptor completo si hay sobrecarga;</li>
 *   <li>ajusta el parametro generico de {@code CallbackInfoReturnable} al tipo
 *       de retorno real.</li>
 * </ol>
 * Es el unico mixin del mod cuyo target no es estable; el resto de la base
 * funciona aunque este se desactive.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void modularkit$applyZoom(CallbackInfoReturnable<Float> cir) {
        if (!ModularKit.isInitialized()) return;

        ZoomModule zoom = ModularKit.getModuleManager().get(ZoomModule.class);
        if (zoom == null || !zoom.isEnabled()) return;

        float factor = zoom.getCurrentFactor();
        if (factor <= 1.0f) return;

        cir.setReturnValue(cir.getReturnValueF() / factor);
    }
}
