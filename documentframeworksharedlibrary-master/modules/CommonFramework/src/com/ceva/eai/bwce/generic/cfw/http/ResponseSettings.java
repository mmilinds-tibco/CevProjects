package com.ceva.eai.bwce.generic.cfw.http;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ResponseSettings implements Serializable {

	private static final long serialVersionUID = 1718724962109540425L;

	private List<FormFieldPattern> formFieldPattern = new ArrayList<>();
	private ContentLayout contentLayout; // Document, String, Binary, Text, File
	private ResponseHandling responseHandling = new ResponseHandling();
	
	public ResponseHandling getResponseHandling() {
		return responseHandling;
	}
	
	public void setResponseHandling(ResponseHandling responseHandling) {
		this.responseHandling = responseHandling;
	}
		
	public ContentLayout getContentLayout() {
		return contentLayout;
	}

	public void setContentLayout(ContentLayout contentLayout) {
		this.contentLayout = contentLayout;
	}

	public void setFormFieldPattern(List<FormFieldPattern> formFieldPattern) {
		this.formFieldPattern = formFieldPattern;
	}

	public List<FormFieldPattern> getFormFieldPattern() {
		return formFieldPattern;
	}
	
	public FormFieldPattern findMatchingFormFieldPattern(String contentName) {
		FormFieldPattern result = null;
		for (FormFieldPattern ffp : formFieldPattern) {
			if (ffp.verifyNameMatch(contentName)) {
				result = ffp;
				break;
			}
		}
		return result;
	}
	


}
