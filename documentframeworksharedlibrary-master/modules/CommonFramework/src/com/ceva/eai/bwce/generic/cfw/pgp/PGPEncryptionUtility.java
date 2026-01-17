package com.ceva.eai.bwce.generic.cfw.pgp;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import org.bouncycastle.openpgp.PGPPublicKeyRing;
import org.bouncycastle.openpgp.PGPSecretKeyRing;
import org.bouncycastle.util.io.Streams;
import org.pgpainless.PGPainless;
import org.pgpainless.algorithm.DocumentSignatureType;
import org.pgpainless.algorithm.HashAlgorithm;
import org.pgpainless.algorithm.SymmetricKeyAlgorithm;
import org.pgpainless.decryption_verification.ConsumerOptions;
import org.pgpainless.decryption_verification.DecryptionStream;
import org.pgpainless.decryption_verification.OpenPgpMetadata;
import org.pgpainless.encryption_signing.EncryptionOptions;
import org.pgpainless.encryption_signing.EncryptionResult;
import org.pgpainless.encryption_signing.EncryptionStream;
import org.pgpainless.encryption_signing.ProducerOptions;
import org.pgpainless.encryption_signing.SigningOptions;
import org.pgpainless.key.SubkeyIdentifier;
import org.pgpainless.key.protection.SecretKeyRingProtector;
import org.pgpainless.util.Passphrase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.model.Document;
import com.ceva.eai.bwce.generic.cfw.model.DocumentBuilder;
import com.ceva.eai.bwce.generic.cfw.model.DocumentManagedFactory;
import com.ceva.eai.bwce.generic.cfw.model.DocumentProperties;
import com.ceva.eai.bwce.generic.cfw.model.DocumentProperty;

/**
 *
 * @author nlou
 */
public class PGPEncryptionUtility {
	private Logger LOGGER = LoggerFactory.getLogger(getClass().getName());
	private static final String NAME = "[" + PGPEncryptionUtility.class.getSimpleName() + "]";
    private static final DateFormat rfc3339 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
    /**
     * A number formatting object to format the the timezone offset info in RFC3339 output.
     */
    private static final NumberFormat doubleDigit = new DecimalFormat("00");

	public PGPEncryptionUtility() {
	}

	private String dateToRFC3339(Date d) {
        String rfc = "";
        if (d != null) {
            StringBuilder result = new StringBuilder(rfc3339.format(d));
            Calendar cal = new GregorianCalendar();
            cal.setTime(d);
            cal.setTimeZone(TimeZone.getDefault());
            int offset_millis = cal.get(Calendar.ZONE_OFFSET) + cal.get(Calendar.DST_OFFSET);
            int offset_hours = Math.abs(offset_millis / (1000 * 60 * 60));
            int offset_minutes = Math.abs((offset_millis / (1000 * 60)) % 60);
            if (offset_millis == 0) {
                result.append("Z");
            } else {
                result.append((offset_millis > 0) ? "+" : "-").append(doubleDigit.format(offset_hours)).append(":")
                        .append(doubleDigit.format(offset_minutes));
            }
            rfc = result.toString();
        }
        return rfc;
    }

    private boolean isEmpty(String str) {
        return (str == null) || (str.length() == 0);
    }

    private PGPSecretKeyRing getSecret(PGPEncryptConfiguration config, String alias) throws FileNotFoundException, IOException {
        PGPSecretKeyRing key;
        File secretFile = new File(config.getKeyStoreBasePath(), alias + ".key");
        try ( FileInputStream is = new FileInputStream(secretFile)) {
            key = PGPainless.readKeyRing().secretKeyRing(is);
        }
        return key;
    }

    private PGPPublicKeyRing getCertificate(PGPEncryptConfiguration config, String alias) throws FileNotFoundException, IOException {
        PGPPublicKeyRing cert;
        File certFile = new File(config.getKeyStoreBasePath(), alias + ".cert");
        if (certFile.exists()) {
            try ( FileInputStream is = new FileInputStream(certFile)) {
                cert = PGPainless.readKeyRing().publicKeyRing(is);
            }
        } else {
            cert = PGPainless.extractCertificate(getSecret(config, alias));
        }
        return cert;
    }

    public String encryptAndOrSignDocument(String jobID,String documentID, DocumentManagedFactory docManager, PGPEncryptConfiguration config, PGPEncryptConfigProducerOptions producerOptions, DocumentProperties outputDocProps) throws Exception {
        String encryptedAndOrSignedDocID;        
        Document doc = docManager.fetchDocument(jobID, documentID);
        EncryptionOptions eOpts = null;
        SigningOptions sOpts = null;
        if (producerOptions.isEncrypt()) {
            if (producerOptions.isEncryptCommunications()) {
                eOpts = EncryptionOptions.encryptCommunications();
            } else {
                eOpts = EncryptionOptions.encryptDataAtRest();
            }

            if (!isEmpty(producerOptions.getEncryptionPassphrase())) {
                eOpts.addPassphrase(Passphrase.fromPassword(producerOptions.getEncryptionPassphrase()));
            }

            if (producerOptions.getEncryptionRecipient() != null) {
                for (String recipient : producerOptions.getEncryptionRecipient()) {
                    eOpts.addRecipient(getCertificate(config, recipient));
                }
            }
            if (!isEmpty(producerOptions.getEncryptionAlgorithm())) {
                SymmetricKeyAlgorithm algorithm = SymmetricKeyAlgorithm.valueOf(producerOptions.getEncryptionAlgorithm());
                eOpts.overrideEncryptionAlgorithm(algorithm);
            }
        }
        if (producerOptions.isSign()) {
            sOpts = new SigningOptions();
            if (producerOptions.getSigningDetachedSignature() != null) {
                for (String sig : producerOptions.getSigningDetachedSignature()) {
                    PGPSecretKeyRing secret = getSecret(config, sig);
                    SecretKeyRingProtector protector = SecretKeyRingProtector.unprotectedKeys();
                    sOpts.addDetachedSignature(protector, secret, DocumentSignatureType.CANONICAL_TEXT_DOCUMENT);
                }
            }
            if (producerOptions.getSigningInlineSignature() != null) {
                for (String sig : producerOptions.getSigningInlineSignature()) {
                    PGPSecretKeyRing secret = getSecret(config, sig);
                    SecretKeyRingProtector protector = SecretKeyRingProtector.unprotectedKeys();
                    sOpts.addInlineSignature(protector, secret, DocumentSignatureType.CANONICAL_TEXT_DOCUMENT);
                }
            }
            if (producerOptions.getSigningSignature() != null) {
                for (String sig : producerOptions.getSigningSignature()) {
                    PGPSecretKeyRing secret = getSecret(config, sig);
                    SecretKeyRingProtector protector = SecretKeyRingProtector.unprotectedKeys();
                    sOpts.addSignature(protector, secret);
                }
            }
            if (!isEmpty(producerOptions.getSigningHashAlgorithm())) {
                HashAlgorithm hashAlg = HashAlgorithm.valueOf(producerOptions.getSigningHashAlgorithm());
                sOpts.overrideHashAlgorithm(hashAlg);
            }
        }
        String cmd = "";        
        ProducerOptions pOpts;
        if (producerOptions.isSign() && producerOptions.isEncrypt()) {
            pOpts = ProducerOptions.signAndEncrypt(eOpts, sOpts);
            cmd = "SignAndEncrypt";
        } else if (producerOptions.isSign()) {
            pOpts = ProducerOptions.sign(sOpts);
            cmd = "Sign";
        } else if (producerOptions.isEncrypt()) {
            pOpts = ProducerOptions.encrypt(eOpts);
            cmd = "Encrypt";
        } else {
            pOpts = ProducerOptions.noEncryptionNoSigning();
            cmd = "None";
        }
        pOpts.setAsciiArmor(producerOptions.isAsciiArmor());
        if (producerOptions.isSigningClearText()) {
            pOpts.setCleartextSigned();
        }
        if (!isEmpty(producerOptions.getComment())) {
            pOpts.setComment(producerOptions.getComment());
        }
        if (!isEmpty(producerOptions.getFileName())) {
            pOpts.setFileName(producerOptions.getFileName());
        }
        pOpts.setModificationDate(new Date());
        if (producerOptions.isApplyCRLFLinefeedEncoding()) {
            pOpts.applyCRLFEncoding();
        }
        EncryptionResult meta = null;
        DocumentBuilder docBuilder = docManager.createDocumentBuilder().withJobID(jobID);
        try ( InputStream docStream = doc.retrieveContentStream()) {
        	OutputStream outputStream = docBuilder.withOutputStream();
            try {
                EncryptionStream encryptor = PGPainless.encryptAndOrSign()
                        .onOutputStream(outputStream)
                        .withOptions(pOpts);
                try {
                    Streams.pipeAll(docStream, encryptor);
                } finally {
                    encryptor.close();
                }
                meta = encryptor.getResult();
                LOGGER.info("{} {} PGP file, filename:{}, fileEncoding:{}, modificationDate:{}, forYourEyesOnly:{}",
                		NAME,
                		cmd,
                        meta.getFileName(),
                        meta.getFileEncoding(),
                        meta.getModificationDate(),
                        meta.isForYourEyesOnly());

            } finally {
            	outputStream.close();
            }
        }

        if (meta != null) {
            docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPFileName").setValue(meta.getFileName()).build());
            docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPFileEncoding").setValue(meta.getFileEncoding().name()).build());
            docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPModificationDate").setValue(dateToRFC3339(meta.getModificationDate())).build());
            docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPCompressionAlgorithm").setValue(meta.getCompressionAlgorithm().name()).build());
            docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPEncryptionAlgorithm").setValue(meta.getEncryptionAlgorithm().name()).build());
            docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPForYourEyesOnly").setValue(Boolean.toString(meta.isForYourEyesOnly())).build());

                      
            if (meta.getRecipients() != null) {
                StringBuilder sb = new StringBuilder();
                for (SubkeyIdentifier rcp : meta.getRecipients()) {                    
                    sb.append(rcp.toString()).append(",");
                }
                docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPRecipients").setValue("" + sb.toString()).build());
            }
        }
        docBuilder.withSourceDocument(doc);
        Document childDoc = docBuilder.build();
        encryptedAndOrSignedDocID = childDoc.getDocumentID();
        String _encryptedAndOrSignedDocID = docManager.addDocumentProperties(jobID,encryptedAndOrSignedDocID, outputDocProps);
        if (!_encryptedAndOrSignedDocID.equals(encryptedAndOrSignedDocID)) {
        	LOGGER.warn("{}Generated docID:{} is overridden with {}", NAME, encryptedAndOrSignedDocID, _encryptedAndOrSignedDocID);
        }
        return _encryptedAndOrSignedDocID;               
    }


    @SuppressWarnings("deprecation")
    public String decryptAndOrVerifyDocument(String jobID,String documentID, DocumentManagedFactory docManager, PGPEncryptConfiguration config, PGPEncryptionConfigConsumerOptions consumerOptions, DocumentProperties outputDocProps) throws Exception {
    	String decryptedAndOrVerifiedDocID;
    	Document doc = docManager.fetchDocument(jobID, documentID);
    	ConsumerOptions options = new ConsumerOptions();
    	if (consumerOptions.isDecrypt()) {
    		if (consumerOptions.getDecryptionKey() != null) {
    			String[] keys = consumerOptions.getDecryptionKey();
    			String[] passphrases = consumerOptions.getDecryptionPassphrase();

    			for (int k = 0; k < keys.length; k++) {
    				String key = keys[k];
    				String pass = "";

    				// Safely retrieve the corresponding passphrase
    				if (passphrases != null && k < passphrases.length) {
    					pass = passphrases[k];
    				}

    				PGPSecretKeyRing secret = getSecret(config, key);
    				SecretKeyRingProtector protector;

    				if (isEmpty(pass)) {
    					protector = SecretKeyRingProtector.unprotectedKeys();
    				} else {
    					// Correctly unlock the full key ring (assuming 'pass' is the key's passphrase)
    					Passphrase keyPassphrase = Passphrase.fromPassword(pass);
    					protector = SecretKeyRingProtector.unlockEachKeyWith(keyPassphrase, secret);
    					// Also add the passphrase to the options in case the file was symmetrically encrypted
    					options.addDecryptionPassphrase(keyPassphrase);
    				}
    				options.addDecryptionKey(secret, protector);
    			}
    		}
    	}
    	if (consumerOptions.isVerify()) {
    		if (consumerOptions.getVerificationCert() != null) {
    			for (String cert : consumerOptions.getVerificationCert()) {
    				options.addVerificationCert(getCertificate(config, cert));
    			}
    		}
    	}

    	OpenPgpMetadata meta = null;
    	DocumentBuilder docBuilder = docManager.createDocumentBuilder().withJobID(jobID);
    	try ( InputStream docStream = doc.retrieveContentStream()) {
    		OutputStream outputStream = docBuilder.withOutputStream();
    		try {
    			DecryptionStream decryptor = PGPainless.decryptAndOrVerify()
    					.onInputStream(docStream)
    					.withOptions(options);
    			try {
    				Streams.pipeAll(decryptor, outputStream);
    			} finally {
    				decryptor.close();
    			}
    			meta = decryptor.getResult();
    			LOGGER.info("{} Decrypted PGP file, filename:{}, fileEncoding:{}, modificationDate:{}, isClearTextSigned:{}, isEncrypted:{}, forYourEyesOnly:{}, isSigned:{}, isVerified:{}, invalidDetachedCount:{}, invalidInbandCount:{}, verifiedDetachedCount:{}, verifiedInbandCount:{}, verifiedCount:{}",
    					NAME,
    					meta.getFileName(),
    					meta.getFileEncoding(),
    					meta.getModificationDate(),
    					meta.isCleartextSigned(),
    					meta.isEncrypted(),
    					meta.isForYourEyesOnly(),
    					meta.isSigned(),
    					meta.isVerified(),                                               
    					meta.getInvalidDetachedSignatures().size(), 
    					meta.getInvalidInbandSignatures().size(),
    					meta.getVerifiedDetachedSignatures().size(),
    					meta.getVerifiedInbandSignatures().size(),
    					meta.getVerifiedSignatures().size()

    					);
    			/* MessageMetadata msgMeta = decryptor.getMetadata();
                msgMeta.getCompressionAlgorithm().name();
                msgMeta.getDecryptionKey().getKeyId();
                msgMeta.getEncryptionAlgorithm().name();
                msgMeta.getFilename();
                msgMeta.getModificationDate().toString();
                msgMeta.isVerifiedSigned();
                msgMeta.isEncrypted();
                msgMeta.isForYourEyesOnly();
                msgMeta.isVerifiedSigned();
                msgMeta.getRejectedDetachedSignatures();
                msgMeta.getRejectedInlineSignatures();
                msgMeta.getSessionKey().getKey();
                msgMeta.getVerifiedDetachedSignatures();
                msgMeta.getVerifiedInlineSignatures();
                msgMeta.getVerifiedSignatures();
                msgMeta.isUsingCleartextSignatureFramework();
    			 */

    		} finally {
    			outputStream.close();
    		}
    	}

    	if (meta != null && consumerOptions.isVerify()) {
    		if (consumerOptions.getVerificationCert() != null) {
    			for (String cert : consumerOptions.getVerificationCert()) {
    				boolean wasSignedByCert = meta.containsVerifiedSignatureFrom(getCertificate(config, cert));
    				if (!wasSignedByCert) {
    					throw new Exception(String.format("Unable to verify PGP message against %s certificate", cert));
    				}
    			}
    		}
    	}        
    	if (meta != null) {
    		docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPFileName").setValue(meta.getFileName()).build());
    		docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPFileEncoding").setValue(meta.getFileEncoding().name()).build());
    		docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPModificationDate").setValue(dateToRFC3339(meta.getModificationDate())).build());
    		docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPIsClearTextSigned").setValue(Boolean.toString(meta.isCleartextSigned())).build());
    		docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPIsEncrypted").setValue(Boolean.toString(meta.isEncrypted())).build());
    		docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPIsSigned").setValue(Boolean.toString(meta.isSigned())).build());
    		docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPIsVerified").setValue(Boolean.toString(meta.isVerified())).build());
    		docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPInvalidDetachedSigCount").setValue(Integer.toString(meta.getInvalidDetachedSignatures().size())).build());
    		docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPInvalidInbandSigCount").setValue(Integer.toString(meta.getInvalidInbandSignatures().size())).build());
    		docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPVerifiedDetachedSigCount").setValue(Integer.toString(meta.getVerifiedInbandSignatures().size())).build());
    		docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPVerifiedInboundSigCount").setValue(Integer.toString(meta.getVerifiedInbandSignatures().size())).build());
    		docBuilder.withDocumentProperty(DocumentProperty.create().setCategory("PGP").setName("PGPVerifiedSigCount").setValue(Integer.toString(meta.getVerifiedSignatures().size())).build());
    	}

    	docBuilder.withSourceDocument(doc);
    	Document childDoc = docBuilder.build();
    	decryptedAndOrVerifiedDocID = childDoc.getDocumentID();
    	String _decryptedAndOrVerifiedDocID = docManager.addDocumentProperties(jobID,decryptedAndOrVerifiedDocID, outputDocProps);
    	if (!_decryptedAndOrVerifiedDocID.equals(decryptedAndOrVerifiedDocID)) {
    		LOGGER.warn("{}Generated docID:{} is overridden with {}", NAME, decryptedAndOrVerifiedDocID, _decryptedAndOrVerifiedDocID);
    	}
    	return _decryptedAndOrVerifiedDocID;               
    }

}
