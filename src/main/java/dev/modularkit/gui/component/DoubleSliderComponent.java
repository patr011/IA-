package dev.modularkit.gui.component;

import dev.modularkit.core.setting.DoubleSetting;

/** Slider para un {@link DoubleSetting}. */
public final class DoubleSliderComponent extends SliderComponent {

    private final DoubleSetting setting;

    /** Decimales a mostrar, deducidos del step del ajuste. */
    private final int decimals;

    public DoubleSliderComponent(DoubleSetting setting) {
        this.setting = setting;
        this.decimals = setting.getStep() >= 1.0 ? 0 : (setting.getStep() >= 0.1 ? 1 : 2);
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
        return String.format("%." + decimals + "f", setting.getValue());
    }
}
