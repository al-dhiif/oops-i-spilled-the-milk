package com.oops;

import javafx.application.Application;

/**
 * Entry point utama (mainClass di pom.xml).
 * Sengaja TIDAK extends Application supaya aplikasi bisa berjalan di classpath tanpa module path.
 */
public final class MainApp {

    private MainApp() {
    }

    public static void main(String[] args) {
        Application.launch(MilkiApp.class, args);
    }
}
