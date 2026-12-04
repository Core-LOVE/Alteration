package io.github.katebulka.alteration.platform.neoforge;

//? neoforge {

/*import io.github.katebulka.alteration.AlterationMod;
import io.github.katebulka.alteration.ModConfig;
import io.github.katebulka.alteration.registry.ModAttributes;
import io.github.katebulka.alteration.registry.ModBlocks;
import io.github.katebulka.alteration.registry.ModDecorators;
import io.github.katebulka.alteration.registry.ModItems;
import io.github.katebulka.alteration.registry.ModSoundEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import io.github.katebulka.alteration.registry.ModRegistry;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

@Mod(AlterationMod.MOD_ID)
public class NeoforgeEntrypoint {
	private static <T> void registerBus(IEventBus modEventBus, ResourceKey<? extends Registry<T>> registryKey, HashMap<ResourceLocation, Supplier<T>> map) {
		Map<String, DeferredRegister<T>> registers = new HashMap<>();

		map.forEach((id, supplier) -> {
			registers.computeIfAbsent(id.getNamespace(), namespace -> DeferredRegister.create(registryKey, namespace)).register(id.getPath(), supplier);
		});

		registers.values().forEach(reg -> reg.register(modEventBus));
	}

	public static void register(IEventBus modEventBus) {
		ModSoundEvents.initialize();
		ModAttributes.initialize();
		ModBlocks.initialize();
		ModItems.initialize();
		ModDecorators.initialize();

		registerBus(modEventBus, Registries.SOUND_EVENT, ModSoundEvents.MAP);
		registerBus(modEventBus, Registries.ATTRIBUTE, ModAttributes.MAP);
		registerBus(modEventBus, Registries.BLOCK, ModBlocks.MAP);
		registerBus(modEventBus, Registries.ITEM, ModItems.MAP);
		registerBus(modEventBus, Registries.TREE_DECORATOR_TYPE, ModDecorators.MAP);
	}

	public NeoforgeEntrypoint(IEventBus modEventBus, ModContainer modContainer) throws IOException {
		ModConfig.load();
		register(modEventBus);
		AlterationMod.onInitialize();
	}
}
*///?}
