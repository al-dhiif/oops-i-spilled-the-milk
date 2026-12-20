package com.oops.world;

/** Kamera horizontal untuk side-scrolling: mengikuti target dengan smoothing, di-clamp ke batas dunia. */
public class Camera {

    private final double viewWidth;
    private double worldWidth;
    private double x;

    public Camera(double viewWidth) {
        this.viewWidth = viewWidth;
        this.worldWidth = viewWidth;
    }

    public void setWorldWidth(double worldWidth) {
        this.worldWidth = Math.max(viewWidth, worldWidth);
        x = clamp(x);
    }

    public double getX() {
        return x;
    }

    public double getViewWidth() {
        return viewWidth;
    }

    /** Langsung pusatkan kamera pada targetX. */
    public void snapTo(double targetX) {
        x = clamp(targetX - viewWidth / 2);
    }

    /** Ikuti targetX dengan smoothing berbasis delta time. */
    public void follow(double targetX, double dt) {
        double desired = clamp(targetX - viewWidth / 2);
        double t = 1 - Math.exp(-5 * dt);
        x += (desired - x) * t;
    }

    public double toWorldX(double screenX) {
        return screenX + x;
    }

    public double toScreenX(double worldX) {
        return worldX - x;
    }

    private double clamp(double v) {
        return Math.max(0, Math.min(worldWidth - viewWidth, v));
    }
}
