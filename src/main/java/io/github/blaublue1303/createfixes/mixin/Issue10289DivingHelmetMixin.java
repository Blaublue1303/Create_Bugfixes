package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.equipment.armor.DivingHelmetItem;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;

/**
 * Fixes Create issue #10289 (the Diving Helmet gives no air while touching lava). In lava the helmet only used up air for
 * the fire protection and stopped there. If the player was under water at the same time, they drowned. Now helping
 * to breathe comes first.
 */
@Mixin(value = DivingHelmetItem.class, remap = false)
public abstract class Issue10289DivingHelmetMixin {
	@WrapOperation(method = "breatheUnderwater", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/entity/LivingEntity;isInLava()Z"))
	private static boolean createfixes$breathingFirst(LivingEntity entity, Operation<Boolean> original,
		@Local(argsOnly = true) LivingBreatheEvent event) {
		return event.canBreathe() && original.call(entity);
	}
}
