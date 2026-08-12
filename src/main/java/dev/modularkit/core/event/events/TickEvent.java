package dev.modularkit.core.event.events;

import dev.modularkit.core.event.Event;

/**
 * Tick del cliente. Se dispara desde {@code MinecraftClientMixin}, una vez al
 * principio y otra al final de {@code MinecraftClient#tick}.
 */
public final class TickEvent {

    private TickEvent() {
    }

    /** Antes de que el cliente ejecute su logica de tick. */
    public static final class Pre extends Event {
        public static final Pre INSTANCE = new Pre();
    }

    /** Despues de que el cliente haya ejecutado su logica de tick. */
    public static final class Post extends Event {
        public static final Post INSTANCE = new Post();
    }
}
