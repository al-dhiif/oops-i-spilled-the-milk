package com.oops.entity;

import com.oops.core.GameContext;
import com.oops.data.ResourceType;
import com.oops.scene.GameScene;
import com.oops.ui.Icons;

/** Resource yang bisa dipanen dengan klik. Respawn setiap perjalanan / hari baru. */
public class ResourceNode extends Entity {

    private static final double SIZE = 44;

    private final ResourceType type;
    private double time;

    public ResourceNode(GameContext ctx, ResourceType type, double x, double baseY) {
        super(ctx, Icons.resource(type, SIZE), x, baseY);
        this.type = type;
        this.time = x * 0.01;
    }

    @Override
    public double width() {
        return SIZE;
    }

    @Override
    public double height() {
        return SIZE;
    }

    @Override
    public boolean isClickable() {
        return isActive();
    }

    @Override
    public String hoverText() {
        return "Panen " + type.displayName();
    }

    @Override
    public void onClick(GameScene scene) {
        Hero hero = scene.getHero();
        hero.moveTo(x, () -> {
            if (!isActive()) {
                return;
            }
            setActive(false);
            ctx.state().harvest(type);
            hero.showResourcesPose();
            ctx.ui().hud().toast("+1 " + type.displayName());
        });
    }

    @Override
    public void update(double dt) {
        time += dt;
        view.setTranslateY(Math.sin(time * 3) * 3);
    }

    public void respawn() {
        setActive(true);
    }
}
