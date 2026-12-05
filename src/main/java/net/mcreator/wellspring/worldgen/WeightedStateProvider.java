package net.mcreator.wellspring.worldgen;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType;

/**
 * 26.3 removed minecraft:weighted_state_provider from vanilla BlockStateProviderType.
 * Restores the exact NeoForge JSON schema: {"type":"wellspring:weighted_state_provider","entries":[{"data":BlockState,"weight":int}, ...]}.
 */
public final class WeightedStateProvider extends BlockStateProvider {
	public record Entry(BlockState data, int weight) {
		public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				BlockState.CODEC.fieldOf("data").forGetter(Entry::data),
				Codec.INT.fieldOf("weight").forGetter(Entry::weight)
		).apply(instance, Entry::new));
	}

	public static final Codec<WeightedStateProvider> CODEC = Entry.CODEC.listOf().fieldOf("entries").codec()
			.xmap(WeightedStateProvider::new, provider -> provider.entries);
	public static final BlockStateProviderType<WeightedStateProvider> TYPE = new BlockStateProviderType<>(CODEC);

	private final List<Entry> entries;
	private final int totalWeight;

	public WeightedStateProvider(List<Entry> entries) {
		if (entries.isEmpty()) {
			throw new IllegalArgumentException("weighted_state_provider requires at least one entry");
		}
		int sum = 0;
		for (Entry entry : entries) {
			if (entry.weight() <= 0) {
				throw new IllegalArgumentException("weight must be positive");
			}
			sum += entry.weight();
		}
		this.entries = List.copyOf(entries);
		this.totalWeight = sum;
	}

	@Override
	protected BlockStateProviderType<?> type() {
		return TYPE;
	}

	@Override
	public BlockState getState(RandomSource random, BlockPos pos) {
		int roll = random.nextInt(this.totalWeight);
		for (Entry entry : this.entries) {
			roll -= entry.weight();
			if (roll < 0) {
				return entry.data();
			}
		}
		return this.entries.getLast().data();
	}
}
