package dev.modularkit.core.event.events;

import dev.modularkit.core.event.Event;

import org.lwjgl.glfw.GLFW;

/**
 * Pulsacion de tecla en bruto, capturada antes de que el cliente la procese.
 *
 * <p>Es cancelable: cancelarlo impide que el juego reciba la tecla, lo que
 * permite que una pantalla o un modulo consuma la entrada.
 */
public final class KeyEvent extends Event {

    private final int key;
    private final int scanCode;
    private final int action;
    private final int modifiers;

    public KeyEvent(int key, int scanCode, int action, int modifiers) {
        super(true);
        this.key = key;
        this.scanCode = scanCode;
        this.action = action;
        this.modifiers = modifiers;
    }

    /** Codigo GLFW de la tecla (por ejemplo {@link GLFW#GLFW_KEY_R}). */
    public int getKey() {
        return key;
    }

    public int getScanCode() {
        return scanCode;
    }

    /** {@link GLFW#GLFW_PRESS}, {@link GLFW#GLFW_RELEASE} o {@link GLFW#GLFW_REPEAT}. */
    public int getAction() {
        return action;
    }

    /** Mascara de modificadores (shift, ctrl, alt). */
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
