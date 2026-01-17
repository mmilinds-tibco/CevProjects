package com.ceva.eai.bwce.generic.cfw.startmanagement;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Dictionary;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceReference;
import org.osgi.framework.ServiceRegistration;
import org.osgi.service.component.ComponentContext;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;
import org.osgi.util.tracker.ServiceTracker;
import org.osgi.util.tracker.ServiceTrackerCustomizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.tibco.bw.thor.frwk.api.ApplicationProperties;
import com.tibco.bw.thor.frwk.api.Property;
import com.tibco.bw.thor.management.model.node.ApplicationRuntimeState;
import com.tibco.bw.thor.management.model.node.Component;
import com.tibco.bw.thor.runtime.api.BWApplication;

public class StartManagerImpl implements StartManager, EventHandler {

	private final static Logger logger = LoggerFactory.getLogger(StartManagerImpl.class);
	private static final String MODULE_NAME = "CommonFramework";
	private static final String STARTERS_LIST = "SM_StartersList";
	private static final String DEFAULT_STATE = "SM_DefaultState";
	private static final String MAX_RETRIES = "SM_MaxRetries";
	private static final String BASE_DELAY_SECONDS = "SM_BaseDelaySec"; // initial retry delay
	private static final String MAX_DELAY_SECONDS = "SM_MaxDelaySec"; // max delay
	private static final String MODULE_PROP_PREFIX = "/CommonCore/StartManager/";
	private BundleContext bundleContext;
	private ServiceTracker<BWApplication, BWApplication> bwAppTracker;
	private ServiceTracker<ApplicationProperties, ApplicationProperties> appPropTracker;
	private final ScheduledExecutorService appReadyScheduler = Executors.newSingleThreadScheduledExecutor();
	private final ScheduledExecutorService appStateScheduler = Executors.newSingleThreadScheduledExecutor();
	private volatile BWApplication bwApplication;
	private volatile ApplicationProperties appProperties;
	private volatile AppState currentState = AppState.INITIALIZING;
	private ServiceRegistration<?> appStateChangeServiceReg;
	public static final String BW_EVENT_TYPE_PROPERTY = "event.type";
	public static final String BW_EVENT_TYPE_PROPERTY_VALUE = "bw";
	private static final int MAX_RETRIES_DEFAULT = 20;
	private static final int BASE_DELAY_SECONDS_DEFAULT = 2; // initial retry delay
	private static final int MAX_DELAY_SECONDS_DEFAULT = 60; // max delay

	public enum AppState {
		INITIALIZING, READY
	}

	public enum ComponentState {
		START, STOP, DEFAULT;

		public ComponentState checkState(String currentState) {
			switch (this) {
			case START:
				return !"Started".equalsIgnoreCase(currentState) ? START : DEFAULT;
			case STOP:
				return "Started".equalsIgnoreCase(currentState) ? STOP : DEFAULT;
			case DEFAULT:
			default:
				return DEFAULT;
			}
		}
	}

	/**
	 * Retrieves the current state in a thread-safe manner.
	 * 
	 * @return The current State enum value.
	 */
	public AppState getCurrentState() {
		return currentState;
	}

	/**
	 * Changes the state in a thread-safe manner. This is safe because writing to a
	 * volatile variable is atomic.
	 * 
	 * @param newState The new State to switch to.
	 */
	public void transitionTo(AppState newState) {
		if (newState != null && currentState != null && !currentState.equals(newState)) {
			logger.info("Transitioning from " + currentState + " to " + newState);
			// Direct assignment is thread-safe due to the 'volatile' keyword.
			this.currentState = newState;
		}
	}

	public boolean isAppReady() {
		return currentState == AppState.READY;
	}

	void activate(ComponentContext context) {
		this.bundleContext = context.getBundleContext();
		logger.info("Activating BWApplication service tracker.");
		appPropTracker = createApplicationPropertiesTracker();
		appPropTracker.open();
		bwAppTracker = createBWApplicationTracker();
		bwAppTracker.open();
		registerAppStateChangeEvent();
	}

	void deactivate(ComponentContext context) {
		if (bwAppTracker != null) {
			bwAppTracker.close();
			logger.info("Deactivated BWApplication service tracker.");
		}
		if (appPropTracker != null) {
			appPropTracker.close();
			logger.info("Deactivated ApplicationProperties service tracker.");
		}
		shutdownAppReadyScheduler();
		shutdownAppStateScheduler();
		logger.info("StartManager deactivated");
	}

	synchronized void registerAppStateChangeEvent() {
		Dictionary<String, Object> processProp = new Hashtable<>();
		String[] processStatsServiceNames = new String[] { EventHandler.class.getName(),
				StartManagerImpl.class.getName() };
		String[] processEventTopics = new String[] { "com/tibco/bw/runtime/AppStateChangedEvent" };

		processProp.put(EventConstants.EVENT_TOPIC, processEventTopics);
		processProp.put(BW_EVENT_TYPE_PROPERTY, BW_EVENT_TYPE_PROPERTY_VALUE);
		appStateChangeServiceReg = bundleContext.registerService(processStatsServiceNames, this, processProp);
	}

	synchronized void unregisterAppStateChangeEvent() {
		if (appStateChangeServiceReg != null) {
			appStateChangeServiceReg.unregister();
			appStateChangeServiceReg = null;
		}
	}

	@Override
	public void handleEvent(Event event) {
		Object state = event.getProperty("state");
		if (state != null && (state instanceof ApplicationRuntimeState)) {
			ApplicationRuntimeState appState = (ApplicationRuntimeState) state;
			if ("Running".equalsIgnoreCase(appState.getState()) || "Stopped".equalsIgnoreCase(appState.getState())) {
				transitionTo(AppState.READY);
				logger.info("Got application ready event");
				unregisterAppStateChangeEvent();
			}
		}
	}

	private ServiceTracker<BWApplication, BWApplication> createBWApplicationTracker() {
		return new ServiceTracker<>(bundleContext, BWApplication.class,
				new ServiceTrackerCustomizer<BWApplication, BWApplication>() {
					@Override
					public BWApplication addingService(ServiceReference<BWApplication> reference) {
						BWApplication service = bundleContext.getService(reference);
						bwApplication = service;
						logger.info("BWApplication service registered.");
						checkDependencies();
						return service;
					}

					@Override
					public void removedService(ServiceReference<BWApplication> reference, BWApplication service) {
						bundleContext.ungetService(reference);
						bwApplication = null;
						logger.warn("BWApplication service unregistered. Stopping main logic.");
					}

					@Override
					public void modifiedService(ServiceReference<BWApplication> reference, BWApplication service) {
						logger.warn("BWApplication service updated.");
					}
				});
	}

	private ServiceTracker<ApplicationProperties, ApplicationProperties> createApplicationPropertiesTracker() {
		return new ServiceTracker<>(bundleContext, ApplicationProperties.class,
				new ServiceTrackerCustomizer<ApplicationProperties, ApplicationProperties>() {
					@Override
					public ApplicationProperties addingService(ServiceReference<ApplicationProperties> reference) {
						ApplicationProperties service = bundleContext.getService(reference);
						appProperties = service;
						logger.info("ApplicationProperties service registered.");
						checkDependencies();
						return service;
					}

					@Override
					public void removedService(ServiceReference<ApplicationProperties> reference,
							ApplicationProperties service) {
						bundleContext.ungetService(reference);
						appProperties = null;
						logger.warn("ApplicationProperties service unregistered.");
					}

					@Override
					public void modifiedService(ServiceReference<ApplicationProperties> reference,
							ApplicationProperties service) {
						logger.warn("ApplicationProperties service updated.");
					}
				});
	}

	private synchronized void checkDependencies() {
		if (bwApplication != null && appProperties != null) {
			logger.info("All essential services are available. Executing main logic.");
			try {
				run();
			} catch (Exception e) {
				logger.warn("Issue happened on component starter evaluation: {}", e.getMessage(), e);
			}
		}
	}

	private String getProperty(String name, String defaultValue) {
		String result = null;
		if (appProperties != null) {
			try {
				Property prop = appProperties.getProperty(MODULE_NAME, MODULE_PROP_PREFIX + name);
				if (prop != null && prop.getValue() != null) {
					result = prop.getValue().toString();
				}
			} catch (Exception e) {
				logger.warn("Unable to get app property {}: {}", name, e.getMessage());
			}
		}
		if (isEmpty(result)) {
			result = System.getProperty(name);
		}
		if (isEmpty(result)) {
			result = System.getenv(name);
		}
		if (isEmpty(result)) {
			result = defaultValue;
		}
		return result;
	}

	static private boolean isEmpty(final String s) {
		return s == null || s.length() == 0;
	}

	public void run() throws Exception {
		if (bwApplication == null) {
			logger.warn("BWApplication is not assigned");
			return;
		}

		final class AppReadyChecker implements Runnable {
			private ScheduledFuture<?> selfFuture;

			@Override
			public void run() {
				try {
					if (isAppReady()) {
						logger.info("Application is ready. Executing main logic...");

						// Cancel further checks
						if (selfFuture != null) {
							selfFuture.cancel(false);
						}

						// Run the main logic asynchronously
						CompletableFuture.runAsync(() -> {
							runMainLogic();
							shutdownAppReadyScheduler(); // clean up after execution
						});
					}
				} catch (Exception e) {
					logger.error("Error while executing main logic async", e);
				}
			}

			public void setSelfFuture(ScheduledFuture<?> selfFuture) {
				this.selfFuture = selfFuture;
			}
		}

		AppReadyChecker checker = new AppReadyChecker();
		ScheduledFuture<?> future = appReadyScheduler.scheduleAtFixedRate(checker, 0, 100, TimeUnit.MILLISECONDS);
		checker.setSelfFuture(future);

		logger.info("Started async scheduler to wait for app readiness...");
	}

	public static class StarterEntry {

		private final String starterName;
		private final ComponentState desiredState;

		public StarterEntry(String starterName, String desiredState) {
			this.starterName = starterName;
			this.desiredState = ComponentState.valueOf(desiredState.toUpperCase());
		}

		public ComponentState getDesiredState() {
			return desiredState;
		}

		public String getStarterName() {
			return starterName;
		}

		@Override
		public String toString() {
			return String.format("%s:%s", starterName, desiredState);
		}

		@Override
		public int hashCode() {
			return Objects.hash(starterName);
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj) {
				return true;
			}
			if (obj == null) {
				return false;
			}
			if (getClass() != obj.getClass()) {
				return false;
			}
			StarterEntry other = (StarterEntry) obj;
			return Objects.equals(starterName, other.starterName);
		}

	}

	private void runMainLogic() {

		String startersRawList = getProperty(STARTERS_LIST, "").trim();
		ComponentState defaultState = ComponentState.valueOf(getProperty(DEFAULT_STATE, ComponentState.DEFAULT.name()));

		Map<String, StarterEntry> starterMap = new HashMap<>();
		if (!startersRawList.isEmpty()) {
			for (String name : startersRawList.split(",")) {
				String[] namePair = name.split(":");
				if (namePair.length == 2) {
					String starter = namePair[0].trim();
					String state = namePair[1].trim();
					StarterEntry se = new StarterEntry(starter, state);
					starterMap.put(se.starterName, se);
				}
			}
		}
		logger.info("defaultStartState:{}, startersList:{}", defaultState, starterMap);
		logger.info("Scheduling async app-state monitor to align starter states...");
		scheduleAppStateMonitor(bwApplication, starterMap, defaultState);
	}

	private void scheduleAppStateMonitor(BWApplication bwApp, Map<String, StarterEntry> starterMap, ComponentState defaultState) {

		final int maxRetries = Integer.parseInt(getProperty(MAX_RETRIES, Integer.toString(MAX_RETRIES_DEFAULT)));
		final int baseDelaySeconds = Integer
				.parseInt(getProperty(BASE_DELAY_SECONDS, Integer.toString(BASE_DELAY_SECONDS_DEFAULT)));
		final int maxDelaySeconds = Integer
				.parseInt(getProperty(MAX_DELAY_SECONDS, Integer.toString(MAX_DELAY_SECONDS_DEFAULT)));

		AtomicInteger attempts = new AtomicInteger(0);

		Runnable monitorTask = new Runnable() {

			@Override
			public void run() {
				try {
					attempts.incrementAndGet();
					Collection<Component> components = bwApp.getComponents();
					if (components == null || components.isEmpty()) {
						logger.warn("No components found in BWApplication (attempt {})", attempts.get());
						reschedule();
						return;
					}

					List<String> pendingComponents = new ArrayList<>();

					for (Component component : components) {
						String name = component.getName();
						String processName = getProcessName(component);
						String status = component.getComponentStatus().getStarterState().toString();

						ComponentState desiredState = getDesiredState(name, processName, starterMap, defaultState);

						ComponentState action = desiredState.checkState(status);
						switch (action) {
						case START:
							pendingComponents.add(name);
							bwApp.startComponent(name);
							logger.info("Started component: {}, process:{}", name, processName);
							break;
						case STOP:
							pendingComponents.add(name);
							bwApp.stopComponent(name);
							logger.info("Stopped component: {}, process:{}", name, processName);
							break;
						case DEFAULT:
						default:
							logger.debug("No action for component: {}, process:{} (already in desired state: {})", name,
									processName, status);
						}
					}

					if (pendingComponents.isEmpty()) {
						logger.info("All components are now in their desired state. Stopping scheduler.");
						shutdownAppStateScheduler();
						return;
					}

					if (attempts.get() >= maxRetries) {
						logger.warn("Max retry count ({}) reached. Some components did not reach desired state.",
								maxRetries);
						shutdownAppStateScheduler();
						return;
					}

					logger.debug("Components still pending: {}. Scheduling next check.", pendingComponents);
					reschedule();

				} catch (Exception e) {
					logger.error("Error while checking application state: {}", e.getMessage(), e);
					// Retry after fixed delay even if exception occurs
					reschedule();
				}
			}

			private void reschedule() {
				int attempt = attempts.get();

				// Compute exponential delay: baseDelay * 2^(attempt-1)
				double exponentialDelay = baseDelaySeconds * Math.pow(2, attempt - 1);

				// Cap delay to maxDelaySeconds
				long delay = (long) Math.min(exponentialDelay, maxDelaySeconds);

				// Optional jitter ±20%
				long jitteredDelay = (long) (delay * (0.8 + Math.random() * 0.4));

				logger.debug("Scheduling next check in {} seconds (attempt {})", jitteredDelay, attempt);

				appStateScheduler.schedule(this, jitteredDelay, TimeUnit.SECONDS);
			}
		};

		// Run immediately
		appStateScheduler.submit(monitorTask);
		logger.info("Started app state monitor to periodically check and adjust component states.");
	}

	private void shutdownAppStateScheduler() {
		logger.info("Shutting down app state scheduler...");
		appStateScheduler.shutdown();
		try {
			if (!appStateScheduler.awaitTermination(5, TimeUnit.SECONDS)) {
				appStateScheduler.shutdownNow();
			}
		} catch (InterruptedException e) {
			appStateScheduler.shutdownNow();
			Thread.currentThread().interrupt();
		}
		logger.info("App state scheduler stopped.");
	}

	private String getProcessName(Component starter) {
		return starter.getProcess() != null ? starter.getProcess().getName() : "<<no process>>";
	}

	private ComponentState getDesiredState(String starterName, String processName, Map<String, StarterEntry> starterMap,
			ComponentState defaultState) {
		if (starterMap != null && !starterMap.isEmpty()) {
			StarterEntry se = starterMap.get(starterName);
			if (se == null) {
				se = starterMap.get(processName);
			}
			if (se != null) {
				return se.getDesiredState();
			}
		}
		return defaultState;
	}

	private void shutdownAppReadyScheduler() {
		if (appReadyScheduler != null && !appReadyScheduler.isShutdown()) {
			logger.info("Shutting down app ready scheduler...");
			appReadyScheduler.shutdown();
			try {
				if (!appReadyScheduler.awaitTermination(5, TimeUnit.SECONDS)) {
					appReadyScheduler.shutdownNow();
				}
			} catch (InterruptedException e) {
				appReadyScheduler.shutdownNow();
				Thread.currentThread().interrupt();
			}
		}
	}
}
