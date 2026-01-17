package com.ceva.eai.bwce.generic.cfw.http.uritemplate.parser;

import com.ceva.eai.bwce.generic.cfw.http.uritemplate.URITemplateException;
import java.util.Map;

public class Literal extends Node {

    private int tokenLength = 0;

    public Literal(String token) throws URITemplateException {
        super(token);
        tokenLength = token.length();
        if (tokenLength == 0) {
            throw new URITemplateException("Invalid literal token with zero length");
        }
        hasQueryTemplate = token.contains("?");
    }

    @Override
    String expand(Map<String, String> variables) {
        return token;
    }

    @Override
    int match(String uriFragment, Map<String, String> variables) {
        if(!token.endsWith("*")){
            if (uriFragment.length() < tokenLength) {
                return -1;
            }
            for (int i = 0; i < tokenLength; i++) {
                if (token.charAt(i) != uriFragment.charAt(i)) {
                    if (token.charAt(i) == '*' && i == token.length() - 1) {
                        return uriFragment.length();
                    }
                    return -1;
                }
            }
            return tokenLength;
        }
        else {
            if (uriFragment.length() < tokenLength - 1) {
                return -1;
            }
            for (int i = 0; i < tokenLength - 1 ; i++) {
                if (token.charAt(i) != uriFragment.charAt(i)) {
                    if ( i == token.length() - 1) {
                        return uriFragment.length();
                    }
                    return -1;
                }
            }
            return uriFragment.length();
        }
    }

    @Override
    String getToken() {
        return token;
    }

    @Override
    char getFirstCharacter() {
        return token.charAt(0);
    }
}
