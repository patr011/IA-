package dev.modularkit.gui.component;

import dev.modularkit.core.setting.BooleanSetting;
import dev.modularkit.gui.Theme;

import net.minecraft.client.gui.DrawContext;

/** Interruptor para un {@link BooleanSetting}. */
public final class BooleanComponent extends Component {

    private final BooleanSetting setting;

    public BooleanComponent(BooleanSetting setting) {
        this.setting = setting;
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY) {
        boolean hovered = isHovered(mouseX, mouseY);
        boolean on = setting.getValue();

        drawLabelAndValue(context, setting.getName(), "",
                hovered ? Theme.TEXT.argb() : Theme.TEXT_MUTED.argb(),
                Theme.TEXT_MUTED.argb());

        // Interruptor: pista redondeada simulada con dos rectangulos y un punto
        // que se desplaza segun el estado.
        int trackWidth = 14;
        int trackHeight = 7;
        int trackX = x + width - trackWidth - 3;
        int trackY = y + (Theme.COMPONENT_HEIGHT - trackHeight) / 2;

        context.fill(trackX, trackY, trackX + trackWidth, trackY + trackHeight,
                on ? Theme.ACCENT.withAlpha(160).argb() : Theme.SLIDER_TRACK.argb());

        int knobSize = 5;
        int knobX = on ? trackX + trackWidth - knobSize - 1 : trackX + 1;
        int knobY = trackY + 1;

        context.fill(knobX, knobY, knobX + knobSize, knobY + knobSize,
                on ? Theme.ACCENT.argb() : Theme.TEXT_MUTED.argb());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || !isHovered(mouseX, mouseY)) return false;

        setting.toggle();
        return true;
    }
}
