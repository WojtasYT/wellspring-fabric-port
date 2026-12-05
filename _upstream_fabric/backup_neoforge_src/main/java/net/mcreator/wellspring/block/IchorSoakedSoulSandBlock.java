package net.mcreator.wellspring.block;

import net.mcreator.wellspring.souls.SoulsEvents;
import net.mcreator.wellspring.souls.WellspringSouls;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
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

/**
 * Blok posredni: soul sand nasiakniety ichorem.
 *
 * Powstaje, gdy wykryta zostanie kompletna konstrukcja (patrz SoulsEvents).
 * Na losowym ticku ma szanse 45/256 (dokladnie jak vanilla mud -> clay)
 * zamienic sie w block_of_souls i zuzywa wtedy jeden poziom ichoru z kotla.
 *
 * Jesli konstrukcja przestanie istniec - wraca do zwyklego soul sand.
 * Wyglada jak zwykly soul sand (model wskazuje na teksture waniliowa).
 * Nie ma go w creative inventory (nie rejestrujemy dla niego BlockItem).
 */
public class IchorSoakedSoulSandBlock extends Block {

	/**
	 * W 26.1.2 BlockBehaviour.Properties WYMAGA ustawionego ID, zanim zbudujesz blok -
	 * BlockBehaviour.<init> robi Objects.requireNonNull(id, "Block id not set"),
	 * bo z ID wylicza klucz loot table. Bez tego gra crashuje przy starcie.
	 */
	public static final ResourceKey<Block> KEY = ResourceKey.create(Registries.BLOCK,
			Identifier.fromNamespaceAndPath("wellspring", "ichor_soaked_soul_sand"));

	public IchorSoakedSoulSandBlock() {
		super(BlockBehaviour.Properties.of().setId(KEY)
				.strength(0.5F).sound(SoundType.SOUL_SAND).randomTicks());
	}

	/** ETAP C - przemiana. Serwer. */
	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		SoulsEvents.IchorDrip drip = SoulsEvents.find(level, pos);
		if (drip == null) {
			// konstrukcja zniszczona - nie zostawiamy zablokowanego bloku posredniego
			level.setBlockAndUpdate(pos, Blocks.SOUL_SAND.defaultBlockState());
			return;
		}
		if (random.nextFloat() >= SoulsEvents.CONVERSION_CHANCE) {
			return;
		}
		Block soulsBlock = WellspringSouls.blockOfSouls();
		if (soulsBlock == null) {
			return; // blok dusz nie jest zarejestrowany - nie zamieniamy
		}
		drip.consumeOneLevel(level);
		BlockState souls = soulsBlock.defaultBlockState();
		level.setBlockAndUpdate(pos, souls);
		Block.pushEntitiesUp(state, souls, level, pos);
		level.playSound(null, pos, SoundEvents.SCULK_BLOCK_CHARGE, SoundSource.BLOCKS, 1.0F, 0.9F);
		level.playSound(null, pos, SoundEvents.CONDUIT_ACTIVATE, SoundSource.BLOCKS, 0.55F, 0.7F);
		if (WellspringSouls.ICHOR_DRIP != null) {
			level.sendParticles(WellspringSouls.ICHOR_DRIP, pos.getX() + 0.5D, pos.getY() + 0.75D,
					pos.getZ() + 0.5D, 30, 0.35D, 0.45D, 0.35D, 0.02D);
		}
	}

	/**
	 * ETAP B - kapanie: czasteczki + dzwiek, czysto po stronie klienta.
	 *
	 * Krople lecna z czubka nacieku (drip.tip()), nie z tego bloku. Uzywamy
	 * WYLACZNIE wlasnej czasteczki ICHOR_DRIP - zadnego ParticleTypes.DRIPPING_WATER.
	 * Zeby to dzialalo, w WellspringClient musi byc zarejestrowany provider.
	 */
	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (WellspringSouls.ICHOR_DRIP == null) {
			return;
		}
		SoulsEvents.IchorDrip drip = SoulsEvents.find(level, pos);
		if (drip == null) {
			return;
		}
		double x = drip.tip().getX() + 0.4D + random.nextDouble() * 0.2D;
		double y = drip.tip().getY() - 0.02D;
		double z = drip.tip().getZ() + 0.4D + random.nextDouble() * 0.2D;
		// czesc kropek wisi na czubku, czesc juz odrywa sie i leci w dol
		if (random.nextFloat() < 0.55F) {
			level.addParticle(WellspringSouls.ICHOR_DRIP, x, y, z, 0.0D, -0.035D, 0.0D);
		} else {
			level.addParticle(WellspringSouls.ICHOR_DRIP, x, y + 0.03D, z, 0.0D, 0.0D, 0.0D);
		}
		if (random.nextFloat() < 0.10F) {
			level.playLocalSound(pos, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, SoundSource.BLOCKS, 0.3F,
					0.85F + random.nextFloat() * 0.25F, false);
		}
	}
}
