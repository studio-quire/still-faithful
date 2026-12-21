package org.studioquire.oldfaithful.saves;

import java.io.File;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.world.chunk.Chunk;

/**
 * Chunks whose save failed (a full disk, a file another program holds). Beta marks a chunk saved whether or not it was,
 * so one that nothing changed again was never written, even with room made since, and what was built in it was gone when
 * the world was next opened. Such a chunk is saved again as beta saves one with entities in it: every 30 seconds, and
 * when the whole world is saved.
 */
public final class FailedSaves {
	private static final Set<String> failed = Collections.synchronizedSet(new HashSet<>());

	private FailedSaves() {
	}

	static void add(File region, int localX, int localZ) {
		int[] at = SaveWarnings.regionAt(region);
		if (at == null) return;
		failed.add(ChunkLoad.key(region.getAbsoluteFile().getParentFile().getParentFile(), at[0] * 32 + localX, at[1] * 32 + localZ));
	}

	/**
	 * Before a chunk cache's save looks for what to save; {@code full} when it saves everything. By {@code dirty}, not by
	 * beta's flag for entities: that skips a chunk last tried at this same world time, and time stands still in the pause
	 * menu, which tries a save every frame and which every "Save and quit" goes through.
	 */
	public static void saveAgain(Object storage, List<?> chunks, boolean full) {
		if (failed.isEmpty() || !(storage instanceof RegionStorageAccess)) return;
		File dir = ((RegionStorageAccess) storage).oldfaithful$dir();
		for (Object o : chunks) {
			Chunk chunk = (Chunk) o;
			if (!full && chunk.world.getTime() < chunk.lastSaveTime + 600L) continue;
			if (failed.remove(ChunkLoad.key(dir, chunk.x, chunk.z))) chunk.dirty = true;
		}
	}
}
