package com.oops.core;

import java.util.HashMap;
import java.util.Map;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

/**
 * BGM per scene dengan crossfade. Mendukung "overlay" track (mis. musik dialog) yang
 * kemudian dikembalikan ke track scene. Semua kegagalan media diabaikan (tidak crash).
 */
public class AudioManager {

    private static final double VOLUME = 0.45;
    private static final Duration FADE = Duration.millis(900);

    private final AssetManager assets;
    private final Map<String, Media> mediaCache = new HashMap<>();
    private boolean disabled;

    private MediaPlayer current;
    private String currentTrack;
    private String sceneTrack;
    private String overlayTrack;

    public AudioManager(AssetManager assets) {
        this.assets = assets;
        // volume musik dari panel Settings langsung berlaku pada track yang sedang diputar
        Settings.get().addListener(() -> {
            if (current != null) {
                current.setVolume(targetVolume());
            }
        });
    }

    private static double targetVolume() {
        return VOLUME * Settings.get().musicVolume();
    }

    /** Set musik latar scene (Farm/Plains/Seaside/Forest). */
    public void setSceneTrack(String track) {
        sceneTrack = track;
        if (overlayTrack == null) {
            crossfadeTo(track);
        }
    }

    /** Musik sementara (dialog/istirahat). */
    public void pushOverlay(String track) {
        overlayTrack = track;
        crossfadeTo(track);
    }

    public void popOverlay() {
        if (overlayTrack == null) {
            return;
        }
        overlayTrack = null;
        crossfadeTo(sceneTrack);
    }

    private void crossfadeTo(String track) {
        if (disabled || track == null || track.equals(currentTrack)) {
            return;
        }
        MediaPlayer next = createPlayer(track);
        MediaPlayer old = current;
        current = next;
        currentTrack = track;
        if (old != null) {
            fade(old, 0, () -> {
                old.stop();
                old.dispose();
            });
        }
        if (next != null) {
            next.setVolume(0);
            next.setCycleCount(MediaPlayer.INDEFINITE);
            next.play();
            fade(next, targetVolume(), null);
        }
    }

    private MediaPlayer createPlayer(String track) {
        try {
            Media media = mediaCache.get(track);
            if (media == null) {
                String url = assets.mediaUrl(track);
                if (url == null) {
                    return null;
                }
                media = new Media(url);
                mediaCache.put(track, media);
            }
            MediaPlayer player = new MediaPlayer(media);
            player.setOnError(() -> System.err.println("[AudioManager] Error media: " + player.getError()));
            return player;
        } catch (RuntimeException | LinkageError e) {
            // Mis. codec/platform media tidak tersedia: matikan audio, game tetap jalan.
            System.err.println("[AudioManager] Audio dinonaktifkan: " + e.getMessage());
            disabled = true;
            return null;
        }
    }

    private void fade(MediaPlayer player, double target, Runnable onDone) {
        Timeline t = new Timeline(new KeyFrame(FADE, new KeyValue(player.volumeProperty(), target)));
        if (onDone != null) {
            t.setOnFinished(e -> onDone.run());
        }
        t.play();
    }

    public void shutdown() {
        if (current != null) {
            try {
                current.stop();
                current.dispose();
            } catch (RuntimeException ignored) {
                // abaikan saat keluar
            }
        }
    }
}
