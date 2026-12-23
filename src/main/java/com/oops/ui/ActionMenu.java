package com.oops.ui;

import com.oops.core.Assets;
import com.oops.core.GameState;
import com.oops.data.ResourceType;
import java.util.List;
import java.util.function.Supplier;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/** Menu aksi kecil di dekat objek (khususnya panel perawatan Milki: elus / beri rumput / perah). Bukan modal. */
public class ActionMenu extends VBox {

    public record Item(String label, Runnable action) {
    }

    private static final double COW_MENU_WIDTH = 340;
    private static final double GENERIC_MENU_WIDTH = 280;

    private final Label header = new Label();
    private Supplier<String> headerSupplier;
    private Runnable refreshCallback;
    private Runnable onHide;

    public ActionMenu() {
        super(10);
        setStyle(Styles.PANEL.replace("-fx-padding: 28;", "-fx-padding: 18;"));
        setEffect(new DropShadow(18, 0, 6, Color.rgb(0, 0, 0, 0.45)));
        header.setStyle(Styles.SMALL + "-fx-font-weight: bold;");
        setVisible(false);
        setOnMouseClicked(e -> e.consume());
    }

    /** Tampilkan panel perawatan Milki dengan bar status, stok rumput, slot gudang, dan tombol aksi bergambar. */
    public void showCow(GameState state, Runnable onPet, Runnable onFeed, Runnable onMilk,
                        double screenX, double screenY, Runnable onHideCb) {
        hide();
        headerSupplier = null;
        onHide = onHideCb;
        refreshCallback = () -> buildCowContent(state, onPet, onFeed, onMilk);
        refreshCallback.run();

        setPrefWidth(COW_MENU_WIDTH);
        setMinWidth(COW_MENU_WIDTH);
        setMaxWidth(COW_MENU_WIDTH);
        positionAt(screenX, screenY, COW_MENU_WIDTH);
        revealAnimated();
    }

    public void show(Supplier<String> headerText, List<Item> items, double screenX, double screenY, Runnable onHideCb) {
        hide();
        headerSupplier = headerText;
        refreshCallback = null;
        onHide = onHideCb;
        getChildren().setAll(header);
        for (Item it : items) {
            Button b = new Button(it.label());
            b.setStyle(Styles.BUTTON);
            b.setMaxWidth(Double.MAX_VALUE);
            b.setOnAction(e -> {
                it.action().run();
                refreshHeader();
            });
            getChildren().add(b);
        }
        Button close = new Button("Tutup");
        close.setStyle(Styles.BUTTON_SOFT);
        close.setMaxWidth(Double.MAX_VALUE);
        close.setOnAction(e -> hide());
        getChildren().add(close);
        refreshHeader();
        setPrefWidth(GENERIC_MENU_WIDTH);
        setMinWidth(GENERIC_MENU_WIDTH);
        setMaxWidth(GENERIC_MENU_WIDTH);
        positionAt(screenX, screenY, GENERIC_MENU_WIDTH);
        revealAnimated();
    }

    private void buildCowContent(GameState s, Runnable onPet, Runnable onFeed, Runnable onMilk) {
        getChildren().clear();

        // ---- 1. Header: Potret Milki + Nama + Level + Tombol Tutup (✕) ----
        Node avatar = MapPanel.portraitCircle(Assets.COW_IDLE, 22, Color.web("#f6eed2"));

        Label nameLbl = new Label("Milki");
        nameLbl.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #2e2418;");

        Label lvBadge = new Label("Lv." + s.getCowLevel());
        lvBadge.setStyle("-fx-background-color: #c9372c; -fx-background-radius: 10;"
                + "-fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 2 7;");

        HBox titleRow = new HBox(7, nameLbl, lvBadge);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        boolean readyToMilk = s.canMilk();
        Label moodStatus = new Label(readyToMilk ? "Siap diperah ✔" : "Mood: " + s.cowMoodText());
        moodStatus.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: "
                + (readyToMilk ? "#2f6b1e;" : "#6b5440;"));

        VBox titleCol = new VBox(2, titleRow, moodStatus);
        titleCol.setAlignment(Pos.CENTER_LEFT);

        Label closeBtn = new Label("✕");
        closeBtn.setAlignment(Pos.CENTER);
        closeBtn.setPrefSize(28, 28);
        closeBtn.setMinSize(28, 28);
        closeBtn.setCursor(Cursor.HAND);
        closeBtn.setStyle("-fx-background-color: #d9c69e; -fx-background-radius: 14;"
                + "-fx-text-fill: #4a331d; -fx-font-size: 13px; -fx-font-weight: bold;");
        closeBtn.setOnMouseEntered(e -> closeBtn.setStyle("-fx-background-color: #c9372c; -fx-background-radius: 14;"
                + "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;"));
        closeBtn.setOnMouseExited(e -> closeBtn.setStyle("-fx-background-color: #d9c69e; -fx-background-radius: 14;"
                + "-fx-text-fill: #4a331d; -fx-font-size: 13px; -fx-font-weight: bold;"));
        closeBtn.setOnMouseClicked(e -> {
            e.consume();
            hide();
        });

        HBox topRow = new HBox(10, avatar, titleCol, grow(), closeBtn);
        topRow.setAlignment(Pos.CENTER_LEFT);

        // ---- 2. Kartu Status: Mood, Kenyang, & Gudang Susu ----
        double moodPct = Math.max(0, Math.min(100, s.getCowMood()));
        double fullPct = Math.max(0, Math.min(100, s.getCowFullness()));
        int barnStock = s.getBarnStock();
        int barnCap = s.barnCapacity();
        int grassCount = s.getResource(ResourceType.GRASS);

        VBox statsCard = new VBox(8,
                statBarRow("♥ Mood", (int) Math.round(moodPct) + "%", moodPct / 100.0,
                        s.isCowHappy() ? "#e85d75" : "#e59a4c", "#4d3528",
                        s.isCowHappy() ? "Senang" : "Min. 50%"),
                statBarRow("Kenyang", (int) Math.round(fullPct) + "%", fullPct / 100.0,
                        fullPct >= 30 ? "#6bb642" : "#d9753b", "#3d3326",
                        fullPct >= 30 ? "Cukup" : "Min. 30%"),
                barnStatusRow(barnStock, barnCap));
        statsCard.setPadding(new Insets(10, 12, 10, 12));
        statsCard.setStyle("-fx-background-color: #fff9eb; -fx-background-radius: 12;"
                + "-fx-border-color: #cdb68c; -fx-border-width: 1.5; -fx-border-radius: 12;");

        // ---- 3. Tombol Aksi Bergambar ----
        boolean moodMax = moodPct >= 100;
        Node petIcon = circleBadge("♥", "#ffe0e6", "#d94560");
        Node petCard = actionCard(
                petIcon,
                "Elus Milki",
                moodMax ? "Milki sudah sangat senang!" : "Naikkan mood (+35)",
                moodMax ? "Maks" : "+Mood",
                !moodMax,
                false,
                "#e85d75",
                () -> {
                    onPet.run();
                    refreshHeader();
                });

        boolean canFeed = grassCount > 0 && fullPct < 100;
        Node grassIcon = Icons.resource(ResourceType.GRASS, 26);
        String feedSub = grassCount <= 0
                ? "Rumput habis — panen di ladang"
                : fullPct >= 100 ? "Milki sudah kenyang" : "Tambah kenyang (+45)";
        Node feedCard = actionCard(
                grassIcon,
                "Beri Rumput",
                feedSub,
                "Stok: " + grassCount,
                canFeed,
                false,
                "#5aa83a",
                () -> {
                    onFeed.run();
                    refreshHeader();
                });

        String milkSub;
        if (readyToMilk) {
            milkSub = "Hasilkan 1 botol susu segar";
        } else if (barnStock >= barnCap) {
            milkSub = "Gudang penuh! Klik ROAD / upgrade";
        } else if (fullPct < 30) {
            milkSub = "Milki lapar (butuh kenyang ≥ 30%)";
        } else {
            milkSub = "Elus dulu (butuh mood ≥ 50%)";
        }
        Node milkIcon = Icons.milkBottle(26);
        Node milkCard = actionCard(
                milkIcon,
                "Perah Susu",
                milkSub,
                readyToMilk ? "Siap!" : "Belum",
                true,
                readyToMilk,
                "#4f8fe0",
                () -> {
                    onMilk.run();
                    refreshHeader();
                });

        VBox actions = new VBox(7, petCard, feedCard, milkCard);
        getChildren().addAll(topRow, statsCard, actions);
    }

    private Node statBarRow(String labelText, String pctText, double fraction,
                            String fillColor, String trackColor, String stateHint) {
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #3b2a1a;");

        Label hint = new Label(stateHint + " · " + pctText);
        hint.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #6b5440;");

        HBox head = new HBox(6, lbl, grow(), hint);
        head.setAlignment(Pos.CENTER_LEFT);

        Node bar = PanelKit.progressBar(fraction, COW_MENU_WIDTH - 64, fillColor, trackColor);
        return new VBox(3, head, bar);
    }

    private Node barnStatusRow(int stock, int cap) {
        Label lbl = new Label("Gudang Susu");
        lbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #3b2a1a;");

        HBox slots = new HBox(4);
        slots.setAlignment(Pos.CENTER_LEFT);
        int shown = Math.min(cap, 6);
        for (int i = 0; i < shown; i++) {
            Node bottle = Icons.milkBottle(18);
            bottle.setOpacity(i < stock ? 1.0 : 0.25);
            slots.getChildren().add(bottle);
        }

        Label count = new Label(stock + "/" + cap + " botol");
        count.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: "
                + (stock >= cap ? "#c9372c;" : "#3b2a1a;"));

        HBox row = new HBox(8, lbl, slots, grow(), count);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(2, 0, 0, 0));
        return row;
    }

    private Node actionCard(Node icon, String title, String subtitle, String badgeText,
                            boolean active, boolean highlightPrimary, String accentHex, Runnable action) {
        StackPane iconWrap = new StackPane(icon);
        iconWrap.setPrefSize(34, 34);
        iconWrap.setMinSize(34, 34);

        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: "
                + (highlightPrimary ? "white;" : "#2e2418;"));

        Label subLbl = new Label(subtitle);
        subLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: "
                + (highlightPrimary ? "#eefae6;" : active ? "#6b5440;" : "#8c7a65;"));

        VBox textCol = new VBox(1, titleLbl, subLbl);
        textCol.setAlignment(Pos.CENTER_LEFT);

        Label badge = new Label(badgeText);
        badge.setStyle(highlightPrimary
                ? "-fx-background-color: rgba(255,255,255,0.24); -fx-background-radius: 10;"
                        + "-fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 8;"
                : "-fx-background-color: " + (active ? accentHex : "#b8aa93") + "; -fx-background-radius: 10;"
                        + "-fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 8;");

        HBox card = new HBox(10, iconWrap, textCol, grow(), badge);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(8, 12, 8, 10));
        card.setCursor(Cursor.HAND);

        String baseStyle;
        String hoverStyle;
        if (highlightPrimary) {
            baseStyle = "-fx-background-color: #2f5e1f, #5aa83a; -fx-background-insets: 0, 0 0 3 0;"
                    + "-fx-background-radius: 13;";
            hoverStyle = "-fx-background-color: #2f5e1f, #68bc45; -fx-background-insets: 0, 0 0 3 0;"
                    + "-fx-background-radius: 13;";
        } else if (active) {
            baseStyle = "-fx-background-color: #d3bf96, #fbf3df; -fx-background-insets: 0, 0 0 2 0;"
                    + "-fx-background-radius: 13; -fx-border-color: #bda478; -fx-border-width: 1.2;"
                    + "-fx-border-radius: 13;";
            hoverStyle = "-fx-background-color: #c2aa7c, #fffaf0; -fx-background-insets: 0, 0 0 2 0;"
                    + "-fx-background-radius: 13; -fx-border-color: #7a4e2a; -fx-border-width: 1.5;"
                    + "-fx-border-radius: 13;";
        } else {
            baseStyle = "-fx-background-color: #dfd2b5; -fx-background-radius: 13;"
                    + "-fx-border-color: #c7b897; -fx-border-width: 1; -fx-border-radius: 13;";
            hoverStyle = baseStyle;
        }
        card.setStyle(baseStyle);
        card.setOpacity(active || highlightPrimary ? 1.0 : 0.78);
        card.setOnMouseEntered(e -> {
            card.setStyle(hoverStyle);
            if (active || highlightPrimary) {
                card.setScaleX(1.02);
                card.setScaleY(1.02);
            }
        });
        card.setOnMouseExited(e -> {
            card.setStyle(baseStyle);
            card.setScaleX(1.0);
            card.setScaleY(1.0);
        });
        card.setOnMouseClicked(e -> {
            e.consume();
            action.run();
        });
        return card;
    }

    private static Node circleBadge(String symbol, String bgHex, String fgHex) {
        Label l = new Label(symbol);
        l.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + fgHex + ";");
        StackPane p = new StackPane(l);
        p.setPrefSize(30, 30);
        p.setMinSize(30, 30);
        p.setMaxSize(30, 30);
        p.setStyle("-fx-background-color: " + bgHex + "; -fx-background-radius: 15;"
                + "-fx-border-color: " + fgHex + "; -fx-border-width: 1.5; -fx-border-radius: 15;");
        return p;
    }

    private static Region grow() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    private void positionAt(double screenX, double screenY, double width) {
        applyCss();
        layout();
        double h = prefHeight(width);
        if (h <= 0) {
            h = 340;
        }
        setLayoutX(Math.max(12, Math.min(1280 - width - 12, screenX - width / 2)));
        setLayoutY(Math.max(115, Math.min(720 - h - 14, screenY - h - 12)));
    }

    private void revealAnimated() {
        setOpacity(0);
        setScaleX(0.94);
        setScaleY(0.94);
        setVisible(true);
        toFront();

        FadeTransition fade = new FadeTransition(Duration.millis(130), this);
        fade.setToValue(1.0);
        ScaleTransition pop = new ScaleTransition(Duration.millis(130), this);
        pop.setToX(1.0);
        pop.setToY(1.0);
        new ParallelTransition(fade, pop).play();
    }

    public void refreshHeader() {
        if (refreshCallback != null) {
            refreshCallback.run();
        } else if (headerSupplier != null) {
            header.setText(headerSupplier.get());
        }
    }

    public void hide() {
        if (!isVisible()) {
            return;
        }
        setVisible(false);
        refreshCallback = null;
        Runnable r = onHide;
        onHide = null;
        if (r != null) {
            r.run();
        }
    }
}
