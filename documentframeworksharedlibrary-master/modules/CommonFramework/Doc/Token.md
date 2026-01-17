# Token
___ 
## **MonoRepo for Token .**
Token used to generate the jwt token.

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

b. **Module Property Declaration**: Below is the sample module property configuration for reference :
Default Declaration as "OAuthToken" 
	![Image Alt Text](./Images/Token/MP1.png)
	
Custum Declaration of OAuthToken as "MyToken"
	![Image Alt Text](./Images/Token/MP2.png)
	
	
c. **FetchAccessToken**: FetchAccessToken is used to generate the JWT token.
	![Image Alt Text](./Images/Token/Token.png)

d. **SampleTestProcess**: Sample test process will be present in CommonFrameworkTestSuite module in TokenTest package. The Process have the custom declaration as "MyToken"
	![Image Alt Text](./Images/Token/TestToken1.png)

e. **TestResults**: Below are the test results after configuration as "MyToken".
	![Image Alt Text](./Images/Token/Defaulttoken3.png)
	
Custum Declaration of OAuthToken as "OAuthToken"
	![Image Alt Text](./Images/Token/Defaulttoken1.png)
	![Image Alt Text](./Images/Token/Defaulttoken2.png)
	![Image Alt Text](./Images/Token/Defaulttoken3.png)


# XSD Schema Documentation

a. This document provides details about the XSD schema defined in `FetchAccessToken.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:FetchAccessToken`. The schema defines the structure for FetchAccessToken input.

b. This document provides details about the XSD schema defined in `OAuthToken.xsd`, which is part of the namespace `urn:com.ceva.eai.bwce.generic.cfw.oauth.OAuthToken`. The schema defines the structure for FetchAccessToken output.


## Namespace
- **Target Namespace**: `urn:ceva:eai:bwce:cfw:doc:FetchAccessToken, urn:com.ceva.eai.bwce.generic.cfw.oauth.OAuthToken`

---

## Key Elements

### 1. Input
- **Type**: Complex type
- **Child Elements**:
  - `TokenName`: Type `string`, An mandatory element. Spesifies the TokenName of Token.


### 2. OAuthToken
- **Type**: Complex type
- **Child Elements**:
  - `token_type`: Type `string`, An mandatory element. Spesifies the token_type.
  - `access_token`: Type `string`, An mandatory element. Access_token which is requested.

## Global Variables

| **Name**                                       | **Value**                              | **Type**    | **Description**                                                     |
|------------------------------------------------|----------------------------------------|-------------|---------------------------------------------------------------------|
| `/CommonCore/Token/contextManager`         | `CommonCore.GlobalInstance.ContextManagerGlobalInstance`                                   | String      | Specifies the ContextManagerGlobalInstance path  |
| `/CommonCore/Token/tokenManagerConfig`         | `/CommonCore/Token/OAuthToken/`                                   | String      | Specifies the token configuration path in ModuleProperties  |
| `/CommonCore/Token/OAuthToken/httpMethod`         | `POST`                                   | String      | Specifies the method of invocation  |
| `/CommonCore/Token/OAuthToken/host`         | `https://apim-gw-sit.cevalogistics.com`                                   | String      | Specifies the host that we invoke |
| `/CommonCore/Token/OAuthToken/resourceURI`         | `/token`                                   | String      | Specifies the resource uri  |
| `/CommonCore/Token/OAuthToken/clientID`         | `DBsQa4ZyAzPBY1ESX6mMwyUlfBca`                                   | String      | Specifies the clinetID for invocation  |
| `/CommonCore/Token/OAuthToken/clientSecret`         | `qnWuEDpOEHp7ffzu78VbJxX7m8Ya`                                   | String      | Specifies the clientSecret for invocation  |