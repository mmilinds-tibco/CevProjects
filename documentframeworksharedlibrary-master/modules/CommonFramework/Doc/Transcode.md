# Transcode

## Usage Instructions

Transcode utility is used transform external to internal document properties and viceversa.

## Transcode Processes

Processes are located in : CommonCore/Mediation/Utilities/Transcode/

### LoadDocPropsTranscodeConfiguration

This process is used to load the config of transcode properties. The configuration loader will automatically invoke this process so no direct interaction is required from the developer other then providing the correct transcode xml files. The default init loader configuration will load xml files located in "/bwconfig/transcode/*.xml" from all bundles present. A sample configuration can be found here:

Sample [TranscodeHeader.xml](./Sample/Transcode.xml)

### TranscodeDocumentProperties

This process is used transform external to internal properties and viceversa. It can directly work on document properties via documentid reference or isolated DocumentAttributes or NameValuePairs can be given as input. The output is always the transcoded DocumentAttributes. If document id was provided the underlying document would already be updated with the transcoded properties. The direction input argument determines whether all attributes (including original) are returned (EXTERNAL_TO_INTERNAL_ALL and INTERNAL_TO_EXTERNAL_ALL ) or just the transcoded ones (INTERNAL_TO_EXTERNAL and EXTERNAL_TO_INTERNAL). Besides property name changes it can also perform operations in both forward (TO_EXTERNAL) and reverse (TO_INTERNAL) direction, this included mandatory checks, defaulting, validation and transformation via various engines.

### TranscodeDocumentProperties Process Input Definition


#### Input

- **Type**: Complex type
- **Choice Elements**:
  - `DocumentID`: Type `string`, An Choice element. Specifies the DocumentID for configuration.
  - `DocumentAttributes`: Type `doc:DocumentAttributes`, An Choice element. Specifies the DocumentAttributes for configuration.
  - `NameValuePairs`: Type `tns:NameValuePairs`, An Choice element. Specifies the NameValuePairs for configuration.
- **Child Elements**:
  - `SystemAlias`: Type `string`, An optional element. Specifies the SystemAlias of transcode configuration.
  - `Direction`: Type `string`, An optional element. Specifies the Direction for configuration. Values allowed : "EXTERNAL_TO_INTERNAL", "INTERNAL_TO_EXTERNAL", "EXTERNAL_TO_INTERNAL_ALL", "INTERNAL_TO_EXTERNAL_ALL". The "ALL" suffix will result all original input values also to be returned.

#### Output

- **Type**: Complex type
- **Choice Elements**:
  - `DocumentID`: Type `string`, An Choice element. Specifies the DocumentID for configuration.
  - `DocumentAttributes`: Type `doc:DocumentAttributes`, An Choice element. Specifies the DocumentAttributes for configuration.

## TranscoderConfig XSD Documentation

  **Namespace:** `urn:ceva:eai:bwce:cfw:doc:transcode:rules`
  **Element form default:** `qualified`
  **Attribute form default:** `unqualified`

  ---

### Root Element

  #### `<TranscoderConfig>`

  - **Description:** Root element of the schema. Represents the configuration for a transcoder system.
  - **Attributes:**
    - `systemAlias` (string, required) — Identifier or alias of the system.
  - **Child Elements:**
    1. **`defaultInternalCategory`** (string) — Default internal category for mapping rules.
    2. **`defaultExternalCategory`** (string) — Default external category for mapping rules.
    3. **`rules`** — Container for one or more `rule` elements.
       - **Child Elements:**
         - **`rule`** (type `RuleType`, minOccurs=0, maxOccurs=unbounded)
           Defines a mapping between internal and external categories with optional forward and reverse transformations.

  ---

  ### Complex Types

  #### `RuleType`
  - **Attributes:**
    - `internal` (string, required)
    - `external` (string, required)
  - **Child Elements:**
    1. `forward` (optional, type `DirectionRuleType`) : This defines operations (mandatory checks, validation, transformation or defaulting) that are done on forward direction (internal to external)
    2. `reverse` (optional, type `DirectionRuleType`) : This defines operations (mandatory check, validation, transformation or defaulting) that are done on reverse direction (external to internal)

  ---

  #### `DirectionRuleType`

  - **Attributes:**
    - `required` (boolean, optional)
  - **Child Elements:**
    1. `defaultValue` (optional)
       - Attributes: `engine` (optional), `isExpression` (optional)
       - Content: string
    2. `transformation` (optional)
       - Attributes: `engine` (optional)
       - Content: string
    3. `validation` (optional)
       - Attributes: `engine` (optional), `errorMessage` (optional)
       - Content: string

Engine can be one of:

- jexcl (scripting engine: see [Apache Jexl](https://commons.apache.org/proper/commons-jexl/reference/syntax.html "JExl Syntax"))
- mregexp (regexp for matching)
- sregexp (regexp for substitution)
- jxpath (java xpath 1.0 implementation)

  ---

  ### Schema Hierarchy

  ```mermaid
  flowchart TD
  TC[TranscoderConfig]
  TC --> defaultInt[defaultInternalCategory]
  TC --> defaultExt[defaultExternalCategory]
  TC --> rules[rules]
  rules --> rule1[rule: RuleType]

  rule1 --> forward[forward: DirectionRuleType]
  rule1 --> reverse[reverse: DirectionRuleType]

  forward --> f_def["defaultValue (engine?, isExpression?)"]
  forward --> f_trans["transformation (engine?)"]
  forward --> f_val["validation (engine?, errorMessage?)"]

  reverse --> r_def["defaultValue (engine?, isExpression?)"]
  reverse --> r_trans["transformation (engine?)"]
  reverse --> r_val["validation (engine?, errorMessage?)"]

  rule1 -.-> r_internal["internal (attribute, required)"]
  rule1 -.-> r_external["external (attribute, required)"]
  TC -.-> sysAlias["systemAlias (attribute, required)"]
  ```
