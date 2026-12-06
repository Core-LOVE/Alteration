package io.github.katebulka.alteration.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.katebulka.alteration.ModConfig;
import io.github.katebulka.alteration.ModHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
		value = CreativeModeInventoryScreen.class
)
public abstract class CreativeModeInventoryScreenMixin extends EffectRenderingInventoryScreen<CreativeModeInventoryScreen.ItemPickerMenu> {
	public CreativeModeInventoryScreenMixin(CreativeModeInventoryScreen.ItemPickerMenu abstractContainerMenu, Inventory inventory, Component component) {
		super(abstractContainerMenu, inventory, component);
	}

	@Shadow
	public abstract boolean isInventoryOpen();

	@WrapOperation(method = "<clinit>", at = @At(value = "NEW", target = "(I)Lnet/minecraft/world/SimpleContainer;"))
	private static SimpleContainer alteration$init(int size, Operation<SimpleContainer> original) {
		return original.call(144);
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void alteration$initReturn(CallbackInfo ci) {
		this.imageHeight = 136 + ModHelper.getCreativeHeight();
	}

	@Inject(method = "selectTab", at = @At("TAIL"))
	private void alteration$selectTab(CreativeModeTab tab, CallbackInfo ci) {
		int targetHeight = (tab.getType() == CreativeModeTab.Type.INVENTORY) ? 136 : 136 + ModHelper.getCreativeHeight();

		if (this.imageHeight != targetHeight) {
			int oldTopPos = this.topPos;
			this.imageHeight = targetHeight;
			this.topPos = (this.height - this.imageHeight) / 2;
			int deltaY = this.topPos - oldTopPos;

			for (GuiEventListener child : this.children()) {
				if (child instanceof AbstractWidget widget && widget.getClass().getName().contains("ItemGroupButtonWidget")) {
					widget.setY(widget.getY() + deltaY);
				}
			}
		}
	}

	@ModifyConstant(method = "slotClicked", constant = @Constant(intValue = 45))
	private int alteration$slotClicked(int original) {
		return ModConfig.INSTANCE.creativeInventoryRows * 9;
	}

	@ModifyConstant(method = {"insideScrollbar", "mouseDragged", "renderBg"}, constant = @Constant(intValue = 112))
	private int alteration$scrollbarHeight(int original) {
		return original + ModHelper.getCreativeHeight();
	}

	@WrapOperation(method = "renderBg", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"))
	private void alteration$renderBg(GuiGraphics gui, ResourceLocation texture, int x, int y, int u, int v, int width, int height, Operation<Void> original) {
		int extra = ModHelper.getCreativeRows();

		if (extra == 0 || this.isInventoryOpen()) {
			original.call(gui, texture, x, y, u, v, width, height);
			return;
		}

		if (extra < 0) {
			int topHeight = Math.max(18, 90 + extra * 18);
			original.call(gui, texture, x, y, u, v, width, topHeight);
			original.call(gui, texture, x, y + topHeight, u, v + 90, width, 46);

			return;
		}

		original.call(gui, texture, x, y, u, v, width, 90);

		int current = y + 90;

		for (int i = 0; i < extra; i++) {
			original.call(gui, texture, x, current, u, v + 72, width, 18);
			current += 18;
		}

		original.call(gui, texture, x, current, u, v + 90, width, 46);
	}
}
