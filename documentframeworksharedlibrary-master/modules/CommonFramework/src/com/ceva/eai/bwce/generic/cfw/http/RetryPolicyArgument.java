package com.ceva.eai.bwce.generic.cfw.http;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class RetryPolicyArgument implements Serializable {

	private static final long serialVersionUID = -7765246899255557390L;
	private String name;
	private List<String> values = new ArrayList<>();
	
	public RetryPolicyArgument withName(String name) {
		this.name = name;
		return this;
	}
	
	public RetryPolicyArgument withValues(List<String> values) {
		this.values.addAll(values);
		return this;
	}
	
	public RetryPolicyArgument withValue(String value) {
		this.values.add(value);
		return this;
	}
	
	public String getName() {
		return name;
	}
	
	public List<String> getValues() {
		return values;
	}
	
	public String fetchAsSingleValue() {
		return String.join("", values);
	}
}