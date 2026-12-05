package net.mcreator.wellspring.worldgen;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/**
 * Jeziorko ichoru (wellspring:ichor_pool).
 *
 * Zasady: basen jest WYCIETY w podlozu (a nie dobudowany), obrys jest nieregularny
 * (2-3 nachodzace na siebie platy + postrzepienie), glebokosc rosnie ku srodkowi,
 * krawedz jest wylozona innym blokiem, wysepki wystaja najwyzej 1 blok nad tafle.
 * Zadnych blokow w powietrzu, zadnych lewitujacych wysp, zadnych regularnych slupow.
 *
 * Wszystkie sygnatury sprawdzone w client.jar MC 26.1.2 (javap) - patrz RAPORT.md.
 */
public class IchorPoolFeature extends Feature<IchorPoolFeature.Configuration> {

	/** Flaga worldgenu: bez aktualizacji sasiadow. Uzywana tez przez minecraft:lake. */
	private static final int SET_FLAG = 2;
	private static final int NONE = Integer.MIN_VALUE;

	public IchorPoolFeature(Codec<Configuration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<Configuration> context) {
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		Configuration cfg = context.config();
		BlockPos origin = context.origin();

		if (origin.getY() < cfg.minY() || origin.getY() > cfg.maxY()) {
			return false;
		}

		// --- 1. podloga w punkcie startowym (skan w dol przez powietrze) ---
		BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos(origin.getX(), origin.getY(), origin.getZ());
		int steps = 0;
		while (steps <= cfg.maxFloorScan() && probe.getY() > level.getMinY() && !isGround(level, probe, cfg)) {
			if (!level.getBlockState(probe).isAir()) {
				return false; // weszlismy w cos, co nie jest ani powietrzem ani gruntem
			}
			probe.move(Direction.DOWN);
			steps++;
		}
		if (steps > cfg.maxFloorScan() || probe.getY() <= level.getMinY()) {
			return false;
		}
		int anchorY = probe.getY();

		int r = Math.max(2, cfg.radius().sample(random));
		int maxDepth = Math.max(1, cfg.depth().sample(random));
		int span = r + 2;
		int size = 2 * span + 1;

		int[] surface = new int[size * size];
		int[] depth = new int[size * size];
		float[] center = new float[size * size];
		boolean[] basin = new boolean[size * size];
		java.util.Arrays.fill(surface, NONE);

		// --- 2. obrys: 2-3 nachodzace platy (kolo by bylo nudne) ---
		int lobes = 2 + random.nextInt(2);
		double[] lx = new double[lobes];
		double[] lz = new double[lobes];
		double[] lr = new double[lobes];
		for (int i = 0; i < lobes; i++) {
			if (i == 0) {
				lx[i] = 0.0;
				lz[i] = 0.0;
				lr[i] = r;
			} else {
				lx[i] = (random.nextDouble() - 0.5) * r * 1.2;
				lz[i] = (random.nextDouble() - 0.5) * r * 1.2;
				lr[i] = r * (0.5 + random.nextDouble() * 0.45);
			}
		}

		for (int dx = -span; dx <= span; dx++) {
			for (int dz = -span; dz <= span; dz++) {
				int idx = index(dx, dz, span, size);
				float t = -1.0F;
				for (int i = 0; i < lobes; i++) {
					double d = Math.sqrt((dx - lx[i]) * (dx - lx[i]) + (dz - lz[i]) * (dz - lz[i]));
					t = Math.max(t, (float) (1.0 - d / lr[i]));
				}
				if (t <= 0.0F) {
					continue;
				}
				t -= random.nextFloat() * 0.22F; // postrzepienie krawedzi
				int sy = columnSurface(level, cfg, origin.getX() + dx, origin.getZ() + dz, anchorY + cfg.maxStep() + 2, anchorY - cfg.maxStep() - 2);
				if (sy == NONE || Math.abs(sy - anchorY) > cfg.maxStep()) {
					continue;
				}
				surface[idx] = sy;
				center[idx] = Math.max(0.0F, t);
				int d = Math.round(maxDepth * Math.max(0.0F, t));
				if (random.nextFloat() < 0.25F) {
					d += random.nextBoolean() ? 1 : -1; // nierowny "spadek" dna
				}
				depth[idx] = Math.max(1, Math.min(maxDepth, d));
				basin[idx] = true;
			}
		}

		// --- 3. uszczelnienie: wyrzucamy komorki, przez ktore ichor by uciekl ---
		if (cfg.sealEdges()) {
			for (int dx = -span; dx <= span; dx++) {
				for (int dz = -span; dz <= span; dz++) {
					int idx = index(dx, dz, span, size);
					if (!basin[idx] || depth[idx] < 2) {
						if (basin[idx]) {
							basin[idx] = false; // sam wierzch bez cieczy - nic tu nie stawiamy
						}
						continue;
					}
					int sy = surface[idx];
					int fluidBottom = sy - depth[idx] + 1;
					if (!isSolidAt(level, origin.getX() + dx, fluidBottom - 1, origin.getZ() + dz)) {
						basin[idx] = false; // dziurawe dno
						continue;
					}
					if (!neighboursSealed(level, basin, surface, depth, dx, dz, span, size, origin)) {
						basin[idx] = false; // styk ze szczelina / uskokiem terenu
					}
				}
			}
		}

		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean placed = false;

		// --- 4. wyciecie misy + wlany ichor ---
		for (int dx = -span; dx <= span; dx++) {
			for (int dz = -span; dz <= span; dz++) {
				int idx = index(dx, dz, span, size);
				if (!basin[idx]) {
					continue;
				}
				int x = origin.getX() + dx;
				int z = origin.getZ() + dz;
				int sy = surface[idx];
				int d = depth[idx];
				for (int k = 0; k < d; k++) {
					int y = sy - k;
					pos.set(x, y, z);
					// najwyzsza warstwa zostaje powietrzem -> tafla jest jeden blok ponizej gruntu
					BlockState state = k == 0 ? Blocks.AIR.defaultBlockState() : cfg.fluid().getState(level, random, pos);
					if (level.setBlock(pos, state, SET_FLAG)) {
						placed = true;
					}
				}
				// dno basenu
				pos.set(x, sy - d, z);
				if (isGround(level, pos, cfg)) {
					level.setBlock(pos, cfg.floor().getState(level, random, pos), SET_FLAG);
				}
				if (d > 1) {
					markAboveForPostProcessing(level, new BlockPos(x, sy - d + 1, z));
				}
			}
		}

		if (!placed) {
			return false;
		}

		// --- 5. otoczka: pierscien wokol basenu dostaje inny blok ---
		for (int dx = -span; dx <= span; dx++) {
			for (int dz = -span; dz <= span; dz++) {
				int idx = index(dx, dz, span, size);
				if (basin[idx] || surface[idx] == NONE || !touchesBasin(basin, dx, dz, span, size)) {
					continue;
				}
				int x = origin.getX() + dx;
				int z = origin.getZ() + dz;
				int sy = surface[idx];
				for (int y = sy; y >= sy - maxDepth; y--) {
					pos.set(x, y, z);
					if (isGround(level, pos, cfg)) {
						level.setBlock(pos, cfg.rim().getState(level, random, pos), SET_FLAG);
					}
				}
			}
		}

		// --- 6. wysepki (najwyzej 1 blok nad tafle) ---
		int islands = 0;
		for (int dx = -span; dx <= span && islands < 2; dx++) {
			for (int dz = -span; dz <= span && islands < 2; dz++) {
				int idx = index(dx, dz, span, size);
				if (!basin[idx] || depth[idx] < 2 || center[idx] < 0.45F) {
					continue;
				}
				if (random.nextFloat() >= cfg.islandChance() * 0.12F) {
					continue;
				}
				int x = origin.getX() + dx;
				int z = origin.getZ() + dz;
				int sy = surface[idx];
				int d = depth[idx];
				int top = sy - 1 + (random.nextBoolean() ? 1 : 0);
				for (int y = sy - d; y <= top; y++) {
					pos.set(x, y, z);
					level.setBlock(pos, cfg.rim().getState(level, random, pos), SET_FLAG);
				}
				islands++;
			}
		}

		// --- 7. ozdoby: tylko na litym podparciu, nigdy w powietrzu ---
		BlockStateProvider decoration = cfg.decoration().orElse(null);
		if (decoration != null && cfg.decorationChance() > 0.0F) {
			for (int dx = -span; dx <= span; dx++) {
				for (int dz = -span; dz <= span; dz++) {
					int idx = index(dx, dz, span, size);
					if (basin[idx] || surface[idx] == NONE || !touchesBasin(basin, dx, dz, span, size)) {
						continue;
					}
					if (random.nextFloat() >= cfg.decorationChance()) {
						continue;
					}
					int x = origin.getX() + dx;
					int z = origin.getZ() + dz;
					int y = surface[idx] + 1;
					pos.set(x, y, z);
					if (level.getBlockState(pos).isAir() && isSolidAt(level, x, y - 1, z)) {
						level.setBlock(pos, decoration.getState(level, random, pos), SET_FLAG);
					}
				}
			}
		}

		return true;
	}

	// ==================== pomocnicze ====================

	/** Wysokosc pierwszego bloku gruntu w kolumnie (skan w dol), albo NONE gdy brak. */
	private int columnSurface(WorldGenLevel level, Configuration cfg, int x, int z, int fromY, int toY) {
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, fromY, z);
		for (int y = fromY; y >= toY; y--) {
			p.setY(y);
			BlockState state = level.getBlockState(p);
			if (isGround(state, cfg)) {
				return y;
			}
			if (!state.isAir()) {
				return NONE; // obcy blok - nie wycinamy w nim basenu
			}
		}
		return NONE;
	}

	private boolean neighboursSealed(WorldGenLevel level, boolean[] basin, int[] surface, int[] depth, int dx, int dz, int span, int size, BlockPos origin) {
		int idx = index(dx, dz, span, size);
		int sy = surface[idx];
		int bottom = sy - depth[idx] + 1;
		for (int i = 0; i < 4; i++) {
			int nx = dx + (i == 0 ? 1 : i == 1 ? -1 : 0);
			int nz = dz + (i == 2 ? 1 : i == 3 ? -1 : 0);
			if (nx < -span || nx > span || nz < -span || nz > span) {
				return false;
			}
			if (basin[index(nx, nz, span, size)]) {
				continue; // czesc basenu - ciecz ma prawo tam byc
			}
			for (int y = bottom; y <= sy - 1; y++) {
				if (!isSolidAt(level, origin.getX() + nx, y, origin.getZ() + nz)) {
					return false;
				}
			}
		}
		return true;
	}

	private boolean touchesBasin(boolean[] basin, int dx, int dz, int span, int size) {
		return basinAt(basin, dx + 1, dz, span, size) || basinAt(basin, dx - 1, dz, span, size) || basinAt(basin, dx, dz + 1, span, size) || basinAt(basin, dx, dz - 1, span, size);
	}

	/** Odczyt z siatki z kontrola zakresu - brzeg siatki nie ma sasiadow poza nia. */
	private boolean basinAt(boolean[] basin, int dx, int dz, int span, int size) {
		if (dx < -span || dx > span || dz < -span || dz > span) {
			return false;
		}
		return basin[index(dx, dz, span, size)];
	}

	private int index(int dx, int dz, int span, int size) {
		return (dx + span) * size + (dz + span);
	}

	private boolean isSolidAt(WorldGenLevel level, int x, int y, int z) {
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, y, z);
		BlockState state = level.getBlockState(p);
		return !state.isAir() && state.getFluidState().isEmpty();
	}

	private boolean isGround(WorldGenLevel level, BlockPos.MutableBlockPos pos, Configuration cfg) {
		return isGround(level.getBlockState(pos), cfg);
	}

	private boolean isGround(BlockState state, Configuration cfg) {
		return state.is(cfg.ground(), s -> true);
	}

	// ==================== konfiguracja ====================

	public record Configuration(
			BlockStateProvider fluid,
			BlockStateProvider rim,
			BlockStateProvider floor,
			Optional<BlockStateProvider> decoration,
			TagKey<Block> ground,
			IntProvider radius,
			IntProvider depth,
			float islandChance,
			float decorationChance,
			int maxFloorScan,
			int maxStep,
			int minY,
			int maxY,
			boolean sealEdges) implements FeatureConfiguration {

		public static final Codec<Configuration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				BlockStateProvider.CODEC.fieldOf("fluid").forGetter(Configuration::fluid),
				BlockStateProvider.CODEC.fieldOf("rim").forGetter(Configuration::rim),
				BlockStateProvider.CODEC.fieldOf("floor").forGetter(Configuration::floor),
				BlockStateProvider.CODEC.optionalFieldOf("decoration").forGetter(Configuration::decoration),
				TagKey.codec(Registries.BLOCK).fieldOf("ground").forGetter(Configuration::ground),
				IntProviders.codec(1, 12).fieldOf("radius").forGetter(Configuration::radius),
				IntProviders.codec(1, 6).fieldOf("depth").forGetter(Configuration::depth),
				Codec.FLOAT.optionalFieldOf("island_chance", 0.30F).forGetter(Configuration::islandChance),
				Codec.FLOAT.optionalFieldOf("decoration_chance", 0.10F).forGetter(Configuration::decorationChance),
				Codec.INT.optionalFieldOf("max_floor_scan", 24).forGetter(Configuration::maxFloorScan),
				Codec.INT.optionalFieldOf("max_step", 2).forGetter(Configuration::maxStep),
				Codec.INT.optionalFieldOf("min_y", -64).forGetter(Configuration::minY),
				Codec.INT.optionalFieldOf("max_y", 320).forGetter(Configuration::maxY),
				Codec.BOOL.optionalFieldOf("seal_edges", true).forGetter(Configuration::sealEdges)
		).apply(instance, Configuration::new));
	}
}
