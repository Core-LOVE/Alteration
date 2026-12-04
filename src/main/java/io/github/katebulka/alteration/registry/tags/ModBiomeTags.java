package io.github.katebulka.alteration.registry.tags;

import io.github.katebulka.alteration.AlterationMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

public class ModBiomeTags {
	private static TagKey<Biome> register(String name) {
		return TagKey.create(Registries.BIOME, AlterationMod.id(name));
	}

	public static final TagKey<Biome> BUFFER_HIDDEN = register("buffet_hidden");

	public static void register() {

	}
}
