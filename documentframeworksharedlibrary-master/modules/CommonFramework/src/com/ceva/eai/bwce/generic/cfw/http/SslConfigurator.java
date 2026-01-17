package com.ceva.eai.bwce.generic.cfw.http;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.TrustManagerFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SslConfigurator {

	/**
	 * <em>Trust</em> store provider name.
	 *
	 * The value MUST be a {@code String} representing the name of a
	 * <em>trust</em> store provider.
	 * <p>
	 * No default value is set.
	 * </p>
	 * <p>
	 * The name of the configuration property is <tt>{@value}</tt>.
	 * </p>
	 */
	public static final String TRUST_STORE_PROVIDER = "javax.net.ssl.trustStoreProvider";
	/**
	 * <em>Key</em> store provider name.
	 *
	 * The value MUST be a {@code String} representing the name of a
	 * <em>trust</em> store provider.
	 * <p>
	 * No default value is set.
	 * </p>
	 * <p>
	 * The name of the configuration property is <tt>{@value}</tt>.
	 * </p>
	 */
	public static final String KEY_STORE_PROVIDER = "javax.net.ssl.keyStoreProvider";
	/**
	 * <em>Trust</em> store file name.
	 *
	 * The value MUST be a {@code String} representing the name of a
	 * <em>trust</em> store file.
	 * <p>
	 * No default value is set.
	 * </p>
	 * <p>
	 * The name of the configuration property is <tt>{@value}</tt>.
	 * </p>
	 */
	public static final String TRUST_STORE_FILE = "javax.net.ssl.trustStore";
	/**
	 * <em>Key</em> store file name.
	 *
	 * The value MUST be a {@code String} representing the name of a
	 * <em>key</em> store file.
	 * <p>
	 * No default value is set.
	 * </p>
	 * <p>
	 * The name of the configuration property is <tt>{@value}</tt>.
	 * </p>
	 */
	public static final String KEY_STORE_FILE = "javax.net.ssl.keyStore";
	/**
	 * <em>Trust</em> store file password - the password used to unlock the
	 * <em>trust</em> store file.
	 *
	 * The value MUST be a {@code String} representing the <em>trust</em> store
	 * file password.
	 * <p>
	 * No default value is set.
	 * </p>
	 * <p>
	 * The name of the configuration property is <tt>{@value}</tt>.
	 * </p>
	 */
	public static final String TRUST_STORE_PASSWORD = "javax.net.ssl.trustStorePassword";
	/**
	 * <em>Key</em> store file password - the password used to unlock the
	 * <em>trust</em> store file.
	 *
	 * The value MUST be a {@code String} representing the <em>key</em> store
	 * file password.
	 * <p>
	 * No default value is set.
	 * </p>
	 * <p>
	 * The name of the configuration property is <tt>{@value}</tt>.
	 * </p>
	 */
	public static final String KEY_STORE_PASSWORD = "javax.net.ssl.keyStorePassword";
	/**
	 * <em>Trust</em> store type (see {@link java.security.KeyStore#getType()}
	 * for more info).
	 *
	 * The value MUST be a {@code String} representing the <em>trust</em> store
	 * type name.
	 * <p>
	 * No default value is set.
	 * </p>
	 * <p>
	 * The name of the configuration property is <tt>{@value}</tt>.
	 * </p>
	 */
	public static final String TRUST_STORE_TYPE = "javax.net.ssl.trustStoreType";
	/**
	 * <em>Key</em> store type (see {@link java.security.KeyStore#getType()} for
	 * more info).
	 *
	 * The value MUST be a {@code String} representing the <em>key</em> store
	 * type name.
	 * <p>
	 * No default value is set.
	 * </p>
	 * <p>
	 * The name of the configuration property is <tt>{@value}</tt>.
	 * </p>
	 */
	public static final String KEY_STORE_TYPE = "javax.net.ssl.keyStoreType";
	/**
	 * <em>Key</em> manager factory algorithm name.
	 *
	 * The value MUST be a {@code String} representing the <em>key</em> manager
	 * factory algorithm name.
	 * <p>
	 * No default value is set.
	 * </p>
	 * <p>
	 * The name of the configuration property is <tt>{@value}</tt>.
	 * </p>
	 */
	public static final String KEY_MANAGER_FACTORY_ALGORITHM = "ssl.keyManagerFactory.algorithm";
	/**
	 * <em>Key</em> manager factory provider name.
	 *
	 * The value MUST be a {@code String} representing the <em>key</em> manager
	 * factory provider name.
	 * <p>
	 * No default value is set.
	 * </p>
	 * <p>
	 * The name of the configuration property is <tt>{@value}</tt>.
	 * </p>
	 */
	public static final String KEY_MANAGER_FACTORY_PROVIDER = "ssl.keyManagerFactory.provider";
	/**
	 * <em>Trust</em> manager factory algorithm name.
	 *
	 * The value MUST be a {@code String} representing the <em>trust</em>
	 * manager factory algorithm name.
	 * <p>
	 * No default value is set.
	 * </p>
	 * <p>
	 * The name of the configuration property is <tt>{@value}</tt>.
	 * </p>
	 */
	public static final String TRUST_MANAGER_FACTORY_ALGORITHM = "ssl.trustManagerFactory.algorithm";
	/**
	 * <em>Trust</em> manager factory provider name.
	 *
	 * The value MUST be a {@code String} representing the <em>trust</em>
	 * manager factory provider name.
	 * <p>
	 * No default value is set.
	 * </p>
	 * <p>
	 * The name of the configuration property is <tt>{@value}</tt>.
	 * </p>
	 */
	public static final String TRUST_MANAGER_FACTORY_PROVIDER = "ssl.trustManagerFactory.provider";
	/**
	 * Default SSL configuration that is used to create default SSL context
	 * instances that do not take into account system properties.
	 */
	private static final SslConfigurator DEFAULT_CONFIG_NO_PROPS = new SslConfigurator(false);
	/**
	 * Logger.
	 */
	private final Logger LOGGER = LoggerFactory.getLogger(getClass().getName());

	private KeyStore keyStore;
	private KeyStore trustStore;

	private String trustStoreProvider;
	private String keyStoreProvider;

	private String trustStoreType;
	private String keyStoreType;

	private char[] trustStorePass;
	private char[] keyStorePass;
	private char[] keyPass;

	private String trustStoreFile;
	private String keyStoreFile;

	private URL trustStoreUrl;
	private URL keyStoreUrl;

	private byte[] trustStoreBytes;
	private byte[] keyStoreBytes;

	private String trustManagerFactoryAlgorithm;
	private String keyManagerFactoryAlgorithm;

	private String trustManagerFactoryProvider;
	private String keyManagerFactoryProvider;

	private String securityProtocol = "TLS";

	/** Excluded protocols. */
	private Set<String> _excludeProtocols = new LinkedHashSet<>();

	/** Included protocols. */
	private Set<String> _includeProtocols = new LinkedHashSet<>();

	/** Selected protocols. */
	private String[] _selectedProtocols;

	/** Excluded cipher suites. */
	private Set<String> _excludeCipherSuites = new LinkedHashSet<>();

	/** Included cipher suites. */
	private List<String> _includeCipherSuites = new ArrayList<>();

	/**
	 * Selected cipher suites. Combination of includes, excludes, available and
	 * ordering
	 */
	private String[] _selectedCipherSuites;

	public String[] getSelectedProtocols() {
		return Arrays.copyOf(_selectedProtocols, _selectedProtocols.length);
	}

	public String[] getSelectedCipherSuites() {
		return Arrays.copyOf(_selectedCipherSuites, _selectedCipherSuites.length);
	}

	/**
	 * @return The array of protocol names to exclude from
	 *         {@link SSLEngine#setEnabledProtocols(String[])}
	 */
	public String[] getExcludeProtocols() {
		return _excludeProtocols.toArray(new String[_excludeProtocols.size()]);
	}

	/**
	 * @param protocols
	 *            The array of protocol names to exclude from
	 *            {@link SSLEngine#setEnabledProtocols(String[])}
	 */
	public void setExcludeProtocols(String... protocols) {
		_excludeProtocols.clear();
		_excludeProtocols.addAll(Arrays.asList(protocols));
	}

	/**
	 * @param protocol
	 *            Protocol names to add to
	 *            {@link SSLEngine#setEnabledProtocols(String[])}
	 */
	public void addExcludeProtocols(String... protocol) {
		_excludeProtocols.addAll(Arrays.asList(protocol));
	}

	/**
	 * @return The array of protocol names to include in
	 *         {@link SSLEngine#setEnabledProtocols(String[])}
	 */
	public String[] getIncludeProtocols() {
		return _includeProtocols.toArray(new String[_includeProtocols.size()]);
	}

	/**
	 * @param protocols
	 *            The array of protocol names to include in
	 *            {@link SSLEngine#setEnabledProtocols(String[])}
	 */
	public void setIncludeProtocols(String... protocols) {
		_includeProtocols.clear();
		_includeProtocols.addAll(Arrays.asList(protocols));
	}

	/**
	 * You can either use the exact cipher suite name or a a regular expression.
	 * 
	 * @param cipherSuites
	 *            The array of cipher suite names to exclude from
	 *            {@link SSLEngine#setEnabledCipherSuites(String[])}
	 */
	public void setExcludeCipherSuites(String... cipherSuites) {
		_excludeCipherSuites.clear();
		_excludeCipherSuites.addAll(Arrays.asList(cipherSuites));
	}

	/**
	 * @param cipher
	 *            Cipher names to add to
	 *            {@link SSLEngine#setEnabledCipherSuites(String[])}
	 */
	public void addExcludeCipherSuites(String... cipher) {
		_excludeCipherSuites.addAll(Arrays.asList(cipher));
	}

	/**
	 * You can either use the exact cipher suite name or a a regular expression.
	 * 
	 * @param cipherSuites
	 *            The array of cipher suite names to include in
	 *            {@link SSLEngine#setEnabledCipherSuites(String[])}
	 */
	public void setIncludeCipherSuites(String... cipherSuites) {
		_includeCipherSuites.clear();
		_includeCipherSuites.addAll(Arrays.asList(cipherSuites));
	}

	/**
	 * Get a new instance of a {@link SSLContext} configured using default
	 * configuration settings.
	 *
	 * The default SSL configuration is initialized from system properties. This
	 * method is a shortcut for {@link #getDefaultContext(boolean)
	 * getDefaultContext(true)}.
	 *
	 * @return new instance of a default SSL context initialized from system
	 *         properties.
	 */
	public static SSLContext getDefaultContext() {
		return getDefaultContext(true);
	}

	/**
	 * Get a new instance of a {@link SSLContext} configured using default
	 * configuration settings.
	 *
	 * If {@code readSystemProperties} parameter is set to {@code true}, the
	 * default SSL configuration is initialized from system properties.
	 *
	 * @param readSystemProperties
	 *            if {@code true}, the default SSL context will be initialized
	 *            using system properties.
	 * @return new instance of a default SSL context initialized from system
	 *         properties.
	 */
	public static SSLContext getDefaultContext(boolean readSystemProperties) {
		if (readSystemProperties) {
			return new SslConfigurator(true).createSSLContext();
		} else {
			return DEFAULT_CONFIG_NO_PROPS.createSSLContext();
		}
	}

	/**
	 * Get a new & initialized SSL configurator instance. The the instantiated
	 * configurator will be empty.
	 *
	 * @return new & initialized SSL configurator instance.
	 */
	public static SslConfigurator newInstance() {
		return new SslConfigurator(false);
	}

	/**
	 * Get a new SSL configurator instance.
	 *
	 * @param readSystemProperties
	 *            if {@code true}, {@link #retrieve() Retrieves} the initial
	 *            configuration from {@link System#getProperty(String)}},
	 *            otherwise the instantiated configurator will be empty.
	 * @return new SSL configurator instance.
	 */
	public static SslConfigurator newInstance(boolean readSystemProperties) {
		return new SslConfigurator(readSystemProperties);
	}

	private SslConfigurator(boolean readSystemProperties) {
		if (readSystemProperties) {
			retrieve();
		}
		addExcludeProtocols("SSL", "SSLv2", "SSLv2Hello", "SSLv3");
		setExcludeCipherSuites("^.*_RSA_.*_(MD5|SHA|SHA1)$", "SSL_DHE_DSS_WITH_DES_CBC_SHA", "SSL_DHE_DSS_EXPORT_WITH_DES40_CBC_SHA");
	}

	private SslConfigurator(SslConfigurator that) {
		this.keyStore = that.keyStore;
		this.trustStore = that.trustStore;
		this.trustStoreProvider = that.trustStoreProvider;
		this.keyStoreProvider = that.keyStoreProvider;
		this.trustStoreType = that.trustStoreType;
		this.keyStoreType = that.keyStoreType;
		this.trustStorePass = that.trustStorePass;
		this.keyStorePass = that.keyStorePass;
		this.keyPass = that.keyPass;
		this.trustStoreFile = that.trustStoreFile;
		this.keyStoreFile = that.keyStoreFile;
		this.keyStoreUrl = that.keyStoreUrl;
		this.trustStoreUrl = that.trustStoreUrl;
		this.trustStoreBytes = that.trustStoreBytes;
		this.keyStoreBytes = that.keyStoreBytes;
		this.trustManagerFactoryAlgorithm = that.trustManagerFactoryAlgorithm;
		this.keyManagerFactoryAlgorithm = that.keyManagerFactoryAlgorithm;
		this.trustManagerFactoryProvider = that.trustManagerFactoryProvider;
		this.keyManagerFactoryProvider = that.keyManagerFactoryProvider;
		this.securityProtocol = that.securityProtocol;
		this._excludeCipherSuites = that._excludeCipherSuites;
		this._excludeProtocols = that._excludeProtocols;
		this._includeCipherSuites = that._includeCipherSuites;
		this._includeProtocols = that._includeProtocols;
		this._selectedCipherSuites = that._selectedCipherSuites;
		this._selectedProtocols = that._selectedProtocols;
	}

	/**
	 * Create a copy of the current SSL configurator instance.
	 *
	 * @return copy of the current SSL configurator instance
	 */
	public SslConfigurator copy() {
		return new SslConfigurator(this);
	}

	/**
	 * Set the <em>trust</em> store provider name.
	 *
	 * @param trustStoreProvider
	 *            <em>trust</em> store provider to set.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator trustStoreProvider(String trustStoreProvider) {
		this.trustStoreProvider = trustStoreProvider;
		return this;
	}

	/**
	 * Set the <em>key</em> store provider name.
	 *
	 * @param keyStoreProvider
	 *            <em>key</em> store provider to set.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator keyStoreProvider(String keyStoreProvider) {
		this.keyStoreProvider = keyStoreProvider;
		return this;
	}

	/**
	 * Set the type of <em>trust</em> store.
	 *
	 * @param trustStoreType
	 *            type of <em>trust</em> store to set.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator trustStoreType(String trustStoreType) {
		this.trustStoreType = trustStoreType;
		return this;
	}

	/**
	 * Set the type of <em>key</em> store.
	 *
	 * @param keyStoreType
	 *            type of <em>key</em> store to set.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator keyStoreType(String keyStoreType) {
		this.keyStoreType = keyStoreType;
		return this;
	}

	/**
	 * Set the password of <em>trust</em> store.
	 *
	 * @param password
	 *            password of <em>trust</em> store to set.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator trustStorePassword(String password) {
		this.trustStorePass = password.toCharArray();
		return this;
	}

	/**
	 * Set the password of <em>key</em> store.
	 *
	 * @param password
	 *            password of <em>key</em> store to set.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator keyStorePassword(String password) {
		this.keyStorePass = password.toCharArray();
		return this;
	}

	/**
	 * Set the password of <em>key</em> store.
	 *
	 * @param password
	 *            password of <em>key</em> store to set.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator keyStorePassword(char[] password) {
		this.keyStorePass = password.clone();
		return this;
	}

	/**
	 * Set the password of the key in the <em>key</em> store.
	 *
	 * @param password
	 *            password of <em>key</em> to set.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator keyPassword(String password) {
		this.keyPass = password.toCharArray();
		return this;
	}

	/**
	 * Set the password of the key in the <em>key</em> store.
	 *
	 * @param password
	 *            password of <em>key</em> to set.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator keyPassword(char[] password) {
		this.keyPass = password.clone();
		return this;
	}

	/**
	 * Set the <em>trust</em> store file name.
	 * <p>
	 * Setting a trust store instance resets any
	 * {@link #trustStore(java.security.KeyStore) trust store instance},
	 * {@link #trustStoreBytes(byte[]) trust store payload} or
	 * {@link #trustStoreUrl(URL) trust store url} value previously set.
	 * </p>
	 *
	 * @param fileName
	 *            {@link java.io.File file} name of the <em>trust</em> store.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator trustStoreFile(String fileName) {
		this.trustStoreFile = fileName;
		this.trustStoreBytes = null;
		this.trustStoreUrl = null;
		this.trustStore = null;
		return this;
	}

	/**
	 * Set the <em>trust</em> store file url.
	 * <p>
	 * Setting a trust store instance resets any
	 * {@link #trustStore(java.security.KeyStore) trust store instance},
	 * {@link #trustStoreBytes(byte[]) trust store payload} or
	 * {@link #trustStoreUrl(URL) trust store url} value previously set.
	 * </p>
	 *
	 * @param url
	 *            {@link java.net.URL url} link of the <em>trust</em> store.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator trustStoreUrl(URL url) {
		this.trustStoreFile = null;
		this.trustStoreBytes = null;
		this.trustStoreUrl = url;
		this.trustStore = null;
		return this;
	}

	/**
	 * Set the <em>trust</em> store payload as byte array.
	 * <p>
	 * Setting a trust store instance resets any {@link #trustStoreFile(String)
	 * trust store file}, {@link #trustStore(java.security.KeyStore) trust store
	 * instance} or {@link #trustStoreUrl(URL) trust store url} value previously
	 * set.
	 * </p>
	 *
	 * @param payload
	 *            <em>trust</em> store payload.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator trustStoreBytes(byte[] payload) {
		this.trustStoreBytes = payload.clone();
		this.trustStoreFile = null;
		this.trustStoreUrl = null;
		this.trustStore = null;
		return this;
	}

	/**
	 * Set the <em>key</em> store file name.
	 * <p>
	 * Setting a key store instance resets any
	 * {@link #keyStore(java.security.KeyStore) key store instance},
	 * {@link #keyStoreBytes(byte[]) key store payload} or
	 * {@link #keyStoreUrl(URL) key store url} value previously set.
	 * </p>
	 *
	 * @param fileName
	 *            {@link java.io.File file} name of the <em>key</em> store.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator keyStoreFile(String fileName) {
		this.keyStoreFile = fileName;
		this.keyStoreUrl = null;
		this.keyStoreBytes = null;
		this.keyStore = null;
		return this;
	}

	/**
	 * Set the <em>key</em> store url.
	 * <p>
	 * Setting a key store instance resets any
	 * {@link #keyStore(java.security.KeyStore) key store instance},
	 * {@link #keyStoreBytes(byte[]) key store payload} or
	 * {@link #keyStoreFile(String) key store file} value previously set.
	 * </p>
	 *
	 * @param url
	 *            {@link java.net.URL url} of the <em>key</em> store.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator keyStoreUrl(URL url) {
		this.keyStoreFile = null;
		this.keyStoreUrl = url;
		this.keyStoreBytes = null;
		this.keyStore = null;
		return this;
	}

	/**
	 * Set the <em>key</em> store payload as byte array.
	 * <p>
	 * Setting a key store instance resets any {@link #keyStoreFile(String) key
	 * store file}, {@link #keyStore(java.security.KeyStore) key store instance}
	 * or {@link #keyStoreUrl(URL) key store url} value previously set.
	 * </p>
	 *
	 * @param payload
	 *            <em>key</em> store payload.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator keyStoreBytes(byte[] payload) {
		this.keyStoreBytes = payload.clone();
		this.keyStoreUrl = null;
		this.keyStoreFile = null;
		this.keyStore = null;
		return this;
	}

	/**
	 * Set the <em>trust</em> manager factory algorithm.
	 *
	 * @param algorithm
	 *            the <em>trust</em> manager factory algorithm.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator trustManagerFactoryAlgorithm(String algorithm) {
		this.trustManagerFactoryAlgorithm = algorithm;
		return this;
	}

	/**
	 * Set the <em>key</em> manager factory algorithm.
	 *
	 * @param algorithm
	 *            the <em>key</em> manager factory algorithm.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator keyManagerFactoryAlgorithm(String algorithm) {
		this.keyManagerFactoryAlgorithm = algorithm;
		return this;
	}

	/**
	 * Set the <em>trust</em> manager factory provider.
	 *
	 * @param provider
	 *            the <em>trust</em> manager factory provider.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator trustManagerFactoryProvider(String provider) {
		this.trustManagerFactoryProvider = provider;
		return this;
	}

	/**
	 * Set the <em>key</em> manager factory provider.
	 *
	 * @param provider
	 *            the <em>key</em> manager factory provider.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator keyManagerFactoryProvider(String provider) {
		this.keyManagerFactoryProvider = provider;
		return this;
	}

	/**
	 * Set the SSLContext protocol. The default value is {@code TLS} if this is
	 * {@code null}.
	 *
	 * @param protocol
	 *            protocol for {@link javax.net.ssl.SSLContext#getProtocol()}.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator securityProtocol(String protocol) {
		this.securityProtocol = protocol;
		return this;
	}

	/**
	 * Get the <em>key</em> store instance.
	 *
	 * @return <em>key</em> store instance or {@code null} if not explicitly
	 *         set.
	 */
	KeyStore getKeyStore() {
		return keyStore;
	}

	/**
	 * Set the <em>key</em> store instance.
	 * <p>
	 * Setting a key store instance resets any {@link #keyStoreFile(String) key
	 * store file}, {@link #keyStoreBytes(byte[]) key store payload} or
	 * {@link #keyStoreUrl(URL) key store url} value previously set.
	 * </p>
	 *
	 * @param keyStore
	 *            <em>key</em> store instance.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator keyStore(KeyStore keyStore) {
		this.keyStore = keyStore;
		this.keyStoreFile = null;
		this.keyStoreBytes = null;
		this.keyStoreUrl = null;
		return this;
	}

	/**
	 * Get the <em>trust</em> store instance.
	 *
	 * @return <em>trust</em> store instance or {@code null} if not explicitly
	 *         set.
	 */
	KeyStore getTrustStore() {
		return trustStore;
	}

	/**
	 * Set the <em>trust</em> store instance.
	 * <p>
	 * Setting a trust store instance resets any {@link #trustStoreFile(String)
	 * trust store file}, {@link #trustStoreBytes(byte[]) trust store payload}
	 * or {@link #trustStoreUrl(URL) trust store url} value previously set.
	 * </p>
	 * 
	 * @param trustStore
	 *            <em>trust</em> store instance.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator trustStore(KeyStore trustStore) {
		this.trustStore = trustStore;
		this.trustStoreUrl = null;
		this.trustStoreFile = null;
		this.trustStoreBytes = null;
		return this;
	}

	/**
	 * Create new SSL context instance using the current SSL context
	 * configuration.
	 *
	 * @return newly configured SSL context instance.
	 */
	public SSLContext createSSLContext() {
		TrustManagerFactory trustManagerFactory = null;
		KeyManagerFactory keyManagerFactory = null;

		KeyStore _keyStore = keyStore;
		if (_keyStore == null && (keyStoreBytes != null || keyStoreFile != null || keyStoreUrl != null)) {
			try {
				if (keyStoreProvider != null) {
					_keyStore = KeyStore.getInstance(keyStoreType != null ? keyStoreType : KeyStore.getDefaultType(), keyStoreProvider);
				} else {
					_keyStore = KeyStore.getInstance(keyStoreType != null ? keyStoreType : KeyStore.getDefaultType());
				}
				InputStream keyStoreInputStream = null;
				try {
					if (keyStoreBytes != null) {
						keyStoreInputStream = new ByteArrayInputStream(keyStoreBytes);
					} else if (keyStoreUrl != null) {
						keyStoreInputStream = keyStoreUrl.openStream();
					} else if (!keyStoreFile.equals("NONE")) {
						keyStoreInputStream = Files.newInputStream(new File(keyStoreFile).toPath());
					}
					_keyStore.load(keyStoreInputStream, keyStorePass);
				} finally {
					try {
						if (keyStoreInputStream != null) {
							keyStoreInputStream.close();
						}
					} catch (IOException ignored) {
					}
				}
			} catch (KeyStoreException e) {
				throw new IllegalStateException("Error initializing key store (implementation not available).", e);
			} catch (CertificateException e) {
				throw new IllegalStateException("Cannot load key store certificates", e);
			} catch (FileNotFoundException e) {
				throw new IllegalStateException(String.format("Cannot find key store file \"%s\"", keyStoreFile), e);
			} catch (IOException e) {
				throw new IllegalStateException(String.format("Error loading key store from file \"%s\"", keyStoreFile), e);
			} catch (NoSuchProviderException e) {
				throw new IllegalStateException("Error initializing key store (provider not registered)", e);
			} catch (NoSuchAlgorithmException e) {
				throw new IllegalStateException("Error initializing key store (algorithm to check key store integrity not found).", e);
			}
		}
		if (_keyStore != null) {
			String kmfAlgorithm = keyManagerFactoryAlgorithm;
			if (kmfAlgorithm == null) {
				kmfAlgorithm = System.getProperty(KEY_MANAGER_FACTORY_ALGORITHM, KeyManagerFactory.getDefaultAlgorithm());
			}
			try {
				if (keyManagerFactoryProvider != null) {
					keyManagerFactory = KeyManagerFactory.getInstance(kmfAlgorithm, keyManagerFactoryProvider);
				} else {
					keyManagerFactory = KeyManagerFactory.getInstance(kmfAlgorithm);
				}
				final char[] password = keyPass != null ? keyPass : keyStorePass;
				if (password != null) {
					keyManagerFactory.init(_keyStore, password);
				} else {
					String ksName = keyStoreProvider != null ? "provider based" : keyStoreBytes != null ? "byte array based" : keyStoreFile;
					LOGGER.warn(
							"Neither key password nor key store password has been set for {} key store. Ignoring the key store configuration and skipping the key manager factory initialization. Key manager factory will not be configured in the current SSL context.",
							ksName);
					keyManagerFactory = null;
				}
			} catch (KeyStoreException e) {
				throw new IllegalStateException("Error initializing key manager factory (operation failed).", e);
			} catch (UnrecoverableKeyException e) {
				throw new IllegalStateException("Error initializing key manager factory (unrecoverable key).", e);
			} catch (NoSuchAlgorithmException e) {
				throw new IllegalStateException("Error initializing key manager factory (algorithm not supported).", e);
			} catch (NoSuchProviderException e) {
				throw new IllegalStateException("Error initializing key manager factory (provider not registered).", e);
			}
		}

		KeyStore _trustStore = trustStore;
		if (_trustStore == null && (trustStoreBytes != null || trustStoreFile != null || trustStoreUrl != null)) {
			try {
				if (trustStoreProvider != null) {
					_trustStore = KeyStore.getInstance(trustStoreType != null ? trustStoreType : KeyStore.getDefaultType(), trustStoreProvider);
				} else {
					_trustStore = KeyStore.getInstance(trustStoreType != null ? trustStoreType : KeyStore.getDefaultType());
				}
				InputStream trustStoreInputStream = null;
				try {
					if (trustStoreBytes != null) {
						trustStoreInputStream = new ByteArrayInputStream(trustStoreBytes);
					} else if (trustStoreUrl != null) {
						trustStoreInputStream = trustStoreUrl.openStream();
					} else if (!trustStoreFile.equals("NONE")) {
						trustStoreInputStream = Files.newInputStream(new File(trustStoreFile).toPath());
					}
					_trustStore.load(trustStoreInputStream, trustStorePass);
				} finally {
					try {
						if (trustStoreInputStream != null) {
							trustStoreInputStream.close();
						}
					} catch (IOException ignored) {
					}
				}
			} catch (KeyStoreException e) {
				throw new IllegalStateException("Error initializing trust store (implementation not available).", e);
			} catch (CertificateException e) {
				throw new IllegalStateException("Cannot load trust store certificates.", e);
			} catch (FileNotFoundException e) {
				throw new IllegalStateException(String.format("Cannot find trust store file \"%s\".", trustStoreFile), e);
			} catch (IOException e) {
				throw new IllegalStateException(String.format("Error loading trust store from file \"%s\"", trustStoreFile), e);
			} catch (NoSuchProviderException e) {
				throw new IllegalStateException("Error initializing trust store (provider not registered).", e);
			} catch (NoSuchAlgorithmException e) {
				throw new IllegalStateException("Error initializing trust store (algorithm to check trust store integrity not found).", e);
			}
		}
		if (_trustStore != null) {
			String tmfAlgorithm = trustManagerFactoryAlgorithm;
			if (tmfAlgorithm == null) {
				tmfAlgorithm = System.getProperty(TRUST_MANAGER_FACTORY_ALGORITHM, TrustManagerFactory.getDefaultAlgorithm());
			}

			try {
				if (trustManagerFactoryProvider != null) {
					trustManagerFactory = TrustManagerFactory.getInstance(tmfAlgorithm, trustManagerFactoryProvider);
				} else {
					trustManagerFactory = TrustManagerFactory.getInstance(tmfAlgorithm);
				}
				trustManagerFactory.init(_trustStore);
			} catch (KeyStoreException e) {
				throw new IllegalStateException("Error initializing trust manager factory (operation failed).", e);
			} catch (NoSuchAlgorithmException e) {
				throw new IllegalStateException("Error initializing trust manager factory (algorithm not supported).", e);
			} catch (NoSuchProviderException e) {
				throw new IllegalStateException("Error initializing trust manager factory (provider not registered).", e);
			}
		}

		try {
			String secProtocol = "TLS";
			if (securityProtocol != null) {
				secProtocol = securityProtocol;
			}
			final SSLContext sslContext = SSLContext.getInstance(secProtocol);
			sslContext.init(keyManagerFactory != null ? keyManagerFactory.getKeyManagers() : null, trustManagerFactory != null ? trustManagerFactory.getTrustManagers() : null, null);
			
			SSLEngine sslEngine = sslContext.createSSLEngine();
			selectProtocols(sslEngine.getEnabledProtocols(), sslEngine.getSupportedProtocols());
			selectCipherSuites(sslEngine.getEnabledCipherSuites(), sslEngine.getSupportedCipherSuites());
			
			return sslContext;
		} catch (KeyManagementException e) {
			throw new IllegalStateException("Error initializing SSL context (operation failed)", e);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("Error creating SSL context (algorithm not supported).", e);
		}
	}

	/**
	 * Retrieve the SSL context configuration from the supplied properties.
	 *
	 * @param props
	 *            properties containing the SSL context configuration.
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator retrieve(Properties props) {
		trustStoreProvider = props.getProperty(TRUST_STORE_PROVIDER);
		keyStoreProvider = props.getProperty(KEY_STORE_PROVIDER);

		trustManagerFactoryProvider = props.getProperty(TRUST_MANAGER_FACTORY_PROVIDER);
		keyManagerFactoryProvider = props.getProperty(KEY_MANAGER_FACTORY_PROVIDER);

		trustStoreType = props.getProperty(TRUST_STORE_TYPE);
		keyStoreType = props.getProperty(KEY_STORE_TYPE);

		if (props.getProperty(TRUST_STORE_PASSWORD) != null) {
			trustStorePass = props.getProperty(TRUST_STORE_PASSWORD).toCharArray();
		} else {
			trustStorePass = null;
		}

		if (props.getProperty(KEY_STORE_PASSWORD) != null) {
			keyStorePass = props.getProperty(KEY_STORE_PASSWORD).toCharArray();
		} else {
			keyStorePass = null;
		}

		trustStoreFile = props.getProperty(TRUST_STORE_FILE);
		keyStoreFile = props.getProperty(KEY_STORE_FILE);

		keyStoreUrl = null;
		trustStoreUrl = null;

		trustStoreBytes = null;
		keyStoreBytes = null;

		trustStore = null;
		keyStore = null;

		securityProtocol = "TLS";

		return this;
	}

	/**
	 * Retrieve the SSL context configuration from the system properties.
	 *
	 * @return updated SSL configurator instance.
	 */
	public SslConfigurator retrieve() {
		trustStoreProvider = System.getProperty(TRUST_STORE_PROVIDER);
		keyStoreProvider = System.getProperty(KEY_STORE_PROVIDER);

		trustManagerFactoryProvider = System.getProperty(TRUST_MANAGER_FACTORY_PROVIDER);
		keyManagerFactoryProvider = System.getProperty(KEY_MANAGER_FACTORY_PROVIDER);

		trustStoreType = System.getProperty(TRUST_STORE_TYPE);
		keyStoreType = System.getProperty(KEY_STORE_TYPE);

		final String trustStorePassword = System.getProperty(TRUST_STORE_PASSWORD);
		if (trustStorePassword != null) {
			trustStorePass = trustStorePassword.toCharArray();
		} else {
			trustStorePass = null;
		}

		final String keyStorePassword = System.getProperty(KEY_STORE_PASSWORD);
		if (keyStorePassword != null) {
			keyStorePass = keyStorePassword.toCharArray();
		} else {
			keyStorePass = null;
		}

		trustStoreFile = System.getProperty(TRUST_STORE_FILE);
		keyStoreFile = System.getProperty(KEY_STORE_FILE);

		trustStoreUrl = null;
		keyStoreUrl = null;

		trustStoreBytes = null;
		keyStoreBytes = null;

		trustStore = null;
		keyStore = null;

		securityProtocol = "TLS";

		return this;
	}

	/**
	 * Select protocols to be used by the connector based on configured
	 * inclusion and exclusion lists as well as enabled and supported protocols.
	 * 
	 * @param enabledProtocols
	 *            Array of enabled protocols
	 * @param supportedProtocols
	 *            Array of supported protocols
	 */
	public void selectProtocols(String[] enabledProtocols, String[] supportedProtocols) {
		Set<String> selected_protocols = new LinkedHashSet<>();

		// Set the starting protocols - either from the included or enabled list
		if (!_includeProtocols.isEmpty()) {
			// Use only the supported included protocols
			for (String protocol : _includeProtocols) {
				if (Arrays.asList(supportedProtocols).contains(protocol))
					selected_protocols.add(protocol);
				else {
					LOGGER.info("Protocol {} not supported in {}", protocol, Arrays.asList(supportedProtocols));
				}
			}
		} else {
			selected_protocols.addAll(Arrays.asList(enabledProtocols));
		}

		// Remove any excluded protocols
		selected_protocols.removeAll(_excludeProtocols);

		if (selected_protocols.isEmpty()) {
			LOGGER.warn("No selected protocols from {}", Arrays.asList(supportedProtocols));
		}

		_selectedProtocols = selected_protocols.toArray(new String[selected_protocols.size()]);

	}

	/**
	 * Select cipher suites to be used by the connector based on configured
	 * inclusion and exclusion lists as well as enabled and supported cipher
	 * suite lists.
	 * 
	 * @param enabledCipherSuites
	 *            Array of enabled cipher suites
	 * @param supportedCipherSuites
	 *            Array of supported cipher suites
	 */
	protected void selectCipherSuites(String[] enabledCipherSuites, String[] supportedCipherSuites) {
		List<String> selected_ciphers = new ArrayList<>();

		// Set the starting ciphers - either from the included or enabled list
		if (_includeCipherSuites.isEmpty()) {
			selected_ciphers.addAll(Arrays.asList(enabledCipherSuites));
		} else {
			processIncludeCipherSuites(supportedCipherSuites, selected_ciphers);
		}

		removeExcludedCipherSuites(selected_ciphers);

		if (selected_ciphers.isEmpty()) {
			LOGGER.warn("No supported ciphers from {}", Arrays.asList(supportedCipherSuites));
		}

		_selectedCipherSuites = selected_ciphers.toArray(new String[selected_ciphers.size()]);
	}

	protected void processIncludeCipherSuites(String[] supportedCipherSuites, List<String> selected_ciphers) {
		for (String cipherSuite : _includeCipherSuites) {
			Pattern p = Pattern.compile(cipherSuite);
			boolean added = false;
			for (String supportedCipherSuite : supportedCipherSuites) {
				Matcher m = p.matcher(supportedCipherSuite);
				if (m.matches()) {
					added = true;
					selected_ciphers.add(supportedCipherSuite);
				}

			}
			if (!added) {
				LOGGER.info("No Cipher matching '{}' is supported", cipherSuite);
			}
		}
	}

	protected void removeExcludedCipherSuites(List<String> selected_ciphers) {
		for (String excludeCipherSuite : _excludeCipherSuites) {
			Pattern excludeCipherPattern = Pattern.compile(excludeCipherSuite);
			for (Iterator<String> i = selected_ciphers.iterator(); i.hasNext();) {
				String selectedCipherSuite = i.next();
				Matcher m = excludeCipherPattern.matcher(selectedCipherSuite);
				if (m.matches())
					i.remove();
			}
		}
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		SslConfigurator that = (SslConfigurator) o;
		return Objects.equals(keyStore, that.keyStore) && Objects.equals(trustStore, that.trustStore) && Objects.equals(trustStoreProvider, that.trustStoreProvider)
				&& Objects.equals(keyStoreProvider, that.keyStoreProvider) && Objects.equals(trustStoreType, that.trustStoreType) && Objects.equals(keyStoreType, that.keyStoreType)
				&& Arrays.equals(trustStorePass, that.trustStorePass) && Arrays.equals(keyStorePass, that.keyStorePass) && Arrays.equals(keyPass, that.keyPass)
				&& Objects.equals(trustStoreFile, that.trustStoreFile) && Objects.equals(keyStoreFile, that.keyStoreFile) && Objects.equals(trustStoreUrl, that.trustStoreUrl)
				&& Objects.equals(keyStoreUrl, that.keyStoreUrl) && Arrays.equals(trustStoreBytes, that.trustStoreBytes) && Arrays.equals(keyStoreBytes, that.keyStoreBytes)
				&& Objects.equals(trustManagerFactoryAlgorithm, that.trustManagerFactoryAlgorithm) && Objects.equals(keyManagerFactoryAlgorithm, that.keyManagerFactoryAlgorithm)
				&& Objects.equals(trustManagerFactoryProvider, that.trustManagerFactoryProvider) && Objects.equals(keyManagerFactoryProvider, that.keyManagerFactoryProvider)
				&& Objects.equals(securityProtocol, that.securityProtocol);
	}

	@Override
	public int hashCode() {
		int result = Objects.hash(keyStore, trustStore, trustStoreProvider, keyStoreProvider, trustStoreType, keyStoreType, trustStoreFile, keyStoreFile, trustStoreUrl, keyStoreUrl,
				trustManagerFactoryAlgorithm, keyManagerFactoryAlgorithm, trustManagerFactoryProvider, keyManagerFactoryProvider, securityProtocol, trustStorePass, keyStorePass, keyPass,
				trustStoreBytes, keyStoreBytes);
		return result;
	}
}
