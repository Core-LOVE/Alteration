package io.github.katebulka.alteration.mixin.client;

import net.minecraft.client.gui.screens.worldselection.EditGameRulesScreen;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(
		value = EditGameRulesScreen.class
)
public abstract class EditGameRulesMixin {
}
