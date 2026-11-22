package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity;

import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;

/**
 * Fixes Create issue #8087 (Potato Cannon projectiles ignore gravity and fly up forever).
 *
 * <p>Since Minecraft 1.20.5 {@link AbstractHurtingProjectile} pushes itself forward every tick by
 * {@code accelerationPower} (default 0.1) in its current direction of travel. Potato projectiles
 * only pull down by {@code 0.05 * gravityMultiplier}, so a shot aimed upwards keeps speeding up
 * instead of falling back. In 1.20.1 this push was zero for potato projectiles.
 *
 * <p>The fix sets the push back to zero before each tick, so drag and Create's own gravity
 * decide the flight path again.
 */
@Mixin(value = PotatoProjectileEntity.class, remap = false)
public abstract class PotatoProjectileGravityMixin {

	@Inject(method = "tick", at = @At("HEAD"))
	private void createfixes$disableSelfAcceleration(CallbackInfo ci) {
		((AbstractHurtingProjectile) (Object) this).accelerationPower = 0;
	}
}
