package com.ceva.eai.bwce.generic.cfw.http;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.servlet.MultipartConfigElement;
import javax.servlet.http.Part;

import org.apache.commons.io.IOUtils;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.HttpResponse;
import org.apache.http.HttpVersion;
import org.apache.http.NameValuePair;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.Credentials;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.HttpRequestRetryHandler;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpEntityEnclosingRequestBase;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpHead;
import org.apache.http.client.methods.HttpOptions;
import org.apache.http.client.methods.HttpPatch;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.client.methods.HttpTrace;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.HttpClientConnectionManager;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.AbstractHttpEntity;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.InputStreamEntity;
import org.apache.http.entity.mime.FormBodyPartBuilder;
import org.apache.http.entity.mime.HttpMultipartMode;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.entity.mime.content.InputStreamBody;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.DefaultHttpRequestRetryHandler;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.StandardHttpRequestRetryHandler;
import org.apache.http.impl.conn.BasicHttpClientConnectionManager;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.protocol.HttpContext;
import org.apache.http.protocol.HttpCoreContext;
import org.eclipse.jetty.http.MultiPartFormInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.http.FormUrlEncodedInputStream.FormPart;
import com.ceva.eai.bwce.generic.cfw.model.Document;
import com.ceva.eai.bwce.generic.cfw.model.DocumentConstants;
import com.ceva.eai.bwce.generic.cfw.model.DocumentEnvContext;
import com.ceva.eai.bwce.generic.cfw.model.DocumentManagedFactory;
import com.tibco.bw.palette.shared.java.BWActivityContext;
import com.tibco.bw.runtime.ActivityContext;

public class HttpApacheComponentsClient implements HttpClientInterface {
	private final Logger LOGGER = LoggerFactory.getLogger(getClass().getName());
	private ActivityContext<?> context;
	private CloseableHttpClient httpClient;
	private SSLConnectionSocketFactory sslConnectionSocketFactory;
	private List<InputStream> inStreams = new ArrayList<>();
	protected Object docManager = null;
	protected Object request = null;
	protected String jobID = "";
	protected Object response = null;
	protected Object fault = null;
	protected boolean success = false;

	private static final Set<String> SINGLETON_HEADERS = Set.of("content-length", "content-type", "transfer-encoding",
			"host", "connection", "upgrade", "authorization", "expect", "date", "trailer", "via", "cookie");

    private boolean isSingletonRequestHeader(String headerName) {
        return SINGLETON_HEADERS.contains(headerName.toLowerCase());
    }
    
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

	private SSLConnectionSocketFactory createSSLConnectionSocketFactory() {
		if (sslConnectionSocketFactory == null) {

			HttpClientRequest request = castRequest();
			SslConfigurator sslConfig = SslConfigurator.newInstance();

			if (request.getTransportSecurity() != null) {
				TransportSecurity ts = request.getTransportSecurity();
				if (!isEmpty(ts.getThrustStoreURL())) {
					sslConfig.trustStoreFile(ts.getThrustStoreURL());
					sslConfig.trustStorePassword(ts.getThrustStorePassword());
					sslConfig.trustStoreType(ts.getThrustStoreType());
				}
				if (!isEmpty(ts.getKeyStoreURL())) {
					sslConfig.keyStoreFile(ts.getKeyStoreURL());
					sslConfig.keyStorePassword(ts.getKeyStorePassword());
					sslConfig.keyStoreType(ts.getKeyStoreType());
				}
				if (ts.getTLSEnabledProtocol() != null) {
					sslConfig.setIncludeProtocols(ts.getTLSEnabledProtocol().toArray(new String[0]));
				}
				if (ts.getTLSDisabledProtocol() != null) {
					sslConfig.addExcludeProtocols(ts.getTLSDisabledProtocol().toArray(new String[0]));
				}
				if (ts.getTLSEnabledCipher() != null) {
					sslConfig.setIncludeCipherSuites(ts.getTLSEnabledCipher().toArray(new String[0]));
				}
				if (ts.getTLSDisabledCipher() != null) {
					sslConfig.addExcludeCipherSuites(ts.getTLSDisabledCipher().toArray(new String[0]));
				}
			}
			sslConnectionSocketFactory = new SSLConnectionSocketFactory(sslConfig.createSSLContext(),
					sslConfig.getSelectedProtocols(), sslConfig.getSelectedCipherSuites(),
					NoopHostnameVerifier.INSTANCE);
		}
		return sslConnectionSocketFactory;
	}

	protected HttpClientConnectionManager createConnectionManager() {
		HttpClientRequest request = castRequest();
		RequestSettings settings = request.getRequestSettings();

		// TO DO : SslContextFactory sslcf = createSSLContextFactory(request);
		// Trust own CA and all self-signed certs

		HttpClientConnectionManager connectionManager = null;
		SSLConnectionSocketFactory sslSocketFactory = createSSLConnectionSocketFactory();
		Registry<ConnectionSocketFactory> socketFactoryRegistry = RegistryBuilder.<ConnectionSocketFactory>create()
				.register("http", PlainConnectionSocketFactory.getSocketFactory()).register("https", sslSocketFactory)
				.build();

		if (settings.isUseSingleThreadConnectionManager()) {
			connectionManager = new BasicHttpClientConnectionManager(socketFactoryRegistry);
		} else {
			connectionManager = new PoolingHttpClientConnectionManager(socketFactoryRegistry);
			PoolingHttpClientConnectionManager poolingHttpClientConnectionManager = (PoolingHttpClientConnectionManager) connectionManager;
			poolingHttpClientConnectionManager.setDefaultMaxPerRoute(settings.getMaxConnectionsPerHost());
			poolingHttpClientConnectionManager.setMaxTotal(settings.getMaxTotalConnections());
		}

		return connectionManager;

	}

	protected void createHttpClient() throws Exception {
		HttpClientRequest request = castRequest();
		RequestSettings settings = request.getRequestSettings();

		HttpClientBuilder builder = HttpClientBuilder.create();
		builder.setConnectionManager(createConnectionManager());
		builder.setSSLSocketFactory(createSSLConnectionSocketFactory());
		// if (settings.isDisableConnectionState()) {
		// builder.disableConnectionState();
		// }
		if (!settings.isFollowRedirect()) {
			builder.disableRedirectHandling();
		}

		CredentialsProvider credProvider = null;
		if (request.getBasicAuthentication() != null) {
			BasicCredentialsProvider basicCredentialsProvider;
			Credentials creds = new UsernamePasswordCredentials(request.getBasicAuthentication().getUserName(),
					request.getBasicAuthentication().getPassword());
			basicCredentialsProvider = new BasicCredentialsProvider();
			basicCredentialsProvider.setCredentials(AuthScope.ANY, creds);
			credProvider = basicCredentialsProvider;
		}
		if (request.getHttpProxy() != null) {
			URI proxyURI = new URI(request.getHttpProxy().getProxyURL());
			HttpHost proxyConfig = new HttpHost(proxyURI.getHost(), proxyURI.getPort());
			builder.setProxy(proxyConfig);
			if (request.getHttpProxy().getUserName() != null) {
				UsernamePasswordCredentials proxyCredentials = new UsernamePasswordCredentials(
						request.getHttpProxy().getUserName(), request.getHttpProxy().getPassword());
				if (credProvider == null) {
					credProvider = new BasicCredentialsProvider();
					credProvider.setCredentials(new AuthScope(proxyConfig), proxyCredentials);
				} else {
					credProvider.setCredentials(new AuthScope(proxyConfig), proxyCredentials);
				}
			}
		}
		if (credProvider != null) {
			builder.setDefaultCredentialsProvider(credProvider);
		}
		RequestConfig.Builder requestConfigBuilder = RequestConfig.custom();
		if (settings.getConnectionTimeoutMS() > 0) {
			requestConfigBuilder.setConnectTimeout(settings.getConnectionTimeoutMS());
		}
		builder.setDefaultRequestConfig(requestConfigBuilder.build());

		builder.setRetryHandler(new ExponentialBackoffRetryHandler());
		httpClient = builder.build();
	}

	protected void stopHttpClient() throws Exception {
		closeAllContentStreams();
		if (httpClient != null) {
			httpClient.close();
		}
	}

	private Set<Integer> toIntegerSet(List<String> strings) {
		return strings.stream().map(s -> {
			try {
				return Integer.valueOf(s);
			} catch (NumberFormatException e) {
				return null; // or log the issue if needed
			}
		}).filter(Objects::nonNull).collect(Collectors.toSet());
	}

	protected HttpRequestRetryHandler getRetryHandler() {
		HttpRequestRetryHandler retryHandler = null;
		if (castRequest() != null && castRequest().getRequestSettings() != null
				&& castRequest().getRequestSettings().getRetryPolicy() != null) {
			TransportRetryPolicy _retryPolicy = castRequest().getRequestSettings().getRetryPolicy();
			TransportRetryPolicy.RetryPolicyAlgorithm retryMethod = _retryPolicy.policyAlgorithm();
			switch (retryMethod) {
			case BACKOFF:
				int maxRetries = Integer.parseInt(_retryPolicy.returnSingleValueArgByName("maxRetries", "3"));
				int baseDelayMS = Integer.parseInt(_retryPolicy.returnSingleValueArgByName("baseDelayMS", "1000"));
				Set<Integer> retryableCodes = toIntegerSet(
						_retryPolicy.returnValuesArgByName("retryableCodes", Collections.emptyList()));
				retryHandler = new ExponentialBackoffRetryHandler().withMaxRetries(maxRetries)
						.withBaseDelayMS(baseDelayMS).withRetryableHttpCodes(retryableCodes);
				break;
			case GENERIC:
				int retryCount = Integer.parseInt(_retryPolicy.returnSingleValueArgByName("maxRetries", "3"));
				boolean retryEnabled = Boolean
						.parseBoolean(_retryPolicy.returnSingleValueArgByName("retryEnabled", "true"));
				retryHandler = new StandardHttpRequestRetryHandler(retryCount, retryEnabled);
				break;
			case DEFAULT:
			default:
				// Create the request retry handler using the following list of non-retriable
				// IOException classes:
				// InterruptedIOException UnknownHostException ConnectException SSLException
				int retryDefCount = Integer.parseInt(_retryPolicy.returnSingleValueArgByName("maxRetries", "3"));
				boolean retryDefEnabled = Boolean
						.parseBoolean(_retryPolicy.returnSingleValueArgByName("retryEnabled", "true"));
				retryHandler = new DefaultHttpRequestRetryHandler(retryDefCount, retryDefEnabled);
			}
		}
		return retryHandler;
	}

	private class ExponentialBackoffRetryHandler implements HttpRequestRetryHandler {
		private final int DEFAULT_MAX_RETRIES = 3;
		private final int DEFAULT_BASE_DELAY_MS = 1000;
		private int maxRetries = DEFAULT_MAX_RETRIES;
		private int baseDelayMs = DEFAULT_BASE_DELAY_MS;
		private Set<Integer> retryableStatusCodes = new HashSet<>(Set.of(408, 429, 500, 502, 503, 504));

		public ExponentialBackoffRetryHandler withMaxRetries(int maxRetries) {
			this.maxRetries = maxRetries;
			return this;
		}

		public ExponentialBackoffRetryHandler withBaseDelayMS(int delayMS) {
			this.baseDelayMs = delayMS;
			return this;
		}

		public ExponentialBackoffRetryHandler withRetryableHttpCodes(Set<Integer> httpCodes) {
			this.retryableStatusCodes.addAll(httpCodes);
			return this;
		}

		@Override
		public boolean retryRequest(IOException exception, int executionCount, HttpContext context) {
			if (executionCount > maxRetries) {
				return false;
			}

			if (isRetryableException(exception)) {
				sleepBackoff(executionCount);
				return true;
			}

			HttpResponse previousResponse = (HttpResponse) context.getAttribute(HttpCoreContext.HTTP_RESPONSE);
			if (previousResponse != null) {
				int statusCode = previousResponse.getStatusLine().getStatusCode();
				if (retryableStatusCodes.contains(statusCode)) {
					sleepBackoff(executionCount);
					return true;
				}
			}

			return false;
		}

		private boolean isRetryableException(IOException e) {
			return e instanceof SocketTimeoutException || e instanceof ConnectException
					|| e instanceof UnknownHostException || e instanceof NoRouteToHostException;
		}

		private void sleepBackoff(int attempt) {
			long delay = computeBackoff(attempt);
			try {
				LOGGER.info("Retrying in {} ms (attempt {})", delay, attempt);
				Thread.sleep(delay);
			} catch (InterruptedException ignored) {
			}
		}

		private long computeBackoff(int attempt) {
			long exp = (long) (baseDelayMs * Math.pow(2, attempt - 1));
			long jitter = (long) (Math.random() * baseDelayMs);
			return Math.min(30_000, exp + jitter);
		}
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

	protected class InputStreamWrapper {
		private final InputStream inputStream;
		private long contentLength;
		private String contentType;

		public InputStreamWrapper(InputStream is, long contentLength) {
			this.inputStream = is;
			this.contentLength = contentLength;
		}

		public long getContentLength() {
			return contentLength;
		}

		public InputStream getInputStream() {
			return inputStream;
		}

		public void setContentType(String contentType) {
			this.contentType = contentType;
		}

		public String getContentType() {
			return contentType;
		}

	}

	private InputStreamWrapper getContentAsInputStream(ContentProvider cp) throws Exception {
		InputStreamWrapper streamWrapper = null;
		if (cp.getContentBinary() != null && cp.getContentBinary().length > 0) {
			InputStream is = new ByteArrayInputStream(cp.getContentBinary());
			streamWrapper = new InputStreamWrapper(is, cp.getContentBinary().length);
		} else if (cp.getContentText() != null && cp.getContentText().length() > 0) {
			byte[] content = cp.getContentText().getBytes("UTF-8");
			InputStream is = new ByteArrayInputStream(content);
			streamWrapper = new InputStreamWrapper(is, content.length);
		} else if (cp.getContentFile() != null && cp.getContentFile().length() > 0) {
			InputStream is = new FileInputStream(cp.getContentFile());
			streamWrapper = new InputStreamWrapper(is, cp.getContentFile().length());
		} else if (cp.getContentDocumentId() != null && cp.getContentDocumentId().length() > 0) {
			if (!castDocManager().hasDocument(jobID, cp.getContentDocumentId())) {
				LOGGER.error("Document with id:" + cp.getContentDocumentId() + " could not be fetched");
				throw new Exception("Document with id:" + cp.getContentDocumentId() + " could not be fetched");
			}
			Document doc = castDocManager().fetchDocument(jobID, cp.getContentDocumentId());
			String docLayout = DocumentConstants.DOC_DATA_LAYOUT_EXTERNAL;
			if (!isEmpty(cp.getContentLayout())) {
				docLayout = cp.getContentLayout().toLowerCase();
			}
			
			if (DocumentConstants.DOC_DATA_LAYOUT_INTERNAL.equalsIgnoreCase(docLayout)) {
				if (doc.isBase64()) {
					docLayout = DocumentConstants.DOC_DATA_LAYOUT_INTERNAL_BASE64;
				}
			}
			LOGGER.debug("Using {} doclayout for sending document with id:{} and content-type:{}", docLayout, doc.getDocumentID(), doc.getDocumentMimeType());
			
			if (cp.getContentType() == null) {
				cp.setContentType(doc.getDocumentMimeType());
			}

			long contentLength = -1;
			HttpClientRequest request = castRequest();
			if (request.getRequestSettings() != null) {
				if (request.getRequestSettings().isDisableChunking()) {
					contentLength = castDocManager().retrieveDocumentDataStreamSize(getJobID(), cp.getContentDocumentId(), docLayout);
				}
			}
			InputStream is = castDocManager().retrieveDocumentDataStream(getJobID(), cp.getContentDocumentId(), docLayout);
			streamWrapper = new InputStreamWrapper(is, contentLength);
			streamWrapper.setContentType(!isEmpty(cp.getContentType()) ? cp.getContentType() : doc.getDocumentMimeType());

			LOGGER.debug("Fetched document stream with id:" + cp.getContentDocumentId() + ", layout:" + docLayout);
		}
		if (streamWrapper != null) {
			this.inStreams.add(streamWrapper.getInputStream());
		}
		return streamWrapper;
	}

	private void closeAllContentStreams() {
		try {
			for (InputStream is : inStreams) {
				try {
					IOUtils.closeQuietly(is);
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

	private HttpRequestBase createHttpRequest() throws Exception {

		HttpClientRequest request = castRequest();
		String uriString = request.getBaseURL();
		if (request.getQueryString() != null && request.getQueryString().length() > 0) {
			uriString = uriString + "?" + request.getQueryString();
		}
		HttpRequestBase httpRequest = null;
		URI uri = new URI(uriString);
		switch (request.getHttpMethod().toUpperCase()) {
		case "POST":
			httpRequest = new HttpPost(uri);
			break;
		case "GET":
			httpRequest = new HttpGet(uri);
			break;
		case "PUT":
			httpRequest = new HttpPut(uri);
			break;
		case "HEAD":
			httpRequest = new HttpHead(uri);
			break;
		case "DELETE":
			httpRequest = new HttpDelete(uri);
			break;
		case "OPTIONS":
			httpRequest = new HttpOptions(uri);
			break;
		case "PATCH":
			httpRequest = new HttpPatch(uri);
			break;
		case "TRACE":
			httpRequest = new HttpTrace(uri);
			break;
		default:
			httpRequest = new HttpGet(uri);
			break;
		}
		String httpVersion = "1.1";

		if (request.getRequestSettings().getHttpVersion() != null) {
			httpVersion = request.getRequestSettings().getHttpVersion();
		}
		switch (httpVersion) {
		case "0.9":
			httpRequest.setProtocolVersion(HttpVersion.HTTP_0_9);
			LOGGER.debug("*** Setting HTTP version to 0.9");
			break;
		case "1.0":
			httpRequest.setProtocolVersion(HttpVersion.HTTP_1_0);
			LOGGER.debug("*** Setting HTTP version to 1.0");
			break;
		case "1.1":
		default:
			httpRequest.setProtocolVersion(HttpVersion.HTTP_1_1);
			LOGGER.debug("*** Setting HTTP version to 1.1");
			break;
		}
		if (request.getQueryParamField() != null) {
			List<NameValuePair> nameValuePairs = new ArrayList<>();
			List<QueryParamField> qparams = request.getQueryParamField();
			for (QueryParamField qpf : qparams) {
				if (qpf.getFieldName() != null && qpf.getFieldValue() != null) {
					NameValuePair nvp = new BasicNameValuePair(qpf.getFieldName(), qpf.getFieldValue());
					nameValuePairs.add(nvp);
				}
			}
			URI uriWithParams = new URIBuilder(httpRequest.getURI()).addParameters(nameValuePairs).build();
			httpRequest.setURI(uriWithParams);
		}

		// Authentication
		if (request.getBasicAuthentication() != null) {
			byte[] credentials = new String(request.getBasicAuthentication().getUserName() + ":"
					+ request.getBasicAuthentication().getPassword()).getBytes(Charset.defaultCharset());
			String realm = "Basic";
			if (request.getBasicAuthentication().getAuthenticationRealm() != null
					&& !request.getBasicAuthentication().getAuthenticationRealm().isEmpty()) {
				realm = request.getBasicAuthentication().getAuthenticationRealm();
			}
			String authorization = realm + " " + Base64.getEncoder().encodeToString(credentials);
			httpRequest.setHeader("Authorization", authorization);
		}
		// Http Proxy
		if (request.getHttpProxy() != null && !request.getHttpProxy().isNonPreemptive()
				&& request.getHttpProxy().getUserName() != null) {
			byte[] credentials = new String(
					request.getHttpProxy().getUserName() + ":" + request.getHttpProxy().getPassword())
							.getBytes(Charset.defaultCharset());
			String proxyAuthorization = Base64.getEncoder().encodeToString(credentials);
			httpRequest.setHeader("Proxy-Authorization", proxyAuthorization);
		}
		// x-www-form-urlencoded: be carefull, this is will load fully into
		// memory
		if (request.getContentUrlEncFormField() != null && !request.getContentUrlEncFormField().isEmpty()) {
			if (httpRequest instanceof HttpEntityEnclosingRequestBase) {
				HttpEntityEnclosingRequestBase entityRequest = (HttpEntityEnclosingRequestBase) httpRequest;
				List<NameValuePair> nameValuePairs = new ArrayList<>();
				for (ContentProvider ff : request.getContentUrlEncFormField()) {
					NameValuePair nvp = new BasicNameValuePair(ff.getContentName(), getContentAsString(ff));
					nameValuePairs.add(nvp);
				}
				UrlEncodedFormEntity formEncodedEntity = new UrlEncodedFormEntity(nameValuePairs,
						StandardCharsets.UTF_8);
				formEncodedEntity.setChunked(!request.getRequestSettings().isDisableChunking());
				entityRequest.setEntity(formEncodedEntity);
			}
		}

		// Multipart form-fields
		if (request.getContentMultiPartFormField() != null && !request.getContentMultiPartFormField().isEmpty()) {
			if (httpRequest instanceof HttpEntityEnclosingRequestBase) {
				HttpEntityEnclosingRequestBase entityRequest = (HttpEntityEnclosingRequestBase) httpRequest;
				final MultipartEntityBuilder builder = MultipartEntityBuilder.create();
				builder.setMode(HttpMultipartMode.STRICT);
				List<MultiPartFormField> mpffs = request.getContentMultiPartFormField();
				for (MultiPartFormField mpff : mpffs) {
					FormBodyPartBuilder fbpb = FormBodyPartBuilder.create();
					List<TransportHeader> headers = mpff.getHeader();
					if (headers != null && !headers.isEmpty()) {
						for (TransportHeader hdr : headers) {
							fbpb.addField(hdr.getName(), hdr.getValue());
						}
					}
					InputStream is = getContentAsInputStream(mpff.getFieldContent()).getInputStream();
					if (is != null) {
						InputStreamBody isb = null;
						if ("file".equalsIgnoreCase(mpff.getFieldContent().getContentLayout())) {
							String fileName = getContentFileName(mpff.getFieldContent());
							isb = new InputStreamBody(is, ContentType.create(mpff.getFieldContent().getContentType()),
									fileName);
						} else {
							isb = new InputStreamBody(is, ContentType.create(mpff.getFieldContent().getContentType()));
						}
						fbpb.setBody(isb);
						fbpb.setName(mpff.getFieldContent().getContentName());
						builder.addPart(fbpb.build());
					}
				}
				entityRequest.setEntity(builder.build());
			}
		}
		if (request.getContent() != null) {
			if (httpRequest instanceof HttpEntityEnclosingRequestBase) {
				HttpEntityEnclosingRequestBase entityRequest = (HttpEntityEnclosingRequestBase) httpRequest;
				InputStreamWrapper streamWrapper = getContentAsInputStream(request.getContent());
				InputStreamEntity inputStreamEntity = new InputStreamEntity(streamWrapper.getInputStream(),
						streamWrapper.getContentLength(), ContentType.create(request.getContent().getContentType()));
				entityRequest.setEntity(inputStreamEntity);
			}
		}

		if (request.getRequestSettings() != null) {
			if (httpRequest instanceof HttpEntityEnclosingRequestBase) {
				HttpEntityEnclosingRequestBase entityRequest = (HttpEntityEnclosingRequestBase) httpRequest;
				if (entityRequest.getEntity() instanceof AbstractHttpEntity) {
					AbstractHttpEntity entity = (AbstractHttpEntity) entityRequest.getEntity();
					entity.setChunked(!request.getRequestSettings().isDisableChunking());
					LOGGER.debug("*** Disabled chunking :" + request.getRequestSettings().isDisableChunking());
				}
			}
		}

		if (request.getRequestHeaders() != null) {
			HttpHeaders hdrs = request.getRequestHeaders();
			if (!isEmpty(hdrs.getContentDisposition())) {
				httpRequest.setHeader("Content-Disposition", hdrs.getContentDisposition());
			}
			if (!isEmpty(hdrs.getContentEncoding())) {
				httpRequest.setHeader("Content-Encoding", hdrs.getContentEncoding());
			}
			if (!isEmpty(hdrs.getContentTransferEncoding())) {
				httpRequest.setHeader("Transfer-Encoding", hdrs.getContentTransferEncoding());
			}
			if (!isEmpty(hdrs.getContentType())) {
				httpRequest.setHeader("Content-Type", hdrs.getContentType());
			}
			if (hdrs.getTransportHeader() != null && !hdrs.getTransportHeader().isEmpty()) {
				for (TransportHeader hd : hdrs.getTransportHeader()) {
					if (isSingletonRequestHeader(hd.getName())) {
						if (!httpRequest.containsHeader(hd.getName())) {
							httpRequest.addHeader(hd.getName(), hd.getValue());
						}						
					} else {
						httpRequest.addHeader(hd.getName(), hd.getValue());
					}
				}
			}
		}

		return httpRequest;
	}

	private boolean evaluateSuccessResponseCode(String statusCode) {
		String regexpSuccess = Optional.ofNullable(castRequest()).map(r -> r.getResponseSettings())
				.map(h -> h.getResponseHandling()).map(sc -> sc.getStatusCodeSuccessRegexp()).orElse("2[0-9][0-9]");
		Pattern pattern = Pattern.compile(regexpSuccess, Pattern.DOTALL);
		Matcher matcher = pattern.matcher(statusCode);
		return matcher.matches();
	}

	private boolean evaluateFatalResponseCode(String statusCode, String statusText) {
		String regexpFatal = Optional.ofNullable(castRequest()).map(r -> r.getResponseSettings())
				.map(h -> h.getResponseHandling()).map(sc -> sc.getStatusCodeFatalRegexp()).orElse("4[0-9][0-9] .*");
		Pattern pattern = Pattern.compile(regexpFatal, Pattern.DOTALL);
		Matcher matcher = pattern.matcher(statusCode + " " + statusText);
		return matcher.matches();
	}

	private HttpClientResponse createHttpClientResponse(CloseableHttpResponse response, InputStream responseStream)
			throws Exception {
		HttpClientResponse httpResponse = new HttpClientResponse();
		httpResponse.setStatusCode(Integer.toString(response.getStatusLine().getStatusCode()));
		httpResponse.setStatusText(response.getStatusLine().getReasonPhrase());
		HttpHeaders rspHeaders = httpResponse.getResponseHeaders();
		String contentType = "";
		if (response.getAllHeaders() != null && response.getAllHeaders().length > 0) {
			for (Header hf : response.getAllHeaders()) {
				TransportHeader th = new TransportHeader();
				th.setName(hf.getName());
				th.setValue(hf.getValue());
				rspHeaders.getTransportHeader().add(th);
				switch (hf.getName().toLowerCase()) {
				case "content-disposition":
					rspHeaders.setContentDisposition(hf.getValue());
					break;
				case "content-encoding":
					rspHeaders.setContentEncoding(hf.getValue());
					break;
				case "transfer-encoding":
					rspHeaders.setContentTransferEncoding(hf.getValue());
					break;
				case "content-type":
					contentType = hf.getValue();
					rspHeaders.setContentType(hf.getValue());
					break;
				}
			}
		}
		httpResponse.setResponseHeaders(rspHeaders);
		httpResponse.setSuccess(evaluateSuccessResponseCode(httpResponse.getStatusCode()));
		if (!httpResponse.isSuccess()) {
			httpResponse
					.setFatal(evaluateFatalResponseCode(httpResponse.getStatusCode(), httpResponse.getStatusText()));
		}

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

	private ContentProvider createContentProviderResponse(String contentType, InputStream responseStream)
			throws Exception {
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
		if (layout == null || layout.isEmpty()) {
			layout = "string";
		}
		switch (layout.toLowerCase()) {
		case "document":
			String[] docProps = new String[0];
			if (cl.getContentProperties() != null) {
				List<String> propList = new ArrayList<>();
				for (TransportHeader dp : cl.getContentProperties()) {
					propList.add(DocumentConstants.CATEGORY + DocumentConstants.PROP_CATEGORY_SEP + dp.getName()
							+ DocumentConstants.PROP_VALUE_SEP + dp.getValue());
				}
				docProps = propList.toArray(new String[0]);
			}
			try (InputStream is = responseStream) {
				String docID = castDocManager().createDocument(jobID, is, docProps);
				cp.setContentDocumentId(docID);
			}
			break;
		case "binary":
			try (InputStream is = responseStream) {
				cp.setContentBinary(IOUtils.toByteArray(is));
			}
			break;
		case "file":
			File outputFile = null;
			if (cl.hasContentProperty("FileFullpath")) {
				String fileFullPath = cl.findContentProperty("FileFullPath").getValue();
				outputFile = new File(fileFullPath);
			} else {
				outputFile = File.createTempFile("httprsp", "dat", new File(tmpDir));
			}
			try (InputStream is = responseStream; FileOutputStream fos = new FileOutputStream(outputFile)) {
				IOUtils.copyLarge(is, fos);
			}
			cp.setContentFile(outputFile.getAbsolutePath());
			break;
		case "string":
		default:
			try (InputStream is = responseStream) {
				cp.setContentText(IOUtils.toString(is, Charset.defaultCharset()));
			}
			break;
		}

		return cp;
	}

	private List<MultiPartFormField> createMultiPartFormResponse(String contentType, InputStream responseStream)
			throws Exception {
		ResponseSettings rspSettings = castRequest().getResponseSettings();
		DocumentEnvContext envContext = castDocManager().getDocumentEnvContext();
		List<MultiPartFormField> mparts = new ArrayList<>();
		long maxFileSize = -1L;
		long maxRequestSize = -1L;

		int fileSizeThreshold = Long.valueOf(envContext.getDiskoverflowLimitBytes()).intValue();
		String tmpDir = System.getProperty("java.io.tmpdir");
		MultipartConfigElement mce = new MultipartConfigElement(tmpDir, maxFileSize, maxRequestSize, fileSizeThreshold);
		MultiPartFormInputStream mpfis = new MultiPartFormInputStream(responseStream, contentType, mce,
				new File(tmpDir));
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
				case "document":
					String[] docProps = new String[0];
					if (ffp.getContentLayout().getContentProperties() != null) {
						List<String> propList = new ArrayList<>();
						if (p.getSubmittedFileName() != null) {
							propList.add(DocumentConstants.CATEGORY + DocumentConstants.PROP_CATEGORY_SEP
									+ DocumentConstants.DOCUMENT_NAME + DocumentConstants.PROP_VALUE_SEP
									+ p.getSubmittedFileName());
						}
						for (TransportHeader dp : ffp.getContentLayout().getContentProperties()) {
							propList.add(DocumentConstants.CATEGORY + DocumentConstants.PROP_CATEGORY_SEP + dp.getName()
									+ DocumentConstants.PROP_VALUE_SEP + dp.getValue());
						}
						docProps = propList.toArray(new String[0]);
					}
					try (InputStream is = cmp.getInputStream()) {
						String docID = castDocManager().createDocument(jobID, is, docProps);
						cp.setContentDocumentId(docID);
					}
					break;
				case "binary":
					try (InputStream is = cmp.getInputStream()) {
						cp.setContentBinary(IOUtils.toByteArray(is));
					}
					break;
				case "file":
					File outputFile = null;
					if (ffp.getContentLayout().hasContentProperty("FileFullpath")) {
						String fileFullPath = ffp.getContentLayout().findContentProperty("FileFullPath").getValue();
						outputFile = new File(fileFullPath);
					} else if (!isEmpty(p.getSubmittedFileName())) {
						outputFile = File.createTempFile(p.getSubmittedFileName(), "dat", new File(tmpDir));
					} else {
						outputFile = File.createTempFile(p.getName(), "dat", new File(tmpDir));
					}
					try (InputStream is = cmp.getInputStream();
							FileOutputStream fos = new FileOutputStream(outputFile)) {
						IOUtils.copyLarge(is, fos);
					}
					cp.setContentFile(outputFile.getAbsolutePath());
					break;
				case "string":
				default:
					try (InputStream is = cmp.getInputStream()) {
						cp.setContentText(IOUtils.toString(is, Charset.defaultCharset()));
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

	private List<ContentProvider> createContentFormResponse(String contentType, InputStream responseStream)
			throws Exception {
		ResponseSettings rspSettings = castRequest().getResponseSettings();
		DocumentEnvContext envContext = castDocManager().getDocumentEnvContext();
		List<ContentProvider> fparts = new ArrayList<>();
		FormUrlEncodedInputStream feis = new FormUrlEncodedInputStream(responseStream)
				.withOverflowDirectory(new File(envContext.getOverflowlocation())).withOverflowPrefix("formurl")
				.withOverflowSuffix("dat")
				.withOverflowThreshold(Long.valueOf(envContext.getDiskoverflowLimitBytes()).intValue());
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
			case "document":
				String[] docProps = new String[0];
				if (ffp.getContentLayout().getContentProperties() != null) {
					List<String> propList = new ArrayList<>();
					for (TransportHeader dp : ffp.getContentLayout().getContentProperties()) {
						propList.add(DocumentConstants.CATEGORY + DocumentConstants.PROP_CATEGORY_SEP + dp.getName()
								+ DocumentConstants.PROP_VALUE_SEP + dp.getValue());
					}
					docProps = propList.toArray(new String[0]);
				}
				try (InputStream is = p.getInputStream()) {
					String docID = castDocManager().createDocument(jobID, is, docProps);
					cp.setContentDocumentId(docID);
				}
				break;
			case "binary":
				try (InputStream is = p.getInputStream()) {
					cp.setContentBinary(IOUtils.toByteArray(is));
				}
				break;
			case "file":
				File outputFile = null;
				if (ffp.getContentLayout().hasContentProperty("FileFullpath")) {
					String fileFullPath = ffp.getContentLayout().findContentProperty("FileFullPath").getValue();
					outputFile = new File(fileFullPath);
				} else {
					String tmpDir = System.getProperty("java.io.tmpdir");
					outputFile = File.createTempFile(p.getName(), "dat", new File(tmpDir));
				}
				try (InputStream is = p.getInputStream(); FileOutputStream fos = new FileOutputStream(outputFile)) {
					IOUtils.copyLarge(is, fos);
				}
				cp.setContentFile(outputFile.getAbsolutePath());
				break;
			case "string":
			default:
				try (InputStream is = p.getInputStream()) {
					cp.setContentText(IOUtils.toString(is, Charset.defaultCharset()));
				}
				break;
			}
			fparts.add(cp);
		}
		return fparts;
	}

	private HttpClientFault createHttpClientFault(HttpClientResponse rsp) {
		if (rsp.isSuccess()) {
			return null;
		}
		boolean createFaultYN = Optional.ofNullable(castRequest()).map(r -> r.getResponseSettings())
				.map(h -> h.getResponseHandling()).map(flt -> flt.isFaultOnNonSuccessCode()).orElse(false);
		if (!createFaultYN) {
			return null;
		}
		HttpClientFault fault = new HttpClientFault();
		fault.setContent(rsp.getContent());
		fault.setFatal(rsp.isFatal());
		fault.setStatusCode(rsp.getStatusCode());
		fault.setStatusText(rsp.getStatusText());
		String codePrefix = (rsp.isFatal()) ? "FATAL" : "RECOVERABLE";
		fault.setMsgCode(String.format("HTTP-CLIENT-%s-%s", codePrefix, rsp.getStatusCode()));
		fault.setMsg(String.format("Got %s exception on HTTP call [%s]%s", codePrefix, rsp.getStatusCode(),
				rsp.getStatusText()));
		fault.setExceptionCauses(fault.getMsgCode());
		fault.setExceptionClassName(this.getClass().getName());
		fault.setExceptionMessage(fault.getMsg());
		fault.setExceptionStackTrace(new String[0]);
		return fault;
	}

	public void invoke() {
		String exceptionCauseFatalRegexp = Optional.ofNullable(castRequest()).map(r -> r.getResponseSettings())
				.map(h -> h.getResponseHandling()).map(flt -> flt.getExceptionCauseFatalRegexp()).orElse("$a");
		try {
			createHttpClient();
			try {
				HttpRequestBase req = createHttpRequest();
				try (CloseableHttpResponse response = httpClient.execute(req)) {
					HttpEntity entity = response.getEntity();
					HttpClientResponse rsp;
					if (entity != null) {
						rsp = createHttpClientResponse(response, entity.getContent());
						LOGGER.debug("Created HTTP Response Instance with entity content");
					} else {
						rsp = createHttpClientResponse(response, new ByteArrayInputStream("".getBytes()));
						LOGGER.debug("Created HTTP Response Instance without entity content");
					}
					setResponse(rsp);
					setFault(createHttpClientFault(rsp));
					setSuccess(getFault() == null || rsp.isSuccess());
					LOGGER.debug("HTTP Invoke results: success:{}, rspClass:{}, faultClass:{}", isSuccess(),
							(getResponse() != null) ? getResponse().getClass().getName() : "",
							(getFault() != null) ? getFault().getClass().getName() : "");
				}
			} finally {
				stopHttpClient();
			}

		} catch (Exception e) {
			LOGGER.error("HTTPClient returned error:" + e, e);
			setSuccess(false);
			setResponse(null);
			setFault(HttpClientFault.getInstance(e, exceptionCauseFatalRegexp));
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
