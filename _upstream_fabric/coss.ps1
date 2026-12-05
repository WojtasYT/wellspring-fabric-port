# ==============================================================================
# WELLSPRING - KOMPLETNY SKRYPT PORTUJACY DO FABRIC 26.3 + GECKOLIB
# ==============================================================================
$ErrorActionPreference = "Stop"

if (-not (Test-Path "src\main\java\net\mcreator\wellspring")) {
    Write-Error "Uruchom ten skrypt w glownym katalogu workspace'u Fabric (tam gdzie jest folder 'src' i 'build.gradle')!"
    exit 1
}

$utf8NoBom = New-Object System.Text.UTF8Encoding $false

function Write-JavaFile {
    param(
        [string]$RelativePath,
        [string]$Content
    )
    $fullPath = Join-Path (Get-Location) $RelativePath
    $dir = Split-Path $fullPath -Parent
    if (-not (Test-Path $dir)) {
        New-Item -ItemType Directory -Path $dir -Force | Out-Null
    }
    [System.IO.File]::WriteAllText($fullPath, $Content.TrimStart("`r", "`n"), $utf8NoBom)
    Write-Host "[OK] Zapisano: $RelativePath" -ForegroundColor Green
}

Write-Host "=== 1. KONFIGURACJA BUILD.GRADLE I FABRIC.MOD.JSON (GECKOLIB) ===" -ForegroundColor Cyan

$geckolibVersion = "5.5.0"

if (Test-Path "build.gradle") {
    $buildGradle = Get-Content "build.gradle" -Raw
    if ($buildGradle -notmatch "dl\.cloudsmith\.io/public/geckolib3/geckolib/maven") {
        $buildGradle = $buildGradle -replace "(repositories\s*\{)", "`$1`r`n    maven { url = 'https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/' }"
    }
    if ($buildGradle -notmatch "geckolib-fabric") {
        $buildGradle = $buildGradle -replace "(dependencies\s*\{)", "`$1`r`n    modImplementation `"software.bernie.geckolib:geckolib-fabric-26.3:${geckolibVersion}`""
    }
    [System.IO.File]::WriteAllText((Join-Path (Get-Location) "build.gradle"), $buildGradle, $utf8NoBom)
    Write-Host "[OK] Zaktualizowano build.gradle o GeckoLib ($geckolibVersion)" -ForegroundColor Green
}

$fabricModJsonPath = "src\main\resources\fabric.mod.json"
if (Test-Path $fabricModJsonPath) {
    $fmj = Get-Content $fabricModJsonPath -Raw
    if ($fmj -notmatch '"geckolib"') {
        $fmj = $fmj -replace '("fabric-api"\s*:\s*"[^"]+")', "`$1,`r`n    `"geckolib`": `"*`""
        [System.IO.File]::WriteAllText((Join-Path (Get-Location) $fabricModJsonPath), $fmj, $utf8NoBom)
        Write-Host "[OK] Zaktualizowano fabric.mod.json o zaleznosc geckolib" -ForegroundColor Green
    }
}

Write-Host "`n=== 2. PRZEPISYWANIE KLAS REJESTRACJI (INIT) ===" -ForegroundColor Cyan

# --- WellspringModParticleTypes.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\init\WellspringModParticleTypes.java" @'
package net.mcreator.wellspring.init;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.mcreator.wellspring.WellspringMod;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class WellspringModParticleTypes {
	public static SimpleParticleType SIFT_MOTE;

	public static void load() {
		SIFT_MOTE = Registry.register(
				BuiltInRegistries.PARTICLE_TYPE,
				Identifier.fromNamespaceAndPath(WellspringMod.MODID, "sift_mote"),
				FabricParticleTypes.simple(true)
		);
	}
}
'@

# --- WellspringModParticles.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\init\WellspringModParticles.java" @'
package net.mcreator.wellspring.init;

import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.mcreator.wellspring.client.particle.SiftMoteParticle;

public class WellspringModParticles {
	public static void clientLoad() {
		ParticleFactoryRegistry.getInstance().register(WellspringModParticleTypes.SIFT_MOTE, SiftMoteParticle::provider);
	}
}
'@

# --- WellspringModEntities.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\init\WellspringModEntities.java" @'
package net.mcreator.wellspring.init;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.mcreator.wellspring.WellspringMod;
import net.mcreator.wellspring.entity.BluubEntity;
import net.mcreator.wellspring.entity.SeedlingEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class WellspringModEntities {
	public static EntityType<BluubEntity> BLUUB;
	public static EntityType<SeedlingEntity> SEEDLING;

	public static void load() {
		BLUUB = register("bluub", EntityType.Builder.<BluubEntity>of(BluubEntity::new, MobCategory.CREATURE)
				.setShouldReceiveVelocityUpdates(true)
				.setTrackingRange(64)
				.setUpdateInterval(3)
				.sized(1.1f, 0.9f));

		SEEDLING = register("seedling", EntityType.Builder.<SeedlingEntity>of(SeedlingEntity::new, MobCategory.CREATURE)
				.setShouldReceiveVelocityUpdates(true)
				.setTrackingRange(64)
				.setUpdateInterval(3)
				.sized(0.7f, 0.6f));

		FabricDefaultAttributeRegistry.register(BLUUB, BluubEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SEEDLING, SeedlingEntity.createAttributes());
	}

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		Identifier id = Identifier.fromNamespaceAndPath(WellspringMod.MODID, name);
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id);
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, id, builder.build(key));
	}
}
'@

# --- WellspringModEntityRenderers.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\init\WellspringModEntityRenderers.java" @'
package net.mcreator.wellspring.init;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.mcreator.wellspring.client.renderer.BluubRenderer;
import net.mcreator.wellspring.client.renderer.SeedlingRenderer;

public class WellspringModEntityRenderers {
	public static void clientLoad() {
		EntityRendererRegistry.register(WellspringModEntities.BLUUB, BluubRenderer::new);
		EntityRendererRegistry.register(WellspringModEntities.SEEDLING, SeedlingRenderer::new);
	}
}
'@

Write-Host "`n=== 3. PORTAL, WYMIAR THESIFT I SKYBOX ===" -ForegroundColor Cyan

# --- ThesiftPortalBlockEntities.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\portal\ThesiftPortalBlockEntities.java" @'
package net.mcreator.wellspring.portal;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.mcreator.wellspring.WellspringMod;
import net.mcreator.wellspring.init.WellspringModBlocks;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ThesiftPortalBlockEntities {
	public static BlockEntityType<ThesiftPortalBlockEntity> THESIFT_PORTAL;

	private ThesiftPortalBlockEntities() {
	}

	public static void load() {
		THESIFT_PORTAL = Registry.register(
				BuiltInRegistries.BLOCK_ENTITY_TYPE,
				Identifier.fromNamespaceAndPath(WellspringMod.MODID, "thesift_portal"),
				FabricBlockEntityTypeBuilder.create(ThesiftPortalBlockEntity::new, WellspringModBlocks.THESIFT_PORTAL).build()
		);
	}
}
'@

# --- ThesiftPortalBlock.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\block\ThesiftPortalBlock.java" @'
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
		super(properties.noCollision().randomTicks().pushReaction(PushReaction.BLOCK).strength(-1.0F).sound(SoundType.GLASS).lightLevel(s -> 15).noLootTable());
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
		return !flag && !neighborState.is(this) && !(new ThesiftPortalShape(world, pos, portalAxis)).isComplete()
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
'@

# --- ThesiftPortalShape.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\world\teleporter\ThesiftPortalShape.java" @'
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
'@

# --- ThesiftTeleporter.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\world\teleporter\ThesiftTeleporter.java" @'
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
'@

# --- ThesiftPortalClient.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\client\portal\ThesiftPortalClient.java" @'
package net.mcreator.wellspring.client.portal;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.mcreator.wellspring.portal.ThesiftPortalBlockEntities;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public final class ThesiftPortalClient {
	private ThesiftPortalClient() {
	}

	public static void init() {
		BlockEntityRenderers.register(ThesiftPortalBlockEntities.THESIFT_PORTAL, ThesiftPortalRenderer::new);
		ClientTickEvents.END_CLIENT_TICK.register(client -> PortalShaderImage.onClientTick());
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> PortalShaderImage.close());
	}
}
'@

# --- WellspringModSkyboxRenderer.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\client\WellspringModSkyboxRenderer.java" @'
package net.mcreator.wellspring.client;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.mcreator.wellspring.WellspringMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.OptionalDouble;
import java.util.OptionalInt;

public class WellspringModSkyboxRenderer {
	private static final ResourceKey<Level> THESIFT_DIMENSION = ResourceKey.create(
			Registries.DIMENSION, Identifier.parse("wellspring:thesift")
	);

	private static final RenderPipeline SKY_BOX_PIPELINE = RenderPipelines.register(
			RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
					.withLocation(Identifier.fromNamespaceAndPath(WellspringMod.MODID, "pipeline/thesift_sky_box"))
					.withVertexShader("core/position_tex_color")
					.withFragmentShader("core/position_tex_color")
					.withSampler("Sampler0")
					.withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
					.withDepthWrite(false)
					.withCull(false)
					.build()
	);

	private static final Identifier SKY_STAGE_1 = Identifier.parse("wellspring:textures/environment/thesift_sky1.png");
	private static final Identifier SKY_STAGE_2 = Identifier.parse("wellspring:textures/environment/thesift_sky2.png");
	private static final Identifier SKY_STAGE_3 = Identifier.parse("wellspring:textures/environment/thesift_sky3.png");

	private static final long PERIOD_TICKS = 12000L;
	private static final long FADE_TICKS = 600L;

	private static GpuBuffer skyBoxBuffer;
	private static RenderSystem.AutoStorageIndexBuffer skyBoxIndexBuffer;

	public static void init() {
		DimensionRenderingRegistry.registerSkyRenderer(THESIFT_DIMENSION, context -> {
			Minecraft mc = Minecraft.getInstance();
			ClientLevel level = mc.level;
			if (level == null) return;

			long dayTime = level.getDayTime();
			float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
			float cycleTime = (float) (dayTime % PERIOD_TICKS) + partialTick;

			int currentStage = (int) (Math.floorDiv(dayTime, PERIOD_TICKS) % 3L);
			if (currentStage < 0) currentStage += 3;
			int nextStage = (currentStage + 1) % 3;

			float blend = 0.0F;
			if (cycleTime >= PERIOD_TICKS - FADE_TICKS) {
				blend = Mth.clamp((cycleTime - (PERIOD_TICKS - FADE_TICKS)) / (float) FADE_TICKS, 0.0F, 1.0F);
			}

			PoseStack poseStack = new PoseStack();
			poseStack.mulPose(context.viewMatrix());
			float angle = (dayTime + partialTick) * 0.005F;
			poseStack.mulPose(Axis.YP.rotationDegrees(angle));

			if (skyBoxBuffer == null) {
				skyBoxBuffer = createSkyBoxBuffer();
				skyBoxIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
			}

			renderStageTexture(poseStack, getStageTexture(currentStage), 1.0F);
			if (blend > 0.001F) {
				renderStageTexture(poseStack, getStageTexture(nextStage), blend);
			}
		});
	}

	private static Identifier getStageTexture(int stage) {
		return switch (stage) {
			case 1 -> SKY_STAGE_2;
			case 2 -> SKY_STAGE_3;
			default -> SKY_STAGE_1;
		};
	}

	private static void renderStageTexture(PoseStack poseStack, Identifier textureLocation, float alpha) {
		TextureManager textureManager = Minecraft.getInstance().getTextureManager();
		AbstractTexture texture = textureManager.getTexture(textureLocation);
		if (texture == null) return;

		Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
		modelViewStack.pushMatrix();
		modelViewStack.mul(poseStack.last().pose());

		GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(
				RenderSystem.getModelViewMatrix(),
				new Vector4f(1.0F, 1.0F, 1.0F, alpha),
				new Vector3f(),
				new Matrix4f()
		);

		GpuBuffer indices = skyBoxIndexBuffer.getBuffer(36);
		try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
				() -> "thesift skybox",
				Minecraft.getInstance().getMainRenderTarget().getColorTextureView(),
				OptionalInt.empty(),
				Minecraft.getInstance().getMainRenderTarget().getDepthTextureView(),
				OptionalDouble.empty()
		)) {
			renderPass.setPipeline(SKY_BOX_PIPELINE);
			RenderSystem.bindDefaultUniforms(renderPass);
			renderPass.setUniform("DynamicTransforms", transforms);
			renderPass.bindTexture("Sampler0", texture.getTextureView(), texture.getSampler());
			renderPass.setVertexBuffer(0, skyBoxBuffer);
			renderPass.setIndexBuffer(indices, skyBoxIndexBuffer.type());
			renderPass.drawIndexed(0, 0, 36, 1);
		}
		modelViewStack.popMatrix();
	}

	private static GpuBuffer createSkyBoxBuffer() {
		try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize() * 24)) {
			BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
			for (int i = 0; i < 6; ++i) {
				Matrix4f matrix4f = new Matrix4f();
				switch (i) {
					case 1 -> matrix4f.rotationX(Mth.HALF_PI);
					case 2 -> matrix4f.rotationX(-Mth.HALF_PI);
					case 3 -> matrix4f.rotationX(Mth.PI);
					case 4 -> matrix4f.rotationZ(Mth.HALF_PI);
					case 5 -> matrix4f.rotationZ(-Mth.HALF_PI);
				}
				float u0 = (i % 3) / 3.0F;
				float u1 = (i % 3 + 1) / 3.0F;
				float v0 = (i / 3) / 2.0F;
				float v1 = (i / 3 + 1) / 2.0F;
				putVertex(bufferBuilder, matrix4f, -100.0F, -100.0F, -100.0F, u0, v0);
				putVertex(bufferBuilder, matrix4f, -100.0F, -100.0F, 100.0F, u0, v1);
				putVertex(bufferBuilder, matrix4f, 100.0F, -100.0F, 100.0F, u1, v1);
				putVertex(bufferBuilder, matrix4f, 100.0F, -100.0F, -100.0F, u1, v0);
			}
			try (MeshData meshData = bufferBuilder.buildOrThrow()) {
				return RenderSystem.getDevice().createBuffer(() -> "Thesift SkyBox VertexBuffer", 40, meshData.vertexBuffer());
			}
		}
	}

	private static void putVertex(VertexConsumer buffer, Matrix4f matrix, float x, float y, float z, float u, float v) {
		buffer.addVertex(matrix, x, y, z).setUv(u, v).setColor(ARGB.white(1.0F));
	}
}
'@

# --- SiftMotes.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\client\SiftMotes.java" @'
package net.mcreator.wellspring.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.mcreator.wellspring.init.WellspringModParticleTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class SiftMotes {
	private static final ResourceKey<Level> THESIFT_DIMENSION = ResourceKey.create(
			Registries.DIMENSION, Identifier.parse("wellspring:thesift")
	);

	private static final long PERIOD_TICKS = 12000L;
	private static final long FADE_TICKS = 600L;

	private SiftMotes() {
	}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(SiftMotes::onClientTick);
	}

	private static void onClientTick(Minecraft mc) {
		if (mc.isPaused()) return;
		ClientLevel level = mc.level;
		Player player = mc.player;
		if (level == null || player == null) return;
		if (!level.dimension().equals(THESIFT_DIMENSION)) return;

		float presence = computeStage3Presence(level.getDayTime());
		if (presence <= 0.001f) return;

		RandomSource random = level.getRandom();
		int attempts = Mth.ceil(16.0f * presence);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

		for (int i = 0; i < attempts; i++) {
			if (random.nextFloat() > presence) continue;

			double x = player.getX() + (random.nextDouble() - 0.5) * 44.0;
			double y = player.getY() + (random.nextDouble() - 0.35) * 26.0;
			double z = player.getZ() + (random.nextDouble() - 0.5) * 44.0;

			pos.set(Mth.floor(x), Mth.floor(y), Mth.floor(z));
			if (!level.isLoaded(pos)) continue;

			BlockState state = level.getBlockState(pos);
			if (!state.isAir() && !state.getFluidState().isEmpty()) continue;

			level.addParticle(WellspringModParticleTypes.SIFT_MOTE, x, y, z, 0.0, 0.0, 0.0);
		}
	}

	public static float computeStage3Presence(long dayTime) {
		long cyclePos = Math.floorMod(dayTime, PERIOD_TICKS);
		int stage = (int) Math.floorMod(Math.floorDiv(dayTime, PERIOD_TICKS), 3L);
		long fadeStart = PERIOD_TICKS - FADE_TICKS;

		if (stage == 1) {
			if (cyclePos < fadeStart) return 0.0f;
			return Mth.clamp((float) (cyclePos - fadeStart) / (float) FADE_TICKS, 0.0f, 1.0f);
		} else if (stage == 2) {
			if (cyclePos < fadeStart) return 1.0f;
			float fadeOut = Mth.clamp((float) (cyclePos - fadeStart) / (float) FADE_TICKS, 0.0f, 1.0f);
			return 1.0f - fadeOut;
		}
		return 0.0f;
	}
}
'@

# --- WellspringClientParticles.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\client\WellspringClientParticles.java" @'
package net.mcreator.wellspring.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.mcreator.wellspring.souls.WellspringSouls;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class WellspringClientParticles {
	private static final Map<BlockPos, Long> ACTIVE_SOULS_BLOCKS = new ConcurrentHashMap<>();

	private WellspringClientParticles() {
	}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(WellspringClientParticles::onClientTick);
	}

	public static void markSoulsBlockActive(BlockPos pos) {
		ACTIVE_SOULS_BLOCKS.put(pos.immutable(), System.currentTimeMillis());
	}

	private static void onClientTick(Minecraft mc) {
		if (mc.isPaused()) return;
		ClientLevel level = mc.level;
		if (level == null || ACTIVE_SOULS_BLOCKS.isEmpty()) return;

		long now = System.currentTimeMillis();
		RandomSource random = level.getRandom();
		Iterator> it = ACTIVE_SOULS_BLOCKS.entrySet().iterator();

		while (it.hasNext()) {
			Map.Entry<BlockPos, Long> entry = it.next();
			if (now - entry.getValue() > 1500L) {
				it.remove();
				continue;
			}
			BlockPos pos = entry.getKey();
			if (!level.isLoaded(pos)) continue;

			if (random.nextFloat() < 0.35f) {
				double angle = random.nextDouble() * Math.PI * 2.0;
				double r = 0.65 + random.nextDouble() * 0.25;
				double x = pos.getX() + 0.5 + Math.cos(angle) * r;
				double z = pos.getZ() + 0.5 + Math.sin(angle) * r;
				double y = pos.getY() + 0.2 + random.nextDouble() * 0.9;
				level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 0.0, 0.015, 0.0);
			}
		}
	}
}
'@

Write-Host "`n=== 4. ZAGADKA ANCIENT CITY, SYSTEM SOULS ORAZ VAULTS ===" -ForegroundColor Cyan

# --- AncientCityPortalPuzzle.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\puzzle\AncientCityPortalPuzzle.java" @'
package net.mcreator.wellspring.puzzle;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.mcreator.wellspring.WellspringMod;
import net.mcreator.wellspring.block.ThesiftPortalBlock;
import net.mcreator.wellspring.init.WellspringModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.BlockHitResult;
import com.mojang.serialization.Codec;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public final class AncientCityPortalPuzzle {
	private static final ResourceKey<Structure> ANCIENT_CITY = ResourceKey.create(
			Registries.STRUCTURE, Identifier.withDefaultNamespace("ancient_city")
	);

	private static final int[] TARGET_NOTES = {4, 15, 22, 13, 19};
	private static final List<ScheduledEffect> SCHEDULED_EFFECTS = new ArrayList<>();

	private AncientCityPortalPuzzle() {
	}

	public static void init() {
		UseBlockCallback.EVENT.register(AncientCityPortalPuzzle::onRightClickBlock);
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerLevel level : server.getAllLevels()) {
				onLevelTick(level);
			}
		});
	}

	private static InteractionResult onRightClickBlock(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
		if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
			return InteractionResult.PASS;
		}
		if (hand != InteractionHand.MAIN_HAND) {
			return InteractionResult.PASS;
		}

		BlockPos clickedPos = hitResult.getBlockPos();
		BlockState clickedState = serverLevel.getBlockState(clickedPos);
		if (!clickedState.is(Blocks.NOTE_BLOCK)) {
			return InteractionResult.PASS;
		}

		BlockState belowState = serverLevel.getBlockState(clickedPos.below());
		int slotIndex = getSlotIndexForBaseBlock(belowState.getBlock());
		if (slotIndex < 0) {
			return InteractionResult.PASS;
		}

		StructureStart cityStart = serverLevel.structureManager().getStructureWithPieceAt(clickedPos, ANCIENT_CITY);
		if (!cityStart.isValid()) {
			return InteractionResult.PASS;
		}

		int nextNote = (clickedState.getValue(NoteBlock.NOTE) + 1) % 25;
		int[] currentNotes = new int[5];
		currentNotes[slotIndex] = nextNote;

		BlockPos centerCity = cityStart.getBoundingBox().getCenter();
		for (int i = 0; i < 5; i++) {
			if (i == slotIndex) continue;
			BlockPos found = findSlotNoteBlockAround(serverLevel, clickedPos, 24, i);
			if (found == null) return InteractionResult.PASS;
			currentNotes[i] = serverLevel.getBlockState(found).getValue(NoteBlock.NOTE);
		}

		boolean allMatch = true;
		for (int i = 0; i < 5; i++) {
			if (currentNotes[i] != TARGET_NOTES[i]) {
				allMatch = false;
				break;
			}
		}

		if (allMatch) {
			PuzzleSavedData data = PuzzleSavedData.get(serverLevel);
			long cityKey = centerCity.asLong();
			if (!data.isSolved(cityKey)) {
				data.markSolved(cityKey);
				triggerPortalActivation(serverLevel, clickedPos, cityStart);
			}
		}

		return InteractionResult.PASS;
	}

	private static int getSlotIndexForBaseBlock(Block block) {
		if (block == Blocks.BLUE_WOOL) return 0;
		if (block == Blocks.PINK_WOOL) return 1;
		if (block == Blocks.CYAN_WOOL) return 2;
		if (block == Blocks.PURPLE_WOOL) return 3;
		if (block == Blocks.MAGENTA_WOOL) return 4;
		return -1;
	}

	private static BlockPos findSlotNoteBlockAround(ServerLevel level, BlockPos origin, int radius, int slotIndex) {
		for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, -8, -radius), origin.offset(radius, 8, radius))) {
			BlockState state = level.getBlockState(pos);
			if (state.is(Blocks.NOTE_BLOCK)) {
				if (getSlotIndexForBaseBlock(level.getBlockState(pos.below()).getBlock()) == slotIndex) {
					return pos.immutable();
				}
			}
		}
		return null;
	}

	private static void triggerPortalActivation(ServerLevel level, BlockPos triggerPos, StructureStart cityStart) {
		BlockPos portalFramePos = findReinforcedDeepslateFrame(level, triggerPos, 48);
		if (portalFramePos == null) {
			portalFramePos = cityStart.getBoundingBox().getCenter();
		}

		final BlockPos targetPos = portalFramePos;
		for (int step = 0; step < 5; step++) {
			final int note = TARGET_NOTES[step];
			SCHEDULED_EFFECTS.add(new ScheduledEffect(level, level.getGameTime() + step * 8L, () -> {
				float pitch = (float) Math.pow(2.0, (note - 12) / 12.0);
				level.playSound(null, targetPos, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 2.0f, pitch);
				level.sendParticles(ParticleTypes.SCULK_SOUL, targetPos.getX() + 0.5, targetPos.getY() + 1.5, targetPos.getZ() + 0.5, 25, 2.0, 2.0, 2.0, 0.05);
			}));
		}

		SCHEDULED_EFFECTS.add(new ScheduledEffect(level, level.getGameTime() + 45L, () -> {
			level.playSound(null, targetPos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.5f, 0.85f);
			ThesiftPortalBlock.portalSpawn(level, targetPos.above());
		}));
	}

	private static BlockPos findReinforcedDeepslateFrame(ServerLevel level, BlockPos origin, int radius) {
		for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, -12, -radius), origin.offset(radius, 24, radius))) {
			if (level.getBlockState(pos).is(Blocks.REINFORCED_DEEPSLATE) && level.getBlockState(pos.above()).isAir()) {
				return pos.immutable();
			}
		}
		return null;
	}

	private static void onLevelTick(ServerLevel level) {
		if (SCHEDULED_EFFECTS.isEmpty()) return;
		long now = level.getGameTime();
		Iterator<ScheduledEffect> it = SCHEDULED_EFFECTS.iterator();
		while (it.hasNext()) {
			ScheduledEffect effect = it.next();
			if (effect.level == level && now >= effect.executeTick) {
				effect.action.run();
				it.remove();
			}
		}
	}

	private record ScheduledEffect(ServerLevel level, long executeTick, Runnable action) {
	}

	public static class PuzzleSavedData extends SavedData {
		private final List<Long> solvedCities;

		public static final Codec<PuzzleSavedData> CODEC = Codec.LONG.listOf().xmap(
				list -> new PuzzleSavedData(new ArrayList<>(list)),
				data -> data.solvedCities
		);

		public static final SavedDataType<PuzzleSavedData> TYPE = new SavedDataType<>(
				"wellspring_ancient_city_puzzles",
				() -> new PuzzleSavedData(new ArrayList<>()),
				CODEC,
				null
		);

		public PuzzleSavedData(List<Long> solvedCities) {
			this.solvedCities = solvedCities;
		}

		public static PuzzleSavedData get(ServerLevel level) {
			return level.getDataStorage().computeIfAbsent(TYPE);
		}

		public boolean isSolved(long cityKey) {
			return solvedCities.contains(cityKey);
		}

		public void markSolved(long cityKey) {
			if (!solvedCities.contains(cityKey)) {
				solvedCities.add(cityKey);
				setDirty();
			}
		}
	}
}
'@

# --- WellspringSouls.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\souls\WellspringSouls.java" @'
package net.mcreator.wellspring.souls;

import net.mcreator.wellspring.init.WellspringModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class WellspringSouls {
	private WellspringSouls() {
	}

	public static boolean isSoulsBlock(BlockState state) {
		return state.is(WellspringModBlocks.BLOCK_OF_SOULS);
	}

	public static BlockPos findProtectingSoulsBlock(Level level, BlockPos targetPos, double radius) {
		int r = (int) Math.ceil(radius);
		BlockPos bestPos = null;
		double bestDistSq = radius * radius;

		for (BlockPos pos : BlockPos.betweenClosed(targetPos.offset(-r, -r, -r), targetPos.offset(r, r, r))) {
			if (isSoulsBlock(level.getBlockState(pos))) {
				double distSq = pos.distToCenterSqr(targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5);
				if (distSq <= bestDistSq) {
					bestDistSq = distSq;
					bestPos = pos.immutable();
				}
			}
		}
		return bestPos;
	}
}
'@

# --- SoulsEvents.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\souls\SoulsEvents.java" @'
package net.mcreator.wellspring.souls;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.mcreator.wellspring.client.WellspringClientParticles;
import net.mcreator.wellspring.init.WellspringModBlocks;
import net.mcreator.wellspring.init.WellspringModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SoulsEvents {
	private static final double SHIELD_RADIUS = 5.0;
	private static final Map<BlockPos, Integer> DRIP_PROGRESS = new HashMap<>();

	private SoulsEvents() {
	}

	public static void init() {
		ServerLivingEntityEvents.ALLOW_DAMAGE.register(SoulsEvents::onAllowDamage);
		AttackEntityCallback.EVENT.register(SoulsEvents::onAttackEntity);
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerLevel level : server.getAllLevels()) {
				onLevelTick(level);
			}
		});
	}

	private static boolean onAllowDamage(LivingEntity entity, DamageSource source, float amount) {
		Level level = entity.level();
		if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
			return true;
		}
		BlockPos shieldPos = WellspringSouls.findProtectingSoulsBlock(serverLevel, entity.blockPosition(), SHIELD_RADIUS);
		if (shieldPos != null) {
			serverLevel.playSound(null, shieldPos, SoundEvents.SOUL_ESCAPE.value(), SoundSource.BLOCKS, 1.0f, 1.2f);
			serverLevel.sendParticles(ParticleTypes.SOUL, entity.getX(), entity.getY() + 1.0, entity.getZ(), 12, 0.4, 0.5, 0.4, 0.03);
			return false;
		}
		return true;
	}

	private static InteractionResult onAttackEntity(Player player, Level level, InteractionHand hand, Entity target, @Nullable EntityHitResult hitResult) {
		if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
			return InteractionResult.PASS;
		}
		BlockPos shieldPos = WellspringSouls.findProtectingSoulsBlock(serverLevel, target.blockPosition(), SHIELD_RADIUS);
		if (shieldPos != null) {
			Vec3 pushBack = player.position().subtract(target.position()).normalize().scale(0.65);
			player.push(pushBack.x, 0.25, pushBack.z);
			player.hurtMarked = true;
			serverLevel.playSound(null, shieldPos, SoundEvents.SHIELD_BLOCK.value(), SoundSource.BLOCKS, 0.8f, 1.4f);
			return InteractionResult.FAIL;
		}
		return InteractionResult.PASS;
	}

	private static void onLevelTick(ServerLevel level) {
		long time = level.getGameTime();
		for (Player player : level.players()) {
			BlockPos center = player.blockPosition();
			for (BlockPos pos : BlockPos.betweenClosed(center.offset(-16, -8, -16), center.offset(16, 8, 16))) {
				BlockState state = level.getBlockState(pos);

				if (WellspringSouls.isSoulsBlock(state)) {
					orbitNearbyItems(level, pos.immutable(), time);
				} else if (state.is(Blocks.SOUL_SAND) && time % 20 == 0) {
					checkDripConversion(level, pos.immutable());
				}
			}
		}
	}

	private static void orbitNearbyItems(ServerLevel level, BlockPos blockPos, long time) {
		AABB box = new AABB(blockPos).inflate(3.5);
		List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, box);
		if (items.isEmpty()) return;

		double cx = blockPos.getX() + 0.5;
		double cy = blockPos.getY() + 1.35;
		double cz = blockPos.getZ() + 0.5;

		for (int i = 0; i < items.size(); i++) {
			ItemEntity item = items.get(i);
			item.setNoGravity(true);
			item.setPickUpDelay(10);
			double angle = (time * 0.08) + (i * (Math.PI * 2.0 / items.size()));
			double targetX = cx + Math.cos(angle) * 1.15;
			double targetY = cy + Math.sin(time * 0.1 + i) * 0.15;
			double targetZ = cz + Math.sin(angle) * 1.15;

			Vec3 vel = new Vec3(targetX - item.getX(), targetY - item.getY(), targetZ - item.getZ()).scale(0.35);
			item.setDeltaMovement(vel);
			item.hurtMarked = true;
		}

		if (time % 5 == 0) {
			level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, cx, cy, cz, 2, 0.6, 0.3, 0.6, 0.01);
		}
	}

	private static void checkDripConversion(ServerLevel level, BlockPos soulSandPos) {
		BlockPos dripTip = PointedDripstoneBlock.findStalactiteTipAboveCauldron(level, soulSandPos);
		if (dripTip == null) return;

		BlockPos aboveDrip = dripTip.above();
		while (level.getBlockState(aboveDrip).is(Blocks.POINTED_DRIPSTONE)) {
			aboveDrip = aboveDrip.above();
		}
		BlockPos cauldronPos = aboveDrip.above();
		BlockState cauldronState = level.getBlockState(cauldronPos);

		if (cauldronState.is(WellspringModBlocks.ICHOR_CAULDRON) || cauldronState.is(Blocks.LAVA_CAULDRON)) {
			int progress = DRIP_PROGRESS.getOrDefault(soulSandPos, 0) + 1;
			level.sendParticles(ParticleTypes.DRIPPING_HONEY, soulSandPos.getX() + 0.5, soulSandPos.getY() + 1.05, soulSandPos.getZ() + 0.5, 2, 0.2, 0.0, 0.2, 0.0);
			if (progress >= 6) {
				DRIP_PROGRESS.remove(soulSandPos);
				level.setBlock(soulSandPos, WellspringModBlocks.ICHOR_SOAKED_SOUL_SAND.defaultBlockState(), 3);
				level.playSound(null, soulSandPos, SoundEvents.SOUL_SAND_BREAK, SoundSource.BLOCKS, 1.0f, 0.7f);
			} else {
				DRIP_PROGRESS.put(soulSandPos, progress);
			}
		}
	}
}
'@

# --- VaultInteractions.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\vault\VaultInteractions.java" @'
package net.mcreator.wellspring.vault;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.mcreator.wellspring.init.WellspringModBlocks;
import net.mcreator.wellspring.init.WellspringModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

public final class VaultInteractions {
	private VaultInteractions() {
	}

	public static void init() {
		UseBlockCallback.EVENT.register(VaultInteractions::onUseBlock);
	}

	private static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
		if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
			return InteractionResult.PASS;
		}
		BlockPos pos = hitResult.getBlockPos();
		BlockState state = serverLevel.getBlockState(pos);
		ItemStack held = player.getItemInHand(hand);

		if (state.is(WellspringModBlocks.ENDCITYVAULT) && held.is(WellspringModItems.END_VAULT_KEY)) {
			if (!player.getAbilities().instabuild) {
				held.shrink(1);
			}
			ejectVaultLoot(serverLevel, pos, List.of(
					new ItemStack(Items.NETHERITE_SCRAP, 2),
					new ItemStack(Items.SHULKER_SHELL, 2),
					new ItemStack(Items.ECHO_SHARD, 4),
					new ItemStack(Items.DIAMOND, 6)
			));
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	private static void ejectVaultLoot(ServerLevel level, BlockPos pos, List<ItemStack> lootPool) {
		level.playSound(null, pos, SoundEvents.VAULT_OPEN_SHUTTER, SoundSource.BLOCKS, 1.0f, 1.0f);
		level.playSound(null, pos, SoundEvents.VAULT_EJECT_ITEM, SoundSource.BLOCKS, 1.0f, 1.0f);
		level.sendParticles(ParticleTypes.PORTAL, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 25, 0.3, 0.3, 0.3, 0.1);

		ItemStack reward = lootPool.get(level.getRandom().nextInt(lootPool.size())).copy();
		ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5, reward);
		entity.setDeltaMovement(0.0, 0.28, 0.0);
		level.addFreshEntity(entity);
	}
}
'@

# --- VaultKeyDrops.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\vault\VaultKeyDrops.java" @'
package net.mcreator.wellspring.vault;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.mcreator.wellspring.init.WellspringModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.item.ItemStack;

public final class VaultKeyDrops {
	private VaultKeyDrops() {
	}

	public static void init() {
		ServerLivingEntityEvents.AFTER_DEATH.register(VaultKeyDrops::onEntityDeath);
	}

	private static void onEntityDeath(LivingEntity entity, DamageSource source) {
		if (!(entity.level() instanceof ServerLevel level)) return;

		ItemStack drop = ItemStack.EMPTY;
		if (entity instanceof EnderDragon) {
			drop = new ItemStack(WellspringModItems.END_VAULT_KEY);
		} else if (entity instanceof Warden) {
			drop = new ItemStack(WellspringModItems.END_VAULT_KEY);
		} else if (entity instanceof PiglinBrute && level.getRandom().nextFloat() < 0.25f) {
			drop = new ItemStack(WellspringModItems.END_VAULT_KEY);
		}

		if (!drop.isEmpty()) {
			level.addFreshEntity(new ItemEntity(level, entity.getX(), entity.getY() + 0.5, entity.getZ(), drop));
		}
	}
}
'@

# --- VaultPlacer.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\vault\VaultPlacer.java" @'
package net.mcreator.wellspring.vault;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.mcreator.wellspring.init.WellspringModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.Structure;

public final class VaultPlacer {
	private static final ResourceKey<Structure> END_CITY = ResourceKey.create(
			Registries.STRUCTURE, Identifier.withDefaultNamespace("end_city")
	);

	private VaultPlacer() {
	}

	public static void init() {
		ServerChunkEvents.CHUNK_LOAD.register(VaultPlacer::onChunkLoad);
	}

	private static void onChunkLoad(ServerLevel level, LevelChunk chunk) {
		ChunkPos cp = chunk.getPos();
		BlockPos center = cp.getMiddleBlockPosition(60);
		if (!level.structureManager().getStructureWithPieceAt(center, END_CITY).isValid()) {
			return;
		}

		for (int x = cp.getMinBlockX(); x <= cp.getMaxBlockX(); x++) {
			for (int z = cp.getMinBlockZ(); z <= cp.getMaxBlockZ(); z++) {
				for (int y = 40; y <= 140; y++) {
					BlockPos pos = new BlockPos(x, y, z);
					BlockState state = chunk.getBlockState(pos);
					if (state.is(Blocks.CHEST) && chunk.getBlockState(pos.below()).is(Blocks.PURPUR_PILLAR)) {
						level.setBlock(pos, WellspringModBlocks.ENDCITYVAULT.defaultBlockState(), 3);
						return;
					}
				}
			}
		}
	}
}
'@

Write-Host "`n=== 5. WORLDGEN FEATURES (BIOMTORCH) ===" -ForegroundColor Cyan

# --- WellspringModFeatures.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\worldgen\WellspringModFeatures.java" @'
package net.mcreator.wellspring.worldgen;

import net.mcreator.wellspring.WellspringMod;
import net.mcreator.wellspring.world.features.BiomtorchFoliagePlacer;
import net.mcreator.wellspring.world.features.BiomtorchTreeFeature;
import net.mcreator.wellspring.world.features.BiomtorchTrunkPlacer;
import net.mcreator.wellspring.world.features.BiomtorchVineDecorator;
import net.mcreator.wellspring.world.features.BiomtorchVinesFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

public final class WellspringModFeatures {
	public static Feature<TreeConfiguration> BIOMTORCH_TREE;
	public static Feature<NoneFeatureConfiguration> BIOMTORCH_VINES;
	public static TrunkPlacerType<BiomtorchTrunkPlacer> BIOMTORCH_TRUNK;
	public static FoliagePlacerType<BiomtorchFoliagePlacer> BIOMTORCH_FOLIAGE;
	public static TreeDecoratorType<BiomtorchVineDecorator> BIOMTORCH_VINE_DECORATOR;

	private WellspringModFeatures() {
	}

	public static void load() {
		BIOMTORCH_TREE = Registry.register(
				BuiltInRegistries.FEATURE,
				Identifier.fromNamespaceAndPath(WellspringMod.MODID, "biomtorch_tree"),
				new BiomtorchTreeFeature(TreeConfiguration.CODEC)
		);

		BIOMTORCH_VINES = Registry.register(
				BuiltInRegistries.FEATURE,
				Identifier.fromNamespaceAndPath(WellspringMod.MODID, "biomtorch_vines"),
				new BiomtorchVinesFeature(NoneFeatureConfiguration.CODEC)
		);

		BIOMTORCH_TRUNK = Registry.register(
				BuiltInRegistries.TRUNK_PLACER_TYPE,
				Identifier.fromNamespaceAndPath(WellspringMod.MODID, "biomtorch_trunk"),
				new TrunkPlacerType<>(BiomtorchTrunkPlacer.CODEC)
		);

		BIOMTORCH_FOLIAGE = Registry.register(
				BuiltInRegistries.FOLIAGE_PLACER_TYPE,
				Identifier.fromNamespaceAndPath(WellspringMod.MODID, "biomtorch_foliage"),
				new FoliagePlacerType<>(BiomtorchFoliagePlacer.CODEC)
		);

		BIOMTORCH_VINE_DECORATOR = Registry.register(
				BuiltInRegistries.TREE_DECORATOR_TYPE,
				Identifier.fromNamespaceAndPath(WellspringMod.MODID, "biomtorch_vine_decorator"),
				new TreeDecoratorType<>(BiomtorchVineDecorator.CODEC)
		);
	}
}
'@

Write-Host "`n=== 6. BYTY GECKOLIB (BLUUB I SEEDLING) ===" -ForegroundColor Cyan

# --- BluubVariants.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\entity\BluubVariants.java" @'
package net.mcreator.wellspring.entity;

import net.mcreator.wellspring.WellspringMod;
import net.minecraft.resources.Identifier;

public final class BluubVariants {
	public static final int DEFAULT = 0;
	public static final int ICHOR = 1;

	public static final Identifier MODEL = Identifier.fromNamespaceAndPath(WellspringMod.MODID, "geo/entity/bluub.geo.json");
	public static final Identifier ANIMATION = Identifier.fromNamespaceAndPath(WellspringMod.MODID, "animations/entity/bluub.animation.json");
	public static final Identifier TEXTURE_DEFAULT = Identifier.fromNamespaceAndPath(WellspringMod.MODID, "textures/entity/bluub.png");
	public static final Identifier TEXTURE_ICHOR = Identifier.fromNamespaceAndPath(WellspringMod.MODID, "textures/entity/ichor_bluub.png");

	private BluubVariants() {
	}

	public static Identifier textureFor(int variant) {
		return variant == ICHOR ? TEXTURE_ICHOR : TEXTURE_DEFAULT;
	}
}
'@

# --- BluubEntity.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\entity\BluubEntity.java" @'
package net.mcreator.wellspring.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class BluubEntity extends Animal implements GeoEntity {
	private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(BluubEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

	public BluubEntity(EntityType<BluubEntity> type, Level level) {
		super(type, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_VARIANT, BluubVariants.DEFAULT);
	}

	public int getVariant() {
		return this.entityData.get(DATA_VARIANT);
	}

	public void setVariant(int variant) {
		this.entityData.set(DATA_VARIANT, variant);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.35));
		this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6.0f));
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
				.add(Attributes.MAX_HEALTH, 20.0)
				.add(Attributes.MOVEMENT_SPEED, 0.22)
				.add(Attributes.ARMOR, 2.0);
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) {
		if (level.getRandom().nextFloat() < 0.25f) {
			this.setVariant(BluubVariants.ICHOR);
		}
		return super.finalizeSpawn(level, difficulty, reason, spawnData);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Variant", this.getVariant());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.setVariant(input.getIntOr("Variant", BluubVariants.DEFAULT));
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return false;
	}

	@Nullable
	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.SLIME_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.SLIME_DEATH;
	}

	private PlayState predicate(AnimationState<BluubEntity> state) {
		if (state.isMoving()) {
			return state.setAndContinue(RawAnimation.begin().thenLoop("walk"));
		}
		return state.setAndContinue(RawAnimation.begin().thenLoop("idle"));
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>("movement", 4, this::predicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}
}
'@

# --- BluubModel.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\entity\model\BluubModel.java" @'
package net.mcreator.wellspring.entity.model;

import net.mcreator.wellspring.entity.BluubEntity;
import net.mcreator.wellspring.entity.BluubVariants;
import net.minecraft.resources.Identifier;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.base.GeoRenderState;

public class BluubModel extends GeoModel<BluubEntity> {
	@Override
	public Identifier getModelResource(GeoRenderState renderState) {
		return BluubVariants.MODEL;
	}

	@Override
	public Identifier getTextureResource(GeoRenderState renderState) {
		return BluubVariants.TEXTURE_DEFAULT;
	}

	@Override
	public Identifier getAnimationResource(BluubEntity animatable) {
		return BluubVariants.ANIMATION;
	}
}
'@

# --- BluubRenderer.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\client\renderer\BluubRenderer.java" @'
package net.mcreator.wellspring.client.renderer;

import net.mcreator.wellspring.entity.BluubEntity;
import net.mcreator.wellspring.entity.BluubVariants;
import net.mcreator.wellspring.entity.model.BluubModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.GeoRenderState;

public class BluubRenderer extends GeoEntityRenderer<BluubEntity, LivingEntityRenderState> {
	public BluubRenderer(EntityRendererProvider.Context context) {
		super(context, new BluubModel());
		this.shadowRadius = 0.6f;
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState renderState) {
		return BluubVariants.TEXTURE_DEFAULT;
	}
}
'@

# --- SeedlingEntity.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\entity\SeedlingEntity.java" @'
package net.mcreator.wellspring.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class SeedlingEntity extends Animal implements GeoEntity {
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

	public SeedlingEntity(EntityType<SeedlingEntity> type, Level level) {
		super(type, level);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.4));
		this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6.0f));
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
				.add(Attributes.MAX_HEALTH, 12.0)
				.add(Attributes.MOVEMENT_SPEED, 0.25);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return false;
	}

	@Nullable
	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.AZALEA_LEAVES_HIT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.AZALEA_LEAVES_BREAK;
	}

	private PlayState predicate(AnimationState<SeedlingEntity> state) {
		if (state.isMoving()) {
			return state.setAndContinue(RawAnimation.begin().thenLoop("walk"));
		}
		return state.setAndContinue(RawAnimation.begin().thenLoop("idle"));
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>("movement", 4, this::predicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}
}
'@

# --- SeedlingModel.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\entity\model\SeedlingModel.java" @'
package net.mcreator.wellspring.entity.model;

import net.mcreator.wellspring.WellspringMod;
import net.mcreator.wellspring.entity.SeedlingEntity;
import net.minecraft.resources.Identifier;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.base.GeoRenderState;

public class SeedlingModel extends GeoModel<SeedlingEntity> {
	@Override
	public Identifier getModelResource(GeoRenderState renderState) {
		return Identifier.fromNamespaceAndPath(WellspringMod.MODID, "geo/entity/seedling.geo.json");
	}

	@Override
	public Identifier getTextureResource(GeoRenderState renderState) {
		return Identifier.fromNamespaceAndPath(WellspringMod.MODID, "textures/entity/seedling.png");
	}

	@Override
	public Identifier getAnimationResource(SeedlingEntity animatable) {
		return Identifier.fromNamespaceAndPath(WellspringMod.MODID, "animations/entity/seedling.animation.json");
	}
}
'@

# --- SeedlingRenderer.java ---
Write-JavaFile "src\main\java\net\mcreator\wellspring\client\renderer\SeedlingRenderer.java" @'
package net.mcreator.wellspring.client.renderer;

import net.mcreator.wellspring.entity.SeedlingEntity;
import net.mcreator.wellspring.entity.model.SeedlingModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SeedlingRenderer extends GeoEntityRenderer<SeedlingEntity, LivingEntityRenderState> {
	public SeedlingRenderer(EntityRendererProvider.Context context) {
		super(context, new SeedlingModel());
		this.shadowRadius = 0.4f;
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState renderState) {
		return Identifier.fromNamespaceAndPath("wellspring", "textures/entity/seedling.png");
	}
}
'@

Write-Host "`n=== 7. PODPINANIE SYSTEMOW DO WELLSPRINGMOD.JAVA I WELLSPRINGMODCLIENT.JAVA ===" -ForegroundColor Cyan

# --- Aktualizacja WellspringMod.java ---
$modMainPath = "src\main\java\net\mcreator\wellspring\WellspringMod.java"
if (Test-Path $modMainPath) {
    $mainCode = Get-Content $modMainPath -Raw
    $customMainHooks = @"
		WellspringModParticleTypes.load();
		WellspringModEntities.load();
		ThesiftPortalBlockEntities.load();
		net.mcreator.wellspring.worldgen.WellspringModFeatures.load();
		net.mcreator.wellspring.puzzle.AncientCityPortalPuzzle.init();
		net.mcreator.wellspring.souls.SoulsEvents.init();
		net.mcreator.wellspring.vault.VaultInteractions.init();
		net.mcreator.wellspring.vault.VaultKeyDrops.init();
		net.mcreator.wellspring.vault.VaultPlacer.init();
"@
    if ($mainCode -notmatch "AncientCityPortalPuzzle\.init") {
        $mainCode = $mainCode -replace "(WellspringModItems\.load\(\);)", "`$1`r`n$customMainHooks"
        [System.IO.File]::WriteAllText((Join-Path (Get-Location) $modMainPath), $mainCode, $utf8NoBom)
        Write-Host "[OK] Podpieto wszystkie systemy serwerowe w WellspringMod.java" -ForegroundColor Green
    }
}

# --- Aktualizacja WellspringModClient.java ---
$modClientPath = "src\main\java\net\mcreator\wellspring\WellspringModClient.java"
if (Test-Path $modClientPath) {
    $clientCode = Get-Content $modClientPath -Raw
    $customClientHooks = @"
		WellspringModParticles.clientLoad();
		WellspringModEntityRenderers.clientLoad();
		net.mcreator.wellspring.client.portal.ThesiftPortalClient.init();
		net.mcreator.wellspring.client.WellspringModSkyboxRenderer.init();
		net.mcreator.wellspring.client.SiftMotes.init();
		net.mcreator.wellspring.client.WellspringClientParticles.init();
"@
    if ($clientCode -notmatch "WellspringModSkyboxRenderer\.init") {
        $clientCode = $clientCode -replace "(WellspringModBlocks\.clientLoad\(\);)", "`$1`r`n$customClientHooks"
        [System.IO.File]::WriteAllText((Join-Path (Get-Location) $modClientPath), $clientCode, $utf8NoBom)
        Write-Host "[OK] Podpieto wszystkie systemy klienckie w WellspringModClient.java" -ForegroundColor Green
    }
}

Write-Host "`n=== PORT ZAKONCZONY SUKCESEM! ===" -ForegroundColor Yellow
Write-Host "Teraz uruchom: .\gradlew build" -ForegroundColor Cyan