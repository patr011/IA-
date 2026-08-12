package dev.modularkit.gui.component;

import dev.modularkit.core.setting.EnumSetting;
import dev.modularkit.gui.Theme;

import net.minecraft.client.gui.DrawContext;

/**
 * Selector para un {@link EnumSetting}. Clic izquierdo avanza a la siguiente
 * opcion, clic derecho retrocede.
 */
public final class EnumComponent extends Component {

    private final EnumSetting<?> setting;

    public EnumComponent(EnumSetting<?> setting) {
        this.setting = setting;
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY) {
        boolean hovered = isHovered(mouseX, mouseY);

        drawLabelAndValue(context, setting.getName(), prettify(setting.getValue().name()),
                hovered ? Theme.TEXT.argb() : Theme.TEXT_MUTED.argb(),
                Theme.ACCENT.argb());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isHovered(mouseX, mouseY)) return false;

        if (button == 0) {
            setting.cycle();
            return true;
        }
        if (button == 1) {
            setting.cycleBack();
            return true;
        }

        return false;
    }

    /** Convierte {@code ARRIBA_IZQUIERDA} en {@code Arriba izquierda}. */
    private static String prettify(String enumName) {
        String lower = enumName.toLowerCase().replace('_', ' ');
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}
