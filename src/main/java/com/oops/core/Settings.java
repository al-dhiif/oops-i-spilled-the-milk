package com.oops.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Pengaturan pemain (panel Settings): volume, aksesibilitas, resolusi. Satu instance global,
 * tidak disimpan ke disk (kembali ke default saat game dibuka ulang).
 */
public final class Settings {

    /** Jumlah bar volume (0 = mati, MAX_LEVEL = penuh). */
    public static final int MAX_LEVEL = 3;

    private static final Settings INSTANCE = new Settings();

    private int musicLevel = MAX_LEVEL;
    private int soundLevel = MAX_LEVEL;
    private boolean autoClickAnimals;
    private boolean biggerCursor;
    private final List<Runnable> listeners = new ArrayList<>();

    private Settings() {
    }

    public static Settings get() {
        return INSTANCE;
    }

    public void addListener(Runnable r) {
        listeners.add(r);
    }

    private void changed() {
        listeners.forEach(Runnable::run);
    }

    public int getMusicLevel() {
        return musicLevel;
    }

    /** Pengali volume musik 0..1. */
    public double musicVolume() {
        return musicLevel / (double) MAX_LEVEL;
    }

    public void setMusicLevel(int level) {
        musicLevel = Math.max(0, Math.min(MAX_LEVEL, level));
        changed();
    }

    public int getSoundLevel() {
        return soundLevel;
    }

    /** Pengali volume efek suara 0..1 (untuk efek suara yang ditambahkan nanti). */
    public double soundVolume() {
        return soundLevel / (double) MAX_LEVEL;
    }

    public void setSoundLevel(int level) {
        soundLevel = Math.max(0, Math.min(MAX_LEVEL, level));
        changed();
    }

    /** Arahkan kursor ke hewan sebentar = klik otomatis (tanpa perlu menekan tombol mouse). */
    public boolean isAutoClickAnimals() {
        return autoClickAnimals;
    }

    public void setAutoClickAnimals(boolean on) {
        autoClickAnimals = on;
        changed();
    }

    public boolean isBiggerCursor() {
        return biggerCursor;
    }

    public void setBiggerCursor(boolean on) {
        biggerCursor = on;
        changed();
    }
}
