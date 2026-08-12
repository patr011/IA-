package dev.modularkit.gui.component;

import dev.modularkit.ModularKit;
import dev.modularkit.core.setting.KeybindSetting;
import dev.modularkit.gui.Theme;

import net.minecraft.client.gui.DrawContext;

/**
 * Asignacion de tecla. Al hacer clic el componente queda a la escucha y la
 * siguiente tecla pulsada se guarda; Escape cancela y Supr deja el modulo sin
 * tecla.
 *
 * <p>La captura real la hace {@code KeybindManager} desde el bus de eventos,
 * porque necesita interceptar la tecla antes que el juego.
 */
public final class KeybindComponent extends Component {

    private final KeybindSetting setting;

    public KeybindComponent(KeybindSetting setting) {
        this.setting = setting;
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY) {
        boolean hovered = isHovered(mouseX, mouseY);
        boolean listening = setting.isListening();

        String value = listening ? "Pulsa una tecla..." : setting.getKeyName();

        drawLabelAndValue(context, setting.getName(), value,
                hovered || listening ? Theme.TEXT.argb() : Theme.TEXT_MUTED.argb(),
                listening ? Theme.LISTENING.argb() : Theme.ACCENT.argb());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || !isHovered(mouseX, mouseY)) return false;

        if (setting.isListening()) {
            ModularKit.getKeybindManager().cancelListening();
        } else {
            ModularKit.getKeybindManager().startListening(setting);
        }
        return true;
    }
}
