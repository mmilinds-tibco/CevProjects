package com.ceva.eai.bwce.generic.cfw.http;

import com.tibco.bw.runtime.ActivityContext;

public interface HttpClientInterface {

	void assignContext(ActivityContext<?> context);

	ActivityContext<?> retrieveContext();

	void invoke();

	Object getDocManager();

	void setDocManager(Object val);

	Object getRequest();

	void setRequest(Object val);

	String getJobID();

	void setJobID(String val);

	Object getResponse();

	void setResponse(Object val);

	Object getFault();

	void setFault(Object val);

	boolean isSuccess();

	void setSuccess(boolean val);
	
}