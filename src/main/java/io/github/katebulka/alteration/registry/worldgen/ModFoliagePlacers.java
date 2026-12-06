package io.github.katebulka.alteration.registry.worldgen;

import com.google.common.base.Suppliers;
import com.mojang.serialization.MapCodec;
import io.github.katebulka.alteration.AlterationMod;
import io.github.katebulka.alteration.content.placer.foliage.FancyConiferousPlacer;
import io.github.katebulka.alteration.content.placer.foliage.FineConiferousFoliagePlacer;
import io.github.katebulka.alteration.content.placer.foliage.HangConiferousFoliagePlacer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

import java.util.HashMap;
import java.util.function.Supplier;

public class ModFoliagePlacers {
	public static final HashMap<ResourceLocation, Supplier<FoliagePlacerType<?>>> MAP = new HashMap<>();

	private static <T extends FoliagePlacer> Supplier<FoliagePlacerType<T>> register(String name, MapCodec<T> codec) {
		ResourceLocation id = AlterationMod.id(name);

		Supplier<FoliagePlacerType<T>> supplier = Suppliers.memoize(() -> new FoliagePlacerType<>(codec));

		MAP.put(id, (Supplier) supplier);
		return supplier;
	}

	public static final Supplier<FoliagePlacerType<FancyConiferousPlacer>> FANCY_CONIFEROUS = register("fancy_coniferous", FancyConiferousPlacer.CODEC);
	public static final Supplier<FoliagePlacerType<FineConiferousFoliagePlacer>> FINE_CONIFEROUS = register("fine_coniferous", FineConiferousFoliagePlacer.CODEC);
	public static final Supplier<FoliagePlacerType<HangConiferousFoliagePlacer>> HANG_CONIFEROUS = register("hang_coniferous", HangConiferousFoliagePlacer.CODEC);

	public static void initialize() {

	}
}
