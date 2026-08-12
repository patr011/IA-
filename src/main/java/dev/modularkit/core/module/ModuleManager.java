package dev.modularkit.core.module;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dev.modularkit.ModularKit;
import dev.modularkit.core.event.Subscribe;
import dev.modularkit.core.event.events.TickEvent;
import dev.modularkit.modules.hud.HudInfoModule;
import dev.modularkit.modules.misc.ClickGuiModule;
import dev.modularkit.modules.render.FullbrightModule;
import dev.modularkit.modules.render.ZoomModule;

import net.minecraft.client.MinecraftClient;

/**
 * Registro central de modulos.
 *
 * <p>Mantiene la lista completa, resuelve busquedas por nombre, clase o
 * categoria, y despacha el tick a los modulos activos respetando su prioridad.
 */
public final class ModuleManager {

    private final List<Module> modules = new ArrayList<>();

    /** Indice por clase para que {@link #get(Class)} sea O(1). */
    private final Map<Class<? extends Module>, Module> byClass = new LinkedHashMap<>();

    /** Copia ordenada por prioridad, recalculada solo al registrar modulos. */
    private List<Module> tickOrder = List.of();

    public ModuleManager() {
        ModularKit.getEventBus().register(this);
    }

    /**
     * Da de alta los modulos que se distribuyen con el mod.
     *
     * <p>Este es el unico punto que hay que tocar para anadir un modulo nuevo.
     */
    public void registerDefaults() {
        add(new ClickGuiModule());
        add(new FullbrightModule());
        add(new ZoomModule());
        add(new HudInfoModule());
    }

    public void add(Module module) {
        if (byClass.containsKey(module.getClass())) {
            throw new IllegalStateException(
                    "Modulo duplicado: " + module.getClass().getName());
        }

        modules.add(module);
        byClass.put(module.getClass(), module);

        tickOrder = modules.stream()
                .sorted(Comparator.comparingInt(Module::getPriority).reversed())
                .toList();
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    /** Todos los modulos, en orden de registro. */
    public List<Module> getModules() {
        return List.copyOf(modules);
    }

    /** Modulos de una categoria, en orden de registro. */
    public List<Module> getByCategory(Category category) {
        return modules.stream()
                .filter(module -> module.getCategory() == category)
                .toList();
    }

    /** Instancia concreta de un modulo por su clase. */
    @SuppressWarnings("unchecked")
    public <T extends Module> T get(Class<T> type) {
        return (T) byClass.get(type);
    }

    /** Busqueda por nombre, insensible a mayusculas; null si no existe. */
    public Module getByName(String name) {
        for (Module module : modules) {
            if (module.getName().equalsIgnoreCase(name)) return module;
        }
        return null;
    }

    public List<Module> getEnabled() {
        return modules.stream().filter(Module::isEnabled).toList();
    }

    // ------------------------------------------------------------------
    // Despacho
    // ------------------------------------------------------------------

    /**
     * Ejecuta {@link Module#onTick()} sobre los modulos activos, de mayor a
     * menor prioridad.
     *
     * <p>Se hace aparte del bus para garantizar un orden estable e independiente
     * del momento en que cada modulo se activo.
     */
    @Subscribe
    public void onTick(TickEvent.Pre event) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        for (Module module : tickOrder) {
            if (module.isEnabled()) module.onTick();
        }
    }

    /**
     * Activa los callbacks {@code onEnable} de los modulos que la configuracion
     * dejo marcados como activos. Se llama una vez, tras cargar el JSON.
     */
    public void applyLoadedState() {
        for (Module module : modules) {
            if (!module.isEnabled()) continue;

            // El modulo ya figura como activo; forzamos el registro en el bus y
            // el callback de activacion pasando por el camino normal.
            module.setEnabledSilently(false);
            module.setEnabled(true);
        }
    }
}
