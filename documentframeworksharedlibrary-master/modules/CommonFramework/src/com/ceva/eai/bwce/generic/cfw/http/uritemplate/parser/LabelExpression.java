package com.ceva.eai.bwce.generic.cfw.http.uritemplate.parser;

import com.ceva.eai.bwce.generic.cfw.http.uritemplate.URITemplateException;
import java.util.Map;

public class LabelExpression extends SimpleStringExpression {

    public LabelExpression(String token) throws URITemplateException {
        super(token);
    }

    @Override
    String expand(Map<String, String> variables) {
        String result = super.expand(variables);
        if (result != null) {
            return getSeparator() + result;
        }
        return result;
    }

    @Override
    int match(String uriFragment, Map<String, String> variables) {
        if (uriFragment.startsWith(String.valueOf(getSeparator()))) {
            return super.match(uriFragment.substring(1), variables) + 1;
        }
        return 0;
    }

    @Override
    protected char getSeparator() {
        return '.';
    }

    @Override
    char getFirstCharacter() {
        return getSeparator();
    }
}
