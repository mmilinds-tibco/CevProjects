package com.ceva.eai.bwce.generic.cfw.xpathfnc.utils;

public class Base62Converter {

	private static final char[] BASE62_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz".toCharArray();
	private static final String BASE62_ALPHABET = new String(BASE62_CHARS);
	private static final int BASE = 62;
	private static final int FIXED_LENGTH = 11; // Max length to represent 64-bit values

	/**
	 * Encode a long value into a Base62 string, left-padded to FIXED_LENGTH.
	 */
	public static String encode(String prefix, long number) {
		if (number < 0) {
			throw new IllegalArgumentException("Negative values not supported.");
		}

		if (number == 0) {
			return prefix + "0".repeat(FIXED_LENGTH);
		}

		StringBuilder sb = new StringBuilder();
		while (number > 0) {
			int remainder = (int) (number % BASE);
			sb.append(BASE62_CHARS[remainder]);
			number /= BASE;
		}

		sb.reverse();
		while (sb.length() < FIXED_LENGTH) {
			sb.insert(0, '0'); // left-pad with '0' for consistent sorting
		}

		return prefix + sb.toString();
	}

	/**
	 * Decode a Base62 string back into a long.
	 */
	public static long decode(String prefix, String base62Id) {
		String id = base62Id;

		// Remove optional prefix
		if (!prefix.isEmpty() && id.startsWith(prefix)) {
			id = id.substring(prefix.length());
		}

		// Remove leading zeros (they don't affect numeric value)
		id = id.replaceFirst("^0+", "");

		long result = 0;
		for (int i = 0; i < id.length(); i++) {
			char c = id.charAt(i);
			int value = BASE62_ALPHABET.indexOf(c);
			if (value == -1) {
				throw new IllegalArgumentException("Invalid Base62 character: " + c);
			}
			result = result * BASE + value;
		}
		return result;
	}
}