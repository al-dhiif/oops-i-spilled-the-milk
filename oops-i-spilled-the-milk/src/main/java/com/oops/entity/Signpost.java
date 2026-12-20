package com.oops.entity;

import com.oops.core.GameContext;
import com.oops.scene.GameScene;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Papan jalan bergaya referensi ("ROAD ➜"): balok kayu horizontal dengan dua kait, papan hijau tua
 * berbingkai, tiang kayu. Dipakai untuk berangkat, pulang, kembali, dan persimpangan.
 */
public class Signpost extends Entity {

    private static final double W = 170;
    private static final double H = 160;
    private static final Color INK = Color.web("#2e2418");
    private static final Color WOOD = Color.web("#6b4423");

    private final String hover;
    private final Runnable action;

    public Signpost(GameContext ctx, String text, String hover, double x, double baseY, Runnable action) {
        super(ctx, build(text), x, baseY);
        this.hover = hover;
        this.action = action;
    }

    private static Pane build(String text) {
        Pane p = new Pane();
        p.setPrefSize(W, H);
        // tiang
        Rectangle post = new Rectangle(W / 2 - 8, 30, 16, H - 30);
        post.setFill(WOOD);
        post.setStroke(INK);
        post.setStrokeWidth(3);
        // balok gantungan
        Rectangle bar = new Rectangle(8, 14, W - 16, 16);
        bar.setArcWidth(14);
        bar.setArcHeight(14);
        bar.setFill(Color.web("#7a4e2a"));
        bar.setStroke(INK);
        bar.setStrokeWidth(3);
        Line hook1 = new Line(40, 26, 40, 44);
        Line hook2 = new Line(W - 40, 26, W - 40, 44);
        for (Line l : new Line[] {hook1, hook2}) {
            l.setStroke(INK);
            l.setStrokeWidth(3);
        }
        // papan
        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 22));
        label.setTextFill(Color.web("#bfe8a8"));
        StackPane board = new StackPane(label);
        board.setAlignment(Pos.CENTER);
        board.setPrefSize(W - 10, 56);
        board.setStyle("-fx-background-color: #2e2418, #6b4423, #2f6b4f, #bfe8a8, #2f6b4f;"
                + "-fx-background-insets: 0, 3, 8, 12, 14; -fx-background-radius: 14, 12, 9, 8, 7;");
        board.setLayoutX(5);
        board.setLayoutY(42);
        p.getChildren().addAll(post, bar, new Group(hook1, hook2), board);
        return p;
    }

    @Override
    public double width() {
        return W;
    }

    @Override
    public double height() {
        return H;
    }

    @Override
    public boolean isClickable() {
        return true;
    }

    @Override
    public Marker marker() {
        return Marker.EXIT;
    }

    @Override
    public String hoverText() {
        return hover;
    }

    @Override
    public void onClick(GameScene scene) {
        scene.getHero().moveTo(x, action);
    }
}
