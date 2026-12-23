package com.oops.ui;

import com.oops.data.ResourceType;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.control.Label;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

/**
 * Ikon placeholder berbasis Shape untuk item yang belum punya aset (GAME_SPEC
 * §9 "Celah Aset").
 */
public final class Icons {

    private Icons() {
    }

    /** Botol susu: Rectangle putih rounded + tutup biru. */
    public static Node milkBottle(double size) {
        double w = size * 0.5;
        double h = size * 0.8;
        Rectangle body = new Rectangle(w, h);
        body.setArcWidth(w * 0.6);
        body.setArcHeight(w * 0.6);
        body.setFill(Color.WHITE);
        body.setStroke(INK);
        body.setStrokeWidth(Math.max(1.5, size / 22));
        body.setLayoutY(size * 0.2);
        Rectangle cap = new Rectangle(w * 0.6, size * 0.2, Color.web("#c9372c"));
        cap.setStroke(INK);
        cap.setArcWidth(4);
        cap.setArcHeight(4);
        cap.setLayoutX(w * 0.2);
        Circle heart = new Circle(w / 2, size * 0.58, w * 0.18, Color.web("#e85d75"));
        return wrap(new Group(body, cap, heart), size);
    }

    private static final Color INK = Color.web("#2e2418");

    /** Koin perak bergerigi (gaya referensi). */
    public static Node coin(double size) {
        double r = size * 0.44;
        int teeth = 12;
        double[] pts = new double[teeth * 4];
        for (int i = 0; i < teeth * 2; i++) {
            double a = Math.PI * 2 * i / (teeth * 2);
            double rr = i % 2 == 0 ? r : r * 0.88;
            pts[i * 2] = size / 2 + Math.cos(a) * rr;
            pts[i * 2 + 1] = size / 2 + Math.sin(a) * rr;
        }
        Polygon gear = new Polygon(pts);
        gear.setFill(Color.web("#a9b8b4"));
        gear.setStroke(INK);
        gear.setStrokeWidth(Math.max(1.5, size / 20));
        Circle inner = new Circle(size / 2, size / 2, r * 0.55, Color.web("#cfdad6"));
        inner.setStroke(Color.web("#6f7f7b"));
        return wrap(new Group(gear, inner), size);
    }

    /** Gulungan quest dengan tanda seru. */
    /**
     * Ikon dari file gambar di assets; bila file tidak ada, memakai
     * {@code fallback} (ikon gambar-kode).
     * Tinggi gambar = {@code size}, rasio dipertahankan.
     */
    public static Node image(String asset, double size, java.util.function.Supplier<Node> fallback) {
        javafx.scene.image.Image img = com.oops.core.AssetManager.get().image(asset);
        if (img == null) {
            return fallback.get();
        }
        javafx.scene.image.ImageView iv = new javafx.scene.image.ImageView(img);
        iv.setPreserveRatio(true);
        iv.setSmooth(true);
        iv.setFitHeight(size);
        return iv;
    }

    public static Node scroll(double size) {
        Rectangle paper = new Rectangle(size * 0.18, size * 0.12, size * 0.64, size * 0.76);
        paper.setArcWidth(size * 0.16);
        paper.setArcHeight(size * 0.16);
        paper.setFill(Color.web("#e9cf8f"));
        paper.setStroke(INK);
        paper.setStrokeWidth(2.5);
        Rectangle top = new Rectangle(size * 0.12, size * 0.06, size * 0.76, size * 0.14);
        top.setArcWidth(size * 0.14);
        top.setArcHeight(size * 0.14);
        top.setFill(Color.web("#d7b56a"));
        top.setStroke(INK);
        top.setStrokeWidth(2.5);
        Label ex = new Label("!");
        ex.setFont(Font.font("System", FontWeight.EXTRA_BOLD, size * 0.42));
        ex.setTextFill(Color.web("#c9372c"));
        ex.setLayoutX(size * 0.41);
        ex.setLayoutY(size * 0.22);
        return wrap(new Group(paper, top, ex), size);
    }

    /** Peta lipat dengan jalur dan tanda X. */
    public static Node map(double size) {
        Polygon m = new Polygon(size * 0.08, size * 0.22, size * 0.36, size * 0.12, size * 0.64, size * 0.22,
                size * 0.92, size * 0.12, size * 0.92, size * 0.78, size * 0.64, size * 0.88,
                size * 0.36, size * 0.78, size * 0.08, size * 0.88);
        m.setFill(Color.web("#9fd3b0"));
        m.setStroke(INK);
        m.setStrokeWidth(2.5);
        Line f1 = new Line(size * 0.36, size * 0.12, size * 0.36, size * 0.78);
        Line f2 = new Line(size * 0.64, size * 0.22, size * 0.64, size * 0.88);
        f1.setStroke(INK);
        f2.setStroke(INK);
        Line x1 = new Line(size * 0.70, size * 0.36, size * 0.82, size * 0.48);
        Line x2 = new Line(size * 0.82, size * 0.36, size * 0.70, size * 0.48);
        for (Line l : new Line[] { x1, x2 }) {
            l.setStroke(Color.web("#c9372c"));
            l.setStrokeWidth(3.5);
            l.setStrokeLineCap(StrokeLineCap.ROUND);
        }
        Circle dot = new Circle(size * 0.22, size * 0.62, size * 0.06, Color.web("#c9372c"));
        return wrap(new Group(m, f1, f2, x1, x2, dot), size);
    }

    /** Ransel (inventori). */
    public static Node backpack(double size) {
        Rectangle body = new Rectangle(size * 0.2, size * 0.24, size * 0.6, size * 0.66);
        body.setArcWidth(size * 0.3);
        body.setArcHeight(size * 0.3);
        body.setFill(Color.web("#c27a3e"));
        body.setStroke(INK);
        body.setStrokeWidth(2.5);
        Rectangle flap = new Rectangle(size * 0.26, size * 0.3, size * 0.48, size * 0.26);
        flap.setArcWidth(size * 0.2);
        flap.setArcHeight(size * 0.2);
        flap.setFill(Color.web("#a8622d"));
        flap.setStroke(INK);
        flap.setStrokeWidth(2);
        Arc handle = new Arc(size * 0.5, size * 0.25, size * 0.14, size * 0.12, 0, 180);
        handle.setType(ArcType.OPEN);
        handle.setFill(null);
        handle.setStroke(INK);
        handle.setStrokeWidth(3);
        Circle buckle = new Circle(size * 0.5, size * 0.56, size * 0.05, Color.web("#f0d48a"));
        buckle.setStroke(INK);
        return wrap(new Group(handle, body, flap, buckle), size);
    }

    /** Kunci pas (upgrade). */
    public static Node wrench(double size) {
        Line shaft = new Line(size * 0.3, size * 0.72, size * 0.62, size * 0.38);
        shaft.setStroke(INK);
        shaft.setStrokeWidth(size * 0.2);
        shaft.setStrokeLineCap(StrokeLineCap.ROUND);
        Line shaftIn = new Line(size * 0.3, size * 0.72, size * 0.62, size * 0.38);
        shaftIn.setStroke(Color.web("#b9c4c8"));
        shaftIn.setStrokeWidth(size * 0.12);
        shaftIn.setStrokeLineCap(StrokeLineCap.ROUND);
        Circle head = new Circle(size * 0.68, size * 0.32, size * 0.18, Color.web("#b9c4c8"));
        head.setStroke(INK);
        head.setStrokeWidth(2.5);
        Rectangle notch = new Rectangle(size * 0.66, size * 0.1, size * 0.12, size * 0.2);
        notch.setRotate(45);
        notch.setFill(Color.web("#6b4423"));
        return wrap(new Group(shaft, shaftIn, head, notch), size);
    }

    /** Rumah (pulang ke farm). */
    public static Node house(double size) {
        Polygon roof = new Polygon(size * 0.1, size * 0.48, size * 0.5, size * 0.12, size * 0.9, size * 0.48);
        roof.setFill(Color.web("#c9372c"));
        roof.setStroke(INK);
        roof.setStrokeWidth(2.5);
        Rectangle wall = new Rectangle(size * 0.22, size * 0.46, size * 0.56, size * 0.42);
        wall.setFill(Color.web("#f3e3c0"));
        wall.setStroke(INK);
        wall.setStrokeWidth(2.5);
        Rectangle door = new Rectangle(size * 0.42, size * 0.62, size * 0.16, size * 0.26);
        door.setFill(Color.web("#6b4423"));
        return wrap(new Group(roof, wall, door), size);
    }

    /** Penanda ▽ putih di atas objek yang bisa diklik. */
    public static Node markerArrow() {
        Polygon p = new Polygon(0, 0, 24, 0, 12, 14);
        p.setFill(Color.WHITE);
        p.setStroke(INK);
        p.setStrokeWidth(2.5);
        p.setStrokeLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
        return new Group(p);
    }

    /** Penanda "!" kuning: ada pesanan yang bisa diantar. */
    public static Node markerAlert() {
        Rectangle pill = new Rectangle(0, 0, 30, 30);
        pill.setArcWidth(30);
        pill.setArcHeight(30);
        pill.setFill(Color.web("#f2c94c"));
        pill.setStroke(INK);
        pill.setStrokeWidth(2.5);
        Label ex = new Label("!");
        ex.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 20));
        ex.setTextFill(INK);
        ex.setLayoutX(11);
        ex.setLayoutY(1);
        Polygon tail = new Polygon(9, 28, 21, 28, 15, 38);
        tail.setFill(Color.web("#f2c94c"));
        tail.setStroke(INK);
        tail.setStrokeWidth(2);
        return new Group(tail, pill, ex);
    }

    /** Gembok (lokasi/fitur terkunci). */
    public static Node padlock(double size) {
        Arc shackle = new Arc(size * 0.5, size * 0.42, size * 0.22, size * 0.26, 0, 180);
        shackle.setType(ArcType.OPEN);
        shackle.setFill(null);
        shackle.setStroke(INK);
        shackle.setStrokeWidth(size * 0.11);
        Rectangle body = new Rectangle(size * 0.18, size * 0.42, size * 0.64, size * 0.5);
        body.setArcWidth(size * 0.16);
        body.setArcHeight(size * 0.16);
        body.setFill(Color.web("#f2c94c"));
        body.setStroke(INK);
        body.setStrokeWidth(2);
        Circle hole = new Circle(size * 0.5, size * 0.64, size * 0.07, INK);
        return wrap(new Group(shackle, body, hole), size);
    }

    /** Penanda "</>" biru: NPC punya tantangan Buka Buku Sakti Java. */
    public static Node markerCode() {
        Rectangle pill = new Rectangle(0, 0, 46, 30);
        pill.setArcWidth(30);
        pill.setArcHeight(30);
        pill.setFill(Color.web("#4f8fe0"));
        pill.setStroke(INK);
        pill.setStrokeWidth(2.5);
        Label t = new Label("</>");
        t.setFont(Font.font("Monospaced", FontWeight.EXTRA_BOLD, 16));
        t.setTextFill(Color.WHITE);
        t.setLayoutX(7);
        t.setLayoutY(4);
        Polygon tail = new Polygon(17, 28, 29, 28, 23, 38);
        tail.setFill(Color.web("#4f8fe0"));
        tail.setStroke(INK);
        tail.setStrokeWidth(2);
        return new Group(tail, pill, t);
    }

    /** Buku Sakti (ikon HUD). */
    public static Node book(double size) {
        Rectangle cover = new Rectangle(size * 0.14, size * 0.12, size * 0.72, size * 0.78);
        cover.setArcWidth(size * 0.12);
        cover.setArcHeight(size * 0.12);
        cover.setFill(Color.web("#3d6fb5"));
        cover.setStroke(INK);
        cover.setStrokeWidth(2.5);
        Rectangle pages = new Rectangle(size * 0.2, size * 0.78, size * 0.62, size * 0.08);
        pages.setFill(Color.web("#f3ead2"));
        pages.setStroke(INK);
        Label t = new Label("</>");
        t.setFont(Font.font("Monospaced", FontWeight.EXTRA_BOLD, size * 0.24));
        t.setTextFill(Color.web("#f6d55c"));
        t.setLayoutX(size * 0.24);
        t.setLayoutY(size * 0.3);
        return wrap(new Group(cover, pages, t), size);
    }

    /** Ikon keluar (pintu + panah) di atas papan jalan. */
    public static Node markerExit() {
        Rectangle door = new Rectangle(0, 0, 18, 26);
        door.setArcWidth(6);
        door.setArcHeight(6);
        door.setFill(Color.WHITE);
        door.setStroke(INK);
        door.setStrokeWidth(2.5);
        Polygon arrow = new Polygon(10, 9, 22, 9, 22, 4, 31, 13, 22, 22, 22, 17, 10, 17);
        arrow.setFill(Color.WHITE);
        arrow.setStroke(INK);
        arrow.setStrokeWidth(2.5);
        Node down = markerArrow();
        down.setLayoutX(4);
        down.setLayoutY(36);
        return new Group(door, arrow, down);
    }

    public static Node resource(ResourceType type, double size) {
        Node shape = switch (type) {
            case GRASS -> {
                Polygon tuft = new Polygon(
                        0, size, size * 0.15, size * 0.3, size * 0.3, size,
                        size * 0.45, size * 0.05, size * 0.6, size,
                        size * 0.8, size * 0.25, size, size);
                tuft.setFill(type.color());
                tuft.setStroke(type.color().darker());
                yield new Group(tuft);
            }
            case MUSHROOM -> {
                Rectangle stem = new Rectangle(size * 0.36, size * 0.45, Color.web("#f7ecd4"));
                stem.setLayoutX(size * 0.32);
                stem.setLayoutY(size * 0.5);
                Ellipse cap = new Ellipse(size * 0.5, size * 0.42, size * 0.48, size * 0.3);
                cap.setFill(type.color());
                Circle dot1 = new Circle(size * 0.3, size * 0.35, size * 0.07, Color.WHITE);
                Circle dot2 = new Circle(size * 0.65, size * 0.3, size * 0.06, Color.WHITE);
                yield new Group(stem, cap, dot1, dot2);
            }
            case SHELL -> {
                Polygon shell = new Polygon(
                        size * 0.5, size, 0, size * 0.35, size * 0.25, size * 0.05,
                        size * 0.5, 0, size * 0.75, size * 0.05, size, size * 0.35);
                shell.setFill(type.color());
                shell.setStroke(type.color().darker());
                yield new Group(shell);
            }
            case FISH -> {
                Ellipse body = new Ellipse(size * 0.42, size * 0.5, size * 0.4, size * 0.22);
                body.setFill(type.color());
                Polygon tail = new Polygon(size * 0.78, size * 0.5, size, size * 0.28, size, size * 0.72);
                tail.setFill(type.color().darker());
                Circle eye = new Circle(size * 0.22, size * 0.45, size * 0.05, Color.WHITE);
                yield new Group(body, tail, eye);
            }
        };
        return wrap(shape, size);
    }

    private static Node wrap(Node n, double size) {
        StackPane p = new StackPane(n);
        p.setMinSize(size, size);
        p.setPrefSize(size, size);
        p.setMaxSize(size, size);
        return p;
    }
}
