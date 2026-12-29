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
 public FieldGuideItem(Properties p){super(p);}
 @Override public ActionResult<ItemStack> use(World w,PlayerEntity p,Hand h){ItemStack s=p.getItemInHand(h);if(!w.isClientSide){p.sendMessage(new StringTextComponent("MISTERIO Y CORDURA — GUIA").withStyle(TextFormatting.DARK_PURPLE,TextFormatting.BOLD),p.getUUID());p.sendMessage(new StringTextComponent("• La oscuridad reduce tu cordura. Busca luz."),p.getUUID());p.sendMessage(new StringTextComponent("• Habla con aldeanos: algunos conocen el secreto."),p.getUUID());p.sendMessage(new StringTextComponent("• Explora las ruinas que aparecen cerca del inicio."),p.getUUID());p.sendMessage(new StringTextComponent("• El amuleto de calma recupera cordura."),p.getUUID());p.sendMessage(new StringTextComponent("Cordura: "+Sanity.get(p)+"/100"),p.getUUID());}return ActionResult.sidedSuccess(s,w.isClientSide);}
}
