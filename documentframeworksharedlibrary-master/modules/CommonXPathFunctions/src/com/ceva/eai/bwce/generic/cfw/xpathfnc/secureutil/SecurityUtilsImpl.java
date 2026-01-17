/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ceva.eai.bwce.generic.cfw.xpathfnc.secureutil;

import java.io.File;
import java.io.FileInputStream;
import java.math.BigInteger;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

import com.tibco.xml.cxf.common.annotations.*;

/**
 *
 * @author nlou
 */
@XPathFunctionGroup(category = "Ceva Security Functions", prefix = "secure", namespace = "urn:ceva:eai:bwce:cfw:doc:xpathfnc:secureutil", helpText = "Ceva security functions")
public class SecurityUtilsImpl {

	private byte[] getSHA256Hash(String value) {
		byte[] hash = new byte[0];
		MessageDigest digest;
		try {
			digest = MessageDigest.getInstance("SHA-256");
			digest.reset();
			hash = digest.digest(value.getBytes());
		} catch (NoSuchAlgorithmException e1) {
			throw new RuntimeException("Unable to get SHA256 hash:" + e1, e1);
		}
		return hash;
	}

	@XPathFunction(helpText = "Returns the SHA256 string from HashHex", parameters = { @XPathFunctionParameter(name = "value", optional = false, optionalValue = "") })
	public String getSHA256HashHex(String value) {
		byte[] data = getSHA256Hash(value);
		return String.format("%0" + (data.length * 2) + "X", new BigInteger(1, data));
	}

	@XPathFunction(helpText = "Returns the SHA256 string from HashBase64", parameters = { @XPathFunctionParameter(name = "value", optional = false, optionalValue = "") })
	public String getSHA256HashBase64(String value) {
		byte[] data = getSHA256Hash(value);
		return Base64.getEncoder().encodeToString(data);
	}

	private byte[] getSHA512Hash(String value) {
		byte[] hash = new byte[0];
		MessageDigest digest;
		try {
			digest = MessageDigest.getInstance("SHA-512");
			digest.reset();
			hash = digest.digest(value.getBytes());
		} catch (NoSuchAlgorithmException e1) {
			throw new RuntimeException("Unable to get SHA512 hash:" + e1, e1);
		}
		return hash;
	}

	@XPathFunction(helpText = "Returns the SHA512 string from HashHex", parameters = { @XPathFunctionParameter(name = "value", optional = false, optionalValue = "") })
	public String getSHA512HashHex(String value) {
		byte[] data = getSHA512Hash(value);
		return String.format("%0" + (data.length * 2) + "X", new BigInteger(1, data));
	}

	@XPathFunction(helpText = "Returns the SHA512 string from HashBase64", parameters = { @XPathFunctionParameter(name = "value", optional = false, optionalValue = "") })
	public String getSHA512HashBase64(String value) {
		byte[] data = getSHA512Hash(value);
		return Base64.getEncoder().encodeToString(data);
	}

	private byte[] getHashMultiSource(String algorithm, String[] values) {
		byte[] hash = new byte[0];
		MessageDigest digest;
		try {
			digest = MessageDigest.getInstance(algorithm);
			digest.reset();
			for (String value : values) {
				String val = value;
				boolean isFile = false;
				if (value.contains("||")) {
					String[] kvp = value.split("\\|\\|");
					val = kvp[0];
					isFile = Boolean.parseBoolean(kvp[1]);
				}
				if (isFile) {
					File inFile = new File(val);
					if (inFile.exists()) {
						DigestInputStream dis = new DigestInputStream(new FileInputStream(val), digest);
						try {
							byte[] buffer = new byte[1024];
							while (dis.read(buffer) != -1) {
								// consume
							}
						} finally {
							dis.close();
						}
					} 
				} else {
					digest.update(val.getBytes());
				}
			}
			hash = digest.digest();
		} catch (IOException | NoSuchAlgorithmException e1) {
			throw new RuntimeException("Unable to get " + algorithm + " hash:" + e1, e1);
		}
		return hash;
	}

	private byte[] getHash(String algorithm, String value) {
		byte[] hash = new byte[0];
		MessageDigest digest;
		try {
			digest = MessageDigest.getInstance(algorithm);
			digest.reset();
			hash = digest.digest(value.getBytes());
		} catch (NoSuchAlgorithmException e1) {
			throw new RuntimeException("Unable to get " + algorithm + " hash:" + e1, e1);
		}
		return hash;
	}

	@XPathFunction(helpText = "Returns the Hash value of a string", parameters = { @XPathFunctionParameter(name = "algorithm", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "encodingSchema", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "value", optional = false, optionalValue = "") })
	public String getHash(String algorithm, String encodingSchema, String value) {
		String result;
		byte[] hash = getHash(algorithm, value);
		if ("BASE64".equalsIgnoreCase(encodingSchema)) {
			result = Base64.getEncoder().encodeToString(hash);

		} else {
			result = String.format("%0" + (hash.length * 2) + "X", new BigInteger(1, hash));
		}
		return result;
	}

	@XPathFunction(helpText = "", parameters = { @XPathFunctionParameter(name = "algorithm", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "encodingSchema", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "value", optional = false, optionalValue = "") })
	public String getHashMultiSource(String algorithm, String encodingSchema, String value) {
		String result;
		String[] valArray = value.split("\\@\\@");
		byte[] hash = getHashMultiSource(algorithm, valArray);
		if ("BASE64".equalsIgnoreCase(encodingSchema)) {
			result = Base64.getEncoder().encodeToString(hash);
		} else {
			result = String.format("%0" + (hash.length * 2) + "X", new BigInteger(1, hash));
		}
		return result;

	}

	@XPathFunction(helpText = "Returns the encrypted string with given parameters", parameters = { @XPathFunctionParameter(name = "cipherTransformation", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "encryptionAlgorithm", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "secretKeyStr", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "strToEncrypt", optional = false, optionalValue = "") })
	public String encrypt(String cipherTransformation, String encryptionAlgorithm, String secretKeyStr, String strToEncrypt) {
		try {
			Cipher cipher = Cipher.getInstance(cipherTransformation);
			byte[] key = secretKeyStr.getBytes();
			SecretKeySpec secretKey = new SecretKeySpec(key, encryptionAlgorithm);
			IvParameterSpec ivparameterspec = new IvParameterSpec(key);
			cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivparameterspec);
			byte[] cipherText = cipher.doFinal(strToEncrypt.getBytes("UTF8"));
			return Base64.getEncoder().encodeToString(cipherText);
		} catch (UnsupportedEncodingException | InvalidAlgorithmParameterException | InvalidKeyException | NoSuchAlgorithmException | BadPaddingException | IllegalBlockSizeException | NoSuchPaddingException e) {
			throw new RuntimeException(e);
		}
	}

	@XPathFunction(helpText = "Returns the decrypted string with given parameters", parameters = { @XPathFunctionParameter(name = "cipherTransformation", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "encryptionAlgorithm", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "secretKeyStr", optional = false, optionalValue = ""), @XPathFunctionParameter(name = "strToDecrypt", optional = false, optionalValue = "") })
	public String decrypt(String cipherTransformation, String encryptionAlgorithm, String secretKeyStr, String strToDecrypt) {
		try {
			Cipher cipher = Cipher.getInstance(cipherTransformation);
			byte[] key = secretKeyStr.getBytes();
			SecretKeySpec secretKey = new SecretKeySpec(key, encryptionAlgorithm);
			IvParameterSpec ivparameterspec = new IvParameterSpec(key);
			cipher.init(Cipher.DECRYPT_MODE, secretKey, ivparameterspec);
			byte[] cipherText = Base64.getDecoder().decode(strToDecrypt.getBytes("UTF8"));
			String decryptedText = new String(cipher.doFinal(cipherText), "UTF-8");
			return decryptedText;
		} catch (UnsupportedEncodingException | InvalidAlgorithmParameterException | InvalidKeyException | NoSuchAlgorithmException | BadPaddingException | IllegalBlockSizeException | NoSuchPaddingException e) {
			throw new RuntimeException(e);
		}
	}

}
