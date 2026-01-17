package com.ceva.eai.bwce.generic.cfw.http;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HttpClientFault implements Serializable {
	private static final long serialVersionUID = -1483479410746845481L;
	private String msg;
	private String msgCode;
	private String statusCode;
	private String statusText;
	private boolean fatal = false;
	private ContentProvider content;
	private String exceptionClassName;
	private String exceptionMessage;
	private String exceptionCauses;
	private String[] exceptionStackTrace;

	static private String findCauses(Throwable t) {
		String causesString = "";
		if (t != null) {
			Throwable currentCause = t;
			causesString = causesString.getClass() + ":" + t.toString();
			while (currentCause.getCause() != null) {
				currentCause = currentCause.getCause();
				causesString = causesString + " caused by " + causesString.getClass() + ":" + t.toString();
			}
		}
		return causesString;
	}

	private void evaluateFatalExceptionClause(String exceptionClauseFatalRexexp) {
		Pattern pattern = Pattern.compile(exceptionClauseFatalRexexp, Pattern.DOTALL);
		Matcher matcher = pattern.matcher(
				String.format("%s %s %s", getExceptionClassName(), getExceptionMessage(), getExceptionCauses()));
		setFatal(matcher.matches());
	}

	static public HttpClientFault getInstance(Exception e, String exceptionCauseFatalRegexp) {
		HttpClientFault fault = new HttpClientFault();
		fault.setExceptionClassName(e.getClass().toString());
		fault.setExceptionMessage(e.getMessage());
		fault.setExceptionCauses(findCauses(e));
		fault.setMsg(e.getMessage());
		fault.setMsgCode("HTTP-CLIENT-RECOVERABLE-" + e.getClass().getSimpleName().toUpperCase());
		fault.setStatusCode("999");
		fault.setStatusText(e.getMessage());
		fault.setFatal(false);
		List<String> traceList = new ArrayList<>();
		StackTraceElement[] traces = e.getStackTrace();
		for (StackTraceElement trace : traces) {
			String t = trace.getClassName() + "/" + trace.getMethodName() + "/" + trace.getLineNumber();
			traceList.add(t);
		}
		fault.setExceptionStackTrace(traceList.toArray(new String[0]));
		fault.evaluateFatalExceptionClause(exceptionCauseFatalRegexp);
		return fault;

	}

	static public HttpClientFault getInstance(Exception e) {
		return getInstance(e, "$a");
	}

	public boolean isFatal() {
		return fatal;
	}

	public void setFatal(boolean fatal) {
		this.fatal = fatal;
	}

	public String getStatusCode() {
		return statusCode;
	}

	public void setStatusCode(String statusCode) {
		this.statusCode = statusCode;
	}

	public String getStatusText() {
		return statusText;
	}

	public void setStatusText(String statusText) {
		this.statusText = statusText;
	}

	public ContentProvider getContent() {
		return content;
	}

	public void setContent(ContentProvider content) {
		this.content = content;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	public String getMsgCode() {
		return msgCode;
	}

	public void setMsgCode(String msgCode) {
		this.msgCode = msgCode;
	}

	public String getExceptionClassName() {
		return exceptionClassName;
	}

	public void setExceptionClassName(String exceptionClassName) {
		this.exceptionClassName = exceptionClassName;
	}

	public String getExceptionMessage() {
		return exceptionMessage;
	}

	public void setExceptionMessage(String exceptionMessage) {
		this.exceptionMessage = exceptionMessage;
	}

	public String[] getExceptionStackTrace() {
		return exceptionStackTrace;
	}

	public void setExceptionStackTrace(String[] exceptionStackTrace) {
		this.exceptionStackTrace = exceptionStackTrace;
	}

	public String getExceptionCauses() {
		return exceptionCauses;
	}

	public void setExceptionCauses(String exceptionCauses) {
		this.exceptionCauses = exceptionCauses;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("HttpClientFault {").append("msg='").append(msg).append('\'').append(", msgCode='").append(msgCode)
				.append('\'').append(", statusCode='").append(statusCode).append('\'').append(", statusText='")
				.append(statusText).append('\'').append(", fatal=").append(fatal).append(", exceptionClassName='")
				.append(exceptionClassName).append('\'').append(", exceptionMessage='").append(exceptionMessage)
				.append('\'').append(", exceptionCauses='").append(exceptionCauses).append('\'');

		if (exceptionStackTrace != null) {
			sb.append(", exceptionStackTrace=[");
			for (int i = 0; i < exceptionStackTrace.length; i++) {
				sb.append(exceptionStackTrace[i]);
				if (i < exceptionStackTrace.length - 1) {
					sb.append(", ");
				}
			}
			sb.append("]");
		} else {
			sb.append(", exceptionStackTrace=null");
		}

		sb.append("}");
		return sb.toString();
	}

}
