package net.mcreator.wellspring.puzzle;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;

import net.mcreator.wellspring.WellspringMod;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.RandomSource;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.mcreator.wellspring.init.WellspringModBlocks;
import net.mcreator.wellspring.init.WellspringModParticleTypes;
import net.mcreator.wellspring.init.WellspringModSounds;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * Zagadka portalu w Ancient City.
 * 5 noteblockow na chiseled_deepslate w linii (os X lub Z), co SPACING blokow, od lewej do prawej
 * (patrzac na portal): czerwony, zolty, zielony, niebieski, fioletowy.
 * Po ulozeniu: reinforced_deepslate ramy znika (odslaniajac wellspring:chiseledrama schowane w scianie tuz za ramka, z szablonu struktury),
 * w chwili ulozenia startuje muzyka (35 s), po CHARGE_TICKS (14 s) portal sie odpala od ramy do srodka w FILL_TICKS (wypelnienie wellspring:thesift_portal).
 * Podczas ladowania z noteblockow leca czasteczki wellspring:portalnoteblue do ramy: im wiecej noteblockow, tym wiecej i szybciej; po ulozeniu kompletu jeszcze wiecej i subtelnie szybciej.
 * Po ulozeniu kompletu noteblocki sie podswietlaja (blok light nad nimi + iskry), do konca wypelniania portalu.
 * Miejsce na echo golemy: patrz onCharged() / TODO.
 */
public class AncientCityPortalPuzzle {
	private static boolean initialized = false;
	private static final Logger LOGGER = LogUtils.getLogger();
	/** true = diagnostyka w latest.log (szukaj [PortalPuzzle]). */
	private static final boolean DEBUG = true;

	// ---- POKRETLA ----
	private static final int SCAN_H = 12; // zasieg poziomy skanu ramy od srodka sekwencji
	private static final int SCAN_DOWN = 3;
	private static final int SCAN_UP = 16;
	private static final int SPACING = 2; // 2 = jeden wolny blok miedzy noteblockami
	// muzyka openingportalmusic (35 s) startuje w chwili ulozenia kompletu; animacja odpalania portalu w 14. sekundzie muzyki
	private static final int MUSIC_TICKS = 700; // 35 s
	private static final float MUSIC_VOLUME = 2.5f; // >1 zwieksza zasieg slyszalnosci (ok. 16 blokow na 1.0)
	private static final int CHARGE_TICKS = 280; // 14 s od startu muzyki/zniknieca ramy do odpalenia portalu (tu wejda echo golemy)
	private static final int FILL_TICKS = 60; // 3 s wypelniania portalu od ramy do srodka
	private static final int RING_INSET = 0; // chiseledrama siedzi w scianie ZA reinforced, wiec po zniszczeniu reinforced caly otwor (22x8) to wnetrze portalu
	// czasteczka portalnoteblue zyje tylko PARTICLE_LIFETIME ticków (PortalnoteblueParticle.lifetime), wiec lot jest dzielony na "przeskoki" po tyle ticków:
	// kazdy kolejny startuje tam, gdzie poprzedni wygasl. Jesli zmienisz lifetime/gravity w MCreatorze - zmien te 3 stale.
	private static final int PARTICLE_LIFETIME = 10;
	private static final double PARTICLE_DRIFT_SUM = 9.15; // suma 0.98^k (k=0..9): droga czasteczki przez 10 ticków = predkosc * 9.15 (tarcie 0.98)
	private static final double PARTICLE_RISE = 0.22; // o tyle bloku unosi czasteczke gravity=-0.1 w 10 tickach (kompensacja w osi Y)
	// poziomy intensywnosci: indeks 0..4 = 1..5 postawionych noteblockow, indeks 5 = komplet ulozony (ladowanie portalu)
	private static final int[] INTERVAL = {16, 13, 10, 8, 6, 4}; // co ile ticków emiter strzela
	private static final int[] COUNT = {1, 1, 2, 2, 2, 3}; // ile czasteczek naraz
	private static final int[] HOPS = {6, 5, 5, 4, 4, 3}; // ile przeskokow po 10 ticków (6 = 60 ticków lotu = wolno, 3 = 30 = szybciej)
	// SFX po ulozeniu kompletu (ok. 2 s) + swiecenie noteblockow w ich kolorach: peak przez GLOW_HOLD_TICKS (ok. 3 s), potem lagodne wygaszanie do GLOW_REST (nie gasnie calkowicie)
	private static final float SFX_VOLUME = 1.5f;
	private static final int GLOW_PEAK = 15; // poziom bloku light w szczycie (0-15)
	private static final int GLOW_REST = 8; // poziom, do ktorego lagodnie gasnie i na ktorym zostaje do konca muzyki
	private static final int GLOW_HOLD_TICKS = 60; // 3 s pelnego swiatla
	private static final int GLOW_FADE_STEP = 6; // co ile ticków spada o 1 poziom
	// kolory swiecenia (cząsteczki dust RGB) w kolejnosci sequence(): czerwony, zolty, zielony, niebieski, fioletowy
	private static final int[] NOTE_COLORS = {0xFF2A2A, 0xFFD020, 0x30E040, 0x30A0FF, 0xB050FF};
	// Impulsy synchronizowane z openingportalmusic (ticki od startu muzyki), w kolejnosci sequence(): czerwony 8.0 s, zolty 9.5 s, zielony 10.4 s, niebieski 12.4 s, fioletowy 13.6 s.
	// Impuls: start = swiatlo na maks + wiecej czasteczek; po PULSE_RAMP_TICKS (0.5 s) jeszcze wiecej czasteczek przez PULSE_PEAK_TICKS (1.5 s); potem lagodny powrot do GLOW_REST.
	private static final int[] PULSE_AT = {160, 190, 208, 248, 272};
	private static final int PULSE_RAMP_TICKS = 10;
	private static final int PULSE_PEAK_TICKS = 30;
	private static final int PULSE_COUNT_RAMP = 10; // czasteczek na 2 ticki w fazie narastania
	private static final int PULSE_COUNT_PEAK = 22; // czasteczek na 2 ticki w szczycie impulsu
	private static final int STOP_MUSIC_RADIUS = 96; // gracze w tym promieniu od portalu maja wyciszona muzyke tla gry na czas openingportalmusic

	/** Czasteczka nutki lecaca do ramy (MCreator: wellspring:portalnoteblue). */
	private static ParticleOptions noteParticle() {
		return WellspringModParticleTypes.PORTALNOTEBLUE;
	}

	private static void dbg(String m) {
		if (DEBUG)
			LOGGER.info("[PortalPuzzle] {}", m);
	}

	// ---- STAN ----
	private static final class Emitter {
		final ServerLevel level;
		final BlockPos pos;
		final List<Vec3> aims;
		long next;
		boolean boost;

		Emitter(ServerLevel level, BlockPos pos, List<Vec3> aims) {
			this.level = level;
			this.pos = pos;
			this.aims = aims;
		}
	}

	private record Task(long tick, Runnable run) {
	}

	private static final class Highlight {
		final ServerLevel lvl;
		final long st, un;
		final int col;
		long pulseStart = -1; // tick startu impulsu synchronizowanego z muzyka (-1 = brak)

		Highlight(ServerLevel lvl, long st, long un, int col) {
			this.lvl = lvl;
			this.st = st;
			this.un = un;
			this.col = col;
		}

		ServerLevel level() {
			return lvl;
		}

		long start() {
			return st;
		}

		long until() {
			return un;
		}

		int color() {
			return col;
		}
	}

	private static final Map<GlobalPos, Emitter> EMITTERS = new HashMap<>();
	private static final List<Task> TASKS = new ArrayList<>();
	/** podswietlone noteblocki -> tick wygasniecia (iskry) */
	private static final Map<GlobalPos, Highlight> HIGHLIGHTS = new HashMap<>();

	private static void schedule(ServerLevel level, int delay, Runnable r) {
		TASKS.add(new Task(level.getServer().getTickCount() + delay, r));
	}

	public static void init() {
		if (initialized)
			return;
		initialized = true;
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			EMITTERS.clear();
			TASKS.clear();
			HIGHLIGHTS.clear();
		});
		ServerTickEvents.END_SERVER_TICK.register(AncientCityPortalPuzzle::onServerTick);
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			if (level instanceof ServerLevel serverLevel && player.getItemInHand(hand).getItem() instanceof BlockItem blockItem) {
				Block b = blockItem.getBlock();
				for (Block seqBlock : sequence()) {
					if (seqBlock == b) {
						BlockPos targetPos = hitResult.getBlockPos().relative(hitResult.getDirection());
						WellspringMod.queueServerWork(1, () -> onBlockPlaced(serverLevel, targetPos));
						break;
					}
				}
			}
			return InteractionResult.PASS;
		});
	}

	/** Kolejnosc od lewej do prawej (patrzac w strone portalu). */
	private static Block[] sequence() {
		return new Block[]{WellspringModBlocks.NOTEBLOCKCZERWONY, WellspringModBlocks.NOTEBLOCKZOLTY, WellspringModBlocks.NOTEBLOCKZIELONY, WellspringModBlocks.NOTEBLOCKNIEBIESKI,
				WellspringModBlocks.NOTEBLOCKFIOLETOWY};
	}

	// ---- PLACEMENT ----
	private static void onBlockPlaced(ServerLevel level, BlockPos pos) {
		Block placedBlock = level.getBlockState(pos).getBlock();
		boolean ours = false;
		for (Block s : sequence())
			ours |= s == placedBlock;
		if (!ours)
			return;
		dbg("postawiono noteblock " + placedBlock + " na " + pos.toShortString() + ", pod nim: " + level.getBlockState(pos.below()).getBlock());
		if (!isPuzzleBlock(level, pos)) {
			dbg("ODRZUCONO: pod noteblockiem musi byc minecraft:chiseled_deepslate");
			return;
		}
		registerEmitter(level, pos);
		if (!tryAxis(level, pos, Direction.Axis.X))
			tryAxis(level, pos, Direction.Axis.Z);
	}

	private static boolean isPuzzleBlock(ServerLevel level, BlockPos pos) {
		Block b = level.getBlockState(pos).getBlock();
		boolean ours = false;
		for (Block s : sequence()) {
			if (s == b) {
				ours = true;
				break;
			}
		}
		return ours && level.getBlockState(pos.below()).is(Blocks.CHISELED_DEEPSLATE);
	}

	private static boolean tryAxis(ServerLevel level, BlockPos placed, Direction.Axis axis) {
		Direction pos = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
		Direction neg = pos.getOpposite();
		Block[] seq = sequence();
		for (int j = 0; j < 5; j++) {
			BlockPos start = placed.relative(neg, SPACING * j);
			List<BlockPos> window = new ArrayList<>();
			boolean full = true;
			for (int k = 0; k < 5; k++) {
				BlockPos p = start.relative(pos, SPACING * k);
				if (!isPuzzleBlock(level, p)) {
					full = false;
					break;
				}
				window.add(p);
			}
			if (!full)
				continue;
			dbg("os " + axis + ": komplet 5 noteblockow od " + start.toShortString());
			BlockPos center = window.get(2);
			List<BlockPos> frame = new ArrayList<>();
			int side = findPortal(level, center, axis, frame);
			if (side == 0) {
				dbg("ODRZUCONO: nie znaleziono reinforced_deepslate w zasiegu " + SCAN_H);
				continue;
			}
			boolean rightIsPositive = axis == Direction.Axis.X ? side < 0 : side > 0;
			boolean ok = true;
			for (int k = 0; k < 5 && ok; k++) {
				BlockPos p = rightIsPositive ? window.get(k) : window.get(4 - k);
				if (level.getBlockState(p).getBlock() != seq[k])
					ok = false;
			}
			if (!ok) {
				dbg("ODRZUCONO: zla kolejnosc (strona portalu " + side + ")");
				continue;
			}
			onCharged(level, center, frame, window);
			return true;
		}
		return false;
	}

	/** Skan reinforced_deepslate; zwraca znak strony portalu wzgledem linii (0 = brak). W frame tylko bloki po stronie portalu. */
	private static int findPortal(ServerLevel level, BlockPos center, Direction.Axis lineAxis, List<BlockPos> frame) {
		List<BlockPos> all = new ArrayList<>();
		scanReinforced(level, center, all);
		long sum = 0;
		for (BlockPos p : all)
			sum += lineAxis == Direction.Axis.X ? p.getZ() - center.getZ() : p.getX() - center.getX();
		if (all.isEmpty() || sum == 0)
			return 0;
		int side = sum > 0 ? 1 : -1;
		for (BlockPos p : all) {
			int off = lineAxis == Direction.Axis.X ? p.getZ() - center.getZ() : p.getX() - center.getX();
			if (off * side > 0)
				frame.add(p);
		}
		return frame.isEmpty() ? 0 : side;
	}

	private static void scanReinforced(ServerLevel level, BlockPos center, List<BlockPos> out) {
		scanBlock(level, center, Blocks.REINFORCED_DEEPSLATE, out);
	}

	private static void scanBlock(ServerLevel level, BlockPos center, Block block, List<BlockPos> out) {
		for (int dx = -SCAN_H; dx <= SCAN_H; dx++)
			for (int dz = -SCAN_H; dz <= SCAN_H; dz++)
				for (int dy = -SCAN_DOWN; dy <= SCAN_UP; dy++) {
					BlockPos p = center.offset(dx, dy, dz);
					if (level.hasChunkAt(p) && level.getBlockState(p).is(block))
						out.add(p);
				}
	}

	// ---- EMITERY (czasteczki nutek noteblock -> rama) ----
	private static void registerEmitter(ServerLevel level, BlockPos pos) {
		// cel czasteczek: ukryte chiseledrama (jesli brak w zasiegu - rama reinforced)
		List<BlockPos> targets = new ArrayList<>();
		scanBlock(level, pos, WellspringModBlocks.CHISELEDRAMA, targets);
		if (targets.isEmpty())
			scanReinforced(level, pos, targets);
		if (targets.isEmpty())
			return;
		EMITTERS.put(GlobalPos.of(level.dimension(), pos), new Emitter(level, pos, buildAims(targets, pos)));
	}

	/** Punkty docelowe tuz PRZED licem sciany z ramka (od strony noteblockow), zeby czasteczki nie wpadaly w blok/podloge. */
	private static List<Vec3> buildAims(List<BlockPos> targets, BlockPos from) {
		int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE, minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
		for (BlockPos t : targets) {
			minX = Math.min(minX, t.getX());
			maxX = Math.max(maxX, t.getX());
			minY = Math.min(minY, t.getY());
			maxY = Math.max(maxY, t.getY());
			minZ = Math.min(minZ, t.getZ());
			maxZ = Math.max(maxZ, t.getZ());
		}
		boolean planeX = minX == maxX, planeZ = minZ == maxZ;
		List<Vec3> aims = new ArrayList<>();
		for (BlockPos t : targets) {
			double ax = t.getX() + 0.5, ay = t.getY() + 0.5, az = t.getZ() + 0.5;
			if (planeX)
				ax = minX + 0.5 + (from.getX() >= minX ? 1 : -1) * 0.85;
			else if (planeZ)
				az = minZ + 0.5 + (from.getZ() >= minZ ? 1 : -1) * 0.85;
			if (planeX && maxZ - minZ > 3)
				az = Math.max(minZ + 1.3, Math.min(maxZ - 0.3, az)); // nie w sciane po bokach otworu
			if (planeZ && maxX - minX > 3)
				ax = Math.max(minX + 1.3, Math.min(maxX - 0.3, ax));
			if (maxY - minY > 3)
				ay = Math.max(minY + 1.3, Math.min(maxY - 1.3, ay)); // nie w podloge/sufit
			aims.add(new Vec3(ax, ay, az));
		}
		return aims;
	}

	/** 1..5 = liczba postawionych noteblockow w poblizu, 6 = komplet ulozony (ladowanie). */
	private static int intensity(Emitter e) {
		if (e.boost)
			return 6;
		int n = 0;
		for (Emitter o : EMITTERS.values())
			if (o.level == e.level && o.pos.getY() == e.pos.getY() && Math.abs(o.pos.getX() - e.pos.getX()) <= SPACING * 4 && Math.abs(o.pos.getZ() - e.pos.getZ()) <= SPACING * 4)
				n++;
		return Math.max(1, Math.min(5, n));
	}

	/**
	 * Tor lotu. Gdy cel jest wyraznie wyzej niz start (plac pod wieza, rama o ok. 8 blokow wyzej): najpierw prosto w gore (nad sciane wiezy), potem w strone ramy
	 * i przyspieszajac. Inaczej - linia prosta.
	 */
	private static Vec3 pathPoint(Vec3 s, Vec3 a, double t) {
		boolean climb = a.y - s.y > 2.0;
		double yp = climb ? Math.min(1.0, t * 3.0) : t;
		double hp = climb ? t * t * t : t;
		return new Vec3(s.x + (a.x - s.x) * hp, s.y + (a.y - s.y) * yp, s.z + (a.z - s.z) * hp);
	}

	/** Lot nutki start -> aim w HOPS przeskokach po PARTICLE_LIFETIME ticków (czasteczka zyje krotko). */
	private static void launch(ServerLevel level, Vec3 start, Vec3 aim, int hops) {
		for (int h = 0; h < hops; h++) {
			Vec3 p0 = pathPoint(start, aim, (double) h / hops);
			Vec3 p1 = pathPoint(start, aim, (double) (h + 1) / hops);
			final double vx = (p1.x - p0.x) / PARTICLE_DRIFT_SUM;
			final double vy = (p1.y - p0.y - PARTICLE_RISE) / PARTICLE_DRIFT_SUM;
			final double vz = (p1.z - p0.z) / PARTICLE_DRIFT_SUM;
			if (h == 0)
				level.sendParticles(noteParticle(), p0.x, p0.y, p0.z, 0, vx, vy, vz, 1.0);
			else
				schedule(level, h * PARTICLE_LIFETIME, () -> level.sendParticles(noteParticle(), p0.x, p0.y, p0.z, 0, vx, vy, vz, 1.0));
		}
	}

	private static void onServerTick(MinecraftServer server) {
		long now = server.getTickCount();
		// zaplanowane zadania
		if (!TASKS.isEmpty()) {
			List<Task> due = new ArrayList<>();
			for (Task t : TASKS)
				if (t.tick() <= now)
					due.add(t);
			TASKS.removeAll(due);
			for (Task t : due)
				t.run().run();
		}
		tickHighlights(now);
		if (EMITTERS.isEmpty())
			return;
		List<GlobalPos> dead = new ArrayList<>();
		for (Map.Entry<GlobalPos, Emitter> en : EMITTERS.entrySet()) {
			Emitter e = en.getValue();
			if (e.next > now)
				continue;
			if (!isPuzzleBlock(e.level, e.pos)) {
				dead.add(en.getKey());
				continue;
			}
			int lvl = intensity(e) - 1;
			e.next = now + INTERVAL[lvl];
			RandomSource r = e.level.getRandom();
			for (int i = 0; i < COUNT[lvl]; i++) {
				Vec3 aim = e.aims.get(r.nextInt(e.aims.size()));
				Vec3 start = new Vec3(e.pos.getX() + 0.5 + (r.nextDouble() - 0.5) * 0.4, e.pos.getY() + 1.1, e.pos.getZ() + 0.5 + (r.nextDouble() - 0.5) * 0.4);
				// lekki rozrzut celu, zeby nutki nie ladowaly w jednym punkcie
				Vec3 jitter = aim.add((r.nextDouble() - 0.5) * 0.5, (r.nextDouble() - 0.5) * 0.4, (r.nextDouble() - 0.5) * 0.5);
				launch(e.level, start, jitter, HOPS[lvl]);
			}
		}
		for (GlobalPos g : dead)
			EMITTERS.remove(g);
	}

	// ---- PODSWIETLENIE NOTEBLOCKOW ----
	private static int noteColor(ServerLevel level, BlockPos p) {
		Block b = level.getBlockState(p).getBlock();
		Block[] seq = sequence();
		for (int i = 0; i < seq.length; i++)
			if (seq[i] == b)
				return NOTE_COLORS[i];
		return 0xFFFFFF;
	}

	private static void setLights(ServerLevel level, List<BlockPos> lights, int lvl) {
		BlockState st = Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, lvl);
		for (BlockPos a : lights)
			if (level.getBlockState(a).is(Blocks.LIGHT))
				level.setBlock(a, st, Block.UPDATE_ALL);
	}

	/** Swiecenie: szczyt (SFX, ok. 3 s) -> lagodne wygaszanie co GLOW_FADE_STEP ticków do GLOW_REST -> zostaje do konca. Kolor = kolorowe cząsteczki (vanilla nie ma kolorowego swiatla). */
	private static void highlight(ServerLevel level, List<BlockPos> notes, int duration) {
		long now = level.getServer().getTickCount();
		List<BlockPos> lights = new ArrayList<>();
		for (BlockPos n : notes) {
			HIGHLIGHTS.put(GlobalPos.of(level.dimension(), n), new Highlight(level, now, now + duration, noteColor(level, n)));
			BlockPos a = n.above();
			if (level.getBlockState(a).isAir()) {
				level.setBlock(a, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, GLOW_PEAK), Block.UPDATE_ALL);
				lights.add(a);
			}
		}
		// impulsy per noteblock (wg koloru bloku), zsynchronizowane z muzyka
		Block[] seq = sequence();
		for (BlockPos n : notes) {
			final GlobalPos key = GlobalPos.of(level.dimension(), n);
			final List<BlockPos> one = List.of(n.above());
			for (int i = 0; i < seq.length; i++)
				if (seq[i] == level.getBlockState(n).getBlock())
					schedule(level, PULSE_AT[i], () -> pulse(level, key, one));
		}
		int step = 0;
		for (int lvl = GLOW_PEAK - 1; lvl >= GLOW_REST; lvl--) {
			final int l = lvl;
			schedule(level, GLOW_HOLD_TICKS + (++step) * GLOW_FADE_STEP, () -> setLights(level, lights, l));
		}
		schedule(level, duration, () -> {
			for (BlockPos a : lights)
				if (level.getBlockState(a).is(Blocks.LIGHT))
					level.setBlock(a, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		});
	}

	private static void pulse(ServerLevel level, GlobalPos key, List<BlockPos> light) {
		Highlight h = HIGHLIGHTS.get(key);
		if (h == null)
			return;
		h.pulseStart = level.getServer().getTickCount();
		setLights(level, light, GLOW_PEAK);
		int step = 0;
		for (int lvl = GLOW_PEAK - 1; lvl >= GLOW_REST; lvl--) {
			final int l = lvl;
			schedule(level, PULSE_RAMP_TICKS + PULSE_PEAK_TICKS + (++step) * GLOW_FADE_STEP, () -> setLights(level, light, l));
		}
	}

	/** Kolorowa aura wokol noteblockow co 2 ticki: gesta w szczycie, rzadsza przy wygaszaniu, sporadyczna w spoczynku. */
	private static void tickHighlights(long now) {
		if (HIGHLIGHTS.isEmpty() || now % 2 != 0)
			return;
		HIGHLIGHTS.entrySet().removeIf(en -> en.getValue().until() <= now);
		int fadeTicks = (GLOW_PEAK - GLOW_REST) * GLOW_FADE_STEP;
		for (Map.Entry<GlobalPos, Highlight> en : HIGHLIGHTS.entrySet()) {
			Highlight h = en.getValue();
			long age = now - h.start();
			int count;
			long pAge = h.pulseStart < 0 ? -1 : now - h.pulseStart;
			if (pAge >= 0 && pAge < PULSE_RAMP_TICKS)
				count = PULSE_COUNT_RAMP;
			else if (pAge >= PULSE_RAMP_TICKS && pAge < PULSE_RAMP_TICKS + PULSE_PEAK_TICKS)
				count = PULSE_COUNT_PEAK;
			else if (age < GLOW_HOLD_TICKS)
				count = 4;
			else if (age < GLOW_HOLD_TICKS + fadeTicks)
				count = 2;
			else
				count = (now % 8 == 0) ? 1 : 0;
			if (count == 0)
				continue;
			BlockPos n = en.getKey().pos();
			h.level().sendParticles(new DustParticleOptions(h.color(), 1.2f), n.getX() + 0.5, n.getY() + 0.6, n.getZ() + 0.5, count, 0.4, 0.4, 0.4, 0.0);
		}
	}

	/** Zatrzymuje muzyke tla gry (kategoria MUSIC) graczom blisko portalu; openingportalmusic gra jako NEUTRAL, wiec nie jest ruszana. */
	private static void silenceGameMusic(ServerLevel level, BlockPos at) {
		ClientboundStopSoundPacket pkt = new ClientboundStopSoundPacket(null, SoundSource.MUSIC);
		double r2 = (double) STOP_MUSIC_RADIUS * STOP_MUSIC_RADIUS;
		for (ServerPlayer pl : level.players())
			if (pl.blockPosition().distSqr(at) <= r2)
				pl.connection.send(pkt);
	}

	/** SFX po ulozeniu kompletu (ok. 2 s): wellspring:openingportalsfx. */
	private static SoundEvent portalSfx() {
		return WellspringModSounds.OPENINGPORTALSFX;
	}

	// ---- ODBLOKOWANIE ----
	private static void onCharged(ServerLevel level, BlockPos center, List<BlockPos> frame, List<BlockPos> notes) {
		dbg("SUKCES, niszcze " + frame.size() + " blokow reinforced_deepslate; odpalenie za " + CHARGE_TICKS + " ticków");
		for (BlockPos p : frame)
			level.destroyBlock(p, false);
		level.playSound(null, center, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 0.6f, 1.0f);
		// muzyka z miejsca srodka portalu (kategoria neutral); start = chwila ulozenia kompletu, wiec ignite() w CHARGE_TICKS trafia w 14. sekunde
		double mx = 0, my = 0, mz = 0;
		for (BlockPos fp : frame) {
			mx += fp.getX();
			my += fp.getY();
			mz += fp.getZ();
		}
		int fn = Math.max(1, frame.size());
		final BlockPos musicPos = BlockPos.containing(mx / fn + 0.5, my / fn + 0.5, mz / fn + 0.5);
		// wyciszenie muzyki tla gry na czas naszej muzyki (powtarzane co 2 s, gdyby gra zdazyla odpalic kolejny utwor)
		for (int t = 0; t < MUSIC_TICKS; t += 40) {
			if (t == 0)
				silenceGameMusic(level, musicPos);
			else
				schedule(level, t, () -> silenceGameMusic(level, musicPos));
		}
		level.playSound(null, musicPos, WellspringModSounds.OPENINGPORTALMUSIC, SoundSource.NEUTRAL, MUSIC_VOLUME, 1.0f);
		// SFX (nie wycisza muzyki) - rownoczesnie ze swieceniem noteblockow
		level.playSound(null, center, portalSfx(), SoundSource.BLOCKS, SFX_VOLUME, 1.0f);
		// komplet ulozony: wiecej i subtelnie szybsze nutki + podswietlenie noteblockow do konca wypelniania portalu
		for (Emitter e : EMITTERS.values())
			if (e.level == level && e.pos.getY() == center.getY() && Math.abs(e.pos.getX() - center.getX()) <= 16 && Math.abs(e.pos.getZ() - center.getZ()) <= 16)
				e.boost = true;
		highlight(level, notes, MUSIC_TICKS); // szczyt ok. 3 s, potem lagodnie do GLOW_REST do konca muzyki
		// TODO echo golemy: tutaj zespawnowac, poczekac az dojda do noteblockow, dopiero potem ignite()
		schedule(level, CHARGE_TICKS, () -> ignite(level, center, frame));
	}

	private static void ignite(ServerLevel level, BlockPos center, List<BlockPos> frame) {
		// emitery tego portalu koncza prace
		EMITTERS.values().removeIf(e -> e.level == level && Math.abs(e.pos.getX() - center.getX()) <= 16 && Math.abs(e.pos.getZ() - center.getZ()) <= 16 && e.pos.getY() == center.getY());
		int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE, minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
		for (BlockPos p : frame) {
			minX = Math.min(minX, p.getX());
			maxX = Math.max(maxX, p.getX());
			minY = Math.min(minY, p.getY());
			maxY = Math.max(maxY, p.getY());
			minZ = Math.min(minZ, p.getZ());
			maxZ = Math.max(maxZ, p.getZ());
		}
		boolean alongZ = minX == maxX; // rama w plaszczyznie x=const => portal rozciaga sie wzdluz Z
		if (!alongZ && minZ != maxZ) {
			dbg("BLAD: rama nie lezy w jednej plaszczyznie, nie odpalam portalu");
			return;
		}
		int lo = (alongZ ? minZ : minX) + RING_INSET, hi = (alongZ ? maxZ : maxX) - RING_INSET;
		int yLo = minY + RING_INSET, yHi = maxY - RING_INSET;
		if (hi < lo || yHi < yLo) {
			dbg("BLAD: wnetrze portalu puste");
			return;
		}
		BlockState portal = WellspringModBlocks.THESIFT_PORTAL.defaultBlockState();
		if (portal.hasProperty(BlockStateProperties.HORIZONTAL_AXIS))
			portal = portal.setValue(BlockStateProperties.HORIZONTAL_AXIS, alongZ ? Direction.Axis.Z : Direction.Axis.X);
		final BlockState portalState = portal;
		double ch = (lo + hi) / 2.0, cy = (yLo + yHi) / 2.0;
		double halfW = (hi - lo + 1) / 2.0, halfH = (yHi - yLo + 1) / 2.0;
		double rMax = 0, rMin = Double.MAX_VALUE;
		for (int h = lo; h <= hi; h++)
			for (int y = yLo; y <= yHi; y++) {
				double r = Math.max(Math.abs(h - ch) / halfW, Math.abs(y - cy) / halfH);
				rMax = Math.max(rMax, r);
				rMin = Math.min(rMin, r);
			}
		level.playSound(null, center, SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 0.8f, 1.2f);
		for (int h = lo; h <= hi; h++)
			for (int y = yLo; y <= yHi; y++) {
				double r = Math.max(Math.abs(h - ch) / halfW, Math.abs(y - cy) / halfH);
				// brzeg (r = rMax) pierwszy, srodek (r = rMin) ostatni
				int delay = rMax - rMin < 1e-6 ? 0 : (int) Math.round((rMax - r) / (rMax - rMin) * FILL_TICKS);
				BlockPos p = alongZ ? new BlockPos(minX, y, h) : new BlockPos(h, y, minZ);
				schedule(level, delay, () -> {
					if (level.hasChunkAt(p) && level.getBlockState(p).isAir()) {
						// flaga 2 | 16: aktualizacja klienta bez przeliczania ksztaltu sasiadow (portal nie kasuje sie w trakcie wypelniania)
						level.setBlock(p, portalState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
						level.getPoiManager().add(p, level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.POINT_OF_INTEREST_TYPE).getOrThrow(net.mcreator.wellspring.world.teleporter.ThesiftTeleporter.POI_KEY));
						level.sendParticles(noteParticle(), p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0.02);
					}
				});
			}
		dbg("ignite: wnetrze " + (hi - lo + 1) + "x" + (yHi - yLo + 1) + ", os " + (alongZ ? "Z" : "X"));
	}
}
