package dev.modularkit.core.event;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca un metodo como receptor de eventos.
 *
 * <p>El metodo debe ser publico, no estatico y aceptar exactamente un parametro
 * que herede de {@link Event}. El tipo de ese parametro determina a que evento
 * queda suscrito.
 *
 * <pre>{@code
 * @Subscribe(priority = 100)
 * public void onTick(TickEvent.Pre event) { ... }
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Subscribe {

    /** Prioridad de despacho: a mayor valor, antes se invoca el listener. */
    int priority() default 0;

    /** Si es {@code true} el listener tambien recibe eventos ya cancelados. */
    boolean receiveCancelled() default false;
}
