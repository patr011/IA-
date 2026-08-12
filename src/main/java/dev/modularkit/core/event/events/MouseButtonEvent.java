package dev.modularkit.core.event.events;

import dev.modularkit.core.event.Event;

import org.lwjgl.glfw.GLFW;

/**
 * Pulsacion de boton de raton en bruto, capturada antes de que el cliente la
 * procese. Cancelable, igual que {@link KeyEvent}.
 */
public final class MouseButtonEvent extends Event {

    private final int button;
    private final int action;
    private final int modifiers;

    public MouseButtonEvent(int button, int action, int modifiers) {
        super(true);
        this.button = button;
        this.action = action;
        this.modifiers = modifiers;
    }

    /** Boton GLFW ({@link GLFW#GLFW_MOUSE_BUTTON_LEFT}, etc.). */
    public int getButton() {
        return button;
    }

    public int getAction() {
        return action;
    }

    public int getModifiers() {
        return modifiers;
    }

    public boolean isPress() {
        return action == GLFW.GLFW_PRESS;
    }

    public boolean isRelease() {
        return action == GLFW.GLFW_RELEASE;
    }
}
