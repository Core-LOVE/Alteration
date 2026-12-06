package io.github.katebulka.alteration.mixin.client;

import io.github.katebulka.alteration.ModConfig;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
		value = CreativeModeTab.class
)
public abstract class CreativeModeTabMixin {
	@Shadow
	private CreativeModeTab.Type type;

	@Inject(method = "getType", at = @At("RETURN"), cancellable = true)
	private void alteration$getType(CallbackInfoReturnable<CreativeModeTab.Type> cir) {
		if (!ModConfig.INSTANCE.creativeInventoryNoSavedHotbars) return;

		if (this.type == CreativeModeTab.Type.HOTBAR) {
			cir.setReturnValue(CreativeModeTab.Type.CATEGORY);
		}
	}
}
