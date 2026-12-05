package net.mcreator.wellspring.world.features.foliageplacers;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.mcreator.wellspring.world.features.trunkplacers.RoseateTrunkPlacer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Korona: prawie kwadratowa (|dx|^3+|dz|^3), 4 warstwy (dach + 2 pelne + dolna z dziurami), wokol krawedzi gesta KURTYNA zwisajacych lisci
 * o nierownej dlugosci (spokojna zmiennosc + losowosc, postrzepione konce), pojedyncze zwisy takze w srodku. Promien i dlugosc kurtyn rosna z wysokoscia drzewa.
 */
@EventBusSubscriber
public class RoseateFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<RoseateFoliagePlacer> CODEC = MapCodec.unit(RoseateFoliagePlacer::new);
    public static final FoliagePlacerType<RoseateFoliagePlacer> FOLIAGE_PLACER_TYPE = new FoliagePlacerType<>(CODEC);

    public RoseateFoliagePlacer() {
        super(ConstantInt.of(2), ConstantInt.of(0));
    }

    @SubscribeEvent
    public static void registerFoliagePlacer(RegisterEvent event) {
        event.register(Registries.FOLIAGE_PLACER_TYPE, Identifier.parse("wellspring:roseate_foliage_placer"), () -> FOLIAGE_PLACER_TYPE);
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
        BlockPos top = attachment.pos();
        int r = RoseateTrunkPlacer.crownRadius(treeHeight);
        if (random.nextFloat() < 0.30f) r++;
        if (random.nextFloat() < 0.20f) r--;
        r = Mth.clamp(r, 4, 10);
        double phase = random.nextDouble() * Math.PI * 2.0;

        // Dach, dwie pelne warstwy, dolna warstwa z dziurami (widac pien i pnacza od spodu).
        placeSquareLayer(level, foliageSetter, random, config, top.above(2), r - 2.6, 0.08f, phase);
        placeSquareLayer(level, foliageSetter, random, config, top.above(1), r - 1.0, 0.06f, phase);
        placeSquareLayer(level, foliageSetter, random, config, top, r, 0.05f, phase);
        placeSquareLayer(level, foliageSetter, random, config, top.below(1), r - 0.4, 0.30f, phase);

        // 1-3 garby na dachu = rozne sylwetki.
        int bumps = random.nextInt(3) + 1;
        int span = Math.max(1, r - 3);
        for (int i = 0; i < bumps; i++) {
            int bx = random.nextInt(2 * span + 1) - span;
            int bz = random.nextInt(2 * span + 1) - span;
            placeSquareLayer(level, foliageSetter, random, config, top.offset(bx, 3, bz), 1.4 + random.nextInt(2), 0.05f, phase);
        }

        addCurtains(level, foliageSetter, random, config, top, treeHeight, r);
    }

    private double squareDist(int dx, int dz) {
        return Math.cbrt(Math.abs((double) dx * dx * dx) + Math.abs((double) dz * dz * dz));
    }

    private void placeSquareLayer(
        WorldGenLevel level, FoliageSetter foliageSetter, RandomSource random, TreeConfiguration config,
        BlockPos center, double radius, float innerHole, double phase
    ) {
        int ir = (int) Math.ceil(radius + 1.0);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -ir; dx <= ir; dx++) {
            for (int dz = -ir; dz <= ir; dz++) {
                double d = squareDist(dx, dz);
                double edge = radius + 0.3 + Math.sin((dx * 1.7 + dz) * 0.9 + phase) * 0.35 + Math.cos((dz * 1.3 - dx) * 0.8 + phase) * 0.30;
                if (d > edge) continue;
                if (d < radius - 2.0 && random.nextFloat() < innerHole) continue;
                pos.setWithOffset(center, dx, 0, dz);
                tryPlaceLeaf(level, foliageSetter, random, config, pos);
            }
        }
    }

    private void addCurtains(
        WorldGenLevel level, FoliageSetter foliageSetter, RandomSource random, TreeConfiguration config,
        BlockPos top, int treeHeight, int r
    ) {
        int lMax = Math.max(3, Math.round(0.32f * treeHeight));
        double p1 = random.nextDouble() * Math.PI * 2.0;
        double p2 = random.nextDouble() * Math.PI * 2.0;
        int ir = r + 2;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -ir; dx <= ir; dx++) {
            for (int dz = -ir; dz <= ir; dz++) {
                double d = squareDist(dx, dz);
                boolean outer = d >= r - 1.7 && d <= r + 0.5;
                boolean inner = d < r - 1.7;
                float chance = outer ? 0.70f : (inner ? 0.05f : 0.0f);
                if (chance <= 0.0f || random.nextFloat() >= chance) continue;

                p.set(top.getX() + dx, top.getY() - 1, top.getZ() + dz);
                if (!foliageSetter.isSet(p)) continue; // kurtyna tylko pod istniejacym lisciem

                double f = 0.5 + 0.34 * Math.sin(dx * 0.8 + dz * 0.4 + p1) + 0.16 * Math.cos(dz * 1.2 - dx * 0.6 + p2) + (random.nextDouble() - 0.5) * 0.30;
                f = Mth.clamp(f, 0.0, 1.0);
                int len = outer ? 1 + (int) Math.round(f * lMax) : 1 + random.nextInt(Math.max(1, lMax / 2));
                for (int i = 1; i <= len; i++) {
                    if (i > 1 && random.nextFloat() > 0.94f) break;
                    p.set(top.getX() + dx, top.getY() - 1 - i, top.getZ() + dz);
                    if (!tryPlaceLeaf(level, foliageSetter, random, config, p)) break;
                }
            }
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int treeHeight, TreeConfiguration config) {
        return 4;
    }

    @Override
    public int foliageRadius(RandomSource random, int trunkHeight) {
        return 4;
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int currentRadius, boolean doubleTrunk) {
        return false;
    }
}
