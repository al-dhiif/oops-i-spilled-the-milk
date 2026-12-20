package com.oops.entity;

import com.oops.core.GameContext;
import com.oops.scene.GameScene;
import javafx.scene.paint.Color;

/** Bangunan/dekor. Bisa diklik bila punya pesan atau aksi. */
public class Prop extends SpriteEntity {

    private final String label;
    private final String clickMessage;
    private final Runnable action;

    public Prop(GameContext ctx, String asset, double x, double baseY, double height, double placeholderWidth,
                Color color, String label, String clickMessage, Runnable action) {
        super(ctx, asset, x, baseY, height, placeholderWidth, color, label);
        this.label = label;
        this.clickMessage = clickMessage;
        this.action = action;
    }

    @Override
    public boolean isClickable() {
        return clickMessage != null || action != null;
    }

    @Override
    public Marker marker() {
        return action != null ? Marker.ARROW : Marker.NONE;
    }

    @Override
    public String hoverText() {
        return label;
    }

    @Override
    public void onClick(GameScene scene) {
        if (action != null) {
            scene.getHero().moveTo(interactX(scene.getHero().getX()), action);
        } else if (clickMessage != null) {
            ctx.ui().hud().toast(clickMessage);
            scene.getHero().moveTo(interactX(scene.getHero().getX()), null);
        }
    }

    @Override
    public double interactX(double heroX) {
        // Bangunan ada di belakang jalan: cukup berhenti di depannya.
        return x;
    }
}
