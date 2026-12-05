package net.mcreator.wellspring.block;

import net.mcreator.wellspring.init.WellspringModBlocks;
import net.mcreator.wellspring.portal.ThesiftPortalBlockEntity;
import net.mcreator.wellspring.world.teleporter.ThesiftPortalShape;
import net.mcreator.wellspring.world.teleporter.ThesiftTeleporter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class ThesiftPortalBlock extends NetherPortalBlock implements EntityBlock {
	public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
	protected static final VoxelShape X_AXIS_AABB = Block.box(0.0D, 0.0D, 6.0D, 16.0D, 16.0D, 10.0D);
	protected static final VoxelShape Z_AXIS_AABB = Block.box(6.0D, 0.0D, 0.0D, 10.0D, 16.0D, 16.0D);

	public ThesiftPortalBlock(BlockBehaviour.Properties properties) {
		super(properties.noCollision().randomTicks().pushReaction(PushReaction.IMMOVEABLE).strength(-1.0F).sound(SoundType.GLASS).lightLevel(s -> 15).noLootTable());
		this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.X));
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return state.getValue(AXIS) == Direction.Axis.Z ? Z_AXIS_AABB : X_AXIS_AABB;
	}

	public static void portalSpawn(Level world, BlockPos pos) {
		Optional<ThesiftPortalShape> optional = ThesiftPortalShape.findEmptyPortalShape(world, pos, Direction.Axis.X);
		if (optional.isPresent()) {
			optional.get().createPortalBlocks();
		}
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
		Direction.Axis axis = direction.getAxis();
		Direction.Axis portalAxis = state.getValue(AXIS);
		boolean flag = portalAxis != axis && axis.isHorizontal();
		return !flag && !neighborState.is(this) && (world instanceof net.minecraft.world.level.LevelAccessor la && !(new ThesiftPortalShape(la, pos, portalAxis)).isComplete())
				? Blocks.AIR.defaultBlockState()
				: super.updateShape(state, world, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
	}

	@Override
	public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
		if (random.nextInt(100) == 0) {
			world.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
					SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS, 0.5F, random.nextFloat() * 0.4F + 0.8F, false);
		}
		for (int i = 0; i < 4; ++i) {
			double d0 = pos.getX() + random.nextDouble();
			double d1 = pos.getY() + random.nextDouble();
			double d2 = pos.getZ() + random.nextDouble();
			double d3 = (random.nextFloat() - 0.5D) * 0.5D;
			double d4 = (random.nextFloat() - 0.5D) * 0.5D;
			double d5 = (random.nextFloat() - 0.5D) * 0.5D;
			int j = random.nextInt(2) * 2 - 1;
			if (!world.getBlockState(pos.west()).is(this) && !world.getBlockState(pos.east()).is(this)) {
				d0 = pos.getX() + 0.5D + 0.25D * j;
				d3 = random.nextFloat() * 2.0F * j;
			} else {
				d2 = pos.getZ() + 0.5D + 0.25D * j;
				d5 = random.nextFloat() * 2.0F * j;
			}
			world.addParticle(ParticleTypes.END_ROD, d0, d1, d2, d3, d4, d5);
		}
	}

	@Override
	public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		return ItemStack.EMPTY;
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rot) {
		return switch (rot) {
			case COUNTERCLOCKWISE_90, CLOCKWISE_90 -> switch (state.getValue(AXIS)) {
				case Z -> state.setValue(AXIS, Direction.Axis.X);
				case X -> state.setValue(AXIS, Direction.Axis.Z);
				default -> state;
			};
			default -> state;
		};
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AXIS);
	}

	@Override
	@Nullable
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new ThesiftPortalBlockEntity(pos, state);
	}

	@Override
	protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
		if (entity.canUsePortal(false)) {
			entity.setAsInsidePortal(this, pos);
		}
	}

	@Override
	public int getPortalTransitionTime(ServerLevel level, Entity entity) {
		return entity instanceof Player player ? (player.getAbilities().invulnerable ? 1 : 80) : 0;
	}

	@Override
	@Nullable
	public TeleportTransition getPortalDestination(ServerLevel serverLevel, Entity entity, BlockPos pos) {
		ResourceKey<Level> targetDim = serverLevel.dimension() == ResourceKey.create(Registries.DIMENSION, Identifier.parse("wellspring:thesift"))
				? Level.OVERWORLD
				: ResourceKey.create(Registries.DIMENSION, Identifier.parse("wellspring:thesift"));

		ServerLevel destinationLevel = serverLevel.getServer().getLevel(targetDim);
		if (destinationLevel == null) {
			return null;
		}
		WorldBorder worldborder = destinationLevel.getWorldBorder();
		double scale = DimensionType.getTeleportationScale(serverLevel.dimensionType(), destinationLevel.dimensionType());
		BlockPos exitPos = worldborder.clampToBounds(entity.getX() * scale, entity.getY(), entity.getZ() * scale);
		return this.getExitPortal(destinationLevel, entity, pos, exitPos, worldborder);
	}

	@Nullable
	private TeleportTransition getExitPortal(ServerLevel destinationLevel, Entity entity, BlockPos enterPos, BlockPos exitPos, WorldBorder worldBorder) {
		ThesiftTeleporter teleporter = getTeleporter(destinationLevel);
		Optional<BlockPos> optional = teleporter.findClosestPortalPosition(exitPos, worldBorder);
		net.minecraft.util.BlockUtil.FoundRectangle foundRectangle;
		TeleportTransition.PostTeleportTransition postTransition;

		if (optional.isPresent()) {
			BlockPos blockpos = optional.get();
			BlockState blockstate = destinationLevel.getBlockState(blockpos);
			foundRectangle = net.minecraft.util.BlockUtil.getLargestRectangleAround(
					blockpos,
					blockstate.getValue(BlockStateProperties.HORIZONTAL_AXIS),
					21,
					Direction.Axis.Y,
					21,
					p -> destinationLevel.getBlockState(p) == blockstate
			);
			postTransition = TeleportTransition.PLAY_PORTAL_SOUND.then(e -> e.placePortalTicket(blockpos));
		} else {
			Direction.Axis axis = entity.level().getBlockState(enterPos).getOptionalValue(AXIS).orElse(Direction.Axis.X);
			Optional<net.minecraft.util.BlockUtil.FoundRectangle> created = teleporter.createPortal(exitPos, axis);
			if (created.isEmpty()) {
				return null;
			}
			foundRectangle = created.get();
			postTransition = TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET);
		}

		return getDimensionTransitionFromExit(entity, enterPos, foundRectangle, destinationLevel, postTransition);
	}

	private static TeleportTransition getDimensionTransitionFromExit(Entity entity, BlockPos enterPos, net.minecraft.util.BlockUtil.FoundRectangle rectangle, ServerLevel destinationLevel, TeleportTransition.PostTeleportTransition postTransition) {
		BlockState blockstate = entity.level().getBlockState(enterPos);
		Direction.Axis axis;
		Vec3 vec3;

		if (blockstate.hasProperty(BlockStateProperties.HORIZONTAL_AXIS)) {
			axis = blockstate.getValue(BlockStateProperties.HORIZONTAL_AXIS);
			net.minecraft.util.BlockUtil.FoundRectangle rect = net.minecraft.util.BlockUtil.getLargestRectangleAround(
					enterPos, axis, 21, Direction.Axis.Y, 21, p -> entity.level().getBlockState(p) == blockstate
			);
			vec3 = entity.getRelativePortalPosition(axis, rect);
		} else {
			axis = Direction.Axis.X;
			vec3 = new Vec3(0.5, 0.0, 0.0);
		}

		return createDimensionTransition(destinationLevel, rectangle, axis, vec3, entity, postTransition);
	}

	private static TeleportTransition createDimensionTransition(ServerLevel destinationLevel, net.minecraft.util.BlockUtil.FoundRectangle rectangle, Direction.Axis axis, Vec3 relativePos, Entity entity, TeleportTransition.PostTeleportTransition postTransition) {
		BlockPos corner = rectangle.minCorner;
		BlockState blockstate = destinationLevel.getBlockState(corner);
		Direction.Axis targetAxis = blockstate.getOptionalValue(BlockStateProperties.HORIZONTAL_AXIS).orElse(Direction.Axis.X);
		double width = rectangle.axis1Size;
		double height = rectangle.axis2Size;
		EntityDimensions dims = entity.getDimensions(entity.getPose());
		int rotationDelta = axis == targetAxis ? 0 : 90;
		double d2 = dims.width() / 2.0 + (width - dims.width()) * relativePos.x();
		double d3 = (height - dims.height()) * relativePos.y();
		double d4 = 0.5 + relativePos.z();
		boolean isX = targetAxis == Direction.Axis.X;
		Vec3 targetVec = new Vec3(
				corner.getX() + (isX ? d2 : d4),
				corner.getY() + d3,
				corner.getZ() + (isX ? d4 : d2)
		);
		Vec3 safePos = PortalShape.findCollisionFreePosition(targetVec, destinationLevel, entity, dims);
		return new TeleportTransition(destinationLevel, safePos, Vec3.ZERO, rotationDelta, 0.0F, Relative.union(Relative.DELTA, Relative.ROTATION), postTransition);
	}

	private ThesiftTeleporter getTeleporter(ServerLevel level) {
		return new ThesiftTeleporter(level);
	}
}