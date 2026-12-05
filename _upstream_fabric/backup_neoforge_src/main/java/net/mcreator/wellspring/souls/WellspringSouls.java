package net.mcreator.wellspring.souls;

import net.mcreator.wellspring.block.BlockofsoulsBlock;
import net.mcreator.wellspring.block.IchorCauldronBlock;
import net.mcreator.wellspring.block.IchorSoakedSoulSandBlock;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.function.Supplier;

/**
 * Rejestracja wszystkiego, co potrzebne Block of Souls.
 *
 * NeoForge 26.1.2 wykrywa magistrale po typie zdarzenia (IModBusEvent -> mod bus),
 * wiec jedna klasa obsluguje tu i RegisterEvent, i zdarzenia kreatywne, i kotly.
 * Zweryfikowane w bytecode: net/neoforged/fml/javafmlmod/AutomaticEventSubscriber
 * robi IModBusEvent.class.isAssignableFrom() per metoda.
 */
@EventBusSubscriber(modid = "wellspring")
public class WellspringSouls {

	/**
	 * !! WAZNE !! - ID bloku, ktory JUZ ISTNIEJE w Twoim projekcie MCreator.
	 * MCreator z klasy BlockofsoulsBlock robi ID "blockofsouls" (nazwa elementu z malej litery).
	 * Jesli u Ciebie element nazywa sie inaczej (np. block_of_souls) - zmien ONLY tutaj.
	 * My NIE rejestrujemy tego bloku - MCreator robi to sam. My tylko go znajdujemy.
	 */
	public static final String BLOCK_OF_SOULS_ID = "blockofsouls";

	// ---------- bloki (rejestrowane przez nas) ----------
	public static Block ICHOR_SOAKED_SOUL_SAND;
	public static Block ICHOR_CAULDRON;

	// ---------- przedmioty (rejestrowane przez nas) ----------
	public static Item ICHOR_CAULDRON_ITEM;

	// ---------- czasteczki ----------
	public static SimpleParticleType ICHOR_DRIP;

	// ---------- cache ----------
	private static Fluid ichorCache;
	private static Block blockOfSoulsCache;
	private static boolean blockOfSoulsResolved;

	private static final ResourceKey<CreativeModeTab> BUILDING_BLOCKS_TAB = ResourceKey
			.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("minecraft", "building_blocks"));

	private static final ResourceKey<CreativeModeTab> FUNCTIONAL_BLOCKS_TAB = ResourceKey
			.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("minecraft", "functional_blocks"));

	/**
	 * Konstruktor SimpleParticleType jest protected - dlatego mala klasa
	 * dziedziczaca. To jedyny sposob bez uzywania Access Transformera.
	 */
	public static final class IchorDripParticleType extends SimpleParticleType {

		public IchorDripParticleType() {
			super(true);
		}
	}

	public static final ResourceKey<Item> ICHOR_CAULDRON_ITEM_KEY = ResourceKey.create(Registries.ITEM,
			Identifier.fromNamespaceAndPath("wellspring", "ichor_cauldron"));

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath("wellspring", path);
	}

	/** Plyn ichor pobierany po ID - nie musimy znac klasy z Twojego projektu. */
	public static Fluid ichor() {
		if (ichorCache == null) {
			ichorCache = BuiltInRegistries.FLUID.getValue(id("ichor"));
		}
		return ichorCache;
	}

	/**
	 * Blok dusz zarejestrowany przez MCreator - znajdujemy go po ID, wiec
	 * nie musimy znac nazwy Twojej klasy rejestrujacej. Zwraca null, jesli
	 * blok nie istnieje (wszystkie mechaniki wtedy sie wylacza bez bledu).
	 */
	public static Block blockOfSouls() {
		if (!blockOfSoulsResolved) {
			blockOfSoulsResolved = true;
			Block found = BuiltInRegistries.BLOCK.getValue(id(BLOCK_OF_SOULS_ID));
			if (found != null && found != Blocks.AIR) {
				blockOfSoulsCache = found;
			}
		}
		return blockOfSoulsCache;
	}

	public static boolean ichorRegistered() {
		Fluid f = ichor();
		return f != null && f != Fluids.EMPTY;
	}

	// ==================== rejestracja ====================

	@SubscribeEvent
	public static void onRegister(RegisterEvent event) {
		if (Registries.BLOCK.equals(event.getRegistryKey())) {
			// block_of_souls NIE jest tu rejestrowany - robi to MCreator.
			registerBlock(event, "ichor_soaked_soul_sand",
					() -> ICHOR_SOAKED_SOUL_SAND = new IchorSoakedSoulSandBlock());
			registerBlock(event, "ichor_cauldron", () -> ICHOR_CAULDRON = new IchorCauldronBlock());
		} else if (Registries.ITEM.equals(event.getRegistryKey())) {
			// Item.Properties tez WYMAGA ID (Item$Properties.itemIdOrThrow -> "Item id not set").
			// useBlockDescriptionPrefix() = klucz tlumaczenia "block.wellspring.ichor_cauldron"
			// (BlockItem w 26.1.2 juz go sam NIE ustawia), a model leci z assets/wellspring/items/.
			registerItem(event, "ichor_cauldron", () -> ICHOR_CAULDRON_ITEM = new BlockItem(ICHOR_CAULDRON,
					new Item.Properties().setId(ICHOR_CAULDRON_ITEM_KEY).useBlockDescriptionPrefix()));
			// UWAGA: ichor_soaked_soul_sand celowo NIE dostaje BlockItem -
			// zgodnie ze specyfikacja nie ma byc dostepny w creative inventory.
			// block_of_souls ma BlockItem zarejestrowany przez MCreator.
		} else if (Registries.PARTICLE_TYPE.equals(event.getRegistryKey())) {
			event.register(Registries.PARTICLE_TYPE, id("ichor_drip"),
					() -> ICHOR_DRIP = new IchorDripParticleType());
		}
	}

	private static void registerBlock(RegisterEvent event, String name, Supplier<Block> supplier) {
		event.register(Registries.BLOCK, id(name), supplier);
	}

	private static void registerItem(RegisterEvent event, String name, Supplier<Item> supplier) {
		event.register(Registries.ITEM, id(name), supplier);
	}

	/*
	 * UWAGA - w v1.2 USUNIETO onCauldronFluidContent (RegisterCauldronFluidContentEvent).
	 *
	 * To wlasnie ta rejestracja powodowala, ze z nacieku lecialy krople WODY:
	 * vanilla PointedDripstoneBlock.getFluidAboveStalactite() sprawdza Fluids.WATER/LAVA,
	 * a NeoForge patchuje to o CauldronFluidContent. Skoro nasz kociol byl
	 * zarejestrowany jako "zawiera ichor", naciek pod nim zaczal sam generowac
	 * waniliowe krople - a vanilla mapuje kazdy plyn nie-lawa na czasteczki wody.
	 *
	 * Kociol rozpoznajemy teraz po prostu po tym, ze to nasz blok
	 * (SoulsEvents.find -> cauldronState.is(ICHOR_CAULDRON)), wiec ta rejestracja
	 * nie jest do niczego potrzebna. Tracimy tylko Capabilities.Fluid.BLOCK na
	 * kotle (integracja z rurami z innych modow) - nie bylo to w wymaganiach.
	 */

	@SubscribeEvent
	public static void onCreativeTabs(BuildCreativeModeTabContentsEvent event) {
		ResourceKey<CreativeModeTab> tab = event.getTabKey();
		if (BUILDING_BLOCKS_TAB.equals(tab)) {
			if (ICHOR_CAULDRON_ITEM != null) {
				event.accept(new ItemStack(ICHOR_CAULDRON_ITEM));
			}
		}
	}
}
