package com.oops.ui;

import javafx.scene.Node;
import javafx.scene.layout.Region;

/**
 * Tata letak bersama panel bergaya buku yang memakai {@code Frame_Book.png}: satu perkamen di kiri dan dua halaman
 * buku di kanan. Semua koordinat dalam piksel panel (gambar 953x490 × 1,1).
 */
final class BookLayout {

    /** Ukuran panel = ukuran gambar × 1,1 supaya perkamen dan halaman buku pada gambar pas dengan isi. */
    static final double W = 1048;
    static final double H = 539;

    // perkamen kiri
    static final double LEFT_X = 34;
    static final double LEFT_Y = 58;
    static final double LEFT_W = 242;
    static final double LEFT_H = 414;

    // halaman kiri & kanan buku
    static final double PAGE_L_X = 358;
    static final double PAGE_R_X = 694;
    static final double PAGE_Y = 58;
    static final double PAGE_W = 280;
    static final double PAGE_H = 392;

    private BookLayout() {
    }

    /** Taruh node pada area tetap di atas gambar bingkai (Region diberi ukuran persis area itu). */
    static Node place(Node n, double x, double y, double w, double h) {
        if (n instanceof Region r) {
            r.setMinSize(w, h);
            r.setPrefSize(w, h);
            r.setMaxSize(w, h);
        }
        n.relocate(x, y);
        return n;
    }

    /** Posisi Y panel di layar: sedikit ke atas agar baris tab tidak menabrak banner HUD. */
    static double layoutY(double screenHeight) {
        return (screenHeight - H) / 2 - 12;
    }
}
