package io.github.blaublue1303.createfixes.fix;

import com.simibubi.create.AllItems;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.Unbreakable;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

/** The Cardboard Sword does not wear out, as in Create's next version. */
public final class CardboardSwordDurability {
	private CardboardSwordDurability() {}

	public static void apply(ModifyDefaultComponentsEvent event) {
		event.modify(AllItems.CARDBOARD_SWORD.get(),
			components -> components.set(DataComponents.UNBREAKABLE, new Unbreakable(false)));
	}
}
