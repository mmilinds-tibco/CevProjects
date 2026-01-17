# AMZS3TechPlugin

AMZS3TechPlugin is a shared module which helps to connect with AMZS3 to perform put and get operations necessary. 

# Note
Current 1.2.0 version will be for the single default AMZS3 connection. Dynamic AMZS3 connection is not supported currently.

### **1. Usage Instructions**
Add following dependency to your project.

	<dependency>
      <groupId>com.ceva.eai.bwce.generic.plugins</groupId>
      <artifactId>AMZS3TechPlugin</artifactId>
      <version>1.2.0</version>
      <exclusions>
        <exclusion>
          <artifactId>*</artifactId>
          <groupId>*</groupId>
        </exclusion>
      </exclusions>
    </dependency>
		
b. **Inbound**: A ScheduleEvent will poll for files at a remote AMZS3 location. When new files are detected, they will be processed according to the configuration file that has been loaded.

c. **Outbound**: Use SendHTTPRequest () to handle outbound file processing via AMZS3, which internally selects the appropriate outbound AMZS3 connection and routing details. 

# XSD Schema Documentation

This document provides details about the XSD schema defined in `AMZS3Routing.xsd`, which is part of the namespace `urn:ceva:eai:bwce:amzs3:plugin`. The schema defines the structure for routing and managing AMZS3 connections, routing documents, and handling remote directories and files.

## Namespace
- **Target Namespace**: `urn:ceva:eai:bwce:amzs3:plugin`
- **Imported Namespace**: `urn:ceva:eai:bwce:cfw:doc:commontypes`

## Key Elements

### 1. AMZS3Connection
- **Type**: Complex type
- **Child Elements**:
  - `GetAWSClientProcess`: Type `XPathEnabledStringType` Optional element.
  - `ConnKey`: Type `XPathEnabledStringType` Optional element.
  - `ConnSecret`: Type `XPathEnabledStringType` Optional element.
  - `ConnToken`: Type `XPathEnabledStringType` Optional element.
  - `CrossAccountCredentails`: Ref `CrossAccountCredentails` Optional element.
  - `AdvancedConfig`: Ref `AdvancedConfig` Optional element.
  
### 1. AMZS3Routing
- **Type**: Complex type
- **Child Elements**:
  - `DestinationAlias`: Type `DestinationAliasType` Optional element.
  - `AMZS3Route`: Ref `AMZS3Route` Optional element.
  



### **2. Update CHANGELOG.md**

Update the CHANGELOG.md to reflect the features added, bugs fixed etc. clearly. Make sure the version is mentioned correctly.

### **3. Module Properties**



| **Name**                                                         | **Value**                           | **Type**    |
|------------------------------------------------------------------|-------------------------------------|-------------|
| `/AMZS3TechPlugin/advanced/ClientExecTimeoutSec` | `120`           | Integer      |
| `/AMZS3TechPlugin/advanced/ConnectionTimeoutMS`  | `10000`        | Integer      |
| `/AMZS3TechPlugin/advanced/MaxErrorRetry`  | `3`          | Integer      |
| `/AMZS3TechPlugin/advanced/RequestTimeoutMS` | `60`         					 | Integer      |
| `/AMZS3TechPlugin/advanced/UseGZIP` | `true`         					 | Boolean      |
| `/AMZS3TechPlugin/advanced/UseProxy` | `false`         					 | Boolean      |
| `/AMZS3TechPlugin/config/AWSAccessKey` | `AKIA57VDL35QWEE2BPPX`         					 | String      |
| `/AMZS3TechPlugin/config/AWSCrossAccountEnabled` | ``         					 | Boolean      |
| `/AMZS3TechPlugin/config/AWSCustomEndpoint` | ``         					 | String      |
| `/AMZS3TechPlugin/config/AWSExternalID` | ``         					 | String      |
| `/AMZS3TechPlugin/config/AWSRegionName` | `ap-south-1`         					 | String      |
| `/AMZS3TechPlugin/config/AWSRoleARN` | ``         					 | String      |
| `/AMZS3TechPlugin/config/AWSRoleSessionName` | ``         					 | String      |
| `/AMZS3TechPlugin/config/AWSSecretKey` | `cz1/2h7HQ0Xp0heOiN8MzUtMwA9iz37euPK7Ig/M`         					 | String      |
| `/AMZS3TechPlugin/config/AWSSessionToken` | ``         					 | String      |
| `/AMZS3TechPlugin/config/deploymentMode` | `LB`         					 | String      |
| `/AMZS3TechPlugin/config/ExpirationDurationMin` | `0`         					 | Integer      |
| `/AMZS3TechPlugin/config/receiveContextPath` | `/AMZS3TechPlugin/ReceiveOutbound`         					 | String      |

