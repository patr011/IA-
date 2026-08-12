package dev.modularkit.core.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Ajuste booleano. La GUI lo representa como un toggle. */
public final class BooleanSetting extends Setting<Boolean> {

    public BooleanSetting(String name, String description, boolean defaultValue) {
        super(name, description, defaultValue);
    }

    public void toggle() {
        setValue(!getValue());
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(getValue());
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element == null || !element.isJsonPrimitive()) return;
        setValue(element.getAsBoolean());
    }
}
