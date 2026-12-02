package com.newreactors.client;

import com.newreactors.core.CommonProxy;
import com.newreactors.core.NewReactors;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.model.ModelLoader;

public class ClientProxy extends CommonProxy {
    @Override
    public void registerItemModels() {
        for (Item item : Item.REGISTRY) {
            if (item.getRegistryName() != null && NewReactors.MODID.equals(item.getRegistryName().getResourceDomain())) {
                ModelLoader.setCustomModelResourceLocation(item, 0,
                        new ModelResourceLocation(item.getRegistryName(), "inventory"));
            }
        }
    }
}
