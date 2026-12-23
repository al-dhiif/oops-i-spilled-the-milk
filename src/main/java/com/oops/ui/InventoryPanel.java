package com.oops.ui;

import com.oops.core.GameState;
import com.oops.data.ResourceType;
import com.oops.data.Upgrade;
import com.oops.data.UpgradeType;
import com.oops.puzzle.Curriculum;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Inventori dalam bingkai buku: perkamen kiri = Panduan Bermain (beberapa halaman), halaman kiri buku = isi tas
 * (susu, koin, bahan), halaman kanan buku = catatan peternakan (hari, upgrade, keakraban Milki, progres Buka Buku Sakti).
 */
public class InventoryPanel extends BookPanel {

    private record GuidePage(String title, List<String> lines) {
    }

    private static GuidePage page(String title, String... lines) {
        return new GuidePage(title, List.of(lines));
    }

    /** Panduan bermain; setiap kalimat sudah dicocokkan dengan perilaku game yang sebenarnya. */
    private static final List<GuidePage> GUIDE = List.of(
            page("Bergerak",
                    "Klik tanah: kurirmu bersepeda ke titik itu.",
                    "Atau tahan ← → / A D untuk bersepeda sendiri.",
                    "▽ di atas benda atau warga berarti bisa diklik.",
                    "Tidak ada game over dan tidak ada batas waktu. Jam di HUD hanya hiasan."),
            page("Merawat Milki",
                    "Klik Milki lalu pilih Elus, Beri rumput, atau Perah susu.",
                    "Milki hanya mau diperah kalau sedang senang dan tidak lapar.",
                    "Klik rumput di ladang untuk memanen, lalu beri makan Milki.",
                    "Gudang menampung susu sesuai level kandang. Selama belum penuh, Milki bisa diperah lagi."),
            page("Mengantar Susu",
                    "Klik papan ROAD ➜ di ujung farm. Susu di gudang dimuat ke sepeda.",
                    "Klik warga untuk bicara. Ikon ! kuning = pesananmu siap diantar.",
                    "Hadiahnya koin dan bahan seperti rumput, ikan, kerang, atau jamur.",
                    "Pulang lewat papan ◀ FARM, HOME ➜, atau ikon rumah di HUD."),
            page("Buka Buku Sakti Java",
                    "Warga berikon </> biru memberi tantangan kode. Mulailah dari Farmer di farm.",
                    "Klik slot ?, klik keping kode, lalu ▶ Jalankan.",
                    "Salah tidak apa-apa: ada petunjuk dan tanpa hukuman.",
                    "Selesaikan semua tantangan satu Act untuk membuka wilayah baru."),
            page("Peta & Upgrade",
                    "Ikon peta menampilkan semua tempat, jenis jalan, dan warganya.",
                    "Di ujung Padang Rumput, klik ROAD ➜ lalu pilih arah di peta.",
                    "Kandang di-upgrade lewat kandang kayu di farm.",
                    "Sepeda di-upgrade di bengkel Yoyo setelah tantangan Act 3."));

    private static final String CARD_STYLE = "-fx-background-color: #2e2418, #f4ebcb; -fx-background-insets: 0, 2;"
            + "-fx-background-radius: 12, 10; -fx-padding: 6 10;";

    private final GameState state;
    private int guidePage;

    public InventoryPanel(UiRoot ui, GameState state) {
        super(ui, PanelKit.Tab.BAG);
        this.state = state;
    }

    @Override
    public void refresh() {
        setContent(guidePane(), itemsPage(), statsPage());
    }

    // ------------------------------------------------------------------ perkamen kiri: panduan bermain
    private Node guidePane() {
        guidePage = Math.max(0, Math.min(guidePage, GUIDE.size() - 1));
        GuidePage g = GUIDE.get(guidePage);

        VBox box = new VBox(10);
        box.setAlignment(Pos.TOP_CENTER);
        box.setStyle("-fx-padding: 8 8 6 8;"); // latar perkamen sudah ada di gambar bingkai
        Label head = new Label("Panduan Bermain");
        head.setStyle(Styles.TITLE.replace("22px", "20px"));

        VBox bullets = new VBox(8);
        for (String line : g.lines()) {
            bullets.getChildren().add(bullet(line));
        }
        VBox.setVgrow(bullets, Priority.ALWAYS);

        box.getChildren().addAll(head, PanelKit.pageTag(g.title().toUpperCase()), bullets,
                PanelKit.pager(guidePage, GUIDE.size(), p -> {
                    guidePage = p;
                    refresh();
                }));
        return box;
    }

    private static Node bullet(String text) {
        Label dot = new Label("•");
        dot.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #7a4e2a;");
        Label l = new Label(text);
        l.setWrapText(true);
        l.setMinHeight(Region.USE_PREF_SIZE); // jangan dipotong "..." saat halaman padat
        l.setMaxWidth(204);
        l.setStyle(com.oops.core.Fonts.message(15) + "-fx-text-fill: #3b2a1a;");
        HBox row = new HBox(6, dot, l);
        row.setAlignment(Pos.TOP_LEFT);
        return row;
    }

    // ------------------------------------------------------------------ halaman kiri buku: isi tas
    private Node itemsPage() {
        VBox box = new VBox(10);
        box.setAlignment(Pos.TOP_CENTER);
        box.setStyle("-fx-padding: 4 6 4 6;");

        List<Node> slots = new ArrayList<>();
        slots.add(slot(Icons.milkBottle(34), state.getCarriedMilk() + "/" + state.bikeSlots(), "Di sepeda"));
        slots.add(slot(Icons.milkBottle(34), state.getBarnStock() + "/" + state.barnCapacity(), "Di gudang"));
        slots.add(slot(Icons.coin(34), String.valueOf(state.getCoins()), "Koin"));
        for (ResourceType t : ResourceType.values()) {
            slots.add(slot(Icons.resource(t, 32), String.valueOf(state.getResource(t)), t.displayName()));
        }
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        for (int i = 0; i < slots.size(); i++) {
            grid.add(slots.get(i), i % 2, i / 2);
        }

        Label hint = new Label("Susu di gudang otomatis dimuat ke sepeda saat kamu berangkat dari farm.");
        hint.setWrapText(true);
        hint.setMinHeight(Region.USE_PREF_SIZE);
        hint.setStyle(com.oops.core.Fonts.message(14.5) + "-fx-text-fill: #4a3a28;");
        Region fill = new Region();
        VBox.setVgrow(fill, Priority.ALWAYS);

        box.getChildren().addAll(PanelKit.pageTag("INVENTORI"), grid, fill, hint);
        return box;
    }

    private static Node slot(Node icon, String value, String name) {
        StackPane iconBox = new StackPane(icon);
        iconBox.setMinSize(40, 40);
        iconBox.setPrefSize(40, 40);
        Label v = new Label(value);
        v.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #3b2a1a;");
        Label n = new Label(name);
        n.setStyle("-fx-font-size: 12px; -fx-text-fill: #6b5440;");
        HBox slot = new HBox(8, iconBox, new VBox(1, v, n));
        slot.setAlignment(Pos.CENTER_LEFT);
        slot.setMinSize(130, 56);
        slot.setPrefSize(130, 56);
        slot.setStyle(CARD_STYLE);
        return slot;
    }

    // ------------------------------------------------------------------ halaman kanan buku: catatan
    private Node statsPage() {
        VBox box = new VBox(8);
        box.setAlignment(Pos.TOP_CENTER);
        box.setStyle("-fx-padding: 4 6 4 6;");

        int barn = state.getLevel(UpgradeType.BARN);
        int bike = state.getLevel(UpgradeType.BIKE);
        int done = state.getCompletedChallenges().size();
        int total = Curriculum.all().size();

        box.getChildren().add(PanelKit.pageTag("CATATAN"));
        box.getChildren().add(statCard("Hari ke-" + state.getDay(),
                state.getDeliveries() + " pengantaran  •  " + String.format("%.1f km hari ini", state.distanceTodayKm()),
                null));
        box.getChildren().add(statCard("Upgrade",
                "Kandang Lv" + barn + "/" + Upgrade.MAX_LEVEL + ": " + Upgrade.effect(UpgradeType.BARN, barn) + "\n"
                        + "Sepeda Lv" + bike + "/" + Upgrade.MAX_LEVEL + ": " + Upgrade.effect(UpgradeType.BIKE, bike),
                null));
        // Bar hati = suasana hati Milki (dulu salah menampilkan XP, sehingga "Sangat senang" tampak rendah).
        // Keakraban (XP menuju level berikutnya) ditulis terpisah di bawahnya.
        box.getChildren().add(statCard("Milki  Lv" + state.getCowLevel(),
                "Suasana hati: " + state.cowMoodText() + " (" + Math.round(state.getCowMood()) + "%)",
                new VBox(3, PanelKit.heartBar(state.getCowMood() / 100.0, 190),
                        smallText("Keakraban: " + state.getCowXp() + "/" + state.cowXpForNextLevel()
                                + " XP menuju Lv" + (state.getCowLevel() + 1)))));
        box.getChildren().add(statCard("Buka Buku Sakti Java",
                state.allActsComplete() ? "Semua Act selesai ✔" : state.currentAct().label(),
                new VBox(3, PanelKit.progressBar(total == 0 ? 0 : done / (double) total, 236, "#6bb642", "#2f4a1c"),
                        smallText(done + "/" + total + " tantangan selesai"))));
        return box;
    }

    private static Node statCard(String title, String sub, Node extra) {
        Label t = new Label(title);
        t.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #3b2a1a;");
        Label s = smallText(sub);
        VBox card = new VBox(3, t, s);
        if (extra != null) {
            card.getChildren().add(extra);
        }
        card.setStyle(CARD_STYLE);
        card.setMinHeight(Region.USE_PREF_SIZE);
        return card;
    }

    private static Label smallText(String text) {
        Label l = new Label(text);
        l.setWrapText(true);
        l.setMinHeight(Region.USE_PREF_SIZE);
        l.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #6b5440;");
        return l;
    }
}
