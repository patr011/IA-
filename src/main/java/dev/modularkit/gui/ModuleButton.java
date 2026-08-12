package dev.modularkit.gui;

import java.util.ArrayList;
import java.util.List;

import dev.modularkit.core.module.Module;
import dev.modularkit.core.setting.BooleanSetting;
import dev.modularkit.core.setting.ColorSetting;
import dev.modularkit.core.setting.DoubleSetting;
import dev.modularkit.core.setting.EnumSetting;
import dev.modularkit.core.setting.IntSetting;
import dev.modularkit.core.setting.KeybindSetting;
import dev.modularkit.core.setting.Setting;
import dev.modularkit.gui.component.BooleanComponent;
import dev.modularkit.gui.component.ColorComponent;
import dev.modularkit.gui.component.Component;
import dev.modularkit.gui.component.DoubleSliderComponent;
import dev.modularkit.gui.component.EnumComponent;
import dev.modularkit.gui.component.IntSliderComponent;
import dev.modularkit.gui.component.KeybindComponent;
import dev.modularkit.gui.component.SliderComponent;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Fila de un modulo dentro de un panel, con su lista de ajustes desplegable.
 *
 * <p>Interaccion: clic izquierdo activa o desactiva el modulo, clic derecho
 * despliega sus ajustes.
 */
public final class ModuleButton {

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private final Module module;
    private final List<Component> components = new ArrayList<>();

    private boolean expanded;

    private int x;
    private int y;
    private int width;

    public ModuleButton(Module module) {
        this.module = module;

        for (Setting<?> setting : module.getSettings()) {
            Component component = createComponent(setting);
            if (component != null) components.add(component);
        }
    }

    /**
     * Elige el componente visual adecuado para cada tipo de ajuste. Al anadir un
     * tipo de {@link Setting} nuevo, este es el unico sitio que hay que ampliar.
     */
    private static Component createComponent(Setting<?> setting) {
        if (setting instanceof BooleanSetting bool) return new BooleanComponent(bool);
        if (setting instanceof DoubleSetting number) return new DoubleSliderComponent(number);
        if (setting instanceof IntSetting number) return new IntSliderComponent(number);
        if (setting instanceof EnumSetting<?> options) return new EnumComponent(options);
        if (setting instanceof ColorSetting color) return new ColorComponent(color);
        if (setting instanceof KeybindSetting keybind) return new KeybindComponent(keybind);

        return null;
    }

    public Module getModule() {
        return module;
    }

    public boolean isExpanded() {
        return expanded;
    }

    public int getHeight() {
        int height = Theme.ROW_HEIGHT;
        if (!expanded) return height;

        for (Component component : components) {
            if (component.isVisible()) height += component.getHeight();
        }
        return height;
    }

    public void setBounds(int x, int y, int width) {
        this.x = x;
        this.y = y;
        this.width = width;
    }

    public void render(DrawContext context, int mouseX, int mouseY) {
        boolean rowHovered = mouseX >= x && mouseX <= x + width
                && mouseY >= y && mouseY <= y + Theme.ROW_HEIGHT;

        context.fill(x, y, x + width, y + Theme.ROW_HEIGHT,
                rowHovered ? Theme.ROW_HOVER.argb() : Theme.ROW.argb());

        // Barra de acento a la izquierda cuando el modulo esta activo.
        if (module.isEnabled()) {
            context.fill(x, y, x + 2, y + Theme.ROW_HEIGHT, Theme.ACCENT.argb());
        }

        int textY = y + (Theme.ROW_HEIGHT - mc.textRenderer.fontHeight) / 2;
        context.drawText(mc.textRenderer, module.getName(), x + 6, textY,
                module.isEnabled() ? Theme.TEXT.argb() : Theme.TEXT_MUTED.argb(), false);

        // Indicador de desplegable.
        if (!components.isEmpty()) {
            String marker = expanded ? "-" : "+";
            context.drawText(mc.textRenderer, marker,
                    x + width - mc.textRenderer.getWidth(marker) - 4, textY,
                    Theme.TEXT_MUTED.argb(), false);
        }

        if (!expanded) return;

        context.fill(x, y + Theme.ROW_HEIGHT, x + width, y + getHeight(),
                Theme.ROW_EXPANDED.argb());

        int componentY = y + Theme.ROW_HEIGHT;
        for (Component component : components) {
            if (!component.isVisible()) continue;

            component.setBounds(x + Theme.INDENT, componentY, width - Theme.INDENT * 2);
            component.render(context, mouseX, mouseY);
            componentY += component.getHeight();
        }
    }

    /**
     * @return true si el clic se consume aqui
     */
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        boolean onRow = mouseX >= x && mouseX <= x + width
                && mouseY >= y && mouseY <= y + Theme.ROW_HEIGHT;

        if (onRow) {
            if (button == 0) {
                module.toggle();
                return true;
            }
            if (button == 1 && !components.isEmpty()) {
                expanded = !expanded;
                return true;
            }
            return false;
        }

        if (!expanded) return false;

        for (Component component : components) {
            if (component.isVisible() && component.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }
        return false;
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {
        for (Component component : components) {
            component.mouseReleased(mouseX, mouseY, button);
        }
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!expanded) return false;

        for (Component component : components) {
            if (component.isVisible() && component.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
        }
        return false;
    }

    /** Propaga el arrastre en curso a los componentes que lo soportan. */
    public void tickDrag(double mouseX) {
        if (!expanded) return;

        for (Component component : components) {
            if (component instanceof SliderComponent slider) {
                slider.tickDrag(mouseX);
            } else if (component instanceof ColorComponent color) {
                color.tickDrag(mouseX);
            }
        }
    }

    /** True si algun componente esta capturando el raton. */
    public boolean isCapturingMouse() {
        for (Component component : components) {
            if (component instanceof SliderComponent slider && slider.isDragging()) return true;
            if (component instanceof ColorComponent color && color.isDragging()) return true;
        }
        return false;
    }
}
