#!/usr/bin/env python3
"""Audit : chaque objet / bloc / fluide du mod est-il obtenable en survie, depuis le monde ?

Entrée : le dump écrit par core/AuditDump (serveur lancé avec -Dnewreactors.audit=<fichier>).
Les recettes machines, réacteur et drops (codés en Java) sont recopiés ici : à tenir à jour.

    python3 tools/audit_obtain.py <dump>
"""
import re
import sys

MOD = "newreactors:"

# ---- Sources hors recettes d'établi / four ---------------------------------
# Minerais : drop spécial (sinon le bloc lui-même)
ORE_DROPS = {
    "uranium_ore": ["raw_uraninite"], "zircon_ore": ["raw_zircon"], "lead_ore": ["raw_lead"],
    "fluorite_ore": ["fluorite_dust"], "sulfur_ore": ["sulfur_dust"], "boron_ore": ["boron_dust"],
    "baryte_ore": ["baryte_dust"], "nebrium_ore": ["raw_nebrium"],
}
ORES = ["uranium_ore", "zircon_ore", "fluorite_ore", "sulfur_ore", "nickel_ore", "tin_ore", "chromium_ore",
        "silver_ore", "titanium_ore", "baryte_ore", "copper_ore", "boron_ore", "lead_ore", "nebrium_ore"]

# Machines : (machine, entrées objets, entrées fluides, sorties objets, sorties fluides)
MACHINES = [
    ("crusher", ["raw_uraninite"], [], ["crushed_uraninite"], []),
    ("crusher", ["raw_nebrium"], [], ["nebrium_dust"], []),
    ("leacher", ["crushed_uraninite"], ["sulfuric_acid"], ["yellowcake"], []),
    ("converter", ["yellowcake"], ["hydrofluoric_acid"], [], ["uf6_natural"]),
    ("converter", ["reprocessed_uranium_ingot"], ["hydrofluoric_acid"], [], ["uf6_natural"]),
    ("converter", [], ["uf6_enriched"], ["uo2_powder"], []),
    ("converter", [], ["uf6_depleted"], ["depleted_uranium_ingot"], []),
    ("centrifuge", [], ["uf6_natural"], [], ["uf6_enriched", "uf6_depleted"]),
    ("centrifuge", [], ["molten_nebrium"], [], ["enriched_nebrium", "depleted_nebrium"]),
    ("sinter", ["uo2_powder"], [], ["uo2_pellet"], []),
    ("sinter", ["pu239_oxide_powder"], ["uf6_depleted"], ["mox_pellet"], []),
    ("pool", ["spent_fuel_hot"], [], ["spent_fuel_cooled"], []),
    ("purex", ["spent_fuel_cooled"], ["tbp_solvent"],
     ["reprocessed_uranium_ingot", "pu239_oxide_powder", "vitrified_waste"], []),
    ("distiller", [], ["water"], [], ["demineralized_water"]),
    ("mixer", ["sulfur_dust"], ["demineralized_water"], [], ["sulfuric_acid"]),
    ("mixer", ["fluorite_dust"], ["sulfuric_acid"], [], ["hydrofluoric_acid"]),
    ("mixer", ["boron_dust"], ["demineralized_water"], [], ["boric_acid"]),
    ("mixer", ["graphite"], ["sulfuric_acid", "demineralized_water"], [], ["tbp_solvent"]),
    ("mixer", [], ["demineralized_water", "depleted_nebrium"], [], ["boric_acid"]),
    ("foundry", ["nebrium_dust"], [], [], ["molten_nebrium"]),
    # réacteur, turbine, condenseur
    ("reactor", ["uo2_fuel_assembly"], ["water"], ["spent_fuel_hot"], ["clean_steam"]),
    ("reactor", ["mox_fuel_assembly"], ["water"], ["spent_fuel_hot"], ["clean_steam"]),
    ("boiler", [], ["water"], [], ["clean_steam"]),
    ("turbine", [], ["clean_steam"], [], ["exhaust_steam"]),
    ("condenser", [], ["exhaust_steam", "water"], [], ["demineralized_water"]),
    ("meltdown", ["uo2_fuel_assembly"], [], ["corium", "fallout_soil", "trinitite"], []),
]
# Fluides de base du monde
WORLD_FLUIDS = {"water", "lava"}
# Seaux : <fluide>_bucket
BUCKET_SUFFIX = "_bucket"
# Objets volontairement inaccessibles en survie (créatif / technique)
CREATIVE_ONLY = {"creative_battery"}
# Bloc requis pour faire tourner chaque « machine » de la table MACHINES (un des paliers suffit)
NEEDS = {"reactor": ["reactor_controller_mk1", "reactor_casing"], "meltdown": ["reactor_controller_mk1", "reactor_casing"],
         "turbine": ["turbine_mk1"], "condenser": ["condenser"], "boiler": ["fuel_boiler"]}
# Démarrage sans RF : ce qui doit se fabriquer avec l'établi et le four seuls
BOOTSTRAP = ["fuel_boiler", "turbine_mk1", "alternator_copper", "substation", "lv_cable", "crusher_mk1", "leacher_mk1",
             "mixer_mk1", "distiller_mk1", "converter_mk1", "centrifuge_mk1", "sinter_mk1"]


def short(s):
    s = s.split("@")[0]
    return s[len(MOD):] if s.startswith(MOD) else s


def main(path):
    items, blocks, crafts, smelts, ore = set(), set(), [], [], {}
    for line in open(path, encoding="utf-8"):
        p = line.rstrip("\n").split("\t")
        if p[0] == "ITEM":
            items.add(short(p[1]))
        elif p[0] == "BLOCK":
            blocks.add(short(p[1]))
        elif p[0] == "ORE":
            ore.setdefault(p[1], set()).add(short(p[2]))
        elif p[0] in ("CRAFT", "SMELT"):
            out = re.sub(r"x\d+$", "", p[1])
            ins = [] if len(p) < 4 or p[3] == "" else [alt.split("|") for alt in p[3].split(" ; ")]
            ins = [[short(a) for a in alt] for alt in ins]
            (crafts if p[0] == "CRAFT" else smelts).append((short(out), ins, p[2]))

    have = set(WORLD_FLUIDS)
    for o in ORES:
        have.update(ORE_DROPS.get(o, [o]))
        have.add(o)  # toucher de soie
    # tout le vanilla est supposé accessible
    vanilla = lambda x: x.startswith("minecraft:")
    ok = lambda x: vanilla(x) or x in have

    changed = True
    while changed:
        changed = False
        for out, ins, _ in crafts + smelts:
            if out in have:
                continue
            if all(any(ok(a) for a in alt) or alt == ["EMPTYORE"] and False for alt in ins):
                have.add(out); changed = True
        for m, iin, fin, iout, fout in MACHINES:
            need = NEEDS.get(m)
            built = all(x in have for x in need) if need else any(f"{m}_{t}" in have for t in ("mk1", "mk2", "mk3"))
            if built and all(ok(x) for x in iin + fin):
                for x in iout + fout:
                    if x not in have:
                        have.add(x); changed = True
        for x in list(have):
            b = x + BUCKET_SUFFIX
            if b in items and b not in have:
                have.add(b); changed = True

    # démarrage : rien que l'établi et le four (aucune machine, donc aucun RF)
    cold = set(WORLD_FLUIDS)
    for o in ORES:
        cold.update(ORE_DROPS.get(o, [o])); cold.add(o)
    changed = True
    while changed:
        changed = False
        for out, ins, _ in crafts + smelts:
            if out not in cold and all(any(vanilla(a) or a in cold for a in alt) for alt in ins):
                cold.add(out); changed = True
    bad = [x for x in BOOTSTRAP if x not in cold]
    print("Démarrage sans RF : OK (chaudière → turbine → alternateur → sous-station → machines MK1)" if not bad
          else "Démarrage sans RF BLOQUÉ : " + ", ".join(bad))

    missing = sorted(x for x in items if x not in have and x not in CREATIVE_ONLY)
    print(f"objets du mod : {len(items)} ; blocs : {len(blocks)} ; recettes établi : {len(crafts)} ; four : {len(smelts)}")
    print(f"obtenables : {len([x for x in items if x in have])}")
    print("NON OBTENABLES :" if missing else "Tout est obtenable.")
    for m in missing:
        recs = [(o, i) for o, i, _ in crafts + smelts if o == m]
        why = []
        for _, ins in recs:
            why.append(" / ".join("|".join(alt) for alt in ins if not any(ok(a) for a in alt)) or "?")
        print(f"  - {m}" + (f"  (bloqué par : {'; '.join(why)})" if why else "  (aucune recette)"))
    empty = sorted({o for o, ins, _ in crafts if any(alt == ["EMPTYORE"] for alt in ins)})
    if empty:
        print("Recettes avec une clé de dictionnaire VIDE (ingrédient introuvable) :")
        for e in empty:
            print("  -", e)
    # objets sans aucun usage (ni ingrédient, ni machine)
    used = {a for _, ins, _ in crafts + smelts for alt in ins for a in alt}
    for _, iin, fin, _, _ in MACHINES:
        used.update(iin + fin)
    unused = sorted(x for x in items if x not in used)
    print(f"Objets jamais utilisés comme ingrédient ({len(unused)}) : " + ", ".join(unused))


if __name__ == "__main__":
    main(sys.argv[1])
