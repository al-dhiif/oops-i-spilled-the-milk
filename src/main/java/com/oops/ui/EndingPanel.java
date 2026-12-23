package com.oops.ui;

import com.oops.core.AssetManager;
import com.oops.core.Assets;
import com.oops.core.Fonts;
import com.oops.core.GameContext;
import com.oops.core.GameState;
import com.oops.puzzle.Curriculum;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Layar Tamat berbentuk buku terbuka ({@code Frame_Book.png}) dengan font IM FELL DW Pica.
 * Alur 2 halaman di dalam buku:
 * <ol>
 *   <li>Halaman 1 (End Story): "Halaman Terakhir" — surat penutup dari Kakek beserta daftar Act 1–4 yang tuntas.</li>
 *   <li>Halaman 2 (Pilihan Akhir): ucapan terima kasih, ringkasan pencapaian, dan 2 pilihan tombol di dalam buku
 *       ("Lanjut Menjelajah" dan "Keluar Game").</li>
 * </ol>
 */
public class EndingPanel extends StackPane {

    private static final String INK = "#2e2418";
    private static final String INK_SOFT = "#4a3520";
    private static final String RED = "#c9372c";

    private final UiRoot ui;
    private final GameContext ctx;
    private final double width;
    private final double height;

    private final StackPane bookContainer = new StackPane();
    private final Pane pages = new Pane();
    private final HBox footerBar = new HBox(12);

    private int step; // 0 = End Story (Surat Kakek), 1 = Pilihan Akhir (Lanjut / Keluar)

    public EndingPanel(UiRoot ui, GameContext ctx, double width, double height) {
        this.ui = ui;
        this.ctx = ctx;
        this.width = width;
        this.height = height;
        setPrefSize(width, height);
        setMinSize(width, height);
        setMaxSize(width, height);

        Pane bg = buildBackground();
        Rectangle vignette = new Rectangle(width, height);
        vignette.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(34, 24, 14, 0.62)),
                new Stop(0.5, Color.rgb(28, 20, 12, 0.50)),
                new Stop(1.0, Color.rgb(18, 12, 6, 0.80))));

        bookContainer.setPrefSize(BookLayout.W, BookLayout.H);
        bookContainer.setMinSize(BookLayout.W, BookLayout.H);
        bookContainer.setMaxSize(BookLayout.W, BookLayout.H);
        pages.setPickOnBounds(false);
        bookContainer.getChildren().addAll(PanelKit.bookFrame(BookLayout.W, BookLayout.H), pages);
        bookContainer.setEffect(new DropShadow(26, 0, 10, Color.rgb(0, 0, 0, 0.65)));

        footerBar.setMaxWidth(BookLayout.W);
        footerBar.setAlignment(Pos.CENTER);
        footerBar.setPadding(new Insets(10, 8, 0, 8));

        VBox content = new VBox(6, bookContainer, footerBar);
        content.setAlignment(Pos.CENTER);

        getChildren().addAll(bg, vignette, content);
        setVisible(false);
        setOnMouseClicked(e -> e.consume());
    }

    private Pane buildBackground() {
        Pane bg = new Pane();
        bg.setPrefSize(width, height);
        AssetManager assets = ctx.assets();
        Image landscape = assets.cleanedBackground(Assets.BG_MOUNTAIN);
        if (landscape == null) {
            landscape = assets.cleanedBackground(Assets.BG_FAR);
        }
        if (landscape != null) {
            ImageView iv = new ImageView(landscape);
            iv.setFitWidth(width);
            iv.setFitHeight(height);
            iv.setPreserveRatio(false);
            iv.setSmooth(true);
            bg.getChildren().add(iv);
        }
        return bg;
    }

    public boolean isOpen() {
        return isVisible();
    }

    public void show() {
        ui.closePanels();
        step = 0;
        renderStep(false);
        setOpacity(0);
        bookContainer.setScaleX(0.94);
        bookContainer.setScaleY(0.94);
        setVisible(true);
        toFront();
        ui.refreshModal();

        FadeTransition fade = new FadeTransition(Duration.millis(280), this);
        fade.setToValue(1.0);
        ScaleTransition pop = new ScaleTransition(Duration.millis(280), bookContainer);
        pop.setToX(1.0);
        pop.setToY(1.0);
        new ParallelTransition(fade, pop).play();
    }

    private void goToStep(int nextStep) {
        step = nextStep;
        renderStep(true);
    }

    private void renderStep(boolean animate) {
        if (step == 0) {
            renderStoryPage();
        } else {
            renderChoicePage();
        }
        if (animate) {
            pages.setOpacity(0);
            FadeTransition ft = new FadeTransition(Duration.millis(220), pages);
            ft.setToValue(1.0);
            ft.play();
        }
    }

    // --- Halaman 1: End Story (Surat Kakek)
    private void renderStoryPage() {
        GameState s = ctx.state();
        String heroName = s.getHeroName();

        // ---- Perkamen kiri: Ringkasan Buku Panduan Otomasi Java + Ilustrasi Hero & Milki ----
        VBox parchment = new VBox(10);
        parchment.setPadding(new Insets(18, 16, 12, 16));
        parchment.setAlignment(Pos.TOP_LEFT);

        Label bookTitle = new Label("Buku Panduan Otomasi Java");
        bookTitle.setWrapText(true);
        bookTitle.setStyle(Fonts.regularBold(16) + "-fx-text-fill: " + INK + ";");

        VBox actList = new VBox(6,
                actRow("Act 1", "Variabel & Operator"),
                actRow("Act 2", "Percabangan & Perulangan"),
                actRow("Act 3", "ArrayList & Method"),
                actRow("Act 4", "Class & Object"));
        actList.setPadding(new Insets(6, 0, 6, 0));

        Label doneLabel = new Label("Semua halaman: SELESAI");
        doneLabel.setStyle(Fonts.regularBold(15) + "-fx-text-fill: " + INK + ";");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        HBox duo = heroAndCowIllustration(s, 72, 62);
        parchment.getChildren().addAll(bookTitle, actList, doneLabel, spacer, duo);

        // ---- Halaman kiri buku: "Halaman Terakhir" (Surat Kakek bagian 1) ----
        VBox leftPage = new VBox(12);
        leftPage.setPadding(new Insets(10, 10, 8, 10));
        leftPage.setAlignment(Pos.TOP_LEFT);

        Label heading = new Label("Halaman Terakhir");
        heading.setMinHeight(Region.USE_PREF_SIZE);
        heading.setStyle(Fonts.regularBold(26) + "-fx-text-fill: " + RED + ";");

        Label salutation = letterParagraph("Untuk cucuku, " + heroName + ",");
        Label p1 = letterParagraph(
                "Kalau kamu bisa membaca halaman ini, berarti semua halaman Buku Panduan sudah kamu isi dengan tanganmu sendiri.");
        Label p2 = letterParagraph(
                "Dulu Kakek juga sering salah ketik. Titik koma hilang, kurung kurawal kelebihan, dan susu tumpah di mana-mana. \"Oops!\" kata Kakek, lalu mencoba lagi.");

        leftPage.getChildren().addAll(heading, salutation, p1, p2);

        // ---- Halaman kanan buku: Surat Kakek bagian 2 ----
        VBox rightPage = new VBox(14);
        rightPage.setPadding(new Insets(16, 10, 8, 10));
        rightPage.setAlignment(Pos.TOP_LEFT);

        Label p3 = letterParagraph(
                "Ingat ini: error bukan kegagalan, hanya petunjuk. Seperti merawat Milki, kode yang baik tumbuh pelan-pelan, satu baris setiap hari.");
        Label p4 = letterParagraph(
                "Lembah Hijau sekarang milikmu. Rawat warganya, rawat Milki, dan sesekali duduklah di bangku dekat danau.");
        Label sign = new Label("Peluk hangat,\nKakek");
        sign.setMinHeight(Region.USE_PREF_SIZE);
        sign.setStyle(Fonts.message(18) + "-fx-text-fill: " + INK + "; -fx-line-spacing: 3;");

        rightPage.getChildren().addAll(p3, p4, sign);

        setBookPages(parchment, leftPage, rightPage);

        // ---- Footer bawah buku: indikator halaman + tombol "Lanjut ▸" ----
        Button nextBtn = new Button("Lanjut ▸");
        nextBtn.setStyle(Styles.BUTTON_BIG);
        nextBtn.setOnAction(e -> goToStep(1));

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        footerBar.getChildren().setAll(pageDots(0), sp, nextBtn);
    }

    // --- Halaman 2: Pilihan Akhir di Dalam Buku
    private void renderChoicePage() {
        GameState s = ctx.state();
        String heroName = s.getHeroName();

        // ---- Perkamen kiri: Logo, Badge TAMAT, Statistik Pencapaian, Ilustrasi ----
        VBox parchment = new VBox(8);
        parchment.setPadding(new Insets(12, 14, 10, 14));
        parchment.setAlignment(Pos.TOP_CENTER);

        Node logo = Icons.image(Assets.LOGO_OOPS, 54, () -> {
            Label fb = new Label("Oops, I Spilled the Milk");
            fb.setStyle(Fonts.regularBold(16) + "-fx-text-fill: " + RED + ";");
            return fb;
        });

        Label badge = new Label("★  TAMAT  ★");
        badge.setStyle("-fx-background-color: #c9372c; -fx-background-radius: 12;"
                + "-fx-text-fill: #fff8e7; -fx-padding: 3 14;" + Fonts.regularBold(13));

        int totalChallenges = Curriculum.all().size();
        int doneChallenges = s.getCompletedChallenges().size();
        VBox stats = new VBox(5,
                statLine("Hari", "Hari ke-" + s.getDay()),
                statLine("Quest Selesai", s.getCompletedQuests().size() + " pesanan ✔"),
                statLine("Buku Panduan", doneChallenges + "/" + totalChallenges + " ✔"),
                statLine("Total Koin", s.getCoins() + " koin"),
                statLine("Milki", "Level " + s.getCowLevel()));
        stats.setPadding(new Insets(8, 10, 8, 10));
        stats.setStyle("-fx-background-color: rgba(255, 249, 235, 0.72); -fx-background-radius: 10;"
                + "-fx-border-color: #c8ae7c; -fx-border-width: 1.5; -fx-border-radius: 10;");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        HBox duo = heroAndCowIllustration(s, 62, 54);
        parchment.getChildren().addAll(logo, badge, stats, spacer, duo);

        // ---- Halaman kiri buku: Ucapan Terima Kasih & Sahabat Lembah Hijau ----
        VBox leftPage = new VBox(10);
        leftPage.setPadding(new Insets(10, 8, 8, 8));
        leftPage.setAlignment(Pos.TOP_LEFT);

        Label heading = new Label("Terima Kasih, " + heroName + "!");
        heading.setMinHeight(Region.USE_PREF_SIZE);
        heading.setStyle(Fonts.regularBold(24) + "-fx-text-fill: " + RED + ";");

        Label closing = letterParagraph(
                "Seluruh quest di Desa Padang Rumput, Hutan Kabut, hingga Simpang Sungai serta semua bab Buku Panduan Otomasi Java telah selesai!");
        Label warm = letterParagraph(
                "Peternakan warisan Kakek kini kembali hidup dan membawa kehangatan bagi seluruh warga Lembah Hijau.");

        HBox friendsRow = new HBox(5,
                MapPanel.portraitCircle(Assets.FARMER, 15, Color.web("#6bb642")),
                MapPanel.portraitCircle(Assets.GRANDMA, 15, Color.web("#6bb642")),
                MapPanel.portraitCircle(Assets.YOYO_PORTRAIT, 15, Color.web("#6bb642")),
                MapPanel.portraitCircle(Assets.BARISTA, 15, Color.web("#6bb642")),
                MapPanel.portraitCircle(Assets.FISHERMAN, 15, Color.web("#6bb642")),
                MapPanel.portraitCircle(Assets.HERMIT, 15, Color.web("#6bb642")));
        friendsRow.setAlignment(Pos.CENTER);

        Label friendsCap = new Label("Sahabat Lembah Hijau ♥");
        friendsCap.setMinHeight(Region.USE_PREF_SIZE);
        friendsCap.setStyle(Fonts.message(14) + "-fx-text-fill: " + INK_SOFT + ";");

        VBox friendsBox = new VBox(4, friendsRow, friendsCap);
        friendsBox.setAlignment(Pos.CENTER);
        friendsBox.setPadding(new Insets(6, 0, 0, 0));

        leftPage.getChildren().addAll(heading, closing, warm, friendsBox);

        // ---- Halaman kanan buku: 2 Pilihan Akhir (Lanjut Menjelajah & Keluar Game) ----
        VBox rightPage = new VBox(12);
        rightPage.setPadding(new Insets(16, 12, 10, 12));
        rightPage.setAlignment(Pos.TOP_CENTER);

        Label choiceHeading = new Label("Langkah Selanjutnya");
        choiceHeading.setMinHeight(Region.USE_PREF_SIZE);
        choiceHeading.setStyle(Fonts.regularBold(24) + "-fx-text-fill: " + INK + ";");

        Label prompt = letterParagraph(
                "Petualangan utama telah selesai. Kamu bebas memilih untuk terus berkeliling Lembah Hijau bersama Milki, atau mengakhiri sesi permainan.");
        prompt.setStyle(Fonts.regular(15.5) + "-fx-text-fill: " + INK_SOFT + "; -fx-text-alignment: center; -fx-line-spacing: 2;");
        prompt.setAlignment(Pos.CENTER);

        Region topGap = new Region();
        topGap.setMinHeight(6);

        Button exploreBtn = new Button("Lanjut Menjelajah");
        exploreBtn.setMaxWidth(Double.MAX_VALUE);
        exploreBtn.setStyle(Styles.BUTTON_BIG + Fonts.regularBold(18));
        exploreBtn.setOnAction(e -> close());

        Button exitBtn = new Button("Keluar Game");
        exitBtn.setMaxWidth(Double.MAX_VALUE);
        exitBtn.setStyle("-fx-background-color: #2e2418, #7a1c17, #c9372c;"
                + "-fx-background-insets: 0, 3, 3 3 6 3; -fx-background-radius: 22, 19, 19;"
                + "-fx-text-fill: #fffdf5; -fx-padding: 8 24 11 24; -fx-cursor: hand;"
                + Fonts.regularBold(18));
        exitBtn.setOnAction(e -> Platform.exit());

        VBox btnBox = new VBox(12, exploreBtn, exitBtn);
        btnBox.setAlignment(Pos.CENTER);
        btnBox.setMaxWidth(236);

        Region bottomGap = new Region();
        VBox.setVgrow(bottomGap, Priority.ALWAYS);

        Button backBtn = new Button("◂ Baca Surat Kakek Lagi");
        backBtn.setStyle(Styles.BUTTON_SOFT + Fonts.regular(14));
        backBtn.setOnAction(e -> goToStep(0));

        rightPage.getChildren().addAll(choiceHeading, prompt, topGap, btnBox, bottomGap, backBtn);

        setBookPages(parchment, leftPage, rightPage);

        // ---- Footer bawah buku: indikator halaman saja (pilihan sudah di dalam buku) ----
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        footerBar.getChildren().setAll(pageDots(1), sp);
    }

    // --- Helpers
    private void setBookPages(Node parchment, Node leftPage, Node rightPage) {
        pages.getChildren().setAll(
                BookLayout.place(parchment, BookLayout.LEFT_X, BookLayout.LEFT_Y, BookLayout.LEFT_W, BookLayout.LEFT_H),
                BookLayout.place(leftPage, BookLayout.PAGE_L_X, BookLayout.PAGE_Y, BookLayout.PAGE_W, BookLayout.PAGE_H),
                BookLayout.place(rightPage, BookLayout.PAGE_R_X, BookLayout.PAGE_Y, BookLayout.PAGE_W, BookLayout.PAGE_H));
    }

    private static Label letterParagraph(String text) {
        Label l = new Label(text);
        l.setWrapText(true);
        l.setMinHeight(Region.USE_PREF_SIZE);
        l.setStyle(Fonts.regular(15.5) + "-fx-text-fill: " + INK + "; -fx-line-spacing: 2;");
        return l;
    }

    private static HBox actRow(String act, String topic) {
        Label a = new Label(act);
        a.setMinHeight(Region.USE_PREF_SIZE);
        a.setStyle(Fonts.regularBold(14) + "-fx-text-fill: " + INK + ";");
        a.setMinWidth(44);
        Label t = new Label(topic);
        t.setMinHeight(Region.USE_PREF_SIZE);
        t.setWrapText(true);
        t.setStyle(Fonts.regular(14) + "-fx-text-fill: " + INK_SOFT + ";");
        HBox row = new HBox(4, a, t);
        row.setAlignment(Pos.TOP_LEFT);
        return row;
    }

    private static HBox statLine(String label, String value) {
        Label l = new Label(label);
        l.setMinHeight(Region.USE_PREF_SIZE);
        l.setStyle(Fonts.regular(13.5) + "-fx-text-fill: " + INK_SOFT + ";");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label v = new Label(value);
        v.setMinHeight(Region.USE_PREF_SIZE);
        v.setStyle(Fonts.regularBold(13.5) + "-fx-text-fill: " + INK + ";");
        HBox row = new HBox(6, l, sp, v);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private static HBox heroAndCowIllustration(GameState s, double heroSize, double cowSize) {
        String heroAsset = s.getGender() == GameState.Gender.MALE ? Assets.LAY_IDLE : Assets.HERO_IDLE;
        Node heroSprite = Icons.image(heroAsset, heroSize, () -> Icons.milkBottle(48));
        Node cowSprite = Icons.image(Assets.COW_IDLE, cowSize, () -> Icons.milkBottle(48));
        HBox duo = new HBox(8, heroSprite, cowSprite);
        duo.setAlignment(Pos.BOTTOM_CENTER);
        return duo;
    }

    private static HBox pageDots(int activeIndex) {
        HBox dots = new HBox(8);
        dots.setAlignment(Pos.CENTER_LEFT);
        for (int i = 0; i < 2; i++) {
            Circle c = new Circle(i == activeIndex ? 5.5 : 4.5);
            c.setFill(i == activeIndex ? Color.web("#fff8e7") : Color.rgb(255, 248, 231, 0.4));
            dots.getChildren().add(c);
        }
        return dots;
    }

    public void close() {
        setVisible(false);
        ui.refreshModal();
    }
}
