package dev.modularkit.gui;

import java.util.ArrayList;
import java.util.List;

import dev.modularkit.ModularKit;
import dev.modularkit.core.module.Category;
import dev.modularkit.core.module.Module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Panel arrastrable que agrupa los modulos de una categoria.
 *
 * <p>La posicion vive en el propio panel y los paneles se conservan entre
 * aperturas de la pantalla (ver {@link ClickGuiScreen}), asi que el usuario
 * encuentra su disposicion tal y como la dejo.
 */
public final class Panel {

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private final Category category;
    private final List<ModuleButton> buttons = new ArrayList<>();

    private int x;
    private int y;
    private final int width = Theme.PANEL_WIDTH;

    /** Si es false solo se ve la cabecera. */
    private boolean open = true;

    private boolean dragging;
    private int dragOffsetX;
    private int dragOffsetY;

    public Panel(Category category, int x, int y) {
        this.category = category;
        this.x = x;
        this.y = y;

        for (Module module : ModularKit.getModuleManager().getByCategory(category)) {
            if (module.isVisible()) buttons.add(new ModuleButton(module));
        }
    }

    public Category getCategory() {
        return category;
    }

    public int getHeight() {
        int height = Theme.HEADER_HEIGHT;
        if (!open) return height;

        for (ModuleButton button : buttons) {
            height += button.getHeight();
        }
        return height;
    }

    public void render(DrawContext context, int mouseX, int mouseY) {
        int height = getHeight();

        // Borde y fondo.
        context.fill(x - 1, y - 1, x + width + 1, y + height + 1, Theme.PANEL_BORDER.argb());
        context.fill(x, y, x + width, y + height, Theme.PANEL_BACKGROUND.argb());

        // Cabecera.
        context.fill(x, y, x + width, y + Theme.HEADER_HEIGHT, Theme.PANEL_HEADER.argb());

        int textY = y + (Theme.HEADER_HEIGHT - mc.textRenderer.fontHeight) / 2;
        context.drawText(mc.textRenderer, category.getDisplayName(), x + 5, textY,
                Theme.TEXT.argb(), false);

        String marker = open ? "-" : "+";
        context.drawText(mc.textRenderer, marker,
                x + width - mc.textRenderer.getWidth(marker) - 5, textY,
                Theme.TEXT_MUTED.argb(), false);

        if (!open) return;

        int buttonY = y + Theme.HEADER_HEIGHT;
        for (ModuleButton button : buttons) {
            button.setBounds(x, buttonY, width);
            button.render(context, mouseX, mouseY);
            buttonY += button.getHeight();
        }
    }

    /**
     * @return true si el clic se consume en este panel
     */
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        boolean onHeader = mouseX >= x && mouseX <= x + width
                && mouseY >= y && mouseY <= y + Theme.HEADER_HEIGHT;

        if (onHeader) {
            if (button == 0) {
                dragging = true;
                dragOffsetX = (int) (mouseX - x);
                dragOffsetY = (int) (mouseY - y);
                return true;
            }
            if (button == 1) {
                open = !open;
                return true;
            }
            return false;
        }

        if (!open) return false;

        for (ModuleButton moduleButton : buttons) {
            if (moduleButton.mouseClicked(mouseX, mouseY, button)) return true;
        }

        // Clic dentro del cuerpo del panel pero fuera de todo: lo consumimos
        // igualmente para que no atraviese a un panel de debajo.
        return mouseX >= x && mouseX <= x + width
                && mouseY >= y && mouseY <= y + getHeight();
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) dragging = false;

        for (ModuleButton moduleButton : buttons) {
            moduleButton.mouseReleased(mouseX, mouseY, button);
        }
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        for (ModuleButton moduleButton : buttons) {
            if (moduleButton.keyPressed(keyCode, scanCode, modifiers)) return true;
        }
        return false;
    }

    /**
     * Actualiza arrastre de panel y de componentes. Se llama una vez por frame
     * desde la pantalla, antes de dibujar.
     */
    public void tickDrag(double mouseX, double mouseY, int screenWidth, int screenHeight) {
        if (dragging) {
            x = (int) mouseX - dragOffsetX;
            y = (int) mouseY - dragOffsetY;
            clampToScreen(screenWidth, screenHeight);
        }

        for (ModuleButton moduleButton : buttons) {
            moduleButton.tickDrag(mouseX);
        }
    }

    public boolean isDragging() {
        return dragging;
    }

    /** True si el panel o alguno de sus componentes esta capturando el raton. */
    public boolean isCapturingMouse() {
        if (dragging) return true;

        for (ModuleButton moduleButton : buttons) {
            if (moduleButton.isCapturingMouse()) return true;
        }
        return false;
    }

    /** Impide que un panel se pierda fuera de la pantalla al arrastrarlo. */
    public void clampToScreen(int screenWidth, int screenHeight) {
        x = Math.max(0, Math.min(screenWidth - width, x));
        y = Math.max(0, Math.min(Math.max(0, screenHeight - Theme.HEADER_HEIGHT), y));
    }
}
