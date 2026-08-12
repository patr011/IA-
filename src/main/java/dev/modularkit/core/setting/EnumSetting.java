package dev.modularkit.core.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/**
 * Ajuste de seleccion entre los valores de un enum. La GUI lo representa como
 * un selector que cicla entre opciones.
 *
 * @param <E> tipo del enum
 */
public final class EnumSetting<E extends Enum<E>> extends Setting<E> {

    private final E[] values;

    public EnumSetting(String name, String description, E defaultValue) {
        super(name, description, defaultValue);
        this.values = defaultValue.getDeclaringClass().getEnumConstants();
    }

    /** Todas las opciones disponibles, en orden de declaracion. */
    public E[] getValues() {
        return values;
    }

    /** Avanza a la siguiente opcion, volviendo al principio al llegar al final. */
    public void cycle() {
        setValue(values[(getValue().ordinal() + 1) % values.length]);
    }

    /** Retrocede a la opcion anterior. */
    public void cycleBack() {
        setValue(values[(getValue().ordinal() - 1 + values.length) % values.length]);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(getValue().name());
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element == null || !element.isJsonPrimitive()) return;

        String name = element.getAsString();
        for (E candidate : values) {
            if (candidate.name().equals(name)) {
                setValue(candidate);
                return;
            }
        }
        // La opcion guardada ya no existe (renombrada o eliminada): se ignora y
        // el ajuste conserva su valor por defecto.
    }
}
