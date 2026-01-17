# JWKS Validation
___ 
## **MonoRepo for JWKS Validation.**
JWKS Validation used to parse, validate and CustomValidate x-jwt-assertion token.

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
	![Image Alt Text](./Images/JWKSMDImages/JWKS_MDP.png)
	
c. **parseJWT**: parseJWT process is used to parse the x-jwt-assertion token. It Returns the JWTToken and validity as output. Process .bwp as shown 
	![Image Alt Text](./Images/JWKSMDImages/ParseJWT.png)
	
**Input**: Provide the valid JWT token and returnValidity for knowing the validity of the token as shown 
	![Image Alt Text](./Images/JWKSMDImages/ParseJWTInput.png)
	
**Output**: Provides the validity of JWT Token in days and gives parsed JWT token as output shown 
	![Image Alt Text](./Images/JWKSMDImages/ParseJWTOutput.png)

d. **validateJWT**: ValidateJWT process is used to validate the x-jwt-assertion token based on the jwks.json generated using example url : "https://apim-gw-sit.cevalogistics.com/jwks" supplied through module properties. It Returns the JWTToken if validation is sucess else relavent error message. Process .bwp as shown 
	![Image Alt Text](./Images/JWKSMDImages/ValidateJWT.png)
	
**Input**: Provide Valid JWT and ClaimValidation for validating the parsed token for knowing the validity of the token as shown  
	![Image Alt Text](./Images/JWKSMDImages/ValidateJWTInput.png)
	
**Output**: Provides the valid JWT token as output shown 
	![Image Alt Text](./Images/JWKSMDImages/ValidateJWTOutput.png)


e. **validateCustomJWT**: ValidateCustomJWT process is used to validate the x-jwt-assertion token based on the jwks.json generated using example url : "https://apim-gw-sit.cevalogistics.com/jwks" supplied through module properties and public key reference. It Returns the JWTToken if validation is sucess else relavent error message.Process .bwp as shown 
	![Image Alt Text](./Images/JWKSMDImages/ValidateCustomJWT.png)
	
**Input**: Provide Valid JWT, ClockSkew and PublicKeyReference for validating the parsed token for knowing the validity of the token as shown 
	![Image Alt Text](./Images/JWKSMDImages/ValidateCustomJWTInput.png)
	
**Output**: Provides the valid JWT token as output shown 
	![Image Alt Text](./Images/JWKSMDImages/ValidateCustomJWTOutput.png)

# XSD Schema Documentation

a. This document provides details about the XSD schema defined in `JWTToken.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:jwt:token`. The schema defines the structure for JWTToken.

b. This document provides details about the XSD schema defined in `parseJWT.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:jwt:parse`. The schema defines the structure for parseJWT input and output.

c. This document provides details about the XSD schema defined in `validate.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:jwt:validate`. The schema defines the structure for validateJWT input and output.

d. This document provides details about the XSD schema defined in `validateCustomJWT.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:jwt:validate-custom`. The schema defines the structure for validateCustomJWT input and output.

## Namespace
- **Target Namespace**: `urn:ceva:eai:bwce:cfw:doc:jwt:token,urn:ceva:eai:bwce:cfw:doc:jwt:parse,urn:ceva:eai:bwce:cfw:doc:jwt:validate,urn:ceva:eai:bwce:cfw:doc:jwt:validate-custom`
- **Imported Namespace**: `urn:ceva:eai:bwce:cfw:doc:jwt:token`

---

## Key Elements

### 1. JWTToken
- **Type**: Complex type
- **Child Elements**:
  - `expiration`: Type `string`, An optional element. Spesifies the expiration of the token.
  - `issuedAt`: Type `string`, An optional element. Spesifies the issuedAt of the token

- allClaims:- Gives the domain information, allows to keep claim validation on the token.
**Type**: Complex type
- **Child Elements**:
  - `domain`: Type `string`, An optional element.
  - `name`: Type `string`, An optional element.
  - `values`: Type `string`, An optional element can appear 0 or more times.s executed remotely, can appear multiple times.

### 2. Input
- **Type**: Complex type
- **Child Elements**:
  - `token`: Type `string`, Specifies the token to be validated.
  - `clockSkew`: Type `int`, Specifies the clockSkew of the token to be validated.
  - `recodeToken`: Type `string`, Specifies the recodeToken to be validated.
  - `returnValidity`: Type `string`, when specified return the validity in days for the token.


### 3. Output
- **Type**: Complex type
- **Child Elements**:
  - `validityInDays`: Specifies the validity of the JWTToken.
  - `JWTToken`: Refers to JWTToken element

---
## Global Variables

| **Name**                                       | **Value**                              | **Type**    | **Description**                                                     |
|------------------------------------------------|----------------------------------------|-------------|---------------------------------------------------------------------|
| `/CommonCore/JWT/EndpointJWKS`         | `https://apim-gw-sit.cevalogistics.com/jwks`                                   | String      | Specifies the jwks url to fetch the jwks.json at runtime  |
| `/CommonCore/JWT/UpdateIntervalMin`     | 5       | Int      |   Specifies UpdateIntervalMin |
| `/CommonCore/JWT/DefaultClockSkew`         | 0                                   | Int      | Specifies DefaultClockSkew of the jwks token  |
| `/CommonCore/JWT/DefaultRecodeToken`         | true                                  | Boolean      | Specifies DefaultRecodeToken of the jwks token  |
| `/CommonCore/JWT/DefaultRecodeTokenPadding`         | false                                   | Boolean      | Specifies DefaultRecodeTokenPadding of the jwks token  |

