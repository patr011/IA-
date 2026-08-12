package dev.modularkit;

import dev.modularkit.config.ConfigManager;
import dev.modularkit.core.event.EventBus;
import dev.modularkit.core.module.ModuleManager;
import dev.modularkit.managers.KeybindManager;
import dev.modularkit.managers.RenderManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Punto de acceso estatico a los subsistemas del mod.
 *
 * <p>Los managers se construyen en un orden concreto durante {@link #initialize()}
 * porque dependen unos de otros: el bus debe existir antes que cualquier manager
 * que se registre en el, y los modulos deben estar dados de alta antes de que la
 * configuracion intente restaurar su estado.
 *
 * <p>Los mixins acceden a los subsistemas por aqui; nunca al reves.
 */
public final class ModularKit {

    public static final String MOD_ID = "modularkit";
    public static final String MOD_NAME = "ModularKit";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    private static final EventBus EVENT_BUS = new EventBus();

    private static ModuleManager moduleManager;
    private static ConfigManager configManager;
    private static KeybindManager keybindManager;
    private static RenderManager renderManager;

    private static boolean initialized;

    private ModularKit() {
    }

    /**
     * Arranca el mod. Lo llama {@link ModularKitClient} durante el
     * {@code ClientModInitializer}, cuando {@code MinecraftClient} ya existe.
     */
    public static void initialize() {
        if (initialized) return;
        initialized = true;

        LOGGER.info("Inicializando {}", MOD_NAME);

        // 1. Modulos: se registran en el bus segun se activan.
        moduleManager = new ModuleManager();
        moduleManager.registerDefaults();

        // 2. Configuracion: restaura valores y marca que modulos estaban activos.
        configManager = new ConfigManager();
        configManager.load();

        // 3. Managers que escuchan eventos.
        keybindManager = new KeybindManager();
        renderManager = new RenderManager();
        renderManager.initialize();

        // 4. Con todo en pie, disparamos los onEnable de los modulos restaurados.
        moduleManager.applyLoadedState();

        LOGGER.info("{} listo: {} modulos registrados",
                MOD_NAME, moduleManager.getModules().size());
    }

    /** Persiste la configuracion. Se llama al cerrar el juego. */
    public static void shutdown() {
        if (!initialized || configManager == null) return;

        LOGGER.info("Guardando configuracion de {}", MOD_NAME);
        configManager.save();
    }

    public static EventBus getEventBus() {
        return EVENT_BUS;
    }

    public static ModuleManager getModuleManager() {
        return moduleManager;
    }

    public static ConfigManager getConfigManager() {
        return configManager;
    }

    public static KeybindManager getKeybindManager() {
        return keybindManager;
    }

    public static RenderManager getRenderManager() {
        return renderManager;
    }

    /** True si {@link #initialize()} ya se ejecuto; lo consultan los mixins. */
    public static boolean isInitialized() {
        return initialized;
    }
}
