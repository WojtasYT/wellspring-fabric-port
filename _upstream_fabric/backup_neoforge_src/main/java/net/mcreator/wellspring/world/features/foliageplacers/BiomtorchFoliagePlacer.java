package net.mcreator.wellspring.world.features.foliageplacers;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber
public class BiomtorchFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<BiomtorchFoliagePlacer> CODEC =
        MapCodec.unit(BiomtorchFoliagePlacer::new);

    public static final FoliagePlacerType<BiomtorchFoliagePlacer> FOLIAGE_PLACER_TYPE =
        new FoliagePlacerType<>(CODEC);

    public BiomtorchFoliagePlacer() {
        super(ConstantInt.of(2), ConstantInt.of(0));
    }

    @SubscribeEvent
    public static void registerFoliagePlacer(RegisterEvent event) {
        event.register(
            Registries.FOLIAGE_PLACER_TYPE,
            Identifier.parse("wellspring:biomtorch_foliage_placer"),
            () -> FOLIAGE_PLACER_TYPE
        );
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return FOLIAGE_PLACER_TYPE;
    }

    @Override
    protected void createFoliage(
        WorldGenLevel level,
        FoliageSetter foliageSetter,
        RandomSource random,
        TreeConfiguration config,
        int treeHeight,
        FoliageAttachment attachment,
        int foliageHeight,
        int leafRadius,
        int offset
    ) {
        BlockPos origin = attachment.pos();
        int radius = Math.max(2, leafRadius);

        // Three main, broad "shelves" instead of four dense layers.
        placeLayer(level, foliageSetter, random, config, origin, Math.max(1, radius - 1), 0, 0.20f);
        placeLayer(level, foliageSetter, random, config, origin.below(), radius, 0, 0.18f);
        if (random.nextFloat() < 0.55f) {
            placeLayer(level, foliageSetter, random, config, origin.below(2), Math.max(1, radius - 2), 0, 0.25f);
        }

        if (random.nextFloat() < 0.42f) {
            addEdgeChunks(level, foliageSetter, random, config, origin.below(), radius);
        }

        addHangingCurtains(level, foliageSetter, random, config, origin.below(2), radius);
    }

    private void placeLayer(
        WorldGenLevel level,
        FoliageSetter foliageSetter,
        RandomSource random,
        TreeConfiguration config,
        BlockPos center,
        int radius,
        int y,
        float holeChance
    ) {
        int r = Math.max(1, radius);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double distance = Math.sqrt(dx * dx + dz * dz);

                double edge =
                    r + 0.25
                    + Math.sin((dx * 1.7 + dz) * 0.9) * 0.38
                    + Math.cos((dz * 1.3 - dx) * 0.8) * 0.30;

                if (distance > edge) continue;

                boolean inner = distance < r - 1;
                if (inner && random.nextFloat() < holeChance) continue;

                pos.setWithOffset(center, dx, y, dz);
                tryPlaceLeaf(level, foliageSetter, random, config, pos);
            }
        }
    }

    private void addEdgeChunks(
        WorldGenLevel level,
        FoliageSetter foliageSetter,
        RandomSource random,
        TreeConfiguration config,
        BlockPos center,
        int radius
    ) {
        int chunks = 1 + random.nextInt(2);

        for (int i = 0; i < chunks; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            int distance = Math.max(2, radius - 1);

            int x = center.getX() + (int)Math.round(Math.cos(angle) * distance);
            int z = center.getZ() + (int)Math.round(Math.sin(angle) * distance);

            placeLayer(
                level, foliageSetter, random, config,
                new BlockPos(x, center.getY(), z),
                1 + random.nextInt(2), 0, 0.22f
            );
        }
    }

    private void addHangingCurtains(
        WorldGenLevel level,
        FoliageSetter foliageSetter,
        RandomSource random,
        TreeConfiguration config,
        BlockPos center,
        int radius
    ) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (distance < radius - 0.7 || distance > radius + 0.6) continue;

                p.setWithOffset(center, dx, 0, dz);
                if (!foliageSetter.isSet(p)) continue;
                if (random.nextFloat() > 0.055f) continue;

                int length = 1 + random.nextInt(4);

                for (int i = 1; i <= length; i++) {
                    p.setWithOffset(center, dx, -i, dz);

                    float continueChance = i == 1 ? 0.88f : 0.74f;
                    if (random.nextFloat() > continueChance) break;

                    if (!tryPlaceLeaf(level, foliageSetter, random, config, p)) break;

                    if (i >= 2 && random.nextFloat() < 0.07f) {
                        Direction side = random.nextBoolean() ? Direction.EAST : Direction.WEST;
                        BlockPos sidePos = p.relative(side);
                        tryPlaceLeaf(level, foliageSetter, random, config, sidePos);
                    }
                }
            }
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int treeHeight, TreeConfiguration config) {
        return 2;
    }

    @Override
    public int foliageRadius(RandomSource random, int trunkHeight) {
        return 2 + (random.nextFloat() < 0.35f ? 1 : 0);
    }

    @Override
    protected boolean shouldSkipLocation(
        RandomSource random, int dx, int y, int dz, int currentRadius, boolean doubleTrunk
    ) {
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance > currentRadius + 0.30) return true;
        if (distance < currentRadius - 1) return random.nextFloat() < 0.06f;
        return random.nextFloat() < 0.11f;
    }
}
