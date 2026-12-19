package com.oops.core;

import com.oops.scene.GameScene;
import javafx.animation.FadeTransition;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/** Mengatur scene aktif (Farm ↔ Travel) dengan transisi fade hitam. UI global berada di atas scene. */
public class SceneManager {

    private static final Duration FADE = Duration.millis(350);

    private final StackPane root = new StackPane();
    private final Pane sceneHolder = new Pane();
    private final Rectangle fader;
    private Node uiLayer;

    private GameScene current;
    private boolean transitioning;

    public SceneManager(double width, double height) {
        sceneHolder.setPrefSize(width, height);
        Rectangle clip = new Rectangle(width, height);
        sceneHolder.setClip(clip);
        fader = new Rectangle(width, height, Color.BLACK);
        fader.setOpacity(0);
        fader.setMouseTransparent(true);
        root.getChildren().addAll(sceneHolder, fader);
    }

    public StackPane getRoot() {
        return root;
    }

    public void setUiLayer(Node ui) {
        if (uiLayer != null) {
            root.getChildren().remove(uiLayer);
        }
        uiLayer = ui;
        // urutan: scene, UI, fader
        root.getChildren().add(root.getChildren().indexOf(fader), ui);
    }

    public GameScene getCurrent() {
        return current;
    }

    public boolean isTransitioning() {
        return transitioning;
    }

    /**
     * Pindah ke scene {@code next}. {@code beforeEnter} dijalankan saat layar hitam
     * (mis. memuat lokasi baru pada TravelScene yang sama).
     */
    public void switchTo(GameScene next, Runnable beforeEnter) {
        if (transitioning) {
            return;
        }
        if (current == null) {
            if (beforeEnter != null) {
                beforeEnter.run();
            }
            install(next);
            return;
        }
        transitioning = true;
        fader.setMouseTransparent(false);
        FadeTransition out = new FadeTransition(FADE, fader);
        out.setToValue(1);
        out.setOnFinished(e -> {
            current.onExit();
            if (beforeEnter != null) {
                beforeEnter.run();
            }
            install(next);
            FadeTransition in = new FadeTransition(FADE, fader);
            in.setToValue(0);
            in.setOnFinished(e2 -> {
                transitioning = false;
                fader.setMouseTransparent(true);
            });
            in.play();
        });
        out.play();
    }

    /** Fade ke hitam, jalankan {@code mid}, lalu fade kembali; {@code after} setelah selesai. */
    public void fadeThrough(Runnable mid, Runnable after) {
        if (transitioning) {
            return;
        }
        transitioning = true;
        fader.setMouseTransparent(false);
        FadeTransition out = new FadeTransition(FADE.multiply(2), fader);
        out.setToValue(1);
        out.setOnFinished(e -> {
            if (mid != null) {
                mid.run();
            }
            FadeTransition in = new FadeTransition(FADE.multiply(2), fader);
            in.setToValue(0);
            in.setOnFinished(e2 -> {
                transitioning = false;
                fader.setMouseTransparent(true);
                if (after != null) {
                    after.run();
                }
            });
            in.play();
        });
        out.play();
    }

    private void install(GameScene next) {
        sceneHolder.getChildren().setAll(next.getRoot());
        current = next;
        next.onEnter();
    }

    public void update(double dt) {
        if (current != null) {
            current.update(dt);
        }
    }
}
