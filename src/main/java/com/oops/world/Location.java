package com.oops.world;

import com.oops.core.Assets;
import com.oops.data.ResourceType;
import com.oops.entity.Npc;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.paint.Color;

/** Data sebuah area: ukuran, warna, BGM, props, NPC, dan resource. */
public class Location {

    public enum Id { FARM, PLAINS, SEASIDE, FOREST }

    /** Bangunan/dekor. {@code clickMessage} != null → bisa diklik dan memunculkan pesan. */
    public record PropSpec(String asset, double x, double height, double placeholderWidth,
                           Color color, String label, String clickMessage) {
    }

    /** {@code portrait} = gambar di dialog box (null = sama dengan sprite). */
    public record NpcSpec(String name, String asset, String portrait, double x, double height, Npc.Role role,
                          List<String> lines) {
    }

    public record ResourceSpec(ResourceType type, double x) {
    }

    private final Id id;
    private final String displayName;
    private final double width;
    private final Color skyTop;
    private final Color skyBottom;
    private final Color grass;
    private final Color hills;
    private final String bgm;
    private String farBackground;
    private String nearBackground;
    private final List<PropSpec> props = new ArrayList<>();
    private final List<NpcSpec> npcs = new ArrayList<>();
    private final List<ResourceSpec> resources = new ArrayList<>();

    public Location(Id id, String displayName, double width, Color skyTop, Color skyBottom,
                    Color grass, Color hills, String bgm) {
        this.id = id;
        this.displayName = displayName;
        this.width = width;
        this.skyTop = skyTop;
        this.skyBottom = skyBottom;
        this.grass = grass;
        this.hills = hills;
        this.bgm = bgm;
    }

    public Location prop(String asset, double x, double height, double phWidth, Color color, String label,
                         String clickMessage) {
        props.add(new PropSpec(asset, x, height, phWidth, color, label, clickMessage));
        return this;
    }

    /**
     * Latar: {@code far} = langit/pemandangan (parallax lambat), {@code near} = pagar/jalan/rumput.
     * {@code near == null} → {@code far} dipakai utuh sebagai satu lapisan (mis. hutan yang pohonnya menembus garis tanah).
     */
    public Location backgrounds(String far, String near) {
        this.farBackground = far;
        this.nearBackground = near;
        return this;
    }

    public Location npc(String name, String asset, double x, double height, Npc.Role role, String... lines) {
        npcs.add(new NpcSpec(name, asset, null, x, height, role, List.of(lines)));
        return this;
    }

    public Location npc(String name, String asset, String portrait, double x, double height, Npc.Role role,
                        String... lines) {
        npcs.add(new NpcSpec(name, asset, portrait, x, height, role, List.of(lines)));
        return this;
    }

    public Location resource(ResourceType type, double... xs) {
        for (double x : xs) {
            resources.add(new ResourceSpec(type, x));
        }
        return this;
    }

    /** Act minimum agar lokasi bisa dikunjungi (wilayah terbuka bertahap sesuai Game Design Brief). */
    public com.oops.puzzle.Act requiredAct() {
        return switch (id) {
            case FARM, PLAINS -> com.oops.puzzle.Act.ACT_1;
            case SEASIDE, FOREST -> com.oops.puzzle.Act.ACT_2;
        };
    }

    public Id id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public double width() {
        return width;
    }

    public Color skyTop() {
        return skyTop;
    }

    public Color skyBottom() {
        return skyBottom;
    }

    public Color grass() {
        return grass;
    }

    public Color hills() {
        return hills;
    }

    public String bgm() {
        return bgm;
    }

    public String farBackground() {
        return farBackground;
    }

    public String nearBackground() {
        return nearBackground;
    }

    public List<PropSpec> props() {
        return props;
    }

    public List<NpcSpec> npcs() {
        return npcs;
    }

    public List<ResourceSpec> resources() {
        return resources;
    }

    // ================================================================== data area

    private static final Color WOOD = Color.web("#a0673a");
    private static final Color RED = Color.web("#c9483e");
    private static final Color STONE = Color.web("#9aa3ad");
    private static final Color TEAL = Color.web("#3e9e9a");
    private static final Color WOOL = Color.web("#f3efe6");

    public static Location farm() {
        return new Location(Id.FARM, "Peternakan Lembah Hijau", 2400,
                Color.web("#9fd8ff"), Color.web("#e8f7ff"), Color.web("#8ccf5c"), Color.web("#6fb36b"),
                Assets.BGM_FARM)
                .backgrounds(Assets.BG_MOUNTAIN, Assets.BG_FAR)
                .prop(Assets.FARM, 330, 380, 400, RED, "Farm", "Rumah kecilmu. Hangat dan nyaman.")
                .prop(Assets.OLD_BARN_HAY, 1560, 210, 600, Color.web("#e0b84f"), "Gudang Jerami",
                        "Tumpukan jerami. Rumput segar ada di ladang sekitar.")
                .prop(Assets.TRACTOR_SMALL, 2010, 160, 200, Color.web("#3f8f4f"), "Traktor",
                        "Traktor tua. Kipasnya masih berputar kalau ada angin.");
        // OldBarnWood (kandang) dibuat khusus di FarmScene karena membuka panel upgrade.
    }

    public static Location plains() {
        return new Location(Id.PLAINS, "Desa Padang Rumput", 4300,
                Color.web("#8fd0ff"), Color.web("#fff3d6"), Color.web("#9bd36a"), Color.web("#79b866"),
                Assets.BGM_PLAINS_FOREST)
                .backgrounds(Assets.BG_MOUNTAIN, Assets.BG_FAR)
                .prop(Assets.CABIN_1, 560, 300, 450, WOOD, "Kabin", "Kabin kayu beratap rumput. Ada kotak surat merah.")
                .prop(Assets.BENCH, 950, 70, 120, WOOD, "Bangku",
                        "Bangku taman. Istirahat sebentar? Tidak ada yang terburu-buru.")
                .prop(Assets.BUS_STOP, 1320, 220, 320, STONE, "Halte Bus", null)
                .prop(Assets.VENDING_RED, 1700, 150, 150, RED, "Vending", "Mesin minuman ini rusak. Untung ada susu segar.")
                .prop(Assets.GRANDMA_TOWER, 2420, 320, 320, STONE, "Menara", "Menara di samping toko roti Grandma Yuma.")
                .prop(Assets.GRANDMA_CABIN, 2760, 260, 310, WOOD, "Toko Roti Grandma", null)
                .prop(Assets.REPAIR_TRUCK_SIGN, 3300, 90, 100, Color.web("#e8a33d"), "Papan Yoyo's",
                        "Yoyo's Repair Shop: upgrade sepeda di sini!")
                .npc(com.oops.puzzle.Curriculum.BUS_DRIVER, Assets.BUS_DRIVER, 1440, 140, Npc.Role.AMBIENT,
                        "Iya nih, busnya masih dalam perjalanan. Tapi tidak masalah, menunggu di halte sambil menikmati angin sepoi-sepoi padang rumput rasanya damai sekali.",
                        "Kalau kamu kayuh terus ke arah kanan melewati halte ini, kamu akan sampai di toko roti Grandma Yuma dan bengkel truk milik Yoyo. Mampirlah, mereka sudah menunggu kiriman susu segar!")
                .npc(com.oops.core.GameState.GRANDMA, Assets.GRANDMA, 2960, 110, Npc.Role.CUSTOMER,
                        "Harum roti panggang baru saja matang, senang sekali kamu mampir ke toko roti Grandma.")
                .npc(com.oops.core.GameState.YOYO, Assets.YOYO, Assets.YOYO_PORTRAIT, 3600, 300,
                        Npc.Role.CUSTOMER_MECHANIC,
                        "Selamat datang di Yoyo's Repair Shop—bengkel rakit dan modifikasi sepeda paling andal di Lembah Hijau!")
                .resource(ResourceType.GRASS, 300, 1100, 1900, 2250, 3150, 3950);
    }

    public static Location seaside() {
        return new Location(Id.SEASIDE, "Simpang Sungai", 3700,
                Color.web("#7ec8f2"), Color.web("#e6fbff"), Color.web("#e9d9a6"), Color.web("#5fb3d6"),
                Assets.BGM_SEASIDE)
                .backgrounds(Assets.BG_FAR, Assets.BG_FAR)
                .prop(Assets.FISH_SHACK, 600, 360, 300, TEAL, "Fish Shack Chowder", null)
                .prop(Assets.FISH_FLAG, 880, 260, 120, RED, "Bendera Ikan", "Bendera ikan berkibar ditiup angin laut.")
                .prop(Assets.TRAIN, 1600, 200, 750, Color.web("#d27a3a"), "Kereta", "Kereta tua di tepi pantai. Sepertinya jadi kafe.")
                .prop(Assets.NEW_BUS, 2350, 200, 500, Color.web("#f0c53d"), "Bus Baru", "Bus baru yang mengkilap.")
                .prop(Assets.OVERGROWN_BUS, 2950, 200, 480, Color.web("#6f9b5a"), "Bus Berlumut", "Bus lama ditumbuhi tanaman.")
                .npc(com.oops.core.GameState.BARISTA, Assets.BARISTA, 790, 140, Npc.Role.CUSTOMER,
                        "Selamat datang di kafe Chowder! Tidak ada yang lebih nikmat daripada secangkir kopi susu hangat sambil memandangi tepi sungai.")
                // Sprite Fisherman berpose duduk: tampil di atas Bangku Ikan (lihat Npc), bukan di tanah.
                .npc(com.oops.core.GameState.FISHERMAN, Assets.BENCH_FISH_OVERGROWN, Assets.FISHERMAN, 3330, 90,
                        Npc.Role.CUSTOMER, "Angin sungai hari ini sejuk sekali, Nak. Enak rasanya duduk di bangku kayu sambil menunggu waktu melaut.")
                .resource(ResourceType.SHELL, 400, 1300, 2000, 3050)
                .resource(ResourceType.FISH, 1020, 2650, 3450);
    }

    public static Location forest() {
        return new Location(Id.FOREST, "Hutan Kabut", 3200,
                Color.web("#a7d8b8"), Color.web("#eef7e4"), Color.web("#5fa252"), Color.web("#3f7f4a"),
                Assets.BGM_PLAINS_FOREST)
                .backgrounds(Assets.BG_FOREST_ROAD, null)
                .prop(Assets.SHRINE_TORI, 1650, 330, 370, RED, "Kuil Tori", "Kuil kecil yang damai di tengah hutan.")
                .prop(Assets.BENCH, 2470, 75, 130, WOOD, "Bangku", "Bangku kayu di tepi hutan. Tempat Brinelle beristirahat.")
                .npc(com.oops.core.GameState.HERMIT, Assets.HERMIT, 850, 140, Npc.Role.CUSTOMER,
                        "Hmm... langkah sepeda di tengah Hutan Kabut? Jarang sekali ada yang berkunjung sampai ke tempat sunyi ini.")
                .npc("Brinelle", Assets.BRINELLE, 2300, 160, Npc.Role.AMBIENT,
                        "Pohon-pohon rindang di sini menjaga tanah tetap lembap, makanya jamur-jamur merah tumbuh subur di sepanjang jalan.",
                        "Tentu saja boleh! Petik saja jamur di sekitar hutan secukupnya untuk bahan kerajinanmu, besok mereka akan tumbuh kembali kok.")
                .resource(ResourceType.MUSHROOM, 400, 700, 1200, 1450, 2000, 2700)
                .resource(ResourceType.GRASS, 1050, 2550);
    }
}
