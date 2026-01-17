package com.ceva.eai.bwce.generic.cfw.faulttolerance.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.Instant;

public class LockData {

    private static final Logger logger = LoggerFactory.getLogger(LockData.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public String instanceID;
    public Instant timestamp;

    public LockData() {}

    public LockData(String instanceID, Instant timestamp) {
        this.instanceID = instanceID;
        this.timestamp = timestamp;
    }

    public static LockData fromJson(String jsonStr) {
        try {
            // Read as intermediate helper object
            TempLockData temp = objectMapper.readValue(jsonStr, TempLockData.class);
            return new LockData(temp.instanceID, Instant.parse(temp.timestamp));
        } catch (IOException e) {
            logger.error("Unable to parse JSON into LockData: {}", e.getMessage());
            return null;
        }
    }

    public String toJson() {
        try {
            TempLockData temp = new TempLockData();
            temp.instanceID = this.instanceID;
            temp.timestamp = this.timestamp.toString(); // ISO-8601
            return objectMapper.writeValueAsString(temp);
        } catch (IOException e) {
            logger.error("Unable to convert LockData object to JSON: {}", e.getMessage());
            return "";
        }
    }

    // Internal DTO to map Instant as String
    private static class TempLockData {
        public String instanceID;
        public String timestamp;
    }
}
