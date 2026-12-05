package net.mcreator.wellspring.init;

import net.minecraft.world.entity.Entity;
import net.mcreator.wellspring.entity.SeedlingEntity;
import net.mcreator.wellspring.entity.BluubEntity;

/**
 * Moves procedure-requested synced animations onto the client controller fields.
 * Invoked at the start of each entity tick (equivalent to NeoForge EntityTickEvent.Pre).
 */
public final class EntityAnimationFactory {
	private EntityAnimationFactory() {
	}

	public static void onEntityTick(Entity entity) {
		if (entity instanceof BluubEntity syncable) {
			String animation = syncable.getSyncedAnimation();
			if (!animation.equals("undefined")) {
				syncable.setAnimation("undefined");
				syncable.animationprocedure = animation;
			}
			syncable.applySyncedControllerAnimations();
		} else if (entity instanceof SeedlingEntity syncable) {
			String animation = syncable.getSyncedAnimation();
			if (!animation.equals("undefined")) {
				syncable.setAnimation("undefined");
				syncable.animationprocedure = animation;
			}
			syncable.applySyncedControllerAnimations();
		}
	}
}
