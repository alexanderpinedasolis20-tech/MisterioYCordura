package com.alexander.misterioycordura.item;

import com.alexander.misterioycordura.entity.StalkerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.List;

public class RitualSigilItem extends Item {
    public RitualSigilItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide) {
            int sanity = Sanity.add(player, 50);
            List<StalkerEntity> stalkers = world.getEntitiesOfClass(
                    StalkerEntity.class, player.getBoundingBox().inflate(14.0D));
            for (StalkerEntity stalker : stalkers) {
                stalker.setTarget(null);
                stalker.hurt(DamageSource.MAGIC, 28.0F);
            }
            if (world instanceof ServerWorld) {
                ServerWorld server = (ServerWorld) world;
                server.sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 1.0D,
                        player.getZ(), 36, 1.0D, 1.0D, 1.0D, 0.04D);
            }
            world.playSound(null, player.blockPosition(), SoundEvents.BLOCK_BEACON_ACTIVATE,
                    SoundCategory.PLAYERS, 0.8F, 0.7F);
            player.getCooldowns().addCooldown(this, 200);
            player.sendMessage(new StringTextComponent(
                    "El ritual dispersa la presencia. Cordura: " + sanity + "/100")
                    .withStyle(TextFormatting.LIGHT_PURPLE), player.getUUID());
            if (!player.abilities.instabuild) stack.shrink(1);
        }
        return ActionResult.sidedSuccess(stack, world.isClientSide);
    }
}
