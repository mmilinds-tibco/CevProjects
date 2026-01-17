# Scheduler
___ 
## **MonoRepo for Scheduler .**
Scheduler used to convert java object pollJobInfoRef to xml.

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
      <artifactId>CommonFramework</artifactId>
      <version>1.0.0</version>
      <exclusions>
        <exclusion>
          <artifactId>*</artifactId>
          <groupId>*</groupId>
        </exclusion>
      </exclusions>
    </dependency>
```
	
b. **GetPollJobInfo**: GetPollJobInfo used to convert java object pollJobInfoRef to xml.
	![Image Alt Text](./Images/SendDoc/Poll.jpg)

**Input**: Provide the java object reference for pollJobInfoRef. Sample Process SFTPTechPlugin (SFTPTechPlugin.Mediation.Inbound.ScheduleEvent)
	![Image Alt Text](./Images/SendDoc/Poll1.jpg)	


**Output**: Gives the java to xml converted output
	![Image Alt Text](./Images/SendDoc/Poll2.jpg)	
# XSD Schema Documentation

a. This document provides details about the XSD schema defined in `getpolljobinfo.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:getpolljobinfo`. The schema defines the structure for getpolljobinfo input and output.


## Namespace
- **Target Namespace**: `urn:ceva:eai:bwce:cfw:doc:getpolljobinfo`
- **Imported Namespace**: `www.tibco.com/plugin/java/xmlSchema/com.ceva.eai.bwce.generic.cfw.scheduler.PollScheduleJobInfo`
---

## Key Elements

### 1. Input
- **Type**: Complex type
- **Child Elements**:
  - `pollJobInfoRef`: Type `string`, An mandatory element. Spesifies the pollJobInfoRef object reference.


### 2. output
- **Type**: Complex type
- **Child Elements**:
  - `PollScheduleJobInfo`: Type `PollScheduleJobInfo`, An mandatory element. Spesifies the PollScheduleJobInfo xml format of object reference pollJobInfoRef.

