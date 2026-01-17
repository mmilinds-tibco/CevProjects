# CommonFramework 1.3.1  
___ 

### **3. Usage Instructions**
Add following as dependency in your pom. Make sure versions of framework mono repo plugins align to same version to avoid dependency version clash.


#### CommonFramework**

```xml
<dependency>
  <groupId>com.ceva.eai.bwce.generic.plugins</groupId>
  <artifactId>CommonFramework</artifactId>
  <version>1.3.1</version>
  <exclusions>
    <exclusion>
      <groupId>*</groupId>
      <artifactId>*</artifactId>
    </exclusion>
  </exclusions>
</dependency>
```

#### CommonXPathFunctions

```xml
<dependency>
  <groupId>com.ceva.eai.bwce.generic.plugins</groupId>
  <artifactId>CommonXPathFunctions</artifactId>
  <version>1.3.1</version>
  <scope>provided</scope>
  <exclusions>
    <exclusion>
      <groupId>*</groupId>
      <artifactId>*</artifactId>
    </exclusion>
  </exclusions>
</dependency>
```

#### CommonRouter

```xml
<dependency>
  <groupId>com.ceva.eai.bwce.generic.plugins</groupId>
  <artifactId>CommonRouter</artifactId>
  <version>1.3.1</version>
  <exclusions>
    <exclusion>
      <groupId>*</groupId>
      <artifactId>*</artifactId>
    </exclusion>
  </exclusions>
</dependency>
```

#### EMSTechPlugin 

```xml
<dependency>
  <groupId>com.ceva.eai.bwce.generic.plugins</groupId>
  <artifactId>EMSTechPlugin</artifactId>
  <version>1.3.1</version>
  <exclusions>
    <exclusion>
      <artifactId>*</artifactId>
      <groupId>*</groupId>
    </exclusion>
  </exclusions>
</dependency>
```

#### MQTechPlugin

```xml
<dependency>
  <groupId>com.ceva.eai.bwce.generic.plugins</groupId>
  <artifactId>MQTechPlugin</artifactId>
  <version>1.3.1</version>
  <exclusions>
    <exclusion>
      <artifactId>*</artifactId>
      <groupId>*</groupId>
    </exclusion>
  </exclusions>
</dependency>
```

#### SFTPTechPlugin

```xml
<dependency>
  <groupId>com.ceva.eai.bwce.generic.plugins</groupId>
  <artifactId>SFTPTechPlugin</artifactId>
  <version>1.3.1</version>
  <exclusions>
    <exclusion>
      <artifactId>*</artifactId>
      <groupId>*</groupId>
    </exclusion>
  </exclusions>
</dependency>
```

#### AMZS3TechPlugin

```xml
<dependency>
  <groupId>com.ceva.eai.bwce.generic.plugins</groupId>
  <artifactId>AMZS3TechPlugin</artifactId>
  <version>1.3.1</version>
  <exclusions>
    <exclusion>
      <groupId>*</groupId>
      <artifactId>*</artifactId>
    </exclusion>
  </exclusions>
</dependency>
```

# Release Notes — Version 1.3.1

## Overview
This release delivers improvements across document processing, transcoding, templating, MQ plugin behavior, DocumentBuilder enhancements, routing fixes, and general framework stability improvements.

---

# Features & Enhancements

## Document Builder / Document Framework
- Reworked document builder
- Added DocumentBuilder additions
- Preparing for incremental DocumentBuilder features
- Implemented `cloneDocumentProperties` and used in docrouter to prevent property conflicts
- Added legacy support for `ExceptionAlert` and validation schema
- Added `B2BDocRoutingKeys` to `DestinationOutputKeys`
- Added custom namespaces to evaluate XSLT and miscellaneous utilities
- Extended `ExceptionAlert` schema with new EAI & BusinessContext metadata
- Added instruction to replace version references in `MANIFEST.MF`
- Schema generation updates
- Added routing config properties to evaluate expressions
- Route schema import improvements

## Transcoder / Expression / Templating
- Flattened message structure in `EvaluateExpression`
- Changed validator/transcoder from `Function` → `BiFunction` for context support
- Added `applyTemplate` function (CommonTypes & evaluate function)
- Added Transcoder output format flexibility (`DocumentAttributes`, `ArrayFull`, `ArrayBasic`)
- Added context support to Transcoder
- Added `EXTERNAL_TO_INTERN_ALL` directory support
- Added transcode headers fix
- Added Transcoder changes for MQ properties
- Implemented transcoding action/mode
- Draft transcoding improvements
- Corrected enum for transcoding
- AnyConverter initial version + refinements
- Resource fine tuning
- Bugfixes on non-override config properties

## MQ Tech Plugin
- Added MQ Activity Error Catch block
- Fixed MQEventSource Catch Block and added `/Service/mqListenerStartDelay`
- Added module property `/MQTechPlugin/FromMQ/Transcode/defaultExternalCategory`
- Updated Transcode Headers logic
- Improved MSGToFile and ToCloud MQ properties
- Set AutoStart to FALSE by default for MQTextReceiver & MQBytesReceiver

## Templating
- Added FreeMarker as templating engine in ScriptFactory
- Added templating scripts
- Improved template utilities

## Routing
- Routing bugfix merged
- Fixed document router multi-match bug
- Router alignment updates
- Router XPath identify uses PascalCase
- Added FT mode / activation support
- AWSS3 and SFTP alignment
- Added routing config property evaluation enhancements
- MQTranscode routing improvements

## General Framework Improvements
- Store token metadata (e.g., sticky cookie)
- Improvements to StarterManager and AppInfoFetcher
- Updated illegal attribute names
- Updated manifest for 1.3.1
- Added `getSystemEnvProperty` utility
- Parent and SNAPSHOT cleanup
- Fixed early StartManager & AppInfo initialization timing
- Removed deprecated DeploymentAdmin functionality
- Updated log messages for MsgToFile and MsgEventsource
- Added `RenderXmlAdv` and updated RenderDocument to use it
- Added FT toggling flags (`FT_Enabled`, `FT_UseActivation`)

---

# Bug Fixes
- Fixed HttpClient issue with documentId + internal layout (base64 alignment)
- Fixed PGP decryption passphrase bug
- Fixed early StartManager & AppInfo startup
- Fixed document router multi-match bug
- Bugfix for non-override config property
- Fixes for MQEventSource catch block
- Fixes for MQ plugin transcode headers
- Corrected enum for transcoding
- Fixed parent & manifest inconsistencies
- Routing bugfix applied
- Misc cleanup and small fixes

---

# Technical / Internal
- Removed Maven compiler warnings
- Module dependencies changed to `scope=provided`
- Removed redundant codec code
- Misc internal cleanup
- Merge updates from multiple feature branches
- Updated manifests and POM versions
- Added release documentation
- Cleanup in converter and context handling
- Updated deployment/pipeline configuration (BWCE-645)

---

# 📄 Version Update
- Updated POM version to **1.3.1**
- Updated related manifests to **1.3.1**

