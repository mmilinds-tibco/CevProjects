# FaultTolerance

## Description

FaultTolerance utility is used to setup FT Mode for Starter Processes. It ensures that only one starters is executing across all containers. This to avoid race-conflict on concurrency sensitive.

The solution use election process via S3 bucket to nominate a master node that will execute the fault tolerant starters. (TODO provide more background)

The fault tolerant process or component names can be provided in comma delimited list as part of module property FT_StarterNames are can be provided via environmental variable with same name. That also holds for the other properties in the list. If FT_UseActivation is set to true, the process starters that have activation set to "SingleNode" will also be flagged as faulttolerant. Using this flag requires proper setting of all activation settings for all starters as default value is "SingleNode"

## Global Variables

| **Name**                                       | **Type**    | **Description**                                                     |
|------------------------------------------------|-------------|---------------------------------------------------------------------|
|`CommonCore.FaultTolerance.FT_Enabled`  | Boolean      | Specifies the whether fault tolerancy is enabled |
|`CommonCore.FaultTolerance.FT_UseActivation`  | Boolean      | Specifies the whether fault tolerancy is enabled via process activation setting (SingleNode)  |
|`CommonCore.FaultTolerance.FT_HealthCheckPort`  | Integer      | Specifies the HealthCheckPort |
|`CommonCore.FaultTolerance.FT_LockExpirySec`  | Integer      | Specifies in seconds how long before a lock expires and re-election needs to happen |
|`CommonCore.FaultTolerance.FT_PollIntervalSec`  | Integer      | Specifies in seconds how often a lock is check for expiration (inactive) and refresh (active) |
|`CommonCore.FaultTolerance.FT_S3_Failover_AccessKeyID`  | String      | Specifies the S3 Failover_AccessKeyID |
|`CommonCore.FaultTolerance.FT_S3_Failover_BucketName`  | String      | Specifies the  S3 Failover BucketName |
|`CommonCore.FaultTolerance.FT_S3_Failover_EndpointURL`  | String      | Specifies the S3 Failover_EndpointURL |
|`CommonCore.FaultTolerance.FT_S3_Failover_Region`  | String      | Specifies the S3 Failover_Region |
|`CommonCore.FaultTolerance.FT_S3_Failover_SecretAccessKey`  | String      |Specifies the S3 Failover SecretAccessKey |
|`CommonCore.FaultTolerance.FT_S3_Master_AccessKeyID`  | String      | Specifies the S3 Master AccessKeyID |
|`CommonCore.FaultTolerance.FT_S3_Master_BucketName`  | String      | Specifies the  S3 Master BucketName |
|`CommonCore.FaultTolerance.FT_S3_Master_EndpointURL`  | String      | Specifies the S3 Master EndpointURL |
|`CommonCore.FaultTolerance.FT_S3_Master_Region`  | String      | Specifies the  S3 Master Region |
|`CommonCore.FaultTolerance.FT_S3_Master_SecretAccessKey`  | String      | Specifies the S3 Master SecretAccessKey
|`CommonCore.FaultTolerance.FT_StarterNames`  | String      | Specifies the StarterNames or Componentnames that are fault tolerant |
