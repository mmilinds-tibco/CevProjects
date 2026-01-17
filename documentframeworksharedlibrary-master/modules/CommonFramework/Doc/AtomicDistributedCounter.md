```mermaid
sequenceDiagram
    participant C as Client
    participant T as TwoPhaseCommitCounter
    participant P as Primary S3 Bucket
    participant S as Secondary S3 Bucket

    C->>T: incrementCounterDistributed(primaryBucket, secondaryBucket, ...)
    activate T
    loop Retries
        T->>P: read counter and ETag
        P-->>T: return {count, etag}
        T->>S: read counter and ETag
        S-->>T: return {count, etag}

        alt Inconsistency Detected (count values differ)
            T-->>T: Log error and retry
        else Consistent
            T->>T: calculate newCount (count + 1)
            
            note over T: --- PHASE 1: PREPARE ---
            T->>P: PUT newCount with IfMatch: primary_etag
            alt Precondition Failed (Concurrent Write)
                P-->>T: 412 PreconditionFailedException
                T-->>T: Rollback and retry
            else Success
                P-->>T: 200 OK
                T->>S: PUT newCount with IfMatch: secondary_etag
                alt Precondition Failed (Concurrent Write)
                    S-->>T: 412 PreconditionFailedException
                    T-->>T: Rollback and retry
                else Success
                    S-->>T: 200 OK
                    note over T: --- PHASE 2: COMMIT ---
                    T-->>C: return newCount
                    deactivate T
                end
            end
        end
    end
```    
