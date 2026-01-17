# Render
___ 
## **MonoRepo for Render .**
Render have an utility RenderDocument.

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
	![Image Alt Text](./Images/Render/RenderMP.jpg)
	
c. **RenderDocument**: RenderDocument used to get create, clone and create a child document.
	![Image Alt Text](./Images/Render/Render.jpg)
	
**Input**: Provide the content and attributes for Document creation 
	![Image Alt Text](./Images/Render/Render1.jpg)
	
**Output**: Provides the DocumentId as output
	![Image Alt Text](./Images/Render/Render2.jpg)
	![Image Alt Text](./Images/Render/Render3.jpg)
	![Image Alt Text](./Images/Render/Render4.jpg)

# XSD Schema Documentation

a. This document provides details about the XSD schema defined in `getRendertring.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:config:getRendertring`. The schema defines the structure for getRendertring input and output.

b. This document provides details about the XSD schema defined in `listRender.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:config:listRender`. The schema defines the structure for listRender input and output.


## Namespace
- **Target Namespace**: `urn:ceva:eai:bwce:cfw:doc:config:getRendertring,urn:ceva:eai:bwce:cfw:doc:config:listRender`
- **Imported Namespace**: `urn:ceva:eai:bwce:cfw:doc:config:Render`
---

## Key Elements

### 1. Input
- **Type**: Complex type
- **Child Elements**:
  - `ParentDocumentID`: Type `string`, An mandatory element. Spesifies the ParentDocumentID.
  - `DocInputGroup`: Type `DocInputGroup`, An optional element. Spesifies the DocInputGroup of the document.
  - `Content`: Type `Content`, An optional element. Spesifies the content of the document.
	

### 2. Output
- **Type**: Complex type
- **Child Elements**:
  - `DocumentID`: Type `string`, An mandatory element. Spesifies the DocumentID .
  - `DocumentAttributes`: Type `DocumentAttributes`, An mandatory element. Spesifies the DocumentAttributes of the document.

