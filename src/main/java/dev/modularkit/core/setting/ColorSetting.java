package dev.modularkit.core.setting;

import dev.modularkit.utils.Color;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/**
 * Ajuste de color RGBA. La GUI lo representa como una muestra desplegable con
 * sliders de tono, saturacion, brillo y alfa.
 *
 * <p>Se persiste como entero ARGB para mantener el JSON compacto.
 */
public final class ColorSetting extends Setting<Color> {

    public ColorSetting(String name, String description, Color defaultValue) {
        super(name, description, defaultValue);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(getValue().argb());
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element == null || !element.isJsonPrimitive()) return;
        try {
            setValue(Color.fromArgb(element.getAsInt()));
        } catch (NumberFormatException ignored) {
            // JSON corrupto: conservamos el color por defecto.
        }
    }
}
