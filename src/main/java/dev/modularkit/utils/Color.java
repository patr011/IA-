package dev.modularkit.utils;

/**
 * Color RGBA inmutable, con componentes en el rango [0,255].
 *
 * <p>Se usa una clase propia en lugar de {@code java.awt.Color} para no arrastrar
 * AWT al cliente y para poder serializar el color como entero ARGB directo.
 */
public final class Color {

    public static final Color WHITE = new Color(255, 255, 255);
    public static final Color BLACK = new Color(0, 0, 0);
    public static final Color ACCENT = new Color(88, 166, 255);

    private final int r;
    private final int g;
    private final int b;
    private final int a;

    public Color(int r, int g, int b) {
        this(r, g, b, 255);
    }

    public Color(int r, int g, int b, int a) {
        this.r = clamp(r);
        this.g = clamp(g);
        this.b = clamp(b);
        this.a = clamp(a);
    }

    /** Construye desde un entero ARGB empaquetado (0xAARRGGBB). */
    public static Color fromArgb(int argb) {
        return new Color(
                (argb >> 16) & 0xFF,
                (argb >> 8) & 0xFF,
                argb & 0xFF,
                (argb >> 24) & 0xFF);
    }

    /**
     * Construye desde HSB. Se usa en el selector de color de la GUI, donde el
     * usuario manipula tono/saturacion/brillo en lugar de canales crudos.
     *
     * @param hue        tono [0,1]
     * @param saturation saturacion [0,1]
     * @param brightness brillo [0,1]
     */
    public static Color fromHsb(float hue, float saturation, float brightness, int alpha) {
        float h = (hue - (float) Math.floor(hue)) * 6.0f;
        float f = h - (float) Math.floor(h);
        float p = brightness * (1.0f - saturation);
        float q = brightness * (1.0f - saturation * f);
        float t = brightness * (1.0f - saturation * (1.0f - f));

        float red;
        float green;
        float blue;

        switch ((int) h) {
            case 0 -> { red = brightness; green = t; blue = p; }
            case 1 -> { red = q; green = brightness; blue = p; }
            case 2 -> { red = p; green = brightness; blue = t; }
            case 3 -> { red = p; green = q; blue = brightness; }
            case 4 -> { red = t; green = p; blue = brightness; }
            default -> { red = brightness; green = p; blue = q; }
        }

        return new Color(
                Math.round(red * 255.0f),
                Math.round(green * 255.0f),
                Math.round(blue * 255.0f),
                alpha);
    }

    public int r() {
        return r;
    }

    public int g() {
        return g;
    }

    public int b() {
        return b;
    }

    public int a() {
        return a;
    }

    /** Entero ARGB empaquetado, el formato que espera {@code DrawContext}. */
    public int argb() {
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /** Copia con otro alfa. Util para fondos y estados hover. */
    public Color withAlpha(int alpha) {
        return new Color(r, g, b, alpha);
    }

    /**
     * Componentes HSB del color, como {@code [hue, saturation, brightness]},
     * cada uno en [0,1]. Es la operacion inversa de {@link #fromHsb}.
     */
    public float[] toHsb() {
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));

        float brightness = max / 255.0f;
        float saturation = max == 0 ? 0 : (max - min) / max;
        float hue = 0;

        if (max != min) {
            float delta = max - min;
            if (max == r) {
                hue = (g - b) / delta;
            } else if (max == g) {
                hue = 2.0f + (b - r) / delta;
            } else {
                hue = 4.0f + (r - g) / delta;
            }
            hue /= 6.0f;
            if (hue < 0) hue += 1.0f;
        }

        return new float[] {hue, saturation, brightness};
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }

    @Override
    public String toString() {
        return "Color[" + r + ", " + g + ", " + b + ", " + a + "]";
    }
}
