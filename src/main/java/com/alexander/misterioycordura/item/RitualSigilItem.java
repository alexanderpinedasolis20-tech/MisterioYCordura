package com.alexander.misterioycordura.item;

import com.alexander.misterioycordura.entity.StalkerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResult;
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
                stalker.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 100, 4, false, true));
                stalker.knockback(1.6D, player.getX() - stalker.getX(),
                        player.getZ() - stalker.getZ());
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
                    "El sello dispersa la presencia y recupera tu cordura: " + sanity + "/100")
                    .withStyle(TextFormatting.LIGHT_PURPLE), player.getUUID());
            if (!player.abilities.instabuild) stack.shrink(1);
        }
        return ActionResult.sidedSuccess(stack, world.isClientSide);
    }
}
