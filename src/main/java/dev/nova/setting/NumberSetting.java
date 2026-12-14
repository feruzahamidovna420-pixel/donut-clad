package dev.nova.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class NumberSetting extends Setting {
    private final double min;
    private final double max;
    private final double step;
    private double value;

    public NumberSetting(String name, double min, double max, double step, double value) {
        super(name);
        this.min = min;
        this.max = max;
        this.step = step;
        this.value = clamp(value);
    }

    public double get() {
        return value;
    }

    public int getInt() {
        return (int) Math.round(value);
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public void set(double v) {
        value = clamp(v);
    }

    /** ratio 0..1 -> value, rounded to step. */
    public void setFromRatio(double ratio) {
        double r = Math.max(0.0, Math.min(1.0, ratio));
        double raw = min + (max - min) * r;
        if (step > 0) {
            raw = Math.round(raw / step) * step;
        }
        value = clamp(raw);
    }

    public double ratio() {
        return (value - min) / (max - min);
    }

    private double clamp(double v) {
        return Math.max(min, Math.min(max, v));
    }

    @Override
    public JsonElement save() {
        return new JsonPrimitive(value);
    }

    @Override
    public void load(JsonElement element) {
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
            value = clamp(element.getAsDouble());
        }
    }
}
