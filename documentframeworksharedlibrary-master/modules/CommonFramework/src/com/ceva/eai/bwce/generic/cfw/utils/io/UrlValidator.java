package com.ceva.eai.bwce.generic.cfw.utils.io;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *
 * @author nlou
 */
public class UrlValidator {

    private static final String URL_REGEX
            = "^((((https?|ftps?|gopher|telnet|nntp)://)|(mailto:|news:))"
            + "(%[0-9A-Fa-f]{2}|[-()_.!~*';/?:@&=+$,A-Za-z0-9])+)"
            + "([).!';/?:,][[:blank:]])?$";

    private static final Pattern URL_PATTERN = Pattern.compile(URL_REGEX);

    public static boolean isValid(String url) {
        if (url == null) {
            return false;
        }
        Matcher matcher = URL_PATTERN.matcher(url);
        boolean result = matcher.matches();
        if (result) {
            try {
                new URL(url).toURI();
                result = true;
            } catch (URISyntaxException | MalformedURLException exception) {
                result = false;
            }
        }
        return result;

    }

}
