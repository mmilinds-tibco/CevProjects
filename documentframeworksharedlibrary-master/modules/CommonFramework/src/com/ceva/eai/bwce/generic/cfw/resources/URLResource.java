package com.ceva.eai.bwce.generic.cfw.resources;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

import org.apache.commons.io.IOUtils;

public class URLResource implements Resource {
	final private URL url;
	final private String bundleName;
	final private long lastModified;

	// Method to extract the file name from the full path
	protected String extractName(URL url) {
		if (url == null) {
			return "";
		}
		return extractName(url.getPath());
	}

	protected String extractFolder(URL url) {
		if (url == null) {
			return "";
		}
		return extractFolder(url.getPath());
	}

	// Method to extract the file name from the full path
	protected String extractName(String fullPath) {
		// Extract the file name by finding the last occurrence of '/'
		int lastSlashIndex = fullPath.lastIndexOf('/');
		if (lastSlashIndex >= 0 && lastSlashIndex < fullPath.length() - 1) {
			return fullPath.substring(lastSlashIndex + 1); // Return the part after the last '/'
		}
		return fullPath; // If there's no '/', return the full path (it's likely just a file name)
	}

	protected String extractFolder(String fullPath) {
		// Extract the file name by finding the last occurrence of '/'
		int lastSlashIndex = fullPath.lastIndexOf('/');
		if (lastSlashIndex >= 0 && lastSlashIndex < fullPath.length() - 1) {
			return fullPath.substring(0, lastSlashIndex); // Return the part after the last '/'
		}
		return ""; // If there's no '/', return empty
	}
	
	public URLResource(URL url) {
		this.url = url;
		this.lastModified = 0;
		this.bundleName = "";
	}
	

	public URLResource(URL url, long lastModified) {
		this.url = url;
		this.lastModified = lastModified;
		this.bundleName = "";
	}
	
	public URLResource(URL url, long lastModified, String bundleName) {
		this.url = url;
		this.lastModified = lastModified;
		this.bundleName = bundleName;
	}	

	@Override
	public String getContent(String encoding) throws IOException {
		try (InputStream in = url.openStream()) {
			return IOUtils.toString(in, encoding);
		}
	}

	@Override
	public String getName() {
		return extractName(url);
	}
	
	@Override
	public String getBundleName() {
		return bundleName;
	}	

	@Override
	public String getFolderName() {
		return extractFolder(url);
	}

	@Override
	public String getFullname() {
		return url.toString();
	}

	@Override
	public String getURLString() {
		return url.toString();
	}

	@Override
	public URL getURL() {
		return url;
	}

	@Override
	public long lastModified() {
		return lastModified;
	}

	@Override
	public boolean exists() {
		return true;
	}

	@Override
	public int hashCode() {
		return getURL().hashCode();
	}
	
	@Override
	public boolean equals(Object obj) {
		if (!(obj instanceof Resource)) {
			return false;
		}
		Resource r2 = (Resource) obj;
		return this.getURL().equals(r2.getURL());
	}


}
