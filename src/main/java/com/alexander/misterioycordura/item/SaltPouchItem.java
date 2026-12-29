package com.alexander.misterioycordura.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

public class SaltPouchItem extends Item {
    public SaltPouchItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide) {
            player.getPersistentData().putLong("myc_ward_until", world.getGameTime() + 600L);
            player.getCooldowns().addCooldown(this, 600);
            player.sendMessage(new StringTextComponent("El circulo de sal te protege durante 30 segundos.")
                    .withStyle(TextFormatting.YELLOW), player.getUUID());
            if (!player.abilities.instabuild) stack.shrink(1);
        }
        return ActionResult.sidedSuccess(stack, world.isClientSide);
    }
}
