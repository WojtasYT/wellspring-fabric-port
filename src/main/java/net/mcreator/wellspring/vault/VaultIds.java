package net.mcreator.wellspring.vault;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Odnajduje bloki skarbcow i klucze w rejestrze PO SLOWACH KLUCZOWYCH, wiec nie trzeba znac dokladnych nazw rejestrowych z MCreatora
 * (bastionvault / bastion_vault / BastionVault ...). Namespace musi byc "wellspring"; nazwa (bez '_', male litery) musi zawierac rodzaj
 * (endcity, bastion, ancient, jungle, fortress) i "vault"; klucz dodatkowo "key". Przy kilku trafieniach wygrywa najkrotsza nazwa.
 * Wynik jest logowany raz na start serwera ([Vault]) - sprawdz log, jesli cos nie dziala.
 */
public final class VaultIds {
	private static final Logger LOGGER = LogUtils.getLogger();
	public static final String[] KINDS = {"endcity", "bastion", "ancient", "jungle", "fortress"};
	private static boolean logged = false;

	private VaultIds() {
	}

	private static String norm(Identifier id) {
		return id.getPath().replace("_", "").toLowerCase(Locale.ROOT);
	}

	private static Identifier find(Registry<?> registry, String kind, boolean key) {
		Identifier best = null;
		for (Identifier id : registry.keySet()) {
			if (!"wellspring".equals(id.getNamespace()))
				continue;
			String n = norm(id);
			if (!n.contains(kind) || !n.contains("vault") || n.contains("key") != key)
				continue;
			if (best == null || id.getPath().length() < best.getPath().length())
				best = id;
		}
		return best;
	}

	/** Blok skarbca danego rodzaju albo null. */
	public static Block block(String kind) {
		Identifier id = find(BuiltInRegistries.BLOCK, kind, false);
		return id == null ? null : BuiltInRegistries.BLOCK.getValue(id);
	}

	/** Klucz do skarbca danego rodzaju albo null. */
	public static Item key(String kind) {
		Identifier id = find(BuiltInRegistries.ITEM, kind, true);
		return id == null ? null : BuiltInRegistries.ITEM.getValue(id);
	}

	/** Raz na uruchomienie: co znaleziono w rejestrze (i wszystkie wellspring:*vault* na wypadek nietypowych nazw). */
	public static void logOnce() {
		if (logged)
			return;
		logged = true;
		for (String k : KINDS) {
			Identifier b = find(BuiltInRegistries.BLOCK, k, false);
			Identifier i = find(BuiltInRegistries.ITEM, k, true);
			LOGGER.info("[Vault] rodzaj {}: blok={} klucz={}", k, b == null ? "BRAK" : b, i == null ? "BRAK" : i);
		}
		List<String> all = new ArrayList<>();
		for (Identifier id : BuiltInRegistries.BLOCK.keySet())
			if ("wellspring".equals(id.getNamespace()) && (norm(id).contains("vault") || norm(id).contains("key")))
				all.add("blok:" + id.getPath());
		for (Identifier id : BuiltInRegistries.ITEM.keySet())
			if ("wellspring".equals(id.getNamespace()) && norm(id).contains("key"))
				all.add("item:" + id.getPath());
		LOGGER.info("[Vault] wszystkie wellspring:*vault*/*key* w rejestrach: {}", all);
	}
}
