package net.mcreator.wellspring.client.portal;

import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

import net.mcreator.wellspring.portal.PortalRect;
import net.mcreator.wellspring.client.PortalShaderImage;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Jedna dynamiczna tekstura na portal (prostokat), odswiezana na CPU przez PortalShaderImage. */
public final class PortalTextures {
	/** Odswiezanie tekstury (ms). 33 = ~30 FPS. */
	private static final long UPDATE_MS = 33;
	/** Po tylu tickach bez uzycia tekstura jest zwalniana. */
	private static final long IDLE_TICKS = 100;
	/** true, jesli kolory R/B wychodza zamienione (zalezy od NativeImage.setPixel w 26.1: ARGB vs ABGR). */
	private static final boolean SWAP_RB = false;
	private static int counter = 0;

	public static final class Group {
		public final Identifier id;
		final DynamicTexture texture;
		final int pw, ph;
		final int[] buf;
		final long birthTick;
		long lastUseTick;
		long lastUpdateMs = 0;

		Group(PortalRect r, long nowTick) {
			this.ph = 64;
			this.pw = Math.max(8, Math.min(1024, Math.round(64f * r.w() / r.h())));
			this.buf = new int[pw * ph];
			this.birthTick = nowTick;
			this.lastUseTick = nowTick;
			this.id = Identifier.parse("wellspring:dynamic/thesift_portal_" + (counter++));
			this.texture = new DynamicTexture(() -> "wellspring_thesift_portal", pw, ph, true);
			Minecraft.getInstance().getTextureManager().register(id, texture);
		}

		void update(Level level, float partialTick) {
			lastUseTick = level.getGameTime();
			long ms = System.currentTimeMillis();
			if (ms - lastUpdateMs < UPDATE_MS)
				return;
			lastUpdateMs = ms;
			float seconds = (level.getGameTime() - birthTick + partialTick) / 20.0f;
			PortalShaderImage.renderPx(seconds, pw, ph, PortalShaderImage.PORTAL_ALPHA, buf);
			NativeImage img = texture.getPixels();
			if (img == null)
				return;
			for (int y = 0; y < ph; y++)
				for (int x = 0; x < pw; x++) {
					int argb = buf[y * pw + x];
					if (SWAP_RB)
						argb = (argb & 0xFF00FF00) | ((argb & 0xFF) << 16) | ((argb >> 16) & 0xFF);
					img.setPixel(x, y, argb);
				}
			texture.upload();
		}

		void close() {
			Minecraft.getInstance().getTextureManager().release(id);
		}
	}

	private static final Map<PortalRect, Group> GROUPS = new HashMap<>();

	public static Group get(Level level, PortalRect rect, float partialTick) {
		Group g = GROUPS.get(rect);
		if (g == null) {
			g = new Group(rect, level.getGameTime());
			GROUPS.put(rect, g);
		}
		g.update(level, partialTick);
		return g;
	}

	static void cleanup() {
		if (GROUPS.isEmpty())
			return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) {
			for (Group g : GROUPS.values())
				g.close();
			GROUPS.clear();
			return;
		}
		long now = mc.level.getGameTime();
		Iterator<Map.Entry<PortalRect, Group>> it = GROUPS.entrySet().iterator();
		while (it.hasNext()) {
			Group g = it.next().getValue();
			if (now - g.lastUseTick > IDLE_TICKS) {
				g.close();
				it.remove();
			}
		}
	}

	public static void onClientTick() { cleanup(); }

        public static void closeAll() { for (Group g : GROUPS.values()) g.close(); GROUPS.clear(); }

        private PortalTextures() {
	}
}
