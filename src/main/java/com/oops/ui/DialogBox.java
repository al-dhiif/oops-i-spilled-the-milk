package com.oops.ui;

import com.oops.MilkiApp;
import com.oops.core.Assets;
import com.oops.core.GameContext;
import com.oops.data.DialogLine;
import com.oops.data.DialogScript;
import com.oops.entity.Entity;
import com.oops.scene.GameScene;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;

/**
 * Dialog bergaya balon bicara (seperti referensi): balon putih membulat melayang di atas pembicara,
 * label nama berwarna (merah = Neha, biru = lainnya), teks muncul bertahap, klik untuk lanjut,
 * hingga 3 balon terakhir bertumpuk, tombol pilihan hijau di bawah balon terbaru.
 */
public class DialogBox extends VBox {

    private static final double CHARS_PER_SECOND = 45;
    private static final double BUBBLE_W = 400;
    private static final int MAX_STACK = 3;

    private final UiRoot ui;
    private final GameContext ctx;
    private final VBox stack = new VBox(16);
    private final HBox choices = new HBox(10);
    private final Polygon tail = new Polygon(0, 0, 26, 0, 13, 16);
    private final List<StackPane> bubbles = new ArrayList<>();

    private DialogScript script;
    private int lineIndex;
    private String fullText = "";
    private double shownChars;
    private Label currentText;
    private Entity anchor;

    public DialogBox(UiRoot ui, GameContext ctx) {
        super(0);
        this.ui = ui;
        this.ctx = ctx;
        setAlignment(Pos.TOP_CENTER);
        setFillWidth(false);
        tail.setFill(Color.web("#fffdf5"));
        tail.setStroke(Color.web("#2e2418"));
        tail.setStrokeWidth(3);
        choices.setAlignment(Pos.CENTER);
        choices.setPadding(new Insets(10, 0, 0, 0));
        getChildren().addAll(stack, tail, choices);
        setVisible(false);
        setOnMouseClicked(e -> {
            e.consume();
            advance();
        });
    }

    public boolean isOpen() {
        return isVisible();
    }

    public void show(DialogScript s) {
        if (s == null || s.lines().isEmpty()) {
            return;
        }
        boolean wasOpen = isOpen();
        script = s;
        lineIndex = 0;
        bubbles.clear();
        stack.getChildren().clear();
        showLine();
        setVisible(true);
        toFront();
        if (!wasOpen) {
            ctx.audio().pushOverlay(Assets.BGM_DIALOG);
        }
        ui.refreshModal();
        reposition();
    }

    private void showLine() {
        DialogLine line = script.lines().get(lineIndex);
        anchor = line.anchor();
        fullText = line.text();
        shownChars = 0;

        Label text = new Label("");
        text.setWrapText(true);
        text.setMaxWidth(BUBBLE_W - 48);
        text.setMinHeight(28);
        text.setStyle(com.oops.core.Fonts.message(21) + "-fx-text-fill: #2e2418;");
        StackPane body = new StackPane(text);
        body.setAlignment(Pos.CENTER_LEFT);
        body.setStyle(Styles.BUBBLE);
        body.setMinWidth(BUBBLE_W * 0.6);
        body.setMaxWidth(BUBBLE_W);
        currentText = text;

        StackPane bubble = new StackPane(body);
        bubble.setAlignment(Pos.TOP_LEFT);
        if (line.speaker() != null && !line.speaker().isBlank()) {
            Label tag = new Label(line.speaker());
            boolean hero = ctx.state().getHeroName().equals(line.speaker());
            tag.setStyle(hero ? Styles.NAME_TAG : Styles.NAME_TAG.replace("#c9372c", "#3d4fa3"));
            tag.setTranslateX(28);
            tag.setTranslateY(-18);
            StackPane.setMargin(body, new Insets(16, 0, 0, 0));
            bubble.getChildren().add(tag);
        }
        bubbles.add(bubble);
        while (bubbles.size() > MAX_STACK) {
            bubbles.remove(0);
        }
        stack.getChildren().setAll(bubbles);
        for (int i = 0; i < bubbles.size() - 1; i++) {
            bubbles.get(i).setOpacity(0.92);
        }
        choices.getChildren().clear();
    }

    private boolean isTyping() {
        return shownChars < fullText.length();
    }

    private boolean isLastLine() {
        return lineIndex >= script.lines().size() - 1;
    }

    /** Klik: selesaikan ketikan → baris berikutnya → (pilihan / tutup). */
    public void advance() {
        if (script == null) {
            return;
        }
        if (isTyping()) {
            shownChars = fullText.length();
            currentText.setText(fullText);
            onLineFullyShown();
            return;
        }
        if (!isLastLine()) {
            lineIndex++;
            showLine();
            return;
        }
        if (script.choices().isEmpty()) {
            close(null);
        }
    }

    private void onLineFullyShown() {
        if (isLastLine() && !script.choices().isEmpty() && choices.getChildren().isEmpty()) {
            boolean first = true;
            for (DialogScript.Choice c : script.choices()) {
                Button b = new Button(c.label());
                b.setStyle(first ? Styles.BUTTON_BIG : Styles.BUTTON_SOFT);
                b.setOnAction(e -> close(c.action()));
                choices.getChildren().add(b);
                first = false;
            }
        }
    }

    private void close(Runnable after) {
        DialogScript finished = script;
        script = null;
        setVisible(false);
        ctx.audio().popOverlay();
        ui.refreshModal();
        if (after != null) {
            after.run();
        }
        if (finished != null && finished.onFinish() != null) {
            finished.onFinish().run();
        }
    }

    /** Posisikan tumpukan balon tepat di atas pembicara (mengikuti kamera). */
    private void reposition() {
        applyCss();
        layout();
        double w = Math.max(prefWidth(-1), BUBBLE_W * 0.6);
        double h = prefHeight(-1);
        double sx;
        double topY;
        GameScene scene = ctx.scenes().getCurrent();
        if (anchor != null && scene != null) {
            sx = scene.getCamera().toScreenX(anchor.getX());
            topY = anchor.getBaseY() - anchor.height() - 8;
        } else {
            sx = MilkiApp.WIDTH / 2;
            topY = 360;
        }
        double cx = Math.max(w / 2 + 12, Math.min(MilkiApp.WIDTH - w / 2 - 12, sx));
        double y = Math.max(70, topY - h + choices.prefHeight(-1));
        setLayoutX(cx - w / 2);
        setLayoutY(Math.min(y, MilkiApp.HEIGHT - h - 10));
        // ekor balon menunjuk ke pembicara
        tail.setTranslateX(Math.max(-w / 2 + 40, Math.min(w / 2 - 40, sx - cx)));
    }

    public void update(double dt) {
        if (script == null) {
            return;
        }
        if (isTyping()) {
            shownChars = Math.min(fullText.length(), shownChars + CHARS_PER_SECOND * dt);
            currentText.setText(fullText.substring(0, (int) shownChars));
            if (!isTyping()) {
                onLineFullyShown();
            }
        }
        reposition();
    }
}
