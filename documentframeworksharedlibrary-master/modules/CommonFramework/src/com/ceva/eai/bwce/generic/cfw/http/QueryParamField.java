package com.ceva.eai.bwce.generic.cfw.http;

import java.io.Serializable;

public class QueryParamField implements Serializable {

	private static final long serialVersionUID = 7972689875417413297L;
	private String fieldName;
	private String fieldValue;

	public String getFieldName() {
		return fieldName;
	}

	public void setFieldName(String fieldName) {
		this.fieldName = fieldName;
	}

	public String getFieldValue() {
		return fieldValue;
	}

	public void setFieldValue(String fieldValue) {
		this.fieldValue = fieldValue;
	}

}
