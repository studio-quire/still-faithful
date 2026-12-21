package org.studioquire.oldfaithful.saves;

/** Implemented by RegionFile through our mixin. */
public interface RegionFileAccess {
	/** Its crash-safe writer, or null if the file didn't open (another program holding it, say). */
	RegionWrites oldfaithful$writes();

	/** The same, after one more try at opening a file that didn't. */
	RegionWrites oldfaithful$open();
}
