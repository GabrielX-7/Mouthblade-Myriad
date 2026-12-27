package com.oai.mouthblade;

import com.oai.mouthblade.item.MouthbladeItem;
import com.oai.mouthblade.network.MouthbladeNetwork;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(MouthbladeMod.MODID)
public class MouthbladeMod {
    public static final String MODID = "mouthblade";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<Item> ECHO_CRYSTAL = ITEMS.register("echo_crystal",
            () -> new Item(new Item.Properties()));
    // Five material tiers share the same sentient weapon logic while keeping distinct item IDs,
    // recipes and item models. The original ID remains the wooden starter form for compatibility.
    public static final RegistryObject<MouthbladeItem> MOUTHBLADE = ITEMS.register("mouthblade",
            () -> new MouthbladeItem(Tiers.WOOD, 1, new Item.Properties().durability(59)));
    public static final RegistryObject<MouthbladeItem> MOUTHBLADE_STONE = ITEMS.register("mouthblade_stone",
            () -> new MouthbladeItem(Tiers.STONE, 2, new Item.Properties().durability(131)));
    public static final RegistryObject<MouthbladeItem> MOUTHBLADE_IRON = ITEMS.register("mouthblade_iron",
            () -> new MouthbladeItem(Tiers.IRON, 3, new Item.Properties().durability(250)));
    public static final RegistryObject<MouthbladeItem> MOUTHBLADE_DIAMOND = ITEMS.register("mouthblade_diamond",
            () -> new MouthbladeItem(Tiers.DIAMOND, 4, new Item.Properties().durability(1561)));
    public static final RegistryObject<MouthbladeItem> MOUTHBLADE_NETHERITE = ITEMS.register("mouthblade_netherite",
            () -> new MouthbladeItem(Tiers.NETHERITE, 5, new Item.Properties().durability(2031)));

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.mouthblade.main"))
                    .icon(() -> new ItemStack(MOUTHBLADE.get()))
                    .displayItems((params, output) -> {
                        output.accept(MOUTHBLADE.get());
                        output.accept(MOUTHBLADE_STONE.get());
                        output.accept(MOUTHBLADE_IRON.get());
                        output.accept(MOUTHBLADE_DIAMOND.get());
                        output.accept(MOUTHBLADE_NETHERITE.get());
                        output.accept(ECHO_CRYSTAL.get());
                    }).build());

    public MouthbladeMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        TABS.register(bus);
        MouthbladeNetwork.register();
    }
}
