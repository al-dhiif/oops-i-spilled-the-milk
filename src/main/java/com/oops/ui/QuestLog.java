package com.oops.ui;

import com.oops.core.Assets;
import com.oops.core.GameState;
import com.oops.data.Quest;
import com.oops.puzzle.Act;
import com.oops.puzzle.CodeChallenge;
import com.oops.puzzle.Curriculum;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * Buku quest terbuka (ref. screenshot buku): daftar Friends di perkamen kiri,
 * halaman QUESTS di halaman kiri buku
 * dan detail quest di halaman kanan. Berisi pesanan susu aktif dan tantangan
 * Buku Sakti.
 * Tanpa batas waktu dan tanpa penalti. Kerangka (bingkai, tab, area isi) ada di
 * {@link BookPanel}.
 */
public class QuestLog extends BookPanel {

    private static final int FRIENDS_PER_PAGE = 4;
    private static final int QUESTS_PER_PAGE = 4;
    /**
     * Riwayat pesanan susu yang sudah selesai yang tetap ditampilkan (paling baru
     * dulu).
     */
    private static final int DONE_ORDERS_SHOWN = 6;
    /** Urut sesuai wilayah: pelanggan Act 1 dulu, lalu Act 2. */
    private static final String[] FRIENDS = { GameState.GRANDMA, GameState.YOYO, GameState.BARISTA,
            GameState.FISHERMAN, GameState.HERMIT };

    /** Status satu baris quest; urutan enum = urutan tampil di daftar. */
    private enum Status {
        READY, BLOCKED, ACTIVE, DONE
    }

    /** Satu baris quest di daftar: pesanan susu atau tantangan kode. */
    private record Entry(String title, String kind, String npc, String body, List<String> objectives,
            String note, Status status, String reward, boolean challenge) {
    }

    private final GameState state;
    private int friendPage;
    private int questPage;
    private int selected;

    public QuestLog(UiRoot ui, GameState state) {
        super(ui, PanelKit.Tab.QUESTS);
        this.state = state;
    }

    // ------------------------------------------------------------------ isi
    @Override
    public void refresh() {
        List<Entry> entries = entries();
        int pages = Math.max(1, (entries.size() + QUESTS_PER_PAGE - 1) / QUESTS_PER_PAGE);
        questPage = Math.max(0, Math.min(questPage, pages - 1));
        selected = Math.max(0, Math.min(selected, Math.max(0, entries.size() - 1)));

        setContent(friendsPane(), questsPage(entries, pages), detail(entries.isEmpty() ? null : entries.get(selected)));
    }

    /**
     * Isi daftar mengikuti Act yang sedang berjalan: hanya pelanggan yang
     * wilayahnya sudah terbuka, tantangan dari
     * Act yang terbuka, ditambah riwayat yang sudah selesai (bertanda ✔). Yang bisa
     * dikerjakan sekarang di atas.
     */
    private List<Entry> entries() {
        List<Entry> list = new ArrayList<>();
        for (Quest q : state.getActiveQuests()) {
            String npc = q.npcName();
            List<String> obj = new ArrayList<>();
            CodeChallenge pending = state.pendingChallengeFor(npc);
            Status st;
            String note = null;
            if (pending != null) {
                st = Status.BLOCKED;
                obj.add("☐ Selesaikan dulu tantangan \"" + pending.title() + "\" dari " + pending.giverNpc());
                note = npc + " baru mau menerima susu setelah tantangan kodenya selesai.";
            } else if (state.canDeliver(q)) {
                st = Status.READY;
                note = "Susu sudah cukup! Temui " + npc + " untuk menyerahkannya.";
            } else {
                st = Status.ACTIVE;
            }
            obj.add("☐ Antar " + q.milkRequired() + " susu (dibawa: " + state.getCarriedMilk() + ")");
            list.add(new Entry(q.title(), "Pesanan susu", npc, q.description(), obj, note, st, q.rewardText(), false));
        }
        for (Act act : Act.values()) {
            if (!state.isActUnlocked(act)) {
                continue;
            }
            for (CodeChallenge c : Curriculum.forAct(act)) {
                boolean done = state.isChallengeDone(c.id());
                Status st;
                String note = null;
                if (done) {
                    st = Status.DONE;
                } else if (state.pendingChallengeFor(c.giverNpc()) == c) {
                    st = Status.READY;
                    note = "Temui " + c.giverNpc() + " (ikon </> biru) untuk membuka Buka Buku Sakti.";
                } else {
                    st = Status.ACTIVE;
                    note = "Selesaikan dulu tantangan " + c.giverNpc() + " sebelumnya.";
                }
                list.add(new Entry(c.title(), "Tantangan Java · " + c.act().label().substring(0, 5), c.giverNpc(),
                        c.story(), List.of((done ? "☑ " : "☐ ") + "Selesaikan puzzle: " + c.concept()), note, st,
                        c.rewardCoins() + " koin", true));
            }
        }
        List<Quest> doneOrders = new ArrayList<>(state.getCompletedQuests());
        java.util.Collections.reverse(doneOrders);
        int shown = 0;
        for (Quest q : doneOrders) {
            if (shown++ >= DONE_ORDERS_SHOWN) {
                break;
            }
            list.add(new Entry(q.title(), "Pesanan susu", q.npcName(), q.description(),
                    List.of("☑ Antar " + q.milkRequired() + " susu"), null, Status.DONE, q.rewardText(), false));
        }
        // stabil: urutan asli dipertahankan di dalam status yang sama
        list.sort(java.util.Comparator.comparing(Entry::status));
        return list;
    }

    // ------------------------------------------------------------------ kiri:
    // Friends
    private Node friendsPane() {
        int pages = (FRIENDS.length + FRIENDS_PER_PAGE - 1) / FRIENDS_PER_PAGE;
        friendPage = Math.max(0, Math.min(friendPage, pages - 1));
        VBox box = new VBox(10);
        box.setAlignment(Pos.TOP_CENTER);
        // latar perkamen sudah ada di gambar bingkai
        box.setStyle("-fx-padding: 8 6 6 6;");
        Label head = new Label("Friends");
        head.setStyle(Styles.TITLE.replace("22px", "20px"));
        box.getChildren().add(head);

        VBox list = new VBox(14);
        for (int i = friendPage * FRIENDS_PER_PAGE; i < Math.min(FRIENDS.length,
                (friendPage + 1) * FRIENDS_PER_PAGE); i++) {
            list.getChildren().add(friendRow(FRIENDS[i]));
        }
        VBox.setVgrow(list, Priority.ALWAYS);
        box.getChildren().addAll(list, PanelKit.pager(friendPage, pages, p -> {
            friendPage = p;
            refresh();
        }));
        return box;
    }

    private Node friendRow(String name) {
        long done = state.getCompletedQuests().stream().filter(c -> c.npcName().equals(name)).count();
        boolean unlocked = state.isNpcUnlocked(name);
        Quest active = unlocked ? state.questFor(name) : null;
        Label n = new Label(name);
        n.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #3b2a1a;");
        HBox badges = new HBox(6);
        if (!unlocked) {
            badges.getChildren().add(badge("Act " + GameState.actOf(name).number(), "#9a9384"));
        } else if (state.pendingChallengeFor(name) != null) {
            badges.getChildren().add(badge("</>", "#3d6fb5"));
        } else if (active != null && state.canDeliver(active)) {
            badges.getChildren().add(badge("!", "#e8a13a"));
        }
        // tanda status ditempel di pojok foto (sama seperti kartu quest) agar nama
        // tidak terpotong
        StackPane photo = new StackPane(MapPanel.portraitCircle(portraitFor(name), 20, Color.web("#f6eed2")));
        if (!badges.getChildren().isEmpty()) {
            Node b = badges.getChildren().get(0);
            StackPane.setAlignment(b, Pos.TOP_RIGHT);
            b.setTranslateX(8);
            b.setTranslateY(-6);
            photo.getChildren().add(b);
        }
        VBox text = new VBox(3, n, PanelKit.heartBar(done / (double) GameState.friendshipOrders(name), 120));
        HBox r = new HBox(10, photo, text);
        r.setAlignment(Pos.CENTER_LEFT);
        r.setOpacity(unlocked ? 1.0 : 0.55);
        return r;
    }

    private static Label badge(String s, String color) {
        Label b = new Label(s);
        b.setAlignment(Pos.CENTER);
        b.setMinSize(28, 22);
        b.setMinWidth(Region.USE_PREF_SIZE);
        b.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 12; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-font-size: 13px; -fx-padding: 0 6;");
        return b;
    }

    private static String portraitFor(String npc) {
        return switch (npc) {
            case GameState.GRANDMA -> Assets.GRANDMA;
            case GameState.YOYO -> Assets.YOYO_PORTRAIT;
            case GameState.FISHERMAN -> Assets.FISHERMAN;
            case GameState.BARISTA -> Assets.BARISTA;
            case GameState.HERMIT -> Assets.HERMIT;
            case "Brinelle" -> Assets.BRINELLE;
            case com.oops.puzzle.Curriculum.BUS_DRIVER -> Assets.BUS_DRIVER;
            case "Farmer" -> Assets.FARMER;
            default -> Assets.COW_IDLE;
        };
    }

    // ------------------------------------------------------------------ buku:
    // QUESTS + detail
    /** Halaman kiri buku: daftar quest. (Halaman kanan = {@link #detail}.) */
    private Node questsPage(List<Entry> entries, int pages) {
        VBox left = new VBox(10);
        left.setAlignment(Pos.TOP_CENTER);
        left.setStyle("-fx-padding: 4 6 4 6;");
        left.getChildren().add(PanelKit.pageTag("QUESTS"));
        for (int i = questPage * QUESTS_PER_PAGE; i < Math.min(entries.size(),
                (questPage + 1) * QUESTS_PER_PAGE); i++) {
            left.getChildren().add(questCard(entries.get(i), i));
        }
        if (entries.isEmpty()) {
            Label none = new Label("Belum ada quest. Bicara dengan penduduk!");
            none.setStyle(Styles.SMALL);
            left.getChildren().add(none);
        }
        Region fill = new Region();
        VBox.setVgrow(fill, Priority.ALWAYS);
        left.getChildren().addAll(fill, PanelKit.pager(questPage, pages, p -> {
            questPage = p;
            selected = p * QUESTS_PER_PAGE;
            refresh();
        }));
        return left;
    }

    private Node questCard(Entry e, int index) {
        boolean sel = index == selected;
        Label title = new Label(e.title());
        title.setWrapText(true);
        title.setMaxWidth(158);
        title.setStyle("-fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #3b2a1a;");
        // jenis + siapa pemberinya, supaya jelas foto di kanan itu siapa
        Label kind = new Label((e.challenge() ? "Tantangan" : "Pesanan") + " · " + e.npc());
        kind.setMaxWidth(158);
        kind.setStyle("-fx-font-size: 11px; -fx-text-fill: " + (e.challenge() ? "#3d6fb5" : "#8a5a22") + ";");
        VBox texts = new VBox(1, title, kind);
        Node portrait = MapPanel.portraitCircle(portraitFor(e.npc()), 20, Color.web(sel ? "#f2c94c" : "#f6eed2"));
        StackPane portraitBox = new StackPane(portrait);
        // Tanda di foto konsisten: ✔ = selesai, ! = siap diserahkan/dikerjakan, </> =
        // perlu tantangan kode dulu.
        Label mark = switch (e.status()) {
            case DONE -> badge("✔", "#6bb642");
            case READY -> e.challenge() ? badge("</>", "#3d6fb5") : badge("!", "#e8a13a");
            case BLOCKED -> badge("</>", "#3d6fb5");
            case ACTIVE -> null;
        };
        if (mark != null) {
            StackPane.setAlignment(mark, Pos.TOP_RIGHT);
            portraitBox.getChildren().add(mark);
        }
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox card = new HBox(8, texts, sp, portraitBox);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMinHeight(58);
        card.setCursor(Cursor.HAND);
        card.setOpacity(e.status() == Status.DONE && !sel ? 0.8 : 1.0);
        card.setStyle("-fx-background-color: #2e2418, " + (sel ? "#d9cf93" : "#f4ebcb") + ";"
                + "-fx-background-insets: 0, 2; -fx-background-radius: 14, 12; -fx-padding: 6 10;");
        card.setOnMouseClicked(ev -> {
            ev.consume();
            selected = index;
            refresh();
        });
        return card;
    }

    private Node detail(Entry e) {
        VBox box = new VBox(12);
        if (e == null) {
            return box;
        }
        Label title = new Label(e.title());
        title.setWrapText(true);
        title.setMaxWidth(Double.MAX_VALUE);
        title.setStyle("-fx-background-color: #d9cf93; -fx-background-radius: 8; -fx-padding: 10 14;"
                + "-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #3b2a1a;");
        Label kind = new Label(e.kind() + " · dari " + e.npc());
        kind.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 0 8; -fx-text-fill: "
                + (e.challenge() ? "#3d6fb5" : "#8a5a22") + ";");
        Label body = new Label(e.body());
        body.setWrapText(true);
        body.setStyle(com.oops.core.Fonts.message(16.5) + "-fx-text-fill: #3b2a1a; -fx-padding: 0 8;");

        VBox checks = new VBox(4);
        boolean done = e.status() == Status.DONE;
        for (String o : e.objectives()) {
            Label check = new Label(o);
            check.setWrapText(true);
            check.setStyle("-fx-font-size: 14px; -fx-padding: 0 8; -fx-text-fill: "
                    + (o.startsWith("☑") ? "#2e7d32" : "#3b2a1a") + ";");
            checks.getChildren().add(check);
        }
        if (e.note() != null && !done) {
            Label note = new Label(e.note());
            note.setWrapText(true);
            String color = e.status() == Status.READY ? "#2e7d32" : "#8a5a22";
            note.setStyle(com.oops.core.Fonts.message(15.5) + "-fx-padding: 2 8; -fx-text-fill: " + color + ";");
            checks.getChildren().add(note);
        }

        Region fill = new Region();
        VBox.setVgrow(fill, Priority.ALWAYS);
        Label reward = new Label("Reward : " + e.reward() + (done ? "  (selesai ✔)" : ""));
        reward.setStyle("-fx-background-color: #2e2418, #a9d36a; -fx-background-insets: 0, 2;"
                + "-fx-background-radius: 14, 12; -fx-text-fill: #25400f; -fx-font-size: 14px;"
                + "-fx-font-weight: bold; -fx-padding: 4 16;");
        HBox rewardRow = new HBox(reward);
        rewardRow.setAlignment(Pos.CENTER);

        VBox page = new VBox(10, title, kind, body, checks, fill, rewardRow);
        VBox.setVgrow(page, Priority.ALWAYS);
        box.getChildren().add(page);
        box.setStyle("-fx-background-color: #f4ebcb; -fx-background-radius: 10; -fx-padding: 0 0 12 0;");
        VBox.setVgrow(box, Priority.ALWAYS);
        return box;
    }
}
