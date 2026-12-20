package com.oops.puzzle;

import java.util.List;

/**
 * Tantangan kode di "Buku Sakti". Kelas abstrak agar jenis puzzle lain
 * (mis. menyusun urutan baris) bisa ditambahkan tanpa mengubah UI dan quest.
 */
public abstract class CodeChallenge {

    private final String id;
    private final Act act;
    private final String title;
    private final String giverNpc;
    private final String concept;
    private final String story;
    private final String explanation;
    private final int rewardCoins;

    protected CodeChallenge(String id, Act act, String title, String giverNpc, String concept, String story,
            String explanation, int rewardCoins) {
        this.id = id;
        this.act = act;
        this.title = title;
        this.giverNpc = giverNpc;
        this.concept = concept;
        this.story = story;
        this.explanation = explanation;
        this.rewardCoins = rewardCoins;
    }

    public String id() {
        return id;
    }

    public Act act() {
        return act;
    }

    public String title() {
        return title;
    }

    /** Nama NPC pemberi quest. */
    public String giverNpc() {
        return giverNpc;
    }

    /** Konsep Java yang dilatih, mis. "Tipe data int & double". */
    public String concept() {
        return concept;
    }

    /** Permintaan NPC dalam bahasa cerita. */
    public String story() {
        return story;
    }

    /** Penjelasan singkat setelah berhasil ("Kenapa begitu?"). */
    public String explanation() {
        return explanation;
    }

    public int rewardCoins() {
        return rewardCoins;
    }

    /** Periksa jawaban pemain. */
    public abstract ValidationResult validate(List<String> answers);

    /** Keluaran konsol yang ditampilkan saat kode benar dijalankan. */
    public abstract List<String> consoleOutput();
}
