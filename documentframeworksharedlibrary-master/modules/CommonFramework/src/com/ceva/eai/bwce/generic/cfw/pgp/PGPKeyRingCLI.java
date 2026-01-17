package com.ceva.eai.bwce.generic.cfw.pgp;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
import org.bouncycastle.openpgp.PGPSecretKeyRing;
import org.pgpainless.PGPainless;
import org.pgpainless.key.modification.secretkeyring.SecretKeyRingEditorInterface;
import org.pgpainless.key.protection.SecretKeyRingProtector;
import java.security.InvalidAlgorithmParameterException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bouncycastle.bcpg.ArmoredOutputStream;
import org.bouncycastle.openpgp.PGPException;
import org.bouncycastle.openpgp.PGPPublicKeyRing;
import org.bouncycastle.openpgp.PGPSecretKeyRingCollection;
import org.pgpainless.key.generation.type.rsa.RsaLength;
import org.pgpainless.util.ArmorUtils;
import org.pgpainless.util.Passphrase;

public class PGPKeyRingCLI {
	private String action = "generate-key"; // generate-key , extract-cert
	private boolean armor = true;
	private String keyRingType;
	private RsaLength keyLength;
	private Passphrase passPhrase;
	private final Set<String> userIds = new LinkedHashSet<>();

	private void generateKey() throws Exception {
		if (passPhrase == null) {
			passPhrase = Passphrase.emptyPassphrase();
		}
		if (keyRingType == null) {
			keyRingType = "modern";
		}
		if (keyLength == null) {
			keyLength = RsaLength._8192;
		}
		Iterator<String> userIdIterator = userIds.iterator();
		if (!userIdIterator.hasNext()) {
			throw new Exception("Missing user-id.");
		}

		PGPSecretKeyRing key;
		try {
			switch (keyRingType) {
			case "rsasimple":
				System.err.println("Generating RSA Simple key");
				key = PGPainless.generateKeyRing().simpleRsaKeyRing(userIdIterator.next(), keyLength, passPhrase);
				break;
			case "ecsimple":
				System.err.println("Generating EC Simple key");
				key = PGPainless.generateKeyRing().simpleEcKeyRing(userIdIterator.next(), passPhrase);
				break;
			case "modern":
			default:
				System.err.println("Generating modern key");
				key = PGPainless.generateKeyRing().modernKeyRing(userIdIterator.next(), passPhrase);
				break;
			}

			if (userIdIterator.hasNext()) {
				SecretKeyRingEditorInterface editor = PGPainless.modifyKeyRing(key);

				while (userIdIterator.hasNext()) {
					editor.addUserId(userIdIterator.next(), SecretKeyRingProtector.unprotectedKeys());
				}

				key = editor.done();
			}

			PGPSecretKeyRing finalKey = key;
			OutputStream outputStream = System.out;
			if (armor) {
				try (ArmoredOutputStream armoredOutputStream = ArmorUtils.toAsciiArmoredStream(finalKey,
						outputStream)) {
					finalKey.encode(armoredOutputStream);
				}
			} else {
				finalKey.encode(outputStream);
			}

		} catch (InvalidAlgorithmParameterException | NoSuchAlgorithmException e) {
			throw new Exception("Unsupported asymmetric algorithm.", e);
		} catch (PGPException e) {
			throw new RuntimeException(e);
		}

	}

	private void extractCert() throws Exception {
		InputStream keyInputStream = System.in;
		PGPSecretKeyRingCollection keys;
		try {
			keys = PGPainless.readKeyRing().secretKeyRingCollection(keyInputStream);
		} catch (Exception e) {
			throw new IOException("Cannot read keys.", e);
		}

		if (keys == null || keys.size() == 0) {
			throw new Exception(new PGPException("No key data found."));
		}

		List<PGPPublicKeyRing> certs = new ArrayList<>();
		for (PGPSecretKeyRing key : keys) {
			PGPPublicKeyRing cert = PGPainless.extractCertificate(key);
			certs.add(cert);
		}
		OutputStream outputStream = System.out;
		for (PGPPublicKeyRing cert : certs) {
			OutputStream out = armor ? ArmorUtils.toAsciiArmoredStream(cert, outputStream) : outputStream;
			cert.encode(out);

			if (armor) {
				out.close();
			}
		}

	}

	private void executeMethod() throws Exception {
		switch (action) {
		case "extract-cert":
			extractCert();
			break;
		case "generate-key":
		default:
			generateKey();
			break;

		}

	}

	private void validateArgs() throws Exception {
		if (action == null || action.length() <= 0) {
			throw new Exception("Action need to be specified");
		}
	}

	private void parseArgs(String[] args) {
		// args = new String[] {"-action","generate-key","-keytype", "rsasimple",
		// "-keylength" , "_4096", "-userids", "niels.lous@cevalogistics.com"};
		int i = 0;

		while (i < args.length) {
			if (args[i].compareTo("-action") == 0) {
				if ((i + 1) >= args.length) {
					usage();
				}
				this.action = args[i + 1].toLowerCase();
				i += 2;
			} else if (args[i].compareTo("-password") == 0) {
				if ((i + 1) >= args.length) {
					usage();
				}
				this.passPhrase = Passphrase.fromPassword(args[i + 1]);
				i += 2;
			} else if (args[i].compareTo("-keytype") == 0) {
				if ((i + 1) >= args.length) {
					usage();
				}
				this.keyRingType = args[i + 1];
				i += 2;

			} else if (args[i].compareTo("-userids") == 0) {
				if ((i + 1) >= args.length) {
					usage();
				}
				String[] userArr = args[i + 1].split(",");
				this.userIds.addAll(Arrays.asList(userArr));
				i += 2;
			} else if (args[i].compareTo("-keylength") == 0) {
				if ((i + 1) >= args.length) {
					usage();
				}
				this.keyLength = RsaLength.valueOf(args[i + 1]);
				i += 2;

			} else if (args[i].compareTo("-armor") == 0) {
				this.armor = true;
				i++;
			} else if (args[i].compareTo("-help") == 0) {
				usage();
			} else {
				System.err.println("Unrecognized parameter: " + args[i]);
				usage();
			}
		}
	}

	public void usage() {
		System.err.println("");
		System.err.println("Usage: java com.ceva.eai.bwce.generic.cfw.pgp.PGPKeyRingCLI [options]");
		System.err.println("");
		System.err.println("  where options are:");
		System.err.println("");
		System.err.println("  -action           <action>            - generate-key*, extract-cert");
		System.err.println("  -keyringtype      <type of keyring>   - modern*, ecsimple, rsasimple");
		System.err.println("  -keylength        <keylength for rsa> - _1024, _2048, _3072, _4096*, _8192");
		System.err.println("  -password         <password>          - password (optional)");
		System.err.println("  -userids          <userid,..>         - comma separated list of users");
		System.err.println("  -armor                                - set verbose mode on");
		System.err.println("  -help                                 - prints this help page.");
		System.exit(0);
	}

	public static void main(String[] args) throws Exception {
		PGPKeyRingCLI cli = new PGPKeyRingCLI();
		try {
			cli.parseArgs(args);
			cli.validateArgs();
			cli.executeMethod();
		} catch (Exception e) {
			System.err.println("Error occured: " + e);
			cli.usage();
		}
	}
}
