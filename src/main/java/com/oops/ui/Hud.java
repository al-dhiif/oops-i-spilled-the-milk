package com.oops.ui;

import com.oops.core.Assets;
import com.oops.core.GameContext;
import com.oops.core.GameState;
import com.oops.data.Quest;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

/**
 * HUD bergaya referensi: tombol ikon vertikal di kiri atas (Quest, Peta, Ransel, Upgrade/Pulang),
 * papan kayu koin & susu + jam bundar (jam kosmetik + DAY N) di kanan atas, papan nama lokasi, dan toast.
 * Jam tidak pernah menghitung mundur dan tidak mengakhiri apa pun (tanpa time limit).
 */
public class Hud {

    private static final Color INK = Color.web("#2e2418");
    private static final Color WOOD = Color.web("#7a4e2a");

    private final Pane layer = new Pane();
    private final GameContext ctx;
    private final Label location = new Label();
    private final Label actLabel = new Label();
    private final Label coins = new Label();
    private final Label milk = new Label();
    /** Keterangan kecil di bawah angka susu: angka itu adalah susu yang sedang dibawa di sepeda. */
    private final Label milkCaption = new Label();
    private HBox milkBoard;
    private int lastCarried = -1;
    private final Label clock = new Label();
    private final Label ampm = new Label();
    private final Label dayLabel = new Label();
    private final Node questBadge;
    private final Node settingsBtn;
    private final Node homeBtn;
    private final Label toast = new Label();
    private SequentialTransition toastAnim;

    public Hud(GameContext ctx, UiRoot ui, double width) {
        this.ctx = ctx;
        layer.setPickOnBounds(false);

        // ---- kiri: tombol ikon ----
        // ikon quest sudah bergambar "!" jadi hanya muncul saat ada pesanan siap diantar
        StackPane questBtn = iconButton(Icons.image(Assets.ICON_QUEST, ICON, () -> Icons.scroll(ICON)), "Quest",
                () -> ui.questLog().open());
        questBadge = questBtn.getChildren().get(0);
        Node mapBtn = iconButton(Icons.image(Assets.ICON_MAP, ICON, () -> Icons.map(ICON)), "Peta",
                () -> ui.mapPanel().openView());
        Node bagBtn = iconButton(Icons.image(Assets.ICON_BACKPACK, ICON, () -> Icons.backpack(ICON)), "Inventori",
                () -> ui.inventory().open());
        // tombol gear = Settings (upgrade tetap bisa dibuka lewat kandang di Farm dan lewat Yoyo)
        settingsBtn = iconButton(Icons.image(Assets.ICON_SETTINGS, ICON - 6, () -> Icons.wrench(ICON - 6)),
                "Settings", () -> ui.settings().open());
        // tombol pulang = gambar kandang farm (840x760, lebih lebar dari tinggi → tinggi dikurangi agar muat)
        homeBtn = iconButton(Icons.image(Assets.FARM, ICON - 8, () -> Icons.house(ICON - 6)), "Pulang ke Farm",
                () -> {
                    if (!ctx.scenes().isTransitioning()) {
                        ctx.returnToFarm();
                    }
                });
        VBox left = new VBox(6, questBtn, mapBtn, bagBtn, settingsBtn, homeBtn);
        left.setLayoutX(14);
        left.setLayoutY(12);
        left.setPickOnBounds(false);

        // ---- kanan atas: papan kayu + jam ----
        HBox coinBoard = board(Icons.coin(30), coins);
        milkBoard = board(Icons.milkBottle(30), milk);
        // Angka susu = yang SEDANG dibawa di sepeda / kapasitas, diperbarui seketika saat dimuat atau diantar.
        milkCaption.setStyle("-fx-text-fill: #f1dcb0; -fx-font-size: 11px; -fx-font-weight: bold;");
        milkBoard.getChildren().remove(milk);
        VBox milkText = new VBox(-4, milk, milkCaption);
        milkText.setAlignment(Pos.CENTER_LEFT);
        // ujung kanan papan masuk ke bawah jam bundar: geser isi agar "2/3" tidak tertutup
        milkText.setPadding(new javafx.geometry.Insets(0, 26, 0, 0));
        milkBoard.getChildren().add(milkText);
        VBox boards = new VBox(10, coinBoard, milkBoard);
        boards.setAlignment(Pos.TOP_RIGHT);
        boards.setLayoutY(24);
        // ujung kanan papan masuk ke bawah lingkaran jam (jam digambar di atas papan) sehingga menempel
        boards.layoutXProperty().bind(boards.widthProperty().negate().add(width - 150));
        boards.setMouseTransparent(true);

        StackPane dial = buildDial();
        dial.setLayoutX(width - 208);
        dial.setLayoutY(4);
        dial.setMouseTransparent(true);

        // ---- logo game di tengah atas (menggantikan papan nama lokasi); nama lokasi pindah ke pita biru ----
        Node logo = Icons.image(Assets.LOGO_OOPS, 74, () -> new Label("Oops, I Spilled the Milk"));
        logo.setMouseTransparent(true);
        logo.setLayoutX((width - 74 * 702 / 240.0) / 2);
        logo.setLayoutY(2);
        logo.setEffect(new DropShadow(4, 0, 2, Color.rgb(0, 0, 0, 0.35)));
        // Banner dua bagian: papan kayu (nama lokasi) + pita biru (Act & materi), sewarna papan koin di kanan atas.
        location.setStyle("-fx-background-color: #2e2418, #7a4e2a, #8d5c33;"
                + "-fx-background-insets: 0, 2, 2 2 5 2; -fx-background-radius: 14, 12, 12;"
                + "-fx-text-fill: #fff3d6; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 3 16 6 16;");
        actLabel.setStyle("-fx-background-color: #2e2418, #3d6fb5; -fx-background-insets: 0, 2;"
                + "-fx-background-radius: 14, 12; -fx-text-fill: white; -fx-font-size: 13px;"
                + "-fx-font-weight: bold; -fx-padding: 3 16;");
        HBox banner = new HBox(6, location, actLabel);
        banner.setAlignment(Pos.CENTER);
        banner.setEffect(new DropShadow(4, 0, 2, Color.rgb(0, 0, 0, 0.4)));
        banner.layoutXProperty().bind(banner.widthProperty().negate().add(width).divide(2));
        banner.setLayoutY(80);
        banner.setMouseTransparent(true);

        // ---- toast ----
        toast.setStyle("-fx-background-color: rgba(46,36,24,0.88); -fx-text-fill: #fff8e7;"
                + com.oops.core.Fonts.message(20) + "-fx-padding: 10 20; -fx-background-radius: 18;");
        toast.setWrapText(true);
        toast.setMaxWidth(760);
        toast.setOpacity(0);
        toast.setMouseTransparent(true);
        toast.layoutXProperty().bind(toast.widthProperty().negate().add(width).divide(2));
        toast.setLayoutY(114);

        layer.getChildren().addAll(left, boards, dial, logo, banner, toast);
        ctx.state().addListener(this::refresh);
        refresh();
    }

    /** Tinggi ikon tombol kiri dan ukuran kotak tombolnya. */
    private static final double ICON = 80;
    private static final double BUTTON = 88;

    private StackPane iconButton(Node icon, String tip, Runnable action) {
        StackPane b = new StackPane(icon);
        b.setPrefSize(BUTTON, BUTTON);
        b.setMaxSize(BUTTON, BUTTON);
        b.setCursor(Cursor.HAND);
        b.setEffect(new DropShadow(6, 0, 3, Color.rgb(0, 0, 0, 0.45)));
        Tooltip.install(b, new Tooltip(tip));
        b.setOnMouseEntered(e -> scale(b, 1.12));
        b.setOnMouseExited(e -> scale(b, 1.0));
        b.setOnMouseClicked(e -> {
            e.consume();
            action.run();
        });
        return b;
    }

    private static void scale(Node n, double s) {
        ScaleTransition t = new ScaleTransition(Duration.millis(90), n);
        t.setToX(s);
        t.setToY(s);
        t.play();
    }

    private HBox board(Node icon, Label value) {
        value.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 26));
        value.setTextFill(Color.web("#fff3d6"));
        value.setMinWidth(46);
        HBox b = new HBox(12, icon, value);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setStyle("-fx-background-color: #2e2418, #7a4e2a, #8d5c33; -fx-background-insets: 0, 3, 3 3 8 3;"
                + "-fx-background-radius: 16 4 4 16, 14 3 3 14, 14 3 3 14; -fx-padding: 6 34 8 14;");
        b.setEffect(new DropShadow(5, 0, 3, Color.rgb(0, 0, 0, 0.4)));
        return b;
    }

    /**
     * Jam bundar dari gambar (siang/senja/malam). Teks "pm" dan "DAY 1" ikut tergambar di gambar,
     * jadi ditutup tambalan berwarna kayu/putih lalu diisi teks dinamis (jam dan hari).
     */
    private static final double DIAL_H = 200;
    private static final String[] DIAL_ASSETS = {Assets.CLOCK_NIGHT, Assets.CLOCK_SUNSET, Assets.CLOCK_DAY};
    private final ImageView dialImage = new ImageView();
    private final Region timePatch = new Region();
    private final Region dayPatch = new Region();
    private int dialKind = -1;

    private StackPane buildDial() {
        dialImage.setPreserveRatio(true);
        dialImage.setSmooth(true);
        dialImage.setFitHeight(DIAL_H);
        final double s = DIAL_H / 1384.0; // posisi di gambar asli 1335x1384

        // tambalan teks "pm": di area kayu di atas bar merah
        timePatch.setLayoutX(480 * s);
        timePatch.setLayoutY(590 * s);
        timePatch.setPrefSize(400 * s, 122 * s);
        clock.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 12));
        clock.setTextFill(Color.web("#fff3d6"));
        ampm.setVisible(false);
        ampm.setManaged(false);
        StackPane timeBox = new StackPane(timePatch, clock);
        timeBox.setLayoutX(480 * s);
        timeBox.setLayoutY(590 * s);
        timeBox.setPrefSize(400 * s, 122 * s);
        timeBox.setMaxSize(400 * s, 122 * s);

        // tambalan teks "DAY 1": papan putih
        dayPatch.setStyle("-fx-background-color: #f4f1ea; -fx-background-radius: 4;");
        dayLabel.setStyle("-fx-text-fill: #3b3a36; -fx-font-size: 11px; -fx-font-weight: bold;");
        StackPane dayBox = new StackPane(dayPatch, dayLabel);
        dayBox.setLayoutX(445 * s);
        dayBox.setLayoutY(745 * s);
        dayBox.setPrefSize(465 * s, 105 * s);
        dayBox.setMaxSize(465 * s, 105 * s);

        Pane stack = new Pane(dialImage, timeBox, dayBox);
        StackPane dial = new StackPane(stack);
        dial.setPrefSize(DIAL_H * 1335 / 1384, DIAL_H);
        dial.setMaxSize(DIAL_H * 1335 / 1384, DIAL_H);
        dial.setEffect(new DropShadow(8, 0, 4, Color.rgb(0, 0, 0, 0.45)));
        return dial;
    }

    private void setDialKind(int kind) {
        if (kind == dialKind) {
            return;
        }
        dialKind = kind;
        Image img = com.oops.core.AssetManager.get().image(DIAL_ASSETS[kind]);
        dialImage.setImage(img);
        // warna tambalan kayu diambil dari gambar agar menyatu
        Color wood = Color.web("#817243");
        if (img != null && img.getPixelReader() != null) {
            wood = img.getPixelReader().getColor((int) (560 / 1335.0 * img.getWidth()),
                    (int) (650 / 1384.0 * img.getHeight()));
        }
        timePatch.setStyle("-fx-background-color: " + toHex(wood) + "; -fx-background-radius: 6;");
    }

    private static String toHex(Color c) {
        return String.format("#%02x%02x%02x", (int) Math.round(c.getRed() * 255),
                (int) Math.round(c.getGreen() * 255), (int) Math.round(c.getBlue() * 255));
    }

    public Pane getLayer() {
        return layer;
    }

    public void setScene(String locationName, boolean travelling) {
        location.setText(locationName.toUpperCase());
        homeBtn.setVisible(travelling);
        homeBtn.setManaged(travelling);
        refresh();
    }

    public void refresh() {
        GameState s = ctx.state();
        coins.setText(String.valueOf(s.getCoins()));
        int carried = s.getCarriedMilk();
        milk.setText(carried + "/" + s.bikeSlots());
        milkCaption.setText("dibawa");
        if (lastCarried >= 0 && carried != lastCarried) {
            pulse(milkBoard, carried > lastCarried);
        }
        lastCarried = carried;
        dayLabel.setText("DAY " + s.getDay());
        // Nama lokasi sudah ada di papan kayu; pita biru cukup memuat nomor Act + materinya (tanpa mengulang wilayah).
        location.setVisible(!location.getText().isEmpty());
        location.setManaged(location.isVisible());
        actLabel.setText(s.allActsComplete() ? "SEMUA ACT SELESAI ✔"
                : "ACT " + s.currentAct().number() + "  ·  " + s.currentAct().concepts());
        boolean ready = false;
        for (Quest q : s.getActiveQuests()) {
            ready |= s.canDeliver(q);
        }
        questBadge.setOpacity(ready ? 1.0 : 0.8); // ikon "!" tetap tampil; sedikit pudar bila tak ada pesanan siap
        updateClock();
    }

    /** Denyut singkat papan susu saat jumlah bawaan berubah (hijau = bertambah, oranye = berkurang). */
    private void pulse(Node board, boolean up) {
        ScaleTransition s = new ScaleTransition(Duration.millis(140), board);
        s.setFromX(1);
        s.setFromY(1);
        s.setToX(1.15);
        s.setToY(1.15);
        s.setAutoReverse(true);
        s.setCycleCount(4);
        s.play();
        milk.setTextFill(Color.web(up ? "#b8f58a" : "#ffc48a"));
        PauseTransition back = new PauseTransition(Duration.millis(900));
        back.setOnFinished(e -> milk.setTextFill(Color.web("#fff3d6")));
        back.play();
    }

    /** Dipanggil tiap frame: jam kosmetik + langit di jam bundar. */
    public void update(double dt) {
        updateClock();
    }

    private void updateClock() {
        GameState s = ctx.state();
        clock.setText(s.clockText() + " " + s.amPm());
        double m = s.getMinuteOfDay();
        int kind; // 0 malam, 1 senja/fajar, 2 siang
        if (m < 5 * 60 || m >= 19.5 * 60) {
            kind = 0;
        } else if (m < 7.5 * 60 || m >= 17 * 60) {
            kind = 1;
        } else {
            kind = 2;
        }
        setDialKind(kind);
    }

    public void toast(String message) {
        if (message == null || message.isBlank()) {
            return;
        }
        toast.setText(message);
        if (toastAnim != null) {
            toastAnim.stop();
        }
        FadeTransition in = new FadeTransition(Duration.millis(180), toast);
        in.setToValue(1);
        PauseTransition hold = new PauseTransition(Duration.millis(2200 + message.length() * 25L));
        FadeTransition out = new FadeTransition(Duration.millis(450), toast);
        out.setToValue(0);
        toastAnim = new SequentialTransition(in, hold, out);
        toastAnim.play();
    }

    /** Dipakai panel lain: kotak kayu kecil. */
    static Rectangle woodRect(double w, double h) {
        Rectangle r = new Rectangle(w, h, WOOD);
        r.setArcWidth(14);
        r.setArcHeight(14);
        r.setStroke(INK);
        r.setStrokeWidth(3);
        return r;
    }
}
