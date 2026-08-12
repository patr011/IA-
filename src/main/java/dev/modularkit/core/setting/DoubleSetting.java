package dev.modularkit.core.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Ajuste numerico continuo. La GUI lo representa como un slider. */
public final class DoubleSetting extends Setting<Double> {

    private final double min;
    private final double max;
    private final double step;

    public DoubleSetting(String name, String description,
                         double defaultValue, double min, double max, double step) {
        super(name, description, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step <= 0 ? 0.01 : step;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getStep() {
        return step;
    }

    /** Posicion normalizada [0,1] del valor actual, para dibujar el slider. */
    public double getRatio() {
        if (max - min == 0) return 0;
        return (getValue() - min) / (max - min);
    }

    /** Asigna el valor a partir de una posicion normalizada [0,1] del slider. */
    public void setFromRatio(double ratio) {
        setValue(min + (max - min) * Math.max(0.0, Math.min(1.0, ratio)));
    }

    @Override
    protected Double sanitize(Double raw) {
        if (raw == null) return getValue();

        double clamped = Math.max(min, Math.min(max, raw));
        // Cuantizamos al step para evitar valores como 0.7000000000000001 en el JSON.
        double snapped = Math.round(clamped / step) * step;
        return Math.max(min, Math.min(max, snapped));
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(getValue());
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element == null || !element.isJsonPrimitive()) return;
        try {
            setValue(element.getAsDouble());
        } catch (NumberFormatException ignored) {
            // JSON corrupto: conservamos el valor por defecto.
        }
    }
}
