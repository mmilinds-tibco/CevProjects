# CommonRouter
___ 
## **MonoRepo for CommonRouter.**
CommonRouter is a generic routing component for content and context based routing.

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
      <artifactId>CommonRouter</artifactId>
      <version>1.0.0</version>
      <exclusions>
        <exclusion>
          <artifactId>*</artifactId>
          <groupId>*</groupId>
        </exclusion>
      </exclusions>
 </dependency>
```
Note: Kindly check latest version of the project before using the dependency.

b. You can use a subprocess activity to call ProcessRouting subprocess from CommonRouter or You can make call to DocReceiver which starts with HTTPReceiver.
In both the cases ProcessRouting subprocess will be called.

c. It will be an asynchronous call. Steps are to be decided to Load MsgRouting.

# Module Properties
- Sender needs to send the message to DocReceiver (Starter process) to contextPath /CommonRouter/ReceiveDoc
- Direct Subprocess call can be made to ProcessRouting subprocess.

| **Name**                                                         | **Value**                           | **Type**    |
|------------------------------------------------------------------|-------------------------------------|-------------|
| `/CommonRouter/Properties/RegisterDefault`                       | `false`                             | Boolean      |
| `/CommonRouter/Config/receiverContextPath`                       | `/CommonRouter/ReceiveDoc`          | String      |

# Message Routing Schema

This repository contains the XSD schema for defining message routing structures. The schema enables users to specify process aliases, header routing, document routing, and various key matching mechanisms. 

## Overview

The schema defines elements and complex types to handle message routing, document routing, and process aliases. Key constraints are placed to ensure uniqueness of aliases used for routing.

## Key Elements

### `MsgRoutings`
- Contains references to process aliases and header routing configurations.
- Ensures the uniqueness of `HeaderRouting` aliases via the `unique-headeralias` constraint.

### `ProcessAliases`
- Defines one or more process aliases with the `SendProcessAlias` element.
- Enforces unique `SendProcessAlias` entries with the `unique-sendprocessalias` constraint.

### `HeaderRouting`
- Contains routing keys, custom matching, and extraction XPath logic.
- Enforces the uniqueness of `DocRouting` aliases via the `unique-docalias` constraint.
- Allows custom extract XPath expressions and routing properties for further customization.

### `DocRouting`
- Specifies routing keys and custom matching logic for document-level routing.
- Enforces unique document routing aliases.

## Key Types

### `SendProcessAliasType`
Defines:
- **ProcessReference**: A required process reference string.
- **Destination** (optional): The routing destination.
- **DestinationOutputKeys** and **DestinationProperty** (optional, unbounded): Output keys and properties for routing.

### `matchingType`
Allows:
- **XPath** and **regex-based** criteria for custom routing key matching.

## Groups

### `RouteKeyGroup`
Includes common routing key elements to be shared across `DocKeyGroup` and other complex types.

### `DocKeyGroup`
Specifies:
- Root element and default namespace keys.
- Custom XPath-based matching logic.

### `RoutePropsGroup`
Contains routing properties such as document registration, destination, and dynamic process calls.

## Constraints

- **unique-headeralias**: Ensures unique aliases for `HeaderRouting`.
- **unique-sendprocessalias**: Ensures unique aliases for `SendProcessAlias`.
- **unique-docalias**: Ensures unique aliases for `DocRouting`.

## Getting Started

To use this XSD schema in your project:
1. Import the schema into your XML files using the namespace `urn:ceva:eai:bwce:cxr:msgrouting`.
2. Use the defined elements (`MsgRoutings`, `HeaderRouting`, `DocRouting`, etc.) to structure your message routing configurations.
3. Ensure that aliases used for routing are unique to avoid validation errors.

## Usage Example

Below is a simple example of how to use the `MsgRoutings` element:

```xml 

```

