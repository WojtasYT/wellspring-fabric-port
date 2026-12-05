package net.mcreator.wellspring.world.teleporter;

import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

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
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.util.Mth;
import net.minecraft.util.BlockUtil;
import net.minecraft.server.level.ServerLevel;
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

import com.google.common.collect.ImmutableSet;

@EventBusSubscriber
public class ThesiftTeleporter {
	private static final Identifier PORTAL_STRUCTURE_ID = Identifier.parse("wellspring:portal_sift");
	// W portal_sift.nbt [5, 20, 40]: otwor jest w Z=9..30, Y=6..13, srodek grubosci w X=2
	private static final int STRUCT_X = 5;
	private static final int STRUCT_Y = 20;
	private static final int STRUCT_Z = 40;
	private static final int OPEN_Z_START = 9;
	private static final int OPEN_Z_END = 30;
	private static final int OPEN_Y_START = 6;
	private static final int OPEN_Y_END = 13;

	public static Holder<PoiType> poi = null;

	@SubscribeEvent
	public static void registerPointOfInterest(RegisterEvent event) {
		event.register(Registries.POINT_OF_INTEREST_TYPE, registerHelper -> {
			PoiType poiType = new PoiType(ImmutableSet.copyOf(WellspringModBlocks.THESIFT_PORTAL.get().getStateDefinition().getPossibleStates()), 0, 1);
			registerHelper.register(Identifier.parse("wellspring:thesift_portal"), poiType);
			poi = BuiltInRegistries.POINT_OF_INTEREST_TYPE.wrapAsHolder(poiType);
		});
	}

	private final ServerLevel level;

	public ThesiftTeleporter(ServerLevel level) {
		this.level = level;
	}

	public Optional<BlockPos> findClosestPortalPosition(BlockPos approximateExitPos, boolean toNether, WorldBorder worldBorder) {
		PoiManager poiManager = this.level.getPoiManager();
		int radius = toNether ? 16 : 128;
		poiManager.ensureLoadedAndValid(this.level, approximateExitPos, radius);
		return poiManager.getInSquare(type -> type.is(poi.unwrapKey().get()), approximateExitPos, radius, PoiManager.Occupancy.ANY)
				.map(PoiRecord::getPos)
				.filter(worldBorder::isWithinBounds)
				.filter(pos -> this.level.getBlockState(pos).hasProperty(BlockStateProperties.HORIZONTAL_AXIS))
				.min(Comparator.<BlockPos>comparingDouble(p -> p.distSqr(approximateExitPos)).thenComparingInt(Vec3i::getY));
	}

	public Optional<BlockUtil.FoundRectangle> createPortal(BlockPos origin, Direction.Axis portalAxis) {
		WorldBorder worldBorder = this.level.getWorldBorder();
		int maxPlaceableY = Math.min(this.level.getMaxY() - STRUCT_Y - 2, this.level.getMinY() + this.level.getLogicalHeight() - STRUCT_Y - 2);
		int minSafeY = Math.max(this.level.getMinY() + 24, 50);

		Direction.Axis structureOpeningAxis = portalAxis == Direction.Axis.X ? Direction.Axis.X : Direction.Axis.Z;
		Rotation rotation = structureOpeningAxis == Direction.Axis.X ? Rotation.CLOCKWISE_90 : Rotation.NONE;
		int placedSizeX = structureOpeningAxis == Direction.Axis.X ? STRUCT_Z : STRUCT_X;
		int placedSizeZ = structureOpeningAxis == Direction.Axis.X ? STRUCT_X : STRUCT_Z;

		// Szukamy miejsca na powierzchni z brakiem nawisow i minimalna roznica wysokosci
		BlockPos bestSurface = findBestSurfaceSpot(origin.getX(), origin.getZ(), placedSizeX, placedSizeZ, minSafeY, maxPlaceableY, worldBorder);
		BlockPos placeOrigin = worldBorder.clampToBounds(bestSurface.offset(-STRUCT_X / 2, 0, -STRUCT_Z / 2));

		Optional<StructureTemplate> templateOpt = this.level.getStructureManager().get(PORTAL_STRUCTURE_ID);
		if (templateOpt.isEmpty()) {
			return Optional.empty();
		}

		StructureTemplate template = templateOpt.get();
		StructurePlaceSettings settings = new StructurePlaceSettings()
				.setRotation(rotation)
				.setMirror(Mirror.NONE)
				.setIgnoreEntities(false);

		template.placeInWorld(this.level, placeOrigin, placeOrigin, settings, this.level.getRandom(), 2);
		buildNaturalFoundation(placeOrigin, placedSizeX, placedSizeZ, worldBorder);

		int midX = STRUCT_X / 2; // 2
		BlockState portalState = WellspringModBlocks.THESIFT_PORTAL.get().defaultBlockState()
				.setValue(NetherPortalBlock.AXIS, structureOpeningAxis);

		for (int z = OPEN_Z_START; z <= OPEN_Z_END; z++) {
			for (int y = OPEN_Y_START; y <= OPEN_Y_END; y++) {
				for (int dx = midX - 1; dx <= midX + 1; dx++) {
					BlockPos rel = StructureTemplate.calculateRelativePosition(settings, new BlockPos(dx, y, z));
					BlockPos p = placeOrigin.offset(rel);
					if (worldBorder.isWithinBounds(p) && dx != midX) {
						BlockState s = this.level.getBlockState(p);
						if (!s.isAir() && !s.is(WellspringModBlocks.THESIFT_PORTAL.get())) {
							this.level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
						}
					}
				}
				BlockPos portalRel = StructureTemplate.calculateRelativePosition(settings, new BlockPos(midX, y, z));
				BlockPos portalPos = placeOrigin.offset(portalRel);
				if (worldBorder.isWithinBounds(portalPos)) {
					this.level.setBlock(portalPos, portalState, 2);
					this.level.getPoiManager().add(portalPos, poi);
				}
			}
		}

		BlockPos bottomLeftRel = StructureTemplate.calculateRelativePosition(settings, new BlockPos(midX, OPEN_Y_START, OPEN_Z_START));
		BlockPos bottomLeft = placeOrigin.offset(bottomLeftRel);
		int width = OPEN_Z_END - OPEN_Z_START + 1;
		int height = OPEN_Y_END - OPEN_Y_START + 1;
		return Optional.of(new BlockUtil.FoundRectangle(bottomLeft, width, height));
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

				for (int[] sOff : sampleOffsets) {
					int px = cx + sOff[0];
					int pz = cz + sOff[1];
					int h = Mth.clamp(this.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, px, pz) + 1, minSafeY, maxPlaceableY);
					minH = Math.min(minH, h);
					maxH = Math.max(maxH, h);

					// Sprawdzenie nawisu nad konstrukcja (bez wypychania portalu w kosmos)
					int roofCheckY = Math.min(maxPlaceableY + STRUCT_Y, h + STRUCT_Y);
					BlockState above = this.level.getBlockState(new BlockPos(px, roofCheckY, pz));
					if (!above.isAir() && above.blocksMotion()) {
						overhangs++;
					}
				}

				int span = maxH - minH;
				int dist = Math.abs(off[0]) + Math.abs(off[1]);
				int score = overhangs * 10000 + span * 100 + dist;

				if (score < bestScore) {
					bestScore = score;
					int anchorY = (overhangs == 0) ? maxH : Mth.clamp(this.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz) + 1, minSafeY, maxPlaceableY);
					bestPos = new BlockPos(cx, anchorY, cz);
				}
			}
		}

		return bestPos;
	}

	private void buildNaturalFoundation(BlockPos placeOrigin, int sizeX, int sizeZ, WorldBorder worldBorder) {
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int dx = 0; dx < sizeX; dx++) {
			for (int dz = 0; dz < sizeZ; dz++) {
				BlockPos basePos = placeOrigin.offset(dx, 0, dz);
				BlockState baseState = this.level.getBlockState(basePos);
				if (baseState.is(WellspringModBlocks.CZERWONYSCULK.get())
						|| baseState.is(WellspringModBlocks.CLEARSCULK.get())
						|| baseState.is(WellspringModBlocks.ZDROWYSCULK.get())) {
					int supportDepth = 0;
					cursor.set(basePos.below());
					while (cursor.getY() > this.level.getMinY() + 8 && supportDepth < 28 && worldBorder.isWithinBounds(cursor)) {
						BlockState below = this.level.getBlockState(cursor);
						if (!below.isAir() && below.getFluidState().isEmpty()) {
							break;
						}
						BlockState fillBlock = ((dx + dz + supportDepth) % 3 == 0)
								? WellspringModBlocks.CLEARSCULK.get().defaultBlockState()
								: WellspringModBlocks.CZERWONYSCULK.get().defaultBlockState();
						this.level.setBlock(cursor, fillBlock, 2);
						cursor.move(Direction.DOWN);
						supportDepth++;
					}
				}
			}
		}
	}
}