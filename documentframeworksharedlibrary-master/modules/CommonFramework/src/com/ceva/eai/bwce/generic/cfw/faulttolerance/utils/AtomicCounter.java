package com.ceva.eai.bwce.generic.cfw.faulttolerance.utils;

import java.nio.charset.Charset;
import java.util.Optional;

import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.MinimalS3ClientCeph.GetResult;
import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.MinimalS3ClientCeph.PutRequest;
import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.MinimalS3ClientCeph.S3HttpException;

/**
 * An autonomous counter implementation using S3 with optimistic locking.
 * This class handles concurrent updates by retrying the read-modify-write
 * operation if a conflict is detected.
 */
public class AtomicCounter {
    private static final int PRECONDITION_FAILED = 412;	
    private final MinimalS3ClientCeph s3Client;

    /**
     * Constructs a new S3AtomicCounter with a provided S3Client.
     * @param s3Client The initialized AWS S3 client.
     */
    public AtomicCounter(MinimalS3ClientCeph s3Client) {
        this.s3Client = s3Client;
    }

    /**
     * Increments a counter stored as an object in an S3 bucket.
     * This method uses a retry loop with a conditional put (If-Match)
     * to ensure atomic updates.
     *
     * @param bucketName    The name of the S3 bucket.
     * @param counterGroup  The logical group for the counter (e.g., "page_views").
     * @param counterName   The unique name of the counter (e.g., "home_page_count").
     * @return The new, incremented value of the counter.
     * @throws RuntimeException if the update fails after multiple retries.
     */
    public long incrementCounter(String bucketName, String counterGroup, String counterName) {
        String objectKey = counterGroup + "/" + counterName;
        int maxRetries = 10;
        int retries = 0;

        while (retries < maxRetries) {
            long currentCount = 0;
            Optional<String> etag = Optional.empty();
            try {
                // 1. READ the current value of the counter object
            	s3Client.withBucket(bucketName);
            	GetResult objResult = s3Client.getObject(objectKey);

                etag =  Optional.of(objResult.getETag());
                String content = objResult.getPayload();
                currentCount = Long.parseLong(content);               

            } catch (S3HttpException e) {
            	if (e.statusCode == 404) {
                // This is the first time the counter is being created.
                System.out.println("Counter does not exist. Initializing at 0.");
                currentCount = 0;
            	} else {
            		throw e;
            	}
            } catch (Exception  e) {
                System.err.println("Error reading or parsing counter value: " + e.getMessage());
                throw new RuntimeException("Failed to read counter value.", e);
            }

            // 2. MODIFY (increment) the value locally
            long newCount = currentCount + 1;
            
            // 3. WRITE the new value back with a conditional put
            PutRequest putReq = MinimalS3ClientCeph.createPutRequest(objectKey);            

            // Add the conditional header to prevent overwrites
            // The request will only succeed if the ETag hasn't changed.
            etag.ifPresent(t-> { 
            	putReq.withIfMatch(t);
            	});
            
            try {
            	putReq.withData(String.valueOf(newCount).getBytes(Charset.defaultCharset()));
            	s3Client.putObject(putReq);
                System.out.printf("Successfully updated counter to %d%n", newCount);
                return newCount; // Success! Break the loop.

            } catch (S3HttpException e) {
            	if (e.getStatusCode() == PRECONDITION_FAILED) {
                // A concurrent update occurred. Log the conflict and retry.
                System.out.println("Concurrent update detected. Retrying...");
                retries++;
            	} else {
            		throw e;
            	}
            } catch (Exception e) {
                System.err.println("S3 client error: " + e.getMessage());
                throw new RuntimeException("Failed to update counter due to S3 error.", e);
            }
        }

        // Retries exhausted
        throw new RuntimeException("Failed to update counter after " + maxRetries + " retries due to persistent contention.");
    }

    public static void main(String[] args) {
        // IMPORTANT: Replace with your actual S3 client setup.
        // The S3Client.create() method automatically uses your
        // default AWS credentials and region.
        
        // This is how you would configure the AWS SDK to connect to a Ceph S3 endpoint.
        // You must replace the placeholder values below with your actual Ceph settings.
        try {
        	MinimalS3ClientCeph s3Client = new MinimalS3ClientCeph("http://192.168.1.247:9001")
        			.withAccessKey("minioadmin")
        			.withSecretKey("minioadmin")
        			.withRegion("default")
        			.withBucket("leader-lock-bucket");
        
            AtomicCounter counter = new AtomicCounter(s3Client);
            String bucketName = "leader-lock-bucket";

            System.out.println("Starting counter test with Ceph-compatible client...");

            // Simulate multiple concurrent calls to test atomicity
            // In a real application, these would be separate processes/threads.
            // For this example, we'll just call the method multiple times.
            long count1 = counter.incrementCounter(bucketName, "page_views", "home_page_count");
            long count2 = counter.incrementCounter(bucketName, "page_views", "home_page_count");
            long count3 = counter.incrementCounter(bucketName, "page_views", "home_page_count");

            System.out.printf("Final counter values: %d, %d, %d%n", count1, count2, count3);
            
            
        } catch (Exception e) {
            System.err.println("Error creating S3 client: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
