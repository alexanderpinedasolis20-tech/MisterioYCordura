package com.alexander.misterioycordura.world;

import com.alexander.misterioycordura.MisterioCordura;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.monster.HuskEntity;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;
import java.util.Locale;

public class CommonEvents {
    private static final String STRUCTURES = "myc_structures_done";
    private static final String SANITY = "myc_sanity";
    private static final String NEXT_HUNTER = "myc_next_hunter";
    private static final String SLEEP_EVENT = "myc_sleep_event";
    private static final String LAST_VILLAGER = "myc_last_villager";
    private static final String DIALOG_MODE = "myc_dialog_mode";
    private static final String QUESTION_COUNT = "myc_question_count";

    @SubscribeEvent
    public void onFirstJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        ServerWorld world = player.getServerWorld();
        if (world.getDimension().getType() != DimensionType.OVERWORLD) return;

        if (!player.getPersistentData().getBoolean(STRUCTURES)) {
            HorrorStructures.buildStartingSet(world, player.getPosition());
            player.getPersistentData().putBoolean(STRUCTURES, true);
            player.getPersistentData().putInt(SANITY, 100);
            player.getPersistentData().putString(DIALOG_MODE, "ambos");
            player.inventory.addItemStackToInventory(new ItemStack(MisterioCordura.FIELD_GUIDE.get()));
            player.sendMessage(new StringTextComponent("§5[MISTERIO Y CORDURA] §7Diez lugares extraños han aparecido alrededor de esta región."));
            player.sendMessage(new StringTextComponent("§7Haz clic derecho en un aldeano para hablar. Usa §e!talk pregunta §7para escribir libremente."));
            player.getPersistentData().putLong(NEXT_HUNTER, world.getGameTime() + 2400L);
        }
    }

    @SubscribeEvent
    public void onVillagerInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getWorld().isRemote || !(event.getTarget() instanceof VillagerEntity)) return;
        PlayerEntity player = event.getPlayer();
        VillagerEntity villager = (VillagerEntity) event.getTarget();
        player.getPersistentData().putInt(LAST_VILLAGER, villager.getEntityId());

        player.sendMessage(new StringTextComponent("§7El aldeano te observa."));
        player.sendMessage(clickable("§6[ HABLAR ] §fEscribe una pregunta", "!talk "));
        player.sendMessage(clickable("§7¿Qué ocurre en el pueblo?", "!talk pueblo"));
        player.sendMessage(clickable("§7¿Qué sabes del bosque?", "!talk bosque"));
        player.sendMessage(clickable("§7¿Quién ha desaparecido?", "!talk desapariciones"));
        player.sendMessage(clickable("§7¿Qué sabes de los rituales?", "!talk rituales"));
        player.sendMessage(clickable("§7¿Has visto alguna criatura?", "!talk criaturas"));
        player.sendMessage(clickable("§7¿Dónde puedo refugiarme?", "!talk refugio"));
        event.setCanceled(true);
    }

    private StringTextComponent clickable(String label, String command) {
        StringTextComponent line = new StringTextComponent(label);
        Style style = new Style().setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, command));
        line.setStyle(style);
        return line;
    }

    @SubscribeEvent
    public void onChat(ServerChatEvent event) {
        String message = event.getMessage().trim();
        String lower = message.toLowerCase(Locale.ROOT);
        ServerPlayerEntity player = event.getPlayer();

        if (lower.startsWith("!talk")) {
            event.setCanceled(true);
            String question = message.length() > 5 ? message.substring(5).trim() : "";
            answerVillager(player, question);
        } else if (lower.startsWith("!mycmodo")) {
            event.setCanceled(true);
            String mode = lower.replace("!mycmodo", "").trim();
            if (!mode.equals("texto") && !mode.equals("voz") && !mode.equals("ambos") && !mode.equals("ninguno")) {
                player.sendMessage(new StringTextComponent("§eUso: !mycmodo texto | voz | ambos | ninguno"));
                return;
            }
            player.getPersistentData().putString(DIALOG_MODE, mode);
            player.sendMessage(new StringTextComponent("§aModo de diálogo: " + mode));
        } else if (lower.startsWith("!mycvoz")) {
            event.setCanceled(true);
            String mode = lower.endsWith("off") ? "ninguno" : "voz";
            player.getPersistentData().putString(DIALOG_MODE, mode);
            player.sendMessage(new StringTextComponent("§aVoces: " + (mode.equals("voz") ? "activadas" : "desactivadas")));
        }
    }

    private void answerVillager(ServerPlayerEntity player, String question) {
        if (question.isEmpty()) {
            player.sendMessage(new StringTextComponent("§eEscribe después de !talk. Ejemplo: !talk ¿qué pasó en el cementerio?"));
            return;
        }
        Entity entity = player.getServerWorld().getEntityByID(player.getPersistentData().getInt(LAST_VILLAGER));
        VillagerEntity villager = entity instanceof VillagerEntity ? (VillagerEntity) entity : null;
        String q = question.toLowerCase(Locale.ROOT);
        String response;
        String emotion;
        int mood;

        if (q.contains("bosque") || q.contains("arbol") || q.contains("árbol")) {
            response = choose(player, villager,
                    "No entres entre los árboles cuando se apague el sol. Algo camina sin hacer ruido.",
                    "Vi una figura junto al arroyo. Cuando parpadeé, estaba detrás de mí.",
                    "Mi abuelo decía que el bosque cambia los caminos cuando alguien lo observa.");
            emotion = "asustado"; mood = 2;
        } else if (q.contains("desapar") || q.contains("hermano") || q.contains("persona")) {
            response = choose(player, villager,
                    "Tres personas salieron a buscar la torre. Solo volvió una, y no quiso hablar.",
                    "No preguntes por la familia del molinero. Su casa sigue encendida aunque está vacía.",
                    "Encontramos huellas que empezaban en mitad del camino y terminaban frente al pozo.");
            emotion = "tembloroso"; mood = 2;
        } else if (q.contains("ritual") || q.contains("altar") || q.contains("simbolo") || q.contains("símbolo")) {
            response = choose(player, villager,
                    "El altar no es una tumba. Es una puerta que nadie debería intentar abrir.",
                    "Vi luces alrededor de las piedras. Nadie del pueblo admite haber estado allí.",
                    "Los libros antiguos tienen páginas arrancadas. No sé quién se las llevó.");
            emotion = "desconfiado"; mood = 3;
        } else if (q.contains("criatura") || q.contains("monstruo") || q.contains("cosa") || q.contains("observador")) {
            response = choose(player, villager,
                    "No tiene un rostro que pueda recordar. Pero siempre sabe dónde estás.",
                    "No lo llames. Si responde, corre hacia las luces del pueblo.",
                    "Mi vecino dice que esa cosa copia la forma de quienes desaparecen.");
            emotion = "aterrorizado"; mood = 2;
        } else if (q.contains("pozo")) {
            response = choose(player, villager,
                    "No tires piedras al pozo. A veces algo responde desde abajo.",
                    "La cuerda es nueva, pero el cubo vuelve mojado aunque nadie lo use.",
                    "El pozo estaba sellado cuando llegué. Alguien lo abrió desde dentro.");
            emotion = "nervioso"; mood = 2;
        } else if (q.contains("cementerio") || q.contains("tumba") || q.contains("muerto")) {
            response = choose(player, villager,
                    "Hay lápidas con nombres de personas que todavía viven en el pueblo.",
                    "Por la noche se escuchan pasos entre las tumbas. No son de los vivos.",
                    "El mausoleo tiene una puerta que aparece cerrada cada mañana.");
            emotion = "asustado"; mood = 2;
        } else if (q.contains("cabaña") || q.contains("casa") || q.contains("refugio")) {
            response = choose(player, villager,
                    "La cabaña tiene una habitación que no aparece en los planos.",
                    "No duermas con la ventana mirando al bosque.",
                    "Alguien deja comida en la mesa. Nadie admite haber entrado.");
            emotion = "preocupado"; mood = 1;
        } else if (q.contains("pueblo") || q.contains("aldea")) {
            response = choose(player, villager,
                    "El pueblo no siempre estuvo aquí. Las casas antiguas aparecieron después de la niebla.",
                    "Todos oyen la campana, pero nadie encuentra la torre de donde viene.",
                    "No todos los que viven aquí nacieron aquí. Algunos llegaron sin recordar su nombre.");
            emotion = "serio"; mood = 1;
        } else if (q.contains("ayuda") || q.contains("proteger") || q.contains("salvar")) {
            response = choose(player, villager,
                    "Busca un lugar iluminado y no te alejes de las casas.",
                    "La sal vieja puede retrasar a algunas cosas. No las detiene para siempre.",
                    "Si oyes tres golpes, no abras. Si oyes cuatro, ya es tarde para fingir que no estás.");
            emotion = "preocupado"; mood = 1;
        } else {
            response = choose(player, villager,
                    "No sé qué responderte. Pero desde que llegaste, el pueblo duerme peor.",
                    "Esa pregunta me recuerda algo... aunque no logro recordar qué.",
                    "Quizá deberías preguntar a la anciana junto a la iglesia. Ella sabe más que yo.");
            emotion = "confundido"; mood = 0;
        }

        if (villager != null) {
            int oldTrust = villager.getPersistentData().getInt("myc_trust");
            villager.getPersistentData().putInt("myc_trust", Math.min(100, oldTrust + 1));
            villager.getPersistentData().putInt("myc_mood", mood);
            String face = mood == 2 ? "☹" : mood == 3 ? "!" : mood == 1 ? "…" : "☺";
            villager.setCustomName(new StringTextComponent("Habitante [" + face + "]"));
            villager.setCustomNameVisible(true);

            String mode = player.getPersistentData().getString(DIALOG_MODE);
            if (mode.equals("voz") || mode.equals("ambos")) {
                float pitch = 0.78F + (Math.abs(villager.getUniqueID().hashCode()) % 45) / 100.0F;
                villager.getEntityWorld().playSound(null, villager.getPosition(),
                        SoundEvents.ENTITY_VILLAGER_AMBIENT, SoundCategory.NEUTRAL, 0.8F, pitch);
            }
            if (mode.equals("texto") || mode.equals("ambos") || mode.isEmpty()) {
                player.sendMessage(new StringTextComponent("§5[" + emotion + "] §f" + response));
            }
        } else {
            player.sendMessage(new StringTextComponent("§5[Habitante] §f" + response));
        }
    }

    private String choose(ServerPlayerEntity player, VillagerEntity villager, String a, String b, String c) {
        int identity = villager == null ? player.getUniqueID().hashCode() : villager.getUniqueID().hashCode();
        int count = player.getPersistentData().getInt(QUESTION_COUNT);
        int index = Math.floorMod(identity + count, 3);
        player.getPersistentData().putInt(QUESTION_COUNT, count + 1);
        return index == 0 ? a : index == 1 ? b : c;
    }

    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getWorld().isRemote) return;
        PlayerEntity player = event.getPlayer();
        ItemStack stack = event.getItemStack();
        if (stack.getItem() == MisterioCordura.CALM_CHARM.get()) {
            changeSanity(player, 25);
            player.sendMessage(new StringTextComponent("§bEl amuleto te devuelve la calma."));
        } else if (stack.getItem() == MisterioCordura.SALT_POUCH.get()) {
            player.getPersistentData().putLong("myc_ward_until", player.getEntityWorld().getGameTime() + 300L);
            player.sendMessage(new StringTextComponent("§fLa sal crea un límite protector temporal."));
            stack.shrink(1);
        } else if (stack.getItem() == MisterioCordura.RITUAL_SIGIL.get()) {
            changeSanity(player, 40);
            player.getPersistentData().putLong("myc_ward_until", player.getEntityWorld().getGameTime() + 600L);
            player.sendMessage(new StringTextComponent("§5El sello ritual vibra y una presencia se aleja."));
            stack.shrink(1);
        } else return;
        event.setCanceled(true);
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote ||
                !(event.player instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.player;
        ServerWorld world = player.getServerWorld();

        if (player.ticksExisted % 100 == 0) {
            int sanity = getSanity(player);
            long day = world.getDayTime() % 24000L;
            boolean night = day > 12500L && day < 23500L;
            int light = world.getLight(player.getPosition());
            if (light < 7 || night) sanity = changeSanity(player, -2);
            else if (light > 11) sanity = changeSanity(player, 1);

            if (player.ticksExisted % 400 == 0) {
                player.sendStatusMessage(new StringTextComponent("§bCordura: " + sanity + "/100"), true);
            }
            if ((sanity < 35 || night) && player.getRNG().nextInt(4) == 0) {
                world.playSound(null, player.getPosition(), SoundEvents.AMBIENT_CAVE,
                        SoundCategory.AMBIENT, 0.65F, 0.65F + player.getRNG().nextFloat() * 0.5F);
                player.sendStatusMessage(new StringTextComponent("§5Escuchas algo entre la oscuridad..."), true);
            }
        }

        long ward = player.getPersistentData().getLong("myc_ward_until");
        if (ward > world.getGameTime()) {
            List<HuskEntity> nearby = world.getEntitiesWithinAABB(HuskEntity.class, player.getBoundingBox().grow(9.0D));
            for (HuskEntity mob : nearby) {
                mob.setAttackTarget(null);
                mob.setMotion(mob.getMotion().scale(0.35D));
            }
        }

        if (player.isSleeping()) {
            if (!player.getPersistentData().getBoolean(SLEEP_EVENT)) {
                player.getPersistentData().putBoolean(SLEEP_EVENT, true);
                if (player.getRNG().nextInt(5) == 0) {
                    spawnHunter(world, player, 9, "El Visitante Nocturno");
                    player.sendMessage(new StringTextComponent("§5Algo se mueve fuera de tu refugio..."));
                }
            }
        } else player.getPersistentData().putBoolean(SLEEP_EVENT, false);

        if (world.getGameTime() >= player.getPersistentData().getLong(NEXT_HUNTER) &&
                player.ticksExisted % 100 == 0) {
            if (player.getRNG().nextInt(4) == 0 &&
                    (getSanity(player) < 55 || world.getDayTime() % 24000L > 13000L)) {
                List<HuskEntity> nearby = world.getEntitiesWithinAABB(HuskEntity.class, player.getBoundingBox().grow(64.0D));
                if (nearby.isEmpty()) spawnHunter(world, player, 25, "El Cazador");
            }
            player.getPersistentData().putLong(NEXT_HUNTER, world.getGameTime() + 1800L);
        }
    }

    private void spawnHunter(ServerWorld world, ServerPlayerEntity player, int distance, String name) {
        double angle = player.getRNG().nextDouble() * Math.PI * 2.0D;
        int x = player.getPosition().getX() + (int)(Math.cos(angle) * distance);
        int z = player.getPosition().getZ() + (int)(Math.sin(angle) * distance);
        int y = world.getHeight(Heightmap.Type.MOTION_BLOCKING, x, z);
        HuskEntity mob = EntityType.HUSK.create(world);
        if (mob == null) return;
        mob.setPosition(x + 0.5D, y, z + 0.5D);
        mob.setCustomName(new StringTextComponent(name));
        mob.setCustomNameVisible(false);
        mob.setAttackTarget(player);
        world.addEntity(mob);
    }

    @SubscribeEvent
    public void onPlayerHurt(LivingHurtEvent event) {
        if (event.getEntityLiving() instanceof PlayerEntity &&
                event.getSource().getTrueSource() instanceof HuskEntity) {
            PlayerEntity player = (PlayerEntity) event.getEntityLiving();
            int sanity = changeSanity(player, -15);
            player.sendMessage(new StringTextComponent("§5Una presencia te ha alcanzado. Cordura: " + sanity + "/100"));
        }
    }

    private int getSanity(PlayerEntity player) {
        if (!player.getPersistentData().contains(SANITY)) player.getPersistentData().putInt(SANITY, 100);
        return player.getPersistentData().getInt(SANITY);
    }

    private int changeSanity(PlayerEntity player, int amount) {
        int value = Math.max(0, Math.min(100, getSanity(player) + amount));
        player.getPersistentData().putInt(SANITY, value);
        return value;
    }
}
