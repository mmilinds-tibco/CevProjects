package com.ceva.eai.bwce.generic.cfw.locking.provider;

import static net.javacrumbs.shedlock.core.ClockProvider.now;

import java.nio.ByteBuffer;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;

import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.MinimalS3ClientCeph;
import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.MinimalS3ClientCeph.HeadResult;
import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.MinimalS3ClientCeph.PutRequest;
import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.MinimalS3ClientCeph.PutResult;
import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.MinimalS3ClientCeph.S3HttpException;

import net.javacrumbs.shedlock.core.LockConfiguration;
import net.javacrumbs.shedlock.support.AbstractStorageAccessor;

/**
 * Implementation of StorageAccessor for S3 as a lock storage backend. Manages
 * locks using S3 objects with metadata for expiration and conditional writes.
 */
class S3StorageAccessor extends AbstractStorageAccessor {

	private static final String LOCK_UNTIL = "lockUntil";
	private static final String LOCKED_AT = "lockedAt";
	private static final String LOCKED_BY = "lockedBy";
	private static final String ETAG = "ETag";
	private static final int PRECONDITION_FAILED = 412;

	private final MinimalS3ClientCeph s3Client;
	private final String objectPrefix;

	public S3StorageAccessor(MinimalS3ClientCeph s3Client, String objectPrefix) {
		this.s3Client = s3Client;
		this.objectPrefix = objectPrefix;
	}

	/**
	 * Finds the lock in the S3 bucket.
	 */
	Optional<Lock> find(String name, String action) {
		try {
			Map<String, String> metadata = getExistingMetadata(name);
			Instant lockUntil = Instant.parse(metadata.get(LOCK_UNTIL));
			Instant lockedAt = Instant.parse(metadata.get(LOCKED_AT));
			String lockedBy = metadata.get(LOCKED_BY);
			String eTag = metadata.get(ETAG);

			logger.debug("Lock found. action: {}, name: {}, lockUntil: {}, e-tag: {}", action, name, lockUntil, eTag);
			return Optional.of(new Lock(lockUntil, lockedAt, lockedBy, eTag));
		} catch (S3HttpException e) {
			if (e.getStatusCode() == 404) {
				logger.debug("Lock not found. action: {}, name: {}", action, name);
				return Optional.empty();
			}
			throw e;
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public boolean insertRecord(LockConfiguration lockConfiguration) {
		String name = lockConfiguration.getName();
		if (find(name, "insertRecord").isPresent()) {
			logger.debug("Lock already exists. name: {}", name);
			return false;
		}

		try {
			byte[] lockContent = getLockContent();
			Map<String, String> metadata = createMetadata(lockConfiguration.getLockAtMostUntil(), now(), getHostname());
			// metadata.setContentLength(lockContent.length);

			PutRequest request = MinimalS3ClientCeph.createPutRequest(objectName(name))
					.withData(lockContent)
					.withIfNoneMatch("*").withCustomHeaders(metadata);

			s3Client.putObject(request);
			logger.debug("Lock created successfully. name: {}, metadata: {}", name, metadata);
			return true;
		} catch (S3HttpException e) {
			if (e.getStatusCode() == PRECONDITION_FAILED) {
				logger.debug("Lock already in use. name: {}", name);
			} else {
				logger.warn("Failed to create lock. name: {}", name, e);
			}
			return false;
		} catch (Exception e) {
			logger.warn("Failed to create lock. name: {}", name, e);
			return false;
		}
	}

	@Override
	public boolean updateRecord(LockConfiguration lockConfiguration) {
		Optional<Lock> lock = find(lockConfiguration.getName(), "updateRecord");
		if (lock.isEmpty()) {
			logger.warn("Update skipped. Lock not found. name: {}, lock: {}", lockConfiguration.getName(), lock);
			return false;
		}
		if (lock.get().getLockUntil().isAfter(now())) {
			logger.debug("Update skipped. Lock still valid. name: {}, lock: {}", lockConfiguration.getName(), lock);
			return false;
		}

		Map<String, String> newMetadata = createMetadata(lockConfiguration.getLockAtMostUntil(), now(), getHostname());
		return replaceObjectMetadata(lockConfiguration.getName(), newMetadata, lock.get().getETag(), "updateRecord");
	}

	@Override
	public void unlock(LockConfiguration lockConfiguration) {
		Optional<Lock> lock = find(lockConfiguration.getName(), "unlock");
		if (lock.isEmpty()) {
			logger.warn("Unlock skipped. Lock not found. name: {}, lock: {}", lockConfiguration.getName(), lock);
			return;
		}

		updateUntil(lockConfiguration.getName(), lock.get(), lockConfiguration.getUnlockTime(), "unlock");
	}

	@Override
	public boolean extend(LockConfiguration lockConfiguration) {
		Optional<Lock> lock = find(lockConfiguration.getName(), "extend");
		if (lock.isEmpty() || lock.get().getLockUntil().isBefore(now()) || !lock.get().getLockedBy().equals(getHostname())) {
			logger.debug("Extend skipped. Lock invalid or not owned by host. name: {}, lock: {}", lockConfiguration.getName(), lock);
			return false;
		}

		return updateUntil(lockConfiguration.getName(), lock.get(), lockConfiguration.getLockAtMostUntil(), "extend");
	}

	private boolean updateUntil(String name, Lock lock, Instant until, String action) {
		try {
			Map<String, String> existingMetadata = getExistingMetadata(name);
			Map<String, String> newMetadata = createMetadata(until, Instant.parse(existingMetadata.get(LOCKED_AT)), getHostname());

			return replaceObjectMetadata(name, newMetadata, lock.getETag(), action);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	private Map<String, String> getExistingMetadata(String name) throws Exception {
		HeadResult hres = s3Client.headObject(objectName(name));
		Map<String, String> metaMap = hres.getCustomHeaders();
		metaMap.put("ETag", hres.getETag());
		return metaMap;
	}

	private boolean replaceObjectMetadata(String name, Map<String, String> newMetadata, String eTag, String action) {
		byte[] lockContent = getLockContent();
		// newMetadata.setContentLength(lockContent.length);
		PutRequest preq = MinimalS3ClientCeph.createPutRequest(objectName(name))
				.withIfMatch(eTag)
				.withData(lockContent)
				.withCustomHeaders(newMetadata);		
		try {
			PutResult response = s3Client.putObject(preq);
			logger.debug("Lock {} successfully. name: {}, old e-tag: {}, new e-tag: {}", action, name, eTag, response.getETag());
			return true;
		} catch (S3HttpException e) {
			if (e.getStatusCode() == PRECONDITION_FAILED) {
				logger.debug("Lock not exists to {}. name: {}, e-tag {}", action, name, eTag);
			} else {
				logger.warn("Failed to {} lock. name: {}", action, name, e);
			}
			return false;
		} catch (Exception e) {
			logger.warn("Failed to {} lock. name: {}", action, name, e);
			return false;
		}
	}

	private static byte[] getLockContent() {
		UUID uuid = UUID.randomUUID();
		ByteBuffer bb = ByteBuffer.wrap(new byte[16]);
		bb.putLong(uuid.getMostSignificantBits());
		bb.putLong(uuid.getLeastSignificantBits());
		return bb.array();
	}

	private Map<String, String> createMetadata(Instant lockUntil, Instant lockedAt, String lockedBy) {
		Map<String, String> metadata = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		metadata.put(LOCK_UNTIL, lockUntil.toString());
		metadata.put(LOCKED_AT, lockedAt.toString());
		metadata.put(LOCKED_BY, lockedBy);
		return metadata;
	}

	private String objectName(String name) {
		return objectPrefix + name;
	}
}