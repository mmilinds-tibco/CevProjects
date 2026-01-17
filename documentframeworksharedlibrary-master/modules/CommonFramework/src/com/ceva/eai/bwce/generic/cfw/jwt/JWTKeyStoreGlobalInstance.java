package com.ceva.eai.bwce.generic.cfw.jwt;

import java.io.Serializable;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.fusionauth.jwks.JSONWebKeySetHelper;
import io.fusionauth.jwks.domain.JSONWebKey;
import io.fusionauth.jwt.InvalidJWTException;
import io.fusionauth.jwt.Verifier;
import io.fusionauth.jwt.json.Mapper;
import io.fusionauth.jwt.rsa.RSAVerifier;

/**
 *
 * @author nlou
 */
public class JWTKeyStoreGlobalInstance implements Serializable {
	private static final long serialVersionUID = 1L;
	private static final String NAME = "[" + JWTKeyStoreGlobalInstance.class.getSimpleName() + "]";
	private Logger LOGGER = LoggerFactory.getLogger(getClass().getName());
	private final String endpointJWKS;
	private final List<JSONWebKey> webKeys = Collections.synchronizedList(new ArrayList<>());

	private final ConcurrentMap<String, Verifier> verifiers = new ConcurrentHashMap<>();
	private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
	private final UpdateRunner updateRunner = new UpdateRunner();
	private final int updateIntervalMin;
	private ScheduledFuture<?> updateRunnerFuture;

	public JWTKeyStoreGlobalInstance(final String endpointJWKS, final int updateIntervalMin) {
		this.endpointJWKS = endpointJWKS;
		this.updateIntervalMin = updateIntervalMin;
		if (initialize()) {
			startUpdater();
		}
	}

	public void cleanup() {
		synchronized (this) {
			shutdownUpdater();
			webKeys.clear();
			verifiers.clear();
			LOGGER.info("{} Cleared JWKS keys and verifiers for endpoint {} ", NAME, endpointJWKS);
		}
	}

	protected String getEndpointJWKS() {
		return endpointJWKS;
	}

	protected List<JSONWebKey> getWebKeyList() {
		return webKeys;
	}

	protected Map<String, Verifier> getTokenVerifiers() {
		return verifiers;
	}

	synchronized private boolean initialize() {
		if (endpointJWKS == null || endpointJWKS.length() == 0) {
			// throw new RuntimeException("No JWKS endpoint url was assigned");
			return false;
		}
		LOGGER.info("{} Initializing JWKS from endpoint {}", NAME, endpointJWKS);
		List<JSONWebKey> keys = JSONWebKeySetHelper.retrieveKeysFromJWKS(endpointJWKS);
		webKeys.clear();
		webKeys.addAll(keys);
		LOGGER.info("{} Added {} keys from JWKS endpoint {}", NAME, webKeys.size(), endpointJWKS);
		initializeVerifiers();
		LOGGER.info("{} Initialized JWKS from endpoint {}", NAME, endpointJWKS);
		return true;
	}

	synchronized private void initializeVerifiers() {
		webKeys.forEach(key -> {
			try {
				LOGGER.debug("{} In initializeVerifiers", NAME);
				String json = key.toJSON();
				LOGGER.debug("{} Key: {} ", NAME, key.toString());
				byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
				JSONWebKey jwk = Mapper.deserialize(bytes, JSONWebKey.class);
				PublicKey publicKey = JSONWebKey.parse(jwk);
				Verifier verifier = RSAVerifier.newVerifier((RSAPublicKey) publicKey);
				verifiers.put(jwk.kid, verifier);
				LOGGER.debug(verifiers.toString());
				LOGGER.info("{} Added verifier from url :{} and kdi:{}", NAME, endpointJWKS, key.kid);
			} catch (InvalidJWTException e) {
				LOGGER.warn("{} Ignored verifier from url:{} and kdi:{} as it is invalid: {}", NAME, updateIntervalMin,
						key.kid, e);
			}
		});
		LOGGER.info("{} Number of keys: {}, verifiers:{} ", NAME, webKeys.size(), verifiers.size());
	}

	private void startUpdater() {
		if (endpointJWKS == null || endpointJWKS.length() == 0) {
			return;
		}
		if (updateRunnerFuture == null) {
			updateRunnerFuture = scheduler.scheduleWithFixedDelay(updateRunner, 0, updateIntervalMin, TimeUnit.MINUTES);
			LOGGER.info("{} Started update scheduler", NAME);
		}
	}

	private void pauzeUpdater() {
		if (updateRunnerFuture != null && !updateRunnerFuture.isDone() && !updateRunnerFuture.isCancelled()) {
			updateRunnerFuture.cancel(true);
			updateRunnerFuture = null;
			LOGGER.info("{} Stopped update scheduler", NAME);
		}
	}

	private void shutdownUpdater() {
		pauzeUpdater();
		scheduler.shutdown();
		try {
			int i = 0;
			while (!scheduler.awaitTermination(10, TimeUnit.SECONDS) && i++ < 3) {
				Thread.currentThread().join(100);
			}
			if (!scheduler.isTerminated()) {
				scheduler.shutdownNow();
			}
			LOGGER.info("{} Shutdown scheduler", NAME);
		} catch (InterruptedException ie) {
			LOGGER.warn("{} Shutdown scheduler interupted", NAME);
		}
	}

	private String getTokenXML(JWTToken tokenObj) throws Exception {
		StringWriter sw = new StringWriter();
		JAXBContext context = JAXBContext.newInstance(JWTToken.class);
		Marshaller mar = context.createMarshaller();
		mar.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
		mar.marshal(tokenObj, sw);
		LOGGER.info(NAME + String.format("Token with name : %s, TokenXML:%s", tokenObj.toString(), sw.toString()));

		return sw.toString();
	}

	private class UpdateRunner implements Runnable {

		@Override
		public void run() {
			try {
				initialize();
			} catch (Exception e) {
				LOGGER.error("Unable to (re)initialize JWKS provided local keystore " + e, e);
			}
		}

	}

	public String parseJWT(boolean recodeToken, boolean recodeTokenPadding, String token) throws Exception {
		JWTUtility jwtUtil = new JWTUtility().withVerifiers(verifiers).withRecodeToken(recodeToken)
				.withPadRecodedToken(recodeTokenPadding);
		JWTToken tokenObj = jwtUtil.parseToken(token);

		return getTokenXML(tokenObj);
	}

	public String validateJWT(boolean recodeToken, boolean recodeTokenPadding, String token, int clockSkew)
			throws Exception {

		JWTUtility jwtUtil = new JWTUtility().withVerifiers(verifiers).withRecodeToken(recodeToken)
				.withPadRecodedToken(recodeTokenPadding);
		JWTToken tokenObj = jwtUtil.verifyToken(token, clockSkew);

		return getTokenXML(tokenObj);
	}

	public String validateJWT(boolean recodeToken, boolean recodeTokenPadding, String token, int clockSkew,
			String verifierType, String PublicKeyReference) throws Exception {

		JWTUtility jwtUtil = new JWTUtility().withVerifiers(verifiers).withRecodeToken(recodeToken)
				.withPadRecodedToken(recodeTokenPadding).withVerifierType(verifierType)
				.withPublicKeyReference(PublicKeyReference);
		JWTToken tokenObj = jwtUtil.verifyTokenUsingPublicKey(token, clockSkew);

		return getTokenXML(tokenObj);
	}

}
