package net.mcreator.wellspring.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/**
 * Kropla ichoru - wlasna czasteczka z wlasna tekstura.
 *
 * W 26.1.2 NIE MA JUZ TextureSheetParticle. Baza to SingleQuadParticle
 * (wymaga getLayer()), a najwygodniejsza gotowa podstawa to SimpleAnimatedParticle -
 * sama ogarnia SpriteSet, warstwe renderowania, fade i animacje klatek.
 *
 * !!! WAZNE !!! Sama rejestracja ParticleType w rejestrze to za malo. Bez
 * zarejestrowania PROVIDERA (robimy to w WellspringClient przez
 * RegisterParticleProvidersEvent) gra nie wie, jak te czasteczke narysowac,
 * i nie powstanie ZADNA - a w oczy rzucaja sie wtedy waniliowe krople wody
 * z nacieku. To byl wlasnie powod "czasteczek wody zamiast naszej tekstury".
 */
public class IchorDripParticle extends SimpleAnimatedParticle {

	protected IchorDripParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed,
			double zSpeed, SpriteSet sprites) {
		// SimpleAnimatedParticle ustawia friction i gravity W KONSTRUKTORZE,
		// wiec nadpisujemy je dopiero PO wywolaniu super().
		super(level, x, y, z, sprites, 1.0F);
		this.xd = xSpeed;
		this.yd = ySpeed;
		this.zd = zSpeed;
		this.gravity = 0.55F;
		this.friction = 0.98F;
		this.lifetime = 40 + level.getRandom().nextInt(25);
		this.quadSize = 0.17F;
	}

	/**
	 * Provider - konstruktor bioracy SpriteSet pasuje dokladnie do
	 * ParticleResources.SpriteParticleRegistration.create(SpriteSet).
	 */
	public static class Provider implements ParticleProvider<SimpleParticleType> {

		private final SpriteSet sprites;

		public Provider(SpriteSet sprites) {
			this.sprites = sprites;
		}

		@Override
		public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
				double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
			return new IchorDripParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
		}
	}
}
