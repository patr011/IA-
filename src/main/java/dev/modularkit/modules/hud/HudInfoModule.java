package dev.modularkit.modules.hud;

import java.util.ArrayList;
import java.util.List;

import dev.modularkit.core.event.Subscribe;
import dev.modularkit.core.event.events.RenderHudEvent;
import dev.modularkit.core.module.Category;
import dev.modularkit.core.module.Module;
import dev.modularkit.core.setting.BooleanSetting;
import dev.modularkit.core.setting.ColorSetting;
import dev.modularkit.core.setting.EnumSetting;
import dev.modularkit.core.setting.IntSetting;
import dev.modularkit.utils.Color;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

/**
 * Panel de informacion sobre el HUD: FPS, coordenadas y orientacion.
 *
 * <p>Sirve tambien como plantilla de modulo de HUD: muestra como suscribirse a
 * {@link RenderHudEvent}, como declarar ajustes de varios tipos y como colocar
 * texto respetando una esquina configurable.
 */
public final class HudInfoModule extends Module {

    /** Esquina de anclaje del panel. */
    public enum Anchor {
        ARRIBA_IZQUIERDA,
        ARRIBA_DERECHA,
        ABAJO_IZQUIERDA,
        ABAJO_DERECHA
    }

    private final BooleanSetting showFps = register(new BooleanSetting(
            "FPS", "Muestra los fotogramas por segundo", true));

    private final BooleanSetting showCoords = register(new BooleanSetting(
            "Coordenadas", "Muestra la posicion del jugador", true));

    private final BooleanSetting showDirection = register(new BooleanSetting(
            "Direccion", "Muestra el punto cardinal al que miras", true));

    private final EnumSetting<Anchor> anchor = register(new EnumSetting<>(
            "Posicion", "Esquina de la pantalla donde se dibuja el panel",
            Anchor.ARRIBA_IZQUIERDA));

    private final IntSetting marginX = register(new IntSetting(
            "Margen X", "Separacion horizontal respecto al borde", 4, 0, 100));

    private final IntSetting marginY = register(new IntSetting(
            "Margen Y", "Separacion vertical respecto al borde", 4, 0, 100));

    private final ColorSetting textColor = register(new ColorSetting(
            "Color", "Color del texto", Color.WHITE));

    private final BooleanSetting shadow = register(new BooleanSetting(
            "Sombra", "Dibuja el texto con sombra", true));

    public HudInfoModule() {
        super("Info HUD", "Informacion basica en pantalla", Category.HUD);
    }

    @Subscribe
    public void onRenderHud(RenderHudEvent event) {
        if (!inGame()) return;

        List<String> lines = buildLines();
        if (lines.isEmpty()) return;

        DrawContext context = event.getContext();
        int lineHeight = mc.textRenderer.fontHeight + 2;

        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        boolean right = anchor.getValue() == Anchor.ARRIBA_DERECHA
                || anchor.getValue() == Anchor.ABAJO_DERECHA;
        boolean bottom = anchor.getValue() == Anchor.ABAJO_IZQUIERDA
                || anchor.getValue() == Anchor.ABAJO_DERECHA;

        int blockHeight = lines.size() * lineHeight;
        int y = bottom
                ? screenHeight - marginY.getValue() - blockHeight
                : marginY.getValue();

        int color = textColor.getValue().argb();

        for (String line : lines) {
            int x = right
                    ? screenWidth - marginX.getValue() - mc.textRenderer.getWidth(line)
                    : marginX.getValue();

            context.drawText(mc.textRenderer, line, x, y, color, shadow.getValue());
            y += lineHeight;
        }
    }

    private List<String> buildLines() {
        List<String> lines = new ArrayList<>();

        if (showFps.getValue()) {
            lines.add(mc.getCurrentFps() + " FPS");
        }

        if (showCoords.getValue() && mc.player != null) {
            lines.add(String.format("XYZ %.1f  %.1f  %.1f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        }

        if (showDirection.getValue() && mc.player != null) {
            lines.add("Mirando " + cardinalDirection(mc.player.getYaw()));
        }

        return lines;
    }

    /** Traduce el yaw del jugador al punto cardinal correspondiente. */
    private String cardinalDirection(float yaw) {
        // wrapDegrees deja el angulo en (-180, 180]; el offset de 45 grados hace
        // que cada cuadrante de 90 caiga limpio en un cardinal.
        int quadrant = MathHelper.floor((MathHelper.wrapDegrees(yaw) + 180.0f + 45.0f) / 90.0f) & 3;

        return switch (quadrant) {
            case 0 -> "Norte (-Z)";
            case 1 -> "Este (+X)";
            case 2 -> "Sur (+Z)";
            default -> "Oeste (-X)";
        };
    }
}
