package domain;

import java.util.Arrays;

public enum AllocationMode {
    STRICT("Strict"),
    PARTIAL("Partial");

    private final String label;

    AllocationMode(String label) { this.label = label; }
    public String label() { return label; }

    public static String[] getValues() {
        return Arrays.stream(values()).map(AllocationMode::label).toArray(String[]::new);
    }

    public static AllocationMode fromLabel(String s) {
        if (s == null) throw new IllegalArgumentException("Mode is null");
        String norm = s.trim();
        for (AllocationMode m : values()) {
            if (m.label.equalsIgnoreCase(norm)) return m;
        }
        // Optional: also accept enum names like "STRICT"
        try {
            return valueOf(norm.toUpperCase());
        } catch (IllegalArgumentException ignore) {
            throw new IllegalArgumentException("Unknown allocation mode: " + s);
        }
    }
}
