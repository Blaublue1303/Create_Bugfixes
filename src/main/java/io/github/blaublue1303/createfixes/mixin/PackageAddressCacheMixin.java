package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.logistics.box.PackageItem;

import io.github.blaublue1303.createfixes.fix.AddressPatterns;

/**
 * Speeds up comparing package addresses. Create turns both addresses into regular expressions and compiles them on
 * every comparison, for every package at every Frogport and Postbox. The results are now remembered, as in
 * Create's own change for the next version. The outcome of the comparison stays the same.
 */
@Mixin(value = PackageItem.class, remap = false)
public abstract class PackageAddressCacheMixin {
	@WrapOperation(method = "matchAddress(Ljava/lang/String;Ljava/lang/String;)Z", at = @At(value = "INVOKE",
		target = "Lnet/createmod/catnip/data/Glob;toRegexPattern(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"))
	private static String createfixes$rememberGlob(String glob, String errorMessage, Operation<String> original) {
		return AddressPatterns.regexOf(glob, g -> original.call(g, errorMessage));
	}

	@WrapOperation(method = "matchAddress(Ljava/lang/String;Ljava/lang/String;)Z", at = @At(value = "INVOKE",
		target = "Ljava/lang/String;matches(Ljava/lang/String;)Z"))
	private static boolean createfixes$rememberPattern(String address, String regex, Operation<Boolean> original) {
		return AddressPatterns.matches(address, regex);
	}
}
