package com.oops.puzzle;

import java.util.List;

/**
 * Pemeriksa jawaban puzzle. Sengaja TIDAK mengompilasi kode pemain saat runtime:
 * setiap slot dicocokkan dengan keping yang benar. Hasilnya cepat, aman, dan petunjuknya
 * bisa ditulis spesifik untuk kesalahan umum pemula (mis. angka diberi tanda kutip).
 */
public final class CodeValidator {

    private CodeValidator() {
    }

    /**
     * @param blanks  definisi slot
     * @param answers keping yang dipasang pemain (elemen null = slot masih kosong)
     */
    public static ValidationResult check(List<CodeBlank> blanks, List<String> answers) {
        for (int i = 0; i < blanks.size(); i++) {
            String answer = i < answers.size() ? answers.get(i) : null;
            if (answer == null) {
                return ValidationResult.wrong(i, blanks.get(i).hintFor(null), FailureKind.CONFUSED_COW);
            }
        }
        for (int i = 0; i < blanks.size(); i++) {
            CodeBlank blank = blanks.get(i);
            String answer = answers.get(i);
            if (!blank.accepts(answer)) {
                return ValidationResult.wrong(i, blank.hintFor(answer), blank.failure());
            }
        }
        return ValidationResult.ok();
    }
}
