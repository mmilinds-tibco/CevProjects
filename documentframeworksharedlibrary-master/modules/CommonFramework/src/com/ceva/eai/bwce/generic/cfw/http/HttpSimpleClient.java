package com.ceva.eai.bwce.generic.cfw.http;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MalformedURLException;
import java.net.Proxy;
import java.net.Proxy.Type;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.net.URLStreamHandler;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

/**
 *
 * @author nlou
 */
public class HttpSimpleClient {

    private final String url;
    private final String userName;
    private final String password;
    private final String proxyURL;
    private final String requestMethod;
    private final String requestContentType;
    private final String requestBody;
    private String responseBody;
    private int responseCode;
    private String responseMessage;
    private final int connectionTimeout;
    private final int readTimeout;
    private final Map<String, String> requestHeaders = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private final Map<String, String> responseHeaders = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private final Map<String, String> requestUrlParameters = new HashMap<>();
    private final Map<String, String> requestFormParameters = new HashMap<>();

    public int getResponseCode() {
        return responseCode;
    }

    public String getResponseMessage() {
        return responseMessage;
    }

    public boolean responseIsError() {
        return responseCode > 299;
    }

    private String getUrlParamsString() throws UnsupportedEncodingException {
        StringBuilder result = new StringBuilder();
        for (Map.Entry<String, String> entry : requestUrlParameters.entrySet()) {
            result.append(URLEncoder.encode(entry.getKey(), "UTF-8"));
            result.append("=");
            result.append(URLEncoder.encode(entry.getValue(), "UTF-8"));
            result.append("&");

        }
        String resultString = result.toString();
        return resultString.length() > 0
                ? resultString.substring(0, resultString.length() - 1)
                : resultString;
    }

    private String getFormParamsString() throws UnsupportedEncodingException {
        StringBuilder result = new StringBuilder();
        for (Map.Entry<String, String> entry : requestFormParameters.entrySet()) {
            result.append(URLEncoder.encode(entry.getKey(), "UTF-8"));
            result.append("=");
            result.append(URLEncoder.encode(entry.getValue(), "UTF-8"));
            result.append("&");

        }
        String resultString = result.toString();
        return resultString.length() > 0
                ? resultString.substring(0, resultString.length() - 1)
                : resultString;
    }

    static public class Builder {

        private String url;
        private String userName;
        private String password;
        private String proxyURL;
        private String requestMethod;
        private String requestContentType;
        private String requestBody;
        private int connectionTimeout;
        private int readTimeout;
        private Map<String, String> requestHeaders = new HashMap<>();
        private Map<String, String> requestUrlParameters = new HashMap<>();
        private Map<String, String> requestFormParameters = new HashMap<>();

        public Builder setUrl(String url) {
            this.url = url;
            return this;
        }

        public Builder setUserName(String userName) {
            this.userName = userName;
            return this;
        }

        public Builder setPassword(String password) {
            this.password = password;
            return this;
        }

        public Builder setProxyURL(String proxyURL) {
            this.proxyURL = proxyURL;
            return this;
        }

        public Builder setRequestMethod(String requestMethod) {
            this.requestMethod = requestMethod;
            return this;
        }

        public Builder setRequestContentType(String requestContentType) {
            this.requestContentType = requestContentType;
            return this;
        }

        public Builder setRequestBody(String requestBody) {
            this.requestBody = requestBody;
            return this;
        }

        public Builder setConnectionTimeout(int connectionTimeout) {
            this.connectionTimeout = connectionTimeout;
            return this;
        }

        public Builder setReadTimeout(int readTimeout) {
            this.readTimeout = readTimeout;
            return this;
        }

        public Builder addRequestHeaders(Map<String, String> headers) {
            requestHeaders.putAll(headers);
            return this;
        }

        public Builder addRequestHeader(String name, String value) {
            requestHeaders.put(name, value);
            return this;
        }

        public Builder addUrlRequestHeaders(Map<String, String> params) {
            requestUrlParameters.putAll(params);
            return this;
        }

        public Builder addRequestUrlParameter(String name, String value) {
            requestUrlParameters.put(name, value);
            return this;
        }

        public Builder addFormRequestHeaders(Map<String, String> params) {
            requestFormParameters.putAll(params);
            return this;
        }

        public Builder addRequestFormParameter(String name, String value) {
            requestFormParameters.put(name, value);
            return this;
        }

        public HttpSimpleClient build() {
            return new HttpSimpleClient(this);
        }
    }

    private HttpSimpleClient(Builder builder) {
        this.url = builder.url;
        this.userName = builder.userName;
        this.password = builder.password;
        this.proxyURL = builder.proxyURL;
        this.requestContentType = builder.requestContentType;
        this.requestMethod = builder.requestMethod;
        this.requestBody = builder.requestBody;
        this.connectionTimeout = builder.connectionTimeout;
        this.readTimeout = builder.readTimeout;
        this.requestHeaders.putAll(builder.requestHeaders);
        this.requestUrlParameters.putAll(builder.requestUrlParameters);
        this.requestFormParameters.putAll(builder.requestFormParameters);
    }

    public String getResponseBody() {
        return responseBody;
    }

    public Map<String, String> getResponseHeaders() {
        return responseHeaders;
    }

    public String getResponseContentType() {
        return responseHeaders.get("Content-Type");
    }

    public String[] getResponseHeaderArray() {
        String[] hdrArr = new String[0];
        if (!responseHeaders.isEmpty()) {
            hdrArr = new String[responseHeaders.size()];
            int i = 0;
            for (Map.Entry<String, String> entry : responseHeaders.entrySet()) {
                hdrArr[i++] = String.format("%s:%s", entry.getKey(), entry.getValue());
            }
        }
        return hdrArr;
    }

    public String getResponseHeader(String name) {
        return responseHeaders.get(name);
    }

    public void doRequest() throws Exception {
        String myUrlStr = this.url;
        if (!this.requestUrlParameters.isEmpty()) {
            myUrlStr = String.format("%s?%s", myUrlStr, getUrlParamsString());
        }
        URL myUrl;
        Proxy proxy = Proxy.NO_PROXY;
        if (proxyURL != null && proxyURL.length() > 0) {
            URL myProxyURL = new URL(proxyURL);
            proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(myProxyURL.getHost(), myProxyURL.getPort()));
        }
        myUrl = ProxyUtil.forceProxy(new URL(myUrlStr), proxy);
        HttpURLConnection con = (HttpURLConnection) myUrl.openConnection();
        try {
            con.setConnectTimeout(connectionTimeout);
            con.setInstanceFollowRedirects(true);
            con.setReadTimeout(readTimeout);
            con.setRequestMethod(requestMethod);
            con.setUseCaches(false);
            con.setRequestProperty("Content-Type", requestContentType);
            for (Map.Entry<String, String> entry : requestHeaders.entrySet()) {                
                con.setRequestProperty(entry.getKey(), entry.getValue());
            }
            if (userName != null && userName.length() > 0) {
                String authorization = Base64.getEncoder().encodeToString((userName + ":" + password).getBytes());
                con.setRequestProperty("Authorization", String.format("Basic %s", authorization));
            }
            String myRequestBody = null;
            if (!requestFormParameters.isEmpty()) {
                myRequestBody = getFormParamsString();
            } else if (requestBody != null && requestBody.length() > 0) {
                myRequestBody = requestBody;
            }
            if (myRequestBody != null && myRequestBody.length() > 0) {
                con.setDoOutput(true);
                try (OutputStream os = con.getOutputStream()) {
                    byte[] input = myRequestBody.getBytes("UTF-8");
                    os.write(input, 0, input.length);
                }
            }
            responseCode = con.getResponseCode();
            responseMessage = (con.getResponseMessage() != null) ? con.getResponseMessage() : "";
            if (con.getHeaderFields() != null) {
                Set<Entry<String, List<String>>> headers = con.getHeaderFields().entrySet();
                for (Entry<String, List<String>> entry : headers) {
                    StringBuilder value = new StringBuilder();
                    if (entry.getKey() != null) {
                        List<String> headerValues = entry.getValue();
                        Iterator<String> it = headerValues.iterator();
                        if (it.hasNext()) {
                            value.append(it.next());
                            while (it.hasNext()) {
                                value.append(", ").append(it.next());
                            }
                        }
                        responseHeaders.put(entry.getKey(), value.toString());
                    }
                }
            }
            Reader streamReader = null;
            if (con.getResponseCode() > 299) {
                InputStream es = con.getErrorStream();
                if (es != null) {
                    streamReader = new InputStreamReader(es);
                }
            }
            if (streamReader == null) {
                InputStream is = con.getInputStream();
                if (is != null) {
                    streamReader = new InputStreamReader(is);
                }
            }
            StringBuilder content = new StringBuilder();
            if (streamReader != null) {
                try (BufferedReader in = new BufferedReader(streamReader)) {
                    String inputLine;
                    while ((inputLine = in.readLine()) != null) {
                        content.append(inputLine);
                    }
                }
            }
            responseBody = content.toString();
        } finally {
            con.disconnect();
        }
    }

    /**
     * Some helpers for network proxies.
     *
     */
    public static class ProxyUtil {

        /**
         * Default value of the non-proxy hosts option, used primary for suppressing
         * built-in defaults.
         */
        //private static final String DEFAULT_NON_PROXY_HOSTS = "local|*.local|169.254/16|*.169.254/16";
        /**
         * A dummy stream handler that forces a URL to connect through a proxy. This
         * is dumb game to need to play.
         */
        private static javax.net.ssl.SSLSocketFactory createTrustAllSslSocketFactory() throws Exception {
            TrustManager[] byPassTrustManagers = new TrustManager[]{new X509TrustManager() {
                @Override
                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }

                @Override
                public void checkClientTrusted(X509Certificate[] chain, String authType) {
                }

                @Override
                public void checkServerTrusted(X509Certificate[] chain, String authType) {
                }
            }};
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, byPassTrustManagers, new SecureRandom());
            return sslContext.getSocketFactory();
        }

        private static class ForcedProxyURLStreamHandler extends URLStreamHandler {

            private final URL url;
            private final Proxy proxy;

            private ForcedProxyURLStreamHandler(URL url, Proxy proxy) {
                this.url = url;
                this.proxy = proxy;
            }

            /**
             * Ensures the URL being passed in is the same instance this stream
             * handler was originally created with.
             */
            private void checkUrl(URL u) {
                if (!url.equals(u)) {
                    throw new IllegalArgumentException(String.format("expected: %s but got:%s", url, u));
                }
            }

            /**
             * Ensures the proxy being passed is equivalent to one this stream
             * handler was originally created with.
             */
            private void checkProxy(Proxy p) {
                if (!proxy.equals(p)) {
                    throw new IllegalArgumentException(String.format("expected: %s but got:%s ", proxy, p));
                }
            }

            @Override
            protected URLConnection openConnection(URL u) throws IOException {
                return openConnection(u, proxy);
            }

            @Override
            protected URLConnection openConnection(URL u, Proxy p) throws IOException {
                checkUrl(u);
                checkProxy(p);
                URLConnection urlConnection = url.openConnection(proxy);
                if ("https".equalsIgnoreCase(url.getProtocol())) {
                    HttpsURLConnection httpsUrlConnection = (HttpsURLConnection) urlConnection;
                    javax.net.ssl.SSLSocketFactory sslSocketFactory;
                    try {
                        sslSocketFactory = createTrustAllSslSocketFactory();
                    } catch (Exception e) {
                        throw new IOException(e);
                    }
                    httpsUrlConnection.setSSLSocketFactory(sslSocketFactory);
                    httpsUrlConnection.setHostnameVerifier((String hostName, SSLSession ssls) -> true);
                }
                return urlConnection;
            }

            @Override
            protected int getDefaultPort() {
                return url.getDefaultPort();
            }

            @Override
            protected boolean equals(URL u1, URL u2) {
                checkUrl(u1);
                return u1.equals(u2);
            }

            @Override
            protected int hashCode(URL u) {
                checkUrl(u);
                return url.hashCode();
            }

            @Override
            protected boolean sameFile(URL u1, URL u2) {
                checkUrl(u1);
                return url.sameFile(u2);
            }

            @Override
            protected String toExternalForm(URL u) {
                checkUrl(u);
                return url.toExternalForm();
            }

            @Override
            protected void parseURL(URL u, String spec, int start, int limit) {
                checkUrl(u);

                // Only let the arguments from "forceProxy" pass through
                if (!spec.equals("") || start != 0 || limit != 0) {
                    throw new UnsupportedOperationException();
                }
            }

            @Override
            protected synchronized InetAddress getHostAddress(URL u) {
                throw new UnsupportedOperationException();
            }

            @Override
            protected boolean hostsEqual(URL u1, URL u2) {
                throw new UnsupportedOperationException();
            }

            @Override
            protected void setURL(URL u, String protocol, String host, int port, String authority, String userInfo, String path, String query, String ref) {
                throw new UnsupportedOperationException();
            }

            @Override
            protected void setURL(URL u, String protocol, String host, int port, String file, String ref) {
                throw new UnsupportedOperationException();
            }
        }

        /**
         * Constructs a new URL that will use the specified proxy when using
         * {@code openConnection}.
         *
         * @param url
         * @param proxy
         * @return
         */
        public static URL forceProxy(URL url, Proxy proxy) {

            URL myURL = url;
            Proxy myProxy = Proxy.NO_PROXY;
            if (proxy != null && proxy.type() != Type.DIRECT) {
                myProxy = proxy;
            }
            try {
                myURL = new URL(url, "", new ForcedProxyURLStreamHandler(url, myProxy));
            } catch (MalformedURLException e) {
                throw new IllegalStateException("empty string is malformed", e);
            }
            return myURL;
        }
    }
    
}

