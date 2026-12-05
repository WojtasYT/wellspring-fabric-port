package net.mcreator.wellspring.vault;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.server.MinecraftServer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Umieszczanie skarbcow w nowo wygenerowanych chunkach (ServerChunkEvents.CHUNK_LOAD z generated=true, przetwarzane w END_SERVER_TICK na watku serwera):
 *  1) ZNACZNIKI z szablonow .nbt (minecraft:observer z kierunkiem) -> prawdziwy skarbiec: w Netherze bastionvault, w pozostalych wymiarach ancientvault
 *     (nazwa bloku jest odnajdywana w rejestrze przez VaultIds, wiec nie trzeba jej znac);
 *  2) Nether Fortress: obok KAZDEJ skrzyni nalezacej do fortecy stawiany jest fortressvault;
 *  3) Jungle Temple: JEDEN junglevault obok najnizszej skrzyni swiatyni (skarbiec), gdy wszystkie chunki swiatyni sa zaladowane.
 * Skarbiec trafia na wolne pole obok skrzyni (na lewo/prawo, potem skosem z przodu, na koncu z tylu), z litym podlozem, zwrocony tak jak skrzynia.
 */
public class VaultPlacer {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final int CHUNKS_PER_TICK = 3;
	private static final int TEMPLE_RETRY_TICKS = 20;
	private static final int TEMPLE_GIVE_UP_TICKS = 12000; // 10 minut oczekiwania na zaladowanie wszystkich chunkow swiatyni

	private record ChunkJob(ServerLevel level, int cx, int cz) {
	}

	private static final class TempleJob {
		final ServerLevel level;
		final Structure structure;
		final BoundingBox box;
		long next;
		final long deadline;

		TempleJob(ServerLevel level, Structure structure, BoundingBox box, long now) {
			this.level = level;
			this.structure = structure;
			this.box = box;
			this.next = now;
			this.deadline = now + TEMPLE_GIVE_UP_TICKS;
		}
	}

	private static final ConcurrentLinkedQueue<ChunkJob> CHUNKS = new ConcurrentLinkedQueue<>();
	private static final List<TempleJob> TEMPLES = new ArrayList<>();
	private static final Set<String> SEEN_TYPES = new HashSet<>();
	private static long currentTick = 0;

	private static boolean initialized = false;

	public static void init() {
		if (initialized)
			return;
		initialized = true;
		ServerChunkEvents.CHUNK_LOAD.register((level, chunk, generated) -> {
			if (generated)
				CHUNKS.add(new ChunkJob(level, chunk.getPos().x(), chunk.getPos().z()));
		});
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			CHUNKS.clear();
			TEMPLES.clear();
			SEEN_TYPES.clear();
		});
		ServerTickEvents.END_SERVER_TICK.register(VaultPlacer::onServerTick);
	}

	private static void onServerTick(MinecraftServer server) {
		currentTick = server.getTickCount();
		VaultIds.logOnce();
		int n = 0;
		ChunkJob job;
		while (n < CHUNKS_PER_TICK && (job = CHUNKS.poll()) != null) {
			n++;
			try {
				processChunk(job);
			} catch (RuntimeException e) {
				LOGGER.error("[VaultPlacer] blad przetwarzania chunka {},{}", job.cx(), job.cz(), e);
			}
		}
		if (!TEMPLES.isEmpty())
			tickTemples();
	}

	// ---- chunk ----
	private static void processChunk(ChunkJob job) {
		ServerLevel level = job.level();
		if (!level.hasChunk(job.cx(), job.cz()))
			return;
		LevelChunk chunk = level.getChunk(job.cx(), job.cz());
		replaceMarkers(level, chunk);
		handleStructures(level, chunk);
	}

	private static void replaceMarkers(ServerLevel level, LevelChunk chunk) {
		LevelChunkSection[] sections = chunk.getSections();
		int minSec = chunk.getMinSectionY();
		int ox = chunk.getPos().getMinBlockX();
		int oz = chunk.getPos().getMinBlockZ();
		for (int i = 0; i < sections.length; i++) {
			LevelChunkSection sec = sections[i];
			if (sec == null || sec.hasOnlyAir() || !sec.maybeHas(s -> s.is(Blocks.OBSERVER)))
				continue;
			int baseY = (minSec + i) << 4;
			List<BlockPos> found = new ArrayList<>();
			for (int x = 0; x < 16; x++)
				for (int y = 0; y < 16; y++)
					for (int z = 0; z < 16; z++)
						if (sec.getBlockState(x, y, z).is(Blocks.OBSERVER))
							found.add(new BlockPos(ox + x, baseY + y, oz + z));
			for (BlockPos p : found)
				replaceMarker(level, p);
		}
	}

	private static void replaceMarker(ServerLevel level, BlockPos p) {
		BlockState marker = level.getBlockState(p);
		String kind = level.dimension() == Level.NETHER ? "bastion" : "ancient";
		Block vault = VaultIds.block(kind);
		if (vault == null) {
			LOGGER.warn("[VaultPlacer] brak bloku skarbca '{}' w rejestrze - znacznik na {} usuniety", kind, p.toShortString());
			level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			return;
		}
		Direction face = marker.getValue(BlockStateProperties.FACING);
		level.setBlock(p, withFacing(vault.defaultBlockState(), face), Block.UPDATE_ALL);
		LOGGER.info("[VaultPlacer] {}vault ustawiony z znacznika na {} (facing {})", kind, p.toShortString(), face.getName());
	}

	private static String typeId(Structure s) {
		return String.valueOf(BuiltInRegistries.STRUCTURE_TYPE.getKey(s.type()));
	}

	private static void handleStructures(ServerLevel level, LevelChunk chunk) {
		List<Structure> fortresses = new ArrayList<>();
		for (Structure s : chunk.getAllReferences().keySet()) {
			String id = typeId(s);
			if (SEEN_TYPES.size() < 60 && SEEN_TYPES.add(id))
				LOGGER.info("[VaultPlacer] typ struktury w nowym chunku: {}", id);
			if (id.contains("fortress"))
				fortresses.add(s);
		}
		for (Map.Entry<Structure, StructureStart> e : chunk.getAllStarts().entrySet()) {
			if (typeId(e.getKey()).contains("jungle"))
				TEMPLES.add(new TempleJob(level, e.getKey(), e.getValue().getBoundingBox(), currentTick));
		}
		if (fortresses.isEmpty())
			return;
		int placed = 0;
		for (BlockPos pos : new ArrayList<>(chunk.getBlockEntities().keySet())) {
			if (!level.getBlockState(pos).is(Blocks.CHEST))
				continue;
			boolean inFortress = false;
			for (Structure s : fortresses)
				if (level.structureManager().getStructureWithPieceAt(pos, HolderSet.direct(level.registryAccess().lookupOrThrow(Registries.STRUCTURE).wrapAsHolder(s))).isValid()) {
					inFortress = true;
					break;
				}
			if (inFortress && placeBeside(level, pos, "fortress"))
				placed++;
		}
		if (placed > 0)
			LOGGER.info("[VaultPlacer] fortress: {} skarbcow w chunku {},{}", placed, chunk.getPos().getMinBlockX() >> 4, chunk.getPos().getMinBlockZ() >> 4);
	}

	// ---- Jungle Temple ----
	private static void tickTemples() {
		Iterator<TempleJob> it = TEMPLES.iterator();
		while (it.hasNext()) {
			TempleJob t = it.next();
			if (t.next > currentTick)
				continue;
			t.next = currentTick + TEMPLE_RETRY_TICKS;
			if (currentTick > t.deadline) {
				LOGGER.warn("[VaultPlacer] jungle temple: nie zaladowano wszystkich chunkow na czas - bez skarbca ({})", t.box);
				it.remove();
				continue;
			}
			if (tryTemple(t))
				it.remove();
		}
	}

	private static boolean tryTemple(TempleJob t) {
		ServerLevel level = t.level;
		BoundingBox box = t.box;
		for (int cx = box.minX() >> 4; cx <= box.maxX() >> 4; cx++)
			for (int cz = box.minZ() >> 4; cz <= box.maxZ() >> 4; cz++)
				if (!level.hasChunk(cx, cz))
					return false; // czekamy az chunki swiatyni beda zaladowane
		BlockPos lowest = null;
		for (int cx = box.minX() >> 4; cx <= box.maxX() >> 4; cx++) {
			for (int cz = box.minZ() >> 4; cz <= box.maxZ() >> 4; cz++) {
				LevelChunk c = level.getChunk(cx, cz);
				for (BlockPos pos : new ArrayList<>(c.getBlockEntities().keySet())) {
					if (!box.isInside(pos) || !level.getBlockState(pos).is(Blocks.CHEST))
						continue;
					if (!level.structureManager().getStructureWithPieceAt(pos, HolderSet.direct(level.registryAccess().lookupOrThrow(Registries.STRUCTURE).wrapAsHolder(t.structure))).isValid())
						continue;
					if (lowest == null || pos.getY() < lowest.getY() || (pos.getY() == lowest.getY() && (pos.getX() < lowest.getX() || (pos.getX() == lowest.getX() && pos.getZ() < lowest.getZ()))))
						lowest = pos.immutable();
				}
			}
		}
		if (lowest == null) {
			LOGGER.warn("[VaultPlacer] jungle temple {}: nie znaleziono skrzyni - bez skarbca", box);
			return true;
		}
		boolean ok = placeBeside(level, lowest, "jungle");
		LOGGER.info("[VaultPlacer] jungle temple: skarbiec obok skrzyni {} -> {}", lowest.toShortString(), ok ? "OK" : "BRAK WOLNEGO MIEJSCA");
		return true;
	}

	// ---- wspolne ----
	/** Stawia skarbiec danego rodzaju obok skrzyni (idempotentnie). */
	private static boolean placeBeside(ServerLevel level, BlockPos chest, String kind) {
		Block vault = VaultIds.block(kind);
		if (vault == null) {
			LOGGER.warn("[VaultPlacer] brak bloku skarbca '{}' w rejestrze", kind);
			return false;
		}
		BlockState chestState = level.getBlockState(chest);
		Direction f = chestState.getValue(ChestBlock.FACING);
		for (Direction d : Direction.Plane.HORIZONTAL)
			if (level.getBlockState(chest.relative(d)).is(vault))
				return true; // juz jest
		List<BlockPos> cand = new ArrayList<>();
		cand.add(chest.relative(f.getClockWise()));
		cand.add(chest.relative(f.getCounterClockWise()));
		cand.add(chest.relative(f.getClockWise()).relative(f));
		cand.add(chest.relative(f.getCounterClockWise()).relative(f));
		cand.add(chest.relative(f.getOpposite()));
		for (BlockPos p : cand) {
			if (!level.hasChunkAt(p) || !canHold(level, p))
				continue;
			level.setBlock(p, withFacing(vault.defaultBlockState(), f), Block.UPDATE_ALL);
			LOGGER.info("[VaultPlacer] {}vault obok skrzyni {} -> {}", kind, chest.toShortString(), p.toShortString());
			return true;
		}
		return false;
	}

	private static boolean canHold(ServerLevel level, BlockPos p) {
		if (!level.getBlockState(p).isAir())
			return false;
		BlockPos below = p.below();
		return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
	}

	private static BlockState withFacing(BlockState state, Direction dir) {
		for (Property<?> p : state.getProperties())
			if (p.getName().equals("facing"))
				return setByName(state, p, dir.getName());
		return state;
	}

	private static <T extends Comparable<T>> BlockState setByName(BlockState state, Property<T> property, String name) {
		return property.getValue(name).map(v -> state.setValue(property, v)).orElse(state);
	}
}
