package com.oops.ui;

import com.oops.core.AssetManager;
import com.oops.core.Assets;
import java.util.function.BooleanSupplier;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderImage;
import javafx.scene.layout.BorderRepeat;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

/** Komponen UI bersama untuk panel bergaya buku/peta kayu: baris tab, tombol kembali, bar hati. */
final class PanelKit {

    enum Tab { BAG, MAP, QUESTS, SETTINGS }

    static final String WOOD_FRAME = "-fx-background-color: #2e2418, #8a5a2b, #6e4421, #2e2418, #e9dcb3;"
            + "-fx-background-insets: 0, 4, 10, 20, 24; -fx-background-radius: 30, 27, 22, 16, 12;";

    /** Tebal cincin kayu pada {@link Assets#FRAME_WOOD} (piksel gambar = piksel layar, tanpa penskalaan sudut). */
    static final double FRAME_SLICE = 24;

    private PanelKit() {
    }

    /**
     * Pasang bingkai kayu (border-image 9-slice dari aset) + latar perkamen pada sebuah Region.
     * Border ikut menambah inset Region, jadi isi panel otomatis berada di dalam cincin kayu.
     * Bila aset hilang, dipakai gaya CSS lama.
     */
    static void applyFrame(Region r) {
        Image img = AssetManager.get().image(Assets.FRAME_WOOD);
        if (img == null) {
            r.setStyle(WOOD_FRAME);
            return;
        }
        r.setBackground(new Background(new BackgroundFill(Color.web("#e9dcb3"), new CornerRadii(12), new Insets(14))));
        r.setBorder(new Border(new BorderImage(img, new BorderWidths(FRAME_SLICE), Insets.EMPTY,
                new BorderWidths(FRAME_SLICE), false, BorderRepeat.STRETCH, BorderRepeat.STRETCH)));
    }

    /**
     * Bingkai sebagai node terpisah (tembus klik) untuk panel StackPane: ditaruh paling bawah sehingga isi dan
     * baris tab tidak bergeser oleh inset border.
     */
    static Region frame() {
        Region r = new Region();
        r.setMouseTransparent(true);
        applyFrame(r);
        return r;
    }

    /** Papan kayu utuh (perkamen kiri + buku kanan) untuk Quest Log, diskalakan ke w × h. */
    static Node bookFrame(double w, double h) {
        Image img = AssetManager.get().image(Assets.FRAME_BOOK);
        if (img == null) {
            Region r = new Region();
            r.setStyle(WOOD_FRAME);
            r.setMouseTransparent(true);
            return r;
        }
        ImageView iv = new ImageView(img);
        iv.setFitWidth(w);
        iv.setFitHeight(h);
        iv.setSmooth(true);
        iv.setMouseTransparent(true);
        iv.setManaged(false);
        return iv;
    }

    /** Tombol kembali merah + tab (tas, peta, quest) yang menempel di tepi atas bingkai. */
    static Node tabBar(UiRoot ui, Tab active, Runnable onBack, BooleanSupplier tabsEnabled) {
        Label back = new Label("↩");
        back.setAlignment(Pos.CENTER);
        back.setStyle("-fx-background-color: #2e2418, #d23b2e; -fx-background-insets: 0, 3;"
                + "-fx-background-radius: 22, 19; -fx-text-fill: white; -fx-font-size: 24px;"
                + "-fx-font-weight: bold; -fx-padding: 0 18 4 18; -fx-cursor: hand;");
        back.setOnMouseClicked(e -> {
            e.consume();
            onBack.run();
        });

        HBox bar = new HBox(10, back,
                tab(Tab.BAG, Icons.image(Assets.ICON_BACKPACK, 40, () -> Icons.backpack(34)), active, tabsEnabled,
                        () -> ui.inventory().open()),
                tab(Tab.MAP, Icons.image(Assets.ICON_MAP, 40, () -> Icons.map(34)), active, tabsEnabled,
                        () -> ui.mapPanel().openView()),
                tab(Tab.QUESTS, Icons.image(Assets.ICON_QUEST, 40, () -> Icons.scroll(34)), active, tabsEnabled,
                        () -> ui.questLog().open()),
                tab(Tab.SETTINGS, Icons.image(Assets.ICON_SETTINGS, 40, () -> Icons.wrench(34)), active,
                        tabsEnabled, () -> ui.settings().open()));
        bar.setAlignment(Pos.BOTTOM_LEFT);
        bar.setPickOnBounds(false);
        // jangan direntangkan StackPane setinggi panel (tab harus tetap di tepi atas)
        bar.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        bar.setTranslateX(-8);
        bar.setTranslateY(-50);
        StackPane.setAlignment(bar, Pos.TOP_LEFT);
        return bar;
    }

    private static Node tab(Tab me, Node icon, Tab active, BooleanSupplier enabled, Runnable open) {
        boolean on = me == active;
        StackPane t = new StackPane(icon);
        t.setPrefSize(on ? 66 : 58, on ? 62 : 52);
        t.setMinSize(on ? 66 : 58, on ? 62 : 52);
        t.setMaxSize(on ? 66 : 58, on ? 62 : 52);
        t.setStyle("-fx-background-color: #2e2418, " + (on ? "#e3c88a" : "#9b6a3a") + ";"
                + "-fx-background-insets: 0, 3 3 0 3; -fx-background-radius: 16 16 0 0, 13 13 0 0;");
        icon.setOpacity(on ? 1 : 0.75);
        t.setCursor(Cursor.HAND);
        t.setOnMouseClicked(e -> {
            e.consume();
            if (!on && enabled.getAsBoolean()) {
                open.run();
            }
        });
        return t;
    }

    /** Bar progres bulat: {@code fraction} 0..1, warna isi dan latar bebas (CSS). */
    static Node progressBar(double fraction, double width, String fillColor, String trackColor) {
        double f = Math.max(0, Math.min(1, fraction));
        Pane track = new Pane();
        track.setPrefSize(width, 16);
        track.setMinSize(width, 16);
        track.setMaxSize(width, 16);
        track.setStyle("-fx-background-color: #2e2418, " + trackColor + "; -fx-background-insets: 0, 2;"
                + "-fx-background-radius: 9, 7;");
        Region fill = new Region();
        fill.setLayoutX(2);
        fill.setLayoutY(2);
        fill.setPrefSize(Math.max(0, (width - 4) * f), 12);
        fill.setStyle("-fx-background-color: " + fillColor + "; -fx-background-radius: 6;");
        track.getChildren().add(fill);
        return track;
    }

    /** Bar merah dengan ikon hati di ujung kanan (kedekatan dengan NPC). */
    static Node heartBar(double fraction, double width) {
        Label heart = new Label("♥");
        heart.setStyle("-fx-text-fill: #d23b2e; -fx-font-size: 18px; -fx-font-weight: bold;");
        HBox h = new HBox(4, progressBar(fraction, width, "#d9503f", "#5a1f1a"), heart);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    /** Label judul halaman buku (mis. "QUESTS", "INVENTORI"): pil hijau muda berbingkai gelap. */
    static Label pageTag(String text) {
        Label tag = new Label(text);
        tag.setStyle("-fx-background-color: #2e2418, #cfe3a4; -fx-background-insets: 0, 2; -fx-background-radius: 10, 8;"
                + "-fx-text-fill: #3a5a1c; -fx-font-size: 15px; -fx-font-weight: bold; -fx-padding: 2 18;");
        return tag;
    }

    /** Penomoran halaman "◀ 1/4 ▶". */
    static Node pager(int page, int pages, java.util.function.IntConsumer go) {
        Label prev = arrow("◀", page > 0, () -> go.accept(page - 1));
        Label next = arrow("▶", page < pages - 1, () -> go.accept(page + 1));
        Label count = new Label((page + 1) + "/" + pages);
        count.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #3b2a1a;");
        HBox h = new HBox(10, prev, count, next);
        h.setAlignment(Pos.CENTER);
        return h;
    }

    private static Label arrow(String s, boolean enabled, Runnable r) {
        Label a = new Label(s);
        a.setStyle("-fx-font-size: 18px; -fx-text-fill: " + (enabled ? "#2e2418" : "#b9a98a") + ";");
        if (enabled) {
            a.setCursor(Cursor.HAND);
            a.setOnMouseClicked(e -> {
                e.consume();
                r.run();
            });
        }
        return a;
    }

    /** Pil gelap bertuliskan krem (judul bagian). */
    static Label pill(String text, int fontPx) {
        Label l = new Label(text);
        l.setMaxWidth(Double.MAX_VALUE);
        l.setAlignment(Pos.CENTER);
        l.setStyle("-fx-background-color: #2e2418; -fx-background-radius: 18; -fx-text-fill: #f6e7c8;"
                + "-fx-font-size: " + fontPx + "px; -fx-font-weight: bold; -fx-padding: 6 14;");
        return l;
    }
}
