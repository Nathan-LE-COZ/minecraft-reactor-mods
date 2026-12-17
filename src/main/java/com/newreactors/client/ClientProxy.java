package com.newreactors.client;

import com.newreactors.core.CommonProxy;
import com.newreactors.core.NewReactors;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.model.ModelLoader;

public class ClientProxy extends CommonProxy {
    @Override
    public void registerItemModels() {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new VanillaItemPalettes());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new HiddenEffects());
        DevShots.registerIfRequested();
        for (Item item : Item.REGISTRY) {
            if (item.getRegistryName() != null && NewReactors.MODID.equals(item.getRegistryName().getResourceDomain())) {
                ModelLoader.setCustomModelResourceLocation(item, 0,
                        new ModelResourceLocation(item.getRegistryName(), "inventory"));
            }
        }
        // Blocs fluides : tous les niveaux (LEVEL 0..15) pointent vers la variante "fluid" (modèle forge:fluid)
        for (final net.minecraftforge.fluids.Fluid fluid : com.newreactors.init.ModFluids.ALL) {
            if (fluid.getBlock() == null) continue;
            final ModelResourceLocation loc = new ModelResourceLocation(NewReactors.MODID + ":" + fluid.getName(), "fluid");
            ModelLoader.setCustomStateMapper(fluid.getBlock(), new net.minecraft.client.renderer.block.statemap.StateMapperBase() {
                @Override
                protected ModelResourceLocation getModelResourceLocation(net.minecraft.block.state.IBlockState state) {
                    return loc;
                }
            });
        }
    }

    @Override
    public void registerRenderers() {
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.newreactors.block.ReactorTile.class, new ReactorRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.newreactors.block.FluidTankTile.class, new FluidTankRenderer());
    }

    @Override
    public void openManual() {
        net.minecraft.client.Minecraft.getMinecraft().displayGuiScreen(new com.newreactors.client.manual.GuiManual());
    }
}
