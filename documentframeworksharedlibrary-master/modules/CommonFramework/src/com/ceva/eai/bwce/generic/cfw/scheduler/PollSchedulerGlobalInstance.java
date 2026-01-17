package com.ceva.eai.bwce.generic.cfw.scheduler;

import java.io.IOException;
import java.io.Serializable;
import java.net.URL;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentSkipListSet;

import javax.xml.namespace.NamespaceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.resources.Resource;
import com.ceva.eai.bwce.generic.cfw.resources.URLResource;
import com.tibco.bw.palette.shared.java.ModuleProperties;

public class PollSchedulerGlobalInstance implements Serializable {

	private static final long serialVersionUID = -3649196755078634969L;
	static final String NAME = "[" + PollSchedulerGlobalInstance.class.getSimpleName() + "]";
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	final private ConcurrentMap<String, PollSchedulerStarter> schedulerStarters = new ConcurrentHashMap<>();
	private final Properties properties = new Properties();
	private String instanceID;
	private String loopExpression;
	private String intervalExpression;
	private String cronExpression;
	private String[] filterExpressions;
	private final NamespaceContextImp nsContext = new NamespaceContextImp();
	private Map<?, ?> moduleProperties;
	private Set<Resource> monitoredResources = new ConcurrentSkipListSet<>(new ResourceComparator());
	
	public class ResourceComparator implements Comparator<Resource> {

		@Override
		public int compare(Resource res0, Resource res1) {			
            return res0.getURLString().compareTo(res0.getURLString());
		}
		
	}

	@ModuleProperties
	public <K, V> void loadProperties(Map<K, V> moduleProperties) {
		logger.info(NAME + " setting module properties " + moduleProperties);
		this.moduleProperties = moduleProperties;
	}

	public Map<?, ?> getModuleProperties() {
		return this.moduleProperties;
	}

	final public class NamespaceContextImp implements NamespaceContext {

		private final Map<String, String> namespaces = new HashMap<>();

		@Override
		public String getNamespaceURI(String prefix) {
			logger.debug(NAME + " Find URI for prefix:" + prefix);
			return namespaces.get(prefix);
		}

		@Override
		public String getPrefix(String namespaceURI) {
			logger.debug(NAME + " Find prefix for URI:" + namespaceURI);
			String prefix = null;
			for (Map.Entry<String, String> entry : namespaces.entrySet()) {
				if (entry.getValue().equalsIgnoreCase(namespaceURI)) {
					prefix = entry.getKey();
					break;
				}
			}
			return prefix;
		}

		@Override
		public Iterator<String> getPrefixes(String namespaceURI) {
			return namespaces.keySet().iterator();
		}

		public void addNamespaces(String namespaces) {
			String[] nsArray = namespaces.split(",");
			if (nsArray != null && nsArray.length > 0) {
				for (String nsStr : nsArray) {
					String[] nameVal = nsStr.split("=");
					if (nameVal != null && nameVal.length == 2) {
						String prefix = nameVal[0];
						String nsURI = nameVal[1];
						logger.debug("{} Setting namespace {}={}", NAME, prefix, nsURI);
						this.namespaces.put(prefix, nsURI);
					}
				}
			}
		}
	}

	public String[] getFilterExpressions() {
		return filterExpressions;
	}

	public String getInstanceID() {
		return instanceID;
	}

	public String getIntervalExpression() {
		return intervalExpression;
	}

	public String getCronExpression() {
		return cronExpression;
	}

	public String getLoopExpression() {
		return loopExpression;
	}

	public NamespaceContextImp getNsContext() {
		return nsContext;
	}

	public PollSchedulerGlobalInstance(final String instanceID, final String loopExpression, final String intervalExpression, final String cronExpression, final String filterExpressions,
			final String namespaces, final int fileMonitorInterval) {
		this.init(instanceID, loopExpression, intervalExpression, cronExpression, filterExpressions, namespaces, fileMonitorInterval);
	}

	private void init(final String instanceID, final String loopExpression, final String intervalExpression, final String cronExpression, final String filterExpressions, final String namespaces,
			final int resourceMonitorInterval) {
		this.instanceID = instanceID;
		this.loopExpression = loopExpression;
		this.intervalExpression = intervalExpression;
		this.nsContext.addNamespaces(namespaces);
		this.cronExpression = cronExpression;
		this.filterExpressions = filterExpressions.split(",");
	}

	public void addConfigResource(String alias, String resourceReference) {
		try {
			Resource resource = new URLResource(new URL(resourceReference));
			if (resource.exists()) {
				monitoredResources.add(resource);
				resourceChanged(resource);
				logger.debug(NAME + " Added config resource " + resourceReference + " for monitoring");
			}
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public void addConfigResources(String alias, String[] resourceReferences) {
		for (String resourceReference : resourceReferences) {
			addConfigResource(alias, resourceReference);
		}
	}

	public void removeConfigResource(String alias, String resourceReference) {
		try {
			Resource resource = new URLResource(new URL(resourceReference));
			if (monitoredResources.contains(resource)) {
				monitoredResources.remove(resource);
				resourceChanged(resource);
				logger.debug(NAME + " removed config resource " + resourceReference + " for monitoring");
			}
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public void removeConfigResources(String alias, String[] resourceReferences) {
		for (String resourceReference : resourceReferences) {
			removeConfigResource(alias, resourceReference);
		}
	}

	public void addSchedulerStarter(final String starterID, final PollSchedulerStarter starter) {
		this.schedulerStarters.put(starterID, starter);
		logger.debug(NAME + " Added  starter  " + starterID);

	}

	public void removeSchedulerStarter(final String starterID) {
		this.schedulerStarters.remove(starterID);
		logger.debug(NAME + " Removed starter  " + starterID);
	}

	public PollSchedulerStarter getSchedulerStarter(final String starterID) {
		if (!this.schedulerStarters.containsKey(starterID)) {
			throw new RuntimeException("Starter with ID:" + starterID + " cannot be found in instance:" + getInstanceID());
		}
		return this.schedulerStarters.get(starterID);
	}

	public void resourceChanged(Resource resource) {
		logger.debug(NAME + " received file change event for resource  " + resource.getURLString());
		schedulerStarters.values().forEach(schedulerStarter -> {
			schedulerStarter.onReload(resource.getURLString(), resource);
		});
	}

	public Set<Resource> getMonitoredResources() {
		return monitoredResources;
	}

	public void cleanup() {
		logger.debug(NAME + " being cleaned");
		monitoredResources.clear();
		properties.clear();
		logger.info(NAME + " cleaned");
	}

	private PollScheduleJob getScheduleJob(PollScheduleJobInfo jobInfo) {
		return getSchedulerStarter(jobInfo.getProcessStarterID()).getJobEngine(jobInfo.getSchedulerEngineID()).getScheduleJob(jobInfo.getJobID());
	}

	public boolean isJobStopped(PollScheduleJobInfo jobInfo) {

		return getScheduleJob(jobInfo).isStopped();
	}

	public void eventDone(PollScheduleJobInfo jobInfo) {
		getScheduleJob(jobInfo).setEventDone(true);
	}

	public boolean isEventDone(PollScheduleJobInfo jobInfo) {
		return getScheduleJob(jobInfo).isEventDone();
	}
}
