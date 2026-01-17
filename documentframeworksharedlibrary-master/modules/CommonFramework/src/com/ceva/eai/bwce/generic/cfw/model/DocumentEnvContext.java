package com.ceva.eai.bwce.generic.cfw.model;

import java.util.Map;

import com.ceva.eai.bwce.generic.cfw.context.ActivityContextUtils;
import com.ceva.eai.bwce.generic.cfw.context.ModulePropertiesUtils;
import com.tibco.bw.runtime.ActivityContext;

public class DocumentEnvContext {
	/* env fields */
	private long compressionLimitBytes = 1000000;
	private long diskoverflowLimitBytes = 5000000;
	private int maxReferenceNameLength = 4096;
	private String diskBaselocation = "/local/";
	private String overflowlocation = "/local/tibco/data/";
	private String binaryCheckMethod = DocumentConstants.BINARY_CHECK_METHOD_LOOSE;
	private String base64CheckMethod = DocumentConstants.BASE64_CHECK_METHOD_BASIC;
	private String compressionCheckMethod = DocumentConstants.COMPRESSION_CHECK_METHOD_BASIC;
	private String encodingCheckMethod = DocumentConstants.ENCODING_CHECK_METHOD_BASIC;
	private long binaryCheckLooseMaxBytes = 100000;
	private long binaryCheckLooseMaxNonText = 10;
	private final String inheritedCategorySuppressMaskUnmutable = "Config|Replay|DocFault|HandleError";
	private String inheritedCategorySuppressMask = "Config|Replay|DocFault|HandleError";
	
	public static DocumentEnvContext copyContext(final DocumentEnvContext sourceContext) {
		DocumentEnvContext newContext = new DocumentEnvContext();
		newContext.compressionLimitBytes = sourceContext.compressionLimitBytes;
		newContext.diskoverflowLimitBytes = sourceContext.diskoverflowLimitBytes;
		newContext.maxReferenceNameLength = sourceContext.maxReferenceNameLength;
		newContext.diskBaselocation = sourceContext.diskBaselocation;
		newContext.overflowlocation = sourceContext.overflowlocation;
		newContext.binaryCheckMethod = sourceContext.binaryCheckMethod;
		newContext.base64CheckMethod = sourceContext.base64CheckMethod;
		newContext.compressionCheckMethod = sourceContext.compressionCheckMethod;
		newContext.encodingCheckMethod = sourceContext.encodingCheckMethod;
		newContext.binaryCheckLooseMaxBytes = sourceContext.binaryCheckLooseMaxBytes;
		newContext.binaryCheckLooseMaxNonText = sourceContext.binaryCheckLooseMaxNonText;
		newContext.inheritedCategorySuppressMask = sourceContext.inheritedCategorySuppressMask;
		return newContext;
	}
	
	public static DocumentEnvContext newInstance(final ActivityContext<?> ac) {
		return new DocumentEnvContext().withEnvBase64CheckMethod(ActivityContextUtils.retrieveEnvString(ac, DocumentConstants.TIBCO_GV_BASE64_CHECK_METHOD))
				.withEnvBinaryCheckLooseMaxBytes(ActivityContextUtils.retrieveEnvLong(ac, DocumentConstants.TIBCO_GV_BINARY_CHECK_LOOSE_MAXBYTES))
				.withEnvBinaryCheckLooseMaxNonText(ActivityContextUtils.retrieveEnvLong(ac, DocumentConstants.TIBCO_GV_BINARY_CHECK_LOOSE_MAXNONTEXT))
				.withEnvBinaryCheckMethod(ActivityContextUtils.retrieveEnvString(ac, DocumentConstants.TIBCO_GV_BINARY_CHECK_METHOD))
				.withEnvCompressionCheckMethod(ActivityContextUtils.retrieveEnvString(ac, DocumentConstants.TIBCO_GV_COMPRESSION_CHECK_METHOD))
				.withEnvCompressionLimitBytes(ActivityContextUtils.retrieveEnvLong(ac, DocumentConstants.TIBCO_GV_COMPRESSION_LIMIT)).withEnvEncodingCheckMethod(ActivityContextUtils.retrieveEnvString(ac, DocumentConstants.TIBCO_GV_ENCODING_CHECK_METHOD))
				.withEnvDiskBaselocation(ActivityContextUtils.retrieveEnvString(ac, DocumentConstants.TIBCO_GV_DISKBASE_PATH)).withEnvDiskoverflowLimitBytes(ActivityContextUtils.retrieveEnvLong(ac, DocumentConstants.TIBCO_GV_DISKOVERFLOW_LIMIT))
				.withEnvInheritedCategorySuppressMask(ActivityContextUtils.retrieveEnvString(ac, DocumentConstants.TIBCO_GV_INHERITED_CATEGORY_SUPPRESS_MASK))
				.withEnvMaxReferenceNameLength(ActivityContextUtils.retrieveEnvInt(ac, DocumentConstants.TIBCO_GV_MAX_REFERENCENAME_LENGTH)).withEnvOverflowlocation(ActivityContextUtils.retrieveEnvString(ac, DocumentConstants.TIBCO_GV_DISKOVERFLOW_PATH));
	}

	public static DocumentEnvContext newInstance(Map<?, ?> mp) {
		return new DocumentEnvContext().withEnvBase64CheckMethod(ModulePropertiesUtils.retrieveEnvString(mp, DocumentConstants.TIBCO_GV_BASE64_CHECK_METHOD))
				.withEnvBinaryCheckLooseMaxBytes(ModulePropertiesUtils.retrieveEnvLong(mp, DocumentConstants.TIBCO_GV_BINARY_CHECK_LOOSE_MAXBYTES))
				.withEnvBinaryCheckLooseMaxNonText(ModulePropertiesUtils.retrieveEnvLong(mp, DocumentConstants.TIBCO_GV_BINARY_CHECK_LOOSE_MAXNONTEXT))
				.withEnvBinaryCheckMethod(ModulePropertiesUtils.retrieveEnvString(mp, DocumentConstants.TIBCO_GV_BINARY_CHECK_METHOD))
				.withEnvCompressionCheckMethod(ModulePropertiesUtils.retrieveEnvString(mp, DocumentConstants.TIBCO_GV_COMPRESSION_CHECK_METHOD))
				.withEnvCompressionLimitBytes(ModulePropertiesUtils.retrieveEnvLong(mp, DocumentConstants.TIBCO_GV_COMPRESSION_LIMIT))
				.withEnvEncodingCheckMethod(ModulePropertiesUtils.retrieveEnvString(mp, DocumentConstants.TIBCO_GV_ENCODING_CHECK_METHOD)).withEnvDiskBaselocation(ModulePropertiesUtils.retrieveEnvString(mp, DocumentConstants.TIBCO_GV_DISKBASE_PATH))
				.withEnvDiskoverflowLimitBytes(ModulePropertiesUtils.retrieveEnvLong(mp, DocumentConstants.TIBCO_GV_DISKOVERFLOW_LIMIT))
				.withEnvInheritedCategorySuppressMask(ModulePropertiesUtils.retrieveEnvString(mp, DocumentConstants.TIBCO_GV_INHERITED_CATEGORY_SUPPRESS_MASK))
				.withEnvMaxReferenceNameLength(ModulePropertiesUtils.retrieveEnvInt(mp, DocumentConstants.TIBCO_GV_MAX_REFERENCENAME_LENGTH))
				.withEnvOverflowlocation(ModulePropertiesUtils.retrieveEnvString(mp, DocumentConstants.TIBCO_GV_DISKOVERFLOW_PATH));
	}


	public DocumentEnvContext withEnvCompressionLimitBytes(long limit) {
		if (limit > 0) {
			this.compressionLimitBytes = limit;
		}
		return this;
	}

	public DocumentEnvContext withEnvDiskoverflowLimitBytes(long limit) {
		if (limit > 0) {
			this.diskoverflowLimitBytes = limit;
		}
		return this;
	}

	public DocumentEnvContext withEnvMaxReferenceNameLength(int maxLength) {
		if (maxLength > 0) {
			this.maxReferenceNameLength = maxLength;
		}
		return this;
	}

	public DocumentEnvContext withEnvDiskBaselocation(String location) {
		if (!DocumentPropertyUtils.isEmpty(location)) {
			this.diskBaselocation = location;
		}
		return this;
	}

	public DocumentEnvContext withEnvOverflowlocation(String location) {
		if (!DocumentPropertyUtils.isEmpty(location)) {
			this.overflowlocation = location;
		}
		return this;
	}

	public DocumentEnvContext withEnvCompressionCheckMethod(String method) {
		if (!DocumentPropertyUtils.isEmpty(method)) {
			this.compressionCheckMethod = method;
		}
		return this;
	}

	public DocumentEnvContext withEnvEncodingCheckMethod(String method) {
		if (!DocumentPropertyUtils.isEmpty(method)) {
			this.encodingCheckMethod = method;
		}
		return this;
	}

	public DocumentEnvContext withEnvBinaryCheckMethod(String method) {
		if (!DocumentPropertyUtils.isEmpty(method)) {
			this.binaryCheckMethod = method;
		}
		return this;
	}

	public DocumentEnvContext withEnvBase64CheckMethod(String method) {
		if (!DocumentPropertyUtils.isEmpty(method)) {
			this.base64CheckMethod = method;
		}
		return this;
	}

	public DocumentEnvContext withEnvBinaryCheckLooseMaxBytes(long maxBytes) {
		if (maxBytes > 0) {
			this.binaryCheckLooseMaxBytes = maxBytes;
		}
		return this;
	}

	public DocumentEnvContext withEnvBinaryCheckLooseMaxNonText(long maxBytes) {
		if (maxBytes > 0) {
			this.binaryCheckLooseMaxNonText = maxBytes;
		}
		return this;
	}

	public DocumentEnvContext withEnvInheritedCategorySuppressMask(String mask) {
		if (!DocumentPropertyUtils.isEmpty(mask)) {
			this.inheritedCategorySuppressMask = mask;
		}
		return this;
	}
	
	public long getCompressionLimitBytes() {
		return compressionLimitBytes;
	}

	public long getDiskoverflowLimitBytes() {
		return diskoverflowLimitBytes;
	}

	public int getMaxReferenceNameLength() {
		return maxReferenceNameLength;
	}

	public String getDiskBaselocation() {
		return diskBaselocation;
	}

	public String getOverflowlocation() {
		return overflowlocation;
	}

	public String getBinaryCheckMethod() {
		return binaryCheckMethod;
	}

	public String getBase64CheckMethod() {
		return base64CheckMethod;
	}

	public String getCompressionCheckMethod() {
		return compressionCheckMethod;
	}

	public String getEncodingCheckMethod() {
		return encodingCheckMethod;
	}

	public long getBinaryCheckLooseMaxBytes() {
		return binaryCheckLooseMaxBytes;
	}

	public long getBinaryCheckLooseMaxNonText() {
		return binaryCheckLooseMaxNonText;
	}

	public String getInheritedCategorySuppressMask() {
		return inheritedCategorySuppressMask;
	}
	
	public String getInheritedCategorySuppressMaskUnmutable() {
		return inheritedCategorySuppressMaskUnmutable;
	}
	
}
