package com.newreactors.rad;

import com.newreactors.core.NRItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

/** Compteur Geiger (débit ambiant), dosimètre (dose cumulée), comprimés d'iodure (protection). */
public class RadiationTool extends NRItem {

    public enum Kind { GEIGER, DOSIMETER, IODINE }

    private final Kind kind;

    public RadiationTool(String name, Kind kind) {
        super(name);
        this.kind = kind;
        if (kind == Kind.IODINE) setMaxStackSize(16);
        else setMaxStackSize(1);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(ItemStack stack, World world, EntityPlayer player, EnumHand hand) {
        if (world.isRemote) return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        switch (kind) {
            case GEIGER:
                player.addChatMessage(new TextComponentTranslation("msg.newreactors.geiger",
                        String.format("%.1f", RadiationHandler.totalRate(player)), RadiationHandler.mainSource(player)));
                break;
            case DOSIMETER:
                player.addChatMessage(new TextComponentTranslation("msg.newreactors.dosimeter",
                        String.format("%.1f", RadiationHandler.dose(player)),
                        String.format("%.0f", Math.ceil(com.newreactors.sim.rad.RadiationModel.minutesToRecover(RadiationHandler.dose(player))))));
                break;
            case IODINE:
                RadiationHandler.data(player).setInteger(RadiationHandler.IODINE_KEY, RadiationHandler.IODINE_TICKS);
                if (!player.capabilities.isCreativeMode) stack.stackSize--;
                player.addChatMessage(new TextComponentTranslation("msg.newreactors.iodine"));
                break;
            default:
                break;
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
