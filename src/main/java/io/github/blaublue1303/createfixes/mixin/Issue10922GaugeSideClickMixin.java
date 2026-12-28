package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Fixes Create issue #10922 (clicking the left or bottom side of a Factory Gauge does not place a second one there). Such
 * a click lies exactly between two slots, and Create picked the occupied one for two of the four sides. Now the slot on
 * the side that was clicked is used.
 */
@Mixin(value = FactoryPanelBlock.class, remap = false)
public abstract class Issue10922GaugeSideClickMixin {
	@WrapOperation(method = "useItemOn", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/phys/BlockHitResult;getLocation()Lnet/minecraft/world/phys/Vec3;"))
	private Vec3 createfixes$towardsClickedSide(BlockHitResult hit, Operation<Vec3> original) {
		Vec3 location = original.call(hit);
		return location == null ? null : location.add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(0.125));
	}
}
