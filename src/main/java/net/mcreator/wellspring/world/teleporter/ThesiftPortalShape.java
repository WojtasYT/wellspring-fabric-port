package net.mcreator.wellspring.world.teleporter;

import net.mcreator.wellspring.block.ThesiftPortalBlock;
import net.mcreator.wellspring.init.WellspringModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.BlockUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Predicate;

public class ThesiftPortalShape {
	private static final int MIN_WIDTH = 2;
	public static final int MAX_WIDTH = 21;
	private static final int MIN_HEIGHT = 3;
	public static final int MAX_HEIGHT = 21;
	private static final BlockBehaviour.StatePredicate FRAME = (state, level, pos) -> state.getBlock() == Blocks.REINFORCED_DEEPSLATE;
	private final LevelAccessor level;
	private final Direction.Axis axis;
	private final Direction rightDir;
	private int numPortalBlocks;
	@Nullable
	private BlockPos bottomLeft;
	private int height;
	private final int width;

	public static Optional<ThesiftPortalShape> findEmptyPortalShape(LevelAccessor level, BlockPos pos, Direction.Axis axis) {
		return findPortalShape(level, pos, shape -> shape.isValid() && shape.numPortalBlocks == 0, axis);
	}

	public static Optional<ThesiftPortalShape> findPortalShape(LevelAccessor level, BlockPos pos, Predicate<ThesiftPortalShape> predicate, Direction.Axis axis) {
		Optional<ThesiftPortalShape> optional = Optional.of(new ThesiftPortalShape(level, pos, axis)).filter(predicate);
		if (optional.isPresent()) {
			return optional;
		} else {
			Direction.Axis otherAxis = axis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
			return Optional.of(new ThesiftPortalShape(level, pos, otherAxis)).filter(predicate);
		}
	}

	public ThesiftPortalShape(LevelAccessor level, BlockPos pos, Direction.Axis axis) {
		this.level = level;
		this.axis = axis;
		this.rightDir = axis == Direction.Axis.X ? Direction.WEST : Direction.SOUTH;
		this.bottomLeft = this.calculateBottomLeft(pos);
		if (this.bottomLeft == null) {
			this.bottomLeft = pos;
			this.width = 1;
			this.height = 1;
		} else {
			this.width = this.calculateWidth();
			if (this.width > 0) {
				this.height = this.calculateHeight();
			}
		}
	}

	@Nullable
	private BlockPos calculateBottomLeft(BlockPos pos) {
		int minY = Math.max(this.level.getMinY(), pos.getY() - MAX_HEIGHT);
		while (pos.getY() > minY && isEmpty(this.level.getBlockState(pos.below()))) {
			pos = pos.below();
		}
		Direction leftDir = this.rightDir.getOpposite();
		int dist = this.getDistanceUntilEdgeAboveFrame(pos, leftDir) - 1;
		return dist < 0 ? null : pos.relative(leftDir, dist);
	}

	private int calculateWidth() {
		int dist = this.getDistanceUntilEdgeAboveFrame(this.bottomLeft, this.rightDir);
		return dist >= MIN_WIDTH && dist <= MAX_WIDTH ? dist : 0;
	}

	private int getDistanceUntilEdgeAboveFrame(BlockPos pos, Direction dir) {
		BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
		for (int i = 0; i <= MAX_WIDTH; ++i) {
			mutable.set(pos).move(dir, i);
			BlockState state = this.level.getBlockState(mutable);
			if (!isEmpty(state)) {
				if (FRAME.test(state, this.level, mutable)) {
					return i;
				}
				break;
			}
			BlockState below = this.level.getBlockState(mutable.move(Direction.DOWN));
			if (!FRAME.test(below, this.level, mutable)) {
				break;
			}
		}
		return 0;
	}

	private int calculateHeight() {
		BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
		int h = this.getDistanceUntilTop(mutable);
		return h >= MIN_HEIGHT && h <= MAX_HEIGHT && this.hasTopFrame(mutable, h) ? h : 0;
	}

	private boolean hasTopFrame(BlockPos.MutableBlockPos mutable, int h) {
		for (int i = 0; i < this.width; ++i) {
			BlockPos.MutableBlockPos pos = mutable.set(this.bottomLeft).move(Direction.UP, h).move(this.rightDir, i);
			if (!FRAME.test(this.level.getBlockState(pos), this.level, pos)) {
				return false;
			}
		}
		return true;
	}

	private int getDistanceUntilTop(BlockPos.MutableBlockPos mutable) {
		for (int y = 0; y < MAX_HEIGHT; ++y) {
			mutable.set(this.bottomLeft).move(Direction.UP, y).move(this.rightDir, -1);
			if (!FRAME.test(this.level.getBlockState(mutable), this.level, mutable)) {
				return y;
			}
			mutable.set(this.bottomLeft).move(Direction.UP, y).move(this.rightDir, this.width);
			if (!FRAME.test(this.level.getBlockState(mutable), this.level, mutable)) {
				return y;
			}
			for (int x = 0; x < this.width; ++x) {
				mutable.set(this.bottomLeft).move(Direction.UP, y).move(this.rightDir, x);
				BlockState state = this.level.getBlockState(mutable);
				if (!isEmpty(state)) {
					return y;
				}
				if (state.getBlock() == WellspringModBlocks.THESIFT_PORTAL) {
					++this.numPortalBlocks;
				}
			}
		}
		return MAX_HEIGHT;
	}

	private static boolean isEmpty(BlockState state) {
		return state.isAir() || state.is(BlockTags.FIRE) || state.getBlock() == WellspringModBlocks.THESIFT_PORTAL;
	}

	public boolean isValid() {
		return this.bottomLeft != null && this.width >= MIN_WIDTH && this.width <= MAX_WIDTH && this.height >= MIN_HEIGHT && this.height <= MAX_HEIGHT;
	}

	public void createPortalBlocks() {
		BlockState state = WellspringModBlocks.THESIFT_PORTAL.defaultBlockState().setValue(ThesiftPortalBlock.AXIS, this.axis);
		BlockPos.betweenClosed(this.bottomLeft, this.bottomLeft.relative(Direction.UP, this.height - 1).relative(this.rightDir, this.width - 1))
				.forEach(p -> this.level.setBlock(p, state, 18));
	}

	public boolean isComplete() {
		return this.isValid() && this.numPortalBlocks == this.width * this.height;
	}

	public static Vec3 getRelativePosition(BlockUtil.FoundRectangle rectangle, Direction.Axis axis, Vec3 pos, EntityDimensions dims) {
		double d0 = (double) rectangle.axis1Size - (double) dims.width();
		double d1 = (double) rectangle.axis2Size - (double) dims.height();
		BlockPos corner = rectangle.minCorner;
		double d2;
		if (d0 > 0.0D) {
			double d3 = (double) corner.get(axis) + (double) dims.width() / 2.0D;
			d2 = Mth.clamp(Mth.inverseLerp(pos.get(axis) - d3, 0.0D, d0), 0.0D, 1.0D);
		} else {
			d2 = 0.5D;
		}
		double d5;
		if (d1 > 0.0D) {
			Direction.Axis yAxis = Direction.Axis.Y;
			d5 = Mth.clamp(Mth.inverseLerp(pos.get(yAxis) - (double) corner.get(yAxis), 0.0D, d1), 0.0D, 1.0D);
		} else {
			d5 = 0.0D;
		}
		Direction.Axis crossAxis = axis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
		double d4 = pos.get(crossAxis) - ((double) corner.get(crossAxis) + 0.5D);
		return new Vec3(d2, d5, d4);
	}

	public static Vec3 findCollisionFreePosition(Vec3 pos, ServerLevel level, Entity entity, EntityDimensions dims) {
		if (!(dims.width() > 4.0F) && !(dims.height() > 4.0F)) {
			double halfH = (double) dims.height() / 2.0D;
			Vec3 center = pos.add(0.0D, halfH, 0.0D);
			VoxelShape shape = Shapes.create(AABB.ofSize(center, (double) dims.width(), 0.0D, (double) dims.width()).expandTowards(0.0D, 1.0D, 0.0D).inflate(1.0E-6D));
			Optional<Vec3> free = level.findFreePosition(entity, shape, center, (double) dims.width(), (double) dims.height(), (double) dims.width());
			Optional<Vec3> adjusted = free.map(v -> v.subtract(0.0D, halfH, 0.0D));
			return adjusted.orElse(pos);
		} else {
			return pos;
		}
	}
}