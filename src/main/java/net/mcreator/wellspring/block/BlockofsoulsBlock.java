package net.mcreator.wellspring.block;

import net.mcreator.wellspring.souls.WellspringSouls;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Block of Souls - blok-akumulator / tarcza.
 *
 * BlockState "charge" (0..16) przechowuje energie z pochlonietych obrazen.
 * Z kazdym losowym tickiem blok ma szanse sie rozladowac o 1; gdy zejdzie
 * do zera - zamienia sie z powrotem w minecraft:soul_sand.
 * Dzieki temu gracz musi wracac do Siftu po ichor, zeby zrobic nowy blok.
 *
 * UWAGA: plik jest czescia elementu MCreator. Jesli regenerujesz ten element
 * w MCreator, MCreator nadpisze go domyslna wersja - ZABLOKUJ element (klodka).
 */
public class BlockofsoulsBlock extends Block {

	/**
	 * 0..16 (bylo 0..8) - blok ma byc wiecej wart i wytrzymywac wiecej ciosow.
	 * Blockstate ma JEDEN wariant "", wiec zmiana zakresu nie wymaga zmian w assetach.
	 */
	public static final IntegerProperty CHARGE = IntegerProperty.create("charge", 0, 16);

	public static final int MAX_CHARGE = 16;

	/**
	 * Szansa rozladowania o 1 poziom przy jednym losowym ticku (0 = nigdy).
	 *
	 * Bylo 0.12 - za szybko. Przy randomTickSpeed 3 konkretny blok dostaje losowy
	 * tick srednio co ~1365 tickow (~68 s), wiec:
	 *   0.12 -> jeden poziom co ~9,5 min   (8 poziomow = ~76 min)
	 *   0.06 -> jeden poziom co ~19 min    (16 poziomow = ~5 h)
	 */
	public static final float SELF_DISCHARGE_CHANCE = 0.06F;

	public BlockofsoulsBlock(BlockBehaviour.Properties properties) {
		// Math.min(15, ...) - przy charge = 16 bylby poziom swiatla 18, a maks to 15.
		// 3.0F/12.0F (bylo 1.5f/10f) - nieco twardszy.
		// Narzedzie: MOTYKA, nie kilof - patrz data/minecraft/tags/block/mineable/hoe.json
		// (nawiazanie do sculka z ancient city: vanilla tez każe kopac sculk motyka).
		super(properties.sound(SoundType.METAL).strength(3.0F, 12.0F).randomTicks()
				.lightLevel(state -> Math.min(15, 2 + state.getValue(CHARGE))));
		this.registerDefaultState(this.stateDefinition.any().setValue(CHARGE, Integer.valueOf(0)));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(CHARGE);
	}

	/** Samorozladowanie. Serwer tylko (randomTick dostaje ServerLevel). */
	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int charge = state.getValue(CHARGE).intValue();
		if (charge <= 0) {
			return;
		}
		if (random.nextFloat() >= SELF_DISCHARGE_CHANCE) {
			return;
		}
		if (charge > 1) {
			level.setBlockAndUpdate(pos, state.setValue(CHARGE, Integer.valueOf(charge - 1)));
			level.playSound(null, pos, SoundEvents.SCULK_BLOCK_CHARGE, SoundSource.BLOCKS, 0.3F, 0.65F);
			level.sendParticles(ParticleTypes.SOUL, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 5,
					0.3D, 0.25D, 0.3D, 0.01D);
		} else {
			// ostatni poziom - dusze uwalniaja sie i blok wraca do piasku dusz
			level.setBlockAndUpdate(pos, Blocks.SOUL_SAND.defaultBlockState());
			level.playSound(null, pos, SoundEvents.SOUL_SAND_BREAK, SoundSource.BLOCKS, 0.9F, 0.85F);
			level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.8F, 0.55F);
			level.sendParticles(ParticleTypes.SOUL, pos.getX() + 0.5D, pos.getY() + 0.7D, pos.getZ() + 0.5D, 35,
					0.5D, 0.5D, 0.5D, 0.02D);
			if (WellspringSouls.ICHOR_DRIP != null) {
				level.sendParticles(WellspringSouls.ICHOR_DRIP, pos.getX() + 0.5D, pos.getY() + 0.6D,
						pos.getZ() + 0.5D, 20, 0.4D, 0.4D, 0.4D, 0.02D);
			}
		}
	}

	/**
	 * Wizualne: unoszace sie duszki nad blokiem, tym gestejsze im wyzszy charge
	 * (klient). To wlasnie one mowia graczowi "ten blok Cie chroni".
	 */
	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		int charge = state.getValue(CHARGE).intValue();
		if (charge <= 0) {
			return;
		}
		// gestosc rosnie z ladowaniem: 1..16 -> ~10%..90% szansy na duszka w ticku
		float chance = 0.10F + 0.05F * charge;
		if (random.nextFloat() > chance) {
			return;
		}
		double x = pos.getX() + random.nextDouble();
		double y = pos.getY() + 1.02D + random.nextDouble() * 0.8D;
		double z = pos.getZ() + random.nextDouble();
		level.addParticle(ParticleTypes.SOUL, x, y, z, 0.0D, 0.014D, 0.0D);
		if (random.nextFloat() < 0.3F && WellspringSouls.ICHOR_DRIP != null) {
			level.addParticle(WellspringSouls.ICHOR_DRIP, x, y - 0.2D, z, 0.0D, 0.01D, 0.0D);
		}
	}
}
