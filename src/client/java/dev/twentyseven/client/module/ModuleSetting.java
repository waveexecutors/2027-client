package dev.twentyseven.client.module;

import java.util.List;
import java.util.Locale;

public final class ModuleSetting {
    public enum Type { BOOLEAN, NUMBER, MODE }

    private final String id;
    private final String label;
    private final Type type;
    private final double min;
    private final double max;
    private final double step;
    private final List<String> choices;
    private Object value;

    private ModuleSetting(String id, String label, Type type, Object value,
                          double min, double max, double step, List<String> choices) {
        this.id = id;
        this.label = label;
        this.type = type;
        this.value = value;
        this.min = min;
        this.max = max;
        this.step = step;
        this.choices = choices;
    }

    public static ModuleSetting bool(String id, String label, boolean initial) {
        return new ModuleSetting(id, label, Type.BOOLEAN, initial, 0, 1, 1, List.of());
    }

    public static ModuleSetting number(String id, String label, double initial,
                                        double min, double max, double step) {
        return new ModuleSetting(id, label, Type.NUMBER,
                clamp(initial, min, max), min, max, Math.max(0.001, step), List.of());
    }

    public static ModuleSetting mode(String id, String label, String initial, String... choices) {
        List<String> options = List.of(choices);
        String value = options.contains(initial) ? initial : options.getFirst();
        return new ModuleSetting(id, label, Type.MODE, value, 0, 0, 0, options);
    }

    public String id() { return id; }
    public String label() { return label; }
    public Type type() { return type; }
    public boolean boolValue() { return Boolean.TRUE.equals(value); }
    public double numberValue() { return value instanceof Number n ? n.doubleValue() : 0.0; }
    public String modeValue() { return String.valueOf(value); }
    public String rawValue() { return String.valueOf(value); }

    public String displayValue() {
        return switch (type) {
            case BOOLEAN -> boolValue() ? "ON" : "OFF";
            case MODE -> modeValue();
            case NUMBER -> {
                double n = numberValue();
                String formatted = String.format(Locale.ROOT, "%.2f", n);
                while (formatted.contains(".") && formatted.endsWith("0")) formatted = formatted.substring(0, formatted.length() - 1);
                if (formatted.endsWith(".")) formatted = formatted.substring(0, formatted.length() - 1);
                yield formatted;
            }
        };
    }

    public void toggle() {
        if (type == Type.BOOLEAN) value = !boolValue();
        else if (type == Type.MODE) cycle();
    }

    public void adjust(int direction) {
        if (type == Type.NUMBER) value = clamp(numberValue() + step * direction, min, max);
        else if (type == Type.MODE) cycle();
        else toggle();
    }

    public void cycle() {
        if (type != Type.MODE || choices.isEmpty()) return;
        int index = choices.indexOf(modeValue());
        value = choices.get((index + 1 + choices.size()) % choices.size());
    }

    public void setRaw(String raw) {
        try {
            switch (type) {
                case BOOLEAN -> value = Boolean.parseBoolean(raw);
                case MODE -> { if (choices.contains(raw)) value = raw; }
                case NUMBER -> value = clamp(Double.parseDouble(raw), min, max);
            }
        } catch (RuntimeException ignored) { }
    }

    private static double clamp(double n, double min, double max) {
        return Math.max(min, Math.min(max, n));
    }
}
