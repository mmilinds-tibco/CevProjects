# SendDocument
___ 
## **MonoRepo for SendDocument .**
SendDocument is used to make the call to an external party.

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
b. **Module Property Declaration**: Below is the sample module property configuration for reference
	![Image Alt Text](./Images/SendDoc/SendDocMP.jpg)	

c. **SendDocument**: SendDocument is used to make the call to an external party. 
	![Image Alt Text](./Images/SendDoc/SendDoc1.jpg)

**Input**: Provide the valid DocumentID, Document Attributes and Valid Destination details for communicating with external party.
	![Image Alt Text](./Images/SendDoc/SendDoc2.jpg)
	For Sample input we can refer to SFTPTechPlugin (SFTPTechPlugin.Mediation.Inbound.GetSingleMessage.bwp)
	![Image Alt Text](./Images/SendDoc/SendDoc4.jpg)

**Output**:	Provide the valid DocumentID, Document Attributes as output.
	![Image Alt Text](./Images/SendDoc/SendDoc3.jpg)

# XSD Schema Documentation

a. This document provides details about the XSD schema defined in `SendDocument.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:senddocument`. The schema defines the structure for FetchAccessSendDocument input and output.


## Namespace
- **Target Namespace**: `urn:ceva:eai:bwce:cfw:doc:senddocument
- **Imported Namespace**: `urn:ceva:eai:bwce:cfw:doc:event`

---

## Key Elements

### 1. Input
- **Type**: Complex type
- **Child Elements**:
  - `DocumentID`: Type `string`, An mandatory element. Spesifies the DocumentID of SendDocument.
  - `Destination`: Type `complextType`, An mandatory element. Spesifies the Destination of SendDocument.


### 2. OAuthSendDocument
- **Type**: Complex type
- **Child Elements**:
  - `DocumentID`: Type `string`, An mandatory element. Spesifies the DocumentID.
  - `DocumentAttributes`: Type `DocumentAttributes`, An mandatory element. Spesifies the DocumentAttributes of Document.

