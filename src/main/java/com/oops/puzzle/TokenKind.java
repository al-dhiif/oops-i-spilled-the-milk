package com.oops.puzzle;

import java.util.Set;

/**
 * Jenis keping kode. Dipakai untuk mewarnai keping (seperti syntax highlighting di IDE)
 * agar pemula terbiasa membedakan tipe data, kata kunci, angka, operator, dan teks.
 */
public enum TokenKind {
    TYPE, KEYWORD, NUMBER, OPERATOR, STRING, CHAR, BOOLEAN, SYMBOL, NAME;

    private static final Set<String> TYPES = Set.of("int", "double", "boolean", "char", "String", "void",
            "float", "long");
    private static final Set<String> KEYWORDS = Set.of("if", "else", "else if", "elif", "for", "while", "do",
            "switch", "case", "break", "return", "new", "class", "extends", "implements", "private", "public",
            "protected", "static", "create", "default");

    /** Tebak jenis keping dari teksnya. */
    public static TokenKind classify(String token) {
        String t = token.trim();
        if (TYPES.contains(t)) {
            return TYPE;
        }
        if (KEYWORDS.contains(t)) {
            return KEYWORD;
        }
        if (t.equals("true") || t.equals("false")) {
            return BOOLEAN;
        }
        if (t.startsWith("\"")) {
            return STRING;
        }
        if (t.startsWith("'")) {
            return CHAR;
        }
        if (t.matches("-?\\d+(\\.\\d+)?") || t.matches("\\d+\\s*,\\s*\\d+")) {
            return NUMBER;
        }
        if (t.matches("[+\\-*/%=<>!&|]+")) {
            return OPERATOR;
        }
        if (t.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
            return NAME;
        }
        return SYMBOL;
    }
}
