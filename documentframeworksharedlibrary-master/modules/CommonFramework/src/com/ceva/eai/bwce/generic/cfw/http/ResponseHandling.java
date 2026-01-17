package com.ceva.eai.bwce.generic.cfw.http;

import java.io.Serializable;

public class ResponseHandling implements Serializable {

	private static final long serialVersionUID = 6099250138897159711L;
	private String statusCodeSuccessRegexp = "2[0-9][0-9]";
	private String statusCodeFatalRegexp = "4[0-9][0-9]";
	private String exceptionCauseFatalRegexp = "$a";
	private boolean faultOnNonSuccessCode = false;

	public String getStatusCodeFatalRegexp() {
		return statusCodeFatalRegexp;
	}

	public void setStatusCodeFatalRegexp(String statusCodeFatalRegexp) {
		this.statusCodeFatalRegexp = statusCodeFatalRegexp;
	}

	public String getExceptionCauseFatalRegexp() {
		return exceptionCauseFatalRegexp;
	}

	public void setExceptionCauseFatalRegexp(String exceptionCauseFatalRegexp) {
		this.exceptionCauseFatalRegexp = exceptionCauseFatalRegexp;
	}

	public String getStatusCodeSuccessRegexp() {
		return statusCodeSuccessRegexp;
	}

	public void setStatusCodeSuccessRegexp(String statusCodeSuccessRegexp) {
		this.statusCodeSuccessRegexp = statusCodeSuccessRegexp;
	}

	public boolean isFaultOnNonSuccessCode() {
		return faultOnNonSuccessCode;
	}

	public void setFaultOnNonSuccessCode(boolean faultOnNonSuccessCode) {
		this.faultOnNonSuccessCode = faultOnNonSuccessCode;
	}

}
