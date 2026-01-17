package com.ceva.eai.bwce.generic.cfw.http.uritemplate.parser;


import com.ceva.eai.bwce.generic.cfw.http.uritemplate.URITemplateException;
import java.util.Map;

public class ReservedStringExpression extends SimpleStringExpression {

    public ReservedStringExpression(String token) throws URITemplateException {
        super(token);
    }

    @Override
    protected boolean isReserved(char ch) {
        return false;
    }

    @Override
    protected String encodeValue(String value) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0 ; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (super.isReserved(ch)) {
                builder.append(ch);
            } else {
                builder.append(super.encodeValue(String.valueOf(ch)));
            }
        }
        return builder.toString();
    }

    @Override
    protected boolean setVariables(String expressionValue, Map<String, String> variables) {
        if (variableList.size() == 1) {
            Variable var = variableList.get(0);
            String name = var.getName();
            String finalValue = decodeValue(expressionValue);
            if (variables.containsKey(name) && !finalValue.equals(variables.get(name))) {
                return false;
            }

            if (var.checkModifier(finalValue)) {
                variables.put(name, finalValue);
                return true;
            } else {
                return false;
            }
        }
        return super.setVariables(expressionValue, variables);
    }
}
