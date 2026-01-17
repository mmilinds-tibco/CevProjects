package com.ceva.eai.bwce.generic.cfw.pgp;

import java.io.Serializable;
import java.text.SimpleDateFormat;

/**
 *
 * @author nlou
 */
public class PGPEncryptConfiguration implements Serializable {
	private static final long serialVersionUID = 1L;

	public static final SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
	private String keyStoreBasePath = "";

	/**
	 * @return the keyStoreBasePath
	 */
	public String getKeyStoreBasePath() {
		return keyStoreBasePath;
	}

	/**
	 * @param keyStoreBasePath the keyStoreBasePath to set
	 */
	public void setKeyStoreBasePath(String keyStoreBasePath) {
		this.keyStoreBasePath = keyStoreBasePath;
	}

}
