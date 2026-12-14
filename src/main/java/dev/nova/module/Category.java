package dev.nova.module;

public enum Category {
    ESP("ESP"),
    AUTO("AUTO"),
    HUD("HUD"),
    MOVEMENT("Movement");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
