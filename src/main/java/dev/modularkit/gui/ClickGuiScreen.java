package dev.modularkit.gui;

import java.util.ArrayList;
import java.util.List;

import dev.modularkit.ModularKit;
import dev.modularkit.core.module.Category;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * Pantalla de configuracion: un panel por categoria, todos arrastrables.
 *
 * <p>Los paneles son estaticos y se construyen una sola vez, de modo que su
 * posicion y su estado de plegado sobreviven a cerrar y reabrir la GUI durante
 * la sesion. Al cerrar la pantalla se persiste la configuracion, asi que los
 * cambios hechos aqui no se pierden aunque el juego termine de forma abrupta.
 *
 * <p>Controles: clic izquierdo activa un modulo, clic derecho despliega sus
 * ajustes, arrastrar la cabecera mueve el panel y clic derecho en la cabecera lo
 * pliega.
 */
public final class ClickGuiScreen extends Screen {

    /** Paneles compartidos entre aperturas de la pantalla. */
    private static List<Panel> panels;

    public ClickGuiScreen() {
        super(Text.literal(ModularKit.MOD_NAME));
    }

    @Override
    protected void init() {
        if (panels == null) panels = createPanels();

        // Tras un cambio de resolucion algun panel puede haber quedado fuera.
        for (Panel panel : panels) {
            panel.clampToScreen(width, height);
        }
    }

    private static List<Panel> createPanels() {
        List<Panel> created = new ArrayList<>();

        int panelX = 6;
        for (Category category : Category.values()) {
            // Sin modulos visibles no tiene sentido crear el panel.
            if (ModularKit.getModuleManager().getByCategory(category).isEmpty()) continue;

            created.add(new Panel(category, panelX, 6));
            panelX += Theme.PANEL_WIDTH + 6;
        }

        return created;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        // El arrastre se resuelve antes de dibujar para que panel y cursor no
        // vayan desfasados un frame.
        for (Panel panel : panels) {
            panel.tickDrag(mouseX, mouseY, width, height);
        }

        for (Panel panel : panels) {
            panel.render(context, mouseX, mouseY);
        }

        renderHint(context);
    }

    private void renderHint(DrawContext context) {
        String hint = "Izq: activar  |  Der: ajustes  |  Arrastra la cabecera para mover";
        int hintWidth = textRenderer.getWidth(hint);

        context.drawText(textRenderer, hint,
                (width - hintWidth) / 2, height - textRenderer.fontHeight - 4,
                Theme.TEXT_MUTED.argb(), false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // De arriba a abajo en el orden de dibujado: el ultimo panel dibujado es
        // el que esta visualmente encima, asi que recibe el clic primero.
        for (int index = panels.size() - 1; index >= 0; index--) {
            Panel panel = panels.get(index);

            if (panel.mouseClicked(mouseX, mouseY, button)) {
                bringToFront(index);
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void bringToFront(int index) {
        Panel panel = panels.remove(index);
        panels.add(panel);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        for (Panel panel : panels) {
            panel.mouseReleased(mouseX, mouseY, button);
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        for (Panel panel : panels) {
            if (panel.keyPressed(keyCode, scanCode, modifiers)) return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        // Cancelamos cualquier captura de tecla pendiente para no dejar un
        // keybind a la escucha con la GUI cerrada.
        if (ModularKit.getKeybindManager() != null) {
            ModularKit.getKeybindManager().cancelListening();
        }

        if (ModularKit.getConfigManager() != null) {
            ModularKit.getConfigManager().save();
        }

        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
