package io.github.blaublue1303.createfixes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.schematics.client.SchematicEditScreen;

import net.minecraft.client.KeyboardHandler;

/**
 * Fixes pasting coordinates like "100, 64, -20" into the schematic position window (Create PR #10696). Create removed
 * the spaces but threw the result away.
 */
@Mixin(value = SchematicEditScreen.class, remap = false)
public abstract class Issue10696SchematicPasteMixin {
	@WrapOperation(method = "keyPressed", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/KeyboardHandler;getClipboard()Ljava/lang/String;"))
	private String createfixes$withoutSpaces(KeyboardHandler keyboard, Operation<String> original) {
		String text = original.call(keyboard);
		return text == null ? null : text.replace(" ", "");
	}
}
