package com.ceva.eai.bwce.generic.cfw.model;

import java.util.regex.Pattern;

public interface DocumentConstants {
	public static final String CONFIG = "Config";
	public static final String CATEGORY = "Doc";
	public static final String DOCUMENT_ID = "DocumentID";
	public static final String DOCUMENT_SIZE_BYTES = "DocumentSizeBytes";
	public static final String DOCUMENT_SOURCE_ID = "DocumentSourceID";
	public static final String DOCUMENT_IS_BASE64 = "DocumentIsBase64";
	public static final String DOCUMENT_IS_BASE64_STORED = "DocumentIsBase64Stored";
	public static final String DOCUMENT_IS_COMPRESSED = "DocumentIsCompressed";
	public static final String DOCUMENT_COMPRESSION_TYPE = "DocumentCompressionType";
	public static final String DOCUMENT_IS_BINARY = "DocumentIsBinary";
	public static final String DOCUMENT_IS_REFERENCE = "DocumentIsReference";
	public static final String DOCUMENT_REFERENCE_IS_URL = "DocumentReferenceIsURL";
	public static final String DOCUMENT_CATEGORY = "DocumentCategory";
	public static final String DOCUMENT_NAME = "DocumentName";
	public static final String DOCUMENT_TYPE = "DocumentType";
	public static final String DOCUMENT_TYPE_GROUP = "DocumentTypeGroup";
	public static final String DOCUMENT_ENCODING = "DocumentEncoding";
	public static final String DOCUMENT_STORE_REFERENCE = "DocumentStoreReference";
	public static final String DOCUMENT_STORE_ID = "DocumentStoreID";
	public static final String DOCUMENT_MIME_TYPE = "DocumentMimeType";
	public static final String DOCUMENT_CORRELATION_ID = "DocumentCorrelationID";
	public static final String DOCUMENT_PRIORITY = "DocumentPriority";
	public static final String COMPRESSION_TYPE_NONE = "NONE";
	public static final String COMPRESSION_TYPE_ZIP = "ZIP";
	public static final String COMPRESSION_TYPE_GZIP = "GZIP";
	public static final String BINARY_CHECK_METHOD_LOOSE = "LOOSE";
	public static final String BINARY_CHECK_METHOD_STRICT = "STRICT";
	public static final String BINARY_CHECK_METHOD_MIME = "MIME";
	public static final String BINARY_CHECK_METHOD_SKIP = "SKIP";
	public static final String BASE64_CHECK_METHOD_BASIC = "BASIC";
	public static final String BASE64_CHECK_METHOD_DECODE = "DECODE";
	public static final String BASE64_CHECK_METHOD_DECODECRC = "DECODECRC";
	public static final String BASE64_CHECK_METHOD_REGEXP = "REGEXP";
	public static final String BASE64_CHECK_METHOD_SKIP = "SKIP";
	public static final String COMPRESSION_CHECK_METHOD_SKIP = "SKIP";
	public static final String COMPRESSION_CHECK_METHOD_BASIC = "BASIC";
	public static final String ENCODING_CHECK_METHOD_SKIP = "SKIP";
	public static final String ENCODING_CHECK_METHOD_BASIC = "BASIC";

	public static final String REGISTERED = "IsRegistered";

	public static final String SPECIAL_FILENAME_CHARS = "/\\?%*:|\"<> #&{}?$!'@";
	public static final String SPECIAL_FILENAME_REPLACE_CHARS = "--------------------";

	public static final String BINARY_MIME_TYPE = "application/octet-stream";
	public static final String XML_MIME_TYPE = "application/xml";
	public static final String JSON_MIME_TYPE = "application/json";
	public static final String PLAIN_MIME_TYPE = "text/plain";

	public static final String PROP_STRING_TYPE = "string";
	public static final String PROP_BOOLEAN_TYPE = "boolean";
	public static final String PROP_LONG_TYPE = "long";
	public static final String PROP_INT_TYPE = "integer";
	public static final String PROP_DOUBLE_TYPE = "double";
	public static final String PROP_BYTE_TYPE = "byte";
	public static final String PROP_SHORT_TYPE = "short";
	public static final String PROP_FLOAT_TYPE = "float";
	public static final String PROP_CATEGORY_SEP = "--";
	public static final String PROP_TYPE_SEP = "@@";
	public static final String PROP_VALUE_SEP = "==";

	public static final String TIBCO_GV_DISKBASE_PATH = "/CommonCore/Docs/diskBasePath";
	public static final String TIBCO_GV_DISKOVERFLOW_PATH = "/CommonCore/Docs/diskoverflowPath";
	public static final String TIBCO_GV_COMPRESSION_LIMIT = "/CommonCore/Docs/compressionLimitBytes";
	public static final String TIBCO_GV_DISKOVERFLOW_LIMIT = "/CommonCore/Docs/diskOverflowLimitBytes";
	public static final String TIBCO_GV_BASE64_CHECK_METHOD = "/CommonCore/Docs/base64CheckMethod";

	public static final String TIBCO_GV_ENCODING_CHECK_METHOD = "/CommonCore/Docs/encodingCheckMethod";
	public static final String TIBCO_GV_COMPRESSION_CHECK_METHOD = "/CommonCore/Docs/compressionCheckMethod";

	public static final String TIBCO_GV_BINARY_CHECK_METHOD = "/CommonCore/Docs/binaryCheckMethod";
	public static final String TIBCO_GV_BINARY_CHECK_LOOSE_MAXBYTES = "/CommonCore/Docs/binaryCheckLooseMaxBytes";
	public static final String TIBCO_GV_BINARY_CHECK_LOOSE_MAXNONTEXT = "/CommonCore/Docs/binaryCheckLooseMaxNonText";
	public static final String TIBCO_GV_INHERITED_CATEGORY_SUPPRESS_MASK = "/CommonCore/Docs/inheritedCategorySuppressMask";
	public static final String TIBCO_GV_MAX_REFERENCENAME_LENGTH = "/CommonCore/Docs/maxReferenceNameLength";

	public static final String DOC_DATA_LAYOUT_INTERNAL = "internal";
	public static final String DOC_DATA_LAYOUT_INTERNAL_BASE64 = "internal_base64";
	public static final String DOC_DATA_LAYOUT_INTERNAL_DEREFERENCE = "internal_dereference";
	public static final String DOC_DATA_LAYOUT_INTERNAL_DEREFERENCE_BASE64 = "internal_dereference_base64";
	public static final String DOC_DATA_LAYOUT_EXTERNAL = "external";
	public static final String DOC_DATA_LAYOUT_EXTERNAL_BASE64 = "external_base64";
	public static final String DOC_DATA_LAYOUT_EXTERNAL_COMPRESSED_GZIP = "external_gzip";
	public static final String DOC_DATA_LAYOUT_EXTERNAL_COMPRESSED_ZIP = "external_zip";

	public static final String BASE64_REGEX = "^([A-Za-z0-9+/]{4})*([A-Za-z0-9+/]{4}|[A-Za-z0-9+/]{3}=|[A-Za-z0-9+/]{2}==)";
	public static final Pattern BASE64_PATTERN = Pattern.compile(BASE64_REGEX);

	public enum DocumentOverrideProperty {
		OVERRIDE_DISKBASE_PATH("DiskBasePath"), 
		OVERRIDE_DISKOVERFLOW_PATH("DiskoverflowPath"),
		OVERRIDE_COMPRESSION_LIMIT("CompressionLimitBytes"), 
		OVERRIDE_DISKOVERFLOW_LIMIT("DiskOverflowLimitBytes"),
		OVERRIDE_BASE64_CHECK_METHOD("Base64CheckMethod"), 
		OVERRIDE_BINARY_CHECK_METHOD("BinaryCheckMethod"),
		OVERRIDE_BINARY_CHECK_LOOSE_MAXBYTES("BinaryCheckLooseMaxBytes"),
		OVERRIDE_BINARY_CHECK_LOOSE_MAXNONTEXT("BinaryCheckLooseMaxNonText"),
		OVERRIDE_INHERITED_CATEGORY_SUPPRESS_MASK("InheritedCategorySuppressMask"),
		OVERRIDE_COMPRESSION_CHECK_METHOD("CompressionCheckMethod"),
		OVERRIDE_ENCODING_CHECK_METHOD("EncodingCheckMethod"), 
		OVERRIDE_INCLUDE_BOM("IncludeBOM"),
		OVERRIDE_DOCUMENT_IS_BASE64("OverrideDocumentIsBase64"),
		OVERRIDE_DOCUMENT_IS_COMPRESSED("OverrideDocumentIsCompressed"),
		OVERRIDE_DOCUMENT_COMPRESSION_TYPE("OverrideDocumentCompressionType"),
		OVERRIDE_DOCUMENT_IS_BINARY("OverrideDocumentIsBinary"),
		OVERRIDE_DOCUMENT_IS_REFERENCE("OverrideDocumentIsReference"),
		OVERRIDE_DOCUMENT_MIME_TYPE("OverrideDocumentMimeType");

		private final String name;
		private final String lowercaseName;

		DocumentOverrideProperty(String name) {
			this.name = name;
			this.lowercaseName = name.toLowerCase();
		}

		public String getLowercaseName() {
			return lowercaseName;
		}

		public String getPascalcaseName() {
			String[] words = name.split("\\s");
			StringBuilder sb = new StringBuilder();
			for (String word : words) {
				sb.append(word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase());
			}
			return sb.toString();
		}

		public String getName() {
			return name;
		}

		// Method to find the enum by its name, case-insensitively
		public static DocumentOverrideProperty fromString(String name) {
			if (name == null) {
				return null;
			}
			name = name.trim();
			for (DocumentOverrideProperty prop : DocumentOverrideProperty.values()) {
				if (prop.lowercaseName.equals(name.toLowerCase())) {
					return prop;
				}
			}
			return null; 
		}
	}
}
