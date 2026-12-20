package com.oops.core;

/**
 * Nama file aset persis seperti tercatat di GAME_SPEC.md (lokasi:
 * src/main/resources/assets/).
 */
public final class Assets {

    private Assets() {
    }

    // ---- Hero ----
    /**
     * Sprite hero hasil ekstraksi dari Example5.png/Example7.png (bukan file
     * Drive).
     * Dipakai otomatis sebagai cadangan selama Hero_Bike_*.png belum ada di folder
     * assets.
     */
    public static final String HERO_EXTRACTED = "Hero_Bike_FromExample.png";
    // ---- Hero laki-laki "Lay" (Drive, folder "+"). Kanvas aslinya besar &
    // berbeda-beda: lihat spriteFit(). ----
    /**
     * GIF animasi mengayuh. Sudah dinormalisasi saat dibuat (kanvas 400x404, isi
     * selebar 390, rata-bawah) dengan
     * proporsi yang sama dengan spriteFit(), jadi TIDAK boleh lewat spriteFit
     * (snapshot mematikan animasi).
     */
    public static final String LAY_PEDALING = "Hero2_Bike_Pedaling.gif";
    /** Frame pertama GIF mengayuh (kanvas sama), dipakai saat hero diam. */
    public static final String LAY_IDLE = "Hero2_Bike_Pedaling_Still.png";
    public static final String LAY_TIRED = "Hero2_Bike_PedalingTired1.png";
    public static final String LAY_DELIVERY_1 = "Hero2_Bike_Delivery4.png";
    /** Berdiri tanpa sepeda, menyodorkan botol susu. */
    public static final String LAY_DELIVERY_2 = "Hero2_Bike_Delivery7.png";

    /**
     * Padanan frame hero perempuan → laki-laki. Frame tanpa padanan khusus memakai
     * pose terdekat.
     */
    public static String forLay(String femaleFrame) {
        return switch (femaleFrame) {
            case HERO_TIRED -> LAY_TIRED;
            case HERO_IDLE -> LAY_IDLE;
            case HERO_RESOURCES, HERO_DELIVERY_1, HERO_DELIVERY_3 -> LAY_DELIVERY_1;
            case HERO_DELIVERY_2 -> LAY_DELIVERY_2;
            default -> LAY_PEDALING;
        };
    }

    /**
     * Normalisasi sprite saat dimuat: dipotong ke isi (alpha), diskalakan, lalu
     * ditaruh rata-bawah-tengah pada
     * kanvas seragam, sehingga semua pose berskala sama walau kanvas aslinya
     * berbeda.
     *
     * @return {lebarKanvas, tinggiKanvas, mode (0 = isi selebar target, 1 = isi
     *         setinggi target), target}
     *         atau null bila sprite dipakai apa adanya.
     */
    public static int[] spriteFit(String asset) {
        return switch (asset) {
            case LAY_TIRED, LAY_DELIVERY_1 -> new int[] { 800, 780, 0, 780 };
            case LAY_DELIVERY_2 -> new int[] { 800, 780, 1, 720 };
            default -> null;
        };
    }

    /** GIF animasi mengayuh (dipotong ke isi, latar transparan). */
    public static final String HERO_PEDALING = "Hero_Bike_Pedaling.gif";
    /** Frame pertama GIF mengayuh (kanvas sama), dipakai saat hero diam. */
    public static final String HERO_IDLE = "Hero_Bike_Pedaling_Still.png";
    public static final String HERO_TIRED = "Hero_Bike_PedalingTired1.png";
    public static final String HERO_RESOURCES = "Hero_Bike_Resources4.png";
    public static final String HERO_DELIVERY_1 = "Hero_Bike_Delivery4.png";
    public static final String HERO_DELIVERY_2 = "Hero_Bike_Delivery7.png";
    public static final String HERO_DELIVERY_3 = "Hero_Bike_Delivery9_alt.png";

    // ---- Milki (sapi) ----
    public static final String COW_IDLE = "Cow_ear_idle2.png";
    public static final String COW_GRASS = "Cow_grass7.png";
    /** GIF animasi berjalan (24 frame, 500x320, latar transparan). */
    public static final String COW_WALK = "Cow_walk.gif";
    public static final String COW_HUG = "PetCow_Hug4_x2.png";

    // ---- NPC ----
    public static final String GRANDMA = "Grandma_Idle1.png";
    /**
     * Yoyo pemilik bengkel truk (PLAINS_RepairTruck bertuliskan "YOYO'S REPAIR
     * SHOP").
     */
    public static final String YOYO = "PLAINS_RepairTruck.png";
    /**
     * Potret Yoyo = sosok montirnya (bukan papan truk), dipakai di Quest Log, Buka
     * Buku Sakti, dan ringkasan hari.
     */
    public static final String YOYO_PORTRAIT = "Mechanic_Left_Idle1.png";
    public static final String MECHANIC = "Mechanic_Left_Idle1.png";
    public static final String FARMER = "Farmer_Left_Idle1.png";
    public static final String HERMIT = "Hermit_Idle1.png";
    public static final String FISHERMAN = "Fisherman_Idle1.png";
    public static final String BARISTA = "Barista_Idle1.png";
    public static final String BUS_DRIVER = "BusDriver_Idle1.png";
    public static final String BRINELLE = "Brinelle_Idle1.png";
    public static final String ROBOT = "Robot_Idle1.png";
    public static final String SHEPHERD = "Shepherd_Idle1.png";
    public static final String MAILMAN = "Mailman_Idle1.png";
    public static final String MAILMAN_BIKE = "Mailman_Bike_New1.png";
    public static final String SHEEP_STANDING = "PLAINS_Location_SheepStanding.png";
    public static final String SHEEP_SLEEP = "PLAINS_Location_SheepSleep.png";

    // ---- Farm ----
    public static final String FARM = "PLAINS_Location_Farm.png";
    public static final String OLD_BARN_WOOD = "PLAINS_Location_OldBarnWood.png";
    public static final String OLD_BARN_HAY = "PLAINS_Location_OldBarnHay.png";
    public static final String TRACTOR_SMALL = "PLAINS_Location_TractorSmall.png";

    // ---- Plains ----
    public static final String CABIN_1 = "PLAINS_Location_Cabin1.png";
    public static final String BENCH = "PLAINS_Location_Bench.png";
    public static final String BUS_STOP = "PLAINS_Location_BusStop.png";
    public static final String VENDING_RED = "PLAINS_Location_VendingMachineRed.png";
    public static final String GRANDMA_CABIN = "PLAINS_Location_Grandmahouse_CabinOpen.png";
    public static final String GRANDMA_TOWER = "PLAINS_Location_Grandmahouse_Tower.png";
    public static final String REPAIR_TRUCK = "PLAINS_RepairTruck.png";
    public static final String REPAIR_TRUCK_SIGN = "PLAINS_RepairTruck_Sign.png";

    // ---- Seaside ----
    public static final String FISH_SHACK = "SEASIDE_Location_FishShack_Chowder.png";
    public static final String FISH_FLAG = "SEASIDE_Location_FishFlag.png";
    public static final String TRAIN = "SEASIDE_Location_Train.png";
    public static final String NEW_BUS = "SEASIDE_Location_NewBus.png";
    public static final String OVERGROWN_BUS = "SEASIDE_Location_OvergrownBus.png";
    public static final String BENCH_FISH_OVERGROWN = "SEASIDE_Location_BenchFishOvergrown.png";

    // ---- Forest ----
    public static final String SHRINE_TORI = "FOREST_Location_Shrine_Tori.png";

    // ---- Ikon HUD & jam bundar (gambar dari pengguna) ----
    public static final String ICON_SETTINGS = "Icon_Settings.png";
    public static final String ICON_QUEST = "Icon_Quest.png";
    public static final String ICON_MAP = "Icon_Map.png";
    /**
     * Ilustrasi peta lembah (4 area, pin Grandma/Bus Driver/Farmer/Barista sudah
     * tergambar di aset).
     */
    public static final String MAP_VALLEY = "Map_Valley.png";
    /**
     * Latar peta perkamen bergambar (1090x746, tanpa pin) untuk MapPanel; 9 simpul
     * karakter diletakkan oleh kode.
     */
    public static final String MAP_ILLUSTRATED = "Map_Valley_Illustrated.png";
    public static final String ICON_BACKPACK = "Icon_Backpack.png";
    public static final String CLOCK_NIGHT = "Clock_Night.png";
    public static final String CLOCK_SUNSET = "Clock_Sunset.png";
    public static final String CLOCK_DAY = "Clock_Day.png";
    /** Logo "Oops, I Spilled the Milk" (702x240) di tengah atas HUD. */
    public static final String LOGO_OOPS = "Logo_Oops.png";

    // ---- Bingkai panel (dari gambar pengguna; tab & tombol kembali digambar kode,
    // bukan bagian gambar) ----
    /**
     * Papan kayu utuh 953x490: perkamen di kiri + buku terbuka di kanan (dipakai
     * Quest Log).
     */
    public static final String FRAME_BOOK = "Frame_Book.png";
    /**
     * Hanya cincin kayu (interior transparan), dipakai sebagai border-image 9-slice
     * untuk semua panel lain.
     */
    public static final String FRAME_WOOD = "Frame_Wood.png";

    // ---- Landscape / parallax ----
    public static final String BG_FAR = "Example5.png";
    public static final String BG_NEAR = "Example6.png";
    public static final String BG_MOUNTAIN = "Example7.png";

    /**
     * Latar hutan berjalan tanah (gambar referensi dari pengguna, bukan file
     * Drive).
     */
    public static final String BG_FOREST_ROAD = "Ref_Forest_Road.jpg";

    /**
     * Batang pohon yang menyentuh jalan hutan, dipotong dari
     * {@link #BG_FOREST_ROAD} (ukuran piksel sama, sisanya
     * transparan). Digambar DI ATAS hero dengan tata letak parallax yang sama
     * persis dengan latar, sehingga hero
     * lewat di belakang pohon.
     */
    public static final String FOREST_TRUNKS_FRONT = "Forest_Trunks_Front.png";

    /**
     * Lapisan depan (di atas hero) untuk sebuah latar, atau null bila latar itu
     * tidak punya.
     */
    public static String foregroundOverlay(String backgroundAsset) {
        return BG_FOREST_ROAD.equals(backgroundAsset) ? FOREST_TRUNKS_FRONT : null;
    }

    /**
     * Area hero yang ikut tergambar di latar, dalam koordinat ternormalisasi
     * (0..1):
     * {x0, y0, x1, y1, geserSumberX}. Area ini ditimpa salinan area lain pada baris
     * yang sama.
     * 
     * @return null bila latar tidak perlu ditambal.
     */
    public static double[] bakedHeroPatch(String asset) {
        return switch (asset) {
            case BG_FAR, BG_MOUNTAIN -> new double[] { 0.4336, 0.6458, 0.5410, 0.8438, -0.1242 };
            case BG_NEAR -> new double[] { 0.4336, 0.6458, 0.5410, 0.8438, -0.1621 };
            default -> null;
        };
    }

    /**
     * Rentang horizontal (ternormalisasi) latar yang dipakai untuk tiling, agar
     * objek latar depan di
     * tepi gambar (mis. batang pohon gelap) tidak terduplikasi di sambungan cermin.
     */
    public static double[] tileRange(String asset) {
        if (BG_FOREST_ROAD.equals(asset)) {
            // Kedua tepi tile jatuh di sela pohon (bukan di batang, berkas cahaya, atau
            // daun buram di depan),
            // jauh dari batang besar di kanan, supaya sambungan cermin tidak memunculkan
            // pohon kembar.
            return new double[] { 0.32, 0.645 };
        }
        return new double[] { 0, 1 };
    }

    /** Cadangan bila sebuah file belum ada di folder assets. */
    public static String fallbackFor(String asset) {
        return switch (asset) {
            // Pose panen/antar belum punya file sendiri: pakai pose diam yang MASIH membawa
            // krat susu.
            // (Hero_Bike_FromExample tidak punya krat, sehingga susu di sepeda tampak
            // hilang saat panen.)
            case HERO_RESOURCES, HERO_DELIVERY_1, HERO_DELIVERY_2, HERO_DELIVERY_3 -> HERO_IDLE;
            case HERO_PEDALING, HERO_IDLE, HERO_TIRED -> HERO_EXTRACTED;
            case COW_HUG -> COW_IDLE;
            case COW_WALK -> "Cow_walk_2.png";
            default -> null;
        };
    }

    // ---- Music ----
    public static final String BGM_FARM = "Zakku - OOPs I Spilled the Milk Original Soundtrack - 01 Neha.mp3";
    public static final String BGM_PLAINS_FOREST = "Zakku - OOPs I Spilled the Milk Original Soundtrack - 07 The mushroom and the girl.mp3";
    public static final String BGM_SEASIDE = "Zakku - OOPs I Spilled the Milk Original Soundtrack - 13 Coffee with a view.mp3";
    public static final String BGM_DIALOG = "Zakku - OOPs I Spilled the Milk Original Soundtrack - 14 A calm stop by.mp3";
}
