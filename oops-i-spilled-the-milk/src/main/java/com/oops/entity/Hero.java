package com.oops.entity;

import com.oops.core.Assets;
import com.oops.core.GameContext;
import javafx.scene.paint.Color;

/**
 * Pemain bersepeda. Bergerak ke posisi X yang diklik (move-to-X) atau dengan panah ←/→ / A-D,
 * dengan kecepatan sesuai level sepeda.
 * State sprite: Pedaling / Tired (muatan penuh, kosmetik) / Resources / Delivery.
 */
public class Hero extends SpriteEntity {

    private static final String[] DELIVERY_FRAMES = {
        Assets.HERO_DELIVERY_1, Assets.HERO_DELIVERY_2, Assets.HERO_DELIVERY_3
    };

    private enum Pose { DEFAULT, RESOURCES, DELIVERY }

    /** Percepatan = kecepatan maks × faktor ini per detik (≈0,3 dtk untuk mencapai kecepatan penuh). */
    private static final double ACCEL_FACTOR = 3.5;
    /** Kecepatan minimum saat mengerem agar tidak merayap terlalu lama di ujung. */
    private static final double MIN_SPEED = 40;

    private double speed;
    /** Arah dari keyboard: -1 kiri, 0 tidak ditekan, 1 kanan. */
    private int inputDir;

    private double minX;
    private double maxX;
    private Double targetX;
    private Runnable onArrive;
    private boolean facingLeft;
    private Pose pose = Pose.DEFAULT;
    private double poseTimer;
    private double time;

    public Hero(GameContext ctx, double x, double baseY) {
        super(ctx, Assets.HERO_IDLE, x, baseY, 118, 120, Color.web("#ff8a5c"), "Hero");
        sprite.setMouseTransparent(true);
    }

    public void setBounds(double minX, double maxX) {
        this.minX = minX;
        this.maxX = maxX;
    }

    public void teleport(double newX) {
        x = clampX(newX);
        targetX = null;
        onArrive = null;
        speed = 0;
        layout();
    }

    /** Bergerak ke X; {@code arrive} dijalankan sekali saat sampai (boleh null). */
    public void moveTo(double tx, Runnable arrive) {
        targetX = clampX(tx);
        onArrive = arrive;
        if (Math.abs(targetX - x) < 2) {
            arriveNow();
        }
    }

    /**
     * Arah dari keyboard (-1, 0, 1), dipanggil tiap frame oleh scene.
     * Saat tombol mulai ditekan, tujuan klik mouse yang sedang berjalan dibatalkan.
     */
    public void setInputDir(int dir) {
        if (dir != 0 && dir != inputDir) {
            targetX = null;
            onArrive = null;
        }
        inputDir = dir;
    }

    public boolean isMoving() {
        return targetX != null || speed > 0;
    }

    public void showResourcesPose() {
        pose = Pose.RESOURCES;
        poseTimer = 0.9;
    }

    public void showDeliveryPose() {
        pose = Pose.DELIVERY;
        poseTimer = 1.5;
    }

    @Override
    public void update(double dt) {
        time += dt;
        double max = ctx.state().heroSpeed();
        double accel = max * ACCEL_FACTOR;
        if (inputDir != 0) {
            // Keyboard: percepat halus selama tombol ditahan.
            if ((inputDir < 0) != facingLeft) {
                speed = 0; // berbalik arah: mulai lagi dari diam
            }
            facingLeft = inputDir < 0;
            speed = Math.min(max, speed + accel * dt);
            moveFree((facingLeft ? -1 : 1) * speed * dt);
        } else if (targetX != null) {
            double dist = Math.abs(targetX - x);
            double dir = Math.signum(targetX - x);
            if (dir != 0 && (dir < 0) != facingLeft) {
                speed = 0; // berbalik arah: mulai lagi dari diam
            }
            facingLeft = dir < 0;
            // Percepat halus, lalu perlambat menjelang tujuan (v^2 = 2·a·s) agar berhenti tanpa sentakan.
            double brakeSpeed = Math.sqrt(2 * accel * dist);
            speed = Math.min(Math.min(max, speed + accel * dt), Math.max(MIN_SPEED, brakeSpeed));
            double step = speed * dt;
            ctx.state().addDistance(Math.min(step, dist));
            if (dist <= step || dist < 0.5) {
                x = targetX;
                speed = 0;
                arriveNow();
            } else {
                x += dir * step;
            }
        } else if (speed > 0) {
            // Tombol dilepas: meluncur lalu berhenti dalam ±0,3 detik, tanpa sentakan.
            speed = Math.max(0, speed - accel * dt);
            moveFree((facingLeft ? -1 : 1) * speed * dt);
        }
        if (poseTimer > 0) {
            poseTimer -= dt;
            if (poseTimer <= 0) {
                pose = Pose.DEFAULT;
            }
        }
        sprite.setSprite(currentFrame());
        sprite.setFlipped(facingLeft);
    }

    private String currentFrame() {
        String frame = switch (pose) {
            case RESOURCES -> Assets.HERO_RESOURCES;
            case DELIVERY -> DELIVERY_FRAMES[(int) (time * 4) % DELIVERY_FRAMES.length];
            // Bergerak: GIF mengayuh. Diam: gambar statis (lelah bila muatan penuh).
            case DEFAULT -> isMoving() ? Assets.HERO_PEDALING
                    : ctx.state().isCargoFull() ? Assets.HERO_TIRED : Assets.HERO_IDLE;
        };
        return ctx.state().getGender() == com.oops.core.GameState.Gender.MALE ? Assets.forLay(frame) : frame;
    }

    private void arriveNow() {
        targetX = null;
        Runnable r = onArrive;
        onArrive = null;
        if (r != null) {
            r.run();
        }
    }

    /** Geser bebas (keyboard / meluncur), berhenti di ujung peta. */
    private void moveFree(double step) {
        double nx = clampX(x + step);
        if (nx != x + step) {
            speed = 0; // menabrak batas
        }
        ctx.state().addDistance(Math.abs(nx - x));
        x = nx;
    }

    private double clampX(double v) {
        if (maxX <= minX) {
            return v;
        }
        return Math.max(minX, Math.min(maxX, v));
    }
}
