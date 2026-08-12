package dev.modularkit.gui.component;

import dev.modularkit.core.setting.IntSetting;

/** Slider para un {@link IntSetting}. */
public final class IntSliderComponent extends SliderComponent {

    private final IntSetting setting;

    public IntSliderComponent(IntSetting setting) {
        this.setting = setting;
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }

    @Override
    protected double getRatio() {
        return setting.getRatio();
    }

    @Override
    protected void setRatio(double ratio) {
        setting.setFromRatio(ratio);
    }

    @Override
    protected String getLabel() {
        return setting.getName();
    }

    @Override
    protected String getDisplayValue() {
        return String.valueOf(setting.getValue());
    }
}
