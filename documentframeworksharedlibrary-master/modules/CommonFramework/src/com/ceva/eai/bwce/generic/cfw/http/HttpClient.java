package com.ceva.eai.bwce.generic.cfw.http;

import com.tibco.bw.palette.shared.java.BWActivityContext;
import com.tibco.bw.runtime.ActivityContext;

public class HttpClient {
	private ActivityContext<?> context;
	protected Object docManager = null;
	protected Object request = null;
	protected String jobID = "";
	protected Object response = null;
	protected Object fault = null;
	protected boolean success = false;
	protected String engine = "";
	private HttpClientInterface httpClient = null;

	@BWActivityContext
	public void assignContext(final ActivityContext<?> context) {
		this.context = context;
	}

	public ActivityContext<?> retrieveContext() {
		return context;
	}

	public void invoke() {
		switch (engine) {
			case "jetty" :
				httpClient = new HttpJettyClient();
				break;
			case "apachehc" :
			default :
				httpClient = new HttpApacheComponentsClient();
				break;
		}
		httpClient.assignContext(context);
		httpClient.setDocManager(docManager);
		httpClient.setRequest(request);
		httpClient.setJobID(jobID);
		httpClient.invoke();
		setSuccess(httpClient.isSuccess());
		setResponse(httpClient.getResponse());
		setFault(httpClient.getFault());
	}

	public Object getDocManager() {
		return docManager;
	}

	public void setDocManager(Object val) {
		docManager = val;
	}

	public Object getRequest() {
		return request;
	}

	public void setRequest(Object val) {
		request = val;
	}

	public String getJobID() {
		return jobID;
	}

	public void setJobID(String val) {
		jobID = val;
	}

	public Object getResponse() {
		return response;
	}

	public void setResponse(Object val) {
		response = val;
	}

	public Object getFault() {
		return fault;
	}

	public void setFault(Object val) {
		fault = val;
	}

	public boolean isSuccess() {
		return success;
	}

	public void setSuccess(boolean val) {
		success = val;
	}

	public String getEngine() {
		return engine;
	}

	public void setEngine(String val) {
		engine = val;
	}

}