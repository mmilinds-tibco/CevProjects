package com.ceva.eai.bwce.generic.cfw.http;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class HttpClientResponse implements Serializable {
	private static final long serialVersionUID = 7497198401574482060L;
	private String httpVersion;
	private String statusCode;
	private String statusText;
	private boolean success = true;
	private boolean fatal = false;
	private ContentProvider content;
	
	private HttpHeaders responseHeaders = new HttpHeaders();
	private List<MultiPartFormField> contentMultiPartFormField = new ArrayList<>();
	private List<ContentProvider> contentFormField = new ArrayList<>();
		
	public boolean isFatal() {
		return fatal;
	}
	
	public void setFatal(boolean fatal) {
		this.fatal = fatal;
	}
	
	public boolean isSuccess() {
		return success;
	}
	
	public void setSuccess(boolean success) {
		this.success = success;
	}
	
	public String getHttpVersion() {
		return httpVersion;
	}
	
	public void setHttpVersion(String httpVersion) {
		this.httpVersion = httpVersion;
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
	
	public HttpHeaders getResponseHeaders() {
		return responseHeaders;
	}
	
	public void setResponseHeaders(HttpHeaders responseHeaders) {
		this.responseHeaders = responseHeaders;
	}
	
	public void setContent(ContentProvider content) {
		this.content = content;
	}
	
	public ContentProvider getContent() {
		return content;
	}
	
	public List<MultiPartFormField> getContentMultiPartFormField() {
		return contentMultiPartFormField;
	}

	public void setContentMultiPartFormField(List<MultiPartFormField> contentMultiPartFormField) {
		this.contentMultiPartFormField = contentMultiPartFormField;
	}
	
	public List<ContentProvider> getContentFormField() {
		return contentFormField;
	}

	public void setContentFormField(List<ContentProvider> contentFormField) {
		this.contentFormField = contentFormField;
	}	
	
	@Override
	public String toString() {
	    StringBuilder sb = new StringBuilder();
	    sb.append("HttpClientResponse {")
	      .append("httpVersion='").append(httpVersion).append('\'')
	      .append(", statusCode='").append(statusCode).append('\'')
	      .append(", statusText='").append(statusText).append('\'')
	      .append(", success=").append(success)
	      .append(", fatal=").append(fatal);

	    if (content != null) {
	        sb.append(", content=").append(content);
	    } else {
	        sb.append(", content=null");
	    }

	    sb.append(", responseHeaders=").append(responseHeaders)
	      .append(", contentMultiPartFormField=").append(contentMultiPartFormField)
	      .append(", contentFormField=").append(contentFormField)
	      .append("}");

	    return sb.toString();
	}
	

}
