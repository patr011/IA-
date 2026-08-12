package dev.modularkit.core.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Ajuste entero. La GUI lo representa como un slider de paso 1. */
public final class IntSetting extends Setting<Integer> {

    private final int min;
    private final int max;

    public IntSetting(String name, String description, int defaultValue, int min, int max) {
        super(name, description, defaultValue);
        this.min = min;
        this.max = max;
    }

    public int getMin() {
        return min;
    }

    public int getMax() {
        return max;
    }

    public double getRatio() {
        if (max - min == 0) return 0;
        return (double) (getValue() - min) / (max - min);
    }

    public void setFromRatio(double ratio) {
        double clampedRatio = Math.max(0.0, Math.min(1.0, ratio));
        setValue((int) Math.round(min + (max - min) * clampedRatio));
    }

    @Override
    protected Integer sanitize(Integer raw) {
        if (raw == null) return getValue();
        return Math.max(min, Math.min(max, raw));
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
            // JSON corrupto: conservamos el valor por defecto.
        }
    }
}
