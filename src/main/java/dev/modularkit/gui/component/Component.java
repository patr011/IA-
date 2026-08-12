package dev.modularkit.gui.component;

import dev.modularkit.gui.Theme;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Elemento interactivo de la ClickGUI que edita un ajuste concreto.
 *
 * <p>El componente no calcula su posicion: el panel se la asigna con
 * {@link #setBounds(int, int, int)} justo antes de dibujarlo, y los manejadores
 * de raton usan esos mismos limites. De ese modo el layout vive en un unico
 * sitio y los componentes solo se ocupan de pintarse y de reaccionar.
 */
public abstract class Component {

    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    protected int x;
    protected int y;
    protected int width;

    /** Fija la caja asignada por el panel para este frame. */
    public void setBounds(int x, int y, int width) {
        this.x = x;
        this.y = y;
        this.width = width;
    }

    /** Alto que ocupa el componente; puede variar si esta desplegado. */
    public int getHeight() {
        return Theme.COMPONENT_HEIGHT;
    }

    /** Si devuelve false el panel no lo dibuja ni le pasa eventos. */
    public boolean isVisible() {
        return true;
    }

    public abstract void render(DrawContext context, int mouseX, int mouseY);

    /**
     * @return true si el componente consume el clic
     */
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return false;
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {
    }

    /**
     * @return true si el componente consume la tecla
     */
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    /** True si el punto cae dentro de la caja del componente. */
    protected boolean isHovered(double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + width
                && mouseY >= y && mouseY <= y + getHeight();
    }

    /** Dibuja la etiqueta a la izquierda y un valor alineado a la derecha. */
    protected void drawLabelAndValue(DrawContext context, String label, String value,
                                     int labelColor, int valueColor) {
        int textY = y + (Theme.COMPONENT_HEIGHT - mc.textRenderer.fontHeight) / 2;

        context.drawText(mc.textRenderer, label, x + 3, textY, labelColor, false);

        int valueWidth = mc.textRenderer.getWidth(value);
        context.drawText(mc.textRenderer, value,
                x + width - valueWidth - 3, textY, valueColor, false);
    }
}
