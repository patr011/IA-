package dev.modularkit.core.event;

/**
 * Base de todos los eventos que viajan por el {@link EventBus}.
 *
 * <p>Un evento puede ser cancelable o no. Los eventos cancelables se usan en los
 * puntos de inyeccion donde el mixin puede abortar el comportamiento vanilla
 * (por ejemplo, consumir una pulsacion de tecla para que el juego no la procese).
 */
public abstract class Event {

    private final boolean cancellable;
    private boolean cancelled;

    protected Event() {
        this(false);
    }

    protected Event(boolean cancellable) {
        this.cancellable = cancellable;
    }

    public boolean isCancellable() {
        return cancellable;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    /**
     * Marca el evento como cancelado.
     *
     * @throws UnsupportedOperationException si el evento no es cancelable.
     */
    public void cancel() {
        if (!cancellable) {
            throw new UnsupportedOperationException(
                    "El evento " + getClass().getSimpleName() + " no es cancelable");
        }
        this.cancelled = true;
    }

    /** Reinicia el estado de cancelacion; util al reutilizar instancias de evento. */
    public void reset() {
        this.cancelled = false;
    }
}
