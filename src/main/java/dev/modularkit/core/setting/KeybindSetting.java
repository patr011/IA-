package dev.modularkit.core.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import org.lwjgl.glfw.GLFW;

/**
 * Tecla asignada a un modulo, almacenada como codigo GLFW.
 *
 * <p>Al ser un {@link Setting} normal se persiste con el resto de la
 * configuracion sin necesidad de tratamiento especial en {@code ConfigManager}.
 * El valor {@link GLFW#GLFW_KEY_UNKNOWN} significa "sin tecla asignada".
 */
public final class KeybindSetting extends Setting<Integer> {

    /** True mientras la GUI espera que el usuario pulse la tecla a asignar. */
    private boolean listening;

    public KeybindSetting(String name, String description, int defaultKey) {
        super(name, description, defaultKey);
    }

    public boolean isBound() {
        return getValue() != GLFW.GLFW_KEY_UNKNOWN;
    }

    public boolean isListening() {
        return listening;
    }

    public void setListening(boolean listening) {
        this.listening = listening;
    }

    /** Nombre legible de la tecla, para mostrar en la GUI. */
    public String getKeyName() {
        if (!isBound()) return "Ninguna";

        String name = GLFW.glfwGetKeyName(getValue(), 0);
        if (name != null && !name.isBlank()) return name.toUpperCase();

        // Las teclas sin representacion textual (F1, shift, flechas...) devuelven
        // null en GLFW; caemos al codigo numerico como ultimo recurso.
        return "Tecla " + getValue();
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(getValue());
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element == null || !element.isJsonPrimitive()) return;
        try {
            setValue(element.getAsInt());
        } catch (NumberFormatException ignored) {
            // JSON corrupto: conservamos la tecla por defecto.
        }
    }
}
