package net.mcreator.wellspring.client;

import net.mcreator.wellspring.souls.WellspringParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.clock.ClockManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.timeline.Timeline;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.Set;

/**
 * Pyłki Siftu - stała populacja wędrujących cząsteczek wokół gracza.
 *
 * ZASTĘPUJE stary element Particle z MCreatora (ten, co pojawiał się w miejscu
 * i gasł po ~33 tickach). Stary element trzeba WYŁĄCZYĆ - patrz README.
 *
 * KOLOR zalezy od FAZY cyklu nieba, a fazę czytamy z nowego systemu zegarów 26.1.2
 * (Timeline + ClockManager). W 26.1.2 NIE MA JUZ Level.getDayTime() - jest
 * Level.clockManager() i Level.getDefaultClockTime().
 *
 * TYLKO KLIENT: cząsteczki to rzecz wizualna, serwer nie musi o nich wiedzieć.
 */
@EventBusSubscriber(modid = "wellspring", value = Dist.CLIENT)
public class SiftMotes {

	private static final Logger LOGGER = LoggerFactory.getLogger("wellspring/siftmotes");

	// ==================== KONFIGURACJA (pokrętła) ====================

	/** false = cały system wyłączony (stary element Particle zostaje wtedy sam). */
	public static final boolean ENABLED = true;

	/** Wymiar Siftu - z logu crasha: "Level dimension: wellspring:thesift". */
	public static final ResourceKey<Level> SIFT = ResourceKey.create(Registries.DIMENSION,
			Identifier.fromNamespaceAndPath("wellspring", "thesift"));

	/**
	 * ID Timeline'a, który napędza niebo Siftu, np. "wellspring:sift_sky".
	 *
	 * PUSTE = bierzemy pierwszy Timeline z dimensionType().timelines() tego wymiaru.
	 * To zwykle działa, ale jeśli Sift ma kilka zegarów, wpisz tu dokładne ID
	 * (znajdziesz je w data/wellspring/worldgen/timeline/*.json).
	 */
	public static final String SIFT_TIMELINE_ID = "";

	/**
	 * Używane TYLKO gdy Timeline nie ma ustawionego periodTicks (albo gdy nie
	 * uda się go znaleźć i spadniemy na getDefaultClockTime()).
	 */
	public static final long FALLBACK_PERIOD_TICKS = 24000L;

	/**
	 * Biomy BEZ pyłków.
	 *
	 * v1.5.5: POPRAWIONE ID. Wcześniej było tu "wellspring:roseate_barrens"
	 * (z podkreślnikiem), a Twój biom nazywa się "wellspring:roseatebarrens"
	 * (bez podkreślnika) - więc wykluczenie nigdy nie działało i pyłki latały
	 * też w Roseate Barrens. Jeśli dodasz następny biom bez pyłków, dopisz go
	 * tutaj po przecinku, np. Set.of("wellspring:roseatebarrens", "wellspring:inny").
	 */
	public static final Set<String> EXCLUDED_BIOMES = Set.of("wellspring:roseatebarrens");

	// --- populacja ---
	/** Ile pyłków ma być wokół gracza w stanie ustalonym. */
	public static final int TARGET_POPULATION = 110;
	/** Ile najwięcej dosypujemy w jednym ticku (żeby nie było "wysypu" po wejściu). */
	public static final int MAX_SPAWN_PER_TICK = 4;
	public static final int SPAWN_RADIUS = 34;
	public static final int SPAWN_HEIGHT = 10;
	/** Powyżej tej odległości od gracza pyłek sam znika. */
	public static final double CULL_DIST = 66.0D;

	// --- wygląd i ruch ---
	public static final int LIFETIME_MIN = 500; // ~25 s
	public static final int LIFETIME_SPREAD = 500; // +0..25 s
	/**
	 * Dwie wielkości, jak w filmiku promującym: dużo małych i trochę większych.
	 * CO_SECOND_IS_BIG decyduje, jaka część populacji jest większa.
	 */
	public static final float SIZE_SMALL_MIN = 0.34F;
	public static final float SIZE_SMALL_SPREAD = 0.08F;
	public static final float SIZE_BIG_MIN = 0.56F;
	public static final float SIZE_BIG_SPREAD = 0.12F;
	/** 3 = co trzeci pyłek jest większy (33 % populacji). */
	public static final int CO_SECOND_IS_BIG = 3;
	public static final float MAX_ALPHA = 0.95F;
	public static final int FRAME_PERIOD_MIN = 26; // co ile ticków pełny cykl spłaszczenia
	public static final int FRAME_PERIOD_SPREAD = 22;

	// --- wędrówka: zawiśnięcie + zryw, jak świetlik ---
	/** Podstawa prędkości w zawisie (bloki/tick). */
	public static final double HOVER_SPEED = 0.0090D;
	/** Jak szybko pyłek dochodzi do zadanego kierunku (małe = leniwe skręty). */
	public static final double WANDER_LERP = 0.028D;
	/** Co ile ticków pyłek losuje nowy kierunek w zawisie (MIN .. MIN+SPREAD). */
	public static final int WANDER_MIN = 16;
	public static final int WANDER_SPREAD = 36;
	/** Po jakim czasie w zawisie następuje zryw (MIN .. MIN+SPREAD). */
	public static final int DART_MIN = 30;
	public static final int DART_SPREAD = 90;
	/** Ile ticków trwa sam zryw. */
	public static final int DART_TICKS = 12;
	/** Prędkość w zerwie, jako wielokrotność HOVER_SPEED. */
	public static final double DART_MULTIPLIER = 6.0D;
	/** Amplituda falowania, które nakłada się na ruch (bloki). */
	public static final double WOBBLE_AMP = 0.110D;
	/** Pionowe falowanie - bez tego ruch jest zbyt "robotyczny". */
	public static final double BOB_STRENGTH = 0.011D;


	// ==================== PALETY FAZ ====================
	// Cząsteczki są fullbright (SimpleAnimatedParticle.getLightCoords -> 0xF000F0),
	// więc kolory widać w pełnym nasyceniu także w cieniu - to jest ta "poświata".

	/** Ciepły żółty. */
	private static final int YELLOW = 0xFFE082;
	/** Różowy. */
	private static final int PINK = 0xFF9AD5;
	/** Błękitny. */
	private static final int SKY = 0x9AD9FF;
	/** Turkusowy. */
	private static final int TURQUOISE = 0x54E8D6;

	/** Faza 1 (zwykła): żółte + różowe. */
	private static final int[] PALETTE_PHASE_1 = { YELLOW, PINK };
	/** Faza 2: żółte + błękitne + różowe. */
	private static final int[] PALETTE_PHASE_2 = { YELLOW, SKY, PINK };
	/** Faza 3 (nocna): błękitne + turkusowe. */
	private static final int[] PALETTE_PHASE_3 = { SKY, TURQUOISE };

	/** Ostatnia pozycja gracza - pyłki używają jej do samodzielnego znikania. */
	public static volatile Vec3 camera = null;

	private static boolean logged;
	private static boolean nullTypeLogged;

	// ==================== FAZA CYKLU NIEBA ====================

	// ==================== TICK ====================

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		if (!ENABLED) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		ClientLevel level = mc.level;
		LocalPlayer player = mc.player;
		if (level == null || player == null) {
			SiftMoteParticle.LIVE = 0;
			camera = null;
			return;
		}
		camera = player.getEyePosition();

		// Cały spawn w try/catch: gdyby cokolwiek rzucalo wyjatek, czasteczki
		// przestalyby sie pojawiac BEZ SLADU w konsoli. Teraz bedzie slad.
		try {
			spawnTick(level, player);
		} catch (Throwable problem) {
			if (!spawnErrorLogged) {
				spawnErrorLogged = true;
				LOGGER.error("SiftMotes: wyjatek podczas spawnu - czasteczki nie beda sie pojawiac", problem);
			}
		}
	}

	private static int spawnedTotal;
	private static boolean spawnErrorLogged;

	private static void spawnTick(ClientLevel level, LocalPlayer player) {
		if (!SIFT.equals(level.dimension())) {
			return;
		}
		if (isExcludedBiome(level, player.blockPosition())) {
			return;
		}
		if (WellspringParticles.SIFT_MOTE == null) {
			if (!nullTypeLogged) {
				nullTypeLogged = true;
				LOGGER.error("SiftMotes: WellspringParticles.SIFT_MOTE == null - typ czasteczki "
						+ "wellspring:sift_mote NIE zostal zarejestrowany. Sprawdź souls/WellspringParticles.java "
						+ "i to, czy plik w ogóle jest w buildzie.");
			}
			return;
		}

		int missing = TARGET_POPULATION - SiftMoteParticle.LIVE;
		if (missing <= 0) {
			return;
		}
		RandomSource random = level.getRandom();
		int toSpawn = Math.min(missing, MAX_SPAWN_PER_TICK);
		double px = player.getX();
		double py = player.getY();
		double pz = player.getZ();

		for (int n = 0; n < toSpawn; n++) {
			for (int attempt = 0; attempt < 14; attempt++) {
				double x = px + (random.nextDouble() * 2.0D - 1.0D) * SPAWN_RADIUS;
				double y = py + (random.nextDouble() * 2.0D - 1.0D) * SPAWN_HEIGHT;
				double z = pz + (random.nextDouble() * 2.0D - 1.0D) * SPAWN_RADIUS;
				if (!level.getBlockState(BlockPos.containing(x, y, z)).isAir()) {
					continue; // nie w środku bloku
				}
				level.addParticle(WellspringParticles.SIFT_MOTE, x, y, z, 0.0D, 0.0D, 0.0D);
				spawnedTotal++;
				break;
			}
		}
	}

	/**
	 * Kolor dla NOWO tworzonego pyłka. Stare pyłki zachowują swój kolor, więc
	 * zmiana fazy przenika płynnie wraz z wymianą populacji - nie ma "przeskoku".
	 */
	public static int colorFor(ClientLevel level, RandomSource random) {
		int[] palette = paletteFor(phase(level));
		return palette[random.nextInt(palette.length)];
	}

	private static int[] paletteFor(double phase) {
		if (phase < 1.0D / 3.0D) {
			return PALETTE_PHASE_1;
		}
		if (phase < 2.0D / 3.0D) {
			return PALETTE_PHASE_2;
		}
		return PALETTE_PHASE_3;
	}

	/**
	 * Faza cyklu jako 0.0 .. 1.0.
	 *
	 * 26.1.2: Level.clockManager() -> ClockManager, a DimensionType.timelines()
	 * zwraca HolderSet<Timeline> przypisany do wymiaru. Timeline.getCurrentTicks()
	 * jest już liczone modulo periodTicks (sprawdzone bytecode'em: getTotalTicks % period),
	 * więc dzielimy przez period i mamy pozycję w cyklu.
	 *
	 * Jeśli coś pójdzie nie tak (brak Timeline, brak periodTicks), spadamy na
	 * getDefaultClockTime() - nie wywalimy gry z powodu cząsteczek.
	 */
	public static double phase(ClientLevel level) {
		try {
			Timeline timeline = resolveTimeline(level);
			if (timeline != null) {
				ClockManager clocks = level.clockManager();
				Optional<Integer> period = timeline.periodTicks();
				long length;
				long current;
				if (period.isPresent()) {
					length = period.get().longValue();
					current = timeline.getCurrentTicks(clocks); // już modulo
				} else {
					length = FALLBACK_PERIOD_TICKS;
					current = timeline.getTotalTicks(clocks) % length;
				}
				if (length > 0L) {
					return wrap((double) current / (double) length);
				}
			}
			return wrap((double) (level.getDefaultClockTime() % FALLBACK_PERIOD_TICKS)
					/ (double) FALLBACK_PERIOD_TICKS);
		} catch (Throwable problem) {
			if (!logged) {
				logged = true;
				LOGGER.warn("SiftMotes: nie udalo sie odczytac fazy cyklu, uzywam czasu domyslnego", problem);
			}
			return wrap((double) (level.getDefaultClockTime() % FALLBACK_PERIOD_TICKS)
					/ (double) FALLBACK_PERIOD_TICKS);
		}
	}

	private static Timeline resolveTimeline(ClientLevel level) {
		HolderSet<Timeline> timelines = level.dimensionType().timelines();
		if (timelines == null) {
			return null;
		}
		Timeline first = null;
		for (Holder<Timeline> holder : timelines) {
			if (first == null) {
				first = holder.value();
			}
			if (!SIFT_TIMELINE_ID.isEmpty() && holder.is(parseId(SIFT_TIMELINE_ID))) {
				return holder.value();
			}
		}
		return first;
	}

	private static Identifier parseId(String full) {
		int colon = full.indexOf(':');
		return colon < 0 ? Identifier.fromNamespaceAndPath("wellspring", full)
				: Identifier.fromNamespaceAndPath(full.substring(0, colon), full.substring(colon + 1));
	}

	private static double wrap(double value) {
		double v = value - Math.floor(value);
		return v < 0.0D ? v + 1.0D : v;
	}

	// ==================== BIOMY ====================

	private static boolean isExcludedBiome(ClientLevel level, BlockPos pos) {
		Optional<ResourceKey<net.minecraft.world.level.biome.Biome>> key = level.getBiome(pos).unwrapKey();
		if (key.isEmpty()) {
			return false;
		}
		return EXCLUDED_BIOMES.contains(key.get().identifier().toString());
	}
}
