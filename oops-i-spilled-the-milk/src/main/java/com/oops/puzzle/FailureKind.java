package com.oops.puzzle;

/**
 * Animasi lucu saat kode belum benar. Hanya umpan balik: TIDAK ada penalti, nyawa, atau game over.
 * Pemain selalu bisa mencoba lagi.
 */
public enum FailureKind {
    /** Salah tipe data: botol susu terguling dan tumpah. */
    SPILLED_MILK("Ups! Botol susunya tumpah..."),
    /** Salah logika / perulangan tak berujung: sepeda berputar-putar. */
    SPINNING_BIKE("Waduh, sepedanya berputar-putar di tempat!"),
    /** Salah sintaks / nama: sapi kebingungan. */
    CONFUSED_COW("Mooo? Milki bingung membaca kodenya.");

    private final String caption;

    FailureKind(String caption) {
        this.caption = caption;
    }

    public String caption() {
        return caption;
    }
}
