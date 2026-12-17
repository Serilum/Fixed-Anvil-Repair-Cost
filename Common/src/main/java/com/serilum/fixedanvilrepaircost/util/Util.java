package com.serilum.fixedanvilrepaircost.util;

import com.serilum.fixedanvilrepaircost.config.ConfigHandler;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import oshi.util.tuples.Triplet;

public class Util {
	public static int getCombinedRepairDamage(ItemStack leftstack, ItemStack rightstack) {
		int maxdamage = leftstack.getMaxDamage();
		int leftdurability = maxdamage - leftstack.getDamageValue();
		int rightdurability = maxdamage - rightstack.getDamageValue();

		int newdamage = maxdamage - (leftdurability + rightdurability + maxdamage * 12 / 100);
		if (newdamage < 0) {
			newdamage = 0;
		}

		return newdamage;
	}

	public static Triplet<Integer, Integer, ItemStack> getMaterialRepair(ItemStack leftStack, ItemStack rightStack) {
		int levelCost = ConfigHandler.repairCostLevelAmount;
		int materialCost = ConfigHandler.repairCostMaterialAmount;
		if (levelCost < 1 && materialCost < 1) {
			return null;
		}

		if (materialCost > rightStack.getCount()) {
			return new Triplet<>(levelCost, materialCost, ItemStack.EMPTY);
		}

		ItemStack newOutput = leftStack.copy();
		int materialsUsed = materialCost;
		if (materialCost >= 1) {
			int currentDamage = leftStack.getDamageValue();
			int maxDamage = leftStack.getMaxDamage();
			int repairAmount = (int)(maxDamage * ConfigHandler.percentRepairedPerAction);

			currentDamage -= repairAmount;
			if (currentDamage < 0) {
				currentDamage = 0;
			}

			newOutput.setDamageValue(currentDamage);
		}
		else {
			materialsUsed = repairPerVanillaMaterial(newOutput, rightStack.getCount());
		}

		int newLevelCost = levelCost;
		if (levelCost < 1) {
			newLevelCost = getPriorWorkCost(leftStack, rightStack) + materialsUsed;
		}

		return new Triplet<>(newLevelCost, materialsUsed, newOutput);
	}

	public static boolean isVanillaMaterialRepair(ItemStack leftStack, ItemStack rightStack, int materialsUsed) {
		if (materialsUsed < 1) {
			return false;
		}

		return repairPerVanillaMaterial(leftStack.copy(), rightStack.getCount()) == materialsUsed;
	}

	public static int repairPerVanillaMaterial(ItemStack itemstack, int availablematerials) {
		int materialsused = 0;
		int repairamount = getVanillaRepairAmountPerMaterial(itemstack);

		while (repairamount > 0 && materialsused < availablematerials) {
			itemstack.setDamageValue(itemstack.getDamageValue() - repairamount);
			materialsused++;
			repairamount = getVanillaRepairAmountPerMaterial(itemstack);
		}

		return materialsused;
	}

	public static int getVanillaRepairAmountPerMaterial(ItemStack itemstack) {
		return Math.min(itemstack.getDamageValue(), itemstack.getMaxDamage() / 4);
	}

	public static int getPriorWorkCost(ItemStack leftstack, ItemStack rightstack) {
		return leftstack.getOrDefault(DataComponents.REPAIR_COST, 0) + rightstack.getOrDefault(DataComponents.REPAIR_COST, 0);
	}
}
