package io.github.blaublue1303.createfixes.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;

import net.minecraft.nbt.CompoundTag;

/**
 * Fixes Create issues #10408 and #8135 (a Packager is not saved). A Packager also saves the last stock it has seen. If
 * one item in there could not be written, the whole block was skipped with an error, and its package was lost. The
 * remembered stock is not important, so now only that part is left out and read again later.
 */
@Mixin(value = PackagerBlockEntity.class, remap = false)
public abstract class Issue10408PackagerSaveMixin {
	@WrapOperation(method = "write", at = @At(value = "INVOKE", target = "Ljava/util/Optional;orElseThrow()Ljava/lang/Object;"))
	private Object createfixes$saveWithoutStock(Optional<?> encoded, Operation<Object> original) {
		return encoded.isPresent() ? original.call(encoded) : new CompoundTag();
	}
}
