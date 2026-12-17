package com.serilum.fixedanvilrepaircost.events;

import com.serilum.fixedanvilrepaircost.config.ConfigHandler;
import com.serilum.fixedanvilrepaircost.util.Util;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import oshi.util.tuples.Triplet;

public class RepairEvent {
	public static Triplet<Integer, Integer, ItemStack> onRepairEvent(AnvilMenu anvilmenu, ItemStack leftstack, ItemStack rightstack, ItemStack outputstack, String itemName, long baseCost, Player player) {
		if (rightstack.isEmpty() || rightstack.getItem().equals(Items.ENCHANTED_BOOK)) {
			return null;
		}

		if (!leftstack.isDamaged()) {
			return null;
		}

		int levelcost = ConfigHandler.repairCostLevelAmount;
		if (leftstack.getItem().equals(rightstack.getItem())) {
			if (levelcost < 1 || rightstack.isEnchanted()) {
				return null;
			}

			int combineddamage = Util.getCombinedRepairDamage(leftstack, rightstack);
			if (combineddamage >= leftstack.getDamageValue()) {
				return null;
			}

			ItemStack combinedoutput = leftstack.copy();
			combinedoutput.setDamageValue(combineddamage);
			return new Triplet<>(levelcost, 0, combinedoutput);
		}

		Item leftitem = leftstack.getItem();
		if (!leftitem.isValidRepairItem(leftstack, rightstack)) {
			return null;
		}

		return Util.getMaterialRepair(leftstack, rightstack);
	}

	public static Triplet<Integer, Integer, ItemStack> onVanillaMaterialRepair(ItemStack leftStack, ItemStack rightStack, int materialsUsedByVanilla) {
		if (!leftStack.isDamaged()) {
			return null;
		}

		Item leftItem = leftStack.getItem();
		if (leftItem.isValidRepairItem(leftStack, rightStack)) {
			return null;
		}

		if (!Util.isVanillaMaterialRepair(leftStack, rightStack, materialsUsedByVanilla)) {
			return null;
		}

		return Util.getMaterialRepair(leftStack, rightStack);
	}
}
