package com.oops.puzzle;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Satu slot kosong di potongan kode.
 *
 * @param accepted    keping yang dianggap benar (bisa lebih dari satu)
 * @param wrongHints  petunjuk debugging khusus untuk keping salah tertentu
 * @param defaultHint petunjuk umum bila keping salah tidak punya petunjuk khusus
 * @param failure     animasi lucu yang diputar bila slot ini salah
 */
public record CodeBlank(Set<String> accepted, Map<String, String> wrongHints, String defaultHint,
                        FailureKind failure) {

    public CodeBlank {
        accepted = Set.copyOf(accepted);
        wrongHints = Map.copyOf(wrongHints);
    }

    public boolean accepts(String token) {
        return token != null && accepted.contains(token);
    }

    /** Petunjuk untuk jawaban {@code token} yang salah (atau kosong). */
    public String hintFor(String token) {
        if (token == null) {
            return "Masih ada slot kosong. Klik slot, lalu pilih keping kode.";
        }
        return wrongHints.getOrDefault(token, defaultHint);
    }

    /** Builder kecil agar data kurikulum mudah dibaca. */
    public static Builder accept(String... tokens) {
        return new Builder(Set.of(tokens));
    }

    public static final class Builder {
        private final Set<String> accepted;
        private final Map<String, String> wrong = new LinkedHashMap<>();
        private String hint = "Belum tepat. Baca lagi baris kodenya pelan-pelan.";
        private FailureKind failure = FailureKind.CONFUSED_COW;

        private Builder(Set<String> accepted) {
            this.accepted = accepted;
        }

        public Builder wrong(String token, String hintText) {
            wrong.put(token, hintText);
            return this;
        }

        public Builder hint(String hintText) {
            this.hint = hintText;
            return this;
        }

        public Builder failure(FailureKind kind) {
            this.failure = kind;
            return this;
        }

        public CodeBlank build() {
            return new CodeBlank(accepted, wrong, hint, failure);
        }
    }
}
