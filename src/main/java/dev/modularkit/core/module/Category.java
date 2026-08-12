package dev.modularkit.core.module;

/**
 * Categoria de un modulo. Determina en que panel de la ClickGUI aparece y como
 * se agrupa la configuracion en el JSON.
 */
public enum Category {

    RENDER("Render"),
    HUD("HUD"),
    PLAYER("Jugador"),
    WORLD("Mundo"),
    MISC("Varios");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    /** Nombre mostrado en la cabecera del panel. */
    public String getDisplayName() {
        return displayName;
    }
}
