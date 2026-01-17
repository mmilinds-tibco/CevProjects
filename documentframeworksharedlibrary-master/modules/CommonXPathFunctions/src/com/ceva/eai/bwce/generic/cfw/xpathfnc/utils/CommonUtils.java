package com.ceva.eai.bwce.generic.cfw.xpathfnc.utils;

public class CommonUtils {

	static public boolean isEmpty(String str) {
		return str == null || str.length() == 0;
	}
	
    static public String toPascalCase(String input) {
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
}
