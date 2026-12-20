package com.oops.entity;

import com.oops.core.GameContext;
import com.oops.scene.GameScene;
import javafx.scene.Node;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;

/** Objek dunia: node visual, posisi (x = tengah, baseY = dasar/kaki), hitbox, dan aksi klik. */
public abstract class Entity {

    private static final DropShadow HIGHLIGHT = new DropShadow(22, Color.web("#ffd84a"));

    protected final GameContext ctx;
    protected final Node view;
    protected double x;
    protected double baseY;
    private boolean active = true;

    protected Entity(GameContext ctx, Node view, double x, double baseY) {
        this.ctx = ctx;
        this.view = view;
        this.x = x;
        this.baseY = baseY;
    }

    public abstract double width();

    public abstract double height();

    public Node getView() {
        return view;
    }

    public double getX() {
        return x;
    }

    /** Pindahkan entity ke X lain (mis. digeser agar tidak tertutup pohon di lapisan depan). */
    public void setX(double newX) {
        this.x = newX;
    }

    public double getBaseY() {
        return baseY;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
        view.setVisible(active);
        if (!active) {
            setHighlighted(false);
        }
    }

    /** Apakah entity bereaksi terhadap klik/hover. */
    public boolean isClickable() {
        return false;
    }

    /** Jenis penanda melayang di atas entity (▽, "!", ikon keluar, "</>" tantangan kode). */
    public enum Marker { NONE, ARROW, ALERT, EXIT, CODE }

    /** Penanda yang ditampilkan di atas entity. Default: ▽ bila bisa diklik. */
    public Marker marker() {
        return Marker.NONE;
    }

    /** Tinggi yang dipakai untuk menaruh penanda di atas entity (default = tinggi sprite). */
    public double markerHeight() {
        return height();
    }

    /** Teks singkat yang muncul saat hover. */
    public String hoverText() {
        return null;
    }

    public void onClick(GameScene scene) {
    }

    public void update(double dt) {
    }

    public void layout() {
        view.setLayoutX(x - width() / 2);
        view.setLayoutY(baseY - height());
    }

    /** Hit-test dalam koordinat dunia. */
    public boolean contains(double wx, double wy) {
        return active
                && wx >= x - width() / 2 && wx <= x + width() / 2
                && wy >= baseY - height() && wy <= baseY;
    }

    public void setHighlighted(boolean on) {
        view.setEffect(on ? HIGHLIGHT : null);
    }

    /** Posisi X tempat hero berhenti untuk berinteraksi dengan entity ini. */
    public double interactX(double heroX) {
        double offset = Math.min(width() / 2, 90) + 45;
        return heroX < x ? x - offset : x + offset;
    }
}
