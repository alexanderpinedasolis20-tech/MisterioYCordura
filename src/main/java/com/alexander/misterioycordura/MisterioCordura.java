package com.alexander.misterioycordura;

import com.alexander.misterioycordura.world.CommonEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@Mod(MisterioCordura.MODID)
public class MisterioCordura {
    public static final String MODID = "misterio_y_cordura";

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Item> FIELD_GUIDE = ITEMS.register("field_guide",
            () -> new Item(new Item.Properties().group(ItemGroup.MISC).maxStackSize(1)));
    public static final RegistryObject<Item> CALM_CHARM = ITEMS.register("calm_charm",
            () -> new Item(new Item.Properties().group(ItemGroup.MISC).maxStackSize(1)));
    public static final RegistryObject<Item> SALT_POUCH = ITEMS.register("salt_pouch",
            () -> new Item(new Item.Properties().group(ItemGroup.MISC).maxStackSize(16)));
    public static final RegistryObject<Item> RITUAL_SIGIL = ITEMS.register("ritual_sigil",
            () -> new Item(new Item.Properties().group(ItemGroup.MISC).maxStackSize(16)));

    public MisterioCordura() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modBus);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new CommonEvents());
    }
}
