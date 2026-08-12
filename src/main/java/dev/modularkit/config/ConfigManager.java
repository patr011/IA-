package dev.modularkit.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import dev.modularkit.ModularKit;
import dev.modularkit.core.module.Module;
import dev.modularkit.core.setting.Setting;

import net.fabricmc.loader.api.FabricLoader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Persistencia de la configuracion en JSON.
 *
 * <p>Los perfiles viven en {@code .minecraft/config/modularkit/<perfil>.json}.
 * Cada perfil guarda, por modulo, su estado de activacion y el valor de todos
 * sus ajustes:
 *
 * <pre>{@code
 * {
 *   "version": 1,
 *   "modules": {
 *     "Fullbright": {
 *       "enabled": true,
 *       "settings": { "Tecla": 71, "Intensidad": 15.0 }
 *     }
 *   }
 * }
 * }</pre>
 *
 * <p>La carga es tolerante a fallos: un modulo o un ajuste que ya no existe se
 * ignora, y un ajuste nuevo que aun no esta en el fichero conserva su valor por
 * defecto. Asi actualizar el mod nunca invalida la configuracion del usuario.
 */
public final class ConfigManager {

    private static final Logger LOGGER = LoggerFactory.getLogger("ModularKit/Config");

    /** Version del formato; permite migraciones futuras. */
    private static final int FORMAT_VERSION = 1;

    private static final String DEFAULT_PROFILE = "default";

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    private final Path directory;

    private String activeProfile = DEFAULT_PROFILE;

    public ConfigManager() {
        this.directory = FabricLoader.getInstance().getConfigDir().resolve(ModularKit.MOD_ID);
    }

    public String getActiveProfile() {
        return activeProfile;
    }

    /** Perfiles disponibles en disco, por nombre de fichero. */
    public List<String> listProfiles() {
        if (!Files.isDirectory(directory)) return List.of(DEFAULT_PROFILE);

        try (Stream<Path> files = Files.list(directory)) {
            List<String> profiles = new ArrayList<>(files
                    .filter(path -> path.getFileName().toString().endsWith(".json"))
                    .map(path -> {
                        String fileName = path.getFileName().toString();
                        return fileName.substring(0, fileName.length() - ".json".length());
                    })
                    .sorted()
                    .toList());

            if (profiles.isEmpty()) profiles.add(DEFAULT_PROFILE);
            return profiles;
        } catch (IOException exception) {
            LOGGER.error("No se pudieron listar los perfiles en {}", directory, exception);
            return List.of(DEFAULT_PROFILE);
        }
    }

    /** Guarda el perfil activo. */
    public void save() {
        save(activeProfile);
    }

    /** Serializa el estado actual de todos los modulos al perfil indicado. */
    public void save(String profile) {
        JsonObject root = new JsonObject();
        root.addProperty("version", FORMAT_VERSION);

        JsonObject modules = new JsonObject();
        for (Module module : ModularKit.getModuleManager().getModules()) {
            JsonObject moduleObject = new JsonObject();
            moduleObject.addProperty("enabled", module.isEnabled());

            JsonObject settings = new JsonObject();
            for (Setting<?> setting : module.getSettings()) {
                settings.add(setting.getName(), setting.toJson());
            }
            moduleObject.add("settings", settings);

            modules.add(module.getName(), moduleObject);
        }
        root.add("modules", modules);

        try {
            Files.createDirectories(directory);
            Path file = directory.resolve(profile + ".json");

            // Escritura atomica: si el juego muere a mitad, el fichero bueno
            // sigue intacto y no se pierde la configuracion.
            Path temp = directory.resolve(profile + ".json.tmp");
            try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                gson.toJson(root, writer);
            }
            Files.move(temp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            activeProfile = profile;
            LOGGER.info("Configuracion guardada en {}", file);
        } catch (IOException exception) {
            LOGGER.error("No se pudo guardar el perfil '{}'", profile, exception);
        }
    }

    /** Carga el perfil por defecto. */
    public void load() {
        load(DEFAULT_PROFILE);
    }

    /**
     * Restaura el estado de los modulos desde el perfil indicado. Si el fichero
     * no existe se crea con los valores por defecto.
     */
    public void load(String profile) {
        Path file = directory.resolve(profile + ".json");

        if (!Files.isRegularFile(file)) {
            LOGGER.info("No existe el perfil '{}'; se creara con los valores por defecto", profile);
            activeProfile = profile;
            save(profile);
            return;
        }

        JsonObject root;
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonElement parsed = JsonParser.parseReader(reader);
            if (!parsed.isJsonObject()) {
                LOGGER.error("El perfil '{}' no contiene un objeto JSON; se ignora", profile);
                return;
            }
            root = parsed.getAsJsonObject();
        } catch (Exception exception) {
            LOGGER.error("No se pudo leer el perfil '{}'", profile, exception);
            return;
        }

        JsonObject modules = root.getAsJsonObject("modules");
        if (modules == null) {
            LOGGER.warn("El perfil '{}' no tiene seccion 'modules'", profile);
            activeProfile = profile;
            return;
        }

        for (Module module : ModularKit.getModuleManager().getModules()) {
            JsonElement moduleElement = modules.get(module.getName());
            if (moduleElement == null || !moduleElement.isJsonObject()) continue;

            JsonObject moduleObject = moduleElement.getAsJsonObject();

            JsonElement enabled = moduleObject.get("enabled");
            if (enabled != null && enabled.isJsonPrimitive()) {
                // Silenciosamente: los callbacks onEnable se disparan despues,
                // via ModuleManager#applyLoadedState, cuando el cliente ya esta
                // completamente inicializado.
                module.setEnabledSilently(enabled.getAsBoolean());
            }

            JsonObject settings = moduleObject.getAsJsonObject("settings");
            if (settings == null) continue;

            for (Setting<?> setting : module.getSettings()) {
                JsonElement value = settings.get(setting.getName());
                if (value == null) continue;

                try {
                    setting.fromJson(value);
                } catch (Exception exception) {
                    LOGGER.warn("Ajuste '{}' del modulo '{}' invalido; se usa el valor por defecto",
                            setting.getName(), module.getName(), exception);
                }
            }
        }

        activeProfile = profile;
        LOGGER.info("Configuracion cargada desde {}", file);
    }
}
