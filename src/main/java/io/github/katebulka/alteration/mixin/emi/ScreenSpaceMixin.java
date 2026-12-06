package io.github.katebulka.alteration.mixin.emi;

import com.llamalad7.mixinextras.sugar.Local;
import dev.emi.emi.EmiRenderHelper;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.config.EmiConfig;
import dev.emi.emi.config.SidebarSide;
import dev.emi.emi.config.SidebarTheme;
import dev.emi.emi.config.SidebarType;
import dev.emi.emi.runtime.EmiDrawContext;
import dev.emi.emi.screen.EmiScreenManager;
import io.github.katebulka.alteration.ModConfig;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
		targets = "dev.emi.emi.screen.EmiScreenManager$ScreenSpace",
		remap = false,
		priority = 1005
)
public abstract class ScreenSpaceMixin {
	@Unique
	private static final ResourceLocation SLOT_TEXTURE = ResourceLocation.withDefaultNamespace("container/slot");

	@Shadow
	@Final
	public int th;

	@Shadow
	public abstract int getWidth(int y);

	@Shadow
	public abstract int getX(int x, int y);

	@Shadow
	public abstract int getY(int x, int y);

	@Shadow
	public abstract int getRawOffsetFromMouse(int mouseX, int mouseY);

	@Shadow
	public abstract int getRawX(int off);

	@Shadow
	public abstract int getRawY(int off);

	@Unique
	private SidebarTheme alteration$getTheme() {
		EmiScreenManager.ScreenSpace self = (EmiScreenManager.ScreenSpace) (Object) this;

		for (SidebarSide side : SidebarSide.values()) {
			EmiScreenManager.SidebarPanel panel = EmiScreenManager.getPanelFor(side);

			if (panel != null && panel.getSpaces().contains(self)) {
				return panel.theme;
			}
		}

		return null;
	}

	@Inject(method = "render", at = @At(value = "INVOKE", target = "Ldev/emi/emi/runtime/EmiDrawContext;push()V"))
	private void alteration$renderSlots(EmiDrawContext context, int mouseX, int mouseY, float delta, int startIndex, CallbackInfo ci) {
		if (!ModConfig.INSTANCE.emiRedesign) return;

		if (alteration$getTheme() != SidebarTheme.VANILLA) return;

		for (int yo = 0; yo < this.th; ++yo) {
			for (int xo = 0; xo < this.getWidth(yo); ++xo) {
				int cx = this.getX(xo, yo);
				int cy = this.getY(xo, yo);

				context.raw().blitSprite(SLOT_TEXTURE, cx, cy, 18, 18);

//				if (EmiConfig.showHoverOverlay && mouseX >= cx && mouseX < cx + 18 && mouseY >= cy && mouseY < cy + 18) {
//					EmiRenderHelper.drawSlotHightlight(context, cx, cy, 18, 18, 0);
//				}
			}
		}
	}

	@Shadow
	public abstract SidebarType getType();

	@Inject(method = "render", at = @At("RETURN"))
	private void alteration$renderReturn(EmiDrawContext context, int mouseX, int mouseY, float delta, int startIndex, CallbackInfo ci) {
		if (!ModConfig.INSTANCE.emiRedesign) return;

		if (alteration$getTheme() != SidebarTheme.VANILLA) return;

		if (EmiConfig.showHoverOverlay) {
			int hover = this.getRawOffsetFromMouse(mouseX, mouseY);

			if (hover != -1) {
				int hx = this.getRawX(hover);
				int hy = this.getRawY(hover);

				EmiRenderHelper.drawSlotHightlight(context, hx, hy, 18, 18, 200);
			}
		}
	}
}
