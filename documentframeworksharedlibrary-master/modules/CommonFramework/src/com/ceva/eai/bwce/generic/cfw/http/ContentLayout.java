package com.ceva.eai.bwce.generic.cfw.http;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ContentLayout implements Serializable {

	private static final long serialVersionUID = -8593498028320273181L;
	private String contentLayout; //Document, String, Binary, Text, File, Meta
	private List<TransportHeader> contentProperties =  new ArrayList<>();
	
	public String getContentLayout() {
		return contentLayout;
	}
	
	public void setContentLayout(String contentLayout) {
		this.contentLayout = contentLayout;
	}
	
	public List<TransportHeader> getContentProperties() {
		return contentProperties;
	}
	
	public void setContentProperties(List<TransportHeader> contentProperties) {
		this.contentProperties = contentProperties;
	}
	
	public boolean hasContentProperty(String name) {
		boolean result = false;
		for (TransportHeader th : contentProperties) {
			if (th.getName().equalsIgnoreCase(name)) {
				result = true;
				break;
			}
		}
		return result;
	}
	
	public TransportHeader findContentProperty(String name) {
		TransportHeader result = null;
		for (TransportHeader th : contentProperties) {
			if (th.getName().equalsIgnoreCase(name)) {
				result = th;
				break;
			}
		}
		return result;
	}
	
}
