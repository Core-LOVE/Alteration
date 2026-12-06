package io.github.katebulka.alteration.registry;

import io.github.katebulka.alteration.registry.worldgen.ModDecorators;
import io.github.katebulka.alteration.registry.worldgen.ModFoliagePlacers;
import io.github.katebulka.alteration.registry.worldgen.ModTrunkPlacers;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

//? if fabric {
//?} else if neoforge {
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.bus.api.IEventBus;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
//?} else if forge {
//?}


public class ModRegistry {
	//? if fabric {
	/*public static void initializeFabric() {
		ModSoundEvents.MAP.forEach((id, supplier) -> Registry.registerForHolder(BuiltInRegistries.SOUND_EVENT, id, supplier.get()));
		ModAttributes.MAP.forEach((id, supplier) -> Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, id, supplier.get()));
		ModBlocks.MAP.forEach((id, supplier) -> Registry.registerForHolder(BuiltInRegistries.BLOCK, id, supplier.get()));
		ModItems.MAP.forEach((id, supplier) -> Registry.registerForHolder(BuiltInRegistries.ITEM, id, supplier.get()));
		ModDecorators.MAP.forEach((id, supplier) -> Registry.registerForHolder(BuiltInRegistries.TREE_DECORATOR_TYPE, id, supplier.get()));
		ModTrunkPlacers.MAP.forEach((id, supplier) -> Registry.registerForHolder(BuiltInRegistries.TRUNK_PLACER_TYPE, id, supplier.get()));
		ModFoliagePlacers.MAP.forEach((id, supplier) -> Registry.registerForHolder(BuiltInRegistries.FOLIAGE_PLACER_TYPE, id, supplier.get()));
	}

	*///?} else if neoforge {
	private static <T> void registerBus(IEventBus modEventBus, ResourceKey<? extends Registry<T>> registryKey, HashMap<ResourceLocation, Supplier<T>> map) {
		Map<String, DeferredRegister<T>> registers = new HashMap<>();

		map.forEach((id, supplier) -> {
			registers.computeIfAbsent(id.getNamespace(), namespace -> DeferredRegister.create(registryKey, namespace)).register(id.getPath(), supplier);
		});

		registers.values().forEach(reg -> reg.register(modEventBus));
	}

	public static void initializeNeoForge(IEventBus modEventBus) {
		registerBus(modEventBus, Registries.SOUND_EVENT, ModSoundEvents.MAP);
		registerBus(modEventBus, Registries.ATTRIBUTE, ModAttributes.MAP);
		registerBus(modEventBus, Registries.BLOCK, ModBlocks.MAP);
		registerBus(modEventBus, Registries.ITEM, ModItems.MAP);
		registerBus(modEventBus, Registries.TREE_DECORATOR_TYPE, ModDecorators.MAP);
		registerBus(modEventBus, Registries.TRUNK_PLACER_TYPE, ModTrunkPlacers.MAP);
	}
	//?} else if forge {
	/**///?}
}
