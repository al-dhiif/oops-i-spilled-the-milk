package com.oops.data;

import com.oops.entity.Entity;

/**
 * Satu baris dialog: pembicara, potret (nama aset), teks, dan entity tempat balon bicara muncul
 * ({@code anchor}, boleh null = di tengah layar).
 */
public record DialogLine(String speaker, String portraitAsset, String text, Entity anchor) {
}
