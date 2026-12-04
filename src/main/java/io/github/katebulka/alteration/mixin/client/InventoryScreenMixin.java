package io.github.katebulka.alteration.mixin.client;

import io.github.katebulka.alteration.compat.accessories.TrinketSlot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
		value = InventoryScreen.class
)
public abstract class InventoryScreenMixin extends EffectRenderingInventoryScreen<InventoryMenu> {
	public InventoryScreenMixin(InventoryMenu p_98701_, Inventory p_98702_, Component p_98703_) {
		super(p_98701_, p_98702_, p_98703_);
	}

	@Inject(method = "renderBg", at = @At("TAIL"))
	private void alteration$renderBg(GuiGraphics gui, float tick, int mouseX, int mouseY, CallbackInfo cl) {
		for (Slot slot : this.menu.slots) {
			if (slot instanceof TrinketSlot && slot.isActive()) {
				((TrinketSlot) slot).renderTrinketSlotBackground(gui, this.leftPos, this.topPos);
			}
		}
	}
}
