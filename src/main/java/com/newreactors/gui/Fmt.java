package com.newreactors.gui;

/**
 * Formatage des nombres pour la police Minecraft : en français, {@code %,d} sépare les milliers par une espace
 * insécable (U+00A0, ou U+202F selon le JDK) que la police du jeu n'a pas (carré « NBSP »). Remplacée par une espace.
 */
public final class Fmt {
    private Fmt() {}

    public static String f(String format, Object... args) {
        return clean(String.format(format, args));
    }

    public static String clean(String s) {
        return s.replace(' ', ' ').replace(' ', ' ');
    }
}
