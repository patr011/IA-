package dev.modularkit.gui;

import dev.modularkit.utils.Color;

/**
 * Paleta y metricas de la interfaz, centralizadas para que todos los
 * componentes compartan el mismo lenguaje visual.
 *
 * <p>Cambiar aqui un color o una altura se propaga a toda la GUI sin tocar los
 * componentes.
 */
public final class Theme {

    private Theme() {
    }

    // ------------------------------------------------------------------
    // Colores
    // ------------------------------------------------------------------

    /** Fondo del panel. */
    public static final Color PANEL_BACKGROUND = new Color(18, 20, 24, 235);

    /** Cabecera arrastrable del panel. */
    public static final Color PANEL_HEADER = new Color(28, 32, 38, 245);

    /** Borde exterior del panel. */
    public static final Color PANEL_BORDER = new Color(52, 58, 68, 255);

    /** Fila de modulo en reposo. */
    public static final Color ROW = new Color(24, 27, 32, 255);

    /** Fila de modulo bajo el cursor. */
    public static final Color ROW_HOVER = new Color(34, 39, 46, 255);

    /** Fondo de la zona de ajustes desplegada. */
    public static final Color ROW_EXPANDED = new Color(21, 24, 28, 255);

    /** Color de acento: modulos activos, relleno de sliders, marcas. */
    public static final Color ACCENT = new Color(88, 166, 255, 255);

    /** Texto principal. */
    public static final Color TEXT = new Color(228, 232, 238, 255);

    /** Texto secundario y valores. */
    public static final Color TEXT_MUTED = new Color(146, 155, 168, 255);

    /** Canal vacio de los sliders. */
    public static final Color SLIDER_TRACK = new Color(46, 52, 62, 255);

    /** Fondo de un keybind en modo escucha. */
    public static final Color LISTENING = new Color(220, 158, 68, 255);

    // ------------------------------------------------------------------
    // Metricas
    // ------------------------------------------------------------------

    /** Ancho por defecto de un panel. */
    public static final int PANEL_WIDTH = 128;

    /** Alto de la cabecera del panel. */
    public static final int HEADER_HEIGHT = 16;

    /** Alto de la fila de un modulo. */
    public static final int ROW_HEIGHT = 14;

    /** Alto de un componente de ajuste. */
    public static final int COMPONENT_HEIGHT = 13;

    /** Sangria de los ajustes respecto al borde del panel. */
    public static final int INDENT = 4;
}
