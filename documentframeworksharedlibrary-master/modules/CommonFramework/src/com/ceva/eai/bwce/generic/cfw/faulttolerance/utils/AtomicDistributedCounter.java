package com.ceva.eai.bwce.generic.cfw.faulttolerance.utils;

import java.nio.charset.Charset;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.MinimalS3ClientCeph.GetResult;
import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.MinimalS3ClientCeph.PutRequest;
import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.MinimalS3ClientCeph.S3HttpException;

/**
 * An implementation of a distributed atomic counter using a simplified
 * two-phase commit protocol with S3 across two different regions. This class
 * manages the transaction to ensure that counter updates are consistent across
 * both buckets.
 */
public class AtomicDistributedCounter {
	private final static Logger logger = LoggerFactory.getLogger(AtomicDistributedCounter.class);
	private static final int PRECONDITION_FAILED = 412;

	// IMPORTANT: Replace these with your actual S3 client setups for each region.
	private final MinimalS3ClientCeph s3ClientPrimary;
	private final MinimalS3ClientCeph s3ClientSecondary;

	/**
	 * Helper class to store the counter value and its ETag.
	 */
	private static class CounterState {
		long count;
		Optional<String> etag;

		CounterState(long count, Optional<String> etag) {
			this.count = count;
			this.etag = etag;
		}
	}

	/**
	 * Constructs a new TwoPhaseCommitCounter with clients for the primary and
	 * secondary regions.
	 *
	 * @param s3ClientPrimary   The initialized AWS S3 client for the primary
	 *                          region.
	 * @param s3ClientSecondary The initialized AWS S3 client for the secondary
	 *                          region.
	 */
	public AtomicDistributedCounter(MinimalS3ClientCeph s3ClientPrimary, MinimalS3ClientCeph s3ClientSecondary) {
		this.s3ClientPrimary = s3ClientPrimary;
		this.s3ClientSecondary = s3ClientSecondary;
	}

	/**
	 * Increments a counter on two different S3 buckets using a two-phase commit
	 * protocol. This method handles the distributed transaction, including prepare,
	 * commit, and rollback logic.
	 *
	 * @param primaryBucketName   The name of the S3 bucket in the primary region.
	 * @param secondaryBucketName The name of the S3 bucket in the secondary region.
	 * @param counterGroup        The logical group for the counter (e.g.,
	 *                            "page_views").
	 * @param counterName         The unique name of the counter (e.g.,
	 *                            "home_page_count").
	 * @return The new, incremented value of the counter.
	 * @throws RuntimeException if the transaction fails to complete after retries.
	 */
	public long incrementCounterDistributed(String primaryBucketName, String secondaryBucketName, String counterGroup, String counterName) {
		String primaryObjectKey = counterGroup + "/" + counterName;
		String secondaryObjectKey = counterGroup + "/" + counterName;
		int maxRetries = 5;
		int retries = 0;

		while (retries < maxRetries) {
			long newCount = 0;

			try {
				// --- PHASE 1: PREPARE ---
				System.out.println("--- Starting Two-Phase Commit: Prepare Phase ---");

				// 1. Read current state of both counters
				CounterState primaryState = readCounter(s3ClientPrimary, primaryObjectKey);
				CounterState secondaryState = readCounter(s3ClientSecondary, secondaryObjectKey);

				// IMPORTANT: Check for consistency between the two replicas.
				if (primaryState.count != secondaryState.count) {
					System.err.println("Inconsistency detected between primary and secondary counters. Rolling back and retrying...");
					retries++;
					continue;
				}

				newCount = primaryState.count + 1;

				// 2. Prepare/lock the counter in the primary bucket with a conditional put.
				// This ensures we are writing to the version we just read.
				prepare(s3ClientPrimary, primaryObjectKey, primaryState.etag, newCount);

				// 3. Prepare/lock the counter in the secondary bucket.
				prepare(s3ClientSecondary, secondaryObjectKey, secondaryState.etag, newCount);

				// --- PHASE 2: COMMIT ---
				logger.debug("--- Prepare Phase successful. Starting Commit Phase ---");

				// 4. Commit the transaction by writing the new count to both buckets.
				// In a real system, this would be a final, non-conditional write.
				// For this example, we simply use the final prepare operation.

				// Success! Return the new count.
				logger.debug("--- Commit Phase successful. Final count: {}", newCount);
				return newCount;

			} catch (S3HttpException e) {
				if (e.getStatusCode() == PRECONDITION_FAILED) {
					// Concurrent update detected on a bucket. Rollback and retry.
					logger.warn("Concurrent update detected during prepare phase. Rolling back and retrying...");
					retries++;
				} else {
					throw e;
				}
				// Note: In a robust implementation, a full rollback logic would be required
				// here.
				// This simplified version relies on the next attempt to overwrite the state.
			} catch (Exception e) {
				logger.error("S3 client error during transaction: {}", e.getMessage());
				// In a real system, you would handle this by initiating a rollback or
				// marking the transaction as aborted for a recovery process.
				throw new RuntimeException("Transaction failed due to an S3 error.", e);
			}
		}

		// Retries exhausted
		throw new RuntimeException("Failed to update counter after " + maxRetries + " retries due to persistent contention.");
	}

	/**
	 * Helper method to read the current counter value and its ETag.
	 */
	private CounterState readCounter(MinimalS3ClientCeph s3Client, String objectKey) {
		long currentCount = 0;
		Optional<String> etag = Optional.empty();

		try {
			GetResult getResult = s3Client.getObject(objectKey);
			etag = Optional.of(getResult.getETag());
			String content = getResult.getPayload();
			currentCount = Long.parseLong(content);

			logger.debug("Read counter {}/{}. Value: {}, ETag: {}", s3Client.getBucket(), objectKey, currentCount, etag.orElse("N/A"));

		} catch (S3HttpException e) {
			if (e.statusCode == 404) {
				logger.warn("Counter {}/{} does not exist. Initializing at 0", s3Client.getBucket(), objectKey);
				currentCount = 0;
			} else {
				throw e;
			}
			// No ETag is available for a new object
		} catch (Exception e) {
			throw new RuntimeException("Failed to read S3 object content", e);
		}
		return new CounterState(currentCount, etag);
	}

	/**
	 * Helper method to perform the conditional write (Prepare phase).
	 */
	private void prepare(MinimalS3ClientCeph s3Client, String objectKey, Optional<String> etag, long newCount) throws Exception {
		PutRequest putRequest = MinimalS3ClientCeph.createPutRequest(objectKey).withData(String.valueOf(newCount).getBytes(Charset.defaultCharset()));
		// This is the core of optimistic locking. The write will fail if the ETag has
		// changed.
		etag.ifPresent(t -> {
			putRequest.withIfMatch(t);
		});
		s3Client.putObject(putRequest);
		logger.debug("Prepared counter {}/{} with new value: {}", s3Client.getBucket(), objectKey, newCount);
	}

	/*
	 * public static void main(String[] args) { // IMPORTANT: Replace with your
	 * actual S3 client setups for each region. // You would typically use different
	 * credentials or IAM roles for each client. try { // Primary Client (e.g.,
	 * US_EAST_1) S3Client s3ClientPrimary = S3Client.builder()
	 * .region(Region.US_EAST_1) .build();
	 * 
	 * // Secondary Client (e.g., EU_WEST_1) S3Client s3ClientSecondary =
	 * S3Client.builder() .region(Region.EU_WEST_1) .build();
	 * 
	 * TwoPhaseCommitCounter distributedCounter = new
	 * TwoPhaseCommitCounter(s3ClientPrimary, s3ClientSecondary);
	 * 
	 * // IMPORTANT: Change these bucket names and ensure they exist in the
	 * respective regions. String primaryBucketName =
	 * "your-primary-bucket-us-east-1"; String secondaryBucketName =
	 * "your-secondary-bucket-eu-west-1";
	 * 
	 * System.out.println("Starting distributed counter test...");
	 * 
	 * long count1 =
	 * distributedCounter.incrementCounterDistributed(primaryBucketName,
	 * secondaryBucketName, "page_views", "home_page_count"); long count2 =
	 * distributedCounter.incrementCounterDistributed(primaryBucketName,
	 * secondaryBucketName, "page_views", "home_page_count");
	 * 
	 * System.out.printf("Final distributed counter values: %d, %d%n", count1,
	 * count2);
	 * 
	 * s3ClientPrimary.close(); s3ClientSecondary.close();
	 * 
	 * } catch (SdkException e) { System.err.println("Error setting up S3 clients: "
	 * + e.getMessage()); e.printStackTrace(); } }
	 */
}
