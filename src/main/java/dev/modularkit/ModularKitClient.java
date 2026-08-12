package dev.modularkit;

import dev.modularkit.gui.ClickGuiScreen;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

import org.lwjgl.glfw.GLFW;

/**
 * Entrypoint de cliente declarado en {@code fabric.mod.json}.
 *
 * <p>Su unica responsabilidad es enganchar el mod al ciclo de vida de Fabric:
 * arrancar los managers, registrar el keybind vanilla de la GUI y guardar la
 * configuracion al cerrar. Toda la logica vive en {@link ModularKit} y en los
 * modulos.
 */
public final class ModularKitClient implements ClientModInitializer {

    /**
     * Atajo integrado en la pantalla de controles del juego. Va sin asignar por
     * defecto para no chocar con la tecla propia del modulo ClickGUI; el usuario
     * elige cual de las dos vias prefiere.
     */
    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        ModularKit.initialize();

        registerVanillaKeybind();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                client.setScreen(new ClickGuiScreen());
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ModularKit.shutdown());
    }

    private void registerVanillaKeybind() {
        // VERIFICAR EN 26.2: el ultimo parametro de KeyBinding paso de ser una
        // cadena de categoria a un objeto KeyBinding.Category en versiones
        // recientes. Si el build falla aqui, sustituye la cadena por la
        // categoria registrada equivalente.
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key." + ModularKit.MOD_ID + ".clickgui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                "category." + ModularKit.MOD_ID));
    }

    public static KeyBinding getOpenGuiKey() {
        return openGuiKey;
    }
}
