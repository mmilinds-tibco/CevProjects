package com.ceva.eai.bwce.generic.cfw.http;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class TransportRetryPolicy implements Serializable {
	
    public enum RetryPolicyAlgorithm {
    		BACKOFF,
    		GENERIC,
    		DEFAULT    		
    }
    
	private static final long serialVersionUID = -7713484313816618496L;
	private String retryPolicy = RetryPolicyAlgorithm.DEFAULT.name();
	
	private List<RetryPolicyArgument> retryPolicyArgument =  new ArrayList<>();
	
	public void setRetryPolicy(String retryPolicy) {
		this.retryPolicy = retryPolicy;
	}
	
	public String getRetryPolicy() {
		return retryPolicy;
	}
	
	public RetryPolicyAlgorithm policyAlgorithm() {
		return RetryPolicyAlgorithm.valueOf(retryPolicy);
	}
	
	public void setRetryPolicyArgument(List<RetryPolicyArgument> retryPolicyArgument) {
		this.retryPolicyArgument = retryPolicyArgument;
	}
	
	public List<RetryPolicyArgument> getRetryPolicyArgument() {
		return retryPolicyArgument;
	}	
	
	protected String returnSingleValueArgByName(String name, String defaultValue) {
		String value = defaultValue;
		if (retryPolicyArgument!=null && !retryPolicyArgument.isEmpty()) {
			value = retryPolicyArgument.stream()
				    .filter(arg -> name.equals(arg.getName()))
				    .map(RetryPolicyArgument::fetchAsSingleValue)
				    .findFirst()
				    .orElse(defaultValue);
		}
		return value;
	}
	
	protected List<String> returnValuesArgByName(String name, List<String> defaultValues) {
		List<String> values = defaultValues;
		if (retryPolicyArgument!=null && !retryPolicyArgument.isEmpty()) {
			values = retryPolicyArgument.stream()
				    .filter(arg -> name.equals(arg.getName()))
				    .map(RetryPolicyArgument::getValues)
				    .findFirst()
				    .orElse(defaultValues);
		}
		return values;
	}	

}
