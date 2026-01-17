package com.ceva.eai.bwce.generic.cfw.model;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.CharConversionException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Serializable;
import java.io.StringReader;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import java.util.Scanner;

import org.apache.commons.codec.binary.Base64InputStream;
import org.apache.commons.codec.binary.Base64OutputStream;
import org.apache.commons.io.input.BOMInputStream;
import org.apache.commons.io.ByteOrderMark;
import org.apache.commons.io.IOUtils;
import org.apache.commons.io.output.NullOutputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.model.DocumentConstants.DocumentOverrideProperty;
import com.ceva.eai.bwce.generic.cfw.utils.encoding.FileEncoding;
import com.ceva.eai.bwce.generic.cfw.utils.encoding.SmartEncodingInputStream;
import com.ceva.eai.bwce.generic.cfw.utils.io.GzipCompressingInputStream;
import com.ceva.eai.bwce.generic.cfw.utils.io.ZipCompressingInputStream;

public class Document implements Serializable {

	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	private static final long serialVersionUID = 5141140172123851212L;
	private final SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
	private final Pattern datePattern = Pattern.compile("^\\d{8}$");
	private byte[] documentBytes = new byte[0];
	private String documentReference = "";
	private String documentID = "";
	private int documentPriority = 4;
	private boolean registered = false;
	private String documentSourceID = "";
	private String documentCorrelationID = "";
	private String documentCategory = "";
	private String documentName = "";
	private boolean documentNameGenerated = false;
	private String documentType = "";
	private String documentTypeGroup = "";
	private String documentEncoding = "";
	private String documentStoreReference = "";
	private String documentStoreID = "";
	private boolean encodingNonDefault;
	private long documentSizeBytes = -1;
	private String documentMimeType = "";
	private String compressionType = "";
	private boolean base64;
	private boolean compressed = false;
	private boolean reference = false;
	private boolean referenceIsUrl = false;
	private boolean base64In = false;
	private boolean binary = false;
    private boolean includeBOM = false;
	private DocumentProperties properties = new DocumentProperties();
	private DocumentEnvContext envContext;

	/* GETTERS AND SETTERS START */
	public String getDocumentID() {
		return documentID;
	}

	public String getDocumentSourceID() {
		return documentSourceID;
	}

	public String getDocumentName() {
		return documentName;
	}

	public String getDocumentType() {
		return documentType;
	}
    
	public String getDocumentTypeGroup() {
		return documentTypeGroup;
	}
	
	public String getDocumentEncoding() {
		return documentEncoding;
	}

	public String getDocumentCorrelationID() {
		return documentCorrelationID;
	}

	public String getDocumentCategory() {
		return documentCategory;
	}

	public boolean isCompressed() {
		return compressed;
	}

	public String getDocumentMimeType() {
		return documentMimeType;
	}

	public int getDocumentPriority() {
		return documentPriority;
	}

	public String getDocumentStoreID() {
		return documentStoreID;
	}

	public String getDocumentStoreReference() {
		return documentStoreReference;
	}
	
	private boolean isEncodingNonDefault() {
		return encodingNonDefault;
	}

	public boolean isBase64() {
		return base64;
	}

	public boolean isBinary() {
		return binary;
	}

	public boolean isReference() {
		return reference;
	}

	public boolean isReferenceIsUrl() {
		return referenceIsUrl;
	}

	public String getCompressionType() {
		return compressionType;
	}

	public boolean isRegistered() {
		return registered;
	}

	public boolean isDocumentNameGenerated() {
		return documentNameGenerated;
	}

	public long getDocumentSizeBytes() {
		return documentSizeBytes;
	}

	public DocumentProperties getProperties() {
		return properties;
	}

	public Document withDocumentEnvContext(DocumentEnvContext context) {
		this.envContext = DocumentEnvContext.copyContext(context);
		return this;
	}

	private void setDocumentNameGenerated(boolean isGenerated) {
		this.documentNameGenerated = isGenerated;
	}

	private void setDocumentID(String documentID) {
		this.documentID = documentID;
		properties.addProperty(DocumentConstants.DOCUMENT_ID, DocumentConstants.PROP_STRING_TYPE, documentID);
	}

	private void setDocumentSourceID(String documentSourceID) {
		this.documentSourceID = documentSourceID;
		properties.addProperty(DocumentConstants.DOCUMENT_SOURCE_ID, DocumentConstants.PROP_STRING_TYPE, documentSourceID);
	}

	private void setDocumentCorrelationID(String documentCorrelationID) {
		this.documentCorrelationID = documentCorrelationID;
		properties.addProperty(DocumentConstants.DOCUMENT_CORRELATION_ID, DocumentConstants.PROP_STRING_TYPE, documentCorrelationID);
	}

	private void setDocumentCategory(String documentCategory) {
		this.documentCategory = documentCategory;
		properties.addProperty(DocumentConstants.DOCUMENT_CATEGORY, DocumentConstants.PROP_STRING_TYPE, documentCategory);
	}

	private void setDocumentName(String documentName) {
		this.documentName = documentName;
		properties.addProperty(DocumentConstants.DOCUMENT_NAME, DocumentConstants.PROP_STRING_TYPE, documentName);
	}

	private void setDocumentType(String documentType) {
		this.documentType = documentType;
		properties.addProperty(DocumentConstants.DOCUMENT_TYPE, DocumentConstants.PROP_STRING_TYPE, documentType);
	}

	public void setDocumentTypeGroup(String documentTypeGroup) {
		this.documentTypeGroup = documentTypeGroup;
		properties.addProperty(DocumentConstants.DOCUMENT_TYPE_GROUP, DocumentConstants.PROP_STRING_TYPE, documentTypeGroup);
	}
	
	private void setDocumentEncoding(String documentEncoding) {
		this.documentEncoding = documentEncoding;
		properties.addProperty(DocumentConstants.DOCUMENT_ENCODING, DocumentConstants.PROP_STRING_TYPE, documentEncoding);
	}

	private void setDocumentSizeBytes(long documentSizeBytes) {
		this.documentSizeBytes = documentSizeBytes;
		properties.addProperty(DocumentConstants.DOCUMENT_SIZE_BYTES, DocumentConstants.PROP_LONG_TYPE, Long.toString(documentSizeBytes));
	}

	private void setDocumentMimeType(String documentMimeType) {
		this.documentMimeType = documentMimeType;
		properties.addProperty(DocumentConstants.DOCUMENT_MIME_TYPE, DocumentConstants.PROP_STRING_TYPE, documentMimeType);
	}

	public void setDocumentStoreReference(String documentStoreReference) {
		this.documentStoreReference = documentStoreReference;
		properties.addProperty(DocumentConstants.DOCUMENT_STORE_REFERENCE, DocumentConstants.PROP_STRING_TYPE, documentStoreReference);
	}

	public void setDocumentStoreID(String documentStoreID) {
		this.documentStoreID = documentStoreID;
		properties.addProperty(DocumentConstants.DOCUMENT_STORE_ID, DocumentConstants.PROP_STRING_TYPE, documentStoreID);
	}

	private void setDocumentPriority(int documentPriority) {
		this.documentPriority = documentPriority;
		properties.addProperty(DocumentConstants.DOCUMENT_PRIORITY, DocumentConstants.PROP_INT_TYPE, Integer.toString(documentPriority));
	}

	private void setCompressionType(String compressionType) {
		this.compressionType = compressionType;
		properties.addProperty(DocumentConstants.DOCUMENT_COMPRESSION_TYPE, DocumentConstants.PROP_STRING_TYPE, compressionType);
	}

	private void setCompressed(boolean compressed) {
		this.compressed = compressed;
		properties.addProperty(DocumentConstants.DOCUMENT_IS_COMPRESSED, DocumentConstants.PROP_BOOLEAN_TYPE, Boolean.toString(compressed));

	}

	private void setReference(boolean reference) {
		this.reference = reference;
		properties.addProperty(DocumentConstants.DOCUMENT_IS_REFERENCE, DocumentConstants.PROP_BOOLEAN_TYPE, Boolean.toString(reference));
	}

	private void setReferenceIsUrl(boolean reference_is_url) {
		this.referenceIsUrl = reference_is_url;
		properties.addProperty(DocumentConstants.DOCUMENT_REFERENCE_IS_URL, DocumentConstants.PROP_BOOLEAN_TYPE, Boolean.toString(reference_is_url));

	}

	private void setBase64In(boolean base64) {
		this.base64In = base64;
		properties.addProperty(DocumentConstants.DOCUMENT_IS_BASE64, DocumentConstants.PROP_BOOLEAN_TYPE, Boolean.toString(base64));
	}

	private void setRegistered(boolean registered) {
		this.registered = registered;
		properties.addProperty(DocumentConstants.REGISTERED, DocumentConstants.PROP_BOOLEAN_TYPE, Boolean.toString(registered));

	}

	private void setBinary(boolean binary) {
		this.binary = binary;
		properties.addProperty(DocumentConstants.DOCUMENT_IS_BINARY, DocumentConstants.PROP_BOOLEAN_TYPE, Boolean.toString(binary));
	}

	/* UTILITY METHODS */

	/* PROPERTIES */
	private void updateDocMetaProperties() {
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_NAME)) {
			setDocumentName(properties.retrieveString(DocumentConstants.DOCUMENT_NAME, getDocumentName()));
			setDocumentNameGenerated(false);
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_CATEGORY)) {
			setDocumentCategory(properties.retrieveString(DocumentConstants.DOCUMENT_CATEGORY, getDocumentCategory()));
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_TYPE)) {
			setDocumentType(properties.retrieveString(DocumentConstants.DOCUMENT_TYPE, getDocumentType()));
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_TYPE_GROUP)) {
			setDocumentTypeGroup(properties.retrieveString(DocumentConstants.DOCUMENT_TYPE_GROUP, getDocumentTypeGroup()));
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_ENCODING)) {
			setDocumentEncoding(properties.retrieveString(DocumentConstants.DOCUMENT_ENCODING, getDocumentEncoding()));
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_MIME_TYPE)) {
			setDocumentMimeType(properties.retrieveString(DocumentConstants.DOCUMENT_MIME_TYPE, getDocumentMimeType()));
		}
		if (retrieveProperties().containsProperty(DocumentConstants.REGISTERED)) {
			setRegistered(properties.retrieveBool(DocumentConstants.REGISTERED, isRegistered()));
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_PRIORITY)) {
			setDocumentPriority(properties.retrieveInt(DocumentConstants.DOCUMENT_PRIORITY, getDocumentPriority()));
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_STORE_ID)) {
			setDocumentStoreID(properties.retrieveString(DocumentConstants.DOCUMENT_STORE_ID, getDocumentStoreID()));
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_STORE_REFERENCE)) {
			setDocumentStoreReference(properties.retrieveString(DocumentConstants.DOCUMENT_STORE_REFERENCE, getDocumentStoreReference()));
		}		
	}

	private void updateDocIDProperties() {
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_ID)) {
			setDocumentID(properties.retrieveString(DocumentConstants.DOCUMENT_ID, getDocumentID()));
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_SOURCE_ID)) {
			setDocumentSourceID(properties.retrieveString(DocumentConstants.DOCUMENT_SOURCE_ID, getDocumentSourceID()));
		}
		String corID = !DocumentPropertyUtils.isEmpty(getDocumentSourceID()) ? this.getDocumentSourceID() : getDocumentID();
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_CORRELATION_ID)) {
			setDocumentCorrelationID(properties.retrieveString(DocumentConstants.DOCUMENT_CORRELATION_ID, corID));
		} else {
			setDocumentCorrelationID(corID);
		}
	}

	private void removeDocMetaProperties(DocumentPropertySet<DocumentProperty> properties) {
		properties.removeProperty(DocumentConstants.DOCUMENT_ID);
		properties.removeProperty(DocumentConstants.DOCUMENT_SOURCE_ID);
		properties.removeProperty(DocumentConstants.DOCUMENT_NAME);
		properties.removeProperty(DocumentConstants.DOCUMENT_TYPE);
		properties.removeProperty(DocumentConstants.DOCUMENT_ENCODING);
		properties.removeProperty(DocumentConstants.DOCUMENT_MIME_TYPE);
		properties.removeProperty(DocumentConstants.REGISTERED);
		properties.removeProperty(DocumentConstants.DOCUMENT_STORE_ID);
		properties.removeProperty(DocumentConstants.DOCUMENT_STORE_REFERENCE);
	}

	private void removeDocContentProperties(DocumentPropertySet<DocumentProperty> properties) {
		properties.removeProperty(DocumentConstants.DOCUMENT_IS_BASE64_STORED);
		properties.removeProperty(DocumentConstants.DOCUMENT_IS_BASE64);
		properties.removeProperty(DocumentConstants.DOCUMENT_IS_COMPRESSED);
		properties.removeProperty(DocumentConstants.DOCUMENT_COMPRESSION_TYPE);
		properties.removeProperty(DocumentConstants.DOCUMENT_IS_BINARY);
		properties.removeProperty(DocumentConstants.DOCUMENT_IS_REFERENCE);
		properties.removeProperty(DocumentConstants.DOCUMENT_REFERENCE_IS_URL);
		properties.removeProperty(DocumentConstants.DOCUMENT_SIZE_BYTES);
	}

	private void removeDocContentProperties(Set<DocumentProperty> properties) {
		properties.remove(DocumentProperty.create().setName(DocumentConstants.DOCUMENT_IS_BASE64_STORED));
		properties.remove(DocumentProperty.create().setName(DocumentConstants.DOCUMENT_IS_BASE64));
		properties.remove(DocumentProperty.create().setName(DocumentConstants.DOCUMENT_IS_COMPRESSED));
		properties.remove(DocumentProperty.create().setName(DocumentConstants.DOCUMENT_COMPRESSION_TYPE));
		properties.remove(DocumentProperty.create().setName(DocumentConstants.DOCUMENT_IS_BINARY));
		properties.remove(DocumentProperty.create().setName(DocumentConstants.DOCUMENT_IS_REFERENCE));
		properties.remove(DocumentProperty.create().setName(DocumentConstants.DOCUMENT_REFERENCE_IS_URL));
		properties.remove(DocumentProperty.create().setName(DocumentConstants.DOCUMENT_SIZE_BYTES));
	}

	protected final void addPropertiesSet(final Set<DocumentProperty> dprops, boolean filterContentProps) {
		if (dprops != null && !dprops.isEmpty()) {
			if (filterContentProps) {
				removeDocContentProperties(dprops);
			}
			checkDocContentOverrideProperties(dprops);
			retrieveProperties().addAll(dprops);
			updateDocIDProperties();
			updateDocMetaProperties();
		}
	}

	protected final void checkDocContentOverrideProperties(final Set<DocumentProperty> dprops) {
		if (dprops == null || dprops.isEmpty()) {
			return;
		}

		boolean finalizeRequired = false;
		// Use an iterator to safely modify the set during iteration
		Iterator<DocumentProperty> docPropItt = dprops.iterator();
		while (docPropItt.hasNext()) {
			DocumentProperty dprop = docPropItt.next();

			if (dprop == null || dprop.getCategory() == null || dprop.getValue() == null) {
				continue; // Skip null entries
			}
			if (DocumentConstants.CONFIG.equalsIgnoreCase(dprop.getCategory())) {
				logger.debug("Config property:{}={}", dprop.getName(), dprop.getValue());
	            DocumentOverrideProperty propType = DocumentOverrideProperty.fromString(dprop.getName());
	            if (propType == null) {
	                logger.debug("Unknown config override property name: '{}'", dprop.getName());
	                continue; 
	            }	            
				switch (propType) {
				case OVERRIDE_DOCUMENT_IS_BASE64:
					this.setBase64In(Boolean.parseBoolean(dprop.getValue()));
					logger.debug("Override isBase64: {} " , dprop.getValue());
					docPropItt.remove();
					finalizeRequired = true;
					break;

				case OVERRIDE_DOCUMENT_IS_COMPRESSED:
					this.setCompressed(Boolean.parseBoolean(dprop.getValue()));
					logger.debug("Override IsCompressed: {} ", dprop.getValue());
					docPropItt.remove();
					finalizeRequired = true;
					break;

				case OVERRIDE_DOCUMENT_COMPRESSION_TYPE:
					this.setCompressionType(dprop.getValue());
					logger.debug("Override CompressionType: {}", dprop.getValue());					
					docPropItt.remove();
					finalizeRequired = true;
					break;

				case OVERRIDE_DOCUMENT_IS_BINARY:
					this.setBinary(Boolean.parseBoolean(dprop.getValue()));
		            if (this.isBinary()) {
		                this.setDocumentMimeType(DocumentConstants.BINARY_MIME_TYPE);
		            }
					logger.debug("Override isBinary: {}, mimeType: {} ", dprop.getValue(), this.getDocumentMimeType());
					docPropItt.remove();
					finalizeRequired = true;
					break;					
				case OVERRIDE_DOCUMENT_MIME_TYPE:
					String _mimeType = dprop.getValue();
					this.setDocumentMimeType(_mimeType);
					boolean _binary = !FileEncoding.SINGLE_INSTANCE.mimeTypeIsText(_mimeType);
					this.setBinary(_binary);
		            logger.debug("Override mimeType: {}, isBinary: {}",_mimeType, _binary);
					docPropItt.remove();
					finalizeRequired = true;
					break;                    
				case OVERRIDE_DOCUMENT_IS_REFERENCE:
					this.setReference(Boolean.parseBoolean(dprop.getValue()));
					logger.debug("Override isReference: {}", dprop.getValue());
					docPropItt.remove();
					finalizeRequired = true;
					break;					
				case OVERRIDE_INCLUDE_BOM:
					this.includeBOM = Boolean.parseBoolean(dprop.getValue());
					logger.debug("Override includeBom: {}", dprop.getValue());
					docPropItt.remove();
					break;					
				default:
					break;
				}
			}
		}
		if (finalizeRequired) {
			try {
				initializeFinalize();
			} catch (Exception e) {
				logger.warn("Warning on applying finalize on Override Config properties {}", e.getMessage());
			}
		}
	}

	protected final void addPropertiesString(final String addprops, boolean filterContentProps) {
		if (addprops != null && addprops.length() > 0) {
			DocumentPropertySet<DocumentProperty> dprops = DocumentPropertyUtils.parsePropertyString(addprops);
			this.addPropertiesSet(dprops, filterContentProps);
		}
	}

	protected final void addPropertiesStringArray(final String[] addprops, boolean filterContentProps) {
		if (addprops != null && addprops.length > 0) {
			DocumentPropertySet<DocumentProperty> dprops = DocumentPropertyUtils.parsePropertyArray(addprops);
			this.addPropertiesSet(dprops, filterContentProps);
		}
	}

	protected final DocumentPropertySet<DocumentProperty> retrieveProperties() {
		return properties.asDocumentPropertySet();
	}

	/* CONTENT METHODS */
	private boolean doBase64DecodeCheck(byte[] data, boolean crcCheck) throws IOException {
		ByteArrayInputStream bais = new ByteArrayInputStream(data);
		return doBase64DecodeCheck(bais, crcCheck);
	}

	private boolean doBase64DecodeCheck(InputStream instream, boolean crcCheck) throws IOException {
		boolean b64;
		try {
			InputStream fis = new Base64InputStream(instream, crcCheck);

			try (OutputStream os = NullOutputStream.NULL_OUTPUT_STREAM) {
				IOUtils.copyLarge(fis, os);
			}
			b64 = true;
		} catch (CharConversionException cce) {
			b64 = false;
		}
		return b64;
	}

	private boolean doBase64RegexpCheck(InputStream instream, boolean close) throws IOException {
		boolean b64 = false;
		Scanner s = new Scanner(instream);
		try {
			b64 = s.hasNext(DocumentConstants.BASE64_PATTERN);
		} finally {
			if (close) {
				IOUtils.closeQuietly(s);
				IOUtils.closeQuietly(instream);
			}
		}
		return b64;
	}

	private boolean doBase64RegexpCheck(byte[] data) throws IOException {
		return DocumentConstants.BASE64_PATTERN.matcher(new String(data)).matches();
	}

	private void checkStreamDocumentBase64(InputStream instream, boolean close) throws Exception {
		BufferedInputStream bis = new BufferedInputStream(instream);
		try {
			if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_IS_BASE64)) {
				setBase64In(properties.retrieveBool(DocumentConstants.DOCUMENT_IS_BASE64, false));
			} else {
				boolean b64;
				switch (envContext.getBase64CheckMethod().toUpperCase()) {
				case DocumentConstants.BASE64_CHECK_METHOD_SKIP:
					logger.debug(String.format("Stream base64 check:%s", DocumentConstants.BASE64_CHECK_METHOD_SKIP));
					b64 = false;
					break;
				case DocumentConstants.BASE64_CHECK_METHOD_DECODE:
					logger.debug(String.format("Stream base64 check:%s", DocumentConstants.BASE64_CHECK_METHOD_DECODE));
					b64 = doBase64DecodeCheck(instream, false);
					break;
				case DocumentConstants.BASE64_CHECK_METHOD_DECODECRC:
					logger.debug(String.format("Stream base64 check:%s", DocumentConstants.BASE64_CHECK_METHOD_DECODECRC));
					b64 = doBase64DecodeCheck(instream, true);
					break;
				case DocumentConstants.BASE64_CHECK_METHOD_REGEXP:
					logger.debug(String.format("Stream base64 check:%s", DocumentConstants.BASE64_CHECK_METHOD_REGEXP));
					b64 = doBase64RegexpCheck(instream, close);
					break;
				case DocumentConstants.BASE64_CHECK_METHOD_BASIC:
				default:
					logger.debug(String.format("Stream base64 check:%s", DocumentConstants.BASE64_CHECK_METHOD_BASIC));
					b64 = com.ceva.eai.bwce.generic.cfw.utils.encoding.Base64.isBase64(bis);
					break;
				}
				setBase64In(b64);
				logger.debug("Initial Stream is base64:" + b64);
			}
		} finally {
			if (close) {
				IOUtils.closeQuietly(bis);
			}
		}
	}

	private void checkStreamDocumentCompressed(InputStream instream, boolean isBase64, boolean close) throws Exception {
		BufferedInputStream bis;
		if (isBase64) {
			bis = new BufferedInputStream(new Base64InputStream(instream));
		} else {
			bis = new BufferedInputStream(instream);
		}
		try {
			if (!retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_IS_COMPRESSED)) {
				switch (envContext.getCompressionCheckMethod().toUpperCase()) {
				case DocumentConstants.COMPRESSION_CHECK_METHOD_BASIC:
					setCompressionType(checkCompressionType(bis, close));
					setCompressed(!DocumentConstants.COMPRESSION_TYPE_NONE.equals(getCompressionType()));
					logger.debug(String.format("Stream checked for compression, result:%s", getCompressionType()));
					break;
				case DocumentConstants.COMPRESSION_CHECK_METHOD_SKIP:
				default:
					setCompressionType(DocumentConstants.COMPRESSION_TYPE_NONE);
					setCompressed(false);
					logger.debug(String.format("Stream *not* checked for compression, default:%s", getCompressionType()));
					break;
				}
			} else {
				setCompressionType(properties.retrieveString(DocumentConstants.DOCUMENT_COMPRESSION_TYPE, DocumentConstants.COMPRESSION_TYPE_NONE));
				setCompressed(properties.retrieveBool(DocumentConstants.DOCUMENT_IS_COMPRESSED, !DocumentConstants.COMPRESSION_TYPE_NONE.equals(getCompressionType())));
			}
		} finally {
			if (close) {
				IOUtils.closeQuietly(bis);
			}
		}
	}

	private boolean streamIsBinary(InputStream instream) throws IOException {
		boolean isBinary;
		String checkMethod = envContext.getBinaryCheckMethod();
		if (checkMethod == null || checkMethod.isEmpty()) {
			checkMethod = DocumentConstants.BINARY_CHECK_METHOD_LOOSE;
		}
		logger.debug("streamIsBinary using method:" + checkMethod);
		switch (checkMethod.toUpperCase()) {
		case DocumentConstants.BINARY_CHECK_METHOD_LOOSE:
			isBinary = !FileEncoding.SINGLE_INSTANCE.contentIsTextLoose(instream, true, envContext.getBinaryCheckLooseMaxNonText(), envContext.getBinaryCheckLooseMaxBytes());
			logger.debug(String.format("check loose method:%s, maxNonText:%d, maxBytes:%d, result: isBinary:%s", checkMethod, envContext.getBinaryCheckLooseMaxNonText(), envContext.getBinaryCheckLooseMaxBytes(), isBinary));
			break;
		case DocumentConstants.BINARY_CHECK_METHOD_MIME:
            String mimeType = FileEncoding.SINGLE_INSTANCE.detectMimeType(getDocumentName(),instream, getDocumentMimeType());
            this.setDocumentMimeType(mimeType);
            isBinary = !FileEncoding.SINGLE_INSTANCE.mimeTypeIsText(mimeType);
            logger.debug(String.format("check mime method:%s, result: mimeType:%s, isBinary:%s", checkMethod, mimeType, isBinary));
            break;
		case DocumentConstants.BINARY_CHECK_METHOD_STRICT:
		default:
			isBinary = !FileEncoding.SINGLE_INSTANCE.contentIsText(instream, true);
			logger.debug(String.format("check strict method:%s, result: isBinary:%s", checkMethod, isBinary));
			break;
		}
		return isBinary;
	}

	private void checkStreamDocumentBinary(InputStream instream, boolean isBase64, boolean close) throws Exception {
		try {
			boolean skipBinaryCheck = DocumentConstants.BINARY_CHECK_METHOD_SKIP.equalsIgnoreCase(envContext.getBinaryCheckMethod());
			if (!skipBinaryCheck && !retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_IS_BINARY)) {
				BufferedInputStream bis;
				if (isBase64) {
					bis = new BufferedInputStream(new Base64InputStream(instream));
				} else {
					bis = new BufferedInputStream(instream);
				}
				try {
					if (isCompressed() && DocumentConstants.COMPRESSION_TYPE_GZIP.equalsIgnoreCase(getCompressionType())) {
						InputStream gzis = new GZIPInputStream(bis);
						try {
							setBinary(streamIsBinary(gzis));
						} finally {
							if (close) {
								IOUtils.closeQuietly(gzis);
							}
						}
					} else if (isCompressed() && DocumentConstants.COMPRESSION_TYPE_ZIP.equalsIgnoreCase(getCompressionType())) {
						ZipInputStream zip = new ZipInputStream(bis);
						try {
							boolean found = false;
							ZipEntry entry;
							while ((entry = zip.getNextEntry()) != null) {
								if (!entry.isDirectory()) {
									found = true;
									setBinary(streamIsBinary(zip));
									if (entry.getSize() > 0) {
										setDocumentSizeBytes(entry.getSize());
									}
									break;
								}
							}
							if (!found) {
								setBinary(false);
							}
						} finally {
							if (close) {
								IOUtils.closeQuietly(zip);
							}
						}
					} else {
						setBinary(streamIsBinary(bis));
					}
				} finally {
					if (close) {
						IOUtils.closeQuietly(bis);
					}
				}
				logger.debug(String.format("Stream checked for binary, result:%s", isBinary()));
			} else {
				setBinary(properties.retrieveBool(DocumentConstants.DOCUMENT_IS_BINARY, false));
				logger.debug(String.format("Stream *not* checked for binary, default:%s", isBinary()));
			}
			if (DocumentPropertyUtils.isEmpty(getDocumentMimeType())) {
                if (isBinary()) {
                    setDocumentMimeType(DocumentConstants.BINARY_MIME_TYPE);
                } else {
                    setDocumentMimeType(DocumentConstants.XML_MIME_TYPE);
                }
			}
		} finally {
			if (close) {
				IOUtils.closeQuietly(instream);
			}
		}
	}

	private void checkStreamDocumentEncoding(InputStream instream, String defaultEncoding, boolean isBase64, boolean close) throws Exception {
		Charset defaultEnc = (DocumentPropertyUtils.isEmpty(defaultEncoding)) ? Charset.defaultCharset() : Charset.forName(defaultEncoding);
		try {
			InputStream bis;
			if (isBase64) {
				bis = new BufferedInputStream(new Base64InputStream(instream));
			} else {
				bis = new BufferedInputStream(instream);
			}
			if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_ENCODING)) {
				setDocumentEncoding(properties.retrieveString(DocumentConstants.DOCUMENT_ENCODING, defaultEnc.name()));
			} else {
				try {
					switch (envContext.getEncodingCheckMethod().toUpperCase()) {
					case DocumentConstants.ENCODING_CHECK_METHOD_BASIC:
						if (isCompressed() && DocumentConstants.COMPRESSION_TYPE_GZIP.equals(getCompressionType())) {
							InputStream gzis = new GZIPInputStream(bis);
							try {
								SmartEncodingInputStream smartIS = new SmartEncodingInputStream(gzis, (int) envContext.getBinaryCheckLooseMaxBytes(), defaultEnc);
								try {
									setDocumentEncoding(smartIS.getEncoding().name());
								} finally {
									if (close) {
										IOUtils.closeQuietly(smartIS);
									}
								}
							} finally {
								if (close) {
									IOUtils.closeQuietly(gzis);
								}
							}
						} else if (isCompressed() && DocumentConstants.COMPRESSION_TYPE_ZIP.equalsIgnoreCase(getCompressionType())) {
							ZipInputStream zip = new ZipInputStream(bis);
							try {
								boolean found = false;
								ZipEntry entry;
								while ((entry = zip.getNextEntry()) != null) {
									if (!entry.isDirectory()) {
										found = true;
										SmartEncodingInputStream smartIS = new SmartEncodingInputStream(zip, (int) envContext.getBinaryCheckLooseMaxBytes(), defaultEnc);
										try {
											setDocumentEncoding(smartIS.getEncoding().name());
										} finally {
											if (close) {
												IOUtils.closeQuietly(smartIS);
											}
										}
										break;
									}
								}
								if (!found) {
									setDocumentEncoding(defaultEncoding);
								}
							} finally {
								if (close) {
									IOUtils.closeQuietly(zip);
								}
							}
						} else {
							SmartEncodingInputStream smartIS = new SmartEncodingInputStream(bis, (int) envContext.getBinaryCheckLooseMaxBytes(), defaultEnc);
							try {
								setDocumentEncoding(smartIS.getEncoding().name());
							} finally {
								if (close) {
									IOUtils.closeQuietly(smartIS);
								}
							}
						}
						logger.debug(String.format("Stream checked for encoding, result:%s", getDocumentEncoding()));
						break;
					case DocumentConstants.ENCODING_CHECK_METHOD_SKIP:
					default:
						setDocumentEncoding(defaultEnc.name());
						logger.debug(String.format("Stream *not* checked for encoding, default:%s", getDocumentEncoding()));
						break;
					}
				} finally {
					if (close) {
						IOUtils.closeQuietly(bis);
					}
				}
				logger.debug(String.format("Stream encoding check, result:%s", getDocumentEncoding()));
			}
		} finally {
			if (close) {
				IOUtils.closeQuietly(instream);
			}
		}
	}

	private void closeURLConnection(URLConnection connection) {
		try {
			Method m = connection.getClass().getMethod("disconnect");
			m.invoke(connection);
		} catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException | SecurityException e) {
			// doesn't matter
		}
	}

	private long retrieveURLSize(final URL uri) {
		String contentLengthStr;
		URLConnection ucon;
		try {
			ucon = uri.openConnection();
			ucon.connect();
			try {
				contentLengthStr = ucon.getHeaderField("content-length");
				if (contentLengthStr == null || contentLengthStr.length() == 0) {
					contentLengthStr = Integer.toString(ucon.getContentLength());
				}
				if (!DocumentPropertyUtils.isEmpty(ucon.getContentType())) {
					setDocumentMimeType(ucon.getContentType());
				}
			} finally {
				closeURLConnection(ucon);
			}
		} catch (final IOException e1) {
			logger.debug("Got error getting url size:" + e1.getMessage(), e1);
			contentLengthStr = "-1";
		}
		return Long.parseLong(contentLengthStr);
	}

	private String removeSpecialFilenameChars(String str) {
		return replaceAllChars(str, DocumentConstants.SPECIAL_FILENAME_CHARS, DocumentConstants.SPECIAL_FILENAME_REPLACE_CHARS);
	}

	private String replaceAllChars(String str, String searchChars, String replaceChars) {
		if (DocumentPropertyUtils.isEmpty(str) || DocumentPropertyUtils.isEmpty(searchChars)) {
			return str;
		}
		if (replaceChars == null) {
			replaceChars = "";
		}
		boolean modified = false;
		int replaceCharsLength = replaceChars.length();
		int strLength = str.length();
		StringBuilder buf = new StringBuilder(strLength);
		for (int i = 0; i < strLength; i++) {
			char ch = str.charAt(i);
			int index = searchChars.indexOf(ch);
			if (index >= 0) {
				modified = true;
				if (index < replaceCharsLength) {
					buf.append(replaceChars.charAt(index));
				} else if (replaceChars.length() >= 1) {
					buf.append(replaceChars.charAt(0));
				}
			} else {
				buf.append(ch);
			}
		}
		if (modified) {
			return buf.toString();
		}
		return str;
	}

	private byte[] inputStreamToBytes(InputStream is, boolean isBase64) throws Exception {

		byte[] bytes = new byte[0];
		try {
			BufferedInputStream bis;
			if (isBase64) {
				bis = new BufferedInputStream(new Base64InputStream(is));
			} else {
				bis = new BufferedInputStream(is);
			}
			try {
				bytes = IOUtils.toByteArray(bis);
			} finally {
				IOUtils.closeQuietly(bis);
			}
		} finally {
			IOUtils.closeQuietly(is);
		}
		return bytes;
	}

	private void byteArrayToFile(byte[] dbytes, String filename, boolean isBase64) throws Exception {
		ByteArrayInputStream bais = new ByteArrayInputStream(dbytes);
		try {
			BufferedInputStream bis;
			if (isBase64) {
				bis = new BufferedInputStream(new Base64InputStream(bais));
			} else {
				bis = new BufferedInputStream(bais);
			}

			try {
				FileOutputStream fos = new FileOutputStream(filename);
				try {
					IOUtils.copyLarge(bis, fos);
				} finally {
					IOUtils.closeQuietly(fos);
				}
			} finally {
				IOUtils.closeQuietly(bis);
			}
		} finally {
			IOUtils.closeQuietly(bais);
		}
	}

	protected final void initialize() throws Exception {
		initializeOverride();
		if (retrieveProperties().containsProperty(DocumentConstants.REGISTERED)) {
			setRegistered(properties.retrieveBool(DocumentConstants.REGISTERED, false));
		} else {
			setRegistered(false);
		}
		String guid = UUID.randomUUID().toString();
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_ID)) {
			setDocumentID(properties.retrieveString(DocumentConstants.DOCUMENT_ID, guid));
		} else {
			setDocumentID(guid);
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_SOURCE_ID)) {
			if (DocumentPropertyUtils.isEmpty(getDocumentSourceID())) {
				setDocumentSourceID(properties.retrieveString(DocumentConstants.DOCUMENT_SOURCE_ID, ""));
			} else {
				setDocumentSourceID(getDocumentSourceID());
			}
		} else {
			if (!DocumentPropertyUtils.isEmpty(getDocumentSourceID())) {
				setDocumentSourceID(getDocumentSourceID());
			}
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_IS_BASE64)) {
			setBase64In(properties.retrieveBool(DocumentConstants.DOCUMENT_IS_BASE64, false));
		}
		String corID = (!DocumentPropertyUtils.isEmpty(getDocumentSourceID()) ? getDocumentSourceID() : getDocumentID());
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_CORRELATION_ID)) {
			setDocumentCorrelationID(properties.retrieveString(DocumentConstants.DOCUMENT_CORRELATION_ID, corID));
		} else {
			setDocumentCorrelationID(corID);
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_PRIORITY)) {
			setDocumentPriority(properties.retrieveInt(DocumentConstants.DOCUMENT_PRIORITY, 4));
		} else {
			setDocumentPriority(4);
		}
	}

	private void initializeOverride() {
		if (retrieveProperties().containsProperty(DocumentOverrideProperty.OVERRIDE_DISKBASE_PATH.getName())) {
			envContext.withEnvDiskBaselocation(properties.retrieveString(DocumentOverrideProperty.OVERRIDE_DISKBASE_PATH.getName(), envContext.getDiskBaselocation()));
			logger.debug("Overriden disk basepath to " + envContext.getDiskBaselocation());
			retrieveProperties().removeProperty(DocumentOverrideProperty.OVERRIDE_DISKBASE_PATH.getName());
		}
		if (retrieveProperties().containsProperty(DocumentOverrideProperty.OVERRIDE_DISKOVERFLOW_PATH.getName())) {
			envContext.withEnvOverflowlocation(properties.retrieveString(DocumentOverrideProperty.OVERRIDE_DISKOVERFLOW_PATH.getName(), envContext.getOverflowlocation()));
			logger.debug("Overriden disk overflowpath to " + envContext.getOverflowlocation());
			retrieveProperties().removeProperty(DocumentOverrideProperty.OVERRIDE_DISKOVERFLOW_PATH.getName());
		}
		if (retrieveProperties().containsProperty(DocumentOverrideProperty.OVERRIDE_COMPRESSION_LIMIT.getName())) {
			envContext.withEnvCompressionLimitBytes(properties.retrieveLong(DocumentOverrideProperty.OVERRIDE_COMPRESSION_LIMIT.getName(), envContext.getCompressionLimitBytes()));
			logger.debug("Overriden compression limit to " + envContext.getCompressionLimitBytes());
			retrieveProperties().removeProperty(DocumentOverrideProperty.OVERRIDE_COMPRESSION_LIMIT.getName());
		}
		if (retrieveProperties().containsProperty(DocumentOverrideProperty.OVERRIDE_DISKOVERFLOW_LIMIT.getName())) {
			envContext.withEnvDiskoverflowLimitBytes(properties.retrieveLong(DocumentOverrideProperty.OVERRIDE_DISKOVERFLOW_LIMIT.getName(), envContext.getDiskoverflowLimitBytes()));
			logger.debug("Overriden diskoverflow limit to " + envContext.getDiskoverflowLimitBytes());
			retrieveProperties().removeProperty(DocumentOverrideProperty.OVERRIDE_COMPRESSION_LIMIT.getName());
		}
		if (retrieveProperties().containsProperty(DocumentOverrideProperty.OVERRIDE_BASE64_CHECK_METHOD.getName())) {
			envContext.withEnvBase64CheckMethod(properties.retrieveString(DocumentOverrideProperty.OVERRIDE_BASE64_CHECK_METHOD.getName(), envContext.getBase64CheckMethod()));
			logger.debug("Overriden base64 check method to " + envContext.getBase64CheckMethod());
			retrieveProperties().removeProperty(DocumentOverrideProperty.OVERRIDE_BASE64_CHECK_METHOD.getName());
		}
		if (retrieveProperties().containsProperty(DocumentOverrideProperty.OVERRIDE_BINARY_CHECK_METHOD.getName())) {
			envContext.withEnvBinaryCheckMethod(properties.retrieveString(DocumentOverrideProperty.OVERRIDE_BINARY_CHECK_METHOD.getName(), envContext.getBinaryCheckMethod()));
			logger.debug("Overriden binary check method to " + envContext.getBinaryCheckMethod());
			retrieveProperties().removeProperty(DocumentOverrideProperty.OVERRIDE_BINARY_CHECK_METHOD.getName());
		}
		if (retrieveProperties().containsProperty(DocumentOverrideProperty.OVERRIDE_COMPRESSION_CHECK_METHOD.getName())) {
			envContext.withEnvCompressionCheckMethod(properties.retrieveString(DocumentOverrideProperty.OVERRIDE_COMPRESSION_CHECK_METHOD.getName(), envContext.getCompressionCheckMethod()));
			logger.debug("Overriden compression check method to " + envContext.getCompressionCheckMethod());
			retrieveProperties().removeProperty("", DocumentOverrideProperty.OVERRIDE_COMPRESSION_CHECK_METHOD.getName());
		}
		if (retrieveProperties().containsProperty(DocumentOverrideProperty.OVERRIDE_ENCODING_CHECK_METHOD.getName())) {
			envContext.withEnvEncodingCheckMethod(properties.retrieveString(DocumentOverrideProperty.OVERRIDE_ENCODING_CHECK_METHOD.getName(), envContext.getEncodingCheckMethod()));
			logger.debug("Overriden encoding check method to " + envContext.getEncodingCheckMethod());
			retrieveProperties().removeProperty("", DocumentOverrideProperty.OVERRIDE_ENCODING_CHECK_METHOD.getName());
		}
		if (retrieveProperties().containsProperty(DocumentOverrideProperty.OVERRIDE_BINARY_CHECK_LOOSE_MAXBYTES.getName())) {
			envContext.withEnvBinaryCheckLooseMaxBytes(properties.retrieveLong(DocumentOverrideProperty.OVERRIDE_BINARY_CHECK_LOOSE_MAXBYTES.getName(), envContext.getBinaryCheckLooseMaxBytes()));
			logger.debug("Overriden binary check loose maxbytes to " + envContext.getBinaryCheckLooseMaxBytes());
			retrieveProperties().removeProperty(DocumentOverrideProperty.OVERRIDE_BINARY_CHECK_LOOSE_MAXBYTES.getName());
		}
		if (retrieveProperties().containsProperty(DocumentOverrideProperty.OVERRIDE_BINARY_CHECK_LOOSE_MAXNONTEXT.getName())) {
			envContext.withEnvBinaryCheckLooseMaxNonText(properties.retrieveLong(DocumentOverrideProperty.OVERRIDE_BINARY_CHECK_LOOSE_MAXNONTEXT.getName(), envContext.getBinaryCheckLooseMaxNonText()));
			logger.debug("Overriden binary check loose max-non-text to " + envContext.getBinaryCheckLooseMaxNonText());
			retrieveProperties().removeProperty(DocumentOverrideProperty.OVERRIDE_BINARY_CHECK_LOOSE_MAXNONTEXT.getName());
		}
		if (retrieveProperties().containsProperty(DocumentOverrideProperty.OVERRIDE_INHERITED_CATEGORY_SUPPRESS_MASK.getName())) {
			envContext.withEnvInheritedCategorySuppressMask(properties.retrieveString(DocumentOverrideProperty.OVERRIDE_INHERITED_CATEGORY_SUPPRESS_MASK.getName(), envContext.getInheritedCategorySuppressMask()));
			logger.debug("Overriden inherited category suppressmask to " + envContext.getInheritedCategorySuppressMask());
			retrieveProperties().removeProperty(DocumentOverrideProperty.OVERRIDE_INHERITED_CATEGORY_SUPPRESS_MASK.getName());
		}
	}

	private void initializeDocMeta() {
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_TYPE)) {
			setDocumentType(properties.retrieveString(DocumentConstants.DOCUMENT_TYPE, "DOC"));
		} else {
			if (!DocumentPropertyUtils.isEmpty(getDocumentType())) {
				setDocumentType(getDocumentType());
			} else {
				setDocumentType("DOC");
			}
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_TYPE_GROUP)) {
			setDocumentTypeGroup(properties.retrieveString(DocumentConstants.DOCUMENT_TYPE_GROUP, "DOC-GROUP"));
		} else {
			if (!DocumentPropertyUtils.isEmpty(getDocumentTypeGroup())) {
				setDocumentTypeGroup(getDocumentTypeGroup());
			} else {
				setDocumentTypeGroup("DOC-GROUP");
			}
		}

		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_NAME)) {
			String docName = properties.retrieveString(DocumentConstants.DOCUMENT_NAME, "");
			if (DocumentPropertyUtils.isEmpty(docName)) {
				docName = getDocumentTypeGroup()+ "_"+ getDocumentType() + "_" + getDocumentID();
				setDocumentNameGenerated(true);
			} else {
				setDocumentNameGenerated(false);
			}
			setDocumentName(docName);
		} else {
			if (!DocumentPropertyUtils.isEmpty(getDocumentName())) {
				setDocumentName(getDocumentName());
				setDocumentNameGenerated(false);
			} else {
				setDocumentName(getDocumentTypeGroup()+ "_"+ getDocumentType() + "_" + getDocumentID());
				setDocumentNameGenerated(true);
			}
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_CATEGORY)) {
			setDocumentCategory(properties.retrieveString(DocumentConstants.DOCUMENT_CATEGORY, ""));
		} else if (!DocumentPropertyUtils.isEmpty(getDocumentCategory())) {
			setDocumentCategory(getDocumentCategory());
		}
	}

	private void initializeFinalize() throws Exception {
		encodingNonDefault = Charset.defaultCharset().compareTo(Charset.forName(documentEncoding)) != 0;
		base64 = (!reference && (binary || compressed || isEncodingNonDefault()) || base64In);
		properties.addProperty(DocumentConstants.DOCUMENT_IS_BASE64, DocumentConstants.PROP_BOOLEAN_TYPE, Boolean.toString(base64));
		properties.addProperty(DocumentConstants.DOCUMENT_IS_BASE64_STORED, DocumentConstants.PROP_BOOLEAN_TYPE, Boolean.toString(base64In));
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_MIME_TYPE)) {
			setDocumentMimeType(properties.retrieveString(DocumentConstants.DOCUMENT_MIME_TYPE, ""));
		} else if (!DocumentPropertyUtils.isEmpty(getDocumentMimeType())) {
			setDocumentMimeType(getDocumentMimeType());
		} else {
			setDocumentMimeType(isBinary() ? DocumentConstants.BINARY_MIME_TYPE : DocumentConstants.PLAIN_MIME_TYPE);
		}
	}

	protected void initializeClone(final Document source) {
		if (source != null) {
			DocumentPropertySet<DocumentProperty> dprops = new DocumentPropertySet<>();
			dprops.addAll(source.retrieveProperties());
			dprops.removeProperty(DocumentConstants.DOCUMENT_ID, DocumentConstants.CATEGORY);
			dprops.removeProperty(DocumentConstants.REGISTERED, DocumentConstants.CATEGORY);
			retrieveProperties().addAll(dprops);
			setRegistered(false);
			setDocumentPriority(source.getDocumentPriority());
			setDocumentSourceID(source.getDocumentSourceID());
			setDocumentCorrelationID(source.getDocumentCorrelationID());
			setDocumentCategory(source.getDocumentCategory());
			setDocumentName(source.getDocumentName());
			setDocumentType(source.getDocumentType());
			setDocumentTypeGroup(source.getDocumentTypeGroup());			
			setDocumentEncoding(source.getDocumentEncoding());
			setDocumentSizeBytes(source.getDocumentSizeBytes());
			this.documentBytes = source.documentBytes;
			this.documentReference = source.documentReference;
			setDocumentMimeType(source.getDocumentMimeType());
			setCompressionType(source.getCompressionType());
			setCompressed(source.isCompressed());
			setReference(source.isReference());
			setReferenceIsUrl(source.isReferenceIsUrl());
			setBase64In(source.base64In);
			setBinary(source.isBinary());
			base64 = source.base64;
			encodingNonDefault = source.encodingNonDefault;
			initializeOverride();
			if (!DocumentPropertyUtils.isEmpty(envContext.getInheritedCategorySuppressMask())) {
				retrieveProperties().deleteDocumentProperties(envContext.getInheritedCategorySuppressMask(), "");
				retrieveProperties().deleteDocumentProperties(envContext.getInheritedCategorySuppressMaskUnmutable(), "");
			}
		}
	}

	protected void initializeFromParent(final Document parent) {
		if (parent != null) {
			DocumentPropertySet<DocumentProperty> dprops = new DocumentPropertySet<>();
			dprops.addAll(parent.retrieveProperties());
			removeDocContentProperties(dprops);
			removeDocMetaProperties(dprops);
			retrieveProperties().addAll(dprops);
			setDocumentSourceID(parent.getDocumentID());
			initializeOverride();
			if (!DocumentPropertyUtils.isEmpty(envContext.getInheritedCategorySuppressMask())) {
				retrieveProperties().deleteDocumentProperties(envContext.getInheritedCategorySuppressMask(), "");
				retrieveProperties().deleteDocumentProperties(envContext.getInheritedCategorySuppressMaskUnmutable(), "");
			}
		}
	}

	protected void initializeContent(final byte[] data) throws Exception {
		if (data != null) {
			checkIsReference(data);
			if (isReference()) {
				if (isReferenceIsUrl()) {
					logger.debug("Data is URL");
					initializeUrlReference(new String(data));
					initializeDocMeta();
				} else {
					logger.debug("Data is local reference");
					initializeLocalReference(new String(data));
					initializeDocMeta();
				}
			} else {
				logger.debug("Data is InMemory");
				initializeDocMeta();
				initializeInMemory(data);
			}
		}
		initializeFinalize();
	}

	protected void initializeContent(final String data) throws Exception {
		if (data != null) {
			checkIsReference(data);
			if (isReference()) {
				if (isReferenceIsUrl()) {
					logger.debug("Data is URL");
					initializeUrlReference(data);
					initializeDocMeta();
				} else {
					logger.debug("Data is local reference");
					initializeLocalReference(data);
					initializeDocMeta();
				}
			} else {
				logger.debug("Data is InMemory");
				if (!base64In) {
					if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_ENCODING)) {
						setDocumentEncoding(properties.retrieveString(DocumentConstants.DOCUMENT_ENCODING, Charset.defaultCharset().name()));
					} else {
						checkStreamDocumentEncoding(new ByteArrayInputStream(data.getBytes()), Charset.defaultCharset().name(), base64In, true);
					}
					initializeDocMeta();
					initializeInMemory(data.getBytes(getDocumentEncoding()));
				} else {
					initializeDocMeta();
					initializeInMemory(data.getBytes());
				}
			}
		}
		initializeFinalize();
	}

	private void checkIsReference(final Object data) {
		boolean identified = false;
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_IS_REFERENCE)) {
			setReference(properties.retrieveBool(DocumentConstants.DOCUMENT_IS_REFERENCE, false));
			if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_REFERENCE_IS_URL)) {
				setReferenceIsUrl(properties.retrieveBool(DocumentConstants.DOCUMENT_REFERENCE_IS_URL, false));
				identified = true;
			}
		}
		if (!identified) {
			String referenceStr = null;
			if (data instanceof byte[]) {
				byte[] refb = (byte[]) data;
				if (refb.length <= envContext.getMaxReferenceNameLength()) {
					referenceStr = new String(refb);
				}
			} else if (data instanceof String) {
				String refs = (String) data;
				if (refs.length() <= envContext.getMaxReferenceNameLength()) {
					referenceStr = refs;
				}
			} else {
				String dataClass = (data != null ? data.getClass().getName() : " null");
				throw new RuntimeException("Unknown data object " + dataClass);
			}
			if (referenceStr != null && !DocumentPropertyUtils.isEmpty(referenceStr)) {
				if (referenceStr.startsWith(envContext.getDiskBaselocation())) {
					setReference(true);
					setReferenceIsUrl(false);
				} else {
					try {
						URL url = new URL(referenceStr);
                        URLConnection ucon = url.openConnection();
                        try {
                            ucon.connect();
                        } finally {
                            closeURLConnection(ucon);
                        }						
                        logger.debug("Payload URL is valid: {}", url.toString());
						setReference(true);
						setReferenceIsUrl(true);
					} catch (IOException mue) {
                        // url provided is not valid so this is plain payload						
					}
				}
			} else {
				setReference(false);
				setReferenceIsUrl(false);
			}
		}
	}

	private boolean initializeLocalReference(final String reference) throws Exception {
		boolean success;

		File refFile = new File(reference);
		if (!refFile.exists() && !DocumentPropertyUtils.isEmpty(getDocumentStoreReference())) {
			getStoreReferenceToLocal();
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_NAME)) {
			setDocumentName(properties.retrieveString(DocumentConstants.DOCUMENT_NAME, getDocumentName()));
		} else {
			setDocumentName(refFile.getName());
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_IS_BASE64)) {
			setBase64In(properties.retrieveBool(DocumentConstants.DOCUMENT_IS_BASE64, false));
		} else {
			checkStreamDocumentBase64(new FileInputStream(reference), true);
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_COMPRESSION_TYPE)) {
			setCompressionType(properties.retrieveString(DocumentConstants.DOCUMENT_COMPRESSION_TYPE, DocumentConstants.COMPRESSION_TYPE_NONE));
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_IS_COMPRESSED)) {
			setCompressed(properties.retrieveBool(DocumentConstants.DOCUMENT_IS_COMPRESSED, false));
		} else {
			checkStreamDocumentCompressed(new FileInputStream(reference), base64In, true);
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_ENCODING)) {
			setDocumentEncoding(properties.retrieveString(DocumentConstants.DOCUMENT_ENCODING, Charset.defaultCharset().name()));
		} else {
			checkStreamDocumentEncoding(new FileInputStream(reference), Charset.defaultCharset().name(), base64In, true);
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_IS_BINARY) || getDocumentEncoding().startsWith("UTF-16")) {
			setBinary(properties.retrieveBool(DocumentConstants.DOCUMENT_IS_BINARY, false));
		} else {
			checkStreamDocumentBinary(new FileInputStream(reference), base64In, true);
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_SIZE_BYTES)) {
			setDocumentSizeBytes(properties.retrieveLong(DocumentConstants.DOCUMENT_SIZE_BYTES, -1));
		} else {
			setDocumentSizeBytes(refFile.length());
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_CATEGORY)) {
			setDocumentCategory(properties.retrieveString(DocumentConstants.DOCUMENT_CATEGORY, getDocumentCategory()));
		} else {
			if (refFile.getParent() != null) {
				setDocumentCategory(refFile.getParent());
			}
		}
		logger.debug("Doc size bytes : " + getDocumentSizeBytes() + " compress limit: " + envContext.getCompressionLimitBytes() + " overflow limit:" + envContext.getDiskoverflowLimitBytes());
		if (getDocumentSizeBytes() > 0 && getDocumentSizeBytes() <= envContext.getDiskoverflowLimitBytes()) {
			if (!isCompressed() && getDocumentSizeBytes() >= envContext.getCompressionLimitBytes()) {
				logger.debug("Document is between compression limit and overflowlimit so reading compressed.");
				byte[] dbytes = compressInputStream(new FileInputStream(reference), base64In);
				setBase64In(false);
				setCompressed(true);
				setCompressionType(DocumentConstants.COMPRESSION_TYPE_GZIP);
				initializeInMemory(dbytes);
				success = true;
			} else {
				logger.debug("Document is smaller then compression limit so reading inmemory.");
				setBase64In(false);
				initializeInMemory(inputStreamToBytes(new FileInputStream(reference), false));
				success = true;
			}
		} else {
			setReference(true);
			setReferenceIsUrl(false);
			this.documentReference = checkLocalReferenceIsDated(reference);
			this.documentBytes = new byte[0];
			success = true;
		}
		return success;
	}

	private String checkLocalReferenceIsDated(String localReference) throws Exception {
		File file = new File(localReference);
		// Get the parent directory
		File parentDir = file.getParentFile();
		if (parentDir == null) {
			return localReference;
		}
		// Get the name of the parent directory
		String parentDirName = parentDir.getName();

		// Check if the parent directory name matches the pattern
		if (datePattern.matcher(parentDirName).matches()) {
			// Further validate the date format
			sdf.setLenient(false);
			try {
				sdf.parse(parentDirName);
				return localReference;
			} catch (ParseException e) {
				// not valid
			}
		}
		String currentDateStr = sdf.format(new Date());
		logger.debug("Local reference {} is not dated so moving to dated folder {}", localReference, currentDateStr);

		// Create the new date-formatted directory path
		Path dateFormattedDir = Paths.get(parentDir.getPath(), currentDateStr);

		// Create the directory if it does not exist
		if (!Files.exists(dateFormattedDir)) {
			Files.createDirectories(dateFormattedDir);
		}

		// Move the file to the new directory
		Path targetPath = dateFormattedDir.resolve(file.getName());
		return Files.move(file.toPath(), targetPath).toAbsolutePath().toString();
	}

	private void getStoreReferenceToLocal() throws Exception {
		if (!isReference() || DocumentPropertyUtils.isEmpty(getDocumentStoreReference()) || DocumentPropertyUtils.isEmpty(documentReference)) {
			return;
		}
		File destFile = new File(documentReference);
		if (destFile.exists()) {
			return;
		}
		URL url = new URL(getDocumentStoreReference());
		if (DocumentPropertyUtils.isEmpty(url.getHost())) {
			return;
		}
		InputStream is = url.openStream();
		try {
			FileOutputStream fos = new FileOutputStream(destFile);
			try {
				IOUtils.copyLarge(is, fos);
			} finally {
				IOUtils.closeQuietly(is);
			}
		} finally {
			IOUtils.closeQuietly(is);
		}
	}

	private boolean initializeUrlReference(final String reference) throws Exception {
		boolean success = false;
		try {
			URL url = new URL(reference);
			if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_NAME)) {
				setDocumentName(properties.retrieveString(DocumentConstants.DOCUMENT_NAME, getDocumentName()));
			} else {
				setDocumentName(url.getFile());
			}
			if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_IS_BASE64)) {
				setBase64In(properties.retrieveBool(DocumentConstants.DOCUMENT_IS_BASE64, false));
			} else {
				checkStreamDocumentBase64(url.openStream(), true);
			}
			if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_COMPRESSION_TYPE)) {
				setCompressionType(properties.retrieveString(DocumentConstants.DOCUMENT_COMPRESSION_TYPE, DocumentConstants.COMPRESSION_TYPE_NONE));
			}
			if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_IS_COMPRESSED)) {
				setCompressed(properties.retrieveBool(DocumentConstants.DOCUMENT_IS_COMPRESSED, false));
			} else {
				checkStreamDocumentCompressed(url.openStream(), base64In, true);
			}
			if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_ENCODING)) {
				setDocumentEncoding(properties.retrieveString(DocumentConstants.DOCUMENT_ENCODING, Charset.defaultCharset().name()));
			} else {
				checkStreamDocumentEncoding(url.openStream(), Charset.defaultCharset().name(), base64In, true);
			}
			if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_IS_BINARY) || getDocumentEncoding().startsWith("UTF-16")) {
				setBinary(properties.retrieveBool(DocumentConstants.DOCUMENT_IS_BINARY, false));
			} else {
				checkStreamDocumentBinary(url.openStream(), base64In, true);
			}
			if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_SIZE_BYTES)) {
				setDocumentSizeBytes(properties.retrieveLong(DocumentConstants.DOCUMENT_SIZE_BYTES, -1));
			} else {
				setDocumentSizeBytes(retrieveURLSize(url));
			}
			if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_CATEGORY)) {
				setDocumentCategory(properties.retrieveString(DocumentConstants.DOCUMENT_CATEGORY, getDocumentCategory()));
			} else {
				if (url.getPath() != null) {
					setDocumentCategory(url.getPath());
				}
			}
			logger.debug("Doc size bytes : " + getDocumentSizeBytes() + " compress limit: " + envContext.getCompressionLimitBytes() + " overflow limit:" + envContext.getDiskoverflowLimitBytes());
			if (getDocumentSizeBytes() > 0 && getDocumentSizeBytes() <= envContext.getDiskoverflowLimitBytes()) {
				if (!isCompressed() && getDocumentSizeBytes() >= envContext.getCompressionLimitBytes()) {
					logger.debug("Document is between compression limit and overflowlimit so reading compressed.");
					byte[] dbytes = compressInputStream(url.openStream(), base64In);
					setBase64In(false);
					setCompressed(true);
					setCompressionType(DocumentConstants.COMPRESSION_TYPE_GZIP);
					initializeInMemory(dbytes);
				} else {
					logger.debug("Document is smaller then compression limit so reading inmemory.");
					byte[] dbytes = inputStreamToBytes(url.openStream(), base64In);
					setBase64In(false);
					initializeInMemory(dbytes);
				}
			} else {
				if ("file".equalsIgnoreCase(url.getProtocol())) {
					this.documentReference = url.getPath();
					setReference(true);
					setReferenceIsUrl(false);
				} else {
					setReference(true);
					setReferenceIsUrl(true);
					this.documentReference = reference;
					this.documentBytes = new byte[0];
				}

			}
			success = true;
		} catch (MalformedURLException e) {
			logger.debug("Caught exception in check reference:" + e.getMessage(), e);
		}
		return success;
	}

	protected File retrieveOverflowFile() {
		String dfolder = sdf.format(new Date());
		if (DocumentPropertyUtils.isEmpty(getDocumentName())) {
			initializeDocMeta();
		}
		String docCategory = getDocumentCategory();
		if (docCategory == null) {
			docCategory = "";
		}
		if (docCategory.startsWith(envContext.getOverflowlocation())) {
			docCategory = docCategory.substring(envContext.getOverflowlocation().length());
		}
		String filename = envContext.getOverflowlocation() + File.separator + dfolder + File.separator + removeSpecialFilenameChars(((docCategory.length() > 0) ? ("_" + docCategory) : "") + getDocumentName());
		File overflowFile = new File(filename);
		File parentDir = overflowFile.getParentFile();
		if (parentDir != null) {
			if (!parentDir.exists()) {
				parentDir.mkdirs();
				logger.debug(String.format("created non-existing parent folder %s", overflowFile.getParentFile().getAbsolutePath()));
			} else if (parentDir.isFile()) {
				File mvFile = new File(parentDir.getAbsolutePath() + "_" + System.currentTimeMillis());
				parentDir.renameTo(mvFile);
				parentDir = overflowFile.getParentFile();
				parentDir.mkdirs();
				logger.debug(String.format("moved existing file %s to %s", parentDir.getAbsolutePath(), mvFile.getAbsolutePath()));
			}
		}
		while (overflowFile.exists()) {
			String filename1 = filename + "_" + System.currentTimeMillis();
			overflowFile = new File(filename1);
			if (overflowFile.exists()) {
				try {
					TimeUnit.MILLISECONDS.sleep(10);
				} catch (InterruptedException ie) {
					// ignore
				}
			}
		}
		logger.debug(String.format("Overflow file set to %s", overflowFile.getAbsolutePath()));
		return overflowFile;
	}

	private void initializeInMemory(final byte[] data) throws Exception {
		// make sure reference variable are reset
		this.documentReference = "";
		setReference(false);
		setReferenceIsUrl(false);

		byte[] dbytes = data;
		setDocumentSizeBytes(dbytes.length);
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_SIZE_BYTES)) {
			setDocumentSizeBytes(properties.retrieveLong(DocumentConstants.DOCUMENT_SIZE_BYTES, getDocumentSizeBytes()));
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_IS_BASE64)) {
			setBase64In(properties.retrieveBool(DocumentConstants.DOCUMENT_IS_BASE64, false));
		} else {
			boolean b64;
			switch (envContext.getBase64CheckMethod().toUpperCase()) {
			case DocumentConstants.BASE64_CHECK_METHOD_SKIP:
				b64 = false;
				break;
			case DocumentConstants.BASE64_CHECK_METHOD_DECODE:
				b64 = doBase64DecodeCheck(dbytes, false);
				break;
			case DocumentConstants.BASE64_CHECK_METHOD_DECODECRC:
				b64 = doBase64DecodeCheck(dbytes, true);
				break;
			case DocumentConstants.BASE64_CHECK_METHOD_REGEXP:
				b64 = doBase64RegexpCheck(dbytes);
				break;
			case DocumentConstants.BASE64_CHECK_METHOD_BASIC:
			default:
				b64 = com.ceva.eai.bwce.generic.cfw.utils.encoding.Base64.isBase64(dbytes);
				break;
			}
			setBase64In(b64);
			logger.debug("Initial Data is base64:" + b64);
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_COMPRESSION_TYPE)) {
			setCompressionType(properties.retrieveString(DocumentConstants.DOCUMENT_COMPRESSION_TYPE, DocumentConstants.COMPRESSION_TYPE_NONE));
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_IS_COMPRESSED)) {
			setCompressed(properties.retrieveBool(DocumentConstants.DOCUMENT_IS_COMPRESSED, false));
		} else {
			checkStreamDocumentCompressed(new ByteArrayInputStream(dbytes), base64In, true);
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_ENCODING)) {
			setDocumentEncoding(properties.retrieveString(DocumentConstants.DOCUMENT_ENCODING, Charset.defaultCharset().name()));
		} else {
			checkStreamDocumentEncoding(new ByteArrayInputStream(dbytes), Charset.defaultCharset().name(), base64In, true);
		}
		if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_IS_BINARY) || getDocumentEncoding().startsWith("UTF-16")) {
			setBinary(properties.retrieveBool(DocumentConstants.DOCUMENT_IS_BINARY, false));
		} else {
			checkStreamDocumentBinary(new ByteArrayInputStream(dbytes), base64In, true);
		}
		if (dbytes.length >= envContext.getDiskoverflowLimitBytes()) {
			File overflowFile = retrieveOverflowFile();
			String filename = overflowFile.getAbsolutePath();
			logger.debug(String.format("Document size (%d) is larger then diskoverflowLimit (%d), writing to disk:%s", dbytes.length, envContext.getDiskoverflowLimitBytes(), filename));
			byteArrayToFile(dbytes, filename, base64In);
			setBase64In(false);
			setReference(true);
			setReferenceIsUrl(false);
			this.documentReference = filename;
			this.documentBytes = new byte[0];
			if (retrieveProperties().containsProperty(DocumentConstants.DOCUMENT_CATEGORY)) {
				setDocumentCategory(properties.retrieveString(DocumentConstants.DOCUMENT_CATEGORY, getDocumentCategory()));
			} else {
				if (overflowFile.getParent() != null) {
					setDocumentCategory(overflowFile.getParent());
				}
			}
		} else if (!isCompressed() && dbytes.length >= envContext.getCompressionLimitBytes()) {
			logger.debug(String.format("Document size (%d) is larger then compressionLimitBytes (%d), applying compression", dbytes.length, envContext.getCompressionLimitBytes()));
			dbytes = compressByteArray(dbytes, base64In);
			setBase64In(false);
			setCompressed(true);
			setCompressionType(DocumentConstants.COMPRESSION_TYPE_GZIP);
		}
		if (!isReference()) {
			this.documentBytes = dbytes;
		}
	}

	protected byte[] compressByteArray(byte[] data, boolean isBase64) throws IOException {
		return compressInputStream(new ByteArrayInputStream(data), isBase64);
	}

	protected byte[] compressInputStream(InputStream is, boolean isBase64) throws IOException {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		try {
			try {
				BufferedInputStream bis;
				if (isBase64) {
					bis = new BufferedInputStream(new Base64InputStream(is));
				} else {
					bis = new BufferedInputStream(is);
				}
				try {
					GZIPOutputStream zos = new GZIPOutputStream(baos);
					try {
						IOUtils.copy(bis, zos);
					} finally {
						IOUtils.closeQuietly(zos);
					}
				} finally {
					IOUtils.closeQuietly(bis);
				}
			} finally {
				IOUtils.closeQuietly(is);
			}
		} finally {
			IOUtils.closeQuietly(baos);
		}
		byte[] output = baos.toByteArray();
		return output;
	}

	private String checkCompressionType(BufferedInputStream instream, boolean close) {
		final int ZIP_MAGIC = 0x4b50;
		String ctype = DocumentConstants.COMPRESSION_TYPE_NONE;
		try {
			int magic = 0;
			try {
				instream.mark(2);
				magic = instream.read() & 0xff | ((instream.read() << 8) & 0xff00);
				instream.reset();
			} catch (IOException e) {
				logger.warn("Error checking compression type:" + e.getMessage(), e);
			}
			if (magic == GZIPInputStream.GZIP_MAGIC) {
				ctype = DocumentConstants.COMPRESSION_TYPE_GZIP;
			} else if (magic == ZIP_MAGIC) {
				ctype = DocumentConstants.COMPRESSION_TYPE_ZIP;
			}
		} finally {
			if (close) {
				IOUtils.closeQuietly(instream);
			}
		}
		return ctype;
	}

	public byte[] retrieveContentBytes() throws Exception {
		byte[] data = new byte[0];
		InputStream inStream = retrieveContentStream();
		try {
			data = IOUtils.toByteArray(inStream);
		} finally {
			IOUtils.closeQuietly(inStream);
		}
		return data;
	}

	public String retrieveContentStringBase64() throws Exception {
		String result = "";
		InputStream inStream = retrieveContentStream();
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			try {
				OutputStream base64Out = new Base64OutputStream(baos, true, 0, new byte[0]);
				try {
					IOUtils.copyLarge(inStream, base64Out);
				} finally {
					IOUtils.closeQuietly(base64Out);
				}
			} finally {
				IOUtils.closeQuietly(baos);
			}
			result = baos.toString();
		} finally {
			IOUtils.closeQuietly(inStream);
		}
		return result;
	}

	public String retrieveContentString() throws Exception {
		String result = "";
		InputStream inStream = retrieveContentStream();
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			try {
				if (isBinary()) {
					Base64OutputStream base64Out = new Base64OutputStream(baos, true, 0, new byte[0]);
					try {
						IOUtils.copyLarge(inStream, base64Out);
					} finally {
						IOUtils.closeQuietly(base64Out);
					}
				} else {
					IOUtils.copyLarge(inStream, baos);
				}
			} finally {
				IOUtils.closeQuietly(baos);
			}
			result = baos.toString(getDocumentEncoding());
		} finally {
			IOUtils.closeQuietly(inStream);
		}
		return result;
	}

	public String retrieveContentStringPart(long length) throws Exception {
		String result = "";
		InputStream inStream = retrieveContentStream();
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			try {
				if (isBinary()) {
					Base64OutputStream base64Out = new Base64OutputStream(baos, true, 0, new byte[0]);
					try {
						IOUtils.copyLarge(inStream, base64Out, 0, length);
					} finally {
						IOUtils.closeQuietly(base64Out);
					}
				} else {
					IOUtils.copyLarge(inStream, baos, 0, length);
				}
			} finally {
				IOUtils.closeQuietly(baos);
			}
			result = baos.toString(getDocumentEncoding());
		} finally {
			IOUtils.closeQuietly(inStream);
		}
		return result;
	}

	public InputStream retrieveContentStream() throws Exception {
		InputStream inStream;
		if (isReference()) {
			if (isReferenceIsUrl()) {
				URL url = new URL(documentReference);
				inStream = url.openStream();
			} else {
				inStream = new FileInputStream(documentReference);
			}
		} else {
			inStream = new ByteArrayInputStream(documentBytes);
		}
		if (base64In) {
			inStream = new Base64InputStream(inStream);
		}
		if (isCompressed()) {
			if (DocumentConstants.COMPRESSION_TYPE_GZIP.equalsIgnoreCase(getCompressionType())) {
				inStream = new GZIPInputStream(inStream);
			} else {
				ZipInputStream zipStream = new ZipInputStream(inStream);
				inStream = zipStream;
				ZipEntry entry;
				// find first file
				while ((entry = zipStream.getNextEntry()) != null) {
					if (!entry.isDirectory()) {
						break;
					}
				}
			}			
		}
        if (!isBinary() && !includeBOM) {
//        	inStream = BOMInputStream.builder()
//        	.setInputStream(inStream)
//        	.setInclude(false)
//        	.setByteOrderMarks(ByteOrderMark.UTF_16LE, ByteOrderMark.UTF_16BE, ByteOrderMark.UTF_32LE, ByteOrderMark.UTF_32BE)
//        	.get();
            inStream = new BOMInputStream(inStream, false, ByteOrderMark.UTF_16LE, ByteOrderMark.UTF_16BE, ByteOrderMark.UTF_32LE, ByteOrderMark.UTF_32BE);
        }		
		return inStream;
	}

	public InputStream retrieveEmbeddableStream() throws Exception {
		InputStream inStream = retrieveContentStream();
		if (binary) {
			inStream = new Base64InputStream(inStream, true);
		}
		return inStream;
	}

	public Reader retrieveContentReader() throws Exception {
		String encoding = getDocumentEncoding();
		if (DocumentPropertyUtils.isEmpty(encoding)) {
			encoding = "UTF-8";
		}
		return new InputStreamReader(retrieveContentStream(), encoding);
	}

	public InputStream retrieveContentStreamForZIP() throws Exception {
		InputStream inStream;
		if (isReference()) {
			if (isReferenceIsUrl()) {
				URL url = new URL(documentReference);
				inStream = url.openStream();
			} else {
				inStream = new FileInputStream(documentReference);
			}
		} else {
			inStream = new ByteArrayInputStream(documentBytes);
		}
		if (base64In) {
			inStream = new Base64InputStream(inStream);
		}
		if (isCompressed() && DocumentConstants.COMPRESSION_TYPE_GZIP.equalsIgnoreCase(getCompressionType())) {
			inStream = new GZIPInputStream(inStream);
		}
		return inStream;
	}

	@SuppressWarnings("resource")
	public String retrieveContentStringZIP() throws Exception {
		String result = "";
		InputStream inStream = retrieveContentStreamForZIP();
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			try {
				OutputStream outStream = new Base64OutputStream(baos, true, 0, new byte[0]);
				if (!isCompressed() || !DocumentConstants.COMPRESSION_TYPE_ZIP.equalsIgnoreCase(getCompressionType())) {
					outStream = new ZipOutputStream(new Base64OutputStream(baos, true, 0, new byte[0]));
					ZipEntry e = new ZipEntry(this.getDocumentName());
					((ZipOutputStream) outStream).putNextEntry(e);
				}
				try {
					IOUtils.copyLarge(inStream, outStream);
				} finally {
					IOUtils.closeQuietly(outStream);
				}
			} finally {
				IOUtils.closeQuietly(baos);
			}
			result = baos.toString();
		} finally {
			IOUtils.closeQuietly(inStream);
		}
		return result;
	}
	
    public InputStream retrieveExternalContentStreamZIP() throws Exception {
        InputStream inStream = retrieveContentStreamForZIP();
        if (!isCompressed() || !DocumentConstants.COMPRESSION_TYPE_ZIP.equalsIgnoreCase(getCompressionType())) {
            inStream = new ZipCompressingInputStream(this.getDocumentName(),inStream);
        }
        return inStream;
    }  
    
    public InputStream retrieveExternalContentStreamGZIP() throws Exception {
        InputStream inStream = retrieveContentStreamForGZIP();
        if (!isCompressed() || !DocumentConstants.COMPRESSION_TYPE_GZIP.equalsIgnoreCase(getCompressionType())) {
            inStream = new GzipCompressingInputStream(inStream);
        }
        return inStream;
    }    

	public InputStream retrieveContentStreamForGZIP() throws Exception {
		InputStream inStream;
		if (isReference()) {
			if (isReferenceIsUrl()) {
				URL url = new URL(documentReference);
				inStream = url.openStream();
			} else {
				inStream = new FileInputStream(documentReference);
			}
		} else {
			inStream = new ByteArrayInputStream(documentBytes);
		}
		if (base64In) {
			inStream = new Base64InputStream(inStream);
		}
		if (isCompressed() && DocumentConstants.COMPRESSION_TYPE_ZIP.equalsIgnoreCase(getCompressionType())) {
			ZipInputStream zip = new ZipInputStream(inStream);
			inStream = zip;
			ZipEntry entry;
			// find first file
			while ((entry = zip.getNextEntry()) != null) {
				if (!entry.isDirectory()) {
					break;
				}
			}
		}
		return inStream;
	}

	@SuppressWarnings("resource")
	public String retrieveContentStringGZIP() throws Exception {
		String result = "";
		InputStream inStream = retrieveContentStreamForGZIP();
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			try {
				OutputStream outStream = new Base64OutputStream(baos, true, 0, new byte[0]);
				if (!isCompressed() || !DocumentConstants.COMPRESSION_TYPE_GZIP.equalsIgnoreCase(getCompressionType())) {
					outStream = new GZIPOutputStream(new Base64OutputStream(baos, true, 0, new byte[0]));
				}
				try {
					IOUtils.copyLarge(inStream, outStream);
				} finally {
					IOUtils.closeQuietly(outStream);
				}
			} finally {
				IOUtils.closeQuietly(baos);
			}
			result = baos.toString();
		} finally {
			IOUtils.closeQuietly(inStream);
		}
		return result;
	}

	public String retrieveInternalString(boolean dereference) throws Exception {
		String result = "";
		InputStream inStream = retrieveInternalStream(dereference);
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			try {
				boolean needBase64 = !base64In && (isBinary() || isCompressed() || isEncodingNonDefault()) && ((isReference() && dereference) || (!isReference()));
				if (needBase64) {
					Base64OutputStream base64Out = new Base64OutputStream(baos, true, 0, new byte[0]);
					try {
						IOUtils.copyLarge(inStream, base64Out);
					} finally {
						IOUtils.closeQuietly(base64Out);
					}
				} else {
					IOUtils.copyLarge(inStream, baos);
				}
			} finally {
				IOUtils.closeQuietly(baos);
			}
			result = baos.toString();
		} finally {
			IOUtils.closeQuietly(inStream);
		}
		return result;
	}

	public String retrieveInternalStringBase64(boolean dereference) throws Exception {
		String result = "";
		InputStream inStream = retrieveInternalStream(dereference);
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			try {
				if (!base64In) {
					Base64OutputStream base64Out = new Base64OutputStream(baos, true, 0, new byte[0]);
					try {
						IOUtils.copyLarge(inStream, base64Out);
					} finally {
						IOUtils.closeQuietly(base64Out);
					}
				} else {
					IOUtils.copyLarge(inStream, baos);
				}
			} finally {
				IOUtils.closeQuietly(baos);
			}
			result = baos.toString();
		} finally {
			IOUtils.closeQuietly(inStream);
		}
		return result;
	}

	public byte[] retrieveInternalBytes(boolean dereference) throws Exception {
		byte[] data = new byte[0];
		InputStream inStream = retrieveInternalStream(dereference);
		try {
			data = IOUtils.toByteArray(inStream);
		} finally {
			IOUtils.closeQuietly(inStream);
		}
		return data;
	}

	public InputStream retrieveInternalStream(boolean dereference) throws Exception {
		InputStream inStream;
		if (isReference()) {
			if (dereference) {
				inStream = new FileInputStream(documentReference);
			} else {
				inStream = new ByteArrayInputStream(documentReference.getBytes());
			}
		} else {
			inStream = new ByteArrayInputStream(documentBytes);
		}
		return inStream;
	}

	public Reader retrieveInternalReader(boolean dereference) throws Exception {
		Reader reader;
		if (isReference()) {
			if (dereference) {
				reader = new FileReader(documentReference);
			} else {
				reader = new StringReader(documentReference);
			}
		} else {
			reader = new InputStreamReader(new ByteArrayInputStream(documentBytes));
		}
		return reader;
	}

	public Document() {
	}

	public void clearProperties() {
		this.properties.clearProperties();
	}

}
