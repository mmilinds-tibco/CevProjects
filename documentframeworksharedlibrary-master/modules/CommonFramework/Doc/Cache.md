# Cache
___ 
## **MonoRepo for Cache .**
Cache used to "Store", "Retrieve" and "Remove".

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
	
b. **StoreInCache**: StoreInCache is used to store to the cache.
	![Image Alt Text](./Images/Cache/Store.png)

c. **RetrieveFromCache**: RetrieveFromCache process is used to retrieve from the cache.
	![Image Alt Text](./Images/Cache/Retrieve.png)

d. **RemoveFromCache**: RemoveFromCache process is used to remove from the cache.
	![Image Alt Text](./Images/Cache/Remove.png)
	
e. **StoreCacheTest**: StoreCacheTest process is present in CommonFrameworkTestSuite module in CacheTest package. Below Screenshots provide the input and output of the process while testing
	![Image Alt Text](./Images/Cache/Store1.png)
	![Image Alt Text](./Images/Cache/Store2.png)
	![Image Alt Text](./Images/Cache/Store3.png)
	![Image Alt Text](./Images/Cache/Store4.png)
	![Image Alt Text](./Images/Cache/Store5.png)
	![Image Alt Text](./Images/Cache/Store6.png)


f. **RetrieveCacheTest**: RetrieveCacheTest process is present in CommonFrameworkTestSuite module in CacheTest package. Below Screenshots provide the input and output of the process while testing
	![Image Alt Text](./Images/Cache/Retrieve1.png)
	![Image Alt Text](./Images/Cache/Retrieve2.png)
	![Image Alt Text](./Images/Cache/Retrieve3.png)


g. **RemoveCacheTest**: RemoveCacheTest process is present in CommonFrameworkTestSuite module in CacheTest package. Below Screenshots provide the input and output of the process while testing
	![Image Alt Text](./Images/Cache/Remove1.png)
	![Image Alt Text](./Images/Cache/Remove2.png)
	![Image Alt Text](./Images/Cache/Remove3.png)

# XSD Schema Documentation

a. This document provides details about the XSD schema defined in `StoreInCache.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:StoreInCache`. The schema defines the structure for StoreInCache input and output .

b. This document provides details about the XSD schema defined in `RetrieveFromCache.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:RetrieveFromCache`. The schema defines the structure for RetrieveFromCache input and output.

c. This document provides details about the XSD schema defined in `RemoveFromCache.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:RemoveFromCache`. The schema defines the structure for RemoveFromCache input and output.

## Namespace
- **Target Namespace**: `urn:ceva:eai:bwce:cfw:doc:StoreInCache, urn:ceva:eai:bwce:cfw:doc:RetrieveFromCache,urn:ceva:eai:bwce:cfw:doc:RemoveFromCache`

---

## Key Elements

### 1. Input
- **Type**: Complex type
- **Child Elements**:
  - `CacheName`: Type `string`, An mandatory element. Spesifies the CacheName of cache.
  - `Key`: Type `string`, An mandatory element. Spesifies the Key of cache.


### 2. Output
- **Type**: Complex type
- **Child Elements**:
  - `Key`: Type `string`, An mandatory element. Spesifies the Key of cache.
  - `CacheStatus`: Type `string`, An mandatory element. Spesifies the CacheStatus of cache.

