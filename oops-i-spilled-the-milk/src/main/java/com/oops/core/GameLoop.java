package com.oops.core;

import java.util.function.DoubleConsumer;
import javafx.animation.AnimationTimer;

/** Game loop berbasis AnimationTimer dengan delta time (detik). Logika tidak bergantung FPS. */
public class GameLoop extends AnimationTimer {

    /** Batas dt agar lonjakan (mis. jendela di-drag) tidak membuat entity "teleport". */
    private static final double MAX_DT = 0.05;

    private final DoubleConsumer onUpdate;
    private long lastNanos = -1;

    public GameLoop(DoubleConsumer onUpdate) {
        this.onUpdate = onUpdate;
    }

    @Override
    public void handle(long now) {
        if (lastNanos < 0) {
            lastNanos = now;
            return;
        }
        double dt = (now - lastNanos) / 1_000_000_000.0;
        lastNanos = now;
        onUpdate.accept(Math.min(dt, MAX_DT));
    }

    @Override
    public void stop() {
        super.stop();
        lastNanos = -1;
    }
}
