package com.ceva.eai.bwce.generic.cfw.resources;

import java.util.List;

public class SimpleAntPathMatcher {
	
    /**
     * Checks if the given path matches any of the specified patterns.
     *
     * @param patterns a list of patterns to match against
     * @param path the path to check
     * @param pathIsFolder indicates if the path represents a folder
     * @return true if any pattern matches the path, false otherwise
     */
    public boolean match(List<String> patterns, String path, boolean pathIsFolder) {
        for (String pattern : patterns) {
            if (match(pattern, path, pathIsFolder)) {
                return true;
            }
        }
        return false;
    }	

	public boolean match(String pattern, String path, boolean pathIsFolder) {
		// Adjust both pattern and path based on whether we're matching a folder
		pattern = adjustPatternForFolder(pattern, pathIsFolder);
		path = adjustPathForFolder(path, pathIsFolder);

		// Split the pattern and path into segments
		String[] patternParts = pattern.split("/");
		String[] pathParts = path.split("/");

		return matchParts(patternParts, pathParts, 0, 0);
	}

	private String adjustPatternForFolder(String pattern, boolean pathIsFolder) {
		if (pathIsFolder) {
			int lastSlashIndex = pattern.lastIndexOf('/');
			int lastDotIndex = pattern.lastIndexOf('.');

			// If there's a file extension, trim to the last folder
			if (lastDotIndex > lastSlashIndex) {
				return pattern.substring(0, lastSlashIndex + 1);
			}
		}
		return pattern;
	}

	private String adjustPathForFolder(String path, boolean pathIsFolder) {
		if (pathIsFolder && path.endsWith("/")) {
			path = path.substring(0, path.length() - 1);
		}
		return path;
	}

	private boolean matchParts(String[] patternParts, String[] pathParts, int patternIndex, int pathIndex) {
		while (patternIndex < patternParts.length && pathIndex < pathParts.length) {
			String patternPart = patternParts[patternIndex];
			String pathPart = pathParts[pathIndex];

			if ("**".equals(patternPart)) {
				return matchParts(patternParts, pathParts, patternIndex + 1, pathIndex) || matchParts(patternParts, pathParts, patternIndex, pathIndex + 1);
			} else if (!matches(patternPart, pathPart)) {
				return false;
			}

			patternIndex++;
			pathIndex++;
		}

		// Handle trailing '**' in the pattern
		while (patternIndex < patternParts.length && "**".equals(patternParts[patternIndex])) {
			patternIndex++;
		}

		return patternIndex == patternParts.length && pathIndex == pathParts.length;
	}

	private boolean matches(String patternPart, String pathPart) {
		int patternLength = patternPart.length();
		int pathLength = pathPart.length();

		int i = 0, j = 0;
		while (i < patternLength && j < pathLength) {
			char patternChar = patternPart.charAt(i);

			if (patternChar == '*') {
				while (i + 1 < patternLength && patternPart.charAt(i + 1) == '*') {
					i++;
				}
				if (i == patternLength - 1) { 
					return true;
				}
				while (j < pathLength && !matches(patternPart.substring(i + 1), pathPart.substring(j))) {
					j++;
				}
				return j < pathLength;
			} else if (patternChar == '?' || patternChar == pathPart.charAt(j)) {
				i++;
				j++;
			} else {
				return false;
			}
		}

		return i == patternLength && j == pathLength;
	}

	public static void main(String[] args) throws Exception {
		String path = "/Resources/bwconfig/NewFile.xml";
		String pathMatch = "/**/bwconfig/*.xml";
		SimpleAntPathMatcher matcher = new SimpleAntPathMatcher();
		System.out.println(matcher.match(pathMatch, path, false));
	}
}
