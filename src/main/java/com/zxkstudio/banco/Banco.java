package com.zxkstudio.banco;

import com.zxkstudio.banco.net.BancoNetwork;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(Banco.MODID)
public class Banco {
    public static final String MODID = "banco";

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, MODID);
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<Block> BANCO_MILITAR = BLOCKS.register("banco_militar", BancoBlock::new);
    public static final RegistryObject<Item> BANCO_MILITAR_ITEM = ITEMS.register("banco_militar",
            () -> new BancoBlockItem(BANCO_MILITAR.get(), new Item.Properties().rarity(Rarity.EPIC).stacksTo(1)));

    public static final RegistryObject<Item> MONEDA_COBRE = ITEMS.register("moneda_cobre", () -> new MonedaItem(Moneda.COBRE));
    public static final RegistryObject<Item> MONEDA_PLATA = ITEMS.register("moneda_plata", () -> new MonedaItem(Moneda.PLATA));
    public static final RegistryObject<Item> MONEDA_ORO = ITEMS.register("moneda_oro", () -> new MonedaItem(Moneda.ORO));

    public static final RegistryObject<MenuType<BancoMenu>> BANCO_MENU = MENUS.register("banco_militar",
            () -> IForgeMenuType.create(BancoMenu::new));

    public static final RegistryObject<SoundEvent> SONIDO_DEPOSITAR = sonido("depositar");
    public static final RegistryObject<SoundEvent> SONIDO_RETIRAR = sonido("retirar");
    public static final RegistryObject<SoundEvent> SONIDO_ERROR = sonido("error");

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("banco", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.banco"))
            .icon(() -> new ItemStack(MONEDA_ORO.get()))
            .displayItems((params, out) -> {
                out.accept(BANCO_MILITAR_ITEM.get());
                out.accept(MONEDA_COBRE.get());
                out.accept(MONEDA_PLATA.get());
                out.accept(MONEDA_ORO.get());
            })
            .build());

    private static RegistryObject<SoundEvent> sonido(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, name)));
    }

    public Banco() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        MENUS.register(modBus);
        SOUNDS.register(modBus);
        TABS.register(modBus);
        modBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(BancoEvents.class);
        MinecraftForge.EVENT_BUS.register(BotinEvents.class);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, BancoConfig.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(BancoNetwork::register);
    }
}
