package io.github.blaublue1303.createfixes.gametest;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.armor.DivingHelmetItem;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;

/** Diving Helmet next to lava (Create #10289). In a class of its own because older Create versions use another event. */
final class DivingHelmetCheck {
	private DivingHelmetCheck() {}

	static void run(GameTestHelper helper) {
		Zombie diver = new Zombie(EntityType.ZOMBIE, helper.getLevel()) {
			@Override
			public boolean isInLava() {
				return true;
			}
		};
		ItemStack backtank = AllItems.COPPER_BACKTANK.asStack();
		backtank.set(AllDataComponents.BACKTANK_AIR, 500);
		diver.setItemSlot(EquipmentSlot.HEAD, AllItems.COPPER_DIVING_HELMET.asStack());
		diver.setItemSlot(EquipmentSlot.CHEST, backtank);
		LivingBreatheEvent drowning = new LivingBreatheEvent(diver, false, 1, 0);
		DivingHelmetItem.breatheUnderwater(drowning);
		helper.assertTrue(drowning.canBreathe(), "The helmet gives no air");
	}
}
