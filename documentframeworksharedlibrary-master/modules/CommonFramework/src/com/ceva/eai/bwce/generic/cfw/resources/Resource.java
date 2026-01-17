package com.ceva.eai.bwce.generic.cfw.resources;

import java.io.IOException;
import java.net.URL;

public interface Resource {
		
	public String getContent(String encoding) throws IOException ;
	
	public String getName();
	
	public String getBundleName();

	public String getFolderName();
	
	public String getFullname();
	
	public String getURLString();

	public URL getURL();
	
	public long lastModified();
	
	public boolean exists();
}
