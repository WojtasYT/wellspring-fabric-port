package net.mcreator.wellspring.world.features.treedecorators;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.mcreator.wellspring.init.WellspringModBlocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Pnacza SIFTWOODVINE zwisajace POD lisciem: lancuch zaczyna sie w bloku bezposrednio pod lisciem (gdy tam jest powietrze) i schodzi w dol.
 * Nie ma pnaczy przy pniu ani obok lisci - bez liscia nad soba pnacze sie nie pojawia.
 */
@EventBusSubscriber
public class HangingVineDecorator extends TreeDecorator {
    public static final MapCodec<HangingVineDecorator> CODEC = MapCodec.unit(HangingVineDecorator::new);
    public static final TreeDecoratorType<HangingVineDecorator> DECORATOR_TYPE = new TreeDecoratorType<>(CODEC);

    private static final float CHANCE = 0.07f; // szansa na lancuch pod kazdym lisciem, ktory ma pod soba powietrze
    private static final int MIN_LEN = 2;
    private static final int MAX_LEN = 6;

    @SubscribeEvent
    public static void registerTreeDecorator(RegisterEvent event) {
        event.register(Registries.TREE_DECORATOR_TYPE, Identifier.parse("wellspring:hanging_vine_decorator"), () -> DECORATOR_TYPE);
    }

    @Override
    protected TreeDecoratorType<?> type() {
        return DECORATOR_TYPE;
    }

    @Override
    public void place(TreeDecorator.Context context) {
        RandomSource random = context.random();
        context.leaves().forEach(leaf -> {
            BlockPos below = leaf.below();
            if (!context.isAir(below)) return;
            if (random.nextFloat() >= CHANCE) return;
            Direction face = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            int length = MIN_LEN + random.nextInt(MAX_LEN - MIN_LEN + 1);
            BlockPos.MutableBlockPos p = below.mutable();
            for (int i = 0; i < length && context.isAir(p); i++, p.move(Direction.DOWN)) {
                context.setBlock(p, oriented(WellspringModBlocks.SIFTWOODVINE.get().defaultBlockState(), face));
            }
        });
    }

    @SuppressWarnings("deprecation")
    private static BlockState oriented(BlockState blockstate, Direction direction) {
        return switch (direction) {
            case SOUTH -> blockstate.rotate(Rotation.CLOCKWISE_180);
            case EAST -> blockstate.rotate(Rotation.CLOCKWISE_90);
            case WEST -> blockstate.rotate(Rotation.COUNTERCLOCKWISE_90);
            default -> blockstate;
        };
    }
}
