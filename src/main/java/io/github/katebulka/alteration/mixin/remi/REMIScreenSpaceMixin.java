package io.github.katebulka.alteration.mixin.remi;

import com.evandev.remi.config.ReliableEmiConfig;
import com.evandev.remi.integration.emi.Layout;
import dev.emi.emi.EmiRenderHelper;
import dev.emi.emi.config.EmiConfig;
import dev.emi.emi.config.SidebarType;
import dev.emi.emi.runtime.EmiDrawContext;
import dev.emi.emi.screen.EmiScreenManager;
import io.github.katebulka.alteration.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
		targets = "dev.emi.emi.screen.EmiScreenManager$ScreenSpace",
		remap = false,
		priority = 1000
)
public abstract class REMIScreenSpaceMixin {
	@Shadow
	public abstract SidebarType getType();

	@Inject(method = "render", at = @At("RETURN"))
	private void alteration$renderReturn(EmiDrawContext context, int mouseX, int mouseY, float delta, int startIndex, CallbackInfo ci) {
		if (!ModConfig.INSTANCE.emiRedesign) return;

		if (ReliableEmiConfig.isStackGroupsEnabled(getType())) {
			Layout.buildLayoutTiles((EmiScreenManager.ScreenSpace) (Object) this, context);
		}
	}
}
