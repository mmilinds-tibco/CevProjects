# Validation

## Usage Instructions

Validation utility is used to validate the doc properties created.

## Validation Process

Processes are located in : CommonCore/Mediation/Utilities/Validation/

### LoadDocPropsValidationConfiguration

This process is used to load the config of Validation properties
The configuration loader will automatically invoke this process so no direct interaction is required from the developer other then providing the correct transcode xml files. The default init loader configuration will load xml files located in "/bwconfig/validation/*.xml" from all bundles present. A sample configuration can be found here:

[ValidationHeader.xml](./Sample/ValidationCFWDocMeta.xml)

### ValidateDocumentProperties

This process is used to validate the properties. It can directly work on document properties via documentid reference or isolated DocumentAttributes or NameValuePairs can be given as input
Currently this process is used as part of the SubmitDocument process in order to validate visibility and tracking information. Invalid document can be warned via logging or enforced via exception. The behaviour can be toggled via module property CommonFramework/DocAPI/ValidationFail. The submit rule alias is defined in property  CommonFramework/DocAPI/Validation/ValidationAlias

### Input

- **Type**: Complex type
- **Choice Elements**:
  - `DocumentID`: Type `string`, An Choice element. Specifies the DocumentID for configuration.
  - `DocumentAttributes`: Type `doc:DocumentAttributes`, An Choice element. Specifies the DocumentAttributes for configuration.
  - `NameValuePairs`: Type `tns:NameValuePairs`, An Choice element. Specifies the NameValuePairs for configuration.
- **Child Elements**:
  - `Alias`: Type `string`, An mandatory element. Specifies the SystemAlias of validation configuration.

### Output

### `ValidationResult`
Represents the result of validation execution.

- **Child Elements**
  - `isValid` *(boolean, required)* – Indicates whether validation passed.
  - `Errors` *(0..1)* – Collection of validation errors.
    - `Error` Represents a single validation error.
      - **Content**
        - Error message *(string)*
      - **Attributes**
        - `group` *(string, optional)*
        - `category` *(string, optional)*
        - `field` *(string, required)*


## ValidationConfig Schema Documentation

**Target Namespace**: `urn:ceva:eai:bwce:cfw:doc:validation:rules`  
**Element Form Default**: `qualified`

---

## Root Element

### `ValidationConfig`
Defines the configuration of validation rules and groups.

- **Attributes**
  - `alias` *(string, required)* – An alias name for this configuration.

- **Child Elements**
  - `Rules` *(0..1)* – Collection of field validation rules.
  - `Groups` *(0..1)* – Collection of grouped validation rules.

---

## Elements

### `Rules`
Defines a collection of validation fields.

- **Child Elements**
  - `Field` *(1..∞)* – Defines a field and its associated validation rules.

---

### `Field`
Represents a single field subject to validation.

- **Attributes**
  - `category` *(string, optional)* – Category of the field.
  - `name` *(string, required)* – Name of the field.

- **Child Elements**
  - `Rule` *(1..∞)* – Validation rules applied to this field.

---

### `Rule`
Represents a validation rule applied to a field.

- **Attributes**
  - `type` *(required)* – Type of validation. Possible values:
    - `required`, `email`, `minLength`, `maxLength`, `range`,  
      `regex`, `oneOf`, `numeric`, `alphanumeric`, `alpha`,  
      `internetutcdatetime`, `internetdatetime`, `url`,  
      `mimeType`, `charset`, `expression`, `bizzrule`
  - `message` *(string, optional)* – Custom validation error message.

- **Child Elements**
  - `arg` *(0..∞)* – Arguments for the rule. (Todo specify table of arguments per function)

---

### `Groups`
Container for multiple validation groups.

- **Child Elements**
  - `Group` *(1..∞)* – Group definition.

---

### `Group`
Represents a named group of rules and conditions.

- **Attributes**
  - `name` *(string, required)* – Name of the group.

- **Child Elements**
  - `Conditions` *(0..1)* – Conditional logic for the group.
  - `Rules` *(0..1)* – Rules associated with the group.

---

### `Conditions`
Container for conditional statements.

- **Attributes**
  - `operator` *(optional)* – Logical operator. Possible values:
    - `AND`, `OR`

- **Child Elements**
  - `Condition` *(0..∞)* – Individual conditions.

---

### `Condition`
Represents a conditional check.

- **Attributes**
  - `type` *(required)* – Condition type. Possible values:
    - `fieldEquals`, `fieldPresent`, `fieldAbsent`,  
      `fieldContains`, `fieldMatches`, `fieldIsOneOf`,  
      `fieldInRange`
  - `category` *(string, optional)*
  - `field` *(string, optional)*

- **Child Elements**
  - `arg` *(0..∞)* – Arguments for the condition. (Todo specify table of arguments per function)

---

### `argType` (Complex Type)
Represents an argument passed to a rule or condition.

- **Attributes**
  - `category` *(string, optional)*
  - `name` *(string, required)*
  - `value` *(string, required)*

---

### `ValidationResult`
Represents the result of validation execution.

- **Child Elements**
  - `isValid` *(boolean, required)* – Indicates whether validation passed.
  - `Errors` *(0..1)* – Collection of validation errors.

---

### `Errors`
Container for multiple validation errors.

- **Child Elements**
  - `Error` *(1..∞)* – Individual error entry.

---

### `Error`
Represents a single validation error.

- **Attributes**
  - `group` *(string, optional)*
  - `category` *(string, optional)*
  - `field` *(string, required)*

- **Content**
  - Error message *(string)*

---

## Schema diagram

```mermaid
erDiagram
    ValidationConfig {
        string alias
    }
    ValidationConfig ||--o| Rules : contains
    ValidationConfig ||--o| Groups : contains

    Rules ||--|{ Field : contains
    Field {
        string category
        string name
    }
    Field ||--|{ Rule : contains

    Rule {
        enum type
        string message
    }
    Rule ||--o{ argType : has

    Groups ||--|{ Group : contains
    Group {
        string name
    }
    Group ||--o| Conditions : contains
    Group ||--o| Rules : contains

    Conditions {
        enum operator
    }
    Conditions ||--|{ Condition : contains

    Condition {
        enum type
        string category
        string field
    }
    Condition ||--o{ argType : has

    argType {
        string category
        string name
        string value
    }

    ValidationResult ||--|| isValid : contains
    ValidationResult ||--o| Errors : contains
    Errors ||--|{ Error : contains
    Error {
        string group
        string category
        string field
        string message
    }
