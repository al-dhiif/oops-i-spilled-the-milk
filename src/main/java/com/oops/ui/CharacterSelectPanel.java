package com.oops.ui;

import com.oops.core.AssetManager;
import com.oops.core.Assets;
import com.oops.core.GameContext;
import com.oops.core.GameState;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/**
 * Layar awal: pilih kurir. Fay (perempuan) atau Lay (laki-laki), sesuai Game
 * Design Brief.
 * Pilihan hanya mengubah nama & tampilan; gameplay dan materi Java sama persis.
 */
public class CharacterSelectPanel extends StackPane {

    private final UiRoot ui;
    private final GameContext ctx;
    private Runnable onChosen;

    public CharacterSelectPanel(UiRoot ui, GameContext ctx, double width, double height) {
        this.ui = ui;
        this.ctx = ctx;
        setPrefSize(width, height);
        setStyle("-fx-background-color: rgba(28,22,14,0.78);");

        Label title = new Label("Pilih Karaktermu");
        title.setStyle("-fx-font-size: 40px; -fx-font-weight: bold; -fx-text-fill: #fff3d6;");
        Label sub = new Label("Kamu baru saja mewarisi peternakan sapi milik kakek di Lembah Hijau.\n"
                + "Jalankan peternakan dan hidupkan kembali pengiriman susu desa!");
        sub.setStyle(com.oops.core.Fonts.message(19) + "-fx-text-fill: #f1e6c6; -fx-text-alignment: center;"
                + "-fx-line-spacing: 4;");
        sub.setWrapText(true);
        sub.setMaxWidth(820);
        sub.setAlignment(Pos.CENTER);
        // judul + cerita dalam satu pita lembut agar rapi dan terbaca di atas latar
        VBox header = new VBox(8, title, sub);
        header.setAlignment(Pos.CENTER);
        header.setMaxWidth(900);
        header.setStyle("-fx-background-color: rgba(46,36,24,0.85); -fx-background-radius: 20;"
                + "-fx-border-color: #7a4e2a; -fx-border-width: 3; -fx-border-radius: 20; -fx-padding: 14 30 16 30;");

        HBox cards = new HBox(48,
                card(GameState.Gender.FEMALE, Assets.HERO_IDLE,
                        "Kurir muda yang ceria. Rajin, teliti, dan suka menyapa sapi."),
                card(GameState.Gender.MALE, Assets.LAY_IDLE,
                        "Kurir muda yang santai. Hobi ngebut, tapi selalu sampai tepat waktu."));
        cards.setAlignment(Pos.CENTER);

        Label note = new Label(
                "Klik salah satu kartu. Pilihan hanya mengubah nama & tampilan, materi Java tetap sama.");
        note.setStyle(com.oops.core.Fonts.message(17) + "-fx-text-fill: #d9c690;");

        VBox box = new VBox(26, header, cards, note);
        box.setAlignment(Pos.CENTER);
        getChildren().add(box);
        setVisible(false);
        setOnMouseClicked(e -> e.consume());
    }

    private Node card(GameState.Gender gender, String sprite, String desc) {
        Image img = AssetManager.get().image(sprite);
        Node pic;
        if (img != null) {
            ImageView iv = new ImageView(img);
            iv.setFitHeight(170);
            iv.setPreserveRatio(true);
            pic = iv;
        } else {
            pic = AssetManager.placeholder(170, 170, Color.web("#ff8a5c"), gender.heroName());
        }
        Label name = new Label(gender.heroName());
        name.setStyle(Styles.NAME_TAG.replace("20px", "26px")
                + (gender == GameState.Gender.MALE ? "-fx-background-color: #3d4fa3;" : ""));
        Label d = new Label(desc);
        d.setWrapText(true);
        d.setMaxWidth(260);
        d.setStyle(Styles.SMALL + "-fx-text-alignment: center;");
        Region spacer = new Region();
        spacer.setMinHeight(4);
        VBox card = new VBox(10, pic, name, d, spacer);
        card.setAlignment(Pos.CENTER);
        card.setPrefSize(320, 380);
        card.setStyle(Styles.PANEL);
        card.setCursor(Cursor.HAND);
        card.setEffect(new DropShadow(14, 0, 6, Color.rgb(0, 0, 0, 0.5)));
        card.setOnMouseEntered(e -> scale(card, 1.05));
        card.setOnMouseExited(e -> scale(card, 1.0));
        card.setOnMouseClicked(e -> {
            e.consume();
            choose(gender);
        });
        return card;
    }

    private static void scale(Node n, double s) {
        ScaleTransition t = new ScaleTransition(Duration.millis(120), n);
        t.setToX(s);
        t.setToY(s);
        t.play();
    }

    private void choose(GameState.Gender gender) {
        ctx.state().chooseHero(gender);
        setVisible(false);
        ui.hud().getLayer().setVisible(true);
        ui.refreshModal();
        if (onChosen != null) {
            Runnable r = onChosen;
            onChosen = null;
            r.run();
        }
    }

    public void show(Runnable chosen) {
        onChosen = chosen;
        // HUD (logo, papan koin, jam) disembunyikan agar tidak menumpuk di belakang
        // judul
        ui.hud().getLayer().setVisible(false);
        setVisible(true);
        toFront();
        ui.refreshModal();
    }

    public boolean isOpen() {
        return isVisible();
    }
}
