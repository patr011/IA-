package dev.modularkit.core.setting;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import com.google.gson.JsonElement;

/**
 * Ajuste tipado y persistente de un modulo.
 *
 * <p>Cada subclase sabe serializarse a JSON y reconstruirse desde JSON, de modo
 * que {@code ConfigManager} no necesita conocer los tipos concretos. La GUI, por
 * su parte, elige el componente visual segun la subclase.
 *
 * @param <T> tipo del valor almacenado
 */
public abstract class Setting<T> {

    private final String name;
    private final String description;
    private final T defaultValue;

    private T value;

    /** Condicion de visibilidad: si devuelve false, la GUI oculta el ajuste. */
    private BooleanSupplier visibility = () -> true;

    /** Callback opcional invocado cuando el valor cambia. */
    private Consumer<T> onChange = value -> { };

    protected Setting(String name, String description, T defaultValue) {
        this.name = name;
        this.description = description;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public T getDefaultValue() {
        return defaultValue;
    }

    public T getValue() {
        return value;
    }

    /**
     * Asigna un valor nuevo. Las subclases pueden sobrescribir
     * {@link #sanitize(Object)} para acotarlo antes de guardarlo.
     */
    public void setValue(T newValue) {
        T sanitized = sanitize(newValue);
        if (sanitized == null || sanitized.equals(this.value)) return;

        this.value = sanitized;
        this.onChange.accept(sanitized);
    }

    public void reset() {
        setValue(defaultValue);
    }

    /** Ajusta el valor recibido al dominio valido del ajuste. */
    protected T sanitize(T raw) {
        return raw;
    }

    public boolean isVisible() {
        return visibility.getAsBoolean();
    }

    /** Encadenable: define cuando el ajuste debe mostrarse en la GUI. */
    public Setting<T> visibleWhen(BooleanSupplier condition) {
        this.visibility = condition;
        return this;
    }

    /** Encadenable: registra un callback de cambio de valor. */
    public Setting<T> onChange(Consumer<T> listener) {
        this.onChange = listener;
        return this;
    }

    /** Serializa el valor actual. */
    public abstract JsonElement toJson();

    /**
     * Restaura el valor desde JSON. Las implementaciones deben tolerar datos
     * corruptos o de una version anterior del mod sin lanzar excepciones: ante
     * la duda, dejan el valor por defecto.
     */
    public abstract void fromJson(JsonElement element);
}
