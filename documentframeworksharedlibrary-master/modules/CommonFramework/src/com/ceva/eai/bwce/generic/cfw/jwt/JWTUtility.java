package com.ceva.eai.bwce.generic.cfw.jwt;

import io.fusionauth.jwt.JWTException;
import io.fusionauth.jwt.JWTExpiredException;
import io.fusionauth.jwt.JWTUtils;
import io.fusionauth.jwt.Verifier;
import io.fusionauth.jwt.domain.JWT;
import io.fusionauth.jwt.ec.ECVerifier;
import io.fusionauth.jwt.hmac.HMACVerifier;
import io.fusionauth.jwt.rsa.RSAVerifier;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Base64;
import java.util.Base64.Encoder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 *
 * @author nlou
 */
public class JWTUtility {	
	private static final String NAME = "[" + JWTUtility.class.getSimpleName() + "]";
	private Logger LOGGER = LoggerFactory.getLogger(getClass().getName());
	

    private boolean recodeToken = false;
    private boolean padRecodedToken = false;
    private String verifierType;
    private String publicKeyReference;
    private Map<String, Verifier> verifiers;


    public JWTUtility withPadRecodedToken(boolean padRecodedToken) {
        this.padRecodedToken = padRecodedToken;
        return this;
    }

    public JWTUtility withRecodeToken(boolean recodeToken) {
        this.recodeToken = recodeToken;
        return this;
    }

    public JWTUtility withPublicKeyReference(String publicKeyReference) {
        this.publicKeyReference = publicKeyReference;
        return this;
    }

    public JWTUtility withVerifierType(String verifierType) {
        this.verifierType = verifierType;
        return this;
    }
    
    public JWTUtility withVerifiers(Map<String, Verifier> verifiers) {
    	this.verifiers = verifiers;
    	return this;
    }


    private String recodeToken(final String token) throws IOException {
        String[] jwt_tokens = token.split("\\.");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        for (int i = 0; i < jwt_tokens.length; i++) {
            String part = jwt_tokens[i];
            byte[] decodedPart;
            try {
                decodedPart = Base64.getUrlDecoder().decode(part);
            } catch (IllegalArgumentException e) {
                decodedPart = Base64.getDecoder().decode(part);
            }
            Encoder encoder = Base64.getUrlEncoder();
            if (padRecodedToken) {
                encoder = encoder.withoutPadding();
            }

            baos.write(encoder.encode(decodedPart));
            if (i < jwt_tokens.length - 1) {
                baos.write('.');
            }
        }
        String token_urlencoded = baos.toString();
        return token_urlencoded;
    }

    public JWTToken verifyToken(final String token, final int clockSkew) throws Exception {
        String jwt_token = token;
        if (recodeToken) {
            jwt_token = recodeToken(token);
        }
        LOGGER.debug("{} In verifyToken {}", NAME, verifiers);
        JWT jwt = null;
        try {
            jwt = JWT.getDecoder().withClockSkew(clockSkew).decode(jwt_token, verifiers);
            LOGGER.debug("{} JWT: {}", NAME, jwt.toString());
        } catch (JWTExpiredException jee) {
            ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC);
            if (jee.getMessage() == null) {
                throw new JWTException(jee.getClass().getName() + ": JWT Token is expired at curtimestamp of " + now.toEpochSecond(), jee);
            } else {
                throw new JWTException(jee.getClass().getName() + ": " + jee.getMessage() + " at curtimestamp of " + now.toEpochSecond(), jee);
            }
        }
        return JWTToken.Builder.getBuilder(jwt).build();
    }

    public JWTToken parseToken(final String token) throws Exception {
        String jwt_token = token;
        if (recodeToken) {
            jwt_token = recodeToken(token);
        }
        JWT jwt = null;
        try {
            jwt = JWTUtils.decodePayload(jwt_token);
        } catch (JWTExpiredException jee) {
            ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC);
            if (jee.getMessage() == null) {
                throw new JWTException(jee.getClass().getName() + ": JWT Token is expired at curtimestamp of " + now.toEpochSecond(), jee);
            } else {
                throw new JWTException(jee.getClass().getName() + ": " + jee.getMessage() + " at curtimestamp of " + now.toEpochSecond(), jee);
            }
        }
        return JWTToken.Builder.getBuilder(jwt).build();
    }

    public JWTToken verifyTokenUsingPublicKey(final String token, final int clockSkew) throws Exception {
        if (publicKeyReference == null || publicKeyReference.isEmpty()) {
            throw new Exception("No public key reference provided!");
        }
        if (verifierType == null || verifierType.isEmpty()) {
            throw new Exception("No verified type provided!");
        }

        String jwt_token = token;
        if (recodeToken) {
            jwt_token = recodeToken(token);
        }
        Verifier verifier;
        switch (verifierType.toUpperCase()) {
            case "RSA":
                verifier = RSAVerifier.newVerifier(Paths.get(publicKeyReference));
                break;
            case "HMAC":
                verifier = HMACVerifier.newVerifier(Paths.get(publicKeyReference));
                break;
            case "EC":
            default:
                verifier = ECVerifier.newVerifier(Paths.get(publicKeyReference));
                break;
        }

        JWT jwt = null;
        try {
            jwt = JWT.getDecoder().withClockSkew(clockSkew).decode(jwt_token, verifier);
        } catch (JWTExpiredException jee) {
            if (jee.getMessage() == null) {
                throw new JWTException(jee.getClass().getName() + ": JWT Token is expired", jee);
            }
        }
        return JWTToken.Builder.getBuilder(jwt).build();
    }


}
