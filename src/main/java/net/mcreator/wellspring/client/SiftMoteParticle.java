package net.mcreator.wellspring.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Pyłek Siftu - trwała, wędrująca cząsteczka typu "świetlik".
 *
 * Kluczowe różnice względem starych cząsteczek:
 *  - ŻYJE DŁUGO (LIFETIME_MIN..+SPREAD ticków) i WĘDRUJE, zamiast pojawić się
 *    w miejscu i zgasnąć po ~33 tickach.
 *  - Animowana tekstura: FRAME_COUNT klatek pokazujących delikatne spłaszczanie
 *    kulki. Każda cząsteczka ma WŁASNY, losowy okres animacji, więc nie pulsują
 *    zsynchronizowane jak zegar.
 *  - Kolor dobierany w chwili powstania z PALETY AKTUALNEJ FAZY cyklu nieba
 *    (patrz SiftMotes). Poświata jest za darmo: SimpleAnimatedParticle
 *    .getLightCoords() zwraca 0xF000F0 (fullbright) - sprawdzone bytecode'em.
 *
 * Baza SimpleAnimatedParticle, bo w 26.1.2 NIE MA JUZ TextureSheetParticle,
 * a SimpleAnimatedParticle sam ogarnia SpriteSet, warstwę i pełną jasność.
 */
public class SiftMoteParticle extends SimpleAnimatedParticle {

	private static final Logger LOGGER = LoggerFactory.getLogger("wellspring/siftmotes");

	/** Ile klatek ma assets/wellspring/particles/sift_mote.json - MUSI się zgadzać. */
	public static final int FRAME_COUNT = 8;

	/**
	 * Licznik żywych pyłków. SiftMotes czyta go co tick, żeby wiedzieć, ile dosypać -
	 * dzięki temu populacja jest STAŁA, a nie "ile się wylosowało".
	 */
	public static int LIVE = 0;

	private final int framePeriod;
	private final float baseSize;
	private final int phaseOffset;
	private double wanderX;
	private double wanderY;
	private double wanderZ;
	private int nextWander;
	private boolean counted;

	// --- zryw (świetlik: wisi, potem nagle odbija) ---
	private int nextDart;
	private int dartLeft;

	// --- falowanie o trzech różnych częstościach na każdą oś ---
	// Dzięki temu tor NIGDY się nie powtarza i nie jest liniowy.
	private final double wobAmpX;
	private final double wobAmpY;
	private final double wobAmpZ;
	private final double wobFreqX1;
	private final double wobFreqX2;
	private final double wobFreqY1;
	private final double wobFreqY2;
	private final double wobFreqZ1;
	private final double wobFreqZ2;
	private final double wobPhaseX;
	private final double wobPhaseY;
	private final double wobPhaseZ;

	protected SiftMoteParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites,
			RandomSource random, int color) {
		// SimpleAnimatedParticle ustawia friction i gravity W KONSTRUKTORZE - nadpisujemy PO super()
		super(level, x, y, z, sprites, 1.0F);

		double hover = SiftMotes.HOVER_SPEED;
		this.xd = (random.nextDouble() - 0.5D) * hover;
		this.yd = (random.nextDouble() - 0.5D) * hover * 0.5D;
		this.zd = (random.nextDouble() - 0.5D) * hover;
		this.wanderX = this.xd;
		this.wanderY = this.yd;
		this.wanderZ = this.zd;

		this.gravity = 0.0F; // lewitacja - zero grawitacji
		this.friction = 1.0F; // bez tłumienia; prędkością steruje wędrówka i zrywy

		this.lifetime = SiftMotes.LIFETIME_MIN + random.nextInt(SiftMotes.LIFETIME_SPREAD);
		// Dwie wielkości: dużo małych i trochę większych (jak w filmiku promującym).
		// Ta sama mechanika i animacja dla obu - różnią się TYLKO rozmiarem.
		if (random.nextInt(SiftMotes.CO_SECOND_IS_BIG) == 0) {
			this.baseSize = SiftMotes.SIZE_BIG_MIN + random.nextFloat() * SiftMotes.SIZE_BIG_SPREAD;
		} else {
			this.baseSize = SiftMotes.SIZE_SMALL_MIN + random.nextFloat() * SiftMotes.SIZE_SMALL_SPREAD;
		}
		this.quadSize = this.baseSize;
		this.framePeriod = SiftMotes.FRAME_PERIOD_MIN + random.nextInt(SiftMotes.FRAME_PERIOD_SPREAD);
		this.phaseOffset = random.nextInt(SiftMotes.FRAME_PERIOD_SPREAD);
		this.nextWander = SiftMotes.WANDER_MIN + random.nextInt(SiftMotes.WANDER_SPREAD);
		this.nextDart = SiftMotes.DART_MIN + random.nextInt(SiftMotes.DART_SPREAD);
		this.dartLeft = 0;

		// każda cząsteczka ma WŁASNE częstości i fazy falowania
		double amp = SiftMotes.WOBBLE_AMP;
		this.wobAmpX = amp * (0.6D + random.nextDouble() * 0.8D);
		this.wobAmpY = amp * (0.4D + random.nextDouble() * 0.6D);
		this.wobAmpZ = amp * (0.6D + random.nextDouble() * 0.8D);
		this.wobFreqX1 = 0.011D + random.nextDouble() * 0.017D;
		this.wobFreqX2 = 0.031D + random.nextDouble() * 0.041D;
		this.wobFreqY1 = 0.009D + random.nextDouble() * 0.015D;
		this.wobFreqY2 = 0.027D + random.nextDouble() * 0.037D;
		this.wobFreqZ1 = 0.013D + random.nextDouble() * 0.019D;
		this.wobFreqZ2 = 0.029D + random.nextDouble() * 0.043D;
		this.wobPhaseX = random.nextDouble() * 6.283185307179586D;
		this.wobPhaseY = random.nextDouble() * 6.283185307179586D;
		this.wobPhaseZ = random.nextDouble() * 6.283185307179586D;

		setColor(color);
		setAlpha(0.0F); // pojawia się płynnie, nie "wskakuje"
		this.counted = true;
		LIVE++;
	}

	@Override
	public void tick() {
		// ---- zryw: świetlik przez chwilę wisi, potem nagle odbija ----
		if (this.dartLeft > 0) {
			this.dartLeft--;
		} else if (this.age >= this.nextDart) {
			RandomSource r = this.level.getRandom();
			double speed = SiftMotes.HOVER_SPEED * SiftMotes.DART_MULTIPLIER;
			// Jednorazowo NADPISUJEMY prędkość. Nie dodajemy co tick - kumulacja
			// dawałaby stały dryf (sprawdzone symulacją: pyłki uciekały w górę
			// ~80 bloków na 4000 ticków).
			// Symetrycznie we wszystkie strony - ŻADNEGO przesunięcia w górę,
			// bo ono się sumuje i pyłek odlatuje.
			this.xd = (r.nextDouble() - 0.5D) * 2.0D * speed;
			this.yd = (r.nextDouble() - 0.5D) * 2.0D * speed;
			this.zd = (r.nextDouble() - 0.5D) * 2.0D * speed;
			this.dartLeft = SiftMotes.DART_TICKS;
			this.nextDart = this.age + SiftMotes.DART_MIN + r.nextInt(SiftMotes.DART_SPREAD);
		}

		super.tick(); // ruch + wiek + fade SimpleAnimatedParticle

		if (this.removed) {
			return;
		}

		// ---- animacja klatek: delikatne spłaszczanie kulki ----
		// super.tick() ustawił klatkę po wieku; nadpisujemy własnym, szybszym indeksem.
		int frame = (int) (((this.age + this.phaseOffset) * (long) FRAME_COUNT) / this.framePeriod) % FRAME_COUNT;
		if (frame < 0) {
			frame += FRAME_COUNT;
		}
		this.setSprite(this.sprites.get(frame, FRAME_COUNT));

		// leciutkie "oddychanie" rozmiaru na wierzchu animacji klatek
		float breath = 0.92F + 0.12F * (float) Math.sin((this.age + this.phaseOffset) * 0.09D);
		this.quadSize = this.baseSize * breath;

		// ---- płynne pojawianie się i znikanie ----
		float lifeFrac = (float) this.age / (float) this.lifetime;
		float alpha;
		if (lifeFrac < 0.10F) {
			alpha = lifeFrac / 0.10F;
		} else if (lifeFrac > 0.82F) {
			alpha = (1.0F - lifeFrac) / 0.18F;
		} else {
			alpha = 1.0F;
		}
		if (alpha < 0.0F) {
			alpha = 0.0F;
		}
		setAlpha(alpha * SiftMotes.MAX_ALPHA);

		// ---- zawis: co kilkadziesiąt ticków nowy kierunek, dochodzimy leniwie ----
		if (this.age >= this.nextWander) {
			this.nextWander = this.age + SiftMotes.WANDER_MIN + this.level.getRandom().nextInt(SiftMotes.WANDER_SPREAD);
			RandomSource r = this.level.getRandom();
			double hover = SiftMotes.HOVER_SPEED;
			this.wanderX = (r.nextDouble() - 0.5D) * hover * 2.0D;
			this.wanderY = (r.nextDouble() - 0.5D) * hover;
			this.wanderZ = (r.nextDouble() - 0.5D) * hover * 2.0D;
		}
		// w czasie zrywu nie walczymy z impulsem - dociąganie wraca po zrywie
		if (this.dartLeft <= 0) {
			this.xd += (this.wanderX - this.xd) * SiftMotes.WANDER_LERP;
			this.yd += (this.wanderY - this.yd) * SiftMotes.WANDER_LERP;
			this.zd += (this.wanderZ - this.zd) * SiftMotes.WANDER_LERP;
		}

		// ---- falowanie nakładane na sam tick (pozycja, NIE prędkość) ----
		// Dwie częstości na oś o losowych fazach = tor, który nigdy się nie
		// powtarza i nigdy nie jest prostą. Przesuwamy cząsteczkę, nie jej
		// prędkość, więc ruch się nie kumuluje i pyłek nie odlatuje.
		double t = this.age;
		double prevX = this.x;
		double prevY = this.y;
		double prevZ = this.z;
		this.x += Math.sin(t * this.wobFreqX1 + this.wobPhaseX) * this.wobAmpX
				+ Math.sin(t * this.wobFreqX2 + this.wobPhaseX * 1.7D) * this.wobAmpX * 0.45D;
		this.y += Math.sin(t * this.wobFreqY1 + this.wobPhaseY) * this.wobAmpY
				+ Math.sin(t * this.wobFreqY2 + this.wobPhaseY * 1.7D) * this.wobAmpY * 0.45D
				// pionowe falowanie - też jako POZYCJA; dodawane do yd sumowałoby się
				+ Math.sin((t + this.phaseOffset) * 0.05D) * SiftMotes.BOB_STRENGTH;
		this.z += Math.sin(t * this.wobFreqZ1 + this.wobPhaseZ) * this.wobAmpZ
				+ Math.sin(t * this.wobFreqZ2 + this.wobPhaseZ * 1.7D) * this.wobAmpZ * 0.45D;

		// ---- nie trzymamy pyłków daleko za graczem ----
		Vec3 cam = SiftMotes.camera;
		if (cam != null) {
			// Particle nie ma position() - pola x/y/z sa protected i dostepne z podklasy
			double dx = this.x - cam.x;
			double dy = this.y - cam.y;
			double dz = this.z - cam.z;
			if (dx * dx + dy * dy + dz * dz > SiftMotes.CULL_DIST * SiftMotes.CULL_DIST) {
				this.x = prevX;
				this.y = prevY;
				this.z = prevZ;
				remove();
			}
		}
	}

	@Override
	public void remove() {
		if (this.counted) {
			this.counted = false;
			LIVE--;
		}
		super.remove();
	}

	/** Provider - kolor bierzemy z palety AKTUALNEJ FAZY w momencie narodzin pyłka. */
	public static class Provider implements ParticleProvider<SimpleParticleType> {

		private final SpriteSet sprites;
		private int created;
		private boolean errorLogged;

		public Provider(SpriteSet sprites) {
			this.sprites = sprites;
		}

		@Override
		public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
				double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
			// Jeśli cokolwiek tu rzuci wyjątek, ParticleEngine.add() dostanie null
			// i cząsteczka zniknie BEZ ŚLADU w konsoli. Dlatego łapiemy i logujemy.
			try {
				SiftMoteParticle particle = new SiftMoteParticle(level, x, y, z, this.sprites, random,
						SiftMotes.colorFor(level, random));
				created++;
				if (created == 1) {
					LOGGER.info("SiftMotes: pierwsza czasteczka utworzona - klatek w SpriteSet={}, "
							+ "rozmiar={}, kolor=0x{}",
							FRAME_COUNT, String.format(java.util.Locale.ROOT, "%.2f", particle.quadSize),
							Integer.toHexString(SiftMotes.colorFor(level, random)));
				}
				return particle;
			} catch (Throwable problem) {
				if (!errorLogged) {
					errorLogged = true;
					LOGGER.error("SiftMotes: createParticle rzucil wyjatek - czasteczki beda niewidoczne", problem);
				}
				return null;
			}
		}
	}
}
