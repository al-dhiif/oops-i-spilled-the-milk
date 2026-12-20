package com.oops.data;

import com.oops.entity.Entity;
import java.util.ArrayList;
import java.util.List;

/** Urutan baris dialog + pilihan opsional di akhir. */
public class DialogScript {

    /** Tombol pilihan di akhir dialog. {@code action} boleh null (hanya menutup dialog). */
    public record Choice(String label, Runnable action) {
    }

    private final List<DialogLine> lines = new ArrayList<>();
    private final List<Choice> choices = new ArrayList<>();
    private Runnable onFinish;

    public DialogScript line(String speaker, String portrait, String text) {
        return line(speaker, portrait, text, null);
    }

    public DialogScript line(String speaker, String portrait, String text, Entity anchor) {
        lines.add(new DialogLine(speaker, portrait, text, anchor));
        return this;
    }

    public DialogScript choice(String label, Runnable action) {
        choices.add(new Choice(label, action));
        return this;
    }

    public DialogScript onFinish(Runnable r) {
        this.onFinish = r;
        return this;
    }

    public List<DialogLine> lines() {
        return lines;
    }

    public List<Choice> choices() {
        return choices;
    }

    public Runnable onFinish() {
        return onFinish;
    }
}
