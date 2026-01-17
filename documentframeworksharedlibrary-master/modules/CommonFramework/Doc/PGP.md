# PGP Encryption 
___ 
## **MonoRepo for PGP Encryption .**
PGP Encryption  used to "encryptAndOrSignDoc" and "decryptAndOrVerifyDoc".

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

b. **Generate .Key**: To Generate the Public and Private key file refer to the hum page  https://hum.logistics.corp/xwiki/bin/view/Enterprise%20Integration%20CoE/Enterprise%20Service%20Bus%20-%20New%20TIBCO%20Platform/04.%20Developer%20Guide/PGPEncryption/
	
c. **encryptAndOrSignDoc**: encryptAndOrSignDoc process is used to encrypt and sign the document using PGP public key certificate.
	![Image Alt Text](./Images/PGP/PGPEncryption.png)
d. **decryptAndOrVerifyDoc**: decryptAndOrVerifyDoc process is used to decrypt and verify the sign using the PGP private key.
	![Image Alt Text](./Images/PGP/PGPDecryption.png)
	
e. **Module Property Declaration**: Below is the sample module property configuration for reference
	![Image Alt Text](./Images/PGP/PGP.png)
	
f. **SampleTestProcess**: Sample test process will be present in CommonFrameworkTestSuite module in PGPTesting package

g. **PGPTestWithPassword**: This test process is sample for with password encrypt and decrypt
	![Image Alt Text](./Images/PGP/WithPassword.png)

**Encryption And Decryption**: We need to supply the passphrase given during the creation of both public and private .key files. 
	![Image Alt Text](./Images/PGP/WithPasswordEnc.png)
	![Image Alt Text](./Images/PGP/WithPasswordDec.png)

h. **PGPTestWithOutPassword**: This test process is sample for without password encrypt and decrypt
	![Image Alt Text](./Images/PGP/WithOutPassword.png)
	
**Encryption And Decryption**: We need to supply both public and private .key files generated without password. 
	![Image Alt Text](./Images/PGP/WithOutPasswordEnc.png)
	![Image Alt Text](./Images/PGP/WithOutPasswordDec.png)
	
i. **PGPTestWithPasswordAndSignature**: This test process is sample for with password and Signature encrypt and decrypt.
	![Image Alt Text](./Images/PGP/Signature.png)

**Encryption And Decryption**: We need to supply both public and private .key files generated with password and signature. 
	![Image Alt Text](./Images/PGP/SignatureEnc.png)
	![Image Alt Text](./Images/PGP/SignatureDec.png)
	
**Document**: Validate the Document In all above cases.
	![Image Alt Text](./Images/PGP/Doc.png)

# XSD Schema Documentation

a. This document provides details about the XSD schema defined in `EncryptAndOrSignDoc.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:pgp:EncryptAndOrSignDoc`. The schema defines the structure for encryptAndOrSignDoc input and output .

b. This document provides details about the XSD schema defined in `DecryptAndOrVerifyDoc.xsd`, which is part of the namespace `urn:ceva:eai:bwce:cfw:doc:pgp:DecryptAndOrVerifyDoc`. The schema defines the structure for decryptAndOrVerifyDoc input and output.

## Namespace
- **Target Namespace**: `urn:ceva:eai:bwce:cfw:doc:pgp:EncryptAndOrSignDoc, urn:ceva:eai:bwce:cfw:doc:pgp:DecryptAndOrVerifyDoc`
- **Imported Namespace**: `urn:ceva:eai:bwce:cfw:doc:event`

---

## Key Elements

### 1. EncryptAndOrSignDoc
- **Type**: Complex type
- **Child Elements**:
  - `DocumentID`: Type `string`, An mandatory element. Spesifies the DocumentID for encryption.
  - `DocInputGroup`: Type `DocInputGroup`, An optional element. Spesifies the DocInputGroup of the document.
  - `PGPEncryptConfigProducerOptions`: Type `PGPEncryptConfigProducerOptions`, An mandatory element. Spesifies the PGPEncryptConfigProducerOptions like public key location and to sign doc or not details.


### 2. DecryptAndOrVerifyDoc
- **Type**: Complex type
- **Child Elements**:
  - `DocumentID`: Type `string`, An mandatory element. Spesifies the DocumentID for encryption.
  - `DocInputGroup`: Type `DocInputGroup`, An optional element. Spesifies the DocInputGroup of the document.
  - `PGPEncryptionConfigConsumerOptions`: Type `PGPEncryptionConfigConsumerOptions`, An mandatory element. Spesifies the PGPEncryptionConfigConsumerOptions like private key location and to verify doc or not details.

### 3. Output
- **Type**: Complex type
- **Child Elements**:
  - `DocumentID`: Type `string`, An mandatory element. Spesifies the DocumentID for encryption.
  - `DocumentAttributes`: Type `DocumentAttributes`, An mandatory element. Spesifies the DocumentAttributes of the document.


---
## Global Variables

| **Name**                                       | **Value**                              | **Type**    | **Description**                                                     |
|------------------------------------------------|----------------------------------------|-------------|---------------------------------------------------------------------|
| `/CommonCore/PGP/keyStoreBasePath`         | `\Projects\CEVA\Document\asc\`                                   | String      | Specifies the PGP public and private key location  |
