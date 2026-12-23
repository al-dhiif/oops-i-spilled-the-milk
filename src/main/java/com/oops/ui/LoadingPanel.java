package com.oops.ui;

import com.oops.core.AssetManager;
import com.oops.core.Assets;
import com.oops.core.Fonts;
import com.oops.core.GameContext;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;

/**
 * Layar loading awal sebelum masuk ke pemilihan karakter
 * (CharacterSelectPanel).
 * Menampilkan latar pemandangan lembah dari aset yang ada, logo game, animasi
 * kurir & Milki
 * berjalan di atas bar progres, serta pemuatan awal (preload) aset-aset utama
 * ke cache.
 */
public class LoadingPanel extends StackPane {

    private static final double LOAD_DURATION = 3.2;
    private static final double HOLD_DURATION = 0.35;
    private static final double FADE_DURATION = 0.35;
    private static final double BAR_WIDTH = 640;
    private static final double BAR_HEIGHT = 28;

    private static final String[] STEPS = {
            "Menyiapkan peternakan Lembah Hijau...",
            "Memanggil Milki dari padang rumput...",
            "Membuka Buku Sakti...",
            "Memompa ban sepeda & memuat botol susu...",
            "Siap berangkat! Memasuki pemilihan karakter..."
    };

    private static final String[] PRELOAD_ASSETS = {
            Assets.BG_MOUNTAIN, Assets.BG_FAR, Assets.BG_NEAR, Assets.BG_FOREST_ROAD,
            Assets.HERO_IDLE, Assets.HERO_PEDALING, Assets.LAY_IDLE, Assets.LAY_PEDALING,
            Assets.COW_IDLE, Assets.COW_WALK, Assets.FARM, Assets.OLD_BARN_WOOD,
            Assets.MAP_ILLUSTRATED, Assets.FRAME_WOOD, Assets.FRAME_BOOK
    };

    private final UiRoot ui;
    private final Node logoNode;
    private final Region barFill;
    private final Region barHighlight;
    private final Node runnerNode;
    private final Label statusLabel;
    private final Label percentLabel;

    private Runnable onFinished;
    private double elapsed;
    private int preloadIndex;
    private boolean finishing;

    public LoadingPanel(UiRoot ui, GameContext ctx, double width, double height) {
        this.ui = ui;
        setPrefSize(width, height);
        setMinSize(width, height);
        setMaxSize(width, height);

        // ---- 1. Latar belakang penuh dari aset landscape yang ada ----
        Pane bgLayer = buildBackgroundLayer(ctx.assets(), width, height);

        // ---- 2. Lapisan gelap hangat lembut (vignette) agar UI di tengah kontras &
        // nyaman dibaca ----
        Rectangle overlay = new Rectangle(width, height);
        overlay.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(24, 18, 12, 0.52)),
                new Stop(0.45, Color.rgb(28, 22, 14, 0.32)),
                new Stop(1.0, Color.rgb(22, 16, 10, 0.72))));

        // ---- 3. Logo game & pita subjudul ----
        logoNode = buildLogo();
        Label subtitle = new Label("Ikuti keseruan Fay dan Lay mengantar susu!");
        subtitle.setStyle(Fonts.message(20)
                + "-fx-text-fill: #fff3d6; -fx-background-color: rgba(46,36,24,0.86);"
                + "-fx-background-radius: 18; -fx-border-color: #8d5c33; -fx-border-width: 2;"
                + "-fx-border-radius: 18; -fx-padding: 6 24;");
        subtitle.setEffect(new DropShadow(8, 0, 3, Color.rgb(0, 0, 0, 0.45)));

        VBox topBox = new VBox(12, logoNode, subtitle);
        topBox.setAlignment(Pos.CENTER);

        // ---- 4. Jalur animasi karakter (Milki & Kurir bersepeda) di atas progress bar
        // ----
        Pane trackRunnerPane = new Pane();
        trackRunnerPane.setPrefSize(BAR_WIDTH, 86);
        trackRunnerPane.setMinSize(BAR_WIDTH, 86);
        trackRunnerPane.setMaxSize(BAR_WIDTH, 86);

        runnerNode = buildRunner(ctx.assets());
        runnerNode.setLayoutY(6);

        trackRunnerPane.getChildren().addAll(runnerNode);

        // ---- 5. Bar progres bergaya papan kayu ----
        Pane barTrack = new Pane();
        barTrack.setPrefSize(BAR_WIDTH, BAR_HEIGHT);
        barTrack.setMinSize(BAR_WIDTH, BAR_HEIGHT);
        barTrack.setMaxSize(BAR_WIDTH, BAR_HEIGHT);
        barTrack.setStyle("-fx-background-color: #2e2418, #7a4e2a, #3b2a1a;"
                + "-fx-background-insets: 0, 3, 6; -fx-background-radius: 16, 13, 10;");
        barTrack.setEffect(new DropShadow(8, 0, 3, Color.rgb(0, 0, 0, 0.5)));

        barFill = new Region();
        barFill.setLayoutX(6);
        barFill.setLayoutY(6);
        barFill.setPrefSize(0, BAR_HEIGHT - 12);
        barFill.setStyle("-fx-background-color: linear-gradient(to right, #5aa83a, #82d159);"
                + "-fx-background-radius: 9;");

        barHighlight = new Region();
        barHighlight.setLayoutX(8);
        barHighlight.setLayoutY(8);
        barHighlight.setPrefSize(0, 5);
        barHighlight.setStyle("-fx-background-color: rgba(255,255,255,0.35); -fx-background-radius: 4;");

        barTrack.getChildren().addAll(barFill, barHighlight);

        // ---- 6. Status teks & persentase ----
        statusLabel = new Label(STEPS[0]);
        statusLabel.setStyle(Fonts.message(19) + "-fx-text-fill: #fff3d6;");

        percentLabel = new Label("0%");
        percentLabel.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #f5d78e;");

        HBox statusRow = new HBox(12, Icons.milkBottle(24), statusLabel, new Region(), percentLabel);
        statusRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(statusRow.getChildren().get(2), javafx.scene.layout.Priority.ALWAYS);
        statusRow.setMaxWidth(BAR_WIDTH);

        VBox loadingCard = new VBox(10, trackRunnerPane, barTrack, statusRow);
        loadingCard.setAlignment(Pos.CENTER);
        loadingCard.setMaxWidth(720);
        loadingCard.setPadding(new Insets(16, 36, 20, 36));
        loadingCard.setStyle("-fx-background-color: rgba(46,36,24,0.88); -fx-background-radius: 24;"
                + "-fx-border-color: #7a4e2a; -fx-border-width: 3; -fx-border-radius: 24;");
        loadingCard.setEffect(new DropShadow(16, 0, 6, Color.rgb(0, 0, 0, 0.55)));

        VBox content = new VBox(54, topBox, loadingCard);
        content.setAlignment(Pos.CENTER);

        getChildren().addAll(bgLayer, overlay, content);
        setVisible(false);
        setOnMouseClicked(e -> e.consume());
    }

    /**
     * Bangun latar belakang menggunakan gambar landscape dan prop aset yang
     * tersedia.
     */
    private static Pane buildBackgroundLayer(AssetManager assets, double width, double height) {
        Pane bg = new Pane();
        bg.setPrefSize(width, height);

        // Gunakan latar pemandangan lembah (cleanedBackground menghapus hero bawaan
        // pada Example7/Example5)
        Image landscape = assets.cleanedBackground(Assets.BG_MOUNTAIN);
        if (landscape == null) {
            landscape = assets.cleanedBackground(Assets.BG_FAR);
        }
        if (landscape == null) {
            landscape = assets.image(Assets.BG_FOREST_ROAD);
        }

        if (landscape != null) {
            ImageView iv = new ImageView(landscape);
            iv.setFitWidth(width);
            iv.setFitHeight(height);
            iv.setPreserveRatio(false);
            iv.setSmooth(true);
            bg.getChildren().add(iv);
        } else {
            // Cadangan langit & padang rumput bila file latar tidak ditemukan
            Rectangle fallbackSky = new Rectangle(width, height);
            fallbackSky.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#9fd8ff")),
                    new Stop(0.68, Color.web("#e8f7ff")),
                    new Stop(0.69, Color.web("#8ccf5c")),
                    new Stop(1, Color.web("#6fb36b"))));
            bg.getChildren().add(fallbackSky);
        }

        // Tambahkan prop bangunan aset di sisi kiri & kanan latar agar suasana lembah
        // makin hidup
        Image farmImg = assets.image(Assets.FARM);
        if (farmImg != null) {
            ImageView farmView = new ImageView(farmImg);
            farmView.setPreserveRatio(true);
            farmView.setSmooth(true);
            farmView.setFitHeight(250);
            farmView.setLayoutX(45);
            farmView.setLayoutY(height - 375);
            bg.getChildren().add(farmView);
        }

        Image barnImg = assets.image(Assets.OLD_BARN_WOOD);
        if (barnImg != null) {
            ImageView barnView = new ImageView(barnImg);
            barnView.setPreserveRatio(true);
            barnView.setSmooth(true);
            barnView.setFitHeight(175);
            barnView.setLayoutX(width - 390);
            barnView.setLayoutY(height - 305);
            bg.getChildren().add(barnView);
        }

        return bg;
    }

    private static Node buildLogo() {
        Image logoImg = AssetManager.get().image(Assets.LOGO_OOPS);
        Node node;
        if (logoImg != null) {
            ImageView iv = new ImageView(logoImg);
            iv.setPreserveRatio(true);
            iv.setSmooth(true);
            iv.setFitHeight(175);
            node = iv;
        } else {
            Label fallback = new Label("Oops, I Spilled the Milk");
            fallback.setStyle("-fx-font-size: 46px; -fx-font-weight: bold; -fx-text-fill: #fff3d6;");
            node = fallback;
        }
        node.setEffect(new DropShadow(14, 0, 5, Color.rgb(0, 0, 0, 0.55)));
        return node;
    }

    /**
     * Sprite animasi kurir mengayuh sepeda & Milki berjalan di atas progress bar.
     */
    private static Node buildRunner(AssetManager assets) {
        HBox pair = new HBox(8);
        pair.setAlignment(Pos.BOTTOM_LEFT);

        Image cowImg = assets.image(Assets.COW_WALK);
        if (cowImg != null) {
            ImageView cowView = new ImageView(cowImg);
            cowView.setPreserveRatio(true);
            cowView.setSmooth(true);
            cowView.setFitHeight(68);
            pair.getChildren().add(cowView);
        }

        pair.setEffect(new DropShadow(6, 0, 3, Color.rgb(0, 0, 0, 0.45)));
        return pair;
    }

    /** Tampilkan layar loading dan jalankan {@code whenDone} setelah selesai. */
    public void show(Runnable whenDone) {
        this.onFinished = whenDone;
        this.elapsed = 0;
        this.preloadIndex = 0;
        this.finishing = false;
        setOpacity(1.0);
        applyProgress(0);
        ui.hud().getLayer().setVisible(false);
        setVisible(true);
        toFront();
        ui.refreshModal();
    }

    public boolean isOpen() {
        return isVisible();
    }

    /**
     * Dipanggil setiap frame oleh game loop dengan delta time {@code dt} (detik).
     */
    public void update(double dt) {
        if (!isVisible()) {
            return;
        }
        elapsed += Math.min(dt, 0.1);

        // Animasi mengambang halus pada logo
        logoNode.setTranslateY(Math.sin(elapsed * 2.5) * 5.0);

        // Preload satu aset per beberapa frame agar cache hangat tanpa menahan frame
        if (preloadIndex < PRELOAD_ASSETS.length) {
            String asset = PRELOAD_ASSETS[preloadIndex++];
            AssetManager.get().image(asset);
        }

        double progress = Math.min(1.0, elapsed / LOAD_DURATION);
        applyProgress(progress);

        if (elapsed >= LOAD_DURATION + HOLD_DURATION) {
            double fadeElapsed = elapsed - (LOAD_DURATION + HOLD_DURATION);
            double alpha = Math.max(0.0, 1.0 - (fadeElapsed / FADE_DURATION));
            setOpacity(alpha);
            if (alpha <= 0.0 && !finishing) {
                finishing = true;
                complete();
            }
        }
    }

    private void applyProgress(double progress) {
        double p = Math.max(0.0, Math.min(1.0, progress));
        double maxFill = BAR_WIDTH - 12;
        double fillW = maxFill * p;
        barFill.setPrefWidth(fillW);
        barHighlight.setPrefWidth(Math.max(0, fillW - 4));

        int pct = (int) Math.round(p * 100);
        percentLabel.setText(pct + "%");

        int stepIdx = Math.min(STEPS.length - 1, (int) (p * STEPS.length));
        statusLabel.setText(STEPS[stepIdx]);

        // Geser posisi kurir & Milki mengikuti ujung progress bar
        double maxRunnerX = BAR_WIDTH - 195;
        runnerNode.setLayoutX(Math.max(0, Math.min(maxRunnerX, p * maxRunnerX)));
    }

    private void complete() {
        setVisible(false);
        setOpacity(1.0);
        ui.refreshModal();
        if (onFinished != null) {
            Runnable r = onFinished;
            onFinished = null;
            r.run();
        }
    }
}
