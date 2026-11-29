package com.zyrod.client.module;

public abstract class Setting<T> {
    public final String name;
    protected T value;

    protected Setting(String name, T value) {
        this.name = name;
        this.value = value;
    }

    public T get() { return value; }
    public void set(T value) { this.value = value; }

    public static class Bool extends Setting<Boolean> {
        public Bool(String name, boolean value) { super(name, value); }
        public void toggle() { value = !value; }
    }

    public static class Number extends Setting<Double> {
        public final double min, max, step;

        public Number(String name, double value, double min, double max, double step) {
            super(name, value);
            this.min = min;
            this.max = max;
            this.step = step;
        }

        @Override
        public void set(Double v) {
            double clamped = Math.max(min, Math.min(max, v));
            value = Math.round(clamped / step) * step;
        }

        public float getFloat() { return value.floatValue(); }
    }
}
