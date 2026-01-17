package com.ceva.eai.bwce.generic.cfw.businessrules;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.ceva.eai.bwce.generic.cfw.resources.Resource;
import com.ceva.eai.bwce.generic.cfw.resources.ResourceManager;

import freemarker.cache.TemplateLoader;
import freemarker.template.Configuration;
import freemarker.template.TemplateExceptionHandler;
import freemarker.template.TemplateModelException;

public class BusinessRulesTemplateLoader implements TemplateLoader {

	private final Map<String, String> inlineTemplates = new ConcurrentHashMap<>();
	private ResourceManager resourceManager;
	private freemarker.template.Configuration templateConfiguration;
	
	private void createTemplateConfiguration() throws IOException {
		createTemplateConfiguration(Collections.emptyMap());
	}

	private void createTemplateConfiguration(final Map<String, String> properties) throws IOException {
		if (templateConfiguration == null) {
			Configuration cfg = new Configuration(Configuration.getVersion());
			cfg.setLocalizedLookup(false);
			cfg.setDefaultEncoding("UTF-8");
			cfg.setTemplateLoader(this);
			cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
			cfg.setLogTemplateExceptions(false);
			if (properties != null && !properties.isEmpty()) {
				try {
					cfg.setSharedVariables(properties);
				} catch (TemplateModelException tme) {
					throw new IOException(tme);
				}
			}
			templateConfiguration = cfg;
			// logger.info("Created template configuration");
		}
	}
	
	public freemarker.template.Configuration getTemplateConfiguration() throws IOException {
		createTemplateConfiguration();
		return templateConfiguration;
	}

	public BusinessRulesTemplateLoader(ResourceManager resourceManager) {
		this.resourceManager = resourceManager;
	}

	public void addInlineTemplate(String name, String templateText) {
		inlineTemplates.put(name, templateText);
	}

	public void removeInlineTemplate(String name) {
		inlineTemplates.remove(name);
	}

	public void clear() {
		inlineTemplates.clear();
	}

	@Override
	public Object findTemplateSource(final String name) throws IOException {
		if (inlineTemplates.containsKey(name)) {
			return name;
		} else {
			Resource templateSource = null;
			try {
				templateSource = resourceManager.getResourceByName(name);
			} catch (Exception e) {
				throw new IOException(e);
			}
			return templateSource;
		}
	}

	@Override
	public long getLastModified(Object templateSource) {
		long lastModified = 0;
		if (templateSource instanceof Resource) {
			Resource resource = (Resource) templateSource;
			lastModified = resource.lastModified();
		} else if (templateSource instanceof String) {
			lastModified = 0;
		}
		return lastModified;
	}

	@Override
	public Reader getReader(Object templateSource, String encoding) throws IOException {
		Reader reader = null;
		if ((templateSource instanceof Resource)) {
			reader = new StringReader(((Resource) templateSource).getContent(encoding));
		} else if (templateSource instanceof String) {
			if (!inlineTemplates.containsKey(templateSource.toString())) {
				throw new IOException(String.format("Provided inline template source %s is not correctly loaded", templateSource.toString()));
			} else {
				reader = new StringReader(inlineTemplates.get(templateSource.toString()));
			}
		} else {
			throw new IOException("Provided template source is not of correct type");
		}
		return reader;
	}

	@Override
	public void closeTemplateSource(Object templateSource) throws IOException {
	}

}
