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

		StructureStart cityStart = serverLevel.structureManager().getStructureWithPieceAt(clickedPos, holder -> holder.is(ANCIENT_CITY));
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
		if (block == Blocks.WOOL.blue()) return 0;
		if (block == Blocks.WOOL.pink()) return 1;
		if (block == Blocks.WOOL.cyan()) return 2;
		if (block == Blocks.WOOL.purple()) return 3;
		if (block == Blocks.WOOL.magenta()) return 4;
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
				net.minecraft.resources.Identifier.fromNamespaceAndPath("wellspring", "ancient_city_puzzles"),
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
