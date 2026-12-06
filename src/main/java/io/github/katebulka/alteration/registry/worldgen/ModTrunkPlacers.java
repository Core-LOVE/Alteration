package io.github.katebulka.alteration.registry.worldgen;

import com.google.common.base.Suppliers;
import com.mojang.serialization.MapCodec;
import io.github.katebulka.alteration.AlterationMod;
import io.github.katebulka.alteration.content.placer.trunk.ForkTrunkPlacer;
import io.github.katebulka.alteration.content.placer.trunk.SproutTrunkPlacer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.trunkplacers.GiantTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import java.util.HashMap;
import java.util.function.Supplier;

public class ModTrunkPlacers {
	public static final HashMap<ResourceLocation, Supplier<TrunkPlacerType<?>>> MAP = new HashMap<>();

	private static <T extends TrunkPlacer> Supplier<TrunkPlacerType<T>> register(String name, MapCodec<T> codec) {
		ResourceLocation id = AlterationMod.id(name);

		Supplier<TrunkPlacerType<T>> supplier = Suppliers.memoize(() -> new TrunkPlacerType<>(codec));

		MAP.put(id, (Supplier) supplier);
		return supplier;
	}

	public static final Supplier<TrunkPlacerType<GiantTrunkPlacer>> GIANT_TRUNK = register("giant", GiantTrunkPlacer.CODEC);
	public static final Supplier<TrunkPlacerType<ForkTrunkPlacer>> FORK_TRUNK = register("fork", ForkTrunkPlacer.CODEC);
	public static final Supplier<TrunkPlacerType<SproutTrunkPlacer>> SPROUT_TRUNK = register("sprout", SproutTrunkPlacer.CODEC);

	public static void initialize() {

	}
}
