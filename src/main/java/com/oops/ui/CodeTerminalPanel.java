package com.oops.ui;

import com.oops.core.AssetManager;
import com.oops.core.Assets;
import com.oops.core.GameContext;
import com.oops.core.GameState;
import com.oops.puzzle.CodeBlank;
import com.oops.puzzle.CodeChallenge;
import com.oops.puzzle.FailureKind;
import com.oops.puzzle.FillInBlankChallenge;
import com.oops.puzzle.TokenKind;
import com.oops.puzzle.ValidationResult;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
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
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Duration;

/**
 * "Buku Sakti": layar puzzle kode berbasis keping (100% mouse).
 *
 * <p>
 * Alur: klik slot kosong → klik keping kode → tekan "Jalankan". Benar: konsol
 * mencetak hasil,
 * animasi sukses, penjelasan konsep, hadiah. Salah: animasi lucu + petunjuk
 * debugging; tanpa penalti,
 * bisa dicoba lagi sebanyak apa pun.
 */
public class CodeTerminalPanel extends StackPane {

    private static final Font MONO = Font.font("Monospaced", FontWeight.BOLD, 17);
    private static final Color CODE_TEXT = Color.web("#e8e6d9");
    private static final Pattern LEXER = Pattern.compile("(//.*)|(\"[^\"]*\")|('[^']*')|(\\w+)|(\\s+)|(.)");

    private final UiRoot ui;
    private final GameContext ctx;

    // ---- kiri ----
    private final Label npcName = new Label();
    private final StackPane npcPortrait = new StackPane();
    private final Label story = new Label();
    private final Label concept = new Label();
    private final Label hintBox = new Label();
    private final Pane stage = new Pane();
    private ImageView stageHero;
    private Node stageBottle;
    private Ellipse puddle;
    private ImageView stageCow;
    private Label stageCaption;

    // ---- kanan ----
    private final Label title = new Label();
    private final Label actChip = new Label();
    private final VBox codeBox = new VBox(4);
    private final FlowPane tray = new FlowPane(10, 10);
    private final VBox console = new VBox(2);
    private final Button runBtn = new Button("▶ Jalankan");
    private final Button resetBtn = new Button("↺ Reset");
    private final Button hintBtn = new Button("? Petunjuk");

    private FillInBlankChallenge challenge;
    private List<String> answers = new ArrayList<>();
    private final List<StackPane> slotNodes = new ArrayList<>();
    private int[] blankLine = new int[0];
    private int selected;
    private int wrongSlot = -1;
    private boolean solved;
    private Runnable onSolved;
    /**
     * Tingkat petunjuk per slot: 0 = jenis keping, 1 = coret pengecoh, 2 = jawaban.
     */
    private int[] hintLevel = new int[0];

    public CodeTerminalPanel(UiRoot ui, GameContext ctx) {
        this.ui = ui;
        this.ctx = ctx;
        setPrefSize(1200, 650);
        setMaxSize(1200, 650);
        setStyle("-fx-background-color: #2e2418, #3d6fb5, #2e2418, #ecdfb8;"
                + "-fx-background-insets: 0, 4, 12, 16; -fx-background-radius: 26, 23, 16, 13;");

        // ---------------- header ----------------
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2e2418;");
        actChip.setStyle("-fx-background-color: #3d6fb5; -fx-background-radius: 12; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-padding: 3 12;");
        Button close = new Button("Tutup ✕");
        close.setStyle(Styles.BUTTON_SOFT);
        close.setOnAction(e -> close());
        HBox header = new HBox(12, Icons.book(40), title, grow(), actChip, close);
        header.setAlignment(Pos.CENTER_LEFT);

        // ---------------- kiri ----------------
        npcName.setStyle(Styles.NAME_TAG.replace("#c9372c", "#3d4fa3").replace("20px", "17px"));
        story.setWrapText(true);
        story.setStyle("-fx-font-size: 15px; -fx-text-fill: #2e2418;");
        VBox storyCard = new VBox(8, new HBox(10, npcPortrait, npcName), story);
        ((HBox) storyCard.getChildren().get(0)).setAlignment(Pos.CENTER_LEFT);
        storyCard.setStyle("-fx-background-color: #fffdf5; -fx-background-radius: 16; -fx-border-color: #2e2418;"
                + "-fx-border-width: 2; -fx-border-radius: 16; -fx-padding: 12;");
        concept.setWrapText(true);
        concept.setStyle("-fx-background-color: #d9c690; -fx-background-radius: 10; -fx-padding: 6 10;"
                + "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #3b2a1a;");
        buildStage();
        hintBox.setWrapText(true);
        hintBox.setMinHeight(70);
        hintBox.setMaxWidth(Double.MAX_VALUE);
        hintBox.setStyle("-fx-background-color: #fff2a8; -fx-background-radius: 10; -fx-padding: 10;"
                + com.oops.core.Fonts.message(16.5)
                + "-fx-text-fill: #3b2a1a; -fx-border-color: #c9a227; -fx-border-radius: 10;");
        VBox left = new VBox(10, storyCard, concept, stage, hintBox);
        left.setPrefWidth(370);
        left.setMinWidth(370);

        // ---------------- kanan ----------------
        codeBox.setPadding(new Insets(14));
        codeBox.setStyle("-fx-background-color: #1f2a24; -fx-background-radius: 12;");
        Label trayTitle = new Label("Keping kode (klik untuk memasang ke slot terpilih):");
        trayTitle.setStyle(Styles.SMALL + "-fx-font-weight: bold;");
        tray.setPadding(new Insets(4, 0, 4, 0));
        runBtn.setStyle(Styles.BUTTON_BIG);
        runBtn.setOnAction(e -> run());
        resetBtn.setStyle(Styles.BUTTON_SOFT);
        resetBtn.setOnAction(e -> reset());
        hintBtn.setStyle(Styles.BUTTON_SOFT);
        hintBtn.setOnAction(e -> showHint());
        HBox buttons = new HBox(10, runBtn, resetBtn, hintBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);
        console.setPadding(new Insets(8, 12, 8, 12));
        ScrollPane consoleScroll = new ScrollPane(console);
        consoleScroll.setFitToWidth(true);
        consoleScroll.setPrefHeight(110);
        consoleScroll.setStyle("-fx-background: #11161a; -fx-background-color: #11161a; -fx-background-radius: 10;");
        Label consoleTitle = new Label("Konsol");
        consoleTitle.setStyle(Styles.SMALL + "-fx-font-weight: bold;");
        VBox right = new VBox(8, codeBox, trayTitle, tray, buttons, consoleTitle, consoleScroll);
        HBox.setHgrow(right, Priority.ALWAYS);

        HBox body = new HBox(18, left, right);
        VBox main = new VBox(12, header, body);
        main.setPadding(new Insets(26, 30, 24, 30));
        getChildren().add(main);
        setVisible(false);
        setOnMouseClicked(e -> e.consume());
    }

    // ================================================================== open /
    // close
    /**
     * Buka tantangan.
     *
     * @param c        tantangan (saat ini mendukung {@link FillInBlankChallenge})
     * @param giver    nama NPC pemberi
     * @param portrait aset potret NPC
     * @param solved   dijalankan sekali setelah pemain menekan "Selesai" pada kode
     *                 yang benar
     */
    public void open(CodeChallenge c, String giver, String portrait, Runnable solved) {
        if (!(c instanceof FillInBlankChallenge f)) {
            ui.hud().toast("Jenis tantangan ini belum didukung oleh Buka Buku Sakti.");
            return;
        }
        ui.closePanels();
        challenge = f;
        onSolved = solved;
        title.setText("Buku Sakti: " + c.title());
        actChip.setText(c.act().label());
        npcName.setText(giver);
        npcPortrait.getChildren().setAll(MapPanel.portraitCircle(portrait, 24, Color.web("#f6eed2")));
        story.setText(c.story());
        concept.setText("Konsep: " + c.concept());
        reset();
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

    // ================================================================== state
    private void reset() {
        solved = false;
        wrongSlot = -1;
        answers = new ArrayList<>(Arrays.asList(new String[challenge.blanks().size()]));
        hintLevel = new int[challenge.blanks().size()];
        selected = 0;
        runBtn.setText("▶ Jalankan");
        runBtn.setDisable(false);
        hintBtn.setDisable(false);
        resetBtn.setDisable(false);
        hintBox.setText("Klik slot [ ? ] di kode, lalu klik keping kode di bawahnya. "
                + "Kalau sudah lengkap, tekan ▶ Jalankan. Salah? Tidak apa-apa, coba lagi!");
        console.getChildren().setAll(consoleLine("> Siap. Lengkapi slot kosong lalu jalankan kodenya.", "#9aa5b1"));
        resetStage();
        renderCode();
        renderTray();
    }

    private void selectSlot(int i) {
        if (solved) {
            return;
        }
        if (i == selected && answers.get(i) != null) {
            answers.set(i, null); // klik ulang slot terpilih = kosongkan
        }
        selected = i;
        renderCode();
    }

    private void place(String token) {
        if (solved) {
            return;
        }
        int target = selected;
        if (target < 0 || target >= answers.size()) {
            target = firstEmpty();
        }
        if (target < 0) {
            return;
        }
        answers.set(target, token);
        if (target == wrongSlot) {
            wrongSlot = -1;
        }
        int next = firstEmpty();
        selected = next >= 0 ? next : target;
        renderCode();
    }

    private int firstEmpty() {
        for (int i = 0; i < answers.size(); i++) {
            if (answers.get(i) == null) {
                return i;
            }
        }
        return -1;
    }

    // ================================================================== render
    private void renderCode() {
        codeBox.getChildren().clear();
        slotNodes.clear();
        List<List<FillInBlankChallenge.Segment>> lines = challenge.lines();
        blankLine = new int[challenge.blanks().size()];
        for (int ln = 0; ln < lines.size(); ln++) {
            Label num = new Label(String.format("%2d", ln + 1));
            num.setFont(MONO);
            num.setTextFill(Color.web("#5d6b63"));
            num.setMinWidth(30);
            HBox row = new HBox(0, num, gap(10));
            row.setAlignment(Pos.CENTER_LEFT);
            row.setMinHeight(30);
            for (FillInBlankChallenge.Segment seg : lines.get(ln)) {
                if (seg.isBlank()) {
                    blankLine[seg.blank()] = ln + 1;
                    row.getChildren().add(slot(seg.blank()));
                } else {
                    row.getChildren().add(highlight(seg.text()));
                }
            }
            codeBox.getChildren().add(row);
        }
    }

    private Node gap(double w) {
        Region r = new Region();
        r.setMinWidth(w);
        return r;
    }

    /** Pewarnaan sintaks sederhana agar mirip IDE. */
    private TextFlow highlight(String text) {
        TextFlow flow = new TextFlow();
        Matcher m = LEXER.matcher(text);
        while (m.find()) {
            String tok = m.group();
            Text t = new Text(tok);
            t.setFont(MONO);
            if (m.group(1) != null) {
                t.setFill(Color.web("#7f9c8a"));
                t.setFont(Font.font("Monospaced", FontWeight.NORMAL, FontPosture.ITALIC, 17));
            } else if (m.group(4) != null) {
                TokenKind k = TokenKind.classify(tok);
                t.setFill(k == TokenKind.NAME ? CODE_TEXT : colorOf(k));
            } else if (m.group(2) != null || m.group(3) != null) {
                t.setFill(colorOf(TokenKind.STRING));
            } else {
                t.setFill(CODE_TEXT);
            }
            flow.getChildren().add(t);
        }
        return flow;
    }

    private StackPane slot(int i) {
        String token = answers.get(i);
        Label l = new Label(token == null ? "  ?  " : token.trim());
        l.setFont(MONO);
        StackPane s = new StackPane(l);
        s.setCursor(Cursor.HAND);
        s.setPadding(new Insets(1, 8, 1, 8));
        String border = i == wrongSlot ? "#ff5a4f" : i == selected ? "#f6d55c" : "#8fa39a";
        if (token == null) {
            l.setTextFill(Color.web("#c9d3cd"));
            s.setStyle("-fx-border-color: " + border + "; -fx-border-style: segments(6, 4); -fx-border-width: 2;"
                    + "-fx-border-radius: 8; -fx-background-color: rgba(255,255,255,0.06); -fx-background-radius: 8;");
        } else {
            l.setTextFill(Color.web("#1f2a24"));
            s.setStyle("-fx-background-color: " + hex(colorOf(TokenKind.classify(token))) + ";"
                    + "-fx-background-radius: 8; -fx-border-color: " + border + "; -fx-border-width: 2;"
                    + "-fx-border-radius: 8;");
        }
        s.setOnMouseClicked(e -> {
            e.consume();
            selectSlot(i);
        });
        slotNodes.add(s);
        return s;
    }

    private void renderTray() {
        tray.getChildren().clear();
        for (String token : challenge.tokens()) {
            Label l = new Label(token.trim());
            l.setFont(MONO);
            l.setTextFill(Color.web("#1f2a24"));
            StackPane chip = new StackPane(l);
            chip.setPadding(new Insets(6, 14, 6, 14));
            chip.setCursor(Cursor.HAND);
            chip.setStyle("-fx-background-color: #2e2418, " + hex(colorOf(TokenKind.classify(token))) + ";"
                    + "-fx-background-insets: 0, 2 2 4 2; -fx-background-radius: 10, 9;");
            chip.setOnMouseEntered(e -> chip.setTranslateY(-2));
            chip.setOnMouseExited(e -> chip.setTranslateY(0));
            chip.setOnMouseClicked(e -> {
                e.consume();
                place(token);
            });
            tray.getChildren().add(chip);
        }
    }

    static Color colorOf(TokenKind k) {
        return switch (k) {
            case TYPE -> Color.web("#c49cf0");
            case KEYWORD -> Color.web("#7fb2f0");
            case NUMBER -> Color.web("#f5a35b");
            case OPERATOR -> Color.web("#c3ccd4");
            case STRING -> Color.web("#9bd36a");
            case CHAR -> Color.web("#5fd1c0");
            case BOOLEAN -> Color.web("#f08aa0");
            case NAME -> Color.web("#8fd6d6");
            case SYMBOL -> Color.web("#e0c48f");
        };
    }

    private static String hex(Color c) {
        return String.format("#%02x%02x%02x", (int) (c.getRed() * 255), (int) (c.getGreen() * 255),
                (int) (c.getBlue() * 255));
    }

    private Label consoleLine(String text, String color) {
        Label l = new Label(text);
        l.setWrapText(true);
        l.setFont(Font.font("Monospaced", FontWeight.BOLD, 15));
        l.setTextFill(Color.web(color));
        return l;
    }

    // ================================================================== run
    private void run() {
        if (solved) {
            finish();
            return;
        }
        ValidationResult r = challenge.validate(answers);
        console.getChildren().setAll(consoleLine("> java BukuPanduan", "#9aa5b1"));
        if (r.success()) {
            solved = true;
            wrongSlot = -1;
            selected = -1;
            renderCode();
            for (String out : challenge.consoleOutput()) {
                console.getChildren().add(consoleLine(out, "#9bd36a"));
            }
            console.getChildren().add(consoleLine("✔ Kode berjalan lancar! +" + challenge.rewardCoins() + " koin",
                    "#f6d55c"));
            hintBox.setText("Kenapa begitu? " + challenge.explanation());
            runBtn.setText("Selesai ✔");
            resetBtn.setDisable(true);
            hintBtn.setDisable(true);
            playSuccess();
        } else {
            wrongSlot = r.wrongBlank();
            selected = r.wrongBlank();
            renderCode();
            int line = r.wrongBlank() >= 0 && r.wrongBlank() < blankLine.length ? blankLine[r.wrongBlank()] : 0;
            console.getChildren().add(consoleLine("✗ Baris " + line + ": " + r.hint(), "#ff8a7a"));
            console.getChildren().add(consoleLine("  Tidak ada penalti. Perbaiki slot yang merah, lalu jalankan lagi.",
                    "#9aa5b1"));
            hintBox.setText("Petunjuk debugging: " + r.hint());
            playFailure(r.failure());
            shake(slotNodes.get(Math.max(0, r.wrongBlank())));
        }
    }

    /**
     * Petunjuk bertahap untuk slot terpilih (atau slot pertama yang masih
     * kosong/salah):
     * klik 1 = jenis keping yang dibutuhkan + kandidatnya, klik 2 = satu pengecoh
     * dicoret beserta alasannya,
     * klik 3 = jawabannya. Keping yang sudah terpasang tapi salah langsung diberi
     * alasan khususnya.
     */
    private void showHint() {
        int n = challenge.blanks().size();
        int i = selected >= 0 && selected < n ? selected : -1;
        // slot terpilih sudah benar → pindah ke slot pertama yang kosong atau salah
        if (i < 0 || challenge.blanks().get(i).accepts(answers.get(i))) {
            i = -1;
            for (int k = 0; k < n; k++) {
                if (!challenge.blanks().get(k).accepts(answers.get(k))) {
                    i = k;
                    break;
                }
            }
        }
        if (i < 0) {
            hintBox.setText("Semua slot sudah benar! Tekan ▶ Jalankan untuk menguji kodenya.");
            return;
        }
        selected = i;
        renderCode();
        CodeBlank b = challenge.blanks().get(i);
        String answer = correctToken(b);
        String token = answers.get(i);
        String where = "Slot di baris " + blankLine[i] + "  ( " + lineWithGap(i) + " )\n";

        if (token != null) {
            // keping salah sudah terpasang: alasan khusus untuk keping itu
            hintLevel[i] = Math.max(hintLevel[i], 1);
            hintBox.setText(where + "\"" + token.trim() + "\" belum tepat. " + b.hintFor(token)
                    + "\nKlik slotnya lagi untuk mengosongkan, lalu pilih keping lain.");
            return;
        }
        int level = Math.min(hintLevel[i], 2);
        String text;
        if (level == 0) {
            List<String> same = new ArrayList<>();
            for (String t : challenge.tokens()) {
                if (category(t).equals(category(answer)) && !same.contains(t.trim())) {
                    same.add(t.trim());
                }
            }
            text = "Petunjuk 1/3: slot ini butuh " + category(answer) + "."
                    + (same.size() > 1 ? " Kandidatnya: " + String.join("  ", same) + "." : "")
                    + " Baca lagi ceritanya: apa yang harus terjadi di baris ini?";
        } else if (level == 1) {
            String wrongTok = null;
            String reason = null;
            for (var e : b.wrongHints().entrySet()) {
                wrongTok = e.getKey();
                reason = e.getValue();
                break;
            }
            text = wrongTok == null
                    ? "Petunjuk 2/3: " + b.defaultHint()
                    : "Petunjuk 2/3: bukan \"" + wrongTok.trim() + "\". " + reason;
        } else {
            text = "Petunjuk 3/3: jawabannya \"" + answer.trim() + "\". Klik keping itu untuk memasangnya.";
        }
        hintLevel[i] = level + 1;
        hintBox.setText(where + text);
    }

    /**
     * Satu jawaban benar yang tersedia di keping (urutan keping dipakai agar
     * konsisten).
     */
    private String correctToken(CodeBlank b) {
        for (String t : challenge.tokens()) {
            if (b.accepts(t)) {
                return t;
            }
        }
        return b.accepted().iterator().next();
    }

    /** Kategori keping dalam bahasa sehari-hari, untuk petunjuk tingkat pertama. */
    private static String category(String token) {
        String t = token.trim();
        return switch (TokenKind.classify(t)) {
            case TYPE -> "sebuah tipe data (mis. int, double, String, boolean)";
            case KEYWORD -> "sebuah kata kunci Java (mis. if, else, for, while, switch, return)";
            case NUMBER -> "sebuah angka";
            case STRING -> "sebuah teks (String) di dalam tanda kutip";
            case CHAR -> "sebuah karakter (char) di dalam tanda kutip tunggal";
            case BOOLEAN -> "nilai boolean: true atau false";
            case NAME -> "sebuah nama (variabel atau method)";
            case SYMBOL -> "sebuah simbol/tanda baca";
            case OPERATOR -> switch (t) {
                case ">", "<", ">=", "<=", "==", "!=" -> "operator perbandingan (>, <, ==, ...)";
                case "&&", "||", "!" -> "operator logika (&&, ||, !)";
                case "++", "--" -> "operator naik/turun satu (++ atau --)";
                case "=", "+=", "-=", "*=", "/=" -> "operator pemberian nilai (=, +=, ...)";
                default -> "operator aritmetika (+, -, *, /, %)";
            };
        };
    }

    /**
     * Baris kode tempat slot berada, dengan slot itu ditulis "___" dan slot lain
     * sesuai isinya.
     */
    private String lineWithGap(int blank) {
        for (List<FillInBlankChallenge.Segment> line : challenge.lines()) {
            boolean here = line.stream().anyMatch(sg -> sg.isBlank() && sg.blank() == blank);
            if (!here) {
                continue;
            }
            StringBuilder sb = new StringBuilder();
            for (FillInBlankChallenge.Segment sg : line) {
                if (!sg.isBlank()) {
                    sb.append(sg.text());
                } else if (sg.blank() == blank) {
                    sb.append(" ___ ");
                } else {
                    String a = answers.get(sg.blank());
                    sb.append(a == null ? " ? " : a.trim());
                }
            }
            return sb.toString().trim().replaceAll("\\s+", " ");
        }
        return "";
    }

    private void finish() {
        Runnable r = onSolved;
        onSolved = null;
        close();
        if (r != null) {
            r.run();
        }
    }

    // ================================================================== panggung
    // animasi
    private void buildStage() {
        stage.setPrefSize(370, 170);
        stage.setMinSize(370, 170);
        stage.setMaxSize(370, 170);
        Rectangle clip = new Rectangle(370, 170);
        clip.setArcWidth(20);
        clip.setArcHeight(20);
        stage.setClip(clip);
        Rectangle sky = new Rectangle(370, 170);
        sky.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#8fd0ff")), new Stop(1, Color.web("#e6f6ff"))));
        Rectangle grass = new Rectangle(0, 128, 370, 42);
        grass.setFill(Color.web("#7cc25a"));
        Rectangle road = new Rectangle(0, 134, 370, 14);
        road.setFill(Color.web("#d8c79a"));
        stage.getChildren().addAll(sky, grass, road);

        stageCow = imageView(Assets.COW_IDLE, 78);
        stageCow.setLayoutX(250);
        stageCow.setLayoutY(64);
        puddle = new Ellipse(205, 142, 34, 7);
        puddle.setFill(Color.WHITE);
        puddle.setStroke(Color.web("#c9d3cd"));
        stageBottle = Icons.milkBottle(46);
        stageBottle.setLayoutX(190);
        stageBottle.setLayoutY(96);
        stageHero = imageView(Assets.HERO_IDLE, 92);
        stageHero.setLayoutX(20);
        stageHero.setLayoutY(48);
        stageCaption = new Label();
        stageCaption.setStyle("-fx-background-color: rgba(46,36,24,0.85); -fx-text-fill: #fff8e7;"
                + "-fx-font-weight: bold; -fx-padding: 4 10; -fx-background-radius: 10;");
        stageCaption.setLayoutX(10);
        stageCaption.setLayoutY(10);
        stage.getChildren().addAll(stageCow, puddle, stageBottle, stageHero, stageCaption);
    }

    private ImageView imageView(String asset, double h) {
        Image img = AssetManager.get().image(asset);
        ImageView iv = new ImageView(img);
        iv.setFitHeight(h);
        iv.setPreserveRatio(true);
        return iv;
    }

    /**
     * Gambar hero panggung: GIF mengayuh saat bergerak, gambar statis saat diam.
     */
    private void setStageHero(boolean moving) {
        boolean male = ctx.state().getGender() == GameState.Gender.MALE;
        String heroAsset = moving
                ? (male ? Assets.LAY_PEDALING : Assets.HERO_PEDALING)
                : (male ? Assets.LAY_IDLE : Assets.HERO_IDLE);
        stageHero.setImage(AssetManager.get().image(heroAsset));
    }

    private void resetStage() {
        setStageHero(false);
        for (Node n : new Node[] { stageHero, stageBottle, stageCow }) {
            n.setRotate(0);
            n.setTranslateX(0);
            n.setTranslateY(0);
            n.setScaleX(1);
            n.setScaleY(1);
        }
        puddle.setScaleX(0);
        puddle.setScaleY(0);
        stageCaption.setText("Panggung uji coba");
        stageCaption.setOpacity(1);
    }

    private void playFailure(FailureKind kind) {
        resetStage();
        stageCaption.setText(kind == null ? "Hmm..." : kind.caption());
        if (kind == FailureKind.SPILLED_MILK) {
            RotateTransition tip = new RotateTransition(Duration.millis(450), stageBottle);
            tip.setToAngle(100);
            ScaleTransition spill = new ScaleTransition(Duration.millis(600), puddle);
            spill.setToX(1);
            spill.setToY(1);
            new SequentialTransition(tip, spill).play();
        } else if (kind == FailureKind.SPINNING_BIKE) {
            RotateTransition spin = new RotateTransition(Duration.millis(1400), stageHero);
            spin.setByAngle(1080);
            setStageHero(true);
            spin.setOnFinished(e -> setStageHero(false));
            spin.play();
        } else {
            RotateTransition wobble = new RotateTransition(Duration.millis(140), stageCow);
            wobble.setFromAngle(-9);
            wobble.setToAngle(9);
            wobble.setCycleCount(8);
            wobble.setAutoReverse(true);
            wobble.setOnFinished(e -> stageCow.setRotate(0));
            wobble.play();
        }
    }

    private void playSuccess() {
        resetStage();
        stageCaption.setText("Berhasil! Sepeda bergerak sesuai kode.");
        setStageHero(true);
        TranslateTransition ride = new TranslateTransition(Duration.millis(900), stageHero);
        ride.setToX(110);
        ride.setInterpolator(Interpolator.EASE_BOTH);
        ride.setOnFinished(e -> setStageHero(false));
        TranslateTransition hop = new TranslateTransition(Duration.millis(220), stageBottle);
        hop.setByY(-22);
        hop.setAutoReverse(true);
        hop.setCycleCount(4);
        ScaleTransition happyCow = new ScaleTransition(Duration.millis(260), stageCow);
        happyCow.setToX(1.12);
        happyCow.setToY(1.12);
        happyCow.setAutoReverse(true);
        happyCow.setCycleCount(4);
        FadeTransition blink = new FadeTransition(Duration.millis(300), stageCaption);
        blink.setFromValue(0.4);
        blink.setToValue(1);
        blink.setCycleCount(4);
        new ParallelTransition(ride, hop, happyCow, blink).play();
    }

    private static void shake(Node n) {
        TranslateTransition t = new TranslateTransition(Duration.millis(60), n);
        t.setFromX(-6);
        t.setToX(6);
        t.setCycleCount(6);
        t.setAutoReverse(true);
        t.setOnFinished(e -> n.setTranslateX(0));
        t.play();
    }

    private static Region grow() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }
}
