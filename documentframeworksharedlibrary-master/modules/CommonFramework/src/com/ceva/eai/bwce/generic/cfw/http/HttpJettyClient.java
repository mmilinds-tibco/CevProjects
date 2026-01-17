package com.ceva.eai.bwce.generic.cfw.http;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLSession;
import javax.servlet.MultipartConfigElement;
import javax.servlet.http.Part;

import org.eclipse.jetty.client.HttpClient;
import org.eclipse.jetty.client.HttpProxy;
import org.eclipse.jetty.client.ProxyConfiguration;
import org.eclipse.jetty.client.api.AuthenticationStore;
import org.eclipse.jetty.client.api.Request;
import org.eclipse.jetty.client.api.Response;
import org.eclipse.jetty.client.util.BasicAuthentication;
import org.eclipse.jetty.client.util.DigestAuthentication;
import org.eclipse.jetty.client.util.FormContentProvider;
import org.eclipse.jetty.client.util.InputStreamContentProvider;
import org.eclipse.jetty.client.util.InputStreamResponseListener;
import org.eclipse.jetty.client.util.MultiPartContentProvider;
import org.eclipse.jetty.http.HttpField;
import org.eclipse.jetty.http.HttpFields;
import org.eclipse.jetty.http.HttpHeader;
import org.eclipse.jetty.http.MultiPartFormInputStream;
import org.eclipse.jetty.io.ssl.SslHandshakeListener;
import org.eclipse.jetty.util.Fields;
import org.eclipse.jetty.util.IO;
import org.eclipse.jetty.util.ssl.SslContextFactory;
import org.eclipse.jetty.util.thread.QueuedThreadPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.http.FormUrlEncodedInputStream.FormPart;
import com.ceva.eai.bwce.generic.cfw.model.Document;
import com.ceva.eai.bwce.generic.cfw.model.DocumentConstants;
import com.ceva.eai.bwce.generic.cfw.model.DocumentEnvContext;
import com.ceva.eai.bwce.generic.cfw.model.DocumentManagedFactory;
import com.tibco.bw.palette.shared.java.BWActivityContext;
import com.tibco.bw.runtime.ActivityContext;

public class HttpJettyClient implements HttpClientInterface  {
	private final Logger LOGGER = LoggerFactory.getLogger(getClass().getName());
	private ActivityContext<?> context;
	private HttpClient httpClient;
	private List<InputStream> inStreams = new ArrayList<>();
	protected Object docManager = null;
	protected Object request = null;
	protected String jobID = "";
	protected Object response = null;
	protected Object fault = null;
	protected boolean success = false;

	@BWActivityContext
	public void assignContext(final ActivityContext<?> context) {
		this.context = context;
	}

	public ActivityContext<?> retrieveContext() {
		return context;
	}

	private HttpClientRequest castRequest() {
		return (HttpClientRequest) request;
	}

	private DocumentManagedFactory castDocManager() {
		return (DocumentManagedFactory) docManager;
	}

	private boolean isEmpty(String str) {
		return (str == null) || (str.length() == 0);
	}

	private SSLContext getDefaultSSLContext() {
		try {
			SSLContext sc = SSLContext.getDefault();
			// HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
			return sc;
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException(e);
		}
	}

	private SslContextFactory createSSLContextFactory(HttpClientRequest request) {
		SslContextFactory sslFactory = new SslContextFactory.Client();
		if (request.getTransportSecurity() != null) {
			try {
				TransportSecurity ts = request.getTransportSecurity();
				// Enable/Disable the validation of the server host name at the
				// TLS level.
				sslFactory.setTrustAll(ts.isTrustAll());
				if (!isEmpty(ts.getThrustStoreURL())) {
					sslFactory.setTrustStorePath(ts.getThrustStoreURL());
					sslFactory.setTrustStorePassword(ts.getThrustStorePassword());
					sslFactory.setTrustStoreType(ts.getThrustStoreType());
				}
				if (!isEmpty(ts.getKeyStoreURL())) {
					sslFactory.setKeyStorePath(ts.getKeyStoreURL());
					sslFactory.setKeyStorePassword(ts.getKeyStorePassword());
					sslFactory.setKeyStoreType(ts.getKeyStoreType());
				}
				if (ts.getTLSEnabledProtocol() != null && ts.getTLSEnabledProtocol().size() > 0) {
					String[] ps = ts.getTLSEnabledProtocol().toArray(new String[0]);
					sslFactory.setIncludeProtocols(ps);
				}
				if (ts.getTLSDisabledProtocol() != null && ts.getTLSDisabledProtocol().size() > 0) {
					String[] ps = ts.getTLSDisabledProtocol().toArray(new String[0]);
					sslFactory.setExcludeProtocols(ps);
				}
				if (ts.getTLSEnabledCipher() != null && ts.getTLSEnabledCipher().size() > 0) {
					String[] cs = ts.getTLSEnabledCipher().toArray(new String[0]);
					sslFactory.setIncludeCipherSuites(cs);
				}
				if (ts.getTLSDisabledCipher() != null && ts.getTLSDisabledCipher().size() > 0) {
					String[] cs = ts.getTLSDisabledCipher().toArray(new String[0]);
					sslFactory.setExcludeCipherSuites(cs);
				}
				if (ts.isTrustAll()) {
					// sslFactory.setEndpointIdentificationAlgorithm(null);
					HostnameVerifier allHostsValid = new HostnameVerifier() {
						public boolean verify(String hostname, SSLSession session) {
							return true;
						}
					};
					// HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
					sslFactory.setHostnameVerifier(allHostsValid);
					sslFactory.setTrustAll(true);
				}
				// sslFactory.setNeedClientAuth(false);
				// sslFactory.setEnableCRLDP(false);
				// sslFactory.setEnableOCSP(false);
				// sslFactory.setRenegotiationAllowed(true);
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		} else {
			SSLContext sc = getDefaultSSLContext();
			sslFactory.setSslContext(sc);
		}
		return sslFactory;

	}

	protected void createHttpClient() throws Exception {
		HttpClientRequest request = castRequest();
		RequestSettings settings = request.getRequestSettings();

		QueuedThreadPool clientThreads = new QueuedThreadPool(settings.getMaxTotalConnections(), settings.getMaxConnectionsPerHost());
		clientThreads.setName("HttpRequestClient");
		clientThreads.setLowThreadsThreshold(settings.getMaxConnectionsPerHost());
		clientThreads.setMaxThreads(settings.getMaxTotalConnections());

		SslContextFactory sslcf = createSSLContextFactory(request);
		httpClient = new HttpClient(sslcf);
		httpClient.setFollowRedirects(settings.isFollowRedirect());

		SslHandshakeListener listener = new SslHandshakeListener() {
			@Override
			public void handshakeSucceeded(Event event) throws SSLException {
				SSLEngine sslEngine = event.getSSLEngine();
				LOGGER.info("TLS handshake successful to {}", sslEngine.getPeerHost());
			}

			@Override
			public void handshakeFailed(Event event, Throwable failure) {
				SSLEngine sslEngine = event.getSSLEngine();
				LOGGER.error("TLS handshake failure to {}", sslEngine.getPeerHost(), failure);
			}
		};
		httpClient.addBean(listener);

		// httpClient.setMaxConnectionsPerDestination(0);
		// httpClient.setIdleTimeout(30000);
		// httpClient.setConnectTimeout(30000);
		// httpClient.setTCPNoDelay(false);
		// httpClient.setMaxRedirects(0);
		// httpClient.setRequestBufferSize(8192);
		// httpClient.setResponseBufferSize(8192);

		AuthenticationStore authStore = httpClient.getAuthenticationStore();
		URI uri = new URI(request.getBaseURL());
		if (request.getBasicAuthentication() != null) {
			BasicAuthentication basicAuthentication = new BasicAuthentication(uri, request.getBasicAuthentication().getAuthenticationRealm(), request.getBasicAuthentication().getUserName(),
					request.getBasicAuthentication().getPassword());
			if (request.getBasicAuthentication().isNonPreemptive()) {
				authStore.addAuthentication(basicAuthentication);
			} else {
				authStore.addAuthenticationResult(new BasicAuthentication.BasicResult(uri, request.getBasicAuthentication().getUserName(), request.getBasicAuthentication().getPassword()));
			}
		}
		if (request.getHttpProxy() != null) {
			ProxyConfiguration proxyConfig = httpClient.getProxyConfiguration();
			URI proxyURI = new URI(request.getHttpProxy().getProxyURL());
			HttpProxy proxy = new HttpProxy(proxyURI.getHost(), proxyURI.getPort());
			if (proxyConfig == null) {
				proxyConfig = new ProxyConfiguration();
			}
			proxyConfig.getProxies().add(proxy);
			if (request.getHttpProxy().getUserName() != null) {
				authStore.addAuthentication(new BasicAuthentication(proxyURI, request.getHttpProxy().getProxyURL(), request.getHttpProxy().getUserName(), request.getHttpProxy().getPassword()));
				if (request.getBasicAuthentication() != null) {
					authStore.addAuthentication(new DigestAuthentication(uri, uri.toString(), request.getBasicAuthentication().getUserName(), request.getBasicAuthentication().getPassword()));
				}
			}
		}
		httpClient.setExecutor(clientThreads);
		httpClient.start();
	}

	protected void stopHttpClient() throws Exception {
		closeAllContentStreams();
		httpClient.stop();
	}

	private String getContentAsString(ContentProvider cp) throws Exception {
		String cs = null;
		if (cp.getContentBinary() != null && cp.getContentBinary().length > 0) {
			cs = new String(cp.getContentBinary());
		} else if (cp.getContentText() != null && cp.getContentText().length() > 0) {
			cs = cp.getContentText();
		} else if (cp.getContentFile() != null && cp.getContentFile().length() > 0) {
			cs = Files.readString(Path.of(cp.getContentFile()));
		} else if (cp.getContentDocumentId() != null && cp.getContentDocumentId().length() > 0) {
			if (castDocManager().hasDocument(jobID, cp.getContentDocumentId())) {
				if (!isEmpty(cp.getContentLayout())) {
					String docLayout = cp.getContentLayout().toLowerCase();
					cs = castDocManager().retrieveDocumentData(jobID, cp.getContentDocumentId(), docLayout);
					LOGGER.info("Fetched document with id:" + cp.getContentDocumentId() + ", layout:" + docLayout);
				} else {
					cs = castDocManager().retrieveDocumentDataExternal(jobID, cp.getContentDocumentId());
					LOGGER.info("Fetched document with id:" + cp.getContentDocumentId() + ", layout: external");
				}
			} else {
				LOGGER.warn("Document with id:" + cp.getContentDocumentId() + " could not be fetched");
				cs = "";
			}
		}
		return cs;
	}

	private InputStream getContentAsInputStream(ContentProvider cp) throws Exception {
		InputStream is = null;
		if (cp.getContentBinary() != null && cp.getContentBinary().length > 0) {
			is = new ByteArrayInputStream(cp.getContentBinary());
		} else if (cp.getContentText() != null && cp.getContentText().length() > 0) {
			is = new ByteArrayInputStream(cp.getContentText().getBytes("UTF-8"));
		} else if (cp.getContentFile() != null && cp.getContentFile().length() > 0) {
			is = new FileInputStream(cp.getContentFile());
		} else if (cp.getContentDocumentId() != null && cp.getContentDocumentId().length() > 0) {
			if (!castDocManager().hasDocument(jobID, cp.getContentDocumentId())) {
				LOGGER.error("Document with id:" + cp.getContentDocumentId() + " could not be fetched");
				throw new Exception("Document with id:" + cp.getContentDocumentId() + " could not be fetched");
			}
			String docLayout = DocumentConstants.DOC_DATA_LAYOUT_EXTERNAL;
			if (!isEmpty(cp.getContentLayout())) {
				docLayout = cp.getContentLayout().toLowerCase();
			}
			if (cp.getContentType() == null) {
				cp.setContentType(castDocManager().fetchDocument(jobID, cp.getContentDocumentId()).getDocumentMimeType());
			}			
			is = castDocManager().retrieveDocumentDataStream(getJobID(), cp.getContentDocumentId(), docLayout);
			LOGGER.debug("Fetched document stream with id:" + cp.getContentDocumentId() + ", layout:" + docLayout);
		}
		if (is != null) {
			this.inStreams.add(is);
		}
		return is;
	}

	private void closeAllContentStreams() {
		try {
			for (InputStream is : inStreams) {
				try {
					IO.close(is);
				} catch (Exception e) {
					// ignore
				}
			}
		} finally {
			inStreams.clear();
		}
	}

	private String getContentFileName(ContentProvider cp) throws Exception {
		String result = "attachment";
		if (cp.getContentName() != null && cp.getContentName().length() > 0) {
			result = cp.getContentName();
		} else if (cp.getContentBinary() != null && cp.getContentBinary().length > 0) {
			result = "bin_attachment";
		} else if (cp.getContentText() != null && cp.getContentText().length() > 0) {
			result = "text_attachment";
		} else if (cp.getContentFile() != null && cp.getContentFile().length() > 0) {
			File file = new File(cp.getContentFile());
			result = file.getName();
		} else if (cp.getContentDocumentId() != null && cp.getContentDocumentId().length() > 0) {
			Document doc = castDocManager().fetchDocument(jobID, cp.getContentDocumentId());
			if (doc != null) {
				result = doc.getDocumentName();
			} else {
				result = "document";
			}
		}
		return result;
	}

	private Request createHttpRequest() throws Exception {
		HttpClientRequest request = castRequest();
		String uriString = request.getBaseURL();
		if (request.getQueryString() != null && request.getQueryString().length() > 0) {
			uriString = uriString + "?" + request.getQueryString();
		}
		URI uri = new URI(uriString);
		Request req = httpClient.newRequest(uri).method(request.getHttpMethod().toUpperCase());
		// populate query params
		if (request.getQueryParamField() != null) {
			List<QueryParamField> qparams = request.getQueryParamField();
			for (QueryParamField qpf : qparams) {
				if (qpf.getFieldName() != null && qpf.getFieldValue() != null) {
					req.param(qpf.getFieldName(), qpf.getFieldValue());
				}
			}
		}
		// Authentication
		if (request.getBasicAuthentication() != null) {
			byte[] credentials = new String(request.getBasicAuthentication().getUserName() + ":" + request.getBasicAuthentication().getPassword()).getBytes(Charset.defaultCharset());
			String authorization = "Basic " + Base64.getEncoder().encodeToString(credentials);
			req.header(HttpHeader.AUTHORIZATION, authorization);
		}
		// Http Proxy
		if (request.getHttpProxy() != null && !request.getHttpProxy().isNonPreemptive() && request.getHttpProxy().getUserName() != null) {
			byte[] credentials = new String(request.getHttpProxy().getUserName() + ":" + request.getHttpProxy().getPassword()).getBytes(Charset.defaultCharset());
			String proxyAuthorization = Base64.getEncoder().encodeToString(credentials);
			req.header(HttpHeader.PROXY_AUTHORIZATION, proxyAuthorization);
		}
		// x-www-form-urlencoded: be carefull, this is will load fully into
		// memory
		if (request.getContentUrlEncFormField() != null && !request.getContentUrlEncFormField().isEmpty()) {
			Fields fields = new Fields();
			for (ContentProvider ff : request.getContentUrlEncFormField()) {
				fields.add(ff.getContentName(), getContentAsString(ff));
			}
			FormContentProvider formContent = new FormContentProvider(fields);
			req.content(formContent);
		}
		// Multipart form-fields
		if (request.getContentMultiPartFormField() != null && request.getContentMultiPartFormField().size() > 0) {
			MultiPartContentProvider multiPart = new MultiPartContentProvider();
			List<MultiPartFormField> mpffs = request.getContentMultiPartFormField();
			for (MultiPartFormField mpff : mpffs) {
				HttpFields fields = new HttpFields();
				List<TransportHeader> headers = mpff.getHeader();
				if (headers != null && !headers.isEmpty()) {
					for (TransportHeader hdr : headers) {
						fields.add(hdr.getName(), hdr.getValue());
					}
				}
				InputStream is = getContentAsInputStream(mpff.getFieldContent());
				if (is != null) {
					if ("file".equalsIgnoreCase(mpff.getFieldContent().getContentLayout())) {
						String fileName = getContentFileName(mpff.getFieldContent());
						multiPart.addFilePart(mpff.getFieldContent().getContentName(), fileName, new InputStreamContentProvider(is), fields);
					} else {
						multiPart.addFieldPart(mpff.getFieldContent().getContentName(), new InputStreamContentProvider(is), fields);
					}
				}
			}
			req.content(multiPart);
		}
		if (request.getContent() != null) {
			InputStream is = getContentAsInputStream(request.getContent());
			InputStreamContentProvider provider = new InputStreamContentProvider(is);
			req.content(provider);
		}

		if (request.getRequestHeaders() != null) {
			HttpHeaders hdrs = request.getRequestHeaders();
			if (!isEmpty(hdrs.getContentDisposition())) {
				req.getHeaders().add("Content-Disposition", hdrs.getContentDisposition());
			}
			if (!isEmpty(hdrs.getContentEncoding())) {
				req.getHeaders().add("Content-Encoding", hdrs.getContentEncoding());
			}
			if (!isEmpty(hdrs.getContentTransferEncoding())) {
				req.getHeaders().add("Transfer-Encoding", hdrs.getContentTransferEncoding());
			}
			if (!isEmpty(hdrs.getContentType())) {
				req.getHeaders().add("Content-Type", hdrs.getContentType());
			}
			if (hdrs.getTransportHeader() != null && !hdrs.getTransportHeader().isEmpty()) {
				for (TransportHeader hd : hdrs.getTransportHeader()) {
					req.getHeaders().add(hd.getName(), hd.getValue());
				}
			}
		}
		return req;
	}

	private HttpClientResponse createHttpClientResponse(Response response, InputStream responseStream) throws Exception {
		HttpClientResponse httpResponse = new HttpClientResponse();
		httpResponse.setStatusCode(Integer.toString(response.getStatus()));
		httpResponse.setStatusText(response.getReason());
		HttpHeaders rspHeaders = httpResponse.getResponseHeaders();
		String contentType = "";
		if (response.getHeaders() != null && response.getHeaders().size() > 0) {
			for (HttpField hf : response.getHeaders()) {
				TransportHeader th = new TransportHeader();
				th.setName(hf.getName());
				th.setValue(hf.getValue());
				rspHeaders.getTransportHeader().add(th);
				switch (hf.getName().toLowerCase()) {
					case "content-disposition" :
						rspHeaders.setContentDisposition(hf.getValue());
						break;
					case "content-encoding" :
						rspHeaders.setContentEncoding(hf.getValue());
						break;
					case "transfer-encoding" :
						rspHeaders.setContentTransferEncoding(hf.getValue());
						break;
					case "content-type" :
						contentType = hf.getValue();
						rspHeaders.setContentType(hf.getValue());
						break;
				}
			}
		}
		httpResponse.setResponseHeaders(rspHeaders);

		String contentTypeLower = contentType.toLowerCase();
		if (contentTypeLower.startsWith("multipart/form-data")) {
			httpResponse.setContentMultiPartFormField(createMultiPartFormResponse(contentType, responseStream));
		} else if (contentTypeLower.startsWith("application/x-www-form-urlencoded")) {
			httpResponse.setContentFormField(createContentFormResponse(contentType, responseStream));
		} else {
			httpResponse.setContent(createContentProviderResponse(contentType, responseStream));
		}
		return httpResponse;
	}

	private ContentProvider createContentProviderResponse(String contentType, InputStream responseStream) throws Exception {
		ResponseSettings rspSettings = castRequest().getResponseSettings();
		// DocumentEnvContext envContext = docManager.getDocumentEnvContext();
		String tmpDir = System.getProperty("java.io.tmpdir");

		ContentProvider cp = new ContentProvider();
		ContentLayout cl = rspSettings.getContentLayout();
		if (cl == null) {
			cl = new ContentLayout();
			cl.setContentLayout("string");
		}
		String layout = cl.getContentLayout();
		if (layout==null || layout.isEmpty()) {
			layout = "string";
		}		
		switch (layout.toLowerCase()) {
			case "document" :
				String[] docProps = new String[0];
				if (cl.getContentProperties() != null) {
					List<String> propList = new ArrayList<>();
					for (TransportHeader dp : cl.getContentProperties()) {
						propList.add(DocumentConstants.CATEGORY + DocumentConstants.PROP_CATEGORY_SEP + dp.getName() + DocumentConstants.PROP_VALUE_SEP + dp.getValue());
					}
					docProps = propList.toArray(new String[0]);
				}
				try (InputStream is = responseStream) {
					String docID = castDocManager().createDocument(jobID, is, docProps);
					cp.setContentDocumentId(docID);
				}
				break;
			case "binary" :
				try (InputStream is = responseStream) {
					cp.setContentBinary(IO.readBytes(is));
				}
				break;
			case "file" :
				File outputFile = null;
				if (cl.hasContentProperty("FileFullpath")) {
					String fileFullPath = cl.findContentProperty("FileFullPath").getValue();
					outputFile = new File(fileFullPath);
				} else {
					outputFile = File.createTempFile("httprsp", "dat", new File(tmpDir));
				}
				try (InputStream is = responseStream; FileOutputStream fos = new FileOutputStream(outputFile)) {
					IO.copy(is, fos);
				}
				cp.setContentFile(outputFile.getAbsolutePath());
				break;
			case "string" :
			default :
				try (InputStream is = responseStream) {
					cp.setContentText(IO.toString(is));
				}
				break;
		}

		return cp;
	}

	private List<MultiPartFormField> createMultiPartFormResponse(String contentType, InputStream responseStream) throws Exception {
		ResponseSettings rspSettings = castRequest().getResponseSettings();
		DocumentEnvContext envContext = castDocManager().getDocumentEnvContext();
		List<MultiPartFormField> mparts = new ArrayList<>();
		long maxFileSize = -1L;
		long maxRequestSize = -1L;

		int fileSizeThreshold = Long.valueOf(envContext.getDiskoverflowLimitBytes()).intValue();
		String tmpDir = System.getProperty("java.io.tmpdir");
		MultipartConfigElement mce = new MultipartConfigElement(tmpDir, maxFileSize, maxRequestSize, fileSizeThreshold);
		MultiPartFormInputStream mpfis = new MultiPartFormInputStream(responseStream, contentType, mce, new File(tmpDir));
		mpfis.setWriteFilesWithFilenames(true);
		try {
			for (Part p : mpfis.getParts()) {
				MultiPartFormInputStream.MultiPart cmp = (MultiPartFormInputStream.MultiPart) p;
				MultiPartFormField mp = new MultiPartFormField();
				String fieldContentType = null;
				List<TransportHeader> mhlist = new ArrayList<>();
				for (String hn : p.getHeaderNames()) {
					String hv = p.getHeader(hn);
					TransportHeader th = new TransportHeader();
					th.setName(hn);
					th.setValue(hv);
					th.setType("string");
					if (hn.toLowerCase().equals("content-type")) {
						fieldContentType = hv;
					}
					mhlist.add(th);
				}
				mp.setHeader(mhlist);

				FormFieldPattern ffp = rspSettings.findMatchingFormFieldPattern(p.getName());
				if (ffp == null) {
					ffp = new FormFieldPattern();
					ContentLayout cl = new ContentLayout();
					if (p.getSubmittedFileName() != null) {
						cl.setContentLayout("document");
					} else {
						cl.setContentLayout("string");
					}
					ffp.setContentLayout(cl);
				}

				String layout = ffp.getContentLayout().getContentLayout();
				ContentProvider cp = new ContentProvider();
				cp.setContentName(p.getName());
				cp.setContentType(fieldContentType);
				cp.setContentLayout(ffp.getContentLayout().getContentLayout());
				switch (layout.toLowerCase()) {
					case "document" :
						String[] docProps = new String[0];
						if (ffp.getContentLayout().getContentProperties() != null) {
							List<String> propList = new ArrayList<>();
							if (p.getSubmittedFileName() != null) {
								propList.add(DocumentConstants.CATEGORY + DocumentConstants.PROP_CATEGORY_SEP + DocumentConstants.DOCUMENT_NAME + DocumentConstants.PROP_VALUE_SEP
										+ p.getSubmittedFileName());
							}
							for (TransportHeader dp : ffp.getContentLayout().getContentProperties()) {
								propList.add(DocumentConstants.CATEGORY + DocumentConstants.PROP_CATEGORY_SEP + dp.getName() + DocumentConstants.PROP_VALUE_SEP + dp.getValue());
							}
							docProps = propList.toArray(new String[0]);
						}
						try (InputStream is = cmp.getInputStream()) {
							String docID = castDocManager().createDocument(jobID, is, docProps);
							cp.setContentDocumentId(docID);
						}
						break;
					case "binary" :
						try (InputStream is = cmp.getInputStream()) {
							cp.setContentBinary(IO.readBytes(is));
						}
						break;
					case "file" :
						File outputFile = null;
						if (ffp.getContentLayout().hasContentProperty("FileFullpath")) {
							String fileFullPath = ffp.getContentLayout().findContentProperty("FileFullPath").getValue();
							outputFile = new File(fileFullPath);
						} else if (!isEmpty(p.getSubmittedFileName())) {
							outputFile = File.createTempFile(p.getSubmittedFileName(), "dat", new File(tmpDir));
						} else {
							outputFile = File.createTempFile(p.getName(), "dat", new File(tmpDir));
						}
						try (InputStream is = cmp.getInputStream(); FileOutputStream fos = new FileOutputStream(outputFile)) {
							IO.copy(is, fos);
						}
						cp.setContentFile(outputFile.getAbsolutePath());
						break;
					case "string" :
					default :
						try (InputStream is = cmp.getInputStream()) {
							cp.setContentText(IO.toString(is));
						}
						break;
				}
				mp.setFieldContent(cp);
				mparts.add(mp);
			}
		} finally {
			try {
				mpfis.deleteParts();
			} catch (Exception e) {
				// ignore
			}
		}
		return mparts;
	}

	private List<ContentProvider> createContentFormResponse(String contentType, InputStream responseStream) throws Exception {
		ResponseSettings rspSettings = castRequest().getResponseSettings();
		DocumentEnvContext envContext = castDocManager().getDocumentEnvContext();
		List<ContentProvider> fparts = new ArrayList<>();
		FormUrlEncodedInputStream feis = new FormUrlEncodedInputStream(responseStream).withOverflowDirectory(new File(envContext.getOverflowlocation())).withOverflowPrefix("formurl")
				.withOverflowSuffix("dat").withOverflowThreshold(Long.valueOf(envContext.getDiskoverflowLimitBytes()).intValue());
		for (FormPart p : feis.getParts()) {
			FormFieldPattern ffp = rspSettings.findMatchingFormFieldPattern(p.getName());
			if (ffp == null) {
				ffp = new FormFieldPattern();
				ContentLayout cl = new ContentLayout();
				cl.setContentLayout("string");
				ffp.setContentLayout(cl);
			}
			String layout = ffp.getContentLayout().getContentLayout();
			ContentProvider cp = new ContentProvider();
			cp.setContentName(p.getName());
			if (ffp.getContentLayout().hasContentProperty("ContentType")) {
				cp.setContentType(ffp.getContentLayout().findContentProperty("ContentType").getValue());
			} else {
				cp.setContentType("plain/text");
			}

			cp.setContentLayout(ffp.getContentLayout().getContentLayout());
			switch (layout.toLowerCase()) {
				case "document" :
					String[] docProps = new String[0];
					if (ffp.getContentLayout().getContentProperties() != null) {
						List<String> propList = new ArrayList<>();
						for (TransportHeader dp : ffp.getContentLayout().getContentProperties()) {
							propList.add(DocumentConstants.CATEGORY + DocumentConstants.PROP_CATEGORY_SEP + dp.getName() + DocumentConstants.PROP_VALUE_SEP + dp.getValue());
						}
						docProps = propList.toArray(new String[0]);
					}
					try (InputStream is = p.getInputStream()) {
						String docID = castDocManager().createDocument(jobID, is, docProps);
						cp.setContentDocumentId(docID);
					}
					break;
				case "binary" :
					try (InputStream is = p.getInputStream()) {
						cp.setContentBinary(IO.readBytes(is));
					}
					break;
				case "file" :
					File outputFile = null;
					if (ffp.getContentLayout().hasContentProperty("FileFullpath")) {
						String fileFullPath = ffp.getContentLayout().findContentProperty("FileFullPath").getValue();
						outputFile = new File(fileFullPath);
					} else {
						String tmpDir = System.getProperty("java.io.tmpdir");
						outputFile = File.createTempFile(p.getName(), "dat", new File(tmpDir));
					}
					try (InputStream is = p.getInputStream(); FileOutputStream fos = new FileOutputStream(outputFile)) {
						IO.copy(is, fos);
					}
					cp.setContentFile(outputFile.getAbsolutePath());
					break;
				case "string" :
				default :
					try (InputStream is = p.getInputStream()) {
						cp.setContentText(IO.toString(is));
					}
					break;
			}
			fparts.add(cp);
		}
		return fparts;
	}

	public void invoke() {
		try {
			createHttpClient();
			try {
				Request req = createHttpRequest();
				RequestSettings settings = castRequest().getRequestSettings();
				InputStreamResponseListener streamResponseListener = new InputStreamResponseListener();
				req.send(streamResponseListener);
				Response response = streamResponseListener.get(settings.getConnectionTimeoutMS() + settings.getRequestTimeoutMS(), TimeUnit.MILLISECONDS);
				setSuccess(true);
				setResponse(createHttpClientResponse(response, streamResponseListener.getInputStream()));
				setFault(null);
			} finally {
				stopHttpClient();
			}

		} catch (Exception e) {
			LOGGER.error("HTTPClient returned error:" + e, e);
			setSuccess(false);
			setResponse(null);
			setFault(HttpClientFault.getInstance(e));
		}
	}

	public Object getDocManager() {
		return docManager;
	}

	public void setDocManager(Object val) {
		docManager = val;
	}

	public Object getRequest() {
		return request;
	}

	public void setRequest(Object val) {
		request = val;
	}

	public String getJobID() {
		return jobID;
	}

	public void setJobID(String val) {
		jobID = val;
	}

	public Object getResponse() {
		return response;
	}

	public void setResponse(Object val) {
		response = val;
	}

	public Object getFault() {
		return fault;
	}

	public void setFault(Object val) {
		fault = val;
	}

	public boolean isSuccess() {
		return success;
	}

	public void setSuccess(boolean val) {
		success = val;
	}

}
