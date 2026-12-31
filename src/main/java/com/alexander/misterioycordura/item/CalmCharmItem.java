package com.alexander.misterioycordura.item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
public class CalmCharmItem extends Item {
 public CalmCharmItem(Properties p){super(p);}
 @Override public ActionResult<ItemStack> use(World w,PlayerEntity p,Hand h){ItemStack s=p.getItemInHand(h);if(!w.isClientSide){int n=Sanity.add(p,35);p.sendMessage(new StringTextComponent("Tu mente se calma: "+n+"/100").withStyle(TextFormatting.AQUA),p.getUUID());if(!p.abilities.instabuild)s.shrink(1);}return ActionResult.sidedSuccess(s,w.isClientSide);}
}
