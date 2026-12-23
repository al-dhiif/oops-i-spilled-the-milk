package com.oops.ui;

import com.oops.core.Settings;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineJoin;

/**
 * "Bigger cursor": kursor sistem disembunyikan lalu diganti gambar besar (panah/tangan) yang mengikuti mouse.
 * ImageCursor tidak dipakai karena Windows membatasi ukurannya ke 32px.
 * Node yang ingin kursor tangan (setCursor(HAND) atau CSS "-fx-cursor: hand") dideteksi saat mouse lewat.
 */
public final class CursorOverlay {

    // titik panas (ujung panah / ujung jari) dalam piksel gambar snapshot
    private static final double ARROW_HX = 2;
    private static final double ARROW_HY = 2;
    private static final double HAND_HX = 19;
    private static final double HAND_HY = 2;

    /** Properti node: true = node ini ingin kursor tangan (dipakai GameScene untuk entity yang bisa diklik). */
    public static final String WANTS_HAND = "milki.wantsHand";

    private final ImageView view = new ImageView();
    private final Image arrow = snapshot(arrowShape());
    private final Image hand = snapshot(handShape());
    /** Node yang kursornya kita ubah ke NONE, untuk dikembalikan saat fitur dimatikan. */
    private final Set<Node> handNodes = Collections.newSetFromMap(new WeakHashMap<>());
    private final Set<Node> otherNodes = Collections.newSetFromMap(new WeakHashMap<>());
    private Scene scene;

    public Node getNode() {
        return view;
    }

    public void install(Scene scene) {
        this.scene = scene;
        view.setMouseTransparent(true);
        view.setManaged(false);
        view.setVisible(false);
        scene.addEventFilter(MouseEvent.MOUSE_MOVED, this::onMove);
        scene.addEventFilter(MouseEvent.MOUSE_DRAGGED, this::onMove);
        scene.addEventFilter(MouseEvent.MOUSE_EXITED_TARGET, e -> {
            if (e.getTarget() == scene) {
                view.setVisible(false);
            }
        });
        Settings.get().addListener(this::apply);
        apply();
    }

    private void apply() {
        boolean big = Settings.get().isBiggerCursor();
        scene.setCursor(big ? Cursor.NONE : Cursor.DEFAULT);
        if (!big) {
            view.setVisible(false);
            for (Node n : handNodes) {
                n.setCursor(Cursor.HAND);
            }
            for (Node n : otherNodes) {
                n.setCursor(null);
            }
            handNodes.clear();
            otherNodes.clear();
        }
    }

    private void onMove(MouseEvent e) {
        if (!Settings.get().isBiggerCursor()) {
            return;
        }
        lastX = e.getSceneX();
        lastY = e.getSceneY();
        lastPicked = e.getPickResult().getIntersectedNode();
        update();
    }

    private double lastX;
    private double lastY;
    private Node lastPicked;

    /** Dipanggil tiap frame juga, supaya bentuk kursor ikut berubah walau mouse diam (mis. sapi lewat). */
    public void update() {
        if (scene == null || !Settings.get().isBiggerCursor() || lastPicked == null) {
            return;
        }
        boolean wantsHand = false;
        for (Node n = lastPicked; n != null; n = n.getParent()) {
            if (Boolean.TRUE.equals(n.getProperties().get(WANTS_HAND))) {
                wantsHand = true;
            }
            String st = n.getStyle();
            if (st != null && st.contains("-fx-cursor: hand")) {
                n.setStyle(st.replace("-fx-cursor: hand;", "").replace("-fx-cursor: hand", ""));
                n.setCursor(Cursor.HAND);
            }
            Cursor c = n.getCursor();
            if (c == Cursor.HAND || (c == Cursor.NONE && handNodes.contains(n))) {
                wantsHand = true;
                if (c != Cursor.NONE) {
                    n.setCursor(Cursor.NONE);
                    handNodes.add(n);
                }
            } else if (c != null && c != Cursor.NONE) {
                handNodes.remove(n);
                n.setCursor(Cursor.NONE);
                otherNodes.add(n);
            }
        }
        view.setImage(wantsHand ? hand : arrow);
        view.setLayoutX(lastX - (wantsHand ? HAND_HX : ARROW_HX));
        view.setLayoutY(lastY - (wantsHand ? HAND_HY : ARROW_HY));
        view.setVisible(true);
        view.toFront();
    }

    // ------------------------------------------------------------------ gambar kursor
    private static Node arrowShape() {
        double k = 1.3;
        Polygon p = new Polygon(0, 0, 0, 34 * k, 9 * k, 26 * k, 15 * k, 39 * k, 21 * k, 36 * k, 15 * k, 24 * k,
                26 * k, 24 * k);
        p.setFill(Color.WHITE);
        p.setStroke(Color.web("#2e2418"));
        p.setStrokeWidth(3);
        p.setStrokeLineJoin(StrokeLineJoin.ROUND);
        return new Group(p);
    }

    private static Node handShape() {
        Color ink = Color.web("#2e2418");
        Rectangle finger = round(12, 2, 11, 30, ink);
        Rectangle palm = round(5, 22, 32, 28, ink);
        Rectangle k1 = round(21, 18, 9, 16, ink);
        Rectangle k2 = round(28, 20, 9, 15, ink);
        Rectangle thumb = round(1, 28, 10, 16, ink);
        thumb.setRotate(-25);
        // tutup garis dalam supaya bentuk menyatu
        Rectangle fill = new Rectangle(8, 26, 27, 20);
        fill.setFill(Color.WHITE);
        return new Group(thumb, palm, k2, k1, finger, fill);
    }

    private static Rectangle round(double x, double y, double w, double h, Color ink) {
        Rectangle r = new Rectangle(x, y, w, h);
        r.setArcWidth(10);
        r.setArcHeight(10);
        r.setFill(Color.WHITE);
        r.setStroke(ink);
        r.setStrokeWidth(3);
        return r;
    }

    private static Image snapshot(Node n) {
        SnapshotParameters sp = new SnapshotParameters();
        sp.setFill(Color.TRANSPARENT);
        return n.snapshot(sp, null);
    }
}
