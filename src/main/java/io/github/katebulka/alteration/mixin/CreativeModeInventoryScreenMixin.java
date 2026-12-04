package io.github.katebulka.alteration.mixin;

import io.github.katebulka.alteration.compat.accessories.AccessoriesCompat;
import io.github.katebulka.alteration.compat.accessories.TrinketSlot;
import io.github.katebulka.alteration.mixin.accessor.SlotAccessor;
import io.github.katebulka.alteration.mixin.accessor.SlotWrapperAccessor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import org.joml.Vector2d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
		value = CreativeModeInventoryScreen.class
)
public abstract class CreativeModeInventoryScreenMixin extends EffectRenderingInventoryScreen<CreativeModeInventoryScreen.ItemPickerMenu> {
	@Shadow
	private static CreativeModeTab selectedTab;

	@Shadow
	private boolean hasClickedOutside;

	public CreativeModeInventoryScreenMixin(CreativeModeInventoryScreen.ItemPickerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
	}

	@Unique
	private static TrinketSlot alteration$unwrapTrinket(Slot slot) {
		if (slot instanceof TrinketSlot trinket) return trinket;
		if (slot instanceof SlotWrapperAccessor wrap && wrap.alteration$getTarget() instanceof TrinketSlot trinket) return trinket;

		return null;
	}

	@Inject(method = "selectTab", at = @At("TAIL"))
	private void alteration$selectTab(CreativeModeTab tab, CallbackInfo ci) {
		if (tab.getType() != CreativeModeTab.Type.INVENTORY) return;

		for (Slot slot : this.menu.slots) {
			TrinketSlot trinket = alteration$unwrapTrinket(slot);
			if (trinket != null) {
				Vector2d pos = AccessoriesCompat.CREATIVE_SLOTS.get(trinket.slotType);
				if (pos != null) {
					((SlotAccessor) slot).alteration$setX((int) pos.x);
					((SlotAccessor) slot).alteration$setY((int) pos.y);
				}
			}
		}
	}

	@Inject(method = "renderBg", at = @At("TAIL"))
	private void alteration$renderBg(GuiGraphics gui, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
		if (selectedTab.getType() != CreativeModeTab.Type.INVENTORY) return;

		for (Slot slot : this.menu.slots) {
			TrinketSlot trinket = alteration$unwrapTrinket(slot);

			if (trinket != null && slot.isActive()) {
				trinket.renderTrinketSlotBackground(gui, this.leftPos, this.topPos, slot);
			}
		}
	}

	@Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
	private void alteration$hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton, CallbackInfoReturnable<Boolean> cir) {
		if (selectedTab.getType() == CreativeModeTab.Type.INVENTORY && this.hoveredSlot != null) {
			TrinketSlot trinket = alteration$unwrapTrinket(this.hoveredSlot);
			if (trinket != null && this.hoveredSlot.isActive()) {
				this.hasClickedOutside = false;
				cir.setReturnValue(false);
			}
		}
	}
}
