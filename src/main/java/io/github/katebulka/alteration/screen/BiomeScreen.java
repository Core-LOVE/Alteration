package io.github.katebulka.alteration.screen;

import net.minecraft.client.gui.screens.CreateBuffetWorldScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;

import java.util.function.Consumer;

public class BiomeScreen extends CreateBuffetWorldScreen {
	public BiomeScreen(Screen p_232732_, WorldCreationContext p_232733_, Consumer<Holder<Biome>> p_232734_) {
		super(p_232732_, p_232733_, p_232734_);
	}
}
