package com.ceva.eai.bwce.generic.cfw.model;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.apache.commons.codec.binary.Base64InputStream;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.utils.encoding.FileEncoding;
import com.ceva.eai.bwce.generic.cfw.utils.maps.ConcurrentTrackedHashMap;
import com.tibco.bw.palette.shared.java.ModuleProperties;

public class DocumentManagedFactory implements Serializable {

	static private final long serialVersionUID = -5986117891664173026L;

	private final Logger LOGGER = LoggerFactory.getLogger(getClass().getName());
	private final ConcurrentMap<String, ConcurrentMap<String, Document>> docCollection = new ConcurrentHashMap<>();
	private final ConcurrentMap<String, ConcurrentMap<String, DocumentBuilder>> docBuilderCollection = new ConcurrentHashMap<>();
	/* env fields */
	private DocumentEnvContext envContext;

	public DocumentManagedFactory() {
	}

	public DocumentEnvContext getDocumentEnvContext() {
		return envContext;
	}

	@ModuleProperties
	public <K, V> void loadProperties(Map<K, V> moduleProperties) {
		LOGGER.debug(moduleProperties.toString());
		envContext = DocumentEnvContext.newInstance(moduleProperties);		
	}

	private ConcurrentMap<String, Document> findOrCreateJobDocMap(String jobID) {
		ConcurrentMap<String, Document> jobMap;
		if (docCollection.containsKey(jobID)) {
			jobMap = docCollection.get(jobID);
		} else {
			jobMap = new ConcurrentTrackedHashMap<String, Document>();
			docCollection.put(jobID, jobMap);
		}
		return jobMap;
	}
	
	private ConcurrentMap<String, DocumentBuilder> findOrCreateJobDocBuilderMap(String jobID) {
		ConcurrentMap<String, DocumentBuilder> jobBuildMap;
		if (docBuilderCollection.containsKey(jobID)) {
			jobBuildMap = docBuilderCollection.get(jobID);
		} else {
			jobBuildMap = new ConcurrentTrackedHashMap<String, DocumentBuilder>();
			docBuilderCollection.put(jobID, jobBuildMap);
		}
		return jobBuildMap;
	}	

	public DocumentManagedFactory getInstance() {
		return this;
	}

	public String addDocument(String jobID, String documentID, Document obj) {
		ConcurrentMap<String, Document> jobMap = findOrCreateJobDocMap(jobID);
		jobMap.put(documentID, obj);
		LOGGER.debug("Put document with id:{} in map for job:{}", documentID, jobID);
		return documentID;
	}
	
	public String addDocumentBuilder(String jobID, String documentBuilderID, DocumentBuilder obj) {
		ConcurrentMap<String, DocumentBuilder> jobBuildMap = findOrCreateJobDocBuilderMap(jobID);
		jobBuildMap.put(documentBuilderID, obj);
		LOGGER.debug("Put document builder with id:{} in builder map for job:{}", documentBuilderID, jobID);
		return documentBuilderID;
	}	

	public String[] addDocuments(String jobID, String[] documentID, Document[] obj) {
		ConcurrentMap<String, Document> jobMap = findOrCreateJobDocMap(jobID);
		for (int i = 0; i < documentID.length; i++) {
			jobMap.put(documentID[i], obj[i]);
			LOGGER.debug("Put document with id:{} in map for job:{}", documentID[i], obj[i]);
		}
		return documentID;
	}

	public Document fetchFirstDocument(String jobID, String defaultDocumentID) {
		Document firstDoc = null;
		ConcurrentMap<String, Document> jobMap = findOrCreateJobDocMap(jobID);
		if (jobMap instanceof ConcurrentTrackedHashMap) {
			Map.Entry<String, Document> firstEntry = ((ConcurrentTrackedHashMap<String, Document>) jobMap).getFirstEntry();
			if (firstEntry != null) {
				firstDoc = firstEntry.getValue();
			}
		}
		if (firstDoc == null && defaultDocumentID != null && !defaultDocumentID.isEmpty()) {
			firstDoc = fetchDocument(jobID, defaultDocumentID);
		}
		return firstDoc;
	}

	public String fetchFirstDocumentID(String jobID, String defaultDocumentID) {
		String docId = defaultDocumentID;
		try {
			Document doc = fetchFirstDocument(jobID, defaultDocumentID);
			if (doc != null) {
				docId = doc.getDocumentID();
			}
		} catch (Exception e) {
			LOGGER.debug("Error when fetching first document in process {} with default id {}, Error: {}", jobID, defaultDocumentID, e.getMessage());
		}
		return docId;
	}

	public String fetchCursorDocumentID(String jobID, String qualifier, String defaultDocumentID) {
		if ("last".equalsIgnoreCase(qualifier)) {
			return fetchLastDocumentID(jobID, defaultDocumentID);
		} else {
			return fetchFirstDocumentID(jobID, defaultDocumentID);
		}
	}

	public Document fetchLastDocument(String jobID, String defaultDocumentID) {
		Document lastDoc = null;
		ConcurrentMap<String, Document> jobMap = findOrCreateJobDocMap(jobID);
		if (jobMap instanceof ConcurrentTrackedHashMap) {
			int nrOfDocs = ((ConcurrentTrackedHashMap<String, Document>) jobMap).size();
			LOGGER.debug("Document pool size in job: {} = {}", jobID, nrOfDocs);
			Map.Entry<String, Document> lastEntry = ((ConcurrentTrackedHashMap<String, Document>) jobMap).getLastEntry();
			if (lastEntry != null) {
				lastDoc = lastEntry.getValue();
			}
		}
		if (lastDoc == null && defaultDocumentID != null && !defaultDocumentID.isEmpty()) {
			lastDoc = fetchDocument(jobID, defaultDocumentID);
		}
		return lastDoc;
	}

	public String fetchLastDocumentID(String jobID, String defaultDocumentID) {
		String docId = defaultDocumentID;
		try {
			Document doc = fetchLastDocument(jobID, defaultDocumentID);
			if (doc != null) {
				docId = doc.getDocumentID();
			}
		} catch (Exception e) {
			LOGGER.debug("Error when fetching last document in process {} with default id {}, Error: {}", jobID, defaultDocumentID, e.getMessage());
		}
		return docId;
	}

	public Document fetchDocument(String jobID, String documentID) {
		ConcurrentMap<String, Document> jobMap = findOrCreateJobDocMap(jobID);
		if (!jobMap.containsKey(documentID)) {
			throw new RuntimeException("Document with id:" + documentID + " cannot be found in job with id:" + jobID);
		}
		return jobMap.get(documentID);
	}
	
	public DocumentBuilder fetchDocumentBuilder(String jobID, String documentBuilderID) {
		ConcurrentMap<String, DocumentBuilder> jobBuilderMap = findOrCreateJobDocBuilderMap(jobID);
		if (!jobBuilderMap.containsKey(documentBuilderID)) {
			throw new RuntimeException("DocumentBuilder with id:" + documentBuilderID + " cannot be found in job with id:" + jobID);
		}
		return jobBuilderMap.get(documentBuilderID);
	}	

	public boolean hasDocument(String jobID, String documentID) {
		ConcurrentMap<String, Document> jobMap = findOrCreateJobDocMap(jobID);
		return jobMap.containsKey(documentID);
	}

	public boolean hasDocumentBuilder(String jobID, String documentBuilderID) {
		ConcurrentMap<String, DocumentBuilder> jobBuildMap = findOrCreateJobDocBuilderMap(jobID);
		return jobBuildMap.containsKey(documentBuilderID);
	}
	
	public Document[] fetchDocuments(String jobID, String[] documentID) {
		List<Document> list = new ArrayList<>();
		ConcurrentMap<String, Document> jobMap = findOrCreateJobDocMap(jobID);
		for (Document doc : jobMap.values()) {
			list.add(doc);
		}
		return list.toArray(new Document[0]);
	}

	public Document removeDocument(String jobID, String documentID) {
		ConcurrentMap<String, Document> jobMap = findOrCreateJobDocMap(jobID);
		if (LOGGER.isDebugEnabled()) {
			if (jobMap.containsKey(documentID)) {
				LOGGER.debug("Removed document with id:{} from job:{}", documentID, jobID);
			}
		}
		return jobMap.remove(documentID);
	}
	
	public DocumentBuilder removeDocumentBuilder(String jobID, String documentBuilderID) {
		ConcurrentMap<String, DocumentBuilder> jobBuilderMap = findOrCreateJobDocBuilderMap(jobID);
		if (LOGGER.isDebugEnabled()) {
			if (jobBuilderMap.containsKey(documentBuilderID)) {
				LOGGER.debug("Removed document builder with id:{} from job:{}", documentBuilderID, jobID);
			}
		}
		return jobBuilderMap.remove(documentBuilderID);
	}	

	public String[] removeDocuments(String jobID, String[] documentIDArray) {
		ConcurrentMap<String, Document> jobMap = findOrCreateJobDocMap(jobID);
		for (String documentID : documentIDArray) {
			if (LOGGER.isDebugEnabled()) {
				if (jobMap.containsKey(documentID)) {
					LOGGER.debug("Removed document with id:{} from job:{}", documentID, jobID);
				}
			}			
			jobMap.remove(documentID);
		}
		return documentIDArray;
	}
	
	public String[] removeDocumentBuilders(String jobID, String[] documentBuilderIDArray) {
		ConcurrentMap<String, DocumentBuilder> jobBuilderMap = findOrCreateJobDocBuilderMap(jobID);
		for (String documentBuilderID : documentBuilderIDArray) {
			if (LOGGER.isDebugEnabled()) {
				if (jobBuilderMap.containsKey(documentBuilderID)) {
					LOGGER.debug("Removed document builder  with id:{} from job:{}", documentBuilderID, jobID);
				}
			}			
			jobBuilderMap.remove(documentBuilderID);
		}
		return documentBuilderIDArray;
	}	

	public void removeDocumentsInJob(String jobID) {
		if (docCollection.containsKey(jobID)) {
			LOGGER.debug("Cleaning doc map for job:{}", jobID);
			ConcurrentMap<String, Document> jobMap = findOrCreateJobDocMap(jobID);
			jobMap.clear();
			docCollection.remove(jobID);
			LOGGER.debug("Cleared and removed doc map for job: {}", jobID);
		}
	}

	public void removeDocumentBuildersInJob(String jobID) {
		if (docBuilderCollection.containsKey(jobID)) {
			LOGGER.debug("Cleaning doc builder map for job:{}", jobID);
			ConcurrentMap<String, DocumentBuilder> jobBuilderMap = findOrCreateJobDocBuilderMap(jobID);
			jobBuilderMap.clear();
			docBuilderCollection.remove(jobID);
			LOGGER.debug("Cleared and removed doc builder map for job: {}", jobID);
		}
	}
	
	public void removeNonActiveJobs(String[] activeJobIDs) {
		List<String> activeList = Arrays.asList(activeJobIDs);
		List<String> jobList = new ArrayList<>(docCollection.keySet());
		jobList.removeAll(activeList);
		for (String inactiveJob : jobList) {
			this.removeDocumentsInJob(inactiveJob);
			this.removeDocumentBuildersInJob(inactiveJob);
		}
	}

	public void cleanup() {
		LOGGER.info("Cleaning all job doc maps");
		for (ConcurrentMap<String, Document> jobMap : docCollection.values()) {
			jobMap.clear();
		}
		docCollection.clear();
		LOGGER.info("Cleaning all job doc builder maps");
		for (ConcurrentMap<String, DocumentBuilder> jobBuildMap : docBuilderCollection.values()) {
			jobBuildMap.clear();
		}
		docBuilderCollection.clear();
	}

	public String addDocumentProperties(String jobID, String documentID, String properties) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		try {
			doc.addPropertiesString(properties, true);
			if (!doc.getDocumentID().equals(documentID)) {
				removeDocument(jobID, documentID);
				addDocument(jobID, doc.getDocumentID(), doc);
			}
		} catch (Exception e) {
			LOGGER.error("Error in addDocumentProperties:" + e, e);
			throw e;
		}
		return doc.getDocumentID();
	}

	public String addDocumentProperties(String jobID, String documentID, String[] properties) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		try {
			doc.addPropertiesStringArray(properties, true);
			if (!doc.getDocumentID().equals(documentID)) {
				removeDocument(jobID, documentID);
				addDocument(jobID, doc.getDocumentID(), doc);
			}

		} catch (Exception e) {
			LOGGER.error("Error in addDocumentProperties:" + e, e);
			throw e;
		}
		return doc.getDocumentID();
	}

	public String addDocumentProperties(String jobID, String documentID, Set<DocumentProperty> properties) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		try {
			doc.addPropertiesSet(properties, true);
			if (!doc.getDocumentID().equals(documentID)) {
				removeDocument(jobID, documentID);
				addDocument(jobID, doc.getDocumentID(), doc);
			}
		} catch (Exception e) {
			LOGGER.error("Error in addDocumentProperties:" + e, e);
			throw e;
		}
		return doc.getDocumentID();
	}

	public String addDocumentProperties(String jobID, String documentID, DocumentProperties properties) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		try {
			doc.addPropertiesSet(properties.getProperty(), true);
			if (!doc.getDocumentID().equals(documentID)) {
				removeDocument(jobID, documentID);
				addDocument(jobID, doc.getDocumentID(), doc);
			}
		} catch (Exception e) {
			LOGGER.error("Error in addDocumentProperties:" + e, e);
			throw e;
		}
		return doc.getDocumentID();
	}

	public DocumentProperties getDocumentProperties(String jobID, String documentID) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		return doc.getProperties();
	}
	
	public DocumentProperties cloneDocumentProperties(String jobID, String documentID) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		return (DocumentProperties)doc.getProperties().clone();
	}	

	public void resetDocumentProperties(String jobID, String documentID, DocumentProperties properties) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		try {
			doc.clearProperties();
			doc.addPropertiesSet(properties.getProperty(), false);
		} catch (Exception e) {
			LOGGER.error("Error in addDocumentProperties:" + e, e);
			throw e;
		}
	}

	public void resetDocumentProperties(String jobID, String documentID, Set<DocumentProperty> properties) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		try {
			doc.clearProperties();
			doc.addPropertiesSet(properties, false);
		} catch (Exception e) {
			LOGGER.error("Error in addDocumentProperties:" + e, e);
			throw e;
		}
	}

	public void deleteDocumentProperties(String jobID, String documentID, String categoryMask, String nameMask) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		try {
			doc.retrieveProperties().deleteDocumentProperties(categoryMask, nameMask);
		} catch (Exception e) {
			LOGGER.error("Error in deleteDocumentProperties:" + e, e);
			throw e;
		}
	}

	public String getDocumentProperty(String jobID, String documentID, String category, String name,
			String defaultValue) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		String result = defaultValue;
		if (doc != null) {
			try {
				result = doc.getProperties().retrievePropertyValue(category, name, defaultValue);
			} catch (Exception e) {
				LOGGER.error("Error in getDocumentProperty:" + e, e);
				throw e;
			}
		}
		return result;
	}

	public void setDocumentProperty(String jobID, String documentID, String category, String name, String type, String value) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc != null && name != null && !name.isEmpty() && value != null && !value.isEmpty()) {
			try {
				String cat = category;
				String typ = type;
				if (cat == null || cat.isEmpty()) {
					cat = DocumentConstants.CATEGORY;
				}
				if (typ == null || typ.isEmpty()) {
					typ = DocumentConstants.PROP_STRING_TYPE;
				}
				doc.getProperties().addProperty(cat, name, typ, value);
			} catch (Exception e) {
				LOGGER.error("Error in setDocumentProperty:" + e, e);
				throw e;
			}
		}
	}

	public long retrieveDocumentDataStreamSize(String jobID, String documentID, String layout) throws Exception {
		long contentLength = 0L;
		int bytesRead;
		byte[] buffer = new byte[4096];
		try (InputStream instream = retrieveDocumentDataStream(jobID, documentID, layout)) {
			while ((bytesRead = instream.read(buffer)) != -1) {
				contentLength += bytesRead;
			}
		}
		return contentLength;
	}

	public InputStream retrieveDocumentDataStream(String jobID, String documentID, String layout) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		InputStream result = null;
		try {
			if (DocumentConstants.DOC_DATA_LAYOUT_INTERNAL.equalsIgnoreCase(layout)) {
				result = doc.retrieveInternalStream(false);
			} else if (DocumentConstants.DOC_DATA_LAYOUT_INTERNAL_BASE64.equalsIgnoreCase(layout)) {
				result = new Base64InputStream(doc.retrieveInternalStream(false), true);
			} else if (DocumentConstants.DOC_DATA_LAYOUT_INTERNAL_DEREFERENCE.equalsIgnoreCase(layout)) {
				result = doc.retrieveInternalStream(true);
			} else if (DocumentConstants.DOC_DATA_LAYOUT_INTERNAL_DEREFERENCE_BASE64.equalsIgnoreCase(layout)) {
				result = new Base64InputStream(doc.retrieveInternalStream(true), true);
			} else if (DocumentConstants.DOC_DATA_LAYOUT_EXTERNAL.equalsIgnoreCase(layout)) {
				result = doc.retrieveContentStream();
			} else if (DocumentConstants.DOC_DATA_LAYOUT_EXTERNAL_BASE64.equalsIgnoreCase(layout)) {
				result = new Base64InputStream(doc.retrieveContentStream(), true);
			} else {
				throw new Exception("Unknown document layout: " + layout);
			}
		} catch (Exception e) {
			LOGGER.error("Error in retrieveDocumentData:" + e, e);
			throw new RuntimeException(e);
		}
		return result;
	}

	public String retrieveDocumentData(String jobID, String documentID, String layout) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		String result = "";
		try {
			if (DocumentConstants.DOC_DATA_LAYOUT_INTERNAL.equalsIgnoreCase(layout)) {
				result = doc.retrieveInternalString(false);
			} else if (DocumentConstants.DOC_DATA_LAYOUT_INTERNAL_BASE64.equalsIgnoreCase(layout)) {
				result = doc.retrieveInternalStringBase64(false);
			} else if (DocumentConstants.DOC_DATA_LAYOUT_INTERNAL_DEREFERENCE.equalsIgnoreCase(layout)) {
				result = doc.retrieveInternalString(true);
			} else if (DocumentConstants.DOC_DATA_LAYOUT_INTERNAL_DEREFERENCE_BASE64.equalsIgnoreCase(layout)) {
				result = doc.retrieveInternalStringBase64(true);
			} else if (DocumentConstants.DOC_DATA_LAYOUT_EXTERNAL.equalsIgnoreCase(layout)) {
				result = doc.retrieveContentString();
			} else if (DocumentConstants.DOC_DATA_LAYOUT_EXTERNAL_COMPRESSED_GZIP.equalsIgnoreCase(layout)) {
				result = doc.retrieveContentStringGZIP();
			} else if (DocumentConstants.DOC_DATA_LAYOUT_EXTERNAL_COMPRESSED_ZIP.equalsIgnoreCase(layout)) {
				result = doc.retrieveContentStringZIP();
			} else if (DocumentConstants.DOC_DATA_LAYOUT_EXTERNAL_BASE64.equalsIgnoreCase(layout)) {
				result = doc.retrieveContentStringBase64();
			} else {
				throw new Exception("Unknown document layout: " + layout);
			}
		} catch (Exception e) {
			LOGGER.error("Error in retrieveDocumentData:" + e, e);
			throw new RuntimeException(e);
		}
		return result;
	}

	public String retrieveDocumentData(String jobID, String documentID, String layout, boolean dereference) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		String result = "";
		try {
			if (DocumentConstants.DOC_DATA_LAYOUT_INTERNAL.equalsIgnoreCase(layout)) {
				result = doc.retrieveInternalString(dereference);
			} else if (DocumentConstants.DOC_DATA_LAYOUT_INTERNAL_BASE64.equalsIgnoreCase(layout)) {
				result = doc.retrieveInternalStringBase64(false);
			} else if (DocumentConstants.DOC_DATA_LAYOUT_INTERNAL_DEREFERENCE.equalsIgnoreCase(layout)) {
				result = doc.retrieveInternalString(true);
			} else if (DocumentConstants.DOC_DATA_LAYOUT_INTERNAL_DEREFERENCE_BASE64.equalsIgnoreCase(layout)) {
				result = doc.retrieveInternalStringBase64(true);
			} else if (DocumentConstants.DOC_DATA_LAYOUT_EXTERNAL.equalsIgnoreCase(layout)) {
				result = doc.retrieveContentString();
			} else if (DocumentConstants.DOC_DATA_LAYOUT_EXTERNAL_COMPRESSED_GZIP.equalsIgnoreCase(layout)) {
				result = doc.retrieveContentStringGZIP();
			} else if (DocumentConstants.DOC_DATA_LAYOUT_EXTERNAL_COMPRESSED_ZIP.equalsIgnoreCase(layout)) {
				result = doc.retrieveContentStringZIP();
			} else if (DocumentConstants.DOC_DATA_LAYOUT_EXTERNAL_BASE64.equalsIgnoreCase(layout)) {
				result = doc.retrieveContentStringBase64();
			} else {
				throw new Exception("Unknown document layout: " + layout);
			}
		} catch (Exception e) {
			LOGGER.error("Error in retrieveDocumentData:" + e, e);
			throw new RuntimeException(e);
		}
		return result;
	}

	public String retrieveDocumentDataExternalKeepReference(String jobID, String documentID) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		String result = "";
		try {
			if (doc.isReference()) {
				result = doc.retrieveInternalString(false);
			} else {
				result = doc.retrieveContentString();
			}
		} catch (Exception e) {
			LOGGER.error("Error in retrieveDocumentDataExternal:" + e, e);
			throw new RuntimeException(e);
		}
		return result;

	}

	public String retrieveDocumentDataExternal(String jobID, String documentID) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		String result = "";
		try {
			result = doc.retrieveContentString();
		} catch (Exception e) {
			LOGGER.error("Error in retrieveDocumentDataExternal:" + e, e);
			throw new RuntimeException(e);
		}
		return result;
	}

	public String retrieveDocumentDataExternalPart(String jobID, String documentID, long length) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		String result = "";
		try {
			result = doc.retrieveContentStringPart(length);
		} catch (Exception e) {
			LOGGER.error("Error in retrieveDocumentDataExternalPart:" + e, e);
			throw new RuntimeException(e);
		}
		return result;
	}

	public byte[] retrieveDocumentDataExternalBytes(String jobID, String documentID) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		byte[] result = new byte[0];
		try {
			result = doc.retrieveContentBytes();
		} catch (Exception e) {
			LOGGER.error("Error in retrieveDocumentDataExternal:" + e, e);
			throw new RuntimeException(e);
		}
		return result;
	}

	public String retrieveDocumentDataExternalBase64(String jobID, String documentID) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		String result = "";
		try {
			result = doc.retrieveContentStringBase64();
		} catch (Exception e) {
			LOGGER.error("Error in retrieveDocumentDataExternalBase64:" + e, e);
			throw new RuntimeException(e);
		}
		return result;
	}

	public String retrieveDocumentDataExternalGZIP(String jobID, String documentID) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		String result = "";
		try {
			result = doc.retrieveContentStringGZIP();
		} catch (Exception e) {
			LOGGER.error("Error in retrieveDocumentDataExternalGZIP:" + e, e);
			throw new RuntimeException(e);
		}
		return result;
	}

	public String retrieveDocumentDataExternalZIP(String jobID, String documentID) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		String result = "";
		try {
			result = doc.retrieveContentStringZIP();
		} catch (Exception e) {
			LOGGER.error("Error in retrieveDocumentDataExternalZIP:" + e, e);
			throw new RuntimeException(e);
		}
		return result;
	}

	public String retrieveDocumentDataInternal(String jobID, String documentID) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		String result = "";
		try {
			result = doc.retrieveInternalString(false);
		} catch (Exception e) {
			LOGGER.error("Error in retrieveDocumentDataInternal:" + e, e);
			throw new RuntimeException(e);
		}
		return result;
	}

	public String retrieveDocumentDataInternal(String jobID, String documentID, boolean dereference) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		String result = "";
		try {
			result = doc.retrieveInternalString(dereference);
		} catch (Exception e) {
			LOGGER.error("Error in retrieveDocumentDataInternal:" + e, e);
			throw new RuntimeException(e);
		}
		return result;
	}

	public String retrieveDocumentDataInternalBase64(String jobID, String documentID) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		String result = "";
		try {
			result = doc.retrieveInternalStringBase64(false);
		} catch (Exception e) {
			LOGGER.error("Error in retrieveDocumentDataInternalBase64:" + e, e);
			throw new RuntimeException(e);
		}
		return result;
	}

	public byte[] retrieveDocumentDataInternalBytes(String jobID, String documentID) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		byte[] result = new byte[0];
		try {
			result = doc.retrieveInternalBytes(false);
		} catch (Exception e) {
			LOGGER.error("Error in retrieveDocumentDataInternalBytes:" + e, e);
			throw new RuntimeException(e);
		}
		return result;
	}

	public String toFile(String jobID, String documentID) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		String fileReference = null;
		if (doc.isReference()) {
			fileReference = doc.retrieveInternalString(false);
		} else {
			InputStream dis = doc.retrieveContentStream();
			try {
				File outFile = doc.retrieveOverflowFile();
				fileReference = outFile.getAbsolutePath();
				FileOutputStream fos = new FileOutputStream(outFile);
				try {
					IOUtils.copyLarge(dis, fos);
				} finally {
					IOUtils.closeQuietly(fos);
				}
			} finally {
				IOUtils.closeQuietly(dis);
			}
		}
		return fileReference;
	}

	public String createDocument(String jobID, byte[] data, String[] properties) throws Exception {
		Document doc = null;
		try {
			doc = DocumentBuilder.newInstance(this)
					.withDocumentPropertiesStringArray(properties)
					.addBytesData(data)
					.build();
			this.addDocument(jobID, doc.getDocumentID(), doc);
		} catch (Exception e) {
			LOGGER.error("Error in createDocument:" + e, e);
			throw e;
		}
		return doc.getDocumentID();
	}

	public String createDocument(String jobID, InputStream instream, String[] properties) throws Exception {
		Document doc = null;
		try {
			doc = DocumentBuilder.newInstance(this)
					.withDocumentPropertiesStringArray(properties)
					.addStreamData(instream)
					.build();
			this.addDocument(jobID, doc.getDocumentID(), doc);
		} catch (Exception e) {
			LOGGER.error("Error in createDocument:" + e, e);
			throw e;
		}
		return doc.getDocumentID();
	}

	public String createDocument(String jobID, String data, String[] properties) throws Exception {
		Document doc = null;
		try {
			doc = DocumentBuilder.newInstance(this)
					.withDocumentPropertiesStringArray(properties)
					.addStringData(data, Charset.defaultCharset().name())
					.build();
			this.addDocument(jobID, doc.getDocumentID(), doc);
		} catch (Exception e) {
			LOGGER.error("Error in createDocument:" + e, e);
			throw e;
		}
		return doc.getDocumentID();
	}
		
	public String createDocumentBuilder(String jobID, String sourceDocumentID, String[] properties) throws Exception {
		Document source = null;
		if (sourceDocumentID!=null && sourceDocumentID.length()>0) {
			source = fetchDocument(jobID, sourceDocumentID);
			if (source == null) {
				throw new Exception("No source document supplied");
			}
		}
		DocumentBuilder docBuilder = null;
		try {
			docBuilder = DocumentBuilder.newInstance(this)					
					.withDocumentPropertiesStringArray(properties)
					.withSourceDocument(source);			
			this.addDocumentBuilder(jobID, docBuilder.getDocumentBuilderID(), docBuilder);
		} catch (Exception e) {
			LOGGER.error("Error in createDocument:" + e, e);
			throw e;
		}
		return docBuilder.getDocumentBuilderID();
	}	
	
	public String createCloneDocument(String jobID, String sourceDocumentID, String[] properties) throws Exception {
		Document source = fetchDocument(jobID, sourceDocumentID);
		if (source == null) {
			throw new Exception("No source document supplied");
		}
		Document cloneDoc = null;
		try {
			cloneDoc = DocumentBuilder.newInstance(this)
					.withSourceDocument(source)
					.withDocumentPropertiesStringArray(properties)
					.build();
			this.addDocument(jobID, cloneDoc.getDocumentID(), cloneDoc);
		} catch (Exception e) {
			LOGGER.error("Error in createCloneDocument:" + e, e);
			throw e;
		}
		return cloneDoc.getDocumentID();
	}

	public String createEmbeddedDocument(String jobID, String sourceDocumentID, String[] properties, String envelopeXML, String insertXpathExpression) throws Exception {
		Document source = fetchDocument(jobID, sourceDocumentID);
		if (source == null) {
			throw new Exception("No source document supplied");
		}
		Document embeddedDoc = null;
		try {
			embeddedDoc = DocumentBuilder.newInstance(this)
					.withSourceDocument(source)
					.withDocumentPropertiesStringArray(properties)
					.buildEmbeddedXML(envelopeXML, insertXpathExpression);
			this.addDocument(jobID, embeddedDoc.getDocumentID(), embeddedDoc);
		} catch (Exception e) {
			LOGGER.error("Error in createEmbeddedDocument:" + e, e);
			throw e;
		}
		return embeddedDoc.getDocumentID();
	}

	public String createEmbeddedDocument(String jobID, String sourceDocumentID, String[] properties, String envelopeXML, String insertXpathExpression, String mergeMethod) throws Exception {
		Document source = fetchDocument(jobID, sourceDocumentID);
		if (source == null) {
			throw new Exception("No source document supplied");
		}
		Document embeddedDoc = null;
		try {
			embeddedDoc = DocumentBuilder.newInstance(this)
					.withSourceDocument(source)
					.withDocumentPropertiesStringArray(properties)
					.buildEmbeddedXML(envelopeXML, insertXpathExpression, mergeMethod);
			this.addDocument(jobID, embeddedDoc.getDocumentID(), embeddedDoc);
		} catch (Exception e) {
			LOGGER.error("Error in createEmbeddedDocument:" + e, e);
			throw e;
		}
		return embeddedDoc.getDocumentID();
	}

	public String createChildDocument(String jobID, String sourceDocumentID, byte[] data, String[] properties) throws Exception {
		Document source = fetchDocument(jobID, sourceDocumentID);
		if (source == null) {
			throw new Exception("No source document supplied");
		}
		Document childDoc = null;
		try {
			childDoc = DocumentBuilder.newInstance(this)
					.withDocumentPropertiesStringArray(properties)
					.withSourceDocument(source).addBytesData(data)
					.build();
			this.addDocument(jobID, childDoc.getDocumentID(), childDoc);
		} catch (Exception e) {
			LOGGER.error("Error in createChildDocument:" + e, e);
			throw e;
		}
		return childDoc.getDocumentID();
	}

	public String createChildDocument(String jobID, String sourceDocumentID, String data, String[] properties) throws Exception {
		Document source = fetchDocument(jobID, sourceDocumentID);
		if (source == null) {
			throw new Exception("No source document supplied");
		}
		Document childDoc = null;
		try {
			childDoc = DocumentBuilder.newInstance(this)
					.withDocumentPropertiesStringArray(properties)
					.withSourceDocument(source).addStringData(data, Charset.defaultCharset().name())
					.build();
			this.addDocument(jobID, childDoc.getDocumentID(), childDoc);
		} catch (Exception e) {
			LOGGER.error("Error in createChildDocument:" + e, e);
			throw e;
		}
		return childDoc.getDocumentID();
	}
	
	public DocumentBuilder createDocumentBuilder() {
		return DocumentBuilder.newInstance(this);
	}	
	
	public String appendDocumentBuilderTextData(String jobID, String documentBuilderID, String data, String encoding) throws Exception {
		DocumentBuilder docBuilder = fetchDocumentBuilder(jobID, documentBuilderID);
		docBuilder.addStringData(data, encoding);		
		return docBuilder.getDocumentBuilderID();
	}
	
	public String appendDocumentBuilderBytesData(String jobID, String documentBuilderID, byte[] data, String encoding) throws Exception {
		DocumentBuilder docBuilder = fetchDocumentBuilder(jobID, documentBuilderID);
		docBuilder.addBytesData(data);
		return docBuilder.getDocumentBuilderID();
	}	

	public String appendDocumentBuilderReferenceData(String jobID, String documentBuilderID, String dataReference) throws Exception {
		DocumentBuilder docBuilder = fetchDocumentBuilder(jobID, documentBuilderID);
		docBuilder.addReferenceData(dataReference);
		return docBuilder.getDocumentBuilderID();
	}		

	public String appendDocumentBuilderStreamData(String jobID, String documentBuilderID, InputStream dataStream, String encoding) throws Exception {
		DocumentBuilder docBuilder = fetchDocumentBuilder(jobID, documentBuilderID);
		docBuilder.addStreamData(dataStream);
		return docBuilder.getDocumentBuilderID();
	}
	
	public String createDocumentFromBuilder(String jobID, String documentBuilderID) throws Exception {
		DocumentBuilder docBuilder = fetchDocumentBuilder(jobID, documentBuilderID);
        Document doc = docBuilder.build();
        this.addDocument(jobID, doc.getDocumentID(), doc);
        removeDocumentBuilder(jobID, documentBuilderID);
        return doc.getDocumentID();        
	}
	
	public String detectMimeType(String jobID, String documentID) throws Exception {
		Document doc = fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("No document supplied");
		}
		String mimeType;
		try (InputStream is = doc.retrieveContentStream()) {
			mimeType = FileEncoding.SINGLE_INSTANCE.detectMimeType(doc.getDocumentName(), is, doc.getDocumentMimeType());
		}
		return mimeType;
	}
}
