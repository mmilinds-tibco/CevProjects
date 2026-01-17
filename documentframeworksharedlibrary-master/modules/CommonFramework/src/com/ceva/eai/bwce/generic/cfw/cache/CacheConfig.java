package com.ceva.eai.bwce.generic.cfw.cache;

public class CacheConfig {
    private int maxElementsInMemory;
    private String memoryStoreEvictionPolicy;
    private boolean overflowToDisk;
    private boolean eternal;
    private int timeToLiveSeconds;
    private int timeToIdleSeconds;
    private boolean diskPersistent;
    private long diskExpiryThreadIntervalSeconds;  
    private String diskStorePath;

    /**
     * @return the maxElementsInMemory
     */
    public int getMaxElementsInMemory() {
        return maxElementsInMemory;
    }

    /**
     * @param maxElementsInMemory the maxElementsInMemory to set
     * @return 
     */
    public CacheConfig setMaxElementsInMemory(int maxElementsInMemory) {
        this.maxElementsInMemory = maxElementsInMemory;
        return this;
    }

    /**
     * @return the memoryStoreEvictionPolicy
     */
    public String getMemoryStoreEvictionPolicy() {
        return memoryStoreEvictionPolicy;
    }

    /**
     * @param memoryStoreEvictionPolicy the memoryStoreEvictionPolicy to set
     * @return 
     */
    public CacheConfig setMemoryStoreEvictionPolicy(String memoryStoreEvictionPolicy) {
        this.memoryStoreEvictionPolicy = memoryStoreEvictionPolicy;
        return this;
    }

    /**
     * @return the overflowToDisk
     */
    public boolean isOverflowToDisk() {
        return overflowToDisk;
    }

    /**
     * @param overflowToDisk the overflowToDisk to set
     * @return 
     */
    public CacheConfig setOverflowToDisk(boolean overflowToDisk) {
        this.overflowToDisk = overflowToDisk;
        return this;
    }

    /**
     * @return the eternal
     */
    public boolean isEternal() {
        return eternal;
    }

    /**
     * @param eternal the eternal to set
     * @return 
     */
    public CacheConfig setEternal(boolean eternal) {
        this.eternal = eternal;
        return this;
    }

    /**
     * @return the timeToLiveSeconds
     */
    public int getTimeToLiveSeconds() {
        return timeToLiveSeconds;
    }

    /**
     * @param timeToLiveSeconds the timeToLiveSeconds to set
     * @return 
     */
    public CacheConfig setTimeToLiveSeconds(int timeToLiveSeconds) {
        this.timeToLiveSeconds = timeToLiveSeconds;
        return this;
    }

    /**
     * @return the timeToIdleSeconds
     */
    public int getTimeToIdleSeconds() {
        return timeToIdleSeconds;
    }

    /**
     * @param timeToIdleSeconds the timeToIdleSeconds to set
     * @return 
     */
    public CacheConfig setTimeToIdleSeconds(int timeToIdleSeconds) {
        this.timeToIdleSeconds = timeToIdleSeconds;
        return this;
    }

    /**
     * @return the diskPersistent
     */
    public boolean isDiskPersistent() {
        return diskPersistent;
    }

    /**
     * @param diskPersistent the diskPersistent to set
     * @return 
     */
    public CacheConfig setDiskPersistent(boolean diskPersistent) {
        this.diskPersistent = diskPersistent;
         return this;
   }

    /**
     * @return the diskExpiryThreadIntervalSeconds
     */
    public long getDiskExpiryThreadIntervalSeconds() {
        return diskExpiryThreadIntervalSeconds;
    }

    /**
     * @param diskExpiryThreadIntervalSeconds the diskExpiryThreadIntervalSeconds to set
     * @return 
     */
    public CacheConfig setDiskExpiryThreadIntervalSeconds(long diskExpiryThreadIntervalSeconds) {
        this.diskExpiryThreadIntervalSeconds = diskExpiryThreadIntervalSeconds;
         return this;
   }

    /**
     * @return the diskStorePath
     */
    public String getDiskStorePath() {
        return diskStorePath;
    }

    /**
     * @param diskStorePath the diskStorePath to set
     */
    public void setDiskStorePath(String diskStorePath) {
        this.diskStorePath = diskStorePath;
    }
    
    
}

