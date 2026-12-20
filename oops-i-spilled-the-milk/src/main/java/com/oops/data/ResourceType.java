package com.oops.data;

import javafx.scene.paint.Color;

/** Resource yang bisa dipanen dengan klik. */
public enum ResourceType {
    GRASS("Rumput", Color.web("#6cbf4a")),
    MUSHROOM("Jamur", Color.web("#d9534f")),
    SHELL("Kerang", Color.web("#f4a6c0")),
    FISH("Ikan", Color.web("#4a90d9"));

    private final String displayName;
    private final Color color;

    ResourceType(String displayName, Color color) {
        this.displayName = displayName;
        this.color = color;
    }

    public String displayName() {
        return displayName;
    }

    public Color color() {
        return color;
    }
}
