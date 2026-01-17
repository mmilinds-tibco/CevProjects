package com.ceva.eai.bwce.generic.cfw.locking.provider;

import java.time.Instant;
import java.util.Objects;

public class Lock {
	private final Instant lockUntil;
	private final Instant lockedAt;
	private final String lockedBy;
	private final String eTag;

	public Lock(Instant lockUntil, Instant lockedAt, String lockedBy, String eTag) {
		this.lockUntil = lockUntil;
		this.lockedAt = lockedAt;
		this.lockedBy = lockedBy;
		this.eTag = eTag;
	}

	public Instant getLockUntil() {
		return lockUntil;
	}

	public Instant getLockedAt() {
		return lockedAt;
	}

	public String getLockedBy() {
		return lockedBy;
	}

	public String getETag() {
		return eTag;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof Lock))
			return false;
		Lock lock = (Lock) o;
		return Objects.equals(lockUntil, lock.lockUntil) && Objects.equals(lockedAt, lock.lockedAt) && Objects.equals(lockedBy, lock.lockedBy) && Objects.equals(eTag, lock.eTag);
	}

	@Override
	public int hashCode() {
		return Objects.hash(lockUntil, lockedAt, lockedBy, eTag);
	}

	@Override
	public String toString() {
		return "Lock[" + "lockUntil=" + lockUntil + ", lockedAt=" + lockedAt + ", lockedBy='" + lockedBy + '\'' + ", eTag='" + eTag + '\'' + ']';
	}
}
