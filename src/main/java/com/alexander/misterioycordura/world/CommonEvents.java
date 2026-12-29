package com.alexander.misterioycordura.world;

import com.alexander.misterioycordura.entity.StalkerEntity;
import com.alexander.misterioycordura.item.Sanity;
import com.alexander.misterioycordura.registry.ModEntities;
import com.alexander.misterioycordura.registry.ModItems;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Arrays;
import java.util.List;

public class CommonEvents {
    private static final String STARTED_KEY = "myc_started";
    private static final String NEXT_STALKER_KEY = "myc_next_stalker";
    private static final String WARD_KEY = "myc_ward_until";

    private static final List<String> VILLAGER_LINES = Arrays.asList(
            "No salgas cuando caiga la noche...",
            "Vi una sombra inmovil entre los arboles.",
            "Las ruinas aparecieron de repente.",
            "A veces los pasos que oyes no son tuyos.",
            "La campana sono y nadie estaba cerca.",
            "Algo imita nuestras voces en el bosque.",
            "Si ves dos ojos entre los arboles, no te acerques.",
            "El suelo tiembla debajo de la capilla vieja.",
            "La sal mantiene lejos a esa cosa. Por un rato.",
            "No respondas si escuchas tu nombre desde la oscuridad."
    );

    @SubscribeEvent
    public void firstJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        ServerWorld world = player.getLevel();
        if (world.dimension() != World.OVERWORLD ||
                player.getPersistentData().getBoolean(STARTED_KEY)) return;

        BlockPos origin = player.blockPosition();
        buildRuin(world, origin.offset(9, 0, 5), 0);
        buildRuin(world, origin.offset(-16, 0, 11), 1);
        buildRuin(world, origin.offset(18, 0, -14), 2);

        player.getPersistentData().putBoolean(STARTED_KEY, true);
        player.getPersistentData().putLong(NEXT_STALKER_KEY, world.getGameTime() + 1800L);
        player.inventory.add(new ItemStack(ModItems.FIELD_GUIDE.get()));
        player.sendMessage(new StringTextComponent(
                "Algo ha cambiado en este mundo... Busca las ruinas. No estas solo.")
                .withStyle(TextFormatting.DARK_PURPLE), player.getUUID());

        // First encounter: near the closest ruin, never directly on the player.
        spawnStalker(world, player, origin.offset(23, 0, 9));
    }

    private void buildRuin(ServerWorld world, BlockPos position, int type) {
        BlockPos floor = new BlockPos(position.getX(), world.getHeight(Heightmap.Type.MOTION_BLOCKING, position.getX(), position.getZ()) - 1, position.getZ());
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                boolean edge = Math.abs(x) == 3 || Math.abs(z) == 3;
                BlockPos at = floor.offset(x, 0, z);
                world.setBlock(at, ((x + z + type) % 3 == 0)
                        ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState()
                        : Blocks.STONE_BRICKS.defaultBlockState(), 3);

                if (type == 0 && edge && (x == z || x == -z)) {
                    for (int y = 1; y <= 3; y++) {
                        world.setBlock(at.above(y), Blocks.STONE_BRICKS.defaultBlockState(), 3);
                    }
                } else if (type == 1 && edge && (x + z) % 2 == 0) {
                    world.setBlock(at.above(), Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), 3);
                }
            }
        }

        if (type == 0) {
            world.setBlock(floor.above(), Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 3);
            world.setBlock(floor.above(2), Blocks.SOUL_LANTERN.defaultBlockState(), 3);
        } else if (type == 1) {
            world.setBlock(floor.above(), Blocks.COBWEB.defaultBlockState(), 3);
            world.setBlock(floor.offset(1, 1, 0), Blocks.COBWEB.defaultBlockState(), 3);
        } else {
            world.setBlock(floor.above(), Blocks.SOUL_CAMPFIRE.defaultBlockState(), 3);
        }
    }

    private void spawnStalker(ServerWorld world, PlayerEntity player, BlockPos around) {
        int x = around.getX();
        int z = around.getZ();
        int spawnY = world.getHeight(Heightmap.Type.MOTION_BLOCKING, x, z);
        StalkerEntity stalker = ModEntities.STALKER.get().create(world);
        if (stalker == null) return;

        stalker.moveTo(x + 0.5D, spawnY + 0.1D, z + 0.5D,
                player.getRandom().nextFloat() * 360.0F, 0.0F);
        stalker.setCustomName(new StringTextComponent("El Acechador"));
        stalker.setCustomNameVisible(false);
        stalker.setPersistenceRequired();
        stalker.setTarget(player);
        stalker.setHealth(stalker.getMaxHealth());
        world.addFreshEntity(stalker);
    }

    @SubscribeEvent
    public void villagerTalk(PlayerInteractEvent.EntityInteract event) {
        if (event.getWorld().isClientSide) return;
        Entity target = event.getTarget();
        if (!(target instanceof VillagerEntity)) return;

        PlayerEntity player = event.getPlayer();
        VillagerEntity villager = (VillagerEntity) target;
        int index = Math.floorMod(villager.getUUID().hashCode() + player.getRandom().nextInt(4),
                VILLAGER_LINES.size());
        String line = VILLAGER_LINES.get(index);
        if (Sanity.get(player) < 35) line += " (Te mira con miedo.)";
        player.sendMessage(new StringTextComponent("Aldeano: " + line)
                .withStyle(TextFormatting.GRAY, TextFormatting.ITALIC), player.getUUID());
    }

    @SubscribeEvent
    public void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide ||
                !(event.player instanceof ServerPlayerEntity)) return;

        ServerPlayerEntity player = (ServerPlayerEntity) event.player;
        ServerWorld world = player.getLevel();

        if (player.tickCount % 100 == 0) {
            int light = world.getMaxLocalRawBrightness(player.blockPosition());
            int sanity = Sanity.get(player);
            if (light < 7) sanity = Sanity.add(player, -2);
            else if (light > 11) sanity = Sanity.add(player, 1);

            if (sanity < 45 && player.getRandom().nextInt(4) == 0) {
                world.playSound(null, player.blockPosition(), SoundEvents.AMBIENT_CAVE,
                        SoundCategory.AMBIENT, 0.65F, 0.75F);
            }
            if (sanity < 20 && player.getRandom().nextInt(3) == 0) {
                player.addEffect(new EffectInstance(Effects.CONFUSION, 50, 0, false, false));
            }
            if (player.tickCount % 600 == 0) {
                player.displayClientMessage(new StringTextComponent("Cordura: " + sanity + "/100")
                        .withStyle(TextFormatting.AQUA), true);
            }
        }

        if (player.tickCount % 20 == 0) {
            manageWard(player, world);
            villagersFlee(player, world);
        }
        if (player.tickCount % 200 == 0) {
            maybeParanormalEvent(player, world);
        }

        if (player.tickCount % 100 == 0) {
            long nextSpawn = player.getPersistentData().getLong(NEXT_STALKER_KEY);
            if (world.getGameTime() >= nextSpawn && player.getRandom().nextInt(3) == 0) {
                List<StalkerEntity> nearby = world.getEntitiesOfClass(
                        StalkerEntity.class, player.getBoundingBox().inflate(72.0D));
                if (nearby.isEmpty()) {
                    double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
                    int distance = 22 + player.getRandom().nextInt(13);
                    int x = player.blockPosition().getX() + (int) (Math.cos(angle) * distance);
                    int z = player.blockPosition().getZ() + (int) (Math.sin(angle) * distance);
                    spawnStalker(world, player, new BlockPos(x, player.getY(), z));
                }
                player.getPersistentData().putLong(NEXT_STALKER_KEY, world.getGameTime() + 1200L);
            }
        }
    }

    private void manageWard(ServerPlayerEntity player, ServerWorld world) {
        long until = player.getPersistentData().getLong(WARD_KEY);
        if (until <= world.getGameTime()) return;

        List<StalkerEntity> stalkers = world.getEntitiesOfClass(
                StalkerEntity.class, player.getBoundingBox().inflate(9.0D));
        for (StalkerEntity stalker : stalkers) {
            stalker.setTarget(null);
            stalker.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 30, 2, false, true));
            stalker.knockback(0.9F, player.getX() - stalker.getX(), player.getZ() - stalker.getZ());
        }
    }

    private void villagersFlee(ServerPlayerEntity player, ServerWorld world) {
        List<StalkerEntity> threats = world.getEntitiesOfClass(
                StalkerEntity.class, player.getBoundingBox().inflate(26.0D));
        if (threats.isEmpty()) return;

        List<VillagerEntity> villagers = world.getEntitiesOfClass(
                VillagerEntity.class, player.getBoundingBox().inflate(22.0D));
        for (VillagerEntity villager : villagers) {
            StalkerEntity nearest = threats.get(0);
            double dx = villager.getX() - nearest.getX();
            double dz = villager.getZ() - nearest.getZ();
            double length = Math.sqrt(dx * dx + dz * dz);
            if (length < 18.0D && length > 0.01D) {
                double fleeX = villager.getX() + (dx / length) * 9.0D;
                double fleeZ = villager.getZ() + (dz / length) * 9.0D;
                villager.getNavigation().moveTo(fleeX, villager.getY(), fleeZ, 1.25D);
            }
        }
    }

    private void maybeParanormalEvent(ServerPlayerEntity player, ServerWorld world) {
        int sanity = Sanity.get(player);
        long time = world.getDayTime() % 24000L;
        boolean night = time > 13000L && time < 23000L;
        if (!night && sanity > 70) return;
        if (player.getRandom().nextInt(4) != 0) return;

        switch (player.getRandom().nextInt(4)) {
            case 0:
                player.displayClientMessage(new StringTextComponent(
                        "Escuchas un susurro a tu espalda...").withStyle(TextFormatting.DARK_PURPLE), true);
                world.playSound(null, player.blockPosition(), SoundEvents.AMBIENT_CAVE,
                        SoundCategory.AMBIENT, 0.45F, 0.65F);
                break;
            case 1:
                BlockPos side = player.blockPosition().offset(
                        player.getRandom().nextInt(11) - 5, 0, player.getRandom().nextInt(11) - 5);
                world.playSound(null, side, SoundEvents.AMBIENT_CAVE,
                        SoundCategory.AMBIENT, 0.9F, 0.65F + player.getRandom().nextFloat() * 0.4F);
                break;
            case 2:
                world.playSound(null, player.blockPosition(), SoundEvents.AMBIENT_CAVE,
                        SoundCategory.AMBIENT, 0.35F, 0.5F);
                player.displayClientMessage(new StringTextComponent(
                        "Una campana suena lejos, pero no hay ninguna torre.")
                        .withStyle(TextFormatting.GRAY), true);
                break;
            default:
                world.playSound(null, player.blockPosition(), SoundEvents.AMBIENT_CAVE,
                        SoundCategory.AMBIENT, 0.85F, 0.55F);
                if (sanity < 25) {
                    player.addEffect(new EffectInstance(Effects.BLINDNESS, 25, 0, false, false));
                }
                break;
        }
    }

    @SubscribeEvent
    public void creatureHurtsPlayer(LivingHurtEvent event) {
        if (event.getEntityLiving() instanceof PlayerEntity &&
                event.getSource().getEntity() instanceof StalkerEntity) {
            PlayerEntity player = (PlayerEntity) event.getEntityLiving();
            int sanity = Sanity.add(player, -18);
            player.sendMessage(new StringTextComponent(
                    "El Acechador te ha encontrado. Cordura: " + sanity + "/100")
                    .withStyle(TextFormatting.DARK_PURPLE), player.getUUID());
        }
    }
}
