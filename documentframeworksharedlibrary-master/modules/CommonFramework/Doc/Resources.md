# Resources
___ 
## **MonoRepo for Resources .**
Resources have to utilites GetResourceString and ListResources.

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
	
b. **GetResourceString**: GetResourceString used to get the content of the resource.
	![Image Alt Text](./Images/SendDoc/GetR.jpg)
	
**Input**: Provide the valid resourceURI as input
	![Image Alt Text](./Images/SendDoc/GetR1.jpg)

**Output**: Returns the ResourceString as output
	![Image Alt Text](./Images/SendDoc/GetR2.jpg)


c. **ListResources**: ListResources used to list the resources in namespace "'urn:ceva:eai:bwce:cfw:doc:config:resources'".
	![Image Alt Text](./Images/SendDoc/ListR.jpg)

**Input**: Provide the valid resourceURI as input
	![Image Alt Text](./Images/SendDoc/ListR1.jpg)

**Output**: Returns the ResourceString as output
	![Image Alt Text](./Images/SendDoc/ListR2.jpg)


# XSD Schema Documentation

a. This document provides details about the XSD schema defined in `getresourcestring.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:config:getresourcestring`. The schema defines the structure for getresourcestring input and output.

b. This document provides details about the XSD schema defined in `listresources.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:config:listresources`. The schema defines the structure for listresources input and output.


## Namespace
- **Target Namespace**: `urn:ceva:eai:bwce:cfw:doc:config:getresourcestring,urn:ceva:eai:bwce:cfw:doc:config:listresources`
- **Imported Namespace**: `urn:ceva:eai:bwce:cfw:doc:config:resources`
---

## Key Elements

### 1. Input
- **Type**: Complex type
- **Child Elements**:
  - `resourceURI`: Type `string`, An mandatory element. Spesifies the resourceURI of a resuource string.


### 2. output
- **Type**: Complex type
- **Child Elements**:
  - `resourceString`: Type `resourceString`, An mandatory element. Spesifies the resourceString of a given resourceURI.

