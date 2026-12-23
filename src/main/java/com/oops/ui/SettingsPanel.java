package com.oops.ui;

import com.oops.core.Settings;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Panel Settings (ref. screenshot Settings): Presentation (resolusi, fullscreen), Audio (musik, efek suara)
 * dan Accessibility (klik otomatis pada hewan, kursor besar). Kontrol 100% mouse.
 */
public class SettingsPanel extends StackPane {

    static final double W = 540;
    static final double H = 590;

    private static final String RED = "#c9372c";
    private static final String INK = "#3b2a1a";

    private final UiRoot ui;
    private final VBox body = new VBox(6);

    public SettingsPanel(UiRoot ui) {
        this.ui = ui;
        setPrefSize(W, H);
        setMinSize(W, H);
        setMaxSize(W, H);
        // kertas putih di dalam bingkai kayu bersama
        Region paper = new Region();
        paper.setStyle("-fx-background-color: #2e2418, #e8e3d0; -fx-background-insets: 0, 2;"
                + "-fx-background-radius: 6, 5;");
        paper.setMouseTransparent(true);
        StackPane.setMargin(paper, new Insets(PanelKit.FRAME_SLICE - 4));

        // bingkai garis putus-putus merah di dalam kertas
        Region dashed = new Region();
        dashed.setStyle("-fx-border-color: " + RED + "; -fx-border-style: segments(12, 7);"
                + "-fx-border-width: 3; -fx-border-radius: 6;");
        dashed.setMouseTransparent(true);
        StackPane.setMargin(dashed, new Insets(PanelKit.FRAME_SLICE + 8));

        body.setAlignment(Pos.TOP_CENTER);
        body.setPadding(new Insets(PanelKit.FRAME_SLICE + 14, PanelKit.FRAME_SLICE + 14,
                PanelKit.FRAME_SLICE + 6, PanelKit.FRAME_SLICE + 14));

        getChildren().addAll(PanelKit.frame(), paper, dashed, body,
                PanelKit.tabBar(ui, PanelKit.Tab.SETTINGS, this::close, () -> true));
        setVisible(false);
        setOnMouseClicked(e -> e.consume());
    }

    // ------------------------------------------------------------------ open/close
    public void open() {
        ui.closePanels();
        refresh();
        setVisible(true);
        toFront();
        ui.refreshModal();
    }

    public void close() {
        setVisible(false);
        ui.refreshModal();
    }

    public boolean isOpen() {
        return isVisible();
    }

    // ------------------------------------------------------------------ isi
    private void refresh() {
        Settings s = Settings.get();
        Stage stage = stage();

        Label title = new Label("SETTINGS");
        title.setMaxWidth(Double.MAX_VALUE);
        title.setAlignment(Pos.CENTER);
        title.setStyle("-fx-background-color: " + RED + "; -fx-text-fill: #f6efe0; -fx-font-size: 30px;"
                + "-fx-font-weight: bold; -fx-padding: 4 0 6 0; -fx-background-radius: 4;");
        Rectangle underline = new Rectangle(W - 70, 5, Color.web(RED));

        GridPane presentation = grid();
        row(presentation, 0, "Game Resolution", resolutionBox(stage));
        row(presentation, 1, "Fullscreen", checkbox(stage != null && stage.isFullScreen(), on -> {
            Stage st = stage();
            if (st != null) {
                st.setFullScreenExitHint("");
                st.setFullScreen(on);
            }
        }));

        GridPane audio = grid();
        row(audio, 0, "Music Volume", volume(s.getMusicLevel(), s::setMusicLevel));
        row(audio, 1, "Sounds Volume", volume(s.getSoundLevel(), s::setSoundLevel));

        GridPane access = grid();
        row(access, 0, "Auto click on animals", checkbox(s.isAutoClickAnimals(), s::setAutoClickAnimals));
        row(access, 1, "Bigger cursor", checkbox(s.isBiggerCursor(), s::setBiggerCursor));

        Region fill = new Region();
        VBox.setVgrow(fill, Priority.ALWAYS);

        body.getChildren().setAll(title, underline,
                section("PRESENTATION"), presentation,
                section("AUDIO"), audio,
                section("ACCESSIBILITY"), access,
                fill, hearts());
    }

    private Stage stage() {
        Window w = getScene() == null ? null : getScene().getWindow();
        return w instanceof Stage st ? st : null;
    }

    private static Label section(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + RED + "; -fx-font-size: 22px; -fx-font-weight: bold;");
        VBox.setMargin(l, new Insets(12, 0, 2, 0));
        return l;
    }

    private static GridPane grid() {
        GridPane g = new GridPane();
        g.setHgap(22);
        g.setVgap(10);
        ColumnConstraints left = new ColumnConstraints();
        left.setPercentWidth(55);
        left.setHalignment(HPos.RIGHT);
        ColumnConstraints right = new ColumnConstraints();
        right.setPercentWidth(45);
        right.setHalignment(HPos.LEFT);
        g.getColumnConstraints().addAll(left, right);
        return g;
    }

    private static void row(GridPane g, int r, String label, Node control) {
        Label l = new Label(label);
        l.setStyle("-fx-text-fill: " + INK + "; -fx-font-size: 16px;");
        g.add(l, 0, r);
        g.add(control, 1, r);
    }

    // ------------------------------------------------------------------ kontrol
    /** Kotak centang bergaya kertas: kotak krem, centang hijau. */
    private static Node checkbox(boolean initial, Consumer<Boolean> onChange) {
        boolean[] on = {initial};
        Label box = new Label();
        box.setMinSize(26, 26);
        box.setMaxSize(26, 26);
        box.setAlignment(Pos.CENTER);
        box.setCursor(Cursor.HAND);
        Runnable paint = () -> {
            box.setText(on[0] ? "✔" : "");
            box.setStyle("-fx-background-color: #2e2418, #d9cf93; -fx-background-insets: 0, 2;"
                    + "-fx-background-radius: 7, 5; -fx-text-fill: #5aa83a; -fx-font-size: 20px;"
                    + "-fx-font-weight: bold; -fx-padding: -4 0 0 2;");
        };
        paint.run();
        box.setOnMouseClicked(e -> {
            e.consume();
            on[0] = !on[0];
            paint.run();
            onChange.accept(on[0]);
        });
        return box;
    }

    /** ◀ ▮▮▮ ▶ : bar makin tinggi, bar terisi = level saat ini. Klik bar langsung juga bisa. */
    private static Node volume(int initial, IntConsumer onChange) {
        int[] level = {initial};
        HBox bars = new HBox(5);
        bars.setAlignment(Pos.BOTTOM_CENTER);
        List<Region> list = new ArrayList<>();
        Runnable paint = () -> {
            for (int i = 0; i < list.size(); i++) {
                list.get(i).setStyle("-fx-background-radius: 6; -fx-background-color: "
                        + (i < level[0] ? "#3b2a1a" : "#cfc6aa") + ";");
            }
        };
        for (int i = 0; i < Settings.MAX_LEVEL; i++) {
            Region bar = new Region();
            double h = 18 + i * 8;
            bar.setMinSize(12, h);
            bar.setMaxSize(12, h);
            bar.setCursor(Cursor.HAND);
            int target = i + 1;
            bar.setOnMouseClicked(e -> {
                e.consume();
                level[0] = level[0] == target ? target - 1 : target;
                paint.run();
                onChange.accept(level[0]);
            });
            list.add(bar);
            bars.getChildren().add(bar);
        }
        paint.run();
        Label down = arrow("◀", () -> {
            level[0] = Math.max(0, level[0] - 1);
            paint.run();
            onChange.accept(level[0]);
        });
        Label up = arrow("▶", () -> {
            level[0] = Math.min(Settings.MAX_LEVEL, level[0] + 1);
            paint.run();
            onChange.accept(level[0]);
        });
        HBox h = new HBox(10, down, bars, up);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    private static Label arrow(String s, Runnable r) {
        Label a = new Label(s);
        a.setCursor(Cursor.HAND);
        a.setStyle("-fx-text-fill: #2e2418; -fx-font-size: 14px; -fx-padding: 4;");
        a.setOnMouseClicked(e -> {
            e.consume();
            r.run();
        });
        return a;
    }

    /** Pilihan resolusi jendela (hanya yang muat di layar). Game diskalakan proporsional. */
    private Node resolutionBox(Stage stage) {
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        int[][] options = {{960, 540}, {1152, 648}, {1280, 720}, {1600, 900}, {1920, 1080}};
        ComboBox<String> box = new ComboBox<>();
        for (int[] o : options) {
            if (o[0] == 1280 || (o[0] <= screen.getWidth() && o[1] <= screen.getHeight())) {
                box.getItems().add(o[0] + " x " + o[1]);
            }
        }
        String current = stage == null ? "1280 x 720"
                : (int) Math.round(stage.getScene().getWidth()) + " x " + (int) Math.round(stage.getScene().getHeight());
        box.setValue(box.getItems().contains(current) ? current : box.getItems().get(0));
        box.setStyle("-fx-background-color: #2e2418, #e8a13a; -fx-background-insets: 0, 2;"
                + "-fx-background-radius: 14, 12; -fx-font-size: 13px; -fx-font-weight: bold;"
                + "-fx-text-fill: #2e2418; -fx-cursor: hand;");
        box.setPrefWidth(150);
        box.setOnAction(e -> {
            Stage st = stage();
            String v = box.getValue();
            if (st == null || v == null) {
                return;
            }
            String[] p = v.split(" x ");
            double w = Double.parseDouble(p[0]);
            double h = Double.parseDouble(p[1]);
            if (st.isFullScreen()) {
                st.setFullScreen(false);
            }
            // ukuran jendela = area game + bingkai jendela OS
            double frameW = st.getWidth() - st.getScene().getWidth();
            double frameH = st.getHeight() - st.getScene().getHeight();
            st.setWidth(w + frameW);
            st.setHeight(h + frameH);
            st.centerOnScreen();
            refreshLater();
        });
        return box;
    }

    private void refreshLater() {
        javafx.application.Platform.runLater(() -> {
            if (isOpen()) {
                refresh();
            }
        });
    }

    private static Node hearts() {
        HBox h = new HBox(14);
        h.setAlignment(Pos.CENTER);
        for (int i = 0; i < 12; i++) {
            Label l = new Label("♥");
            l.setStyle("-fx-text-fill: " + RED + "; -fx-font-size: 20px;");
            h.getChildren().add(l);
        }
        return h;
    }
}
