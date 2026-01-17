package com.ceva.eai.bwce.generic.cfw.http.uritemplate.parser;

import com.ceva.eai.bwce.generic.cfw.http.uritemplate.URITemplateException;

public class Variable {

    private String name;
    private int prefix = -1;

    public Variable(String value) throws URITemplateException {
        this.name = value;
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (!isValid(value.charAt(i)) && ch != ':') {
                throw new URITemplateException("Invalid character: '" + ch + "' in expression");
            } else if (ch == ':') {
                this.name = value.substring(0, i);
                this.prefix = Integer.parseInt(value.substring(i + 1));
                if (prefix <= 0) {
                    throw new URITemplateException("Invalid variable prefix: " + prefix);
                }
                break;
            }
        }
    }

    private boolean isValid(char ch) {
        return ((ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z') ||
                (ch >= '0' && ch <= '9') || ch == '.'  || ch == '-' || ch == '_');
    }

    public String getName() {
        return name;
    }

    public String modify(String value) {
        if (prefix > 0 && prefix < value.length()) {
            return value.substring(0, prefix);
        }
        return value;
    }

    public boolean checkModifier(String value) {
        if (prefix > 0) {
            return value.length() == prefix;
        }
        return true;
    }
}
