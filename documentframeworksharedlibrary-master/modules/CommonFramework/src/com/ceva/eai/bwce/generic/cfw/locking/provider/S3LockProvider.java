package com.ceva.eai.bwce.generic.cfw.locking.provider;

import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.MinimalS3ClientCeph;

import net.javacrumbs.shedlock.support.StorageBasedLockProvider;

/**
 * Lock provider implementation for S3.
 */
public class S3LockProvider extends StorageBasedLockProvider {

    /**
     * Constructs an S3LockProvider.
     *
     * @param s3Client S3 client used to interact with the S3 bucket.
     * @param bucketName The name of the S3 bucket where locks are stored.
     * @param objectPrefix The prefix of the S3 object lock.
     */
    public S3LockProvider(MinimalS3ClientCeph s3Client, String objectPrefix) {
        super(new S3StorageAccessor(s3Client, objectPrefix));
    }

    /**
     * Constructs an S3LockProvider.
     *
     * @param s3Client S3 client used to interact with the S3 bucket.
     * @param bucketName The name of the S3 bucket where locks are stored.
     */
    public S3LockProvider(MinimalS3ClientCeph s3Client) {
        this(s3Client, "shedlock/");
    }
}