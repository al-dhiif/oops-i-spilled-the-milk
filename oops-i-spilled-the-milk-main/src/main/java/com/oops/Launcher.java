package com.oops;

/**
 * Alias entry point sesuai CLAUDE.md (kelas biasa, bukan Application).
 * Mendelegasikan ke {@link MainApp}.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        MainApp.main(args);
    }
}
