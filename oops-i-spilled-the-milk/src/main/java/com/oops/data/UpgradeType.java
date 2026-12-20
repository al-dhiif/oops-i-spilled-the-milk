package com.oops.data;

/** Jenis upgrade. */
public enum UpgradeType {
    BARN("Kandang"),
    BIKE("Sepeda");

    private final String displayName;

    UpgradeType(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
