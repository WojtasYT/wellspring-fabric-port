package net.mcreator.wellspring.world.features.trunkplacers;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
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
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Pien duzych, prawie kwadratowych drzew roseatebarrens. Wysokosc 9..21 (rozklad trojkatny: ok. 20% male, ok. 60% srednie, ok. 20% duze),
 * gruba podstawa (3x3 dla duzych, 2x2 dla pozostalych), srodek 2x2, gora 1x1, lekkie wychylenie, kilka krotkich konarow pod korona.
 * Korona: RoseateFoliagePlacer (wspolna formula promienia: crownRadius).
 */
@EventBusSubscriber
public class RoseateTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<RoseateTrunkPlacer> CODEC = MapCodec.unit(RoseateTrunkPlacer::new);
    public static final TrunkPlacerType<RoseateTrunkPlacer> TRUNK_PLACER_TYPE = new TrunkPlacerType<>(CODEC);

    public RoseateTrunkPlacer() {
        super(9, 7, 5);
    }

    @SubscribeEvent
    public static void registerTrunkPlacer(RegisterEvent event) {
        event.register(Registries.TRUNK_PLACER_TYPE, Identifier.parse("wellspring:roseate_trunk_placer"), () -> TRUNK_PLACER_TYPE);
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return TRUNK_PLACER_TYPE;
    }

    /** Bazowy promien korony z wysokosci drzewa (wspolny dla pnia i listowia). */
    public static int crownRadius(int treeHeight) {
        return Mth.clamp(Math.round(0.34f * treeHeight + 1.5f), 4, 9);
    }

    private static int[][] footprint(int w) {
        if (w >= 3) {
            return new int[][]{{-1, -1}, {0, -1}, {1, -1}, {-1, 0}, {0, 0}, {1, 0}, {-1, 1}, {0, 1}, {1, 1}};
        }
        if (w == 2) {
            return new int[][]{{0, 0}, {1, 0}, {0, 1}, {1, 1}};
        }
        return new int[][]{{0, 0}};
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
        int h = treeHeight;
        int baseW = h >= 18 ? 3 : 2;
        int flare = Math.max(2, Math.round(h * 0.2f));
        int midTop = h >= 13 ? Math.round(h * 0.55f) : 0;

        for (int[] o : footprint(baseW)) {
            placeBelowTrunkBlock(level, trunkSetter, random, origin.offset(o[0], -1, o[1]), config);
        }

        int swayX = 0;
        int swayZ = 0;
        List<BlockPos> path = new ArrayList<>(h);
        BlockPos.MutableBlockPos mp = new BlockPos.MutableBlockPos(); // placeLogIfFree w 26.1 przyjmuje MutableBlockPos
        for (int y = 0; y < h; y++) {
            if (y > 3 && random.nextFloat() < 0.12f) {
                swayX = Mth.clamp(swayX + random.nextInt(3) - 1, -1, 1);
            }
            if (y > 3 && random.nextFloat() < 0.12f) {
                swayZ = Mth.clamp(swayZ + random.nextInt(3) - 1, -1, 1);
            }
            BlockPos center = origin.offset(swayX, y, swayZ);
            int w = y < flare ? baseW : (y < midTop ? 2 : 1);
            for (int[] o : footprint(w)) {
                mp.set(center.getX() + o[0], center.getY(), center.getZ() + o[1]);
                placeLogIfFree(level, trunkSetter, random, mp, config);
            }
            path.add(center);
        }

        // Krotkie konary pod korona (glownie ukryte w listowiu), zeby korona miala "oparcie".
        int crown = crownRadius(h);
        int limbs = 4 + (crown >= 7 ? 2 : 0);
        for (int i = 0; i < limbs; i++) {
            double angle = Math.toRadians(i * 360.0 / limbs + random.nextInt(37) - 18);
            int len = Math.max(2, Math.round(crown * 0.5f) + random.nextInt(2));
            BlockPos start = path.get(Math.max(0, h - 2 - random.nextInt(2)));
            for (int step = 1; step <= len; step++) {
                int x = start.getX() + (int) Math.round(Math.cos(angle) * step);
                int z = start.getZ() + (int) Math.round(Math.sin(angle) * step);
                mp.set(x, start.getY() + step / 3, z);
                placeLogIfFree(level, trunkSetter, random, mp, config);
            }
        }

        foliage.add(new FoliagePlacer.FoliageAttachment(path.get(path.size() - 1), 0, false));
        return foliage;
    }
}
