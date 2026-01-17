package com.ceva.eai.bwce.generic.cfw.pgp;

import java.io.Serializable;

/**
 *
 * @author nlou
 */
public class PGPEncryptConfigProducerOptions implements Serializable {
	private static final long serialVersionUID = 1L;
	private String[] encryptionRecipient;
    private String encryptionPassphrase;
    private String encryptionMethod;
    private String encryptionAlgorithm;
    private String[] signingSignature;
    private String[] signingInlineSignature;
    private String[] signingDetachedSignature;
    private String signingHashAlgorithm;
    private boolean asciiArmor = true;
    private String fileName;
    private boolean signingClearText;
    private boolean applyCRLFLinefeedEncoding;
    private boolean encrypt;
    private boolean sign;
    private boolean encryptCommunications = true;
    private String comment;

    public PGPEncryptConfigProducerOptions() {
    }

    
    /**
     * @return the encryptionRecipient
     */
    public String[] getEncryptionRecipient() {
        return encryptionRecipient;
    }

    public boolean isSigningClearText() {
        return signingClearText;
    }

    public void setSigningClearText(boolean signingClearText) {
        this.signingClearText = signingClearText;
    }
    
    /**
     * @param encryptionRecipient the encryptionRecipient to set
     */
    public void setEncryptionRecipient(String[] encryptionRecipient) {
        this.encryptionRecipient = encryptionRecipient;
    }

    /**
     * @return the encryptionPassphrase
     */
    public String getEncryptionPassphrase() {
        return encryptionPassphrase;
    }

    /**
     * @param encryptionPassphrase the encryptionPassphrase to set
     */
    public void setEncryptionPassphrase(String encryptionPassphrase) {
        this.encryptionPassphrase = encryptionPassphrase;
    }

    /**
     * @return the encryptionMethod
     */
    public String getEncryptionMethod() {
        return encryptionMethod;
    }

    /**
     * @param encryptionMethod the encryptionMethod to set
     */
    public void setEncryptionMethod(String encryptionMethod) {
        this.encryptionMethod = encryptionMethod;
    }

    /**
     * @return the encryptionAlgorithm
     */
    public String getEncryptionAlgorithm() {
        return encryptionAlgorithm;
    }

    /**
     * @param encryptionAlgorithm the encryptionAlgorithm to set
     */
    public void setEncryptionAlgorithm(String encryptionAlgorithm) {
        this.encryptionAlgorithm = encryptionAlgorithm;
    }

    /**
     * @return the signingHashAlgorithm
     */
    public String getSigningHashAlgorithm() {
        return signingHashAlgorithm;
    }

    /**
     * @param signingHashAlgorithm the signingHashAlgorithm to set
     */
    public void setSigningHashAlgorithm(String signingHashAlgorithm) {
        this.signingHashAlgorithm = signingHashAlgorithm;
    }

    /**
     * @return the asciiArmor
     */
    public boolean isAsciiArmor() {
        return asciiArmor;
    }

    /**
     * @param asciiArmor the asciiArmor to set
     */
    public void setAsciiArmor(boolean asciiArmor) {
        this.asciiArmor = asciiArmor;
    }

    /**
     * @return the fileName
     */
    public String getFileName() {
        return fileName;
    }

    /**
     * @param fileName the fileName to set
     */
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }


    /**
     * @return the applyCRLFLinefeedEncoding
     */
    public boolean isApplyCRLFLinefeedEncoding() {
        return applyCRLFLinefeedEncoding;
    }

    /**
     * @param applyCRLFLinefeedEncoding the applyCRLFLinefeedEncoding to set
     */
    public void setApplyCRLFLinefeedEncoding(boolean applyCRLFLinefeedEncoding) {
        this.applyCRLFLinefeedEncoding = applyCRLFLinefeedEncoding;
    }

    /**
     * @return the signingSignature
     */
    public String[] getSigningSignature() {
        return signingSignature;
    }

    /**
     * @param signingSignature the signingSignature to set
     */
    public void setSigningSignature(String[] signingSignature) {
        this.signingSignature = signingSignature;
    }

    /**
     * @return the signingInlineSignature
     */
    public String[] getSigningInlineSignature() {
        return signingInlineSignature;
    }

    /**
     * @param signingInlineSignature the signingInlineSignature to set
     */
    public void setSigningInlineSignature(String[] signingInlineSignature) {
        this.signingInlineSignature = signingInlineSignature;
    }

    /**
     * @return the signingDetachedSignature
     */
    public String[] getSigningDetachedSignature() {
        return signingDetachedSignature;
    }

    /**
     * @param signingDetachedSignature the signingDetachedSignature to set
     */
    public void setSigningDetachedSignature(String[] signingDetachedSignature) {
        this.signingDetachedSignature = signingDetachedSignature;
    }

    /**
     * @return the encrypt
     */
    public boolean isEncrypt() {
        return encrypt;
    }

    /**
     * @param encrypt the encrypt to set
     */
    public void setEncrypt(boolean encrypt) {
        this.encrypt = encrypt;
    }

    /**
     * @return the sign
     */
    public boolean isSign() {
        return sign;
    }

    /**
     * @param sign the sign to set
     */
    public void setSign(boolean sign) {
        this.sign = sign;
    }

    /**
     * @return the encryptCommunications
     */
    public boolean isEncryptCommunications() {
        return encryptCommunications;
    }

    /**
     * @param encryptCommunications the encryptCommunications to set
     */
    public void setEncryptCommunications(boolean encryptCommunications) {
        this.encryptCommunications = encryptCommunications;
    }

    /**
     * @return the comment
     */
    public String getComment() {
        return comment;
    }

    /**
     * @param comment the comment to set
     */
    public void setComment(String comment) {
        this.comment = comment;
    }


}
