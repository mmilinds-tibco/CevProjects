package com.ceva.eai.bwce.generic.cfw.businessrules.extractor;

import java.text.ParseException;

public class BusinessRuleFunctions {
	public static String substrBetween(final String value, final String firstSubStr, final String secSubStr) {
		String result = value;
		int first = result.lastIndexOf(firstSubStr);
		if (first < 0) {
			first = 0;
		} else {
			first++;
		}
		int second = result.lastIndexOf(secSubStr);
		if (second < 0) {
			second = result.length();
		}
		result = result.substring(first, second);
		return result;
	}

	static public String uppercase(String value) {
		String result = null;
		if (value != null) {
			result = value.toUpperCase();
		}
		return result;
	}

	static public String lowercase(String value) {
		String result = null;
		if (value != null) {
			result = value.toLowerCase();
		}
		return result;
	}
	
	static public String pascalcase(String input) {
		if (input == null || input.isEmpty()) {
			return input;
		}
		String[] words = input.split("\\s");
		StringBuilder sb = new StringBuilder();
		for (String word : words) {
			sb.append(word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase());
		}
		return sb.toString();
	}		

	static public String trim(String value) {
		String result = null;
		if (value != null) {
			result = value.trim();
		}
		return result;
	}

	static public int indexOf(String text, String lookup) {
		int result = -1;
		if (text != null && lookup != null && text.length() > 0 && lookup.length() > 0) {
			result = text.indexOf(lookup);
		}
		return result;
	}

	static public String substringBefore(final String str, final String separator) {
		if (isEmpty(str) || separator == null) {
			return str;
		}
		if (separator.isEmpty()) {
			return "";
		}
		final int pos = str.indexOf(separator);
		if (pos == -1) {
			return str;
		}
		return str.substring(0, pos);
	}

	public static String substringBeforeLast(final String str, final String separator) {
		if (isEmpty(str) || isEmpty(separator)) {
			return str;
		}
		final int pos = str.lastIndexOf(separator);
		if (pos == -1) {
			return str;
		}
		return str.substring(0, pos);
	}

	static public boolean isEmpty(final String s) {
		return s == null || s.length() == 0;
	}

	static public String substringAfter(final String str, final String separator) {
		if (isEmpty(str)) {
			return str;
		}
		if (separator == null) {
			return "";
		}
		final int pos = str.indexOf(separator);
		if (pos == -1) {
			return "";
		}
		return str.substring(pos + separator.length());
	}

	static public String substringAfterLast(final String str, final String separator) {
		if (isEmpty(str)) {
			return str;
		}
		if (isEmpty(separator)) {
			return "";
		}
		final int pos = str.lastIndexOf(separator);
		if (pos == -1 || pos == str.length() - separator.length()) {
			return "";
		}
		return str.substring(pos + separator.length());
	}

	static public long dateTimeStrToEpoch(String dateTimeStr, String dateTimeFormat) {
		long epoch;
		try {
			epoch = new java.text.SimpleDateFormat(dateTimeFormat).parse(dateTimeStr).getTime() / 1000;
		} catch (ParseException pe) {
			throw new RuntimeException(String.format("Unable to parse datetime %s against format %s: %s", dateTimeStr, dateTimeFormat, pe.toString()));
		}
		return epoch;
	}

	static public int addNumbers(int n1, int n2) {
		return n1 + n2;
	}	

}
