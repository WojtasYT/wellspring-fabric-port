package net.mcreator.wellspring.world.features.trunkplacers;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.mcreator.wellspring.init.WellspringModBlocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

@EventBusSubscriber
public class BiomtorchTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<BiomtorchTrunkPlacer> CODEC =
        MapCodec.unit(BiomtorchTrunkPlacer::new);

    public static final TrunkPlacerType<BiomtorchTrunkPlacer> TRUNK_PLACER_TYPE =
        new TrunkPlacerType<>(CODEC);

    // Taller wood mass and fewer, more substantial leaf masses than v2.
    public BiomtorchTrunkPlacer() {
        super(9, 2, 1);
    }

    @SubscribeEvent
    public static void registerTrunkPlacer(RegisterEvent event) {
        event.register(
            Registries.TRUNK_PLACER_TYPE,
            Identifier.parse("wellspring:biomtorch_trunk_placer"),
            () -> TRUNK_PLACER_TYPE
        );
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return TRUNK_PLACER_TYPE;
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(
        WorldGenLevel level,
        BiConsumer<BlockPos, BlockState> trunkSetter,
        RandomSource random,
        int treeHeight,
        BlockPos origin,
        TreeConfiguration config
    ) {
        List<FoliagePlacer.FoliageAttachment> foliage = new ArrayList<>();

        BlockPos.MutableBlockPos pos = origin.mutable();
        placeBelowTrunkBlock(level, trunkSetter, random, pos.below(), config);

        // Shallow exposed roots use the separate log block, keeping DRZEWO_SIFTOWE_LOG useful.
        for (int rootIndex = 0; rootIndex < 2 + random.nextInt(2); rootIndex++) {
            Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            int len = 1 + random.nextInt(2);
            BlockPos.MutableBlockPos rootPos = new BlockPos.MutableBlockPos(origin.getX(), origin.getY(), origin.getZ());
            for (int r = 0; r < len; r++) {
                rootPos.move(dir);
                if (level.getBlockState(rootPos).canBeReplaced()) {
                    BlockState rootState = WellspringModBlocks.DRZEWO_SIFTOWE_LOG.get().defaultBlockState();
                    if (rootState.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS)) {
                        rootState = rootState.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS,
                            dir.getAxis());
                    }
                    trunkSetter.accept(rootPos.immutable(), rootState);
                }
            }
        }

        int swayX = 0;
        int swayZ = 0;
        List<BlockPos> trunkPath = new ArrayList<>(treeHeight);

        for (int y = 0; y < treeHeight; y++) {
            if (y > 1 && random.nextFloat() < 0.18f) {
                swayX = Mth.clamp(swayX + random.nextInt(3) - 1, -1, 1);
            }
            if (y > 1 && random.nextFloat() < 0.18f) {
                swayZ = Mth.clamp(swayZ + random.nextInt(3) - 1, -1, 1);
            }

            pos.set(origin.getX() + swayX, origin.getY() + y, origin.getZ() + swayZ);
            placeLog(level, trunkSetter, random, pos, config);
            trunkPath.add(pos.immutable());
        }

        // 4–5 strong primary limbs, concentrated toward the crown.
        int branchCount = 3 + (random.nextFloat() < 0.28f ? 1 : 0);
        int minBranchY = Math.max(6, treeHeight - 7);

        for (int i = 0; i < branchCount; i++) {
            int y = minBranchY + random.nextInt(Math.max(1, treeHeight - minBranchY));
            BlockPos start = trunkPath.get(Math.min(y, trunkPath.size() - 1));

            int angle = (i * 360 / branchCount) + random.nextInt(45) - 22;
            int length = 3 + random.nextInt(2);
            boolean upward = random.nextFloat() < 0.58f;

            foliage.addAll(placeBranch(
                level, trunkSetter, random, config, start, angle, length, upward, true
            ));
        }

        foliage.add(new FoliagePlacer.FoliageAttachment(
            trunkPath.get(trunkPath.size() - 1), 0, false
        ));

        return foliage;
    }

    private List<FoliagePlacer.FoliageAttachment> placeBranch(
        WorldGenLevel level,
        BiConsumer<BlockPos, BlockState> trunkSetter,
        RandomSource random,
        TreeConfiguration config,
        BlockPos start,
        int angle,
        int length,
        boolean upward,
        boolean canFork
    ) {
        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        BlockPos.MutableBlockPos p = start.mutable();

        double radians = Math.toRadians(angle);
        double dirX = Math.cos(radians);
        double dirZ = Math.sin(radians);

        int lastX = p.getX();
        int lastZ = p.getZ();

        for (int step = 0; step < length; step++) {
            if (random.nextFloat() < 0.30f) {
                radians += (random.nextFloat() - 0.5f) * 0.24;
                dirX = Math.cos(radians);
                dirZ = Math.sin(radians);
            }

            int nextX = start.getX() + (int)Math.round(dirX * (step + 1));
            int nextZ = start.getZ() + (int)Math.round(dirZ * (step + 1));
            int nextY = start.getY() + (upward
                ? (int)Math.round((step + 1) * 0.20)
                : (int)Math.round((step + 1) * 0.05));

            p.set(nextX, nextY, nextZ);
            placeLogIfFree(level, trunkSetter, random, p, config);

            lastX = p.getX();
            lastZ = p.getZ();

            // Make the first 1–2 branch blocks visibly heavier.
            if (step < 2 && random.nextFloat() < 0.75f) {
                Direction side = random.nextBoolean() ? Direction.EAST : Direction.NORTH;
                BlockPos.MutableBlockPos sidePos =
                    new BlockPos.MutableBlockPos(p.getX(), p.getY(), p.getZ());
                sidePos.move(side);
                placeLogIfFree(level, trunkSetter, random, sidePos, config);
            }
        }

        BlockPos end = p.immutable();
        attachments.add(new FoliagePlacer.FoliageAttachment(end, 0, false));

        if (canFork && length >= 5 && random.nextFloat() < 0.42f) {
            int forkAngle = angle + (random.nextBoolean() ? 42 : -42);
            attachments.addAll(placeBranch(
                level, trunkSetter, random, config, end,
                forkAngle, 2 + random.nextInt(2), true, false
            ));
        }

        return attachments;
    }
}
