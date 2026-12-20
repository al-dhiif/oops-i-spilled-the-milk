package com.oops.entity;

import com.oops.core.Assets;
import com.oops.core.GameState;
import com.oops.core.GameContext;
import com.oops.data.ResourceType;
import com.oops.scene.GameScene;
import java.util.Random;
import javafx.scene.paint.Color;

/** Milki si sapi. Berjalan santai di farm; klik → menu aksi (elus, beri makan, perah). */
public class Cow extends SpriteEntity {

    private enum Mode { IDLE, WALK, EAT, HUG }

    /** Kecepatan jalan rata-rata (px/detik). */
    private static final double WALK_SPEED = 38;
    /** Rentang kedalaman ladang relatif terhadap posisi awal (negatif = lebih jauh dari kamera). */
    private static final double DEPTH_MIN = -6;
    private static final double DEPTH_MAX = 28;

    private final Random rnd = new Random();
    private final double minX;
    private final double maxX;
    private final double homeY;
    private Mode mode = Mode.IDLE;
    private double modeTimer = 2;
    private double startX;
    private double startY;
    private double ctrlX;
    private double ctrlY;
    private double walkTarget;
    private double walkTargetY;
    private double walkDuration = 1;
    private double walkProgress;
    private double stepPhase;
    private double time;
    private boolean facingLeft;
    private boolean held;

    public Cow(GameContext ctx, double x, double baseY, double minX, double maxX) {
        super(ctx, Assets.COW_IDLE, x, baseY, 170, 250, Color.web("#f5f5f5"), "Milki");
        this.minX = minX;
        this.maxX = maxX;
        this.homeY = baseY;
    }

    @Override
    public boolean isClickable() {
        return true;
    }

    @Override
    public Marker marker() {
        return Marker.ARROW;
    }

    @Override
    public String hoverText() {
        return "Milki (" + ctx.state().cowMoodText() + ")";
    }

    @Override
    public void onClick(GameScene scene) {
        held = true;
        setMode(Mode.IDLE, 999);
        scene.getHero().moveTo(interactX(scene.getHero().getX()), null);
        GameState s = ctx.state();
        double sx = scene.getCamera().toScreenX(x);
        ctx.ui().actionMenu().showCow(
                s,
                () -> {
                    ctx.ui().hud().toast(s.petCow());
                    setMode(Mode.HUG, 1.6);
                },
                () -> {
                    boolean had = s.getResource(ResourceType.GRASS) > 0 && s.getCowFullness() < 100;
                    ctx.ui().hud().toast(s.feedCow());
                    if (had) {
                        setMode(Mode.EAT, 2.2);
                    }
                },
                () -> ctx.ui().hud().toast(s.milkCow()),
                sx, baseY - height() - 10,
                () -> {
                    held = false;
                    setMode(Mode.IDLE, 1.5);
                });
    }

    private void setMode(Mode m, double duration) {
        mode = m;
        modeTimer = duration;
    }

    /** Mulai berjalan ke titik acak di ladang lewat jalur melengkung (bukan garis lurus). */
    private void startWalk() {
        // Tujuan cukup jauh agar langkahnya terlihat, tapi tetap di dalam pagar.
        double tx;
        do {
            tx = minX + rnd.nextDouble() * (maxX - minX);
        } while (Math.abs(tx - x) < 120 && maxX - minX > 300);
        double ty = homeY + DEPTH_MIN + rnd.nextDouble() * (DEPTH_MAX - DEPTH_MIN);
        startX = x;
        startY = baseY;
        walkTarget = tx;
        walkTargetY = ty;
        // Titik kendali digeser tegak lurus arah jalan → lintasan berbentuk busur.
        double bend = (rnd.nextBoolean() ? 1 : -1) * (25 + rnd.nextDouble() * 35);
        ctrlX = (startX + tx) / 2;
        ctrlY = Math.max(homeY + DEPTH_MIN, Math.min(homeY + DEPTH_MAX, (startY + ty) / 2 + bend));
        double len = Math.hypot(tx - startX, ty - startY) + Math.abs(bend) * 0.5;
        walkDuration = Math.max(1.5, len / WALK_SPEED);
        walkProgress = 0;
        setMode(Mode.WALK, walkDuration + 1);
    }

    private void stepWalk(double dt) {
        walkProgress = Math.min(1, walkProgress + dt / walkDuration);
        // smoothstep: mulai pelan, cepat di tengah, melambat sebelum berhenti
        double u = walkProgress;
        double t = u * u * (3 - 2 * u);
        double a = (1 - t) * (1 - t);
        double b = 2 * (1 - t) * t;
        double c = t * t;
        double nx = a * startX + b * ctrlX + c * walkTarget;
        double ny = a * startY + b * ctrlY + c * walkTargetY;
        if (Math.abs(nx - x) > 0.05) {
            facingLeft = nx < x;
        }
        x = nx;
        baseY = ny;
        stepPhase += dt * 8;
        if (walkProgress >= 1) {
            setMode(Mode.IDLE, 2 + rnd.nextDouble() * 3);
        }
    }

    @Override
    public void update(double dt) {
        modeTimer -= dt;
        time += dt;
        if (mode == Mode.WALK) {
            stepWalk(dt);
        }
        if (modeTimer <= 0) {
            if (held) {
                setMode(Mode.IDLE, 999);
            } else if (mode == Mode.IDLE && rnd.nextDouble() < 0.6) {
                startWalk();
            } else if (mode == Mode.IDLE) {
                setMode(Mode.EAT, 2.5);
            } else {
                setMode(Mode.IDLE, 2 + rnd.nextDouble() * 2);
            }
        }
        sprite.setSprite(switch (mode) {
            case IDLE -> Assets.COW_IDLE;
            case WALK -> Assets.COW_WALK;
            case EAT -> Assets.COW_GRASS;
            case HUG -> Assets.COW_HUG;
        });
        sprite.setFlipped(facingLeft);

        // Langkah: badan naik-turun & sedikit bergoyang saat berjalan; napas pelan saat diam.
        if (mode == Mode.WALK) {
            double s = Math.sin(stepPhase);
            // GIF sudah menganimasikan kaki: goyangan badan dibuat tipis agar tidak dobel.
            view.setTranslateY(-Math.abs(s) * 1.2);
            view.setRotate(s * 0.6);
        } else {
            view.setTranslateY(Math.sin(time * 1.6) * 0.8);
            view.setRotate(0);
        }
    }
}
