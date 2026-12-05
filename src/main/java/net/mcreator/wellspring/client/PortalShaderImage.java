package net.mcreator.wellspring.client;

/**
 * Port 1:1 shadera portalu (Shadertoy: mainImage) na CPU. Zero zaleznosci od Minecrafta.
 * Wynik: obraz (wBlocks*ppb) x (hBlocks*ppb), piksele ARGB (0xAARRGGBB), wiersz 0 = GORA.
 * Dla portalu 22x8 blokow i ppb=8: 176x64 = dokladnie siatka "pixels = 64" z shadera.
 * Stale (LOOP_TIME, PERIOD, INTRO_DURATION) i krzywe sa niezmienione; jedyna zmiana: PORTAL_ALPHA.
 */
public final class PortalShaderImage {
	public static final float LOOP_TIME = 4.0f;
	public static final float PERIOD = 16.0f;
	public static final float INTRO_DURATION = 5.0f;
	/** Bazowa przezroczystosc (oryginal shadera: 0.85; tu lekko przezroczysty). Nizej = bardziej przezroczysty. */
	public static final float PORTAL_ALPHA = 0.72f;

	private PortalShaderImage() {
	}

	private static float fract(float x) {
		return x - (float) Math.floor(x);
	}

	private static float mod(float x, float y) {
		return x - y * (float) Math.floor(x / y);
	}

	private static float smoothstep(float a, float b, float x) {
		float t = Math.max(0f, Math.min(1f, (x - a) / (b - a)));
		return t * t * (3f - 2f * t);
	}

	private static float mix(float a, float b, float t) {
		return a * (1f - t) + b * t;
	}

	private static float hash(float px, float py, float pz) {
		px = mod(px, PERIOD);
		py = mod(py, PERIOD);
		pz = mod(pz, PERIOD);
		px = fract(px * 0.1311f);
		py = fract(py * 0.1031f);
		pz = fract(pz * 0.0973f);
		float d = px * (py + 33.33f) + py * (pz + 33.33f) + pz * (px + 33.33f);
		px += d;
		py += d;
		pz += d;
		return fract((px + py) * pz);
	}

	private static float noise(float x, float y, float z) {
		float ix = (float) Math.floor(x), iy = (float) Math.floor(y), iz = (float) Math.floor(z);
		float fx = fract(x), fy = fract(y), fz = fract(z);
		fx = fx * fx * (3f - 2f * fx);
		fy = fy * fy * (3f - 2f * fy);
		fz = fz * fz * (3f - 2f * fz);
		return mix(mix(mix(hash(ix, iy, iz), hash(ix + 1, iy, iz), fx), mix(hash(ix, iy + 1, iz), hash(ix + 1, iy + 1, iz), fx), fy),
				mix(mix(hash(ix, iy, iz + 1), hash(ix + 1, iy, iz + 1), fx), mix(hash(ix, iy + 1, iz + 1), hash(ix + 1, iy + 1, iz + 1), fx), fy), fz);
	}

	private static float fbm(float x, float y, float z) {
		float f = 0f, amp = 0.5f;
		for (int i = 0; i < 3; i++) {
			f += amp * noise(x, y, z);
			x *= 2f;
			y *= 2f;
			z *= 2f;
			amp *= 0.5f;
		}
		return f;
	}

	private static float darkMassSize(float time) {
		if (time >= INTRO_DURATION)
			return 0f;
		float n = time / INTRO_DURATION;
		float phase1 = smoothstep(0.0f, 0.28f, n) * 0.85f;
		float dip = smoothstep(0.28f, 0.52f, n) * 0.35f;
		float phase2 = smoothstep(0.52f, 0.72f, n) * 0.30f;
		float fade = smoothstep(0.72f, 1.0f, n);
		float size = Math.max(0f, Math.min(0.95f, phase1 - dip + phase2));
		return mix(size, 0f, fade);
	}

	private static int ch(float v) {
		return Math.max(0, Math.min(255, (int) (Math.max(0f, Math.min(1f, v)) * 255f + 0.5f)));
	}

	/**
	 * Wersja blokowa: obraz (wBlocks*ppb) x (hBlocks*ppb). Patrz {@link #renderPx}.
	 */
	public static void render(float time, int wBlocks, int hBlocks, int ppb, float portalAlpha, int[] out) {
		renderPx(time, wBlocks * ppb, hBlocks * ppb, portalAlpha, out);
	}

	/**
	 * @param time sekundy od AKTYWACJI portalu (0 = start intra z ciemna masa; po 5 s tylko petla chmur)
	 * @param W,H  rozmiar obrazu w pikselach; shader zaklada H = 64 (siatka "pixels = 64"), W = 64 * aspekt portalu
	 * @param out  tablica o dlugosci W*H; piksele ARGB, wiersz 0 = gora
	 */
	public static void renderPx(float time, int W, int H, float portalAlpha, int[] out) {
		final float pixels = 64.0f;
		final float aspect = (float) W / H;
		final float cx = 0.5f * aspect, cy = 0.5f;
		final float t = fract(time / LOOP_TIME);
		final float size = darkMassSize(time);
		for (int row = 0; row < H; row++) {
			float fy = (H - 1 - row) + 0.5f; // Shadertoy: y rosnie w gore
			for (int i = 0; i < W; i++) {
				float fx = i + 0.5f;
				float nx = fx / W, ny = fy / H;
				float px = (float) Math.floor(fx / H * pixels) / pixels;
				float py = (float) Math.floor(fy / H * pixels) / pixels;
				float n = fbm(px * 8f, py * 8f + t * PERIOD, t * PERIOD) / 0.875f;
				float r = 0.18f, g = 0.60f, b = 0.75f;
				float w = smoothstep(0.2f, 0.5f, n);
				r = mix(r, 0.40f, w);
				g = mix(g, 0.85f, w);
				b = mix(b, 0.92f, w);
				w = smoothstep(0.45f, 0.7f, n);
				r = mix(r, 0.75f, w);
				g = mix(g, 0.96f, w);
				b = mix(b, 0.99f, w);
				w = smoothstep(0.75f, 0.95f, n);
				r = mix(r, 0.98f, w);
				g = mix(g, 1.00f, w);
				b = mix(b, 1.00f, w);
				float dx = px - cx, dy = (py - cy) * 2.35f;
				float dist = (float) Math.sqrt(dx * dx + dy * dy);
				float en = fbm(px * 5f, py * 5f, time * 0.4f);
				float thr = size + (en - 0.9f) * 1.38f;
				float mask = smoothstep(thr + 0.06f, thr - 0.04f, dist);
				r = mix(r, 0.03f, mask);
				g = mix(g, 0.07f, mask);
				b = mix(b, 0.12f, mask);
				float ex = Math.abs(nx - 0.5f) * 2f, ey = Math.abs(ny - 0.5f) * 2f;
				float frame = Math.max((float) Math.pow(ex, 8), (float) Math.pow(ey, 8));
				r = mix(r, 1.5f, frame * 0.35f);
				g = mix(g, 1.9f, frame * 0.35f);
				b = mix(b, 2.0f, frame * 0.35f);
				float a = portalAlpha * mix(0.85f, 1.0f, n);
				out[row * W + i] = (ch(a) << 24) | (ch(r) << 16) | (ch(g) << 8) | ch(b);
			}
		}
	}
}
