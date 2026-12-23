package com.oops.ui;

import com.oops.core.Assets;
import com.oops.core.GameContext;
import com.oops.core.GameState;
import com.oops.data.ResourceType;
import java.util.Map;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

/**
 * Ringkasan akhir hari bergaya struk (ref. "DAY 32 SUMMARY"): tabel item/jumlah/harga/penjualan,
 * tiket bonus, total koin, jarak tempuh, level keakraban Milki, tombol "Sweet!".
 * Hanya laporan positif: tidak ada nilai gagal/kalah.
 */
public class DaySummaryPanel extends Pane {

    private static final Color RED = Color.web("#c9372c");
    private static final Color INK = Color.web("#2e2418");
    private static final String PAPER = "#efe8da";

    private final UiRoot ui;
    private final GameContext ctx;
    private final VBox receipt = new VBox(10);
    private final StackPane ticket = new StackPane();
    private Runnable onDone;

    public DaySummaryPanel(UiRoot ui, GameContext ctx, double width, double height) {
        this.ui = ui;
        this.ctx = ctx;
        setPrefSize(width, height);
        setPickOnBounds(false);
        receipt.setPrefWidth(620);
        receipt.setLayoutX(width - 660);
        receipt.setLayoutY(24);
        receipt.setStyle("-fx-background-color: " + PAPER + "; -fx-background-radius: 10;"
                + "-fx-border-color: #c9372c; -fx-border-width: 3; -fx-border-style: segments(14, 8);"
                + "-fx-border-insets: 12; -fx-border-radius: 10; -fx-padding: 30 34 26 34;");
        receipt.setRotate(1.2);
        receipt.setEffect(new DropShadow(18, 0, 6, Color.rgb(0, 0, 0, 0.45)));
        ticket.setLayoutX(width - 1000);
        ticket.setLayoutY(150);
        ticket.setRotate(-3);
        getChildren().addAll(ticket, receipt);
        setVisible(false);
        setOnMouseClicked(e -> e.consume());
    }

    public boolean isOpen() {
        return isVisible();
    }

    /** Tampilkan ringkasan; {@code done} dijalankan setelah tombol "Sweet!". */
    public void show(Runnable done) {
        onDone = done;
        ui.closePanels();
        build();
        setVisible(true);
        toFront();
        ui.refreshModal();
    }

    private void build() {
        GameState s = ctx.state();
        receipt.getChildren().clear();

        // ---- header ----
        Label day = new Label("DAY " + s.getDay() + "\nSUMMARY");
        day.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 24));
        day.setTextFill(Color.web("#fff3e6"));
        day.setStyle("-fx-background-color: #c9372c; -fx-padding: 6 18; -fx-background-radius: 4;");
        Node logo = Icons.image(Assets.LOGO_OOPS, 64, () -> {
            Label fb = new Label("Oops, I Spilled the Milk");
            fb.setFont(Font.font("System", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, 20));
            fb.setTextFill(RED);
            return fb;
        });
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox header = new HBox(12, day, sp, logo);
        header.setAlignment(Pos.CENTER_LEFT);

        // ---- tabel ----
        GridPane table = new GridPane();
        table.setHgap(10);
        table.setVgap(10);
        for (int i = 0; i < 4; i++) {
            ColumnConstraints c = new ColumnConstraints();
            c.setPercentWidth(25);
            c.setHalignment(i == 0 ? HPos.LEFT : i == 3 ? HPos.RIGHT : HPos.CENTER);
            table.getColumnConstraints().add(c);
        }
        String[] heads = {"ITEM", "QUANTITY", "PRICE", "SALES"};
        for (int i = 0; i < heads.length; i++) {
            table.add(text(heads[i], 18, RED, true), i, 0);
        }
        int row = 1;
        int milkQty = s.getMilkDeliveredToday();
        int sales = s.getMilkSalesToday();
        int price = milkQty == 0 ? 0 : Math.round((float) sales / milkQty);
        table.add(Icons.milkBottle(40), 0, row);
        table.add(text(String.valueOf(milkQty), 24, INK, false), 1, row);
        table.add(text(String.valueOf(price), 24, INK, false), 2, row);
        table.add(text("+" + sales, 24, Color.web("#2f8a3a"), false), 3, row);
        row++;
        for (Map.Entry<ResourceType, Integer> e : s.getHarvestedToday().entrySet()) {
            table.add(Icons.resource(e.getKey(), 34), 0, row);
            table.add(text(String.valueOf(e.getValue()), 22, INK, false), 1, row);
            table.add(text("-", 22, INK, false), 2, row);
            table.add(text("panen", 18, Color.web("#2f8a3a"), false), 3, row);
            row++;
        }

        int bonus = s.grantDailyBonus();
        int total = sales + bonus;
        HBox totalRow = new HBox(10, text("TOTAL", 22, RED, true), grow(), Icons.coin(34),
                text("+" + total, 26, Color.web("#2f8a3a"), true));
        totalRow.setAlignment(Pos.CENTER_LEFT);

        // ---- jarak ----
        StackPane distance = new StackPane();
        Rectangle bar = new Rectangle(550, 58, RED);
        bar.setArcWidth(8);
        bar.setArcHeight(8);
        HBox distRow = new HBox(12, grow(), heroIcon(s.getGender()), text(String.format("%.1f km", s.distanceTodayKm()),
                28, Color.web("#fff3e6"), true));
        distRow.setAlignment(Pos.CENTER_RIGHT);
        distRow.setMaxWidth(530);
        distance.getChildren().addAll(bar, distRow);

        // ---- level Milki ----
        double prog = (double) s.getCowXp() / s.cowXpForNextLevel();
        Label lvl = new Label("level\n" + s.getCowLevel());
        lvl.setAlignment(Pos.CENTER);
        lvl.setMinWidth(Region.USE_PREF_SIZE);
        lvl.setStyle("-fx-background-color: #2e2418, #5aa83a; -fx-background-insets: 0, 3;"
                + "-fx-background-radius: 40, 37; -fx-text-fill: white; -fx-font-weight: bold;"
                + "-fx-font-size: 18px; -fx-padding: 8 16; -fx-text-alignment: center;");
        StackPane progress = new StackPane();
        progress.setAlignment(Pos.CENTER_LEFT);
        Rectangle track = new Rectangle(270, 34, Color.web("#c9b77a"));
        track.setArcWidth(34);
        track.setArcHeight(34);
        track.setStroke(INK);
        track.setStrokeWidth(3);
        Rectangle fill = new Rectangle(Math.max(34, 270 * prog), 34, Color.web("#6bb642"));
        fill.setArcWidth(34);
        fill.setArcHeight(34);
        progress.getChildren().addAll(track, fill);
        Label xp = text("+" + s.getCowXpToday(), 24, Color.web("#2f8a3a"), true);
        xp.setMinWidth(Region.USE_PREF_SIZE);
        HBox cowRow = new HBox(12, lvl, cowIcon(), progress, grow(), xp);
        cowRow.setAlignment(Pos.CENTER_LEFT);

        HBox hearts = new HBox(14);
        hearts.setAlignment(Pos.CENTER);
        for (int i = 0; i < 10; i++) {
            SVGPath h = new SVGPath();
            h.setContent("M10,18 L2,9 A5,5 0 0 1 10,3 A5,5 0 0 1 18,9 Z");
            h.setFill(RED);
            hearts.getChildren().add(h);
        }

        Button sweet = new Button("Oke!");
        sweet.setStyle(Styles.BUTTON_BIG.replace("20px", "26px"));
        sweet.setOnAction(e -> {
            setVisible(false);
            ui.refreshModal();
            if (onDone != null) {
                onDone.run();
            }
        });
        HBox btnRow = new HBox(sweet);
        btnRow.setAlignment(Pos.CENTER);

        receipt.getChildren().addAll(header, line(), table, line(), totalRow, distance, cowRow, hearts, btnRow);

        // ---- tiket bonus ----
        ticket.getChildren().clear();
    }

    private static Label text(String t, double size, Color c, boolean bold) {
        Label l = new Label(t);
        l.setFont(Font.font("System", bold ? FontWeight.EXTRA_BOLD : FontWeight.BOLD, size));
        l.setTextFill(c);
        return l;
    }

    private static Region grow() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    private static Node line() {
        Line l = new Line(0, 0, 550, 0);
        l.setStroke(RED);
        l.setStrokeWidth(3);
        return l;
    }

    private static Node heroIcon(com.oops.core.GameState.Gender gender) {
        Image img = com.oops.core.AssetManager.get().image(
                gender == com.oops.core.GameState.Gender.MALE ? Assets.LAY_IDLE : Assets.HERO_IDLE);
        if (img == null) {
            return new Region();
        }
        ImageView iv = new ImageView(img);
        iv.setFitHeight(46);
        iv.setPreserveRatio(true);
        return iv;
    }

    private static Node cowIcon() {
        Image img = com.oops.core.AssetManager.get().image(Assets.COW_IDLE);
        if (img == null) {
            return new Region();
        }
        ImageView iv = new ImageView(img);
        iv.setFitHeight(44);
        iv.setPreserveRatio(true);
        return iv;
    }
}
