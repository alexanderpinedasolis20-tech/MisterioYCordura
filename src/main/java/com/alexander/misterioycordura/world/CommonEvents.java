package com.alexander.misterioycordura.world;

import com.alexander.misterioycordura.MisterioCordura;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.monster.HuskEntity;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;
import java.util.Locale;

public class CommonEvents {
    private static final String STRUCTURES_KEY = "myc_structures_done";
    private static final String SANITY_KEY = "myc_sanity";
    private static final String NEXT_HUNTER_KEY = "myc_next_hunter";
    private static final String SLEEP_EVENT_KEY = "myc_sleep_event";
    private static final String LAST_VILLAGER_KEY = "myc_last_villager";
    private static final String VOICE_KEY = "myc_voice";
    private static final String MODE_KEY = "myc_dialog_mode";

    @SubscribeEvent
    public void onFirstJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        if (player.getEntityWorld().isRemote) return;
        ServerWorld world = player.getServerWorld();

        if (!player.getPersistentData().getBoolean(STRUCTURES_KEY)) {
            HorrorStructures.buildStartingSet(world, player.getPosition());
            player.getPersistentData().putBoolean(STRUCTURES_KEY, true);
            player.getPersistentData().putInt(SANITY_KEY, 100);
            player.getPersistentData().putBoolean(VOICE_KEY, true);
            player.getPersistentData().putString(MODE_KEY, "ambos");
            player.inventory.addItemStackToInventory(new net.minecraft.item.ItemStack(MisterioCordura.FIELD_GUIDE.get()));
            player.sendMessage(new StringTextComponent("§5[MISTERIO Y CORDURA] §7Algo ha cambiado. Se han registrado diez lugares extraños en los alrededores. No vayas solo."));
            player.sendMessage(new StringTextComponent("§7Acércate a un aldeano y haz clic derecho para hablar. Usa §e!talk §7seguido de tu pregunta."));
            player.getPersistentData().putLong(NEXT_HUNTER_KEY, world.getGameTime() + 2400L);
        }
    }

    @SubscribeEvent
    public void onVillagerInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getWorld().isRemote || !(event.getTarget() instanceof VillagerEntity)) return;
        PlayerEntity player = event.getPlayer();
        VillagerEntity villager = (VillagerEntity) event.getTarget();
        player.getPersistentData().putInt(LAST_VILLAGER_KEY, villager.getEntityId());

        StringTextComponent prompt = new StringTextComponent("§6[ HABLAR ]");
        Style style = new Style();
        style.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "!talk "));
        prompt.setStyle(style);
        player.sendMessage(new StringTextComponent("§7El aldeano te mira. "));
        player.sendMessage(prompt);
        player.sendMessage(choice("§fPreguntar por el pueblo", "!talk pueblo"));
        player.sendMessage(choice("§fPreguntar por el bosque", "!talk bosque"));
        player.sendMessage(choice("§fPreguntar por desapariciones", "!talk desapariciones"));
        player.sendMessage(choice("§fPreguntar por rituales", "!talk rituales"));
        player.sendMessage(choice("§fPreguntar por criaturas", "!talk criaturas"));
        player.sendMessage(choice("§fEscribir mi propia pregunta", "!talk "));
        event.setCanceled(true);
    }

    private StringTextComponent choice(String label, String command) {
        StringTextComponent component = new StringTextComponent(label);
        Style style = new Style();
        style.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, command));
        component.setStyle(style);
        return component;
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
            return;
        }
        if (lower.startsWith("!mycvoz")) {
            event.setCanceled(true);
            boolean enabled = lower.endsWith("on");
            player.getPersistentData().putBoolean(VOICE_KEY, enabled);
            player.sendMessage(new StringTextComponent(enabled ? "§aVoces ambientales activadas." : "§7Voces ambientales desactivadas."));
            return;
        }
        if (lower.startsWith("!mycmodo")) {
            event.setCanceled(true);
            String mode = lower.replace("!mycmodo", "").trim();
            if (!mode.equals("texto") && !mode.equals("voz") && !mode.equals("ambos") && !mode.equals("ninguno")) {
                player.sendMessage(new StringTextComponent("§eUso: !mycmodo texto | voz | ambos | ninguno"));
                return;
            }
            player.getPersistentData().putString(MODE_KEY, mode);
            player.sendMessage(new StringTextComponent("§aModo de diálogo: " + mode));
        }
    }

    private void answerVillager(ServerPlayerEntity player, String question) {
        int id = player.getPersistentData().getInt(LAST_VILLAGER_KEY);
        Entity entity = player.getServerWorld().getEntityByID(id);
        VillagerEntity villager = entity instanceof VillagerEntity ? (VillagerEntity) entity : null;

        if (question.isEmpty()) {
            player.sendMessage(new StringTextComponent("§eEscribe tu pregunta después de !talk. Ejemplo: !talk ¿qué pasó en el cementerio?"));
            return;
        }

        String q = question.toLowerCase(Locale.ROOT);
        int mood = 0;
        String emotion = "§a[Aldeano tranquilo] ";
        String response;

        if (q.contains("bosque") || q.contains("árbol") || q.contains("arbol")) {
            response = choose(player, villager, "No entres entre los árboles cuando se apague el sol. Hay algo que camina sin hacer ruido.", "Vi una figura junto al arroyo. Cuando parpadeé, estaba detrás de mí.", "Mi abuelo decía que el bosque cambia los caminos cuando alguien lo observa.");
            mood = 2; emotion = "§5[Aldeano asustado] ";
        } else if (q.contains("desapar") || q.contains("hermano") || q.contains("persona")) {
            response = choose(player, villager, "Tres personas salieron a buscar la torre. Solo volvió una, y no quiso hablar.", "No preguntes por la familia del molinero. Su casa sigue encendida aunque está vacía.", "Encontramos huellas que empezaban en mitad del camino y terminaban frente al pozo.");
            mood = 2; emotion = "§5[Aldeano tembloroso] ";
        } else if (q.contains("ritual") || q.contains("altar") || q.contains("símbolo") || q.contains("simbolo")) {
            response = choose(player, villager, "El altar no es una tumba. Es una puerta que nadie debería intentar abrir.", "Vi luces alrededor de las piedras. Nadie del pueblo admite haber estado allí.", "Los libros antiguos tienen páginas arrancadas. No sé quién se las llevó.");
            mood = 3; emotion = "§c[Aldeano desconfiado] ";
        } else if (q.contains("criatura") || q.contains("monstruo") || q.contains("cosa") || q.contains("observador")) {
            response = choose(player, villager, "No tiene un rostro que pueda recordar. Pero siempre sabe dónde estás.", "No lo llames. Si responde, corre hacia las luces del pueblo.", "Mi vecino dice que esa cosa copia la forma de quienes desaparecen.");
            mood = 2; emotion = "§5[Aldeano aterrorizado] ";
        } else if (q.contains("pozo")) {
            response = choose(player, villager, "No tires piedras al pozo. A veces algo responde desde abajo.", "La cuerda es nueva, pero el cubo vuelve mojado aunque nadie lo use.", "El pozo estaba sellado cuando llegué. Alguien lo abrió desde dentro.");
            mood = 2; emotion = "§5[Aldeano nervioso] ";
        } else if (q.contains("cementerio") || q.contains("tumba") || q.contains("muerto")) {
            response = choose(player, villager, "Hay lápidas con nombres de personas que todavía viven en el pueblo.", "Por la noche se escuchan pasos entre las tumbas. No son de los vivos.", "El mausoleo tiene una puerta que aparece cerrada cada mañana.");
            mood = 2; emotion = "§5[Aldeano asustado] ";
        } else if (q.contains("cabaña") || q.contains("casa") || q.contains("refugio")) {
            response = choose(player, villager, "La cabaña tiene una habitación que no aparece en los planos.", "No duermas con la ventana mirando al bosque.", "Alguien deja comida en la mesa. Nadie admite haber entrado.");
            mood = 1; emotion = "§e[Aldeano preocupado] ";
        } else if (q.contains("pueblo") || q.contains("aldea")) {
            response = choose(player, villager, "El pueblo no siempre estuvo aquí. Las casas antiguas aparecieron después de la niebla.", "Todos oyen la campana, pero nadie encuentra la torre de donde viene.", "No todos los que viven aquí nacieron aquí. Algunos llegaron sin recordar su nombre.");
            mood = 1; emotion = "§e[Aldeano serio] ";
        } else if (q.contains("quién") || q.contains("quien") || q.contains("eres")) {
            response = choose(player, villager, "Soy alguien que intenta seguir vivo. Deberías hacer lo mismo.", "No importa quién soy. Lo importante es que no confíes en todos.", "Me llamo como me llamaba antes de que comenzaran los susurros.");
            mood = 3; emotion = "§c[Aldeano desconfiado] ";
        } else if (q.contains("ayuda") || q.contains("proteger") || q.contains("salvar")) {
            response = choose(player, villager, "Busca un lugar iluminado y no te alejes de las casas.", "La sal vieja puede retrasar a algunas cosas. No las detiene para siempre.", "Si oyes tres golpes, no abras. Si oyes cuatro, ya es tarde para fingir que no estás.");
            mood = 1; emotion = "§e[Aldeano preocupado] ";
        } else {
            response = choose(player, villager, "No sé qué responderte. Pero desde que llegaste, el pueblo duerme peor.", "Esa pregunta me recuerda algo... aunque no logro recordar qué.", "Quizá deberías preguntar a la anciana junto a la iglesia. Ella sabe más que yo.");
            mood = 0;
        }

        if (villager != null) {
            int trust = villager.getPersistentData().getInt("myc_trust");
            villager.getPersistentData().putInt("myc_trust", Math.min(100, trust + 1));
            villager.getPersistentData().putInt("myc_mood", mood);
            String icon = mood == 2 ? "☹" : mood == 3 ? "!" : mood == 1 ? "…" : "☺";
            villager.setCustomName(new StringTextComponent("Aldeano [" + icon + "]"));
            villager.setCustomNameVisible(true);

            String mode = player.getPersistentData().getString(MODE_KEY);
            if (player.getPersistentData().getBoolean(VOICE_KEY) &&
                    (mode.equals("voz") || mode.equals("ambos") || mode.isEmpty())) {
                float pitch = 0.78F + (Math.abs(villager.getUniqueID().hashCode()) % 45) / 100.0F;
                villager.getEntityWorld().playSound(null, villager.getPosition(),
                        SoundEvents.ENTITY_VILLAGER_AMBIENT, SoundCategory.NEUTRAL, 0.8F, pitch);
            }
            if (mode.equals("texto") || mode.equals("ambos") || mode.isEmpty()) {
                player.sendMessage(new StringTextComponent(emotion + response));
            }
        } else {
            player.sendMessage(new StringTextComponent(emotion + response));
        }
    }

    private String choose(ServerPlayerEntity player, VillagerEntity villager, String a, String b, String c) {
        int identity = villager == null ? player.getUniqueID().hashCode() : villager.getUniqueID().hashCode();
        int count = player.getPersistentData().getInt("myc_question_count");
        int index = Math.floorMod(identity + count, 3);
        player.getPersistentData().putInt("myc_question_count", count + 1);
        return index == 0 ? a : index == 1 ? b : c;
    }

    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getWorld().isRemote) return;
        PlayerEntity player = event.getPlayer();
        net.minecraft.item.ItemStack stack = event.getItemStack();
        if (stack.getItem() == MisterioCordura.CALM_CHARM.get()) {
            changeSanity(player, 25);
            player.sendMessage(new StringTextComponent("§bEl amuleto te devuelve la calma."));
        } else if (stack.getItem() == MisterioCordura.SALT_POUCH.get()) {
            player.getPersistentData().putLong("myc_ward_until", player.getEntityWorld().getGameTime() + 300L);
            player.sendMessage(new StringTextComponent("§fLa sal forma un límite protector durante unos segundos."));
            stack.shrink(1);
        } else if (stack.getItem() == MisterioCordura.RITUAL_SIGIL.get()) {
            changeSanity(player, 40);
            player.getPersistentData().putLong("myc_ward_until", player.getEntityWorld().getGameTime() + 600L);
            player.sendMessage(new StringTextComponent("§5El sello vibra y una presencia se aleja."));
            stack.shrink(1);
        } else {
            return;
        }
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
            long daytime = world.getDayTime() % 24000L;
            boolean night = daytime > 12500L && daytime < 23500L;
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
            if (sanity < 20 && player.getRNG().nextInt(5) == 0) {
                world.playSound(null, player.getPosition().add(4, 0, -3),
                        SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.AMBIENT, 0.7F, 0.55F);
            }
        }

        long wardUntil = player.getPersistentData().getLong("myc_ward_until");
        if (wardUntil > world.getGameTime()) {
            List<HuskEntity> nearby = world.getEntitiesWithinAABB(HuskEntity.class,
                    player.getBoundingBox().grow(9.0D));
            for (HuskEntity mob : nearby) {
                mob.setAttackTarget(null);
                mob.setMotion(mob.getMotion().scale(0.35D));
            }
        }

        if (player.isSleeping()) {
            if (!player.getPersistentData().getBoolean(SLEEP_EVENT_KEY)) {
                player.getPersistentData().putBoolean(SLEEP_EVENT_KEY, true);
                if (player.getRNG().nextInt(5) == 0) {
                    spawnHunter(world, player, 9, "El Visitante Nocturno");
                    player.sendMessage(new StringTextComponent("§5Algo se mueve fuera de tu refugio..."));
                }
            }
        } else {
            player.getPersistentData().putBoolean(SLEEP_EVENT_KEY, false);
        }

        long next = player.getPersistentData().getLong(NEXT_HUNTER_KEY);
        if (world.getGameTime() >= next && player.ticksExisted % 100 == 0) {
            if (player.getRNG().nextInt(4) == 0 &&
                    (getSanity(player) < 55 || world.getDayTime() % 24000L > 13000L)) {
                List<HuskEntity> nearby = world.getEntitiesWithinAABB(HuskEntity.class,
                        player.getBoundingBox().grow(64.0D));
                if (nearby.isEmpty()) spawnHunter(world, player, 25, "El Cazador");
            }
            player.getPersistentData().putLong(NEXT_HUNTER_KEY, world.getGameTime() + 1800L);
        }
    }

    private void spawnHunter(ServerWorld world, ServerPlayerEntity player, int distance, String name) {
        double angle = player.getRNG().nextDouble() * Math.PI * 2.0D;
        int x = player.getPosition().getX() + (int) (Math.cos(angle) * distance);
        int z = player.getPosition().getZ() + (int) (Math.sin(angle) * distance);
        int y = world.getHeight(Heightmap.Type.MOTION_BLOCKING, x, z);
        HuskEntity hunter = EntityType.HUSK.create(world);
        if (hunter == null) return;
        hunter.setPosition(x + 0.5D, y, z + 0.5D);
        hunter.setCustomName(new StringTextComponent(name));
        hunter.setCustomNameVisible(false);
        hunter.setAttackTarget(player);
        world.addEntity(hunter);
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
        if (!player.getPersistentData().contains(SANITY_KEY)) {
            player.getPersistentData().putInt(SANITY_KEY, 100);
        }
        return player.getPersistentData().getInt(SANITY_KEY);
    }

    private int changeSanity(PlayerEntity player, int amount) {
        int value = Math.max(0, Math.min(100, getSanity(player) + amount));
        player.getPersistentData().putInt(SANITY_KEY, value);
        return value;
    }
}
