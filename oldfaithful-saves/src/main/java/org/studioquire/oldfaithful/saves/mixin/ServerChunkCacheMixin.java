package org.studioquire.oldfaithful.saves.mixin;

import java.util.List;

import net.minecraft.client.gui.screen.LoadingDisplay;
import net.minecraft.server.world.chunk.ServerChunkCache;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.storage.ChunkStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.studioquire.oldfaithful.saves.ChunkLoad;
import org.studioquire.oldfaithful.saves.Committer;
import org.studioquire.oldfaithful.saves.FailedSaves;

/** A full save (save-all, stopping the server) is on disk when it returns. */
@Mixin(ServerChunkCache.class)
abstract class ServerChunkCacheMixin {
	@Shadow
	private ChunkStorage storage;
	@Shadow
	private List chunks;

	/** A chunk shown in place of one still on disk (ChunkLoad) isn't populated, so nothing spills into its neighbours. */
	@Inject(method = "decorate", at = @At("HEAD"), cancellable = true)
	private void oldfaithful$noDecorate(ChunkSource source, int x, int z, CallbackInfo ci) {
		if (ChunkLoad.isProtectedIn(storage, x, z)) ci.cancel();
	}

	@Inject(method = "save", at = @At("HEAD"))
	private void oldfaithful$saveAgain(boolean saveEntities, LoadingDisplay display, CallbackInfoReturnable<Boolean> cir) {
		FailedSaves.saveAgain(storage, chunks, saveEntities);
	}

	@Inject(method = "save", at = @At("RETURN"))
	private void oldfaithful$commit(boolean saveEntities, LoadingDisplay display, CallbackInfoReturnable<Boolean> cir) {
		if (saveEntities) Committer.commitAll();
	}
}
