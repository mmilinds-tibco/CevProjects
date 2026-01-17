package com.ceva.eai.bwce.generic.cfw.http;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class HttpClientRequest implements Serializable {

	private static final long serialVersionUID = -4235137799516766399L;

	private String httpMethod = "GET";
	private String baseURL;
	private ContentProvider content;
	private List<ContentProvider> contentUrlEncFormField = new ArrayList<>();
	private List<MultiPartFormField> contentMultiPartFormField = new ArrayList<>();
	private String queryString;
	private List<QueryParamField> queryParamField = new ArrayList<>();
	private BasicAuthentication basicAuthentication;
	private HttpProxy httpProxy;
	private HttpHeaders requestHeaders = new HttpHeaders();
	private TransportSecurity transportSecurity;	
	private RequestSettings requestSettings = new RequestSettings();
	private ResponseSettings responseSettings = new ResponseSettings();

	public RequestSettings getRequestSettings() {
		return requestSettings;
	}

	public void setRequestSettings(RequestSettings requestSettings) {
		this.requestSettings = requestSettings;
	}

	public ResponseSettings getResponseSettings() {
		return responseSettings;
	}

	public void setResponseSettings(ResponseSettings responseSettings) {
		this.responseSettings = responseSettings;
	}

	public String getHttpMethod() {
		return httpMethod;
	}

	public void setHttpMethod(String httpMethod) {
		this.httpMethod = httpMethod;
	}

	public String getBaseURL() {
		return baseURL;
	}

	public void setBaseURL(String baseURL) {
		this.baseURL = baseURL;
	}


	public String getQueryString() {
		return queryString;
	}

	public void setQueryString(String queryString) {
		this.queryString = queryString;
	}

	public List<QueryParamField> getQueryParamField() {
		return queryParamField;
	}

	public void setQueryParamField(List<QueryParamField> queryParamField) {
		this.queryParamField = queryParamField;
	}
	
	public List<ContentProvider> getContentUrlEncFormField() {
		return contentUrlEncFormField;
	}
	
	public void setContentUrlEncFormField(List<ContentProvider> contentUrlEncFormField) {
		this.contentUrlEncFormField = contentUrlEncFormField;
	}

	public List<MultiPartFormField> getContentMultiPartFormField() {
		return contentMultiPartFormField;
	}

	public void setContentMultiPartFormField(List<MultiPartFormField> contentMultiPartFormField) {
		this.contentMultiPartFormField = contentMultiPartFormField;
	}
	
	public BasicAuthentication getBasicAuthentication() {
		return basicAuthentication;
	}

	public void setBasicAuthentication(BasicAuthentication basicAuthentication) {
		this.basicAuthentication = basicAuthentication;
	}


	public HttpProxy getHttpProxy() {
		return httpProxy;
	}

	public void setHttpProxy(HttpProxy httpProxy) {
		this.httpProxy = httpProxy;
	}

	public void setTransportSecurity(TransportSecurity transportSecurity) {
		this.transportSecurity = transportSecurity;
	}

	public TransportSecurity getTransportSecurity() {
		return transportSecurity;
	}
	
	public HttpHeaders getRequestHeaders() {
		return requestHeaders;
	}
	
	public void setRequestHeaders(HttpHeaders requestHeaders) {
		this.requestHeaders = requestHeaders;
	}

	public ContentProvider getContent() {
		return content;
	}

	public void setContent(ContentProvider content) {
		this.content = content;
	}
		
	@Override
	public String toString() {
	    StringBuilder sb = new StringBuilder();
	    sb.append("HttpClientRequest {")
	      .append("httpMethod='").append(httpMethod).append('\'')
	      .append(", baseURL='").append(baseURL).append('\'');

	    if (content != null) {
	        sb.append(", content=").append(content);
	    } else {
	        sb.append(", content=null");
	    }

	    sb.append(", contentUrlEncFormField=").append(contentUrlEncFormField)
	      .append(", contentMultiPartFormField=").append(contentMultiPartFormField)
	      .append(", queryString='").append(queryString).append('\'')
	      .append(", queryParamField=").append(queryParamField);

	    if (basicAuthentication != null) {
	        sb.append(", basicAuthentication=").append(basicAuthentication);
	    } else {
	        sb.append(", basicAuthentication=null");
	    }

	    if (httpProxy != null) {
	        sb.append(", httpProxy=").append(httpProxy);
	    } else {
	        sb.append(", httpProxy=null");
	    }

	    sb.append(", requestHeaders=").append(requestHeaders)
	      .append(", transportSecurity=").append(transportSecurity)
	      .append(", requestSettings=").append(requestSettings)
	      .append(", responseSettings=").append(responseSettings)
	      .append("}");
	    
	    return sb.toString();
	}
	

}
