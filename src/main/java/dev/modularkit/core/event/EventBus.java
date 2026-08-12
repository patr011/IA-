package dev.modularkit.core.event;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Bus de eventos propio, basado en anotaciones.
 *
 * <p>El escaneo por reflexion ocurre una sola vez por clase suscriptora y se
 * cachea, de forma que registrar y desregistrar modulos en caliente (cada vez
 * que se activan o desactivan) no tiene coste apreciable.
 *
 * <p>Las listas de listeners son {@link CopyOnWriteArrayList}, asi que un
 * listener puede registrar o desregistrar objetos durante el despacho sin
 * provocar {@code ConcurrentModificationException}.
 */
public final class EventBus {

    private static final Logger LOGGER = LoggerFactory.getLogger("ModularKit/EventBus");

    /** Cache de metodos anotados por clase, para no reflexionar en cada registro. */
    private final Map<Class<?>, List<MethodEntry>> methodCache = new ConcurrentHashMap<>();

    /** Listeners activos indexados por tipo de evento. */
    private final Map<Class<? extends Event>, CopyOnWriteArrayList<Listener>> listeners =
            new ConcurrentHashMap<>();

    /**
     * Registra todos los metodos anotados con {@link Subscribe} del objeto dado.
     * Registrar dos veces el mismo objeto no duplica listeners.
     */
    public void register(Object subscriber) {
        for (MethodEntry entry : findMethods(subscriber.getClass())) {
            CopyOnWriteArrayList<Listener> list =
                    listeners.computeIfAbsent(entry.eventType(), k -> new CopyOnWriteArrayList<>());

            boolean alreadyPresent = list.stream()
                    .anyMatch(l -> l.target() == subscriber && l.method().equals(entry.method()));
            if (alreadyPresent) continue;

            list.add(new Listener(subscriber, entry.method(), entry.priority(), entry.receiveCancelled()));
            list.sort(Comparator.comparingInt(Listener::priority).reversed());
        }
    }

    /** Elimina todos los listeners pertenecientes al objeto dado. */
    public void unregister(Object subscriber) {
        for (CopyOnWriteArrayList<Listener> list : listeners.values()) {
            list.removeIf(listener -> listener.target() == subscriber);
        }
    }

    /** Elimina todos los listeners registrados. */
    public void clear() {
        listeners.clear();
    }

    /**
     * Despacha un evento a todos sus listeners, en orden de prioridad
     * descendente.
     *
     * @return el mismo evento, para poder consultar su estado en linea:
     *         {@code if (bus.post(new KeyEvent(...)).isCancelled()) return;}
     */
    public <T extends Event> T post(T event) {
        CopyOnWriteArrayList<Listener> list = listeners.get(event.getClass());
        if (list == null || list.isEmpty()) return event;

        for (Listener listener : list) {
            if (event.isCancelled() && !listener.receiveCancelled()) continue;

            try {
                listener.method().invoke(listener.target(), event);
            } catch (Throwable throwable) {
                // Un listener defectuoso nunca debe tumbar el tick del cliente.
                LOGGER.error("Error en el listener {}#{}",
                        listener.target().getClass().getName(),
                        listener.method().getName(),
                        throwable);
            }
        }

        return event;
    }

    @SuppressWarnings("unchecked")
    private List<MethodEntry> findMethods(Class<?> type) {
        return methodCache.computeIfAbsent(type, clazz -> {
            List<MethodEntry> found = new ArrayList<>();

            // Recorremos la jerarquia para que un modulo pueda heredar listeners
            // de una clase base comun.
            for (Class<?> current = clazz; current != null && current != Object.class;
                 current = current.getSuperclass()) {

                for (Method method : current.getDeclaredMethods()) {
                    Subscribe annotation = method.getAnnotation(Subscribe.class);
                    if (annotation == null) continue;

                    if (Modifier.isStatic(method.getModifiers())) {
                        LOGGER.warn("@Subscribe ignorado en metodo estatico {}#{}",
                                current.getName(), method.getName());
                        continue;
                    }

                    if (method.getParameterCount() != 1
                            || !Event.class.isAssignableFrom(method.getParameterTypes()[0])) {
                        LOGGER.warn("@Subscribe ignorado en {}#{}: debe aceptar exactamente "
                                        + "un parametro que herede de Event",
                                current.getName(), method.getName());
                        continue;
                    }

                    method.setAccessible(true);
                    found.add(new MethodEntry(
                            (Class<? extends Event>) method.getParameterTypes()[0],
                            method,
                            annotation.priority(),
                            annotation.receiveCancelled()));
                }
            }

            return List.copyOf(found);
        });
    }

    /** Metodo anotado descubierto por reflexion (cacheado por clase). */
    private record MethodEntry(Class<? extends Event> eventType,
                               Method method,
                               int priority,
                               boolean receiveCancelled) {
    }

    /** Listener activo: instancia concreta + metodo a invocar. */
    private record Listener(Object target,
                            Method method,
                            int priority,
                            boolean receiveCancelled) {
    }
}
