# CommonFramework 1.3.0  
___ 

### **3. Usage Instructions**
Add following as dependency in your pom. Make sure versions of framework mono repo plugins align to avoid dependency version clash.


#### CommonFramework**

```xml
<dependency>
  <groupId>com.ceva.eai.bwce.generic.plugins</groupId>
  <artifactId>CommonFramework</artifactId>
  <version>1.3.0</version>
  <exclusions>
    <exclusion>
      <groupId>*</groupId>
      <artifactId>*</artifactId>
    </exclusion>
  </exclusions>
</dependency>
```

#### CommonXPathFunctions

```xml
<dependency>
  <groupId>com.ceva.eai.bwce.generic.plugins</groupId>
  <artifactId>CommonXPathFunctions</artifactId>
  <version>1.3.0</version>
  <scope>provided</scope>
  <exclusions>
    <exclusion>
      <groupId>*</groupId>
      <artifactId>*</artifactId>
    </exclusion>
  </exclusions>
</dependency>
```

#### CommonRouter

```xml
<dependency>
  <groupId>com.ceva.eai.bwce.generic.plugins</groupId>
  <artifactId>CommonRouter</artifactId>
  <version>1.3.0</version>
  <exclusions>
    <exclusion>
      <groupId>*</groupId>
      <artifactId>*</artifactId>
    </exclusion>
  </exclusions>
</dependency>
```

#### EMSTechPlugin 

```xml
<dependency>
  <groupId>com.ceva.eai.bwce.generic.plugins</groupId>
  <artifactId>EMSTechPlugin</artifactId>
  <version>1.3.0</version>
  <exclusions>
    <exclusion>
      <artifactId>*</artifactId>
      <groupId>*</groupId>
    </exclusion>
  </exclusions>
</dependency>
```

#### MQTechPlugin

```xml
<dependency>
  <groupId>com.ceva.eai.bwce.generic.plugins</groupId>
  <artifactId>MQTechPlugin</artifactId>
  <version>1.3.0</version>
  <exclusions>
    <exclusion>
      <artifactId>*</artifactId>
      <groupId>*</groupId>
    </exclusion>
  </exclusions>
</dependency>
```

#### SFTPTechPlugin

```xml
<dependency>
  <groupId>com.ceva.eai.bwce.generic.plugins</groupId>
  <artifactId>SFTPTechPlugin</artifactId>
  <version>1.3.0</version>
  <exclusions>
    <exclusion>
      <artifactId>*</artifactId>
      <groupId>*</groupId>
    </exclusion>
  </exclusions>
</dependency>
```

#### AMZS3TechPlugin

```xml
<dependency>
  <groupId>com.ceva.eai.bwce.generic.plugins</groupId>
  <artifactId>AMZS3TechPlugin</artifactId>
  <version>1.3.0</version>
  <exclusions>
    <exclusion>
      <groupId>*</groupId>
      <artifactId>*</artifactId>
    </exclusion>
  </exclusions>
</dependency>
```

## Changes

### Added Document creation xpath function helpders

Added xpath function helpers to safely add document properties to document create activity. See for full list in the section on xpath functions.
![Image Alt Text](./Images/Features/1.jpg)

### Added Transcode feature

Solution for forward and reverse transcoding of properties with mandatory checks, defaulting, validation and transformation

See: [Transcode.md](../modules/CommonFramework/Doc/Transcode.md)

### Added Validation feature

Solution for validating document properties before submitting to visibility. Property ValidationFail toggles between warning logs and validation failure.

See: [Validation.md](../modules/CommonFramework/Doc/Validation.md)

### Fault Tolerant setup for applications

Process starters/components can now be labelled as fault tolerant and process execution can be made singleton via leader election through RookCephs S3

See: [FaultToleranceSetup.md](../modules/CommonFramework/Doc/FaultToleranceSetup.md)

### StartManager setup for applications

Process starter/components can now be included or excluded for process startup. This applies to all engines.

see: [StartManager.md](../modules/CommonFramework/Doc/StartManager.md)

### Utility processes for URI Template rendering and parsing

Utility processes have been added to be able to parse URI against an URI template in to properties and render an URI from properties. Processes are located in CommomCore/Mediation/Utilities/Template/

see: [URITemplateUtilities.md](../modules/CommonFramework/Doc/URITemplateUtilities.md)

### Retry policy introduced on framework HTTP activities

The framework utility CommonCore/Mediation/Utilities/HTTP/ExecuteHTTPRequest now also supports RetryPolicy. It accept a PolicyName and PolicyArguments. Current policies supported are BACKOFF (arguments: maxRetries, baseDelayMS, retryableCodes), GENERIC, DEFAULT (arguments: maxRetries, retryEnabled). The DEFAULT policy is enabled (maxRetries:3) for SendDocument, SubmitDocument, FetchAccessToken and BusinessRule (see schema Request/RetryPolicy section) calls.

### Document meta change : property, headers and keys

Document meta information has been changed to latest conventions. This implicates a lot of framework utility processes like SubmitDocument, RenderDocument, SubmitError, SubmitLog. Also for matching and output keys have been changed accordingly in the various plugins. Note that defaults can be supplied as part of module properties CommonFramework/Defaults/

| Global variable name |
| --------------------- |
| /CommonCore/Defaults/AccountID |
| /CommonCore/Defaults/ApplicationID |
| /CommonCore/Defaults/BusinessLine |
| /CommonCore/Defaults/DocumentTypeGroup |
| /CommonCore/Defaults/DocumentType |
| /CommonCore/Defaults/Environment |
| /CommonCore/Defaults/PartnerID |
| /CommonCore/Defaults/PartnerType |
| /CommonCore/Defaults/Region |

#### Changes for document context

| Element / Substructure | Old Version | New Version | Key Differences |
|-------------------------|-------------|-------------|-----------------|
| **DocumentEventComplexType** | Sequence of:<br>• Event<br>• DocID<br>• DocMeta?<br>• EAIContext?<br>• Content? | Same structure | No structural change at the top-level. Differences are in **DocMeta** and **EAIContext**. |
| **Event** | EventID, EventType | Same | No change |
| **DocID** | DocumentID, DocumentCorrelationID, DocumentSourceID? | Same | No change |
| **DocMeta** | **Old DocMetaPropsGroup**:<br>• DocumentPriority<br>• DocumentCategory<br>• DocumentName<br>• DocumentType<br>• DocumentPartnerCode<br>• DocumentCustomerCode<br>• DocumentBusinessUnitCode<br>• DocumentBusinessReferenceID<br>• DocumentBatchID<br>• IsSource<br>• DocumentSchemaName<br>• DocumentInterfaceName<br>• DocumentInterfaceVersion<br>• DocumentSourceSystemCode<br>• DocumentTargetSystemCode<br>• DocumentTimestampUTC<br>• DocumentTimestampEPOC<br>• DocumentMetaAttributes | **New DocMetaPropsGroup**:<br>• LogMetaPropsBaseGroup → (DocumentBusinessLine, DocumentApplicationID, DocumentAccountID, DocumentPartnerID, DocumentPartnerType, DocumentRegion, DocumentEnvironment, DocumentDirection, DocumentTypeGroup, DocumentType)<br>• DocumentCategory<br>• DocumentName<br>• DocumentPriority<br>• DocumentIsSource<br>• DocumentTimestampUTC<br>• DocumentTimestampEPOC<br>• DocumentMetaAttributes | Simplified.<br>Removed **partner/customer/system/schema/interface** fields.<br>Field renamed: **IsSource → DocumentIsSource**.<br>Added new **LogMetaPropsBaseGroup**. |
| **EAIContext** | EAIDeployment, EAIHostname, EAIInstance, EAIProcessStarter, EAIProcessPath, EAICallstack, EAIReceiveQueue | EAINamespace, EAIContainerName, EAIPodName, EAINodeName, EAIApplicationName, EAIModuleName, EAIProcessStarter, EAIProcessPath, EAICallStack, EAITopicName, EAIReceiveURL | Replaced **server/infra attributes** with **Kubernetes/cloud-native context**. |
| **Content** | ContentEncoding?, ContentMimeType?, ContentSizeBytes? | Same | No change |

#### Changes for log context

| Element / Substructure | Old Version | New Version | Key Differences |
|-------------------------|-------------|-------------|-----------------|
| **LogEventComplexType** | Sequence of:<br>• Event<br>• DocID<br>• EAIContext<br>• LogMeta<br>• Log | Same structure | No structural change at the top-level. Differences are in **EAIContext** and **LogMeta**. |
| **Event** | EventID, EventType | Same | No change |
| **DocID** | DocumentID, DocumentCorrelationID, DocumentSourceID? | Same | No change |
| **EAIContext** | EAIDeployment, EAIHostname, EAIInstance, EAIProcessStarter, EAIProcessPath, EAICallstack, EAIReceiveQueue | EAINamespace, EAIContainerName, EAIPodName, EAINodeName, EAIApplicationName, EAIModuleName, EAIProcessStarter, EAIProcessPath, EAICallStack, EAITopicName, EAIReceiveURL | Replaced **server/infra attributes** with **Kubernetes/cloud-native context**. |
| **LogMeta** | **Old LogMetaPropsBaseGroup**:<br>• DocumentPartnerCode<br>• DocumentCustomerCode<br>• DocumentInterfaceName<br>• DocumentType<br>• DocumentSourceSystemCode<br>• DocumentTargetSystemCode | **New LogMetaPropsBaseGroup**:<br>• DocumentBusinessLine<br>• DocumentApplicationID<br>• DocumentAccountID<br>• DocumentPartnerID<br>• DocumentPartnerType<br>• DocumentRegion<br>• DocumentEnvironment<br>• DocumentDirection<br>• DocumentTypeGroup<br>• DocumentType | Completely redefined.<br>Old **partner/customer/system codes** replaced with **business, application, environment, region, direction**. |
| **Log** | LogCategory?, LogLevel?, LogCode?, LogType?, LogMessage?, LogTrace?, LogTimestampUTC?, LogTimestampEPOC? | Same | No change |

#### CommonRouter config file Changes

B2BInterchangeKeys section has been decommissioned in this release. B2BRoutingKeys and DestinationOutputKeys have been aligned with the new property requirements

##### Router
| Before | After |
|----- | ----- |
|![Image Alt Text](./Images/Features/2.jpg)| ![Image Alt Text](./Images/Features/3.jpg) |
|![Image Alt Text](./Images/Features/4.jpg)| ![Image Alt Text](./Images/Features/5.jpg) |

#### SFTPPlugin / AMZS3TechPlugin config file Changes

B2BInterchangeKeys section has been decommissioned in this release. B2BRoutingKeys and DestinationOutputKeys have been aligned with the new property requirements

##### Config

| Before | After |
|----- | ----- |
| ![Image Alt Text](./Images/Features/6.jpg) | ![Image Alt Text](./Images/Features/7.jpg)|
|  ![Image Alt Text](./Images/Features/8.jpg) | ![Image Alt Text](./Images/Features/9.jpg) |

## Added CustomXpathFunctions

| **Name**                                       | **Description**                                                     |
|------------------------------------------------|---------------------------------------------------------------------|
|`getBase62EncodedSnowflakeId(<< serviceId >>, << prefix >>)`  |Returns base62 encoded 11 character Unique ID with optional prefix|
|`getDocPropFromHeaderString(<< key >>, << value >>)`  |Returns formatted document property string from header key (formatted or unformatted) and header value|
|`getDocPropFromTypedHeaderString(<< key >>, << optional datatype >>, << optional value >>)`  | Returns formatted document property string from header key (formatted or unformatted), optional header data type and header value|
|`getDocPropString(<< optional category >>, << optional name >>, << optional type >>, << optional value >>))`  |Returns formatted document property string with category, name, type and value|
|`getDocPropToHeaderName(<< name >>)`  |Returns formatted header name from document property|
|`getDocPropWithCategoryToHeaderName(<< category >>, << name >>)`|Returns formatted header name from document property with custom category|
|`toPascalCase(<< input >>)`  |Converts string to pascal case (first letter capital)|

## Changed module properties

| Module          | Submodule / area        | 1.3.0                                                                                                                      | 1.2.1                                                                                                                      |
|-----------------|-------------------------|----------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------|
| CommonFramework | CommonCore — Auditing   | Moved to /CommonCore/GlobalInstance                                                                                                                                | /CommonCore/Auditing/configManager<br>/CommonCore/Auditing/contextManager                                                       |
| CommonFramework | CommonCore — BusinessRules | Moved to /CommonCore/GlobalInstance                                       | /CommonCore/BusinessRules/cacheManager<br>/CommonCore/BusinessRules/configManager<br>/CommonCore/BusinessRules/contextManager   |
| CommonFramework | CommonCore — Cache      |Moved to /CommonCore/GlobalInstance                                                                                    | /CommonCore/Cache/configManager<br>/CommonCore/Cache/contextManager                                                              |
| CommonFramework | CommonCore — Context    | —                                                         | /CommonCore/Context/DataCenter<br>/CommonCore/Context/DepEnv<br>/CommonCore/Context/Deployment<br>/CommonCore/Context/Domain<br>/CommonCore/Context/FuncDomain |
| CommonFramework | CommonCore — Defaults   | /CommonCore/Defaults/AccountID<br>/CommonCore/Defaults/ApplicationID<br>/CommonCore/Defaults/BusinessLine<br>/CommonCore/Defaults/DocumentTypeGroup<br>/CommonCore/Defaults/DocumentType<br>/CommonCore/Defaults/Environment<br>/CommonCore/Defaults/PartnerID<br>/CommonCore/Defaults/PartnerType<br>/CommonCore/Defaults/Region | /CommonCore/Defaults/BusinessUnitCode<br>/CommonCore/Defaults/CustomerCode<br>/CommonCore/Defaults/PartnerCode<br>/CommonCore/Defaults/SourceSystemCode<br>/CommonCore/Defaults/TargetSystemCode |
| CommonFramework | CommonCore — DocAPI     | /CommonCore/DocAPI/ValidationAlias<br>/CommonCore/DocAPI/ValidationFail                                                         | —                                                                                                                                |
| CommonFramework | CommonCore — FaultTolerance | /CommonCore/FaultTolerance/FT_Enabled<br>/CommonCore/FaultTolerance/FT_HealthCheckPort<br>/CommonCore/FaultTolerance/FT_LockExpirySec<br>/CommonCore/FaultTolerance/FT_PollIntervalSec<br>/CommonCore/FaultTolerance/FT_S3_Failover_AccessKeyID<br>/CommonCore/FaultTolerance/FT_S3_Failover_BucketName<br>/CommonCore/FaultTolerance/FT_S3_Failover_EndpointURL<br>/CommonCore/FaultTolerance/FT_S3_Failover_Region<br>/CommonCore/FaultTolerance/FT_S3_Failover_SecretAccessKey<br>/CommonCore/FaultTolerance/FT_S3_Master_AccessKeyID<br>/CommonCore/FaultTolerance/FT_S3_Master_BucketName<br>/CommonCore/FaultTolerance/FT_S3_Master_EndpointURL<br>/CommonCore/FaultTolerance/FT_S3_Master_Region<br>/CommonCore/FaultTolerance/FT_S3_Master_SecretAccessKey<br>/CommonCore/FaultTolerance/FT_StarterNames<br>/CommonCore/FaultTolerance/FT_UseActivation | —                                                                                                                                |
| CommonFramework | CommonCore — GlobalInstance | /CommonCore/GlobalInstance/businessRuleManager<br>/CommonCore/GlobalInstance/cacheManager<br>/CommonCore/GlobalInstance/configManager<br>/CommonCore/GlobalInstance/contextManager<br>/CommonCore/GlobalInstance/documentManager | —                                                                                                                                |
| CommonFramework | CommonCore — HTTP       | /CommonCore/HTTP/HeaderBufferSizeBytes<br>/CommonCore/HTTP/MaxPostSizeBytes<br>/CommonCore/HTTP/MaxQTPThreads<br>/CommonCore/HTTP/MaxSavePostSizeBytes<br>/CommonCore/HTTP/MinQTPThreads<br>/CommonCore/HTTP/RequestBufferSizeBytes<br>/CommonCore/HTTP/ResponseBufferSizeButes | —                                                                                                                                |
| CommonFramework | CommonCore — StartManager | /CommonCore/StartManager/SM_ExcludeStarters<br>/CommonCore/StartManager/SM_IncludeStarters<br>/CommonCore/StartManager/SM_StartAll | —                                                                                                                                |
| CommonFramework | CommonCore — Token      | Moved to /CommonCore/GlobalInstance                                                                                                                                | /CommonCore/Token/contextManager                                                                                                 |
| EMSTechPlugin   | FromEMS — Transcode     | /EMSTechPlugin/FromEMS/Transcode/direction<br>/EMSTechPlugin/FromEMS/Transcode/systemAlias                                      | —                                                                                                                                |
| EMSTechPlugin   | ToEMS — Transcode       | /EMSTechPlugin/ToEMS/Transcode/direction<br>/EMSTechPlugin/ToEMS/Transcode/systemAlias                                          | —                                                                                                                                |
| MQTechPlugin    | FromESB — Transcode     | /MQTechPlugin/FromESB/Transcode/direction<br>/MQTechPlugin/FromESB/Transcode/systemAlias                                        | —                                                                                                                                |
| MQTechPlugin    | FromMQ — Transcode      | /MQTechPlugin/FromMQ/Transcode/direction<br>/MQTechPlugin/FromMQ/Transcode/systemAlias                                          | —                                                                                                                                |