package com.oops.puzzle;
 
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class CodeValidatorTest {

    private final List<CodeBlank> blanks = List.of(
            CodeBlank.accept("int").wrong("String", "Pakai int").failure(FailureKind.SPILLED_MILK).build(),
            CodeBlank.accept("*").hint("Pakai perkalian").failure(FailureKind.SPINNING_BIKE).build());

    @Test
    void semuaBenarBerhasil() {
        ValidationResult r = CodeValidator.check(blanks, List.of("int", "*"));
        assertTrue(r.success());
        assertEquals(-1, r.wrongBlank());
    }

    @Test
    void slotKosongDiperiksaLebihDulu() {
        ValidationResult r = CodeValidator.check(blanks, Arrays.asList("String", null));
        assertFalse(r.success());
        assertEquals(1, r.wrongBlank(), "slot kosong dilaporkan sebelum slot yang salah isi");
    }

    @Test
    void petunjukKhususUntukKesalahanUmum() {
        ValidationResult r = CodeValidator.check(blanks, List.of("String", "*"));
        assertEquals(0, r.wrongBlank());
        assertEquals("Pakai int", r.hint());
        assertEquals(FailureKind.SPILLED_MILK, r.failure());
    }

    @Test
    void petunjukUmumBilaTidakAdaYangKhusus() {
        ValidationResult r = CodeValidator.check(blanks, List.of("int", "+"));
        assertEquals("Pakai perkalian", r.hint());
        assertEquals(FailureKind.SPINNING_BIKE, r.failure());
    }
}
