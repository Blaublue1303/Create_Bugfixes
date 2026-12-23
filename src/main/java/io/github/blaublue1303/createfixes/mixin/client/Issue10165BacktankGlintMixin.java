package io.github.blaublue1303.createfixes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.equipment.armor.BacktankArmorLayer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/**
 * Fixes worn Backtanks that always shine as if they were enchanted (Create PR #10165).
 */
@Mixin(value = BacktankArmorLayer.class, remap = false)
public abstract class Issue10165BacktankGlintMixin {
	@WrapOperation(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
		at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;getFoilBuffer(Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/renderer/RenderType;ZZ)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
	private VertexConsumer createfixes$glintOnlyIfEnchanted(MultiBufferSource buffer, RenderType type, boolean isItem, boolean glint,
		Operation<VertexConsumer> original, @Local(argsOnly = true) LivingEntity entity) {
		return original.call(buffer, type, isItem, glint && entity.getItemBySlot(EquipmentSlot.CHEST).hasFoil());
	}
}
