package com.ceva.eai.bwce.generic.cfw.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Serializable;
import java.io.StringReader;
import java.io.Writer;
import java.net.JarURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.apache.commons.io.IOUtils;
import org.apache.commons.io.output.DeferredFileOutputStream;

import com.ceva.eai.bwce.generic.cfw.utils.xmlio.SimpleXPathMerge;

public class DocumentBuilder implements Serializable {
	private static final long serialVersionUID = -6371674779521088491L;

	private File docTmpFile;
	private Document sourceDocument;
	/* internal fields */
	private DeferredFileOutputStream dataStream;
	private DocumentManagedFactory factory;
	private String jobID;
	private String documentBuilderID = UUID.randomUUID().toString();			
	private DocumentPropertySet<DocumentProperty> properties = new DocumentPropertySet<DocumentProperty>();

	public String getDocumentBuilderID() {
		return documentBuilderID;
	}

	public DocumentBuilder withDocumentManagedFactory(final DocumentManagedFactory factory) {
		this.factory = factory;
		return this;
	}

	public static DocumentBuilder newInstance(final DocumentManagedFactory factory) {
		return new DocumentBuilder().withDocumentManagedFactory(factory);
	}


	public Document getSourceDocument() {
		return sourceDocument;
	}

	public DocumentBuilder withJobID(String jobID) {
		this.jobID = jobID;
		return this;
	}


	public DocumentBuilder withSourceDocument(Document sourceDocument) {
		this.sourceDocument = sourceDocument;
		return this;
	}

	public DocumentBuilder withDocumentPropertiesStringArray(String[] stringArray) {
		if (stringArray != null) {
			this.properties.addAll(DocumentPropertyUtils.parsePropertyArray(stringArray));
		}
		return this;
	}

	public DocumentBuilder withDocumentProperties(DocumentProperties properties) {
		if (properties != null) {
			this.properties.addAll(properties.getProperty());
		}
		return this;
	}

	public DocumentBuilder withDocumentPropertySet(Set<DocumentProperty> propertySet) {
		if (propertySet != null) {
			this.properties.addAll(propertySet);
		}
		return this;
	}

	public DocumentBuilder withDocumentProperty(DocumentProperty property) {
		if (property != null) {
			this.properties.add(property);
		}
		return this;
	}


	private DeferredFileOutputStream getDeferredOutputStream() throws IOException {
		if (dataStream == null) {
			docTmpFile = File.createTempFile("doc", "tmp");
			dataStream = new DeferredFileOutputStream((int) factory.getDocumentEnvContext().getDiskoverflowLimitBytes(), docTmpFile);
		}
		return dataStream;
	}

	public OutputStream withOutputStream() throws IOException {
		return getDeferredOutputStream();
	}

	public DocumentBuilder addStringData(String data, String encoding) throws IOException {
		if (data != null) {
			Charset charset;
			if (encoding == null || encoding.length() == 0) {
				charset = Charset.defaultCharset();
			} else {
				charset = Charset.forName(encoding);
			}
			IOUtils.write(data.getBytes(charset), getDeferredOutputStream());
		}
		return this;
	}

	public DocumentBuilder addBytesData(byte[] data) throws IOException {
		if (data != null) {
			IOUtils.write(data, getDeferredOutputStream());
		}
		return this;
	}

	public DocumentBuilder addFileData(File reference) throws IOException {
		if (reference != null && reference.exists() && reference.isFile()) {
			try (FileInputStream fis = new FileInputStream(reference)) {
				IOUtils.copy(fis, getDeferredOutputStream());
			}
		}
		return this;
	}
	
	public DocumentBuilder addReferenceData (String reference) throws IOException {
		if (reference != null) {
			File fileRef = new File(reference);
			if (fileRef.isFile() && fileRef.exists()) {
				return addFileData(fileRef);
			} else {
				return addURIData(reference);
			}
		}
		return this;
	}

	public DocumentBuilder addURIData(String uriReference) throws IOException {
		if (uriReference != null ) try {
			URI uri = new URI(uriReference);
			try (InputStream is = createURIInputStream(uri)) {
				IOUtils.copy(is, getDeferredOutputStream());
			}
		} catch (URISyntaxException e) {
			throw new IOException(e);
		}
		return this;
	}

	private InputStream createURIInputStream(URI uri) throws IOException, URISyntaxException {
		if (uri == null) {
			throw new IllegalArgumentException("URI cannot be null");
		}

		String scheme = uri.getScheme();
		if (scheme == null) {
			throw new IllegalArgumentException("URI scheme is not specified: " + uri);
		}
		switch (scheme) {
		case "file":
			Path path = Paths.get(uri);
			return Files.newInputStream(path);
		case "http":
		case "https":
		case "ftp":
			return uri.toURL().openStream();
		case "jar":
			URL jarUrl = uri.toURL();
			JarURLConnection jarConnection = (JarURLConnection) jarUrl.openConnection();
			return jarConnection.getInputStream();
		case "classpath":
			String resourcePath = uri.getSchemeSpecificPart();
			ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
			return classLoader.getResourceAsStream(resourcePath);
		default:
			throw new IllegalArgumentException("Unsupported URI scheme: " + scheme);
		}
	}	

	public DocumentBuilder addStreamData(InputStream instream) throws IOException {
		if (instream != null) {
			IOUtils.copy(instream, getDeferredOutputStream());
		}
		return this;
	}

	public DocumentBuilder addReaderData(Reader reader) throws IOException {
		if (reader != null) {
			IOUtils.copy(reader, getDeferredOutputStream(), "UTF-8");
		}
		return this;
	}

	public Document build() throws Exception {
		Document doc = new Document().withDocumentEnvContext(this.factory.getDocumentEnvContext());
		if (sourceDocument != null) {
			if (this.dataStream == null) {
				doc.initializeClone(sourceDocument);
			} else {
				doc.initializeFromParent(sourceDocument);
			}
		}
		if (!this.properties.isEmpty()) {
			doc.addPropertiesSet(properties, false);
			// properties.clear();
		}
		doc.initialize();
		byte[] data = null;
		if (this.dataStream != null) {
			this.dataStream.close();
			if (this.dataStream.isInMemory()) {
				data = dataStream.getData();
				if (docTmpFile!=null && docTmpFile.exists()) {
					docTmpFile.delete();
				}
			} else {
				File overflowSrc = this.dataStream.getFile();
				File overflowDest = doc.retrieveOverflowFile();
				if (!overflowSrc.renameTo(overflowDest)) {
					throw new Exception(String.format("Unable to relocate %s to %s", overflowSrc.getAbsolutePath(), overflowDest.getAbsolutePath()));
				}
				data = overflowDest.getAbsolutePath().getBytes();
			}
		}
		doc.initializeContent(data);
		if (jobID!=null && !jobID.isEmpty()) {
			factory.addDocument(jobID, doc.getDocumentID(), doc);
		}
		return doc;
	}

	public Document buildEmbeddedXML(String envelopeXML, String insertXpathExpression) throws Exception {
		return buildEmbeddedXML(envelopeXML, insertXpathExpression, SimpleXPathMerge.MergeType.pcdata.toString());
	}

	public Document buildEmbeddedXML(String envelopeXML, String insertXpathExpression, String mergeMethod) throws Exception {
		// build tmp doc object
		Document tmpdoc = build();
		// create new builder for wrapped document
		DocumentBuilder wrapBuilder = new DocumentBuilder().withDocumentManagedFactory(factory);
		// create merged document
		SimpleXPathMerge merger = new SimpleXPathMerge();
		List<SimpleXPathMerge.MergeReference> refs = new ArrayList<>();
		SimpleXPathMerge.MergeReference r1 = SimpleXPathMerge.MergeReference.createMergeReference()
				.withMergeMethod(mergeMethod)
				.asChildTag()
				.addRootTag()
				.withParentMergePath(insertXpathExpression)
				.withPayloadStream(tmpdoc.retrieveEmbeddableStream(),tmpdoc.getDocumentEncoding());
		refs.add(r1);
		try (Reader r = new StringReader(envelopeXML); Writer w = new OutputStreamWriter(wrapBuilder.getDeferredOutputStream())) {
			merger.merge(r, w, refs);
		}
		// create final embedded document instance
		Document embeddedDoc = wrapBuilder.withSourceDocument(this.sourceDocument).withDocumentPropertySet(this.properties).build();
		return embeddedDoc;
	}


}
