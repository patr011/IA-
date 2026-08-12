package dev.modularkit.gui.component;

import dev.modularkit.core.setting.ColorSetting;
import dev.modularkit.gui.Theme;
import dev.modularkit.utils.Color;

import net.minecraft.client.gui.DrawContext;

/**
 * Selector de color desplegable, con previsualizacion en tiempo real.
 *
 * <p>La cabecera muestra el nombre y una muestra del color actual; al hacer clic
 * se despliegan cuatro barras (tono, saturacion, brillo y alfa) que se dibujan
 * como degradados calculados con el color vigente, de modo que al mover una
 * barra las demas reflejan el cambio en el acto.
 *
 * <p>Se trabaja en HSB, no en RGB, porque es como piensa el usuario al elegir un
 * color; la conversion a RGBA ocurre en {@link Color#fromHsb}.
 */
public final class ColorComponent extends Component {

    private static final int TRACK_INSET = 3;

    private final ColorSetting setting;

    private boolean expanded;

    /** Indice de la barra que se esta arrastrando, o -1 si ninguna. */
    private int draggingTrack = -1;

    private float hue;
    private float saturation;
    private float brightness;
    private float alpha;

    public ColorComponent(ColorSetting setting) {
        this.setting = setting;
        syncFromSetting();
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }

    @Override
    public int getHeight() {
        return Theme.COMPONENT_HEIGHT + (expanded ? Theme.COMPONENT_HEIGHT * 4 : 0);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY) {
        Color current = setting.getValue();

        boolean headerHovered = mouseX >= x && mouseX <= x + width
                && mouseY >= y && mouseY <= y + Theme.COMPONENT_HEIGHT;

        int textY = y + (Theme.COMPONENT_HEIGHT - mc.textRenderer.fontHeight) / 2;
        context.drawText(mc.textRenderer, setting.getName(), x + 3, textY,
                headerHovered || expanded ? Theme.TEXT.argb() : Theme.TEXT_MUTED.argb(), false);

        // Muestra del color actual, con borde para que se lea sobre cualquier fondo.
        int swatchSize = 8;
        int swatchX = x + width - swatchSize - 3;
        int swatchY = y + (Theme.COMPONENT_HEIGHT - swatchSize) / 2;

        context.fill(swatchX - 1, swatchY - 1, swatchX + swatchSize + 1, swatchY + swatchSize + 1,
                Theme.PANEL_BORDER.argb());
        context.fill(swatchX, swatchY, swatchX + swatchSize, swatchY + swatchSize, current.argb());

        if (!expanded) return;

        int trackY = y + Theme.COMPONENT_HEIGHT;
        renderTrack(context, trackY, "Tono", 0);
        renderTrack(context, trackY + Theme.COMPONENT_HEIGHT, "Saturacion", 1);
        renderTrack(context, trackY + Theme.COMPONENT_HEIGHT * 2, "Brillo", 2);
        renderTrack(context, trackY + Theme.COMPONENT_HEIGHT * 3, "Alfa", 3);
    }

    /**
     * Dibuja una barra como degradado, columna a columna, evaluando el color que
     * resultaria en cada posicion. Es la previsualizacion en vivo.
     */
    private void renderTrack(DrawContext context, int trackY, String label, int index) {
        int left = x + TRACK_INSET;
        int right = x + width - TRACK_INSET;
        int barTop = trackY + Theme.COMPONENT_HEIGHT - 5;
        int barBottom = barTop + 3;
        int span = right - left;
        if (span <= 0) return;

        context.drawText(mc.textRenderer, label, x + 6, trackY + 1,
                Theme.TEXT_MUTED.argb(), false);

        for (int offset = 0; offset < span; offset++) {
            float ratio = offset / (float) span;
            context.fill(left + offset, barTop, left + offset + 1, barBottom,
                    sampleTrack(index, ratio));
        }

        // Marcador de la posicion actual.
        int markerX = left + Math.round(span * currentValue(index));
        context.fill(markerX - 1, barTop - 2, markerX + 1, barBottom + 2,
                Theme.TEXT.argb());
    }

    /** Color que corresponde a la posicion {@code ratio} de la barra dada. */
    private int sampleTrack(int index, float ratio) {
        return switch (index) {
            case 0 -> Color.fromHsb(ratio, 1.0f, 1.0f, 255).argb();
            case 1 -> Color.fromHsb(hue, ratio, brightness, 255).argb();
            case 2 -> Color.fromHsb(hue, saturation, ratio, 255).argb();
            default -> Color.fromHsb(hue, saturation, brightness,
                    Math.round(ratio * 255.0f)).argb();
        };
    }

    private float currentValue(int index) {
        return switch (index) {
            case 0 -> hue;
            case 1 -> saturation;
            case 2 -> brightness;
            default -> alpha;
        };
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseX < x || mouseX > x + width) return false;

        // Cabecera: despliega o repliega.
        if (mouseY >= y && mouseY <= y + Theme.COMPONENT_HEIGHT) {
            if (button == 0) {
                expanded = !expanded;
                if (expanded) syncFromSetting();
                return true;
            }
            return false;
        }

        if (!expanded || button != 0) return false;

        int index = trackIndexAt(mouseY);
        if (index < 0) return false;

        draggingTrack = index;
        applyTrack(index, mouseX);
        return true;
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        draggingTrack = -1;
    }

    /** Continua el arrastre aunque el cursor salga de la barra. */
    public void tickDrag(double mouseX) {
        if (draggingTrack >= 0) applyTrack(draggingTrack, mouseX);
    }

    public boolean isDragging() {
        return draggingTrack >= 0;
    }

    private int trackIndexAt(double mouseY) {
        int relative = (int) ((mouseY - y - Theme.COMPONENT_HEIGHT) / Theme.COMPONENT_HEIGHT);
        return relative >= 0 && relative <= 3 ? relative : -1;
    }

    private void applyTrack(int index, double mouseX) {
        int left = x + TRACK_INSET;
        int right = x + width - TRACK_INSET;
        if (right <= left) return;

        float ratio = (float) Math.max(0.0, Math.min(1.0,
                (mouseX - left) / (double) (right - left)));

        switch (index) {
            case 0 -> hue = ratio;
            case 1 -> saturation = ratio;
            case 2 -> brightness = ratio;
            default -> alpha = ratio;
        }

        setting.setValue(Color.fromHsb(hue, saturation, brightness,
                Math.round(alpha * 255.0f)));
    }

    /**
     * Recarga los componentes HSB desde el ajuste. Necesario porque el valor
     * puede cambiar por fuera de la GUI (carga de un perfil, reset del ajuste).
     */
    private void syncFromSetting() {
        Color color = setting.getValue();
        float[] hsb = color.toHsb();

        hue = hsb[0];
        saturation = hsb[1];
        brightness = hsb[2];
        alpha = color.a() / 255.0f;
    }
}
