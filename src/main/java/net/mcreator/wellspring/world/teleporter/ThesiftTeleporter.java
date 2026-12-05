package net.mcreator.wellspring.world.teleporter;

import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.util.Mth;
import net.minecraft.util.BlockUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Holder;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.mcreator.wellspring.init.WellspringModBlocks;

import java.util.Optional;
import java.util.Comparator;
import java.util.Set;

import com.google.common.collect.ImmutableSet;

public class ThesiftTeleporter {
	public static final ResourceKey<PoiType> POI_KEY = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, Identifier.parse("wellspring:thesift_portal"));
	private static final Identifier PORTAL_STRUCTURE_ID = Identifier.parse("wellspring:portal_sift");
	// W portal_sift.nbt [5, 20, 40]: otwor jest w Z=9..30, Y=6..13, srodek grubosci w X=2
	private static final int STRUCT_X = 5;
	private static final int STRUCT_Y = 20;
	private static final int STRUCT_Z = 40;
	private static final int OPEN_Z_START = 9;
	private static final int OPEN_Z_END = 30;
	private static final int OPEN_Y_START = 6;
	private static final int OPEN_Y_END = 13;

	public static PoiType poi = null;

	public static void registerPointOfInterest() {
		Set<BlockState> states = ImmutableSet.copyOf(WellspringModBlocks.THESIFT_PORTAL.getStateDefinition().getPossibleStates());
		poi = PoiTypes.register(BuiltInRegistries.POINT_OF_INTEREST_TYPE, POI_KEY, states, 0, 1);
	}

	private final ServerLevel level;

	public ThesiftTeleporter(ServerLevel level) {
		this.level = level;
	}

	public Optional<BlockPos> findClosestPortalPosition(BlockPos approximateExitPos, boolean toNether, WorldBorder worldBorder) {
		PoiManager poiManager = this.level.getPoiManager();
		int radius = toNether ? 16 : 128;
		poiManager.ensureLoadedAndValid(this.level, approximateExitPos, radius);
		return poiManager.getInSquare(type -> type.is(POI_KEY), approximateExitPos, radius, PoiManager.Occupancy.ANY)
				.map(PoiRecord::getPos)
				.filter(worldBorder::isWithinBounds)
				.filter(pos -> this.level.getBlockState(pos).is(WellspringModBlocks.THESIFT_PORTAL))
				.filter(pos -> this.level.getBlockState(pos).hasProperty(BlockStateProperties.HORIZONTAL_AXIS))
				.min(Comparator.<BlockPos>comparingDouble(p -> p.distSqr(approximateExitPos)).thenComparingInt(Vec3i::getY));
	}

	public Optional<BlockUtil.FoundRectangle> createPortal(BlockPos origin, Direction.Axis portalAxis) {
		WorldBorder worldBorder = this.level.getWorldBorder();
		Optional<StructureTemplate> templateOpt = this.level.getServer().structureTemplateManager.get(PORTAL_STRUCTURE_ID);
		if (templateOpt.isEmpty()) {
			return createFallbackPortal(origin, portalAxis, worldBorder);
		}

		int maxPlaceableY = Math.min(this.level.getMaxY() - STRUCT_Y - 2, this.level.getMinY() + this.level.getLogicalHeight() - STRUCT_Y - 2);
		int minSafeY = Math.max(this.level.getMinY() + 24, 50);
		if (maxPlaceableY < minSafeY) {
			return createFallbackPortal(origin, portalAxis, worldBorder);
		}

		Direction.Axis structureOpeningAxis = portalAxis == Direction.Axis.X ? Direction.Axis.X : Direction.Axis.Z;
		Rotation rotation = structureOpeningAxis == Direction.Axis.X ? Rotation.CLOCKWISE_90 : Rotation.NONE;
		int placedSizeX = structureOpeningAxis == Direction.Axis.X ? STRUCT_Z : STRUCT_X;
		int placedSizeZ = structureOpeningAxis == Direction.Axis.X ? STRUCT_X : STRUCT_Z;

		StructurePlaceSettings settings = new StructurePlaceSettings()
				.setRotation(rotation)
				.setMirror(Mirror.NONE)
				.setIgnoreEntities(false);

		// Szukamy miejsca na powierzchni z brakiem nawisow i minimalna roznica wysokosci
		BlockPos bestSurface = findBestSurfaceSpot(origin.getX(), origin.getZ(), placedSizeX, placedSizeZ, minSafeY, maxPlaceableY, worldBorder);

		// Wylicz dokladny bounding box po rotacji (CLOCKWISE_90 rozciaga sie w ujemne X wzgledem pivota)
		BlockPos farCorner = StructureTemplate.calculateRelativePosition(settings, new BlockPos(STRUCT_X - 1, 0, STRUCT_Z - 1));
		int minDx = Math.min(0, farCorner.getX());
		int maxDx = Math.max(0, farCorner.getX());
		int minDz = Math.min(0, farCorner.getZ());
		int maxDz = Math.max(0, farCorner.getZ());
		BlockPos placeOrigin = bestSurface.offset(-(minDx + maxDx) / 2, 0, -(minDz + maxDz) / 2);

		// Upewnij sie, ze caly obszar struktury miesci sie w world border
		BlockPos pMin = placeOrigin.offset(minDx, 0, minDz);
		BlockPos pMax = placeOrigin.offset(maxDx, STRUCT_Y - 1, maxDz);
		if (!worldBorder.isWithinBounds(pMin) || !worldBorder.isWithinBounds(pMax)) {
			return createFallbackPortal(origin, portalAxis, worldBorder);
		}

		// Zaladuj chunki i utrzymaj bilet portalu na czas budowy struktury
		this.level.getChunkAt(placeOrigin);
		this.level.getChunkAt(pMax);

		StructureTemplate template = templateOpt.get();
		template.placeInWorld(this.level, placeOrigin, placeOrigin, settings, this.level.getRandom(), Block.UPDATE_CLIENTS);
		buildNaturalFoundation(placeOrigin, minDx, maxDx, minDz, maxDz, worldBorder);

		int midX = STRUCT_X / 2; // 2
		BlockState portalState = WellspringModBlocks.THESIFT_PORTAL.defaultBlockState()
				.setValue(NetherPortalBlock.AXIS, structureOpeningAxis);
		Holder<PoiType> poiHolder = this.level.registryAccess().lookupOrThrow(Registries.POINT_OF_INTEREST_TYPE).getOrThrow(POI_KEY);

		for (int z = OPEN_Z_START; z <= OPEN_Z_END; z++) {
			for (int y = OPEN_Y_START; y <= OPEN_Y_END; y++) {
				for (int dx = midX - 1; dx <= midX + 1; dx++) {
					BlockPos rel = StructureTemplate.calculateRelativePosition(settings, new BlockPos(dx, y, z));
					BlockPos p = placeOrigin.offset(rel);
					if (worldBorder.isWithinBounds(p) && dx != midX) {
						BlockState s = this.level.getBlockState(p);
						if (!s.isAir() && !s.is(WellspringModBlocks.THESIFT_PORTAL)) {
							this.level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
						}
					}
				}
				BlockPos portalRel = StructureTemplate.calculateRelativePosition(settings, new BlockPos(midX, y, z));
				BlockPos portalPos = placeOrigin.offset(portalRel);
				if (worldBorder.isWithinBounds(portalPos)) {
					// 18 = UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE (nie zrywaj ramy w trakcie stawiania blokow portalu)
					this.level.setBlock(portalPos, portalState, 18);
					this.level.getPoiManager().add(portalPos, poiHolder);
				}
			}
		}

		BlockPos bottomLeftRel = StructureTemplate.calculateRelativePosition(settings, new BlockPos(midX, OPEN_Y_START, OPEN_Z_START));
		BlockPos bottomLeft = placeOrigin.offset(bottomLeftRel);
		int width = OPEN_Z_END - OPEN_Z_START + 1;
		int height = OPEN_Y_END - OPEN_Y_START + 1;
		return Optional.of(new BlockUtil.FoundRectangle(bottomLeft, width, height));
	}

	/**
	 * Awaryjny portal 4x5 z blokow ramy Siftu, gdy szablon portal_sift nie zmiesci sie w world border.
	 * Gwarantuje, ze powrot Sift -> Overworld (i wejscie blisko granicy) nigdy nie konczy sie brakiem portalu.
	 */
	private Optional<BlockUtil.FoundRectangle> createFallbackPortal(BlockPos origin, Direction.Axis axis, WorldBorder worldBorder) {
		Direction.Axis openingAxis = axis == Direction.Axis.Z ? Direction.Axis.Z : Direction.Axis.X;
		Direction right = openingAxis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
		int y = Mth.clamp(this.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, origin.getX(), origin.getZ()) + 1,
				Math.max(this.level.getMinY() + 8, 50), this.level.getMaxY() - 8);
		BlockPos bottomLeft = worldBorder.clampToBounds(new BlockPos(origin.getX(), y, origin.getZ()).relative(right, -1));
		BlockState frame = WellspringModBlocks.CHISELEDRAMA.defaultBlockState();
		BlockState portal = WellspringModBlocks.THESIFT_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, openingAxis);
		Holder<PoiType> poiHolder = this.level.registryAccess().lookupOrThrow(Registries.POINT_OF_INTEREST_TYPE).getOrThrow(POI_KEY);
		for (int w = -1; w <= 3; w++) {
			for (int h = -1; h <= 4; h++) {
				BlockPos p = bottomLeft.relative(right, w).above(h);
				if (!worldBorder.isWithinBounds(p))
					continue;
				boolean border = w == -1 || w == 3 || h == -1 || h == 4;
				if (border) {
					this.level.setBlock(p, frame, Block.UPDATE_CLIENTS);
				} else {
					this.level.setBlock(p, portal, 18);
					this.level.getPoiManager().add(p, poiHolder);
				}
			}
		}
		return Optional.of(new BlockUtil.FoundRectangle(bottomLeft, 3, 4));
	}

	private BlockPos findBestSurfaceSpot(int startX, int startZ, int sizeX, int sizeZ, int minSafeY, int maxPlaceableY, WorldBorder worldBorder) {
		int[] radii = {0, 8, 16, 24, 32};
		int hx = sizeX / 2;
		int hz = sizeZ / 2;
		int[][] sampleOffsets = {
			{-hx, -hz}, {hx, -hz}, {-hx, hz}, {hx, hz}, {0, 0}
		};

		int bestScore = Integer.MAX_VALUE;
		int fallbackY = Mth.clamp(this.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, startX, startZ) + 1, minSafeY, maxPlaceableY);
		BlockPos bestPos = new BlockPos(startX, fallbackY, startZ);

		for (int r : radii) {
			int[][] offsets = (r == 0) ? new int[][]{{0, 0}} : new int[][]{
				{r, 0}, {-r, 0}, {0, r}, {0, -r},
				{r, r}, {-r, r}, {r, -r}, {-r, -r}
			};

			for (int[] off : offsets) {
				int cx = startX + off[0];
				int cz = startZ + off[1];
				if (!worldBorder.isWithinBounds(new BlockPos(cx, fallbackY, cz))) {
					continue;
				}

				int minH = Integer.MAX_VALUE;
				int maxH = Integer.MIN_VALUE;
				int overhangs = 0;
				int airAbove = 0;

				for (int[] sOff : sampleOffsets) {
					int px = cx + sOff[0];
					int pz = cz + sOff[1];
					int h = Mth.clamp(this.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, px, pz) + 1, minSafeY, maxPlaceableY);
					minH = Math.min(minH, h);
					maxH = Math.max(maxH, h);

					// Sprawdzenie otwartego nieba (portal ma powstawac tylko pod otwartym niebem)
					boolean sky = true;
					for (int y = h + 2; y <= Math.min(this.level.getMaxY() - 1, h + STRUCT_Y + 8); y++) {
						BlockState above = this.level.getBlockState(new BlockPos(px, y, pz));
						if (!above.isAir() && above.isSolid()) {
							overhangs++;
							sky = false;
							break;
						}
					}
					if (sky && this.level.canSeeSky(new BlockPos(px, h, pz))) {
						airAbove++;
					}
				}

				int span = maxH - minH;
				int dist = Math.abs(off[0]) + Math.abs(off[1]);
				int score = overhangs * 10000 + (sampleOffsets.length - airAbove) * 5000 + span * 100 + dist;

				if (score < bestScore) {
					bestScore = score;
					// Podstawa lekko wpuszczona w teren (o 1 blok), bez niszczenia otoczenia
					int anchorY = (overhangs == 0) ? maxH - 1 : Mth.clamp(this.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz) + 1, minSafeY, maxPlaceableY);
					bestPos = new BlockPos(cx, Mth.clamp(anchorY, minSafeY, maxPlaceableY), cz);
				}
			}
		}

		return bestPos;
	}

	private void buildNaturalFoundation(BlockPos placeOrigin, int minDx, int maxDx, int minDz, int maxDz, WorldBorder worldBorder) {
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int dx = minDx; dx <= maxDx; dx++) {
			for (int dz = minDz; dz <= maxDz; dz++) {
				BlockPos basePos = placeOrigin.offset(dx, 0, dz);
				BlockState baseState = this.level.getBlockState(basePos);
				if (baseState.is(WellspringModBlocks.CZERWONYSCULK)
						|| baseState.is(WellspringModBlocks.CLEARSCULK)
						|| baseState.is(WellspringModBlocks.ZDROWYSCULK)
						|| baseState.is(WellspringModBlocks.CHISELEDRAMA)) {
					int supportDepth = 0;
					cursor.set(basePos.below());
					while (cursor.getY() > this.level.getMinY() + 8 && supportDepth < 28 && worldBorder.isWithinBounds(cursor)) {
						BlockState below = this.level.getBlockState(cursor);
						if (!below.isAir() && below.getFluidState().isEmpty()) {
							break;
						}
						BlockState fillBlock = ((dx + dz + supportDepth) % 3 == 0)
								? WellspringModBlocks.CLEARSCULK.defaultBlockState()
								: WellspringModBlocks.CZERWONYSCULK.defaultBlockState();
						this.level.setBlock(cursor, fillBlock, Block.UPDATE_CLIENTS);
						cursor.move(Direction.DOWN);
						supportDepth++;
					}
				}
			}
		}
	}
}
