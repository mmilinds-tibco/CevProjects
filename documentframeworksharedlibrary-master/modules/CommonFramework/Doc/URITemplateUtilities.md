# URI Template Utilities

## Description

The framework provides two utilities to parse and render URI string against a template and produce properties or use as template arguments.
See below for URI Template Parser and URI Template Render


## URI Template Parser

### General Description

This utility process parses a given **URI** against a defined **URI Template** and extracts properties as key-value pairs.  
The extracted properties are returned as a structured list of **DocumentAttributes**, which can be used downstream for routing, metadata enrichment, or audit logging.

The process is useful for scenarios where URIs follow a well-defined pattern (template) and specific values (e.g., `partner`, `app`, `year`, `docid`) must be dynamically extracted.

---

### Usage Instructions

1. **Provide Input Parameters**:
   - A **URI** string (e.g., from S3, file system, or message payload).
   - A **URITemplate** string defining the expected structure of the URI with placeholders.
   - An optional **OutputCategory** string for grouping extracted attributes.

2. **Process Execution**:
   - The utility matches the **URI** against the **URITemplate**.
   - Each template placeholder (e.g., `{partner}`) is mapped to its corresponding value from the URI.
   - Results are returned as a collection of `<Attribute>` elements under `<DocumentAttributes>`.

3. **Consume the Output**:
   - The output attributes can be mapped to downstream services, logs, or business rules.

---

### Input Definition

| Element        | Type   | Required | Description                                                                 |
|----------------|--------|----------|-----------------------------------------------------------------------------|
| `URI`          | string | Yes      | The actual URI to be parsed (e.g., `s3://dev-moveit-eai-flux-priv/...`).    |
| `URITemplate`  | string | Yes      | Template defining the expected URI structure with placeholders.              |
| `OutputCategory` | string | No     | Optional category value to be assigned to extracted attributes (default: `Doc`). |

---

### Output Definition

| Element               | Type     | Multiplicity | Description                                                         |
|-----------------------|----------|---------------|---------------------------------------------------------------------|
| `DocumentAttributes`  | complex  | 0..1          | Container for extracted key-value attributes.                       |
| `Attribute`           | element  | 0..n          | Name-value pair extracted from URI and mapped to placeholders.      |

Each `Attribute` element has the following structure:

| Attribute Property | Type   | Description                                   |
|--------------------|--------|-----------------------------------------------|
| `name`             | string | The placeholder name (e.g., `partner`, `year`). |
| `category`         | string | Category of the attribute (default: `Doc`).   |
| `type`             | string | Data type of the extracted value (always `string`). |
| **Value**          | string | Actual value extracted from the URI.          |

---

### Example

**Input**  
- **URI**: `s3://dev-moveit-eai-flux-priv/type=b2b/way=out/itf=emb/flow=raw/partner=SEAT/app=SEAT_SLI/year=2025/month=09/day=18/7833ffb3-24ee-414d-8cd9-12f602cc3631/BVD.INQR4X.GASALS01797.TXT`
- **URITemplate**:  `s3://{bucketname}/type={type}/way={way}/itf={itf}/flow={flow}/partner={partner}/app={app}/year={year}/month={month}/day={day}/{docid}/{docname}`

**Output**  
| Name        | Category | Type   | Value                                        |
|-------------|----------|--------|----------------------------------------------|
| App         | Doc      | string | SEAT_SLI                                     |
| Bucketname  | Doc      | string | dev-moveit-eai-flux-priv                     |
| Day         | Doc      | string | 18                                           |
| Docid       | Doc      | string | 7833ffb3-24ee-414d-8cd9-12f602cc3631         |
| Docname     | Doc      | string | BVD.INQR4X.GASALS01797.TXT                   |
| Flow        | Doc      | string | raw                                          |
| Itf         | Doc      | string | emb                                          |
| Month       | Doc      | string | 09                                           |
| Partner     | Doc      | string | SEAT                                         |
| Type        | Doc      | string | b2b                                          |
| Way         | Doc      | string | out                                          |
| Year        | Doc      | string | 2025                                         |

---

## Render URI Template

### General Description
This utility process generates a **URI** by populating a **URI Template** with values provided in a list of **DocumentAttributes**.  
It is essentially the reverse operation of the `ParseURI` utility: instead of extracting attributes from a URI, it constructs a URI from attribute values according to a predefined template.

This utility is useful when you need to dynamically create URIs for S3 paths, file locations, or message routing based on metadata.

---

### Usage Instructions

1. **Provide Input Parameters**:
   - A **URITemplate** string defining the URI structure with placeholders (e.g., `{partner}`, `{year}`, `{docid}`).
   - Optional **DocumentAttributes** containing key-value pairs to populate the template placeholders.

2. **Process Execution**:
   - The utility iterates through the `DocumentAttributes`.
   - Each attribute value is substituted into the corresponding placeholder in the **URITemplate**.
   - A fully rendered URI string is returned in the output.

3. **Consume the Output**:
   - The generated URI can be used for file storage, messaging, or downstream routing.

---

### Input Definition

| Element               | Type     | Required | Description                                                                 |
|-----------------------|----------|----------|-----------------------------------------------------------------------------|
| `URITemplate`         | string   | Yes      | Template defining the URI structure with placeholders (e.g., `{bucketname}`). |
| `DocumentAttributes`  | complex  | No       | Optional key-value pairs to populate the template. Each attribute should have `name`, `category`, and `value`. |

---

### Output Definition

| Element | Type   | Multiplicity | Description                       |
|---------|--------|--------------|-----------------------------------|
| `URI`   | string | 1            | Fully rendered URI string with all placeholders replaced by attribute values. |

---

### Example

**Input**  
- **URITemplate**:`s3://{bucketname}/type={type}/way={way}/itf={itf}/flow={flow}/partner={partner}/app={app}/year={year}/month={month}/day={day}/{docid}/{docname}`
- **DocumentAttributes**:

| Name        | Category | Type   | Value                                        |
|-------------|----------|--------|----------------------------------------------|
| App         | Doc      | string | SEAT_SLI                                     |
| Bucketname  | Doc      | string | dev-moveit-eai-flux-priv                     |
| Day         | Doc      | string | 18                                           |
| Docid       | Doc      | string | 7833ffb3-24ee-414d-8cd9-12f602cc3631         |
| Docname     | Doc      | string | BVD.INQR4X.GASALS01797.TXT                   |
| Flow        | Doc      | string | raw                                          |
| Itf         | Doc      | string | emb                                          |
| Month       | Doc      | string | 09                                           |
| Partner     | Doc      | string | SEAT                                         |
| Type        | Doc      | string | b2b                                          |
| Way         | Doc      | string | out                                          |
| Year        | Doc      | string | 2025                                         |

**Output**  

- **URI : `s3://dev-moveit-eai-flux-priv/type=b2b/way=out/itf=emb/flow=raw/partner=SEAT/app=SEAT_SLI/year=2025/month=09/day=18/7833ffb3-24ee-414d-8cd9-12f602cc3631/BVD.INQR4X.GASALS01797.TXT`
---
