package com.ceva.eai.bwce.generic.cfw.scheduler;

import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.resources.Resource;
import com.tibco.bw.palette.shared.java.JavaProcessStarter;
import com.tibco.bw.runtime.EventSourceContext;

public class PollSchedulerStarter extends JavaProcessStarter<Object> implements PollSchedulerReloadListener {
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	static private final String NAME = "[" + PollSchedulerStarter.class.getSimpleName() + "]";
	private String starterID = "";
	private Pattern configurationPattern = Pattern.compile(".*");
	final private ConcurrentMap<String, PollScheduleJobEngine> starterEngines = new ConcurrentHashMap<>();
	private State state = State.IDLE;

	public enum State {
		IDLE, STARTING, STARTED, STOPPING, STOPPED, SHUTTINGDOWN, SHUTDOWN
	}

	public PollSchedulerGlobalInstance getPollScheduleGlobalInstance() throws Exception {
		if (this.getJavaGlobalInstance() instanceof PollSchedulerGlobalInstance) {
			return (PollSchedulerGlobalInstance) this.getJavaGlobalInstance();
		} else {
			throw new Exception("Please assign PollSchedulerGlobalInstance");
		}
	}

	public String getStarterID() {
		return starterID;
	}

	@Override
	public void init() throws Exception {		
		init(".*");
	}

	public void init(final String configurationPattern) throws Exception {
       init(this.getEventSourceContext().getProcessName(), configurationPattern);
	}
	
	public void init(final String starterID, final String configurationPattern) throws Exception {
		EventSourceContext<?> ctx = this.getEventSourceContext();
		String starterContext = String.format("Initialize StarterId: %s, ConfigurationPattern: %s, ActivityTypeId:%s, DeploymentUnitName:%s, DeploymentUnitVersion:%s, EventSourceId:%s, EventSourceInstanceId:%s, EventSourceName:%s, ModuleName:%s, ModuleVersion:%s, processName:%s", 
				starterID, configurationPattern, ctx.getActivityTypeId(),
				ctx.getDeploymentUnitName(), ctx.getDeploymentUnitVersion(), ctx.getEventSourceId(), 
				ctx.getEventSourceInstanceId(), ctx.getEventSourceName(), ctx.getModuleName(), ctx.getModuleVersion(), ctx.getProcessName());
		logger.info(NAME + " " + starterContext);

		PollSchedulerGlobalInstance gi = getPollScheduleGlobalInstance();
		this.starterID = starterID;
		if (configurationPattern != null && configurationPattern.length() > 0) {
			this.configurationPattern = Pattern.compile(configurationPattern);
		}
		Set<Resource> resources = gi.getMonitoredResources();
		for (Resource resource : resources) {
			onReload(resource.getURL().toString(), resource);
		}
		gi.addSchedulerStarter(starterID, this);
	}

	public State getState() {
		return state;
	}

	public String getStateStr() {
		return state.toString();
	}

	public PollScheduleJobEngine getJobEngine(final String engineID) {
		if (!this.starterEngines.containsKey(engineID)) {
			throw new RuntimeException("Engine with ID:" + engineID + " cannot be found in starter:" + getStarterID());
		}

		return starterEngines.get(engineID);
	}

	public boolean enginesStopped() throws Exception {
		boolean stopped = true;
		for (PollScheduleJobEngine engine : starterEngines.values()) {
			stopped = engine.isStarted();
			if (!stopped) {
				break;
			}
		}
		return stopped;
	}

	@Override
	public void onReload(final String configurationAlias, final Resource resource) {
		EnumSet<State> canReload = EnumSet.of(State.IDLE, State.STARTED, State.STOPPED);
		if (canReload.contains(state)) {
			logger.debug(NAME + " onReload " + configurationAlias + " " + resource.getURLString());
			if (configurationPattern.matcher(resource.getURLString()).matches()) {
				try {
					PollScheduleJobEngineBuilder builder = new PollScheduleJobEngineBuilder();
					logger.debug(NAME + " building engine " + configurationAlias + " " + resource.getURLString());
					PollScheduleJobEngine engine = null;
					if (resource.exists()) {
						engine = builder.setConfigurationAlias(resource.getURL().toString())
								.setConfigurationReference(resource.getURL())
								.setGlobalInstance(getPollScheduleGlobalInstance())
								.setStarter(this).build();
					} else {
						logger.warn(NAME + " resource " + resource.getURL().toString() + " does not exists.");
					}
					if (starterEngines.containsKey(resource.getURL().toString())) {
						logger.debug(NAME + " removing old engine");
						PollScheduleJobEngine oldEngine = starterEngines.get(resource.getURLString());
						oldEngine.onStop();
						oldEngine.cleanup();
						starterEngines.remove(resource.getURLString(), oldEngine);
					}
					if (engine != null) {
						starterEngines.putIfAbsent(resource.getURLString(), engine);
						if (state == State.STARTED && !engine.isStarted()) {
							engine.onStart();
						}
					}
				} catch (Exception e) {
					logger.error(NAME + " Unable to load " + resource.getURLString() + ":" + e, e);
				}
			}
		} else {
			logger.warn(NAME + " cannot reload config when " + state.toString());
		}
	}

	@Override
	public void onStart() throws Exception {
		EnumSet<State> canStart = EnumSet.of(State.STOPPED, State.IDLE);
		if (canStart.contains(state)) {
			logger.debug(NAME + " Starting");
			this.state = State.STARTING;
			for (PollScheduleJobEngine engine : starterEngines.values()) {
				if (!engine.isStarted()) {
					logger.debug(NAME + " Starting " + engine.getConfigurationReference());
					engine.onStart();
					logger.debug(NAME + " Started " + engine.getConfigurationReference());
				}
			}
			this.state = State.STARTED;
			logger.debug(NAME + " Started");
		} else {
			logger.warn(NAME + " cannot start when " + state.toString());
		}
	}

	@Override
	public void onStop() throws Exception {
		EnumSet<State> canStop = EnumSet.of(State.STARTED);
		if (canStop.contains(state)) {
			logger.debug(NAME + " Stopping");
			this.state = State.STOPPING;
			for (PollScheduleJobEngine engine : starterEngines.values()) {
				if (engine.isStarted()) {
					logger.debug(NAME + " Stopping " + engine.getConfigurationReference());
					engine.onStop();
					logger.debug(NAME + " Stopped " + engine.getConfigurationReference());
				}
			}
			this.state = State.STOPPED;
			logger.debug(NAME + " Stopped");
		} else {
			logger.warn(NAME + " cannot stop when " + state.toString());
		}
	}

	@Override
	public void onShutdown() {
		EnumSet<State> canShutdown = EnumSet.of(State.IDLE, State.STARTED, State.STOPPED);
		if (canShutdown.contains(state)) {
			logger.debug(NAME + " Shutting down");
			if (this.state == State.STARTED) {
				try {
					onStop();
				} catch (Exception e) {
					logger.warn(NAME + " Error onShutdown " + e, e);
				}
			}
			this.state = State.SHUTTINGDOWN;
			cleanup();
			this.state = State.SHUTDOWN;
			logger.debug(NAME + " Shut down");
		} else {
			logger.warn(NAME + " cannot shutdown when " + state.toString());
		}
	}

	public void cleanup() {
		try {
			getPollScheduleGlobalInstance().removeSchedulerStarter(starterID);
		} catch (Exception e) {
		}
		for (PollScheduleJobEngine engine : starterEngines.values()) {
			engine.cleanup();
		}
		starterEngines.clear();
		state = State.IDLE;
	}

	@Override
	public Class<PollScheduleJobInfo> getOutputObjectType() {
		return PollScheduleJobInfo.class;
	}

}
