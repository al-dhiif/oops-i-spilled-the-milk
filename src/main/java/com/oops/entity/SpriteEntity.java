package com.oops.entity;

import com.oops.core.GameContext;
import javafx.scene.paint.Color;

/** Entity yang tampil sebagai {@link SpriteView}. */
public abstract class SpriteEntity extends Entity {

    protected final SpriteView sprite;

    protected SpriteEntity(GameContext ctx, String asset, double x, double baseY, double height,
                           double placeholderWidth, Color color, String label) {
        this(ctx, new SpriteView(asset, height, placeholderWidth, color, label), x, baseY);
    }

    private SpriteEntity(GameContext ctx, SpriteView sprite, double x, double baseY) {
        super(ctx, sprite, x, baseY);
        this.sprite = sprite;
    }

    @Override
    public double width() {
        return sprite.displayWidth();
    }

    @Override
    public double height() {
        return sprite.displayHeight();
    }
}
