package com.ceva.eai.bwce.generic.cfw.config;

import java.io.IOException;
import java.io.Serializable;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.resources.Resource;
import com.ceva.eai.bwce.generic.cfw.resources.ResourceManager;
import com.ceva.eai.bwce.generic.cfw.resources.URLResource;
import com.ceva.eai.bwce.generic.cfw.utils.template.TemplateUtil;
import com.ceva.eai.bwce.generic.cfw.utils.xmlio.out.XMLEncode;
import com.tibco.bw.palette.shared.java.ModuleProperties;

public class ConfigResourcesGlobalInstance implements Serializable {

	private static final long serialVersionUID = 1794797032035584374L;
	private static final String NAME = "[" + ConfigResourcesGlobalInstance.class.getSimpleName() + "]";

	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	private ResourceManager resourceManager;
	private Map<?, ?> moduleProperties;

	@ModuleProperties
	public <K, V> void loadProperties(Map<K, V> moduleProperties) {
		logger.info(NAME + " setting module properties " + moduleProperties);
		this.moduleProperties = moduleProperties;
	}

	public Map<?, ?> getModuleProperties() {
		return this.moduleProperties;
	}

	public ConfigResourcesGlobalInstance() {
	}
	
	public ConfigResourcesGlobalInstance getInstance() {
		return this;
	}

	public void cleanup() {
		if (this.resourceManager != null) {
			this.resourceManager.shutdown();
		}
		if (this.moduleProperties != null) {
			this.moduleProperties.clear();
		}
	}

	public ConfigResourcesGlobalInstance(String configBasePathArg) {
		logger.debug("{} Initializing ConfigResourceGlobalInstance: basePath: {}", NAME, configBasePathArg);
		resourceManager = new ResourceManager(configBasePathArg);
	}

	public Resource findResource(final String name) throws IOException {
		Resource templateSource = null;
		try {
			String resourceName = TemplateUtil.getInstance().changeMacros(name);
			templateSource = resourceManager.getResourceByName(resourceName);
		} catch (Exception e) {
			throw new IOException(e);
		}
		return templateSource;
	}

	private void addXMLField(StringBuilder buf, String name, String type, String value) {
		//buf.append("<").append(name).append(" type=\"").append(type).append("\">");
		buf.append("<").append(name).append(">");		
		buf.append(XMLEncode.xmlEncodeTextAsPCDATA(value));
		buf.append("</").append(name).append(">");

	}

	private String toXML(List<Resource> resources, String namespace) throws MalformedURLException {
		StringBuilder buffer = new StringBuilder();
		buffer.append("<Resources");
		if (namespace != null && !namespace.isEmpty()) {
			buffer.append(" xmlns=\"").append(namespace).append("\">");
		} else {
			buffer.append(">");
		}
		for (Resource resource : resources) {
			buffer.append("<Resource>");
			addXMLField(buffer, "URL", "string", resource.getURL().toExternalForm());
			addXMLField(buffer, "Path", "string", resource.getFolderName());
			addXMLField(buffer, "Name", "string", resource.getName());
			addXMLField(buffer, "LastModified", "long", Long.toString(resource.lastModified()));
			buffer.append("</Resource>");
		}
		buffer.append("</Resources>");
		return buffer.toString();
	}

	public String getResourceXML(String[] rootURI, String namespace, String pattern, boolean recursive) throws Exception {
		Set<Resource> hashSet = getResourceList(rootURI, pattern, recursive);
		return toXML(new ArrayList<>(hashSet), namespace);
	}
	
	public Set<Resource> getResourceList(String[] rootURI, String pattern, boolean recursive) {
		LinkedHashSet<Resource> hashSet = new LinkedHashSet<>();
		for (int i = 0; i < rootURI.length; i++) {
			String root = TemplateUtil.getInstance().changeMacros(rootURI[i]);
			logger.debug("{} Getting resources for {}", NAME, root);
			List<Resource> rList = resourceManager.findResources(root, pattern, recursive);
			hashSet.addAll(rList);
		}
		return hashSet;        		
	}

	public String getContent(String uriArg) throws Exception {
		String content = "";
		String uri = TemplateUtil.getInstance().changeMacros(uriArg);
		logger.debug("{} Getting content for resource with URI: {}", NAME, uri);
		Resource resource = new URLResource(new URL(uri),0);
		if (resource != null && resource.exists()) {
			content = resource.getContent("UTF-8");
		} else {
			logger.warn(NAME + " Resource " + uri + " does not exist or is unsupported type");
		}
		return content;
	}
	
	public ResourceManager getResourceManager() {
		return resourceManager;
	}

}
