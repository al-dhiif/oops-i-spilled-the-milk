package com.oops.core;

import java.util.EnumSet;
import java.util.Set;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

/** Status tombol keyboard yang sedang ditekan. Dibaca tiap frame oleh game loop. */
public final class Input {

    private static final Set<KeyCode> DOWN = EnumSet.noneOf(KeyCode.class);

    private Input() {
    }

    /** Pasang listener ke scene JavaFX. Panggil sekali setelah Scene dibuat. */
    public static void attach(Scene scene, Stage stage) {
        // Event filter: tetap tercatat walau fokus ada di tombol/teks UI (tidak di-consume).
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> DOWN.add(e.getCode()));
        scene.addEventFilter(KeyEvent.KEY_RELEASED, e -> DOWN.remove(e.getCode()));
        // Jendela kehilangan fokus (alt-tab) → lepas semua tombol agar hero tidak jalan sendiri.
        stage.focusedProperty().addListener((obs, was, focused) -> {
            if (!focused) {
                DOWN.clear();
            }
        });
    }

    public static boolean isDown(KeyCode code) {
        return DOWN.contains(code);
    }

    /** -1 = kiri (← / A), 1 = kanan (→ / D), 0 = tidak ada atau keduanya ditekan. */
    public static int horizontal() {
        int dir = 0;
        if (isDown(KeyCode.LEFT) || isDown(KeyCode.A)) {
            dir--;
        }
        if (isDown(KeyCode.RIGHT) || isDown(KeyCode.D)) {
            dir++;
        }
        return dir;
    }
}
