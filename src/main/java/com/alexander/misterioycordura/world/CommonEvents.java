package com.alexander.misterioycordura.world;

import com.alexander.misterioycordura.item.Sanity;
import com.alexander.misterioycordura.registry.ModItems;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.util.Arrays;
import java.util.List;

public class CommonEvents {
 private static final String KEY="myc_started";
 private static final List<String> LINES=Arrays.asList("No salgas cuando caiga la noche...","Vi una sombra inmovil entre los arboles.","Las ruinas aparecieron de repente.","A veces los pasos que oyes no son tuyos.","La campana sono y nadie estaba cerca.","Algo imita nuestras voces en el bosque.");
 @SubscribeEvent public void firstJoin(PlayerEvent.PlayerLoggedInEvent e){if(!(e.getPlayer() instanceof ServerPlayerEntity))return;ServerPlayerEntity p=(ServerPlayerEntity)e.getPlayer();ServerWorld w=p.getLevel();if(w.dimension()!=World.OVERWORLD||p.getPersistentData().getBoolean(KEY))return;BlockPos base=p.blockPosition();ruin(w,base.offset(9,0,5),0);ruin(w,base.offset(-16,0,11),1);ruin(w,base.offset(18,0,-14),2);p.getPersistentData().putBoolean(KEY,true);p.getInventory().add(new ItemStack(ModItems.FIELD_GUIDE.get()));p.sendMessage(new StringTextComponent("Algo ha cambiado en este mundo... Busca las ruinas.").withStyle(TextFormatting.DARK_PURPLE),p.getUUID());}
 private void ruin(ServerWorld w,BlockPos pos,int type){BlockPos b=w.getHeight(Heightmap.Type.MOTION_BLOCKING,pos.getX(),pos.getZ()).below();for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){boolean edge=Math.abs(x)==3||Math.abs(z)==3;w.setBlock(b.offset(x,0,z),((x+z+type)%3==0)?Blocks.MOSSY_STONE_BRICKS.defaultBlockState():Blocks.STONE_BRICKS.defaultBlockState(),3);if(type==0&&edge&&(x==z||x==-z))for(int y=1;y<=3;y++)w.setBlock(b.offset(x,y,z),Blocks.STONE_BRICKS.defaultBlockState(),3);if(type==1&&edge&&((x+z)%2==0))w.setBlock(b.offset(x,1,z),Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),3);}if(type==0){w.setBlock(b.above(),Blocks.CHISELED_STONE_BRICKS.defaultBlockState(),3);w.setBlock(b.above(2),Blocks.SOUL_LANTERN.defaultBlockState(),3);}else if(type==1){w.setBlock(b.above(),Blocks.COBWEB.defaultBlockState(),3);w.setBlock(b.offset(1,1,0),Blocks.COBWEB.defaultBlockState(),3);}else{w.setBlock(b.above(),Blocks.SOUL_CAMPFIRE.defaultBlockState(),3);}}
 @SubscribeEvent public void villager(PlayerInteractEvent.EntityInteract e){if(e.getWorld().isClientSide)return;Entity t=e.getTarget();if(!(t instanceof net.minecraft.entity.merchant.villager.VillagerEntity))return;PlayerEntity p=e.getPlayer();String s=LINES.get(p.getRandom().nextInt(LINES.size()));p.sendMessage(new StringTextComponent("Aldeano: "+s).withStyle(TextFormatting.GRAY,TextFormatting.ITALIC),p.getUUID());}
 @SubscribeEvent public void tick(TickEvent.PlayerTickEvent e){if(e.phase!=TickEvent.Phase.END||e.player.level.isClientSide||!(e.player instanceof ServerPlayerEntity))return;PlayerEntity p=e.player;if(p.tickCount%100!=0)return;int light=p.level.getMaxLocalRawBrightness(p.blockPosition());int n=Sanity.get(p);if(light<7)n=Sanity.add(p,-2);else if(light>11)n=Sanity.add(p,1);if(n<45&&p.getRandom().nextInt(5)==0)p.level.playSound(null,p.blockPosition(),SoundEvents.AMBIENT_CAVE,SoundCategory.AMBIENT,.6F,.8F);if(p.tickCount%600==0)p.displayClientMessage(new StringTextComponent("Cordura: "+n+"/100").withStyle(TextFormatting.AQUA),true);}
}
