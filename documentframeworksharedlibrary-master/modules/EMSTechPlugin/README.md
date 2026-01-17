# EMSTechPlugin
___ 
## **MonoRepo for EMSTechPlugin.**
EMSTechPlugin is a generic passthrough component for MQ (EAI MQ) and CommonRouter SharedModule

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
      <artifactId>EMSTechPlugin</artifactId>
      <version>1.0.0</version>
      <exclusions>
        <exclusion>
          <artifactId>*</artifactId>
          <groupId>*</groupId>
        </exclusion>
      </exclusions>
 </dependency>
```
	
b. **Inbound**: A MQ Listener for messages from MQ Server is in place which recieves the messages and shares it to CommonRouter shared module for further Processing.

c. **Outbound**: Use SendHTTPRequest () to handle outbound MQ processing via CommonRouter, which internally selects the appropriate outbound SFTP connection and routing details.

d. **EndPoint Details** :


## Global Variables

| **Name**                                                         | **Value**                              | **Type**    | **Description**                                                     |
|------------------------------------------------------------------|----------------------------------------|-------------|---------------------------------------------------------------------|
| `/EMSTechPlugin/FromEMS/Service/correlationIDPropName`             | `CMCCorrelationID`                     | String      | The property name used for correlation IDs in the service context.  |
| `/EMSTechPlugin/FromEMS/Service/receiverContextPath`               | `/cmc/receive`                         | String      | Context path for receiving messages in the MQ service.              |
| `/EMSTechPlugin/FromEMS/Service/mqDestinationBytes`                | `load_test_queue_bytes`                | String      | Specifies the destination queue for byte messages.                 |
| `/EMSTechPlugin/FromEMS/Service/mqDestinationBytesDLQ`             | `load_test_dlq_bytes`                  | String      | Dead-letter queue for failed byte messages.                        |
| `/EMSTechPlugin/FromEMS/Service/mqDestinationBytesInstances`       | `1`                                    | Integer     | Number of instances for byte message destinations.                  |
| `/EMSTechPlugin/FromEMS/Service/mqDestinationText`                 | `load_test_queue_text`                 | String      | Specifies the destination queue for text messages.                 |
| `/EMSTechPlugin/FromEMS/Service/mqDestinationTextContextPath`      | `/cmc/receiveText`                     | String      | Context path for receiving text messages in the MQ service.        |
| `/EMSTechPlugin/FromEMS/Service/mqDestinationTextDLQ`              | `load_test_dlq_text`                   | String      | Dead-letter queue for failed text messages.                        |
| `/EMSTechPlugin/FromEMS/Service/mqDestinationTextInstances`        | `1`                                    | Integer     | Number of instances for text message destinations.                 |
| `/EMSTechPlugin/FromEMS/Connection/mqHostName`                     | `localhost`                            | String      | Hostname of the MQ server.                                        |
| `/EMSTechPlugin/FromEMS/Connection/mqPort`                         | `43018`                                | Integer     | Port number for the MQ server connection.                         |
| `/EMSTechPlugin/FromEMS/Connection/mqUser`                         |                                        | String      | Username for connecting to the MQ server.                         |
| `/EMSTechPlugin/FromEMS/Connection/mqPassword`                     | `#!Gm2FYIEQEmB5+o19jxUpRA==`           | Password    | Password for the MQ user connection (use securely).              |
| `/EMSTechPlugin/FromEMS/Connection/mqServerChannelName`            | `SYSTEM.DEF.SVRCONN`                   | String      | Name of the server connection channel for MQ.                      |
| `/EMSTechPlugin/FromESB/Service/receiverContextPath`               | `/esb/receive`                         | String      | Context path for receiving messages in the ESB service.           |

