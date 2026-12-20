package com.oops.core;

/**
 * Font khusus untuk teks petunjuk dan pesan: IM FELL DW Pica (Italic), lisensi SIL OFL
 * (lihat assets/IMFellDWPica-OFL.txt). Dimuat sekali saat aplikasi mulai lewat {@link AssetManager}.
 * Bila file font tidak ada, gaya jatuh ke font bawaan tanpa crash.
 */
public final class Fonts {

    public static final String MESSAGE_ITALIC = "IMFellDWPica-Italic.ttf";
    public static final String MESSAGE_REGULAR = "IMFellDWPica-Regular.ttf";

    private static String family;
    private static boolean loaded;

    private Fonts() {
    }

    /** Daftarkan font ke JavaFX. Aman dipanggil berkali-kali. */
    public static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        AssetManager am = AssetManager.get();
        String italic = am.loadFont(MESSAGE_ITALIC);
        String regular = am.loadFont(MESSAGE_REGULAR);
        family = italic != null ? italic : regular;
    }

    /** Nama family font pesan, atau null bila tidak tersedia. */
    public static String messageFamily() {
        load();
        return family;
    }

    /**
     * Potongan CSS inline untuk teks petunjuk/pesan: family IM FELL DW Pica, miring, ukuran {@code px}.
     * Font ini bertipe old-style (x-height kecil) sehingga ukurannya sedikit lebih besar dari teks UI biasa.
     */
    public static String message(double px) {
        String fam = messageFamily();
        String size = "-fx-font-size: " + trim(px) + "px;";
        if (fam == null) {
            return size;
        }
        return "-fx-font-family: \"" + fam + "\"; -fx-font-style: italic; -fx-font-weight: normal; " + size;
    }

    /** Potongan CSS inline IM FELL DW Pica tegak (regular), ukuran {@code px}. */
    public static String regular(double px) {
        String fam = messageFamily();
        String size = "-fx-font-size: " + trim(px) + "px;";
        if (fam == null) {
            return size;
        }
        return "-fx-font-family: \"" + fam + "\"; -fx-font-style: normal; -fx-font-weight: normal; " + size;
    }

    /** Potongan CSS inline IM FELL DW Pica tebal, ukuran {@code px}. */
    public static String regularBold(double px) {
        String fam = messageFamily();
        String size = "-fx-font-size: " + trim(px) + "px;";
        if (fam == null) {
            return "-fx-font-weight: bold; " + size;
        }
        return "-fx-font-family: \"" + fam + "\"; -fx-font-style: normal; -fx-font-weight: bold; " + size;
    }

    private static String trim(double v) {
        return v == Math.rint(v) ? String.valueOf((int) v) : String.valueOf(v);
    }
}
