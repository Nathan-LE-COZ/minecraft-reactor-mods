package com.newreactors.sim.power;

/**
 * Règles de la chaîne électrique (pur Java) : qui peut alimenter qui, directement ou à travers un conduit.
 *
 * turbine → arbre de transmission → alternateur → ligne HT → sous-station → câble BT → machines / batteries.
 * Les maillons peuvent aussi être collés (turbine contre alternateur, etc.). Aucun raccourci :
 * une turbine ne peut pas alimenter une machine, un alternateur ne peut pas alimenter un câble BT.
 */
public final class EnergyRoute {

    /** Rôle d'un bloc vis-à-vis de l'énergie. CONSUMER = tout bloc FE hors chaîne (machines, autres mods). */
    public enum Node { TURBINE, SHAFT, ALTERNATOR, HV, SUBSTATION, LV, BATTERY, CONSUMER }

    private EnergyRoute() {}

    /** Vrai si {@code from} peut envoyer de l'énergie à {@code to} (voisins directs, ou entrée/sortie d'un conduit). */
    public static boolean canFeed(Node from, Node to) {
        if (from == null || to == null) return false;
        switch (from) {
            case TURBINE: return to == Node.SHAFT || to == Node.ALTERNATOR;
            case SHAFT: return to == Node.SHAFT || to == Node.ALTERNATOR;
            case ALTERNATOR: return to == Node.HV || to == Node.SUBSTATION;
            case HV: return to == Node.HV || to == Node.SUBSTATION;
            case SUBSTATION: return to == Node.LV || to == Node.BATTERY || to == Node.CONSUMER;
            case LV: return to == Node.LV || to == Node.BATTERY || to == Node.CONSUMER;
            case BATTERY: return to == Node.LV || to == Node.CONSUMER;
            case CONSUMER: return to == Node.LV || to == Node.BATTERY; // générateurs d'autres mods sur le réseau BT
            default: return false;
        }
    }

    /** Vrai si {@code node} est un conduit (arbre, ligne HT, câble BT). */
    public static boolean isConduit(Node node) {
        return node == Node.SHAFT || node == Node.HV || node == Node.LV;
    }

    /**
     * Livraison à travers un réseau de conduits {@code conduit} : l'énergie entrée par {@code source}
     * peut-elle sortir vers {@code endpoint} ? Une batterie ne recharge pas une autre batterie (pas de va-et-vient).
     */
    public static boolean canDeliver(Node source, Node conduit, Node endpoint) {
        if (!isConduit(conduit) || isConduit(endpoint)) return false;
        if (!canFeed(source, conduit) || !canFeed(conduit, endpoint)) return false;
        return !(source == Node.BATTERY && endpoint == Node.BATTERY);
    }
}
