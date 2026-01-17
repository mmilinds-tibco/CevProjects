package com.ceva.eai.bwce.generic.cfw.http.uritemplate.parser;

import com.ceva.eai.bwce.generic.cfw.http.uritemplate.URITemplateException;

public class PathSegmentExpression extends LabelExpression {

    public PathSegmentExpression(String token) throws URITemplateException {
        super(token);
    }

    @Override
    protected char getSeparator() {
        return '/';
    }
}
