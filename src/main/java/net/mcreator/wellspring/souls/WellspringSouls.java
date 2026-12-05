package net.mcreator.wellspring.souls;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.mcreator.wellspring.init.WellspringModBlocks;
import net.mcreator.wellspring.init.WellspringModItems;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public class WellspringSouls {
public static final String BLOCK_OF_SOULS_ID = "blockofsouls";

public static Block ICHOR_SOAKED_SOUL_SAND;
public static Block ICHOR_CAULDRON;
public static Item ICHOR_CAULDRON_ITEM;
public static SimpleParticleType ICHOR_DRIP;

private static Fluid ichorCache;
private static Block blockOfSoulsCache;
private static boolean blockOfSoulsResolved;

private static final ResourceKey<CreativeModeTab> BUILDING_BLOCKS_TAB = ResourceKey
.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("minecraft", "building_blocks"));

public static Identifier id(String path) {
return Identifier.fromNamespaceAndPath("wellspring", path);
}

public static void init() {
ICHOR_SOAKED_SOUL_SAND = WellspringModBlocks.ICHOR_SOAKED_SOUL_SAND;
ICHOR_CAULDRON = WellspringModBlocks.ICHOR_CAULDRON;
ICHOR_DRIP = WellspringParticles.ICHOR_DRIP;

Item foundCauldronItem = BuiltInRegistries.ITEM.getValue(id("ichor_cauldron"));
        if (foundCauldronItem != null && foundCauldronItem != Items.AIR) {
            ICHOR_CAULDRON_ITEM = foundCauldronItem;
        }

        CreativeModeTabEvents.modifyOutputEvent(BUILDING_BLOCKS_TAB).register(entries -> {
            if (ICHOR_CAULDRON_ITEM != null && ICHOR_CAULDRON_ITEM != Items.AIR) {
                ItemStack stack = new ItemStack(ICHOR_CAULDRON_ITEM);
                if (!stack.isEmpty()) {
                    entries.accept(stack);
                }
            }
        });
}

public static Fluid ichor() {
if (ichorCache == null) {
ichorCache = BuiltInRegistries.FLUID.getValue(id("ichor"));
}
return ichorCache;
}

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
}
