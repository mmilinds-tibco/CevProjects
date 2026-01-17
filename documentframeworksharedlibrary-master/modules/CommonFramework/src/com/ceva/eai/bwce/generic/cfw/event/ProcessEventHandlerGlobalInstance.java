package com.ceva.eai.bwce.generic.cfw.event;

import java.util.Collection;
import java.util.Dictionary;
import java.util.Hashtable;
import java.util.Map;

import org.osgi.framework.BundleContext;
import org.osgi.framework.InvalidSyntaxException;
import org.osgi.framework.ServiceReference;
import org.osgi.framework.ServiceRegistration;
import org.osgi.service.cm.Configuration;
import org.osgi.service.cm.ConfigurationAdmin;
import org.osgi.service.event.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.tibco.bw.sharedresource.runtime.Activator;
import com.tibco.bw.thor.frwk.api.ApplicationProperties;
import com.tibco.bw.thor.frwk.api.Property;

public class ProcessEventHandlerGlobalInstance {
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	static final String NAME = "[" + ProcessEventHandlerGlobalInstance.class.getSimpleName() + "]";
	private ServiceRegistration<EventHandler> registration;
	private BundleContext context = Activator.getBundleContext();
	private ConfigurationAdmin configAdmin;

	private ConfigurationAdmin getConfigAdmin() throws Exception {
		if (this.configAdmin == null) {
			ServiceReference<ConfigurationAdmin> sr = context.getServiceReference(ConfigurationAdmin.class);
			if (sr != null) {
				this.configAdmin = context.getService(sr);
			}
		}
		if (this.configAdmin != null) {
			logger.info("Successfully obtained ConfigurationAdmin service.");
		} else {
			throw new Exception("ConfigurationAdmin service not found!");
		}
		return this.configAdmin;
	}

	private ApplicationProperties getApplicationProperties(BundleContext ctx) throws InvalidSyntaxException {
		ApplicationProperties service = null;
		StringBuilder filter = new StringBuilder();
		filter.append("(&").append("(objectClass=").append(ApplicationProperties.class.getName()).append("))");
		Collection<ServiceReference<ApplicationProperties>> refs = ctx.getServiceReferences(ApplicationProperties.class, filter.toString());
		if (refs!=null ) {
			ServiceReference<ApplicationProperties> reference = refs.iterator().next();
			if (reference!=null) { 
				try {
					service = (ApplicationProperties) ctx.getService(reference);
				} finally {
					ctx.ungetService(reference);
				}
			}
		}
		return service;
	}

	private void enableProcessInstrumentationStats() {
		try {
			ApplicationProperties appProps = getApplicationProperties(context);
			// String filter =
			// "(&(service.factoryPid=com.tibco.bw.stat.processinstrumentation.admin)(appName="
			// + appName + ")(" + "appVersion" + "=" + appVersion + "))";
			Configuration configuration = getConfigAdmin().createFactoryConfiguration("com.tibco.bw.stat.processinstrumentation.admin", null);
			Dictionary<String, Object> config = configuration.getProperties();
			if (config == null) {
				config = new Hashtable<>();
			}
			Map<String, Property> props = appProps.getCommonProperties();
			String appName = props.get("BW.APPLICATION.NAME").getValue().toString();
			String appVersion = props.get("BW.APPLICATION.VERSION").getValue().toString();
			config.put("appName", appName);
			config.put("appVersion", appVersion);
			config.put("processName", "defaultValue");
			configuration.update(config);
		} catch (Exception e) {
			this.logger.error("Failed to enable/disable process instrumentation stats. Cause by- " + e.getLocalizedMessage(), e);
		}
	}


	public ProcessEventHandlerGlobalInstance() {
		this.enableProcessInstrumentationStats();
		this.enableProcessEventHandler();
	}

	public void enableProcessEventHandler() {
		BWEventSubscriber subscriber = new BWEventSubscriber();
		Hashtable<String, Object> properties = new Hashtable<>();
		properties.put("event.topics", "com/tibco/audit/*");
		properties.put("event.type", "bw");

		registration = context.registerService(EventHandler.class, subscriber, properties);
		logger.info("{} Event Subscriber registered.", NAME);
	}

	public void disableProcessEventHandler() {
		if (registration != null) {
			registration.unregister();
			logger.info("{} Event Subscriber unregistered.", NAME);
		}
	}

}
