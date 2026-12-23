package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.kinetics.drill.DrillBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Fixes Create issue #10587 (Mechanical Drills destroy experience orbs that touch them).
 */
@Mixin(value = DrillBlock.class, remap = false)
public abstract class Issue10587DrillExperienceMixin {
	@Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
	private void createfixes$spareExperience(BlockState state, Level level, BlockPos pos, Entity entity, CallbackInfo ci) {
		if (entity instanceof ExperienceOrb)
			ci.cancel();
	}
}
