package org.studioquire.oldfaithful.saves.mixin;

import java.util.ArrayList;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.screen.LoadingDisplay;
import net.minecraft.world.storage.RegionWorldStorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.studioquire.oldfaithful.saves.SaveWarnings;

/**
 * Converting a world from the format before region files: vanilla prints a chunk that couldn't be converted (a full
 * disk, a damaged file) and then deletes every original all the same. Here, if any failed, the originals stay.
 */
@Mixin(RegionWorldStorageSource.class)
abstract class RegionWorldStorageSourceMixin {
	@Unique
	private long oldfaithful$failuresBefore;
	@Unique
	private boolean oldfaithful$told;

	@Inject(method = "convert", at = @At("HEAD"))
	private void oldfaithful$start(String saveName, LoadingDisplay display, CallbackInfoReturnable<Boolean> cir) {
		oldfaithful$failuresBefore = SaveWarnings.failures();
		oldfaithful$told = false;
	}

	@Inject(method = "writeDimensionData", at = @At(value = "INVOKE", target = "Ljava/io/IOException;printStackTrace()V"))
	private void oldfaithful$failed(CallbackInfo ci) {
		SaveWarnings.countFailure();
	}

	@WrapOperation(method = "convert", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/storage/RegionWorldStorageSource;deleteData(Ljava/util/ArrayList;IILnet/minecraft/client/gui/screen/LoadingDisplay;)V"))
	private void oldfaithful$keepOriginals(RegionWorldStorageSource source, ArrayList files, int index, int total, LoadingDisplay display,
			Operation<Void> original, String saveName, LoadingDisplay sameDisplay) {
		if (SaveWarnings.failures() == oldfaithful$failuresBefore) {
			original.call(source, files, index, total, display);
		} else if (!oldfaithful$told) {
			oldfaithful$told = true;
			SaveWarnings.conversionIncomplete(saveName);
		}
	}
}
