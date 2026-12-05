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

	private static void onChunkLoad(ServerLevel level, LevelChunk chunk, boolean generated) {
		ChunkPos cp = chunk.getPos();
		BlockPos center = cp.getMiddleBlockPosition(60);
		if (!level.structureManager().getStructureWithPieceAt(center, holder -> holder.is(END_CITY)).isValid()) {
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