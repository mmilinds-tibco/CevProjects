# SFTPTechPlugin
___ 
## **MonoRepo for SFTPTechPlugin.**
SFTPTechPlugin is a generic SFTP routing component for content and context based routing.

___ 
## **Release Instructions**
### **1. Version Update**
Update the version of POM. This can be done using the Versions Maven Plugin. 
The changes to the POM version can then be commited in git.

### **2. Update CHANGELOG.md**
Update the CHANGELOG.md to reflect the features added, bugs fixed etc. clearly. Make sure the version is mentioned correctly.


### **3. Usage Instructions**
a. Add following as dependency in your pom.
```xml
 <dependency>
      <groupId>com.ceva.eai.bwce.generic.plugins</groupId>
      <artifactId>SFTPTechPlugin</artifactId>
      <version>1.0.0</version>
      <exclusions>
        <exclusion>
          <artifactId>*</artifactId>
          <groupId>*</groupId>
        </exclusion>
      </exclusions>
 </dependency>
```
	
b. **Inbound**: A ScheduleEvent will poll for files at a remote SFTP location. When new files are detected, they will be processed according to the configuration file that has been loaded.

c. **Outbound**: Use SendHTTPRequest () to handle outbound file processing via SFTP, which internally selects the appropriate outbound SFTP connection and routing details. 

Note: This will be an asynchronous call. The steps for configuring the SFTP message routing will be determined by the ConfigLoader 

d. **EndPoint Details** :

# XSD Schema Documentation

This document provides details about the XSD schema defined in `SFTPRouting.xsd`, which is part of the namespace `urn:ceva:eai:bwce:sftp:plugin`. The schema defines the structure for routing and managing SFTP connections, routing documents, and handling remote directories and files.

## Namespace
- **Target Namespace**: `urn:ceva:eai:bwce:sftp:plugin`
- **Imported Namespace**: `urn:ceva:eai:bwce:cfw:doc:commontypes`

---

## Key Elements

### 1. SFTPRouting
- **Type**: Complex type
- **Attributes**:
  - `enabled`: A boolean value, default is `true`.
- **Child Elements**:
  - `DestinationAlias`: Type `DestinationAliasType`, can appear 0 or more times.
  - `SFTPRoute`: A reference to the `SFTPRoute` element, can appear 0 or more times.
- **Unique Constraint**: Enforces uniqueness on the `alias` attribute of `SFTPRoute`.

- DestinationAliasType:
 -Attributes:
  - `alias`: A required string identifying the alias.
 --Child Elements:
  - `Destination`, `DestinationProperty`: Define routing properties using XPath-enabled types

### 2. SFTPRoute
- **Type**: Complex type
- **Attributes**:
  - `alias`: String, used to uniquely identify the route.
  - `PollInterval`, `CronExpression`: Strings defining the schedule.
  - `enabled`: Boolean, default is `true`.
- **Child Elements**:
  - `SFTPConnection`: Defines the connection settings.
  - `RouteKey`, `InboundDocRouting`, `OutboundDocRouting`: Optional and can appear multiple times.
- **Unique Constraints**: 
  - Uniqueness enforced on `InboundDocRouting` and `OutboundDocRouting` aliases.

### 3. SFTPConnection
- **Type**: Complex type
- **Attributes**: N/A
- **Child Elements**:
  - `Host`: Required, specifies the host for the SFTP connection.
  - `Port`: Optional, specifies the port.
  - `EnableDebug`, `Username`, `Password`, `PrivateKey`: Additional connection settings.
  - `ProxyHost`, `ProxyPort`, `ProxyType`: For configuring proxy connections.
  - `TimeoutMS`, `StableTimeMS`, `RemoteCreateDirs`: Various timeout and remote directory settings.
  - `RemoteCommand`: Defines commands executed remotely, can appear multiple times.

### 4. InboundDocRouting
- **Type**: Complex type
- **Attributes**:
  - `alias`: String, required to uniquely identify this routing.
  - `enabled`: Boolean, default is `true`.
- **Child Elements**:
  - `RemoteDir`: Specifies the remote directory.
  - `RemoteMask`: Defines a mask for filtering remote files, with attributes such as:
    - `isRegExp`, `isFlag`, `isBinary`, `dataExtension`, `stableTimeMS`, `maxFiles`, `allowZeroSize`, `stripBOM`.
  - `RemoteArchiveDir`, `RemoteCreateDirs`, `RemoteCommand`: For archiving and executing commands remotely.

- **RemoteCommandType**
- **Attributes**:
  - `qualifier`: A string defining the command's qualifier.
- **Content**:
  - Simple content extended from `doc:XPathEnabledStringType`.

### 5. OutboundDocRouting
- **Type**: Complex type
- **Attributes**:
  - `alias`: String, required.
  - `enabled`: Boolean, default is `true`.
- **Child Elements**:
  - `RemoteName`, `RemoteDir`: Specifies the name and directory for outbound files.
  - `RemoteTmpName`, `RemoteTmpDir`: Temporary name and directory settings.
  - `CompressionMethod`, `TimeoutMS`, `UseRename`, `ForceBinary`, `UseFlag`, `NotificationAlias`: Various file handling settings.

---
## Global Variables

| **Name**                                       | **Value**                              | **Type**    | **Description**                                                     |
|------------------------------------------------|----------------------------------------|-------------|---------------------------------------------------------------------|
| `/SFTPTechPlugin/Config/deploymentMode`         | `FT`                                   | String      | Specifies the deployment mode for the SFTP plugin (e.g., FT for file transfer).  |
| `/SFTPTechPlugin/Config/receiveContextPath`     | `/SFTPTechPlugin/ReceiveOutbound`       | String      | Defines the context path for receiving outbound files via SFTP.    |

