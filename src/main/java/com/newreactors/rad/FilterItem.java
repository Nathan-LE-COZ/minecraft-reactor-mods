package com.newreactors.rad;

import com.newreactors.core.NRItem;
import com.newreactors.sim.rad.RadiationModel;

/** Cartouche filtrante (HEPA ou iode) : s'use à chaque seconde où elle sert, dans l'inventaire du joueur. */
public class FilterItem extends NRItem {

    public enum Kind { HEPA, IODINE }

    private final Kind kind;

    public FilterItem(String name, Kind kind) {
        super(name);
        this.kind = kind;
        setMaxStackSize(1);
        setMaxDamage(RadiationModel.FILTER_DURABILITY);
    }

    public Kind getKind() { return kind; }
}
