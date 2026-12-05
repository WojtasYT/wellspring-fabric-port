package net.mcreator.wellspring.block;

import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Kociol wypelniony ichorem (poziomy 1..3, dokladnie jak waniliowy kociol z woda).
 *
 * Gracz nie stawia tego bloku z creative inventory jako "specjalnego" -
 * po prostu nalewa ichor do ZWYKLEGO waniliowego kotla wiadrem (obsluguje to
 * SoulsEvents.onRightClickBlock), a kociol zmienia sie w ten blok.
 *
 * Dzieki rejestracji w RegisterCauldronFluidContentEvent NeoForge wie,
 * ze ten blok <-> fluid wellspring:ichor i wystawia go przez
 * Capabilities.Fluid.BLOCK (CauldronWrapper).
 *
 * Precipitation.NONE = deszcz go nie napelni.
 */
public class IchorCauldronBlock extends LayeredCauldronBlock {

	/** Patrz komentarz w IchorSoakedSoulSandBlock - ID jest w 26.1.2 obowiazkowe. */
	public static final ResourceKey<Block> KEY = ResourceKey.create(Registries.BLOCK,
			Identifier.fromNamespaceAndPath("wellspring", "ichor_cauldron"));

	public IchorCauldronBlock() {
		super(Biome.Precipitation.NONE, CauldronInteractions.EMPTY,
				BlockBehaviour.Properties.of().setId(KEY)
						.strength(2.0F).sound(SoundType.METAL).randomTicks());
	}
}
