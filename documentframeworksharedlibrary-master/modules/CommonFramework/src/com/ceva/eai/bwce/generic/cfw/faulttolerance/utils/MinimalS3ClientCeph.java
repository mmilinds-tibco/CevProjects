package com.ceva.eai.bwce.generic.cfw.faulttolerance.utils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.TreeMap;
import java.util.Objects;
import java.util.Optional;
import java.util.SortedMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * MinimalS3ClientCeph — a preset of MinimalS3Client tuned for on‑prem Rook‑Ceph
 * RGW.
 * <p>
 * Differences vs AWS-oriented defaults: - Path-style addressing is forced (many
 * Ceph clusters don't support virtual-host routing) - Always signs GET/HEAD
 * with the real empty-payload hash (no UNSIGNED-PAYLOAD shortcut) - S3-aware
 * retries kept; region string is configurable and not validated - Tolerates
 * custom/short region names (e.g., "default", "us")
 * <p>
 * NOTE: This version uses the modern java.net.http.HttpClient (Java 9+).
 */
public class MinimalS3ClientCeph {

	// ---- configuration ----
	private String bucket;
	private String region;
	private String accessKey;
	private String secretKey;
	private String sessionToken;
	private final URI endpoint;
	private int connectTimeoutMillis = 10_000;
	private int readTimeoutMillis = 30_000;
	private String userAgent = "MinimalS3ClientCeph/1.0";
	private volatile long timeSkewMillis = 0L;
	private int max_retries = 5;
	private long base_delay_ms = 200L;
	private long max_backoff_ms = 5_000L;
	public static final String USER_META_PREFIX = "x-amz-meta-";

	private final HttpClient httpClient;

	public MinimalS3ClientCeph(String endpointUrl) {
		this.endpoint = URI.create(endpointUrl);
		this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(connectTimeoutMillis)).followRedirects(HttpClient.Redirect.ALWAYS).build();
	}

	public MinimalS3ClientCeph withAccessKey(String accessKey) {
		this.accessKey = accessKey;
		return this;
	}

	public MinimalS3ClientCeph withSecretKey(String secretKey) {
		this.secretKey = secretKey;
		return this;
	}

	public MinimalS3ClientCeph withSessionToken(String sessionToken) {
		this.sessionToken = sessionToken;
		return this;
	}

	public MinimalS3ClientCeph withBucket(String bucket) {
		this.bucket = bucket;
		return this;
	}

	public MinimalS3ClientCeph withRegion(String region) {
		this.region = region;
		return this;
	}
	
	public String getBucket() {
		return bucket;
	}
	
	public String getRegion() {
		return region;
	}

	public MinimalS3ClientCeph withTimeouts(int connectMs, int readMs) {
		this.connectTimeoutMillis = connectMs;
		this.readTimeoutMillis = readMs;
		return this;
	}

	public MinimalS3ClientCeph withBackoff(int maxRetries, long baseDelayMS, long maxBackoffMS) {
		this.max_retries = maxRetries;
		this.base_delay_ms = baseDelayMS;
		this.max_backoff_ms = maxBackoffMS;
		return this;
	}

	public MinimalS3ClientCeph withUserAgent(String userAgent) {
		this.userAgent = Objects.requireNonNull(userAgent);
		return this;
	}

	// ---- public API ----

	/**
	 * Checks if the configured bucket exists and is accessible. Throws an exception
	 * on non-transient failures (e.g., 403 Forbidden).
	 *
	 * @return true if the bucket exists, false if it does not.
	 * @throws Exception if a non-transient error occurs, such as permissions
	 *                   issues.
	 */
	public boolean checkBucketExists() throws Exception {
		return executeWithRetries(this::doCheckBucketExists);
	}

	private boolean doCheckBucketExists() throws Exception {
		String host = endpoint.getHost();
		String scheme = endpoint.getScheme();
		int port = endpoint.getPort();
		String path = "/" + encodeSegment(bucket) + "/";
		URI uri = new URI(scheme, null, host, port, path, null, null);

		// Step 1: Create a single map for all headers.
		Map<String, String> finalHeaders = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		finalHeaders.put("User-Agent", userAgent);

		// Step 2: Create a builder.
		HttpRequest.Builder requestBuilder = HttpRequest.newBuilder(uri).timeout(Duration.ofMillis(readTimeoutMillis));

		String payloadHash = emptyPayloadHash();

		// Step 3: Call the signing method.
		addSigV4Headers(finalHeaders, requestBuilder, "HEAD", payloadHash, Optional.empty());

		// Step 4: Apply ALL headers to the builder.
		finalHeaders.forEach(requestBuilder::header);

		// Build and send the request.
		HttpRequest request = requestBuilder.method("HEAD", HttpRequest.BodyPublishers.noBody()).build();
		HttpResponse<Void> response = httpClient.send(request, HttpResponse.BodyHandlers.discarding());

		int status = response.statusCode();

		if (status >= 200 && status < 300) {
			return true;
		}

		if (status == 404) {
			return false;
		}

		throw classifyAndThrow(status, "", response.headers());
	}

	/**
	 * Retrieves an object's metadata without retrieving its content.
	 * 
	 * @param key The object key.
	 * @return A HeadResult containing the metadata.
	 * @throws Exception if an error occurs.
	 */
	public HeadResult headObject(String key) throws Exception {
		return executeWithRetries(() -> doHeadObject(key));
	}

	private HeadResult doHeadObject(String key) throws Exception {
		URI uri = buildUriForKey(key);

		Map<String, String> finalHeaders = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		finalHeaders.put("User-Agent", userAgent);

		HttpRequest.Builder requestBuilder = HttpRequest.newBuilder(uri).timeout(Duration.ofMillis(readTimeoutMillis));

		String payloadHash = emptyPayloadHash();
		addSigV4Headers(finalHeaders, requestBuilder, "HEAD", payloadHash, Optional.empty());

		finalHeaders.forEach(requestBuilder::header);

		HttpRequest request = requestBuilder.method("HEAD", HttpRequest.BodyPublishers.noBody()).build();
		HttpResponse<Void> response = httpClient.send(request, HttpResponse.BodyHandlers.discarding());

		int status = response.statusCode();

		if (status >= 200 && status < 300) {
			return new HeadResult(response.headers());
		}

		throw classifyAndThrow(status, "", response.headers());
	}

	public static class HeadResult {
		public final String eTag;
		public final long contentLength;
		public final Instant lastModified;
		public final Map<String, String> headers;

		public HeadResult(HttpHeaders httpHeaders) {
			this.headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
			httpHeaders.map().forEach((key, valueList) -> this.headers.put(key, String.join(",", valueList)));

			this.eTag = removeQuotes(this.headers.getOrDefault("ETag", ""));
			this.contentLength = Long.parseLong(this.headers.getOrDefault("Content-Length", "-1"));
			this.lastModified = parseLastModified(this.headers.get("Last-Modified"));
		}
		
		public Map<String, String> getHeaders() {
			return headers;
		}
		
		public String getETag() {
			return eTag;
		}
		
		public long getContentLength() {
			return contentLength;
		}
		
		public Instant getLastModified() {
			return lastModified;
		}
		
		public Map<String,String> getCustomHeaders() {
			return headers.entrySet().stream()
				    .filter(entry -> entry.getKey().startsWith(USER_META_PREFIX))
				    .collect(Collectors.toMap(
				        entry -> entry.getKey().substring(USER_META_PREFIX.length()), 
				        Map.Entry::getValue
				    ));
		}

		private static Instant parseLastModified(String dateStr) {
			if (dateStr == null || dateStr.isEmpty()) {
				return null;
			}
			try {
				DateTimeFormatter formatter = DateTimeFormatter.RFC_1123_DATE_TIME;
				return Instant.from(formatter.parse(dateStr));
			} catch (Exception e) {
				return null;
			}
		}
	}

	/**
	 * Fetch an object as UTF-8 text.
	 */
	public GetResult getObject(String key) throws Exception {
		return executeWithRetries(() -> doGetObject(key));
	}

	/**
	 * Upload an object; returns ETag and (if available) checksum header.
	 */
	public PutResult putObject(PutRequest putRq) throws Exception {
		return executeWithRetries(() -> doPutObject(putRq));
	}

	static public PutRequest createPutRequest(String key) {
		return new PutRequest(key);
	}	

	// ---- core ops ----
	private GetResult doGetObject(String key) throws Exception {
		URI uri = buildUriForKey(key);

		// Step 1: Create a single map for all headers.
		Map<String, String> finalHeaders = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		finalHeaders.put("User-Agent", userAgent);

		// Step 2: Create a builder.
		HttpRequest.Builder requestBuilder = HttpRequest.newBuilder(uri).timeout(Duration.ofMillis(readTimeoutMillis));

		String payloadHash = emptyPayloadHash();

		// Step 3: Call the signing method. It will populate the finalHeaders map.
		addSigV4Headers(finalHeaders, requestBuilder, "GET", payloadHash, Optional.empty());

		// Step 4: Apply ALL headers from the final map to the builder just once.
		finalHeaders.forEach(requestBuilder::header);

		// Build the request and send it.
		HttpRequest request = requestBuilder.GET().build();

		HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
		int status = response.statusCode();

		if (status >= 200 && status < 300) {
			return new GetResult(response.body(), response.headers());
		}

		throw classifyAndThrow(status, response.body(), response.headers());
	}

	public static class PutRequest {
		private String key;
		private byte[] data;
		private String ifMatch;
		private String ifNoneMatch;
		private Map<String, String> headers;

		public PutRequest(String key) {
			this.key = key;
		}

		public String getKey() {
			return key;
		}

		public byte[] getData() {
			return data;
		}

		public PutRequest withData(byte[] data) {
			this.data = data;
			return this;
		}

		public Map<String, String> getHeaders() {
			return headers;
		}

		public PutRequest withHeaders(Map<String, String> headers) {
			this.headers = headers;
			return this;
		}
		
		public PutRequest withCustomHeaders(Map<String, String> customheaders) {
			if (this.headers==null) {
				this.headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
			}
			customheaders.entrySet().forEach(e -> {
				this.headers.put(USER_META_PREFIX + e.getKey(), e.getValue());
			});
			return this;
		}		

		public String getIfMatch() {
			return ifMatch;
		}

		public PutRequest withIfMatch(String ifMatch) {
			this.ifMatch = ifMatch;
			return this;
		}

		public String getIfNoneMatch() {
			return ifNoneMatch;
		}

		public PutRequest withIfNoneMatch(String ifNoneMatch) {
			this.ifNoneMatch = ifNoneMatch;
			return this;
		}
	}

	private PutResult doPutObject(PutRequest putRq) throws Exception {
		URI uri = buildUriForKey(putRq.getKey());

		// Step 1: Create a single map for all headers to avoid duplicates.
		Map<String, String> finalHeaders = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

		// Add user-provided headers, including Content-Type
		if (putRq.getHeaders() != null) {
			finalHeaders.putAll(putRq.getHeaders());
		}

		// Add conditional headers
		if (putRq.getIfMatch() != null) {
			finalHeaders.put("If-Match", putRq.getIfMatch());
		}
		if (putRq.getIfNoneMatch() != null) {
			finalHeaders.put("If-None-Match", putRq.getIfNoneMatch());
		}

		// Add mandatory headers
		finalHeaders.put("User-Agent", userAgent);

		// Step 2: Create a builder.
		HttpRequest.Builder requestBuilder = HttpRequest.newBuilder(uri).timeout(Duration.ofMillis(readTimeoutMillis));

		String payloadHash = sha256Hex(putRq.getData());
		Optional<Integer> contentLength = Optional.of(putRq.getData().length);

		// Step 3: Call the signing method. It will populate the finalHeaders map.
		addSigV4Headers(finalHeaders, requestBuilder, "PUT", payloadHash, contentLength);

		// Step 4: Apply ALL headers from the final map to the builder just once.
		finalHeaders.forEach(requestBuilder::header);

		// Build the request and send it.
		HttpRequest request = requestBuilder.PUT(HttpRequest.BodyPublishers.ofByteArray(putRq.getData())).build();

		HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
		int status = response.statusCode();
		String body = response.body();

		if (status >= 200 && status < 300) {
			String eTag = response.headers().firstValue("ETag").orElse(null);
			String checksum = firstNonNull(response.headers().firstValue("x-amz-checksum-sha256").orElse(null), response.headers().firstValue("x-amz-checksum-crc32c").orElse(null), response.headers().firstValue("x-amz-checksum-crc32").orElse(null), response.headers().firstValue("Content-MD5").orElse(null));
			return new PutResult(eTag, checksum, response.headers());
		}
		throw classifyAndThrow(status, body, response.headers());
	}

	// ---- signing ----
	private void addSigV4Headers(Map<String, String> finalHeaders, HttpRequest.Builder requestBuilder, String method, String payloadHash, Optional<Integer> contentLength) throws Exception {
		String service = "s3";
		URI uri = requestBuilder.build().uri();
		String hostHeader = hostHeader(uri);

		// Add standard headers that are not restricted.
		finalHeaders.put("Accept", "*/*");

		// Add mandatory S3 headers.
		Instant now = Instant.now().plusMillis(timeSkewMillis);
		String amzDate = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC).format(now);
		String dateStamp = amzDate.substring(0, 8);
		finalHeaders.put("x-amz-date", amzDate);
		finalHeaders.put("x-amz-content-sha256", payloadHash);
		if (sessionToken != null && !sessionToken.isEmpty()) {
			finalHeaders.put("x-amz-security-token", sessionToken);
		}

		// Add restricted headers to a separate map for canonicalization only.
		SortedMap<String, String> canonHeaders = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		canonHeaders.put("host", hostHeader);
		contentLength.ifPresent(len -> canonHeaders.put("content-length", String.valueOf(len)));

		// Consolidate all headers into the canonical map.
		finalHeaders.forEach((key, value) -> canonHeaders.put(key.toLowerCase(Locale.ROOT), value.trim().replaceAll("\\s+", " ")));

		String canonicalHeadersString = canonHeaders.entrySet().stream().map(e -> e.getKey() + ":" + e.getValue() + "\n").collect(Collectors.joining());

		String signedHeaders = String.join(";", canonHeaders.keySet());
		String canonicalUri = buildCanonicalUri(uri);
		String canonicalQuery = buildCanonicalQuery(uri);
		String canonicalRequest = method + "\n" + canonicalUri + "\n" + canonicalQuery + "\n" + canonicalHeadersString + "\n" + signedHeaders + "\n" + payloadHash;

		String algorithm = "AWS4-HMAC-SHA256";
		String credentialScope = dateStamp + "/" + region + "/" + service + "/aws4_request";
		String stringToSign = algorithm + "\n" + amzDate + "\n" + credentialScope + "\n" + sha256Hex(canonicalRequest.getBytes(StandardCharsets.UTF_8));

		byte[] signingKey = getSignatureKey(secretKey, dateStamp, region, service);
		String signature = bytesToHex(hmacSHA256(stringToSign, signingKey));
		String authorization = algorithm + " " + "Credential=" + accessKey + "/" + credentialScope + ", " + "SignedHeaders=" + signedHeaders + ", " + "Signature=" + signature;

		// Add the final Authorization header to the map.
		finalHeaders.put("Authorization", authorization);
	}

	private static String hostHeader(URI uri) {
		int port = uri.getPort();
		boolean https = "https".equalsIgnoreCase(uri.getScheme());
		boolean needPort = port != -1 && ((https && port != 443) || (!https && port != 80));
		return needPort ? (uri.getHost() + ":" + port) : uri.getHost();
	}

	// ---- URL & canonicalization ----
	private URI buildUriForKey(String key) throws Exception {
		String encodedKey = encodeKeyPath(key);
		String host = endpoint.getHost();
		String scheme = endpoint.getScheme();
		int port = endpoint.getPort();
		// Ceph preset: path-style always
		String path = "/" + encodeSegment(bucket) + "/" + encodedKey;
		return new URI(scheme, null, host, port, path, null, null);
	}

	private static String buildCanonicalUri(URI uri) {
		String path = uri.getPath();
		if (path == null || path.isEmpty()) {
			return "/";
		}
		String[] segs = path.split("/", -1);
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < segs.length; i++) {
			if (i == 0) {
				sb.append('/');
				continue;
			}
			sb.append(encodeSegment(segs[i]));
			if (i < segs.length - 1) {
				sb.append('/');
			}
		}
		return sb.toString();
	}

	private static String buildCanonicalQuery(URI uri) {
		String q = uri.getQuery();
		if (q == null || q.isEmpty()) {
			return "";
		}
		List<String[]> pairs = new ArrayList<>();
		for (String p : q.split("&")) {
			int i = p.indexOf('=');
			String name = i >= 0 ? p.substring(0, i) : p;
			String value = i >= 0 ? p.substring(i + 1) : "";
			pairs.add(new String[] { decodePlus(name), decodePlus(value) });
		}
		pairs.sort(Comparator.comparing((String[] a) -> a[0]).thenComparing(a -> a[1]));
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < pairs.size(); i++) {
			if (i > 0) {
				sb.append('&');
			}
			sb.append(encodeSegment(pairs.get(i)[0])).append('=').append(encodeSegment(pairs.get(i)[1]));
		}
		return sb.toString();
	}

	private static String encodeKeyPath(String key) {
		String[] segs = key.split("/", -1);
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < segs.length; i++) {
			if (i > 0) {
				sb.append('/');
			}
			sb.append(encodeSegment(segs[i]));
		}
		return sb.toString();
	}

	private static String encodeSegment(String s) {
		byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
		StringBuilder out = new StringBuilder(bytes.length * 3);
		for (byte b : bytes) {
			int c = b & 0xFF;
			if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '-' || c == '.' || c == '_' || c == '~') {
				out.append((char) c);
			} else {
				out.append('%').append(String.format("%02X", c));
			}
		}
		return out.toString();
	}

	private static String decodePlus(String s) {
		return s.replace("+", "%20");
	}

	// ---- retries & classification ----
	private <T> T executeWithRetries(CallableWithIO<T> op) throws Exception {
		int attempt = 0;
		while (true) {
			try {
				return op.call();
			} catch (S3HttpException e) {
				if (!isRetryable(e.statusCode, e.errorCode)) {
					throw e;
				}
				attempt++;
				if (attempt > max_retries) {
					throw e;
				}
				long delay = getRetryDelay(e.statusCode, e.headers, attempt);
				sleepBackoff(delay);
			} catch (IOException e) {
				attempt++;
				if (attempt > max_retries) {
					throw e;
				}
				sleepBackoff(attempt);
			}
		}
	}

	private long getRetryDelay(int status, HttpHeaders headers, int attempt) {
		if (status == 429 || status == 503) {
			Optional<String> retryAfterHeader = headers.firstValue("Retry-After");
			if (retryAfterHeader.isPresent()) {
				String value = retryAfterHeader.get().trim();
				try {
					long seconds = Long.parseLong(value);
					return seconds * 1000;
				} catch (NumberFormatException e) {
					try {
						DateTimeFormatter formatter = DateTimeFormatter.RFC_1123_DATE_TIME;
						Instant retryInstant = Instant.from(formatter.parse(value));
						long delay = Duration.between(Instant.now(), retryInstant).toMillis();
						return Math.max(0, delay);
					} catch (Exception dateParseEx) {
						// Fall back to standard backoff if parsing fails
					}
				}
			}
		}
		long cap = max_backoff_ms;
		long base = base_delay_ms;
		long maxForAttempt = Math.min(cap, base << Math.max(0, attempt - 1));
		return ThreadLocalRandom.current().nextLong(0, maxForAttempt + 1);
	}

	private void sleepBackoff(long delayMs) {
		try {
			Thread.sleep(delayMs);
		} catch (InterruptedException ie) {
			Thread.currentThread().interrupt();
		}
	}

	private static boolean isRetryable(int status, String code) {
		if (status == 429 || status == 500 || status == 503 || status == 504) {
			return true;
		}
		if (status == 307) {
			return true;
		}
		return status == 403 && "RequestTimeTooSkewed".equals(code);
	}

	private RuntimeException classifyAndThrow(int status, String body, java.net.http.HttpHeaders headers) {
		String code = parseErrorCode(body);
		if (status == 403 && "RequestTimeTooSkewed".equals(code)) {
			Optional<String> dateHeader = headers.firstValue("Date");
			if (dateHeader.isPresent()) {
				try {
					DateTimeFormatter formatter = DateTimeFormatter.RFC_1123_DATE_TIME;
					Instant serverTime = Instant.from(formatter.parse(dateHeader.get()));
					Instant clientTime = Instant.now();
					this.timeSkewMillis = ChronoUnit.MILLIS.between(clientTime, serverTime);
				} catch (Exception e) {
					// Ignore parsing errors, time skew remains uncorrected
				}
			}
		}
		return new S3HttpException(status, code, body, headers);
	}

	private static String parseErrorCode(String xml) {
		if (xml == null) {
			return "";
		}
		int i = xml.indexOf("<Code>");
		if (i >= 0) {
			int j = xml.indexOf("</Code>", i);
			if (j > i) {
				return xml.substring(i + 6, j).trim();
			}
		}
		return "";
	}

	// ---- crypto helpers ----
	private static byte[] getSignatureKey(String key, String dateStamp, String regionName, String serviceName) throws Exception {
		byte[] kDate = hmacSHA256(dateStamp, ("AWS4" + key).getBytes(StandardCharsets.UTF_8));
		byte[] kRegion = hmacSHA256(regionName, kDate);
		byte[] kService = hmacSHA256(serviceName, kRegion);
		return hmacSHA256("aws4_request", kService);
	}

	private static byte[] hmacSHA256(String data, byte[] key) throws Exception {
		Mac mac = Mac.getInstance("HmacSHA256");
		mac.init(new SecretKeySpec(key, "HmacSHA256"));
		return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
	}

	private static String sha256Hex(byte[] data) throws Exception {
		MessageDigest md = MessageDigest.getInstance("SHA-256");
		return bytesToHex(md.digest(data));
	}

	private static String emptyPayloadHash() {
		return "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
	}

	private static String bytesToHex(byte[] bytes) {
		StringBuilder sb = new StringBuilder(bytes.length * 2);
		for (byte b : bytes) {
			sb.append(String.format("%02x", b));
		}
		return sb.toString();
	}

	private static String firstNonNull(String... vals) {
		for (String v : vals) {
			if (v != null && !v.isEmpty()) {
				return v;
			}
		}
		return null;
	}

	// ---- types ----
	@FunctionalInterface
	private interface CallableWithIO<T> {

		T call() throws Exception;
	}

	public static class GetResult {

		public final String payload;
		public final String eTag;
		public Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

		public GetResult(String payload, HttpHeaders httpheaders) {
			this.payload = payload;
			if (httpheaders != null) {
				for (Map.Entry<String, List<String>> httpheader : httpheaders.map().entrySet()) {
					headers.put(httpheader.getKey(), httpheader.getValue().get(0));
				}
			}
			eTag = removeQuotes(headers.getOrDefault("ETag", ""));
		}

		public String getETag() {
			return eTag;
		}

		public Map<String, String> getHeaders() {
			return headers;
		}

		public String getPayload() {
			return payload;
		}

	}

	private static String removeQuotes(String value) {
		if (value == null) {
			return value;
		}
		return value.replace("\"", "");
	}

	public static class PutResult {

		public final String eTag;
		public final String checksum;
		public Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

		public PutResult(String eTag, String checksum, HttpHeaders httpheaders) {
			this.eTag = removeQuotes(eTag);
			this.checksum = checksum;
			if (httpheaders != null) {
				for (Map.Entry<String, List<String>> httpheader : httpheaders.map().entrySet()) {
					headers.put(httpheader.getKey(), httpheader.getValue().get(0));
				}
			}
		}

		public String getETag() {
			return eTag;
		}

		public String getChecksum() {
			return checksum;
		}

		public Map<String, String> getHeaders() {
			return headers;
		}

	}

	public static class S3HttpException extends RuntimeException {

		private static final long serialVersionUID = 1L;
		public final int statusCode;
		public final String errorCode;
		public final String body;
		public final HttpHeaders headers;

		public String getErrorCode() {
			return errorCode;
		}

		public int getStatusCode() {
			return statusCode;
		}

		public String getBody() {
			return body;
		}

		public HttpHeaders getHeaders() {
			return headers;
		}

		public S3HttpException(int statusCode, String errorCode, String body, HttpHeaders headers) {
			super("S3 error " + statusCode + (errorCode.isEmpty() ? "" : " (" + errorCode + ")") + ": " + body);
			this.statusCode = statusCode;
			this.errorCode = errorCode;
			this.body = body;
			this.headers = headers;
		}
	}

}
