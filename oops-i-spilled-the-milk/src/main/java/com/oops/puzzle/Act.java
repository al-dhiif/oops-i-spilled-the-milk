package com.oops.puzzle;

/**
 * Empat wilayah (Act) dari Game Design Brief "Milki Code Delivery (Java Edition)".
 * Setiap Act memperkenalkan sekelompok konsep Java secara bertahap.
 */
public enum Act {
    ACT_1(1, "Desa Padang Rumput", "Variabel, Tipe Data, Operator"),
    ACT_2(2, "Simpang Sungai & Hutan Kabut", "if-else, switch, for, while"),
    ACT_3(3, "Bengkel Rakit & Koperasi Kota", "Array, ArrayList, Method"),
    ACT_4(4, "Peternakan Modern", "Class, Object, Encapsulation, Inheritance");

    private final int number;
    private final String region;
    private final String concepts;

    Act(int number, String region, String concepts) {
        this.number = number;
        this.region = region;
        this.concepts = concepts;
    }

    public int number() {
        return number;
    }

    public String region() {
        return region;
    }

    public String concepts() {
        return concepts;
    }

    public String label() {
        return "Act " + number + ": " + region;
    }

    public static Act of(int number) {
        for (Act a : values()) {
            if (a.number == number) {
                return a;
            }
        }
        return number < 1 ? ACT_1 : ACT_4;
    }
}
