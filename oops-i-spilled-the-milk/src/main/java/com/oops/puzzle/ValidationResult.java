package com.oops.puzzle;

/**
 * Hasil pemeriksaan jawaban.
 *
 * @param success    semua slot benar
 * @param wrongBlank indeks slot pertama yang salah (-1 bila sukses)
 * @param hint       petunjuk debugging yang ramah pemula
 * @param failure    animasi lucu yang diputar (null bila sukses)
 */
public record ValidationResult(boolean success, int wrongBlank, String hint, FailureKind failure) {

    public static ValidationResult ok() {
        return new ValidationResult(true, -1, null, null);
    }

    public static ValidationResult wrong(int blank, String hint, FailureKind failure) {
        return new ValidationResult(false, blank, hint, failure);
    }
}
