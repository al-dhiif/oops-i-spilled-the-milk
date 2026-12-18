package com.oops.puzzle;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Puzzle isian: potongan kode dengan slot {@code {{0}}}, {@code {{1}}}, ... yang diisi dengan keping kode
 * (klik, tanpa mengetik). Kode di layar dibuat sependek mungkin: tanpa {@code class}/{@code main} boilerplate.
 */
public class FillInBlankChallenge extends CodeChallenge {

    private static final Pattern SLOT = Pattern.compile("\\{\\{(\\d+)}}");

    /** Potongan satu baris: teks biasa atau slot. */
    public record Segment(String text, int blank) {
        public boolean isBlank() {
            return blank >= 0;
        }
    }

    private final String code;
    private final List<CodeBlank> blanks;
    private final List<String> tokens;
    private final List<String> output;

    private FillInBlankChallenge(Builder b) {
        super(b.id, b.act, b.title, b.giver, b.concept, b.story, b.explanation, b.reward);
        this.code = b.code;
        this.blanks = List.copyOf(b.blanks);
        this.tokens = List.copyOf(b.tokens);
        this.output = List.copyOf(b.output);
        validateDefinition();
    }

    /** Cegah data kurikulum yang salah ketik: jumlah slot harus sama dan jawaban benar harus ada di keping. */
    private void validateDefinition() {
        int maxSlot = -1;
        Matcher m = SLOT.matcher(code);
        while (m.find()) {
            maxSlot = Math.max(maxSlot, Integer.parseInt(m.group(1)));
        }
        if (maxSlot + 1 != blanks.size()) {
            throw new IllegalStateException(id() + ": jumlah slot di kode (" + (maxSlot + 1)
                    + ") != jumlah blank (" + blanks.size() + ")");
        }
        for (CodeBlank blank : blanks) {
            if (blank.accepted().stream().noneMatch(tokens::contains)) {
                throw new IllegalStateException(id() + ": jawaban benar " + blank.accepted()
                        + " tidak ada di daftar keping");
            }
        }
    }

    public List<CodeBlank> blanks() {
        return blanks;
    }

    /** Keping yang tersedia (termasuk pengecoh). */
    public List<String> tokens() {
        return tokens;
    }

    /** Kode dipecah per baris lalu per segmen (teks / slot), siap dirender UI. */
    public List<List<Segment>> lines() {
        List<List<Segment>> result = new ArrayList<>();
        for (String line : code.split("\n", -1)) {
            List<Segment> segs = new ArrayList<>();
            Matcher m = SLOT.matcher(line);
            int last = 0;
            while (m.find()) {
                if (m.start() > last) {
                    segs.add(new Segment(line.substring(last, m.start()), -1));
                }
                segs.add(new Segment(null, Integer.parseInt(m.group(1))));
                last = m.end();
            }
            if (last < line.length()) {
                segs.add(new Segment(line.substring(last), -1));
            }
            result.add(segs);
        }
        return result;
    }

    @Override
    public ValidationResult validate(List<String> answers) {
        return CodeValidator.check(blanks, answers);
    }

    @Override
    public List<String> consoleOutput() {
        return output;
    }

    /** Kode lengkap dengan jawaban (untuk ringkasan / presentasi). */
    public String solvedCode() {
        String s = code;
        for (int i = 0; i < blanks.size(); i++) {
            String answer = blanks.get(i).accepted().stream().filter(tokens::contains).findFirst().orElse("?");
            s = s.replace("{{" + i + "}}", answer);
        }
        return s;
    }

    public static Builder builder(String id, Act act, String title, String giverNpc) {
        return new Builder(id, act, title, giverNpc);
    }

    public static final class Builder {
        private final String id;
        private final Act act;
        private final String title;
        private final String giver;
        private String concept = "";
        private String story = "";
        private String explanation = "";
        private int reward = 10;
        private String code = "";
        private final List<CodeBlank> blanks = new ArrayList<>();
        private final List<String> tokens = new ArrayList<>();
        private final List<String> output = new ArrayList<>();

        private Builder(String id, Act act, String title, String giver) {
            this.id = id;
            this.act = act;
            this.title = title;
            this.giver = giver;
        }

        public Builder concept(String v) {
            concept = v;
            return this;
        }

        public Builder story(String v) {
            story = v;
            return this;
        }

        public Builder explain(String v) {
            explanation = v;
            return this;
        }

        public Builder reward(int coins) {
            reward = coins;
            return this;
        }

        public Builder code(String v) {
            code = v;
            return this;
        }

        public Builder blank(CodeBlank.Builder b) {
            blanks.add(b.build());
            return this;
        }

        public Builder tokens(String... t) {
            tokens.addAll(List.of(t));
            return this;
        }

        public Builder output(String... lines) {
            output.addAll(List.of(lines));
            return this;
        }

        public FillInBlankChallenge build() {
            return new FillInBlankChallenge(this);
        }
    }
}
