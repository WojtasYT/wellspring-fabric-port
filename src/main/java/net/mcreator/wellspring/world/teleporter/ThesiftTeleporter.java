package net.mcreator.wellspring.world.teleporter;

import net.mcreator.wellspring.block.ThesiftPortalBlock;
import net.mcreator.wellspring.init.WellspringModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.BlockUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Comparator;
import java.util.Optional;

public class ThesiftTeleporter {
	protected final ServerLevel level;

	public ThesiftTeleporter(ServerLevel level) {
		this.level = level;
	}

	public Optional<BlockPos> findClosestPortalPosition(BlockPos centerPos, WorldBorder worldBorder) {
		PoiManager poimanager = this.level.getPoiManager();
		int searchRadius = 128;
		poimanager.ensureLoadedAndValid(this.level, centerPos, searchRadius);
		return poimanager.getInSquare(type -> type.is(PoiTypes.NETHER_PORTAL), centerPos, searchRadius, PoiManager.Occupancy.ANY)
				.map(PoiRecord::getPos)
				.filter(worldBorder::isWithinBounds)
				.filter(pos -> this.level.getBlockState(pos).is(WellspringModBlocks.THESIFT_PORTAL))
				.min(Comparator.<BlockPos>comparingDouble(pos -> pos.distSqr(centerPos)).thenComparingInt(BlockPos::getY));
	}

	public Optional<BlockUtil.FoundRectangle> createPortal(BlockPos targetPos, Direction.Axis axis) {
		Direction direction = Direction.get(Direction.AxisDirection.POSITIVE, axis);
		double bestDist = -1.0;
		BlockPos bestPos = null;
		double fallbackDist = -1.0;
		BlockPos fallbackPos = null;
		WorldBorder worldborder = this.level.getWorldBorder();
		int maxY = Math.min(this.level.getMaxY(), this.level.getMinY() + this.level.getLogicalHeight() - 1);
		BlockPos.MutableBlockPos mutable = targetPos.mutable();

		for (BlockPos.MutableBlockPos scanPos : BlockPos.spiralAround(targetPos, 16, Direction.EAST, Direction.SOUTH)) {
			int surfaceY = Math.min(maxY, this.level.getHeight(Heightmap.Types.MOTION_BLOCKING, scanPos.getX(), scanPos.getZ()));
			if (worldborder.isWithinBounds(scanPos) && worldborder.isWithinBounds(scanPos.move(direction, 1))) {
				scanPos.move(direction.getOpposite(), 1);
				for (int y = surfaceY; y >= this.level.getMinY(); y--) {
					scanPos.setY(y);
					if (this.canPortalReplaceBlock(scanPos)) {
						int topY = y;
						while (y > this.level.getMinY() && this.canPortalReplaceBlock(scanPos.move(Direction.DOWN))) {
							y--;
						}
						if (y + 4 <= maxY) {
							int height = topY - y;
							if (height <= 0 || height >= 3) {
								scanPos.setY(y);
								if (this.canHostFrame(scanPos, mutable, direction, 0)) {
									double dist = targetPos.distSqr(scanPos);
									if (this.canHostFrame(scanPos, mutable, direction, -1) && this.canHostFrame(scanPos, mutable, direction, 1) && (bestDist == -1.0 || bestDist > dist)) {
										bestDist = dist;
										bestPos = scanPos.immutable();
									}
									if (bestDist == -1.0 && (fallbackDist == -1.0 || fallbackDist > dist)) {
										fallbackDist = dist;
										fallbackPos = scanPos.immutable();
									}
								}
							}
						}
					}
				}
			}
		}

		if (bestDist == -1.0 && fallbackDist != -1.0) {
			bestPos = fallbackPos;
			bestDist = fallbackDist;
		}

		if (bestDist == -1.0) {
			int minAllowedY = Math.max(this.level.getMinY() - -1, 70);
			int maxAllowedY = maxY - 9;
			if (maxAllowedY < minAllowedY) {
				return Optional.empty();
			}
			bestPos = new BlockPos(targetPos.getX() - direction.getStepX() * 1, Mth.clamp(targetPos.getY(), minAllowedY, maxAllowedY), targetPos.getZ() - direction.getStepZ() * 1).immutable();
			bestPos = worldborder.clampToBounds(bestPos);
			Direction crossDir = direction.getClockWise();
			for (int k = -1; k < 2; k++) {
				for (int l = 0; l < 2; l++) {
					for (int m = -1; m < 3; m++) {
						BlockState fillState = m < 0 ? Blocks.REINFORCED_DEEPSLATE.defaultBlockState() : Blocks.AIR.defaultBlockState();
						mutable.setWithOffset(bestPos, l * direction.getStepX() + k * crossDir.getStepX(), m, l * direction.getStepZ() + k * crossDir.getStepZ());
						this.level.setBlockAndUpdate(mutable, fillState);
					}
				}
			}
		}

		for (int x = -1; x < 3; x++) {
			for (int y = -1; y < 4; y++) {
				if (x == -1 || x == 2 || y == -1 || y == 3) {
					mutable.setWithOffset(bestPos, x * direction.getStepX(), y, x * direction.getStepZ());
					this.level.setBlock(mutable, Blocks.REINFORCED_DEEPSLATE.defaultBlockState(), 3);
				}
			}
		}

		BlockState portalState = WellspringModBlocks.THESIFT_PORTAL.defaultBlockState().setValue(ThesiftPortalBlock.AXIS, axis);
		for (int x = 0; x < 2; x++) {
			for (int y = 0; y < 3; y++) {
				mutable.setWithOffset(bestPos, x * direction.getStepX(), y, x * direction.getStepZ());
				this.level.setBlock(mutable, portalState, 18);
			}
		}

		return Optional.of(new BlockUtil.FoundRectangle(bestPos.immutable(), 2, 3));
	}

	private boolean canPortalReplaceBlock(BlockPos.MutableBlockPos pos) {
		BlockState state = this.level.getBlockState(pos);
		return state.canBeReplaced() && state.getFluidState().isEmpty();
	}

	private boolean canHostFrame(BlockPos pos, BlockPos.MutableBlockPos mutable, Direction dir, int offset) {
		Direction cross = dir.getClockWise();
		for (int x = -1; x < 3; x++) {
			for (int y = -1; y < 4; y++) {
				mutable.setWithOffset(pos, dir.getStepX() * x + cross.getStepX() * offset, y, dir.getStepZ() * x + cross.getStepZ() * offset);
				if (y < 0 && !this.level.getBlockState(mutable).isSolid()) {
					return false;
				}
				if (y >= 0 && !this.canPortalReplaceBlock(mutable)) {
					return false;
				}
			}
		}
		return true;
	}
}