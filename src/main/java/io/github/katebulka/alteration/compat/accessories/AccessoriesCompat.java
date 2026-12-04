package io.github.katebulka.alteration.compat.accessories;

import io.github.katebulka.alteration.ModConfig;
import io.github.katebulka.alteration.ModHelper;
import org.joml.Vector2d;

import java.util.HashMap;
import java.util.LinkedHashMap;

public class AccessoriesCompat {
	public static final LinkedHashMap<String, Vector2d> SURVIVAL_SLOTS = new LinkedHashMap<>();
	public static final LinkedHashMap<String, Vector2d> CREATIVE_SLOTS = new LinkedHashMap<>();

	public static void reload() {
		SURVIVAL_SLOTS.clear();
		CREATIVE_SLOTS.clear();

		if (ModConfig.INSTANCE == null || ModConfig.INSTANCE.accessoriesSlots == null || !ModHelper.isModLoaded("accessories")) return;

		for (String entry : ModConfig.INSTANCE.accessoriesSlots) {
			if (entry == null || entry.isBlank()) continue;

			String[] parts = entry.split(":");

			if (parts.length != 5) continue;

			try {
				String id = parts[0].trim();
				double survivalX = Double.parseDouble(parts[1].trim());
				double survivalY = Double.parseDouble(parts[2].trim());
				double creativeX = Double.parseDouble(parts[3].trim());
				double creativeY = Double.parseDouble(parts[4].trim());

				if (!id.isEmpty()) {
					SURVIVAL_SLOTS.put(id, new Vector2d(survivalX, survivalY));
					CREATIVE_SLOTS.put(id, new Vector2d(creativeX, creativeY));
				}
			} catch (NumberFormatException ignored) {

			}
		}
	}
}
