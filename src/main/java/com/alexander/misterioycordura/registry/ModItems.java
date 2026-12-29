package com.alexander.misterioycordura.registry;

import com.alexander.misterioycordura.MisterioCordura;
import com.alexander.misterioycordura.item.CalmCharmItem;
import com.alexander.misterioycordura.item.FieldGuideItem;
import com.alexander.misterioycordura.item.RitualSigilItem;
import com.alexander.misterioycordura.item.SaltPouchItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MisterioCordura.MODID);

    public static final RegistryObject<Item> FIELD_GUIDE = ITEMS.register("field_guide",
            () -> new FieldGuideItem(new Item.Properties().tab(ItemGroup.TAB_MISC).stacksTo(1)));
    public static final RegistryObject<Item> CALM_CHARM = ITEMS.register("calm_charm",
            () -> new CalmCharmItem(new Item.Properties().tab(ItemGroup.TAB_MISC).stacksTo(16)));
    public static final RegistryObject<Item> SALT_POUCH = ITEMS.register("salt_pouch",
            () -> new SaltPouchItem(new Item.Properties().tab(ItemGroup.TAB_MISC).stacksTo(16)));
    public static final RegistryObject<Item> RITUAL_SIGIL = ITEMS.register("ritual_sigil",
            () -> new RitualSigilItem(new Item.Properties().tab(ItemGroup.TAB_MISC).stacksTo(8)));
}
