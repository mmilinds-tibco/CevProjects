package com.ceva.eai.bwce.generic.cfw.http.uritemplate;

public class URITemplateException extends Exception {

	private static final long serialVersionUID = 1L;

	public URITemplateException(String message) {
        super(message);
    }

    public URITemplateException(String message, Throwable cause) {
        super(message, cause);
    }
}
