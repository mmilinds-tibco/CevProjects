package com.ceva.eai.bwce.generic.cfw.startmanagement;

import java.util.Dictionary;
import java.util.Hashtable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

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

import com.tibco.bw.thor.management.model.node.ApplicationRuntimeState;
import com.tibco.bw.thor.runtime.api.BWApplication;

public class AppInfoFetcherImpl implements AppInfoFetcher, EventHandler {
	private static final Logger logger = LoggerFactory.getLogger(AppInfoFetcherImpl.class);

	private BundleContext bundleContext;
	private ServiceTracker<BWApplication, BWApplication> bwAppTracker;
	private final ScheduledExecutorService appReadyScheduler = Executors.newSingleThreadScheduledExecutor();
	private volatile BWApplication bwApplication;
	private final AtomicBoolean dependenciesMet = new AtomicBoolean(false);
	private volatile AppState currentState = AppState.INITIALIZING;
	private ServiceRegistration<?> appStateChangeServiceReg;
	public static final String BW_EVENT_TYPE_PROPERTY = "event.type";
	public static final String BW_EVENT_TYPE_PROPERTY_VALUE = "bw";	

	public enum AppState {
		INITIALIZING, 
		READY
	}

	/**
	 * Retrieves the current state in a thread-safe manner.
	 * @return The current State enum value.
	 */
	public AppState getCurrentState() {
		return currentState;
	}

	/**
	 * Changes the state in a thread-safe manner.
	 * This is safe because writing to a volatile variable is atomic.
	 * @param newState The new State to switch to.
	 */
	public void transitionTo(AppState newState) {
		if (newState!=null && currentState!=null && !currentState.equals(newState)) {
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
		logger.info("Activating combined service tracker.");
		// Initialize and open trackers for both essential services
		bwAppTracker = createBWApplicationTracker();
		bwAppTracker.open();
		registerAppStateChangeEvent();
	}

	void deactivate(ComponentContext context) {
		// Close all trackers
		if (bwAppTracker != null) {
			bwAppTracker.close();
		}
		shutdownAppReadyScheduler();		
		logger.info("Deactivated combined service tracker.");
	}

	synchronized void registerAppStateChangeEvent() {
		Dictionary<String, Object> processProp = new Hashtable<>();
		String[] processStatsServiceNames = new String[] { 
				EventHandler.class.getName(),
				AppInfoFetcherImpl.class.getName() 
		};
		String[] processEventTopics = new String[] { 
				"com/tibco/bw/runtime/AppStateChangedEvent" 
		};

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

	public void handleEvent(Event event) {		
		Object state = event.getProperty("state");
		if (state!=null && (state instanceof ApplicationRuntimeState)) {
			ApplicationRuntimeState appState = (ApplicationRuntimeState)state;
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
				dependenciesMet.set(false);
				logger.warn("BWApplication service unregistered. Stopping main logic.");
			}

			@Override
			public void modifiedService(ServiceReference<BWApplication> reference, BWApplication service) {
				logger.warn("BWApplication service updated.");

			}
		});
	}

	private synchronized void checkDependencies() {
		if (bwApplication != null && dependenciesMet.compareAndSet(false, true)) {
			logger.info("All essential services are available. Executing main logic.");
			executeMainLogic();
		}
	}

	public void executeMainLogic() {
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

	private void runMainLogic() {
		try {
			bwApplication.getComponents().forEach(component -> {
				logger.info("--Component: {} (State: {})", component.getName(),
						component.getComponentStatus().getStarterState().name());

				if (component.getTags() != null) {
					component.getTags().forEach(tag -> logger.info(" +--Tag: {}", tag));
				}

				if (component.getProcess() != null) {
					logger.info(" +--Process:{}:{}/{} (State: {})", component.getProcess().getModuleName(),
							component.getProcess().getModuleVersion(), component.getProcess().getName(),
							component.getProcess().getState());

					if (component.getProcess().getTags() != null) {
						component.getProcess().getTags().forEach(tag -> logger.info("   +--Tag: {}", tag));
					}
				}
			});
		} catch (Exception e) {
			logger.error("Error during main logic execution.", e);
		}
	}
}