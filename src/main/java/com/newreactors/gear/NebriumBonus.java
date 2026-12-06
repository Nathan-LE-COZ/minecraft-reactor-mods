package com.newreactors.gear;

/**
 * Armure booster en Nébrium : effets selon les pièces portées (logique pure, testée).
 * Chaque pièce donne son effet ; le set complet ajoute Célérité II, Résistance au feu et Résistance I.
 * Effets entretenus tant que la pièce est portée (durée courte, renouvelée).
 */
public final class NebriumBonus {

    /** Effet : nom de potion vanilla (ResourceLocation) et amplificateur (0 = niveau I). */
    public static final class Effect {
        public final String potion;
        public final int amplifier;
        Effect(String potion, int amplifier) { this.potion = potion; this.amplifier = amplifier; }
    }

    /** Durée appliquée (ticks) ; renouvelée sous REFRESH_BELOW (la vision nocturne clignote sous 200). */
    public static final int DURATION = 300;
    public static final int REFRESH_BELOW = 220;

    /** Slots : 0 casque, 1 plastron, 2 jambières, 3 bottes. */
    public static final String[] PIECE_EFFECT = {"night_vision", "strength", "speed", "jump_boost"};
    public static final String[] PIECE_KEY = {"night_vision", "strength", "speed", "jump"};

    private NebriumBonus() {}

    /** Effets actifs pour les pièces portées (worn[i] = pièce i en Nébrium). */
    public static java.util.List<Effect> effects(boolean[] worn) {
        java.util.List<Effect> out = new java.util.ArrayList<>();
        int n = 0;
        for (int i = 0; i < 4; i++) {
            if (!worn[i]) continue;
            n++;
            out.add(new Effect(PIECE_EFFECT[i], 0));
        }
        if (n == 4) {
            out.add(new Effect("haste", 1));
            out.add(new Effect("fire_resistance", 0));
            out.add(new Effect("resistance", 0));
        }
        return out;
    }
}
