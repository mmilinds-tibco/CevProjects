package com.ceva.eai.bwce.generic.cfw.pgp;

import java.io.Serializable;

/**
 *
 * @author nlou
 */
public class PGPEncryptionConfigConsumerOptions implements Serializable {
	private static final long serialVersionUID = 1L;
		
    private String[] decryptionKey;
    private String[] decryptionPassphrase;
    private String[] verificationCert;
    private boolean verify;
    private boolean decrypt;

    public PGPEncryptionConfigConsumerOptions() {
    }

    /**
     * @return the decryptionKey
     */
    public String[] getDecryptionKey() {
        return decryptionKey;
    }

    /**
     * @param decryptionKey the decryptionKey to set
     */
    public void setDecryptionKey(String[] decryptionKey) {
        this.decryptionKey = decryptionKey;
    }

    /**
     * @return the decryptionPassphrase
     */
    public String[] getDecryptionPassphrase() {
        return decryptionPassphrase;
    }

    /**
     * @param decryptionPassphrase the decryptionPassphrase to set
     */
    public void setDecryptionPassphrase(String[] decryptionPassphrase) {
        this.decryptionPassphrase = decryptionPassphrase;
    }

    /**
     * @return the verificationCert
     */
    public String[] getVerificationCert() {
        return verificationCert;
    }

    /**
     * @param verificationCert the verificationCert to set
     */
    public void setVerificationCert(String[] verificationCert) {
        this.verificationCert = verificationCert;
    }

    /**
     * @return the verify
     */
    public boolean isVerify() {
        return verify;
    }

    /**
     * @param verify the verify to set
     */
    public void setVerify(boolean verify) {
        this.verify = verify;
    }

    /**
     * @return the decrypt
     */
    public boolean isDecrypt() {
        return decrypt;
    }

    /**
     * @param decrypt the decrypt to set
     */
    public void setDecrypt(boolean decrypt) {
        this.decrypt = decrypt;
    }
    
    
}
