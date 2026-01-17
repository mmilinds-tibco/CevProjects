# ExceptionHandler 
___ 
## **MonoRepo for ExceptionHandler .**
ExceptionHandler  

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
	
b. **ExceptionHandler**: ExceptionHandler process is used to identify the fatal or recoverable type of exception.
	![Image Alt Text](./Images/Excep/ExcepHandler.png)

c. **ExceptionHandlerTest Process**: Test process will be present in CommonFrameworkTestSuite module in ExceptionHandlerTest package
	![Image Alt Text](./Images/Excep/ExcepTrueTest.png)
	![Image Alt Text](./Images/Excep/ExcepTrueTest1.png)
	![Image Alt Text](./Images/Excep/ExcepFalseTest.png)
	


# XSD Schema Documentation

a. This document provides details about the XSD schema defined in `ExceptionHandlerConfig.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:exceptionhandlerconfig`. The schema defines the structure for exceptionhandlerconfig.

b. This document provides details about the XSD schema defined in `ExceptionHandler.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:exceptionhandler`. The schema defines the structure for ExceptionHandler input and output .

## Namespace
- **Target Namespace**: `urn:ceva:eai:bwce:cfw:doc:exceptionhandlerconfig,urn:ceva:eai:bwce:cfw:doc:exceptionhandler`
- **Imported Namespace**: `urn:ceva:eai:bwce:cfw:doc:event,urn:ceva:eai:bwce:cfw:doc:faultdetails,urn:ceva:eai:bwce:cfw:doc:exceptionhandlerconfig`

---

## Key Elements

### 1. Input
- **Type**: Complex type
- **Child Elements**:
  - `DocIDPropsOverrideGroup`: Type `DocIDPropsOverrideGroup`, An optional element. Spesifies the Document Properties.
  - `LogMetaPropsBaseGroup`: Type `LogMetaPropsBaseGroup`, An optional element. Spesifies the log meta data.
  - `FaultDetails`: Type `FaultDetails`, An mandatory element. Spesifies the FaultDetails of an occured exception.


### 2. Matcher
- **Type**: Complex type
- **Child Elements**:
  - `properties`: Type `properties`, An mandatory element. Spesifies the properties of matched exception.

### 3. Output
- **Type**: Complex type
- **Child Elements**:
  - `DocumentID`: Type `string`, An mandatory element. Spesifies the DocumentID .
  - `properties`: Type `properties`, An mandatory element. Spesifies the properties of matched exception.

---