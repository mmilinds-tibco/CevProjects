package com.ceva.eai.bwce.generic.cfw.http;

import java.io.Serializable;
import java.util.regex.Pattern;

public class FormFieldPattern implements Serializable {
	private static final long serialVersionUID = 2157269054191215592L;
	private String namePattern;
	private Pattern namePatternRegEx;
	private ContentLayout contentLayout; //Document, String, Binary, Text, File, Meta

	public ContentLayout getContentLayout() {
		return contentLayout;
	}
	
	public void setContentLayout(ContentLayout contentLayout) {
		this.contentLayout = contentLayout;
	}

	public String getNamePattern() {
		return namePattern;
	}
	
	public void setNamePattern(String namePattern) {
		this.namePattern = namePattern;
	}
	
	public boolean verifyNameMatch(String name ) {
		if (namePatternRegEx==null) {
			namePatternRegEx = Pattern.compile(namePattern);
		}
		return namePatternRegEx.matcher(name).matches();
	}

}
