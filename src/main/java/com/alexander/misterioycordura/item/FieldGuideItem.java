package com.alexander.misterioycordura.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

public class FieldGuideItem extends Item {
    public FieldGuideItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide) {
            player.sendMessage(new StringTextComponent("MISTERIO Y CORDURA - GUIA DE CAMPO")
                    .withStyle(TextFormatting.DARK_PURPLE, TextFormatting.BOLD), player.getUUID());
            player.sendMessage(new StringTextComponent("1. La oscuridad reduce tu cordura. Busca lugares iluminados."), player.getUUID());
            player.sendMessage(new StringTextComponent("2. Explora las tres ruinas que aparecen al comenzar."), player.getUUID());
            player.sendMessage(new StringTextComponent("3. El Acechador te sigue y puede aparecer cerca. No te quedes en la oscuridad."), player.getUUID());
            player.sendMessage(new StringTextComponent("4. Los aldeanos conocen pistas y huyen cuando el peligro esta cerca."), player.getUUID());
            player.sendMessage(new StringTextComponent("5. El amuleto de calma recupera cordura."), player.getUUID());
            player.sendMessage(new StringTextComponent("6. La bolsa de sal crea una proteccion temporal."), player.getUUID());
            player.sendMessage(new StringTextComponent("7. El sello ritual restaura cordura y aleja al Acechador."), player.getUUID());
            player.sendMessage(new StringTextComponent("Cordura actual: " + Sanity.get(player) + "/100")
                    .withStyle(TextFormatting.AQUA), player.getUUID());
        }
        return ActionResult.sidedSuccess(stack, world.isClientSide);
    }
}
