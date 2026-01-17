package com.ceva.eai.bwce.generic.cfw.http;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class HttpHeaders implements Serializable {

	private static final long serialVersionUID = 7691074651675218415L;
	private List<TransportHeader> transportHeader = new ArrayList<>();
	private String contentType;
	private String contentEncoding;
	private String contentTransferEncoding;
	private String contentDisposition;

	
	public List<TransportHeader> getTransportHeader() {
		return transportHeader;
	}
	
	public void setTransportHeader(List<TransportHeader> requestHeader) {
		this.transportHeader = requestHeader;
	}

	public String getContentType() {
		return contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	public String getContentEncoding() {
		return contentEncoding;
	}

	public void setContentEncoding(String contentEncoding) {
		this.contentEncoding = contentEncoding;
	}

	public String getContentTransferEncoding() {
		return contentTransferEncoding;
	}

	public void setContentTransferEncoding(String contentTransferEncoding) {
		this.contentTransferEncoding = contentTransferEncoding;
	}
	
	public String getContentDisposition() {
		return contentDisposition;
	}
	
	public void setContentDisposition(String contentDisposition) {
		this.contentDisposition = contentDisposition;
	}
	
}
