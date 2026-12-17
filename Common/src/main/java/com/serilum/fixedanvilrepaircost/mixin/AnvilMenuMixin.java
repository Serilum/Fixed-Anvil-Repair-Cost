package com.serilum.fixedanvilrepaircost.mixin;

import com.serilum.fixedanvilrepaircost.events.RepairEvent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import oshi.util.tuples.Triplet;

@Mixin(value = AnvilMenu.class, priority = 1001)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {
	public AnvilMenuMixin(@Nullable MenuType<?> menuType, int containerId, Inventory inventory, ContainerLevelAccess containerLevelAccess, ItemCombinerMenuSlotDefinition itemCombinerMenuSlotDefinition) {
		super(menuType, containerId, inventory, containerLevelAccess, itemCombinerMenuSlotDefinition);
	}

	@Shadow private int repairItemCountCost;
	@Final @Shadow private DataSlot cost;

	@Inject(method = "createResult()V", at = @At(value = "TAIL"))
	public void createResult(CallbackInfo ci) {
		ItemStack leftStack = this.inputSlots.getItem(0);
		ItemStack rightStack = this.inputSlots.getItem(1);

		Triplet<Integer, Integer, ItemStack> repair = RepairEvent.onVanillaMaterialRepair(leftStack, rightStack, repairItemCountCost);
		if (repair == null) {
			return;
		}

		cost.set(repair.getA());
		repairItemCountCost = repair.getB();
		this.resultSlots.setItem(0, repair.getC());
	}
}
