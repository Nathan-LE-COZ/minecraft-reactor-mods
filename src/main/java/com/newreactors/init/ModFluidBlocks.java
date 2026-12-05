package com.newreactors.init;

import com.newreactors.core.NewReactors;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialLiquid;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBucket;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;

/** Blocs et seaux pour chaque fluide/gaz du mod. Nom du bloc = nom du fluide ; seau = <nom>_bucket. */
public final class ModFluidBlocks {

    /**
     * Matériau liquide propre au mod : avec Material.WATER, un seau vanilla vide ramassait nos fluides
     * comme de l'eau (fluide détruit, seau d'eau obtenu).
     */
    public static final Material NR_LIQUID = new MaterialLiquid(MapColor.WATER);

    private ModFluidBlocks() {}

    public static void register() {
        for (Fluid fluid : ModFluids.ALL) {
            String name = fluid.getName();
            BlockFluidClassic block = new BlockFluidClassic(fluid, NR_LIQUID);
            // Eau, acides clairs, solvant, vapeurs : rendu translucide (alpha dans la texture)
            if (com.newreactors.sim.fluid.FluidLook.isTranslucent(name)) {
                block.setRenderLayer(net.minecraft.util.BlockRenderLayer.TRANSLUCENT);
            }
            block.setUnlocalizedName("newreactors.fluid." + name);
            block.setRegistryName(NewReactors.MODID, name);
            GameRegistry.register(block);
            fluid.setBlock(block);

            ItemBucket bucket = new ItemBucket(block);
            bucket.setUnlocalizedName("newreactors." + name + "_bucket");
            bucket.setCreativeTab(NewReactors.TAB);
            bucket.setContainerItem(Items.BUCKET);
            bucket.setRegistryName(NewReactors.MODID, name + "_bucket");
            GameRegistry.register(bucket);
            FluidRegistry.addBucketForFluid(fluid);
        }
    }
}
