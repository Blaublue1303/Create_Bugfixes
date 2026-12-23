package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.content.contraptions.actors.plough.PloughMovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Unbreakable;

/**
 * Fixes Create issue #10669 (a Mechanical Plough stops working after 1561 uses). The plough tills with a fake
 * player whose diamond hoe wears out. The hoe is now unbreakable; a hoe that is already gone is replaced.
 */
@Mixin(value = PloughMovementBehaviour.class, remap = false)
public abstract class Issue10669PloughBreakingMixin {
	@Inject(method = "getPlayer", at = @At("RETURN"))
	private void createfixes$unbreakableHoe(MovementContext context, CallbackInfoReturnable<?> cir) {
		if (!(cir.getReturnValue() instanceof Player player) || player.getMainHandItem().has(DataComponents.UNBREAKABLE))
			return;
		ItemStack hoe = new ItemStack(Items.DIAMOND_HOE);
		hoe.set(DataComponents.UNBREAKABLE, new Unbreakable(false));
		player.setItemInHand(InteractionHand.MAIN_HAND, hoe);
	}
}
