# BussinessRules 
___ 
## **MonoRepo for BussinessRules .**
BussinessRules  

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
	
b. **BussinessRules**: BussinessRules is used to get the results from Camunda Store

c. **BussinessRulesTest Process**: Test process will be present in CommonFrameworkTestSuite module in BussinessRulesTest package
![Image Alt Text](./Images/BussinessRules/BussinessRules1.jpg)


# Cache Configuration For BussinessRules

a. Copy Cache ModuleProperty configuration from CommonFramework to the module bussinessrules is being used for cache as shown in below screenshot
![Image Alt Text](./Images/BussinessRules/Cache1.jpg)

b. Rename the DefaultCache name to your preffered cache name ex:BRCache
![Image Alt Text](./Images/BussinessRules/Cache2.jpg)

# RuleUtils Prefix Function wise testing

**rulesutil:getResults(<< key >>)**: It is used to get the all matching results of the specified key
![Image Alt Text](./Images/BussinessRules/BussinessRules2.jpg)

**rulesutil:getResultsAsXML(<< key >>)**: It is used to get the all matching results as xml of the specified key
![Image Alt Text](./Images/BussinessRules/BussinessRules3.jpg)

**rulesutil:getResult($varInitRule, 'BlockedCountry')**: It is used to get the matching results of a Key with given Name ex: "BlockedCountry" as name
![Image Alt Text](./Images/BussinessRules/BussinessRules4.jpg)

**rulesutil:executeRequest(<< key >>)**: It is used to load the rule configuration with given key.
![Image Alt Text](./Images/BussinessRules/BussinessRules5.jpg)

**rulesutil:setArgument($varInitRule, 'ISO2', 'NL')**: It is used to set the value for the argument
![Image Alt Text](./Images/BussinessRules/BussinessRules5.jpg)

**rulesutil:initRequest($varRuleEngine, $_processContext/JobId, 'GetCountry')**: It is used to initailise the ruleEngine with given configuration and rule name.
![Image Alt Text](./Images/BussinessRules/BussinessRules5.jpg)

**rulesutil:getResultDelimited(<< key >>, << valueDelimiter >>, << resultDelimiter >>)**: It is used to get the results with given value and result delimiters.
![Image Alt Text](./Images/BussinessRules/BussinessRules7.jpg)

**rulesutil:getResultNames(<< key >>)**: It is used to get all the result attribute names
![Image Alt Text](./Images/BussinessRules/BussinessRules8.jpg)

**rulesutil:getResultAsXML(<< key >>, << nodeName >>)**: It gives the result as xml with given nodeName as root element.
![Image Alt Text](./Images/BussinessRules/BussinessRules9.jpg)

**rulesutil:getResultNamesDelimited(<< key >>, << delimiter >>)**: It gives the result names with given delimiter.
![Image Alt Text](./Images/BussinessRules/BussinessRules10.jpg)


**rulesutil:getResultsDelimited(<< key >>, << valueDelimiter >>, << resultDelimiter >>, << rowDelimiter >>)**: It gives the results with Value, Result, Row Delimiter.
![Image Alt Text](./Images/BussinessRules/BussinessRules11.jpg)

**rulesutil:getResultsAsXMLExt(<< key >>, << rootName >>, << nodeName >>)**: It gives the result with given rootName and nodeName.
![Image Alt Text](./Images/BussinessRules/BussinessRules12.jpg)


**rulesutil:getRowCount($varInitRule)**: It is used to give the count of Rows matching the given key.
![Image Alt Text](./Images/BussinessRules/BussinessRules13.jpg)

**rulesutil:getRowNumber($varInitRule)**:It is matching row number with Key.
![Image Alt Text](./Images/BussinessRules/BussinessRules14.jpg)

**rulesutil:getRowNumbers($varInitRule)**: It is used to give the matching rownumbers with given key.
![Image Alt Text](./Images/BussinessRules/BussinessRules15.jpg)

**rulesutil:removeRequest(<< key >>)**: It is used to remove the executed request from the cache

**rulesutil:clearProcess(<< key >>)**: It is used to clear the rule configuration initialised

**rulesutil:getRowNumbers(<< key >>) && rulesutil:setRowNumber(<< key >>,<< rowNumber >>)**: It is used to give the matching rownumbers with given key and setRowNumber is used to set the delimeted rownumber to extract the value with getResult.
![Image Alt Text](./Images/BussinessRules/set_getRowNumbers.jpg)
![Image Alt Text](./Images/BussinessRules/set_getRowNumbers1.jpg)

# Hit Policy "Rule Order / Collect"

a. To get the multiple results we need to set the hit policy as **Rule Order / Collect** to use multiple matching results.
![Image Alt Text](./Images/BussinessRules/Hit1.jpg)

![Image Alt Text](./Images/BussinessRules/Hit3.jpg)
EUMember=Y||N||N,CautionCountry=N||N||N,EFTAMember=N||N||N,CETCorrection=,BlockedCountry=N||Y||N|

![Image Alt Text](./Images/BussinessRules/Hit2.jpg)
N||Y||N


# XSD Schema Documentation

a. This document provides details about the XSD schema defined in `ConfigLoaderProcess.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:config:loaderprocess`. 

## Namespace
- **Target Namespace**: `urn:ceva:eai:bwce:cfw:doc:config:loaderprocess`

---

## Key Elements

### 1. Input
- **Type**: Complex type
- **Child Elements**:
  - `alias`: Type `string`, An mandatory element. Spesifies the alias for configuration.
  - `mode`: Type `string`, An optional element. Spesifies the mode for configuration.
  - `resourceURL`: Type `string`, An optional element. Spesifies the resourceURL for configuration. Example files will be attached
  - `charEncoding`: Type `string`, An optional element. Spesifies the charEncoding for configuration.

## Global Variables

| **Name**                                       | **Value**                              | **Type**    | **Description**                                                     |
|------------------------------------------------|----------------------------------------|-------------|---------------------------------------------------------------------|
| `/CommonFramework/CommonCore/Config/configBasePath`         | `/bwconfig`                                   | String      | Specifies the base path for the template being refered from configxml  |
| `/CommonFramework/CommonCore/BusinessRules/Service/userName`         | `admin`                                   | String      | Specifies the base path for the template being refered from configxml  |
| `/CommonFramework/CommonCore/BusinessRules/Service/passWord`         | `1Ceva4All!`                                   | String      | Specifies the base path for the template being refered from configxml  |
| `/CommonFramework/CommonCore/BusinessRules/Service/hostName`         | `dmn-eai-sit.keu.logistics.corp`                                   | String      | Specifies the base path for the template being refered from configxml  |