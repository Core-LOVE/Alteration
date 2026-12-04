package io.github.katebulka.alteration.mixin;

import io.github.katebulka.alteration.compat.accessories.AccessoriesCompat;
import io.github.katebulka.alteration.compat.accessories.TrinketSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
		value = InventoryMenu.class
)
public abstract class InventoryMenuMixin extends AbstractContainerMenu {
	protected InventoryMenuMixin(MenuType<?> menuType, int containerId) {
		super(menuType, containerId);
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void alteration$init(Inventory inventory, boolean active, Player player, CallbackInfo ci) {
		AccessoriesCompat.SURVIVAL_SLOTS.forEach((id, vec) -> {
			int x = (int) vec.x;
			int y = (int) vec.y;

			this.addSlot(new TrinketSlot(player, id, 0, x, y));
		});
	}
}
