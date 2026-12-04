package io.github.katebulka.alteration.compat.accessories;

import com.mojang.datafixers.util.Pair;
import io.wispforest.accessories.api.AccessoriesAPI;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import io.wispforest.accessories.api.events.AllowEntityModificationCallback;
import io.wispforest.accessories.api.menu.AccessoriesBasedSlot;
import io.wispforest.accessories.api.slot.SlotReference;
import io.wispforest.accessories.api.slot.SlotType;
import io.wispforest.accessories.menu.AccessoriesInternalSlot;
import io.wispforest.accessories.pond.AccessoriesLivingEntityExtension;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class TrinketSlot extends Slot {
	private static final ResourceLocation SLOT_TEXTURE = ResourceLocation.withDefaultNamespace("container/slot");
	private static final ResourceLocation BLOCKS_ATLAS = ResourceLocation.withDefaultNamespace("textures/atlas/blocks.png");
	private static final SimpleContainer DUMMY = new SimpleContainer(1);

	public final Player player;
	public final String slotType;
	public final int slotIndex;

	public TrinketSlot(Player player, String type, int index, int x, int y) {
		super(DUMMY, 0, x, y);
		this.player = player;
		this.slotType = type;
		this.slotIndex = index;
	}

	public void renderTrinketSlotBackground(GuiGraphics gui, int x, int y) {
		gui.blitSprite(SLOT_TEXTURE, x + this.x - 1, y + this.y - 1, 18, 18);
	}

	public void renderTrinketSlotBackground(GuiGraphics gui, int x, int y, Slot slot) {
		gui.blitSprite(SLOT_TEXTURE, x + slot.x - 1, y + slot.y - 1, 18, 18);
	}

	@Nullable
	private AccessoriesContainer getAccContainer() {
		AccessoriesCapability cap = AccessoriesCapability.get(player);
		return cap != null ? cap.getContainers().get(slotType) : null;
	}

	@Override
	public ItemStack getItem() {
		AccessoriesContainer container = getAccContainer();

		if (container != null && slotIndex < container.getAccessories().getContainerSize()) {
			return container.getAccessories().getItem(slotIndex);
		}

		return ItemStack.EMPTY;
	}

	@Override
	public void set(ItemStack stack) {
		AccessoriesContainer container = getAccContainer();

		if (container != null && slotIndex < container.getAccessories().getContainerSize()) {
			container.getAccessories().setItem(slotIndex, stack);
			this.setChanged();
		}
	}

	@Override
	public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
		AccessoriesContainer container = getAccContainer();

		if (container != null) {
			((AccessoriesLivingEntityExtension) this.player).onEquipItem(container.createReference(this.slotIndex), oldStack, newStack);
		}

		super.setByPlayer(newStack, oldStack);
	}

	@Override
	public ItemStack remove(int amount) {
		AccessoriesContainer container = getAccContainer();

		if (container != null && slotIndex < container.getAccessories().getContainerSize()) {
			return container.getAccessories().removeItem(slotIndex, amount);
		}

		return ItemStack.EMPTY;
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		AccessoriesContainer container = getAccContainer();

		if (container == null || slotIndex >= container.getAccessories().getContainerSize()) {
			return false;
		}

		return AccessoriesAPI.canInsertIntoSlot(stack, SlotReference.of(this.player, this.slotType, this.slotIndex));
	}

	@Override
	public boolean mayPickup(Player player) {
		AccessoriesContainer container = getAccContainer();

		if (container == null || slotIndex >= container.getAccessories().getContainerSize()) {
			return false;
		}

		return AccessoriesAPI.canUnequip(this.getItem(), SlotReference.of(this.player, this.slotType, this.slotIndex));
	}

	@Override
	public boolean isActive() {
		AccessoriesContainer container = getAccContainer();
		return container != null && slotIndex < container.getAccessories().getContainerSize();
	}

	@Override
	public int getMaxStackSize(ItemStack stack) {
		return AccessoriesAPI.getOrDefaultAccessory(stack).maxStackSize(stack);
	}

	@Nullable
	@Override
	public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
		AccessoriesContainer container = getAccContainer();
		SlotType type = container != null ? container.slotType() : null;
		ResourceLocation icon = type != null ? type.icon() : SlotType.EMPTY_SLOT_ICON;

		return Pair.of(BLOCKS_ATLAS, icon);
	}
}
