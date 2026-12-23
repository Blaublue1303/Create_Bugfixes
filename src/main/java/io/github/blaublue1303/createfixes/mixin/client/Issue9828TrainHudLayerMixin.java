package io.github.blaublue1303.createfixes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.simibubi.create.foundation.events.ClientEvents;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * Fixes Create issue #9828 (the train display is hidden behind the experience level).
 */
@Mixin(value = ClientEvents.class, remap = false)
public abstract class Issue9828TrainHudLayerMixin {
	@ModifyExpressionValue(method = "registerGuiOverlays", at = @At(value = "FIELD",
		target = "Lnet/neoforged/neoforge/client/gui/VanillaGuiLayers;EXPERIENCE_BAR:Lnet/minecraft/resources/ResourceLocation;"))
	private static ResourceLocation createfixes$aboveExperienceLevel(ResourceLocation bar) {
		return VanillaGuiLayers.EXPERIENCE_LEVEL;
	}
}
