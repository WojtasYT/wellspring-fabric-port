/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.wellspring.init;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;

import net.mcreator.wellspring.WellspringMod;

public class WellspringModSounds {
	public static SoundEvent OPENINGPORTALMUSIC;
	public static SoundEvent OPENINGPORTALSFX;
	public static SoundEvent DZWIEKBLUBADRUGI;
	public static SoundEvent DZWIEKBLUBA;
	public static SoundEvent SEEDLING_IDLE;
	public static SoundEvent SEEDLING_HURT;
	public static SoundEvent SEEDLING_DEATH;

	public static void load() {
		OPENINGPORTALMUSIC = register("openingportalmusic", SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("wellspring", "openingportalmusic")));
		OPENINGPORTALSFX = register("openingportalsfx", SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("wellspring", "openingportalsfx")));
		DZWIEKBLUBADRUGI = register("dzwiekblubadrugi", SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("wellspring", "dzwiekblubadrugi")));
		DZWIEKBLUBA = register("dzwiekbluba", SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("wellspring", "dzwiekbluba")));
		SEEDLING_IDLE = register("seedling-idle", SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("wellspring", "seedling-idle")));
		SEEDLING_HURT = register("seedling-hurt", SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("wellspring", "seedling-hurt")));
		SEEDLING_DEATH = register("seedling-death", SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("wellspring", "seedling-death")));
	}

	private static SoundEvent register(String registryname, SoundEvent element) {
		return Registry.register(BuiltInRegistries.SOUND_EVENT, Identifier.fromNamespaceAndPath(WellspringMod.MODID, registryname), element);
	}
}