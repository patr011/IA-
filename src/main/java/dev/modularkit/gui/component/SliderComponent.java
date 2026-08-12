package dev.modularkit.gui.component;

import dev.modularkit.gui.Theme;

import net.minecraft.client.gui.DrawContext;

/**
 * Base de los sliders. Concentra el dibujado y el arrastre; las subclases solo
 * traducen entre la posicion normalizada del control y el valor del ajuste.
 */
public abstract class SliderComponent extends Component {

    private boolean dragging;

    /** Posicion actual del control, en [0,1]. */
    protected abstract double getRatio();

    /** Aplica una posicion [0,1] al ajuste subyacente. */
    protected abstract void setRatio(double ratio);

    /** Etiqueta del ajuste. */
    protected abstract String getLabel();

    /** Valor formateado que se muestra a la derecha. */
    protected abstract String getDisplayValue();

    @Override
    public void render(DrawContext context, int mouseX, int mouseY) {
        boolean hovered = isHovered(mouseX, mouseY);

        drawLabelAndValue(context, getLabel(), getDisplayValue(),
                hovered || dragging ? Theme.TEXT.argb() : Theme.TEXT_MUTED.argb(),
                Theme.ACCENT.argb());

        // Canal del slider, pegado al borde inferior de la fila.
        int trackY = y + getHeight() - 3;
        int trackLeft = x + 3;
        int trackRight = x + width - 3;

        context.fill(trackLeft, trackY, trackRight, trackY + 1, Theme.SLIDER_TRACK.argb());

        int filled = (int) Math.round((trackRight - trackLeft) * clamp(getRatio()));
        if (filled > 0) {
            context.fill(trackLeft, trackY, trackLeft + filled, trackY + 1,
                    Theme.ACCENT.argb());
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || !isHovered(mouseX, mouseY)) return false;

        dragging = true;
        applyMouse(mouseX);
        return true;
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
    }

    /**
     * El arrastre se procesa en cada frame de render en lugar de en un callback
     * de arrastre: asi el valor sigue al cursor aunque este salga de la caja del
     * componente, que es el comportamiento que espera el usuario.
     */
    public void tickDrag(double mouseX) {
        if (dragging) applyMouse(mouseX);
    }

    public boolean isDragging() {
        return dragging;
    }

    private void applyMouse(double mouseX) {
        int trackLeft = x + 3;
        int trackRight = x + width - 3;
        if (trackRight <= trackLeft) return;

        setRatio((mouseX - trackLeft) / (double) (trackRight - trackLeft));
    }

    private static double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
