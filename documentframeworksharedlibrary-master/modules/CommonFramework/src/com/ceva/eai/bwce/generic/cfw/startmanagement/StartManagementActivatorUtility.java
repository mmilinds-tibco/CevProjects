package com.ceva.eai.bwce.generic.cfw.startmanagement;

import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.tibco.bw.sharedresource.runtime.Activator;

public class StartManagementActivatorUtility {
	private static final Logger logger = LoggerFactory.getLogger(StartManagementActivatorUtility.class);

	/**
	 * Retrieves the StartManager service and invokes a method on it.
	 * 
	 * @param context The BundleContext of the bundle performing the lookup.
	 */
	public static void enableStartManagerService() {
		BundleContext context = Activator.getBundleContext();
		// 1. Get the ServiceReference for the service interface
		ServiceReference<StartManager> reference = context.getServiceReference(StartManager.class);

		if (reference != null) {
			// 2. Get the actual service object using the reference
			StartManager service = null;
			try {
				service = context.getService(reference);

				if (service != null && (service instanceof StartManagerImpl)) {
					StartManagerImpl manager = (StartManagerImpl) service;
					manager.transitionTo(StartManagerImpl.AppState.READY);
					logger.debug("StartManager Service retrieved successfully. Invoking method.");
				} else {
					logger.debug("StartManager Service object is null.");
				}
			} finally {
				if (service != null) {
					context.ungetService(reference);
					logger.debug("StartManager Service released.");
				}
			}
		} else {
			logger.debug("Service reference for StartManager not found.");
		}
	}
	
	/**
	 * Retrieves the AppInfo service and invokes a method on it.
	 * 
	 * @param context The BundleContext of the bundle performing the lookup.
	 */
	public static void enableAppInfoService() {
		BundleContext context = Activator.getBundleContext();
		// 1. Get the ServiceReference for the service interface
		ServiceReference<AppInfoFetcher> reference = context.getServiceReference(AppInfoFetcher.class);

		if (reference != null) {
			// 2. Get the actual service object using the reference
			AppInfoFetcher service = null;
			try {
				service = context.getService(reference);
				if (service != null && (service instanceof AppInfoFetcherImpl)) {
					AppInfoFetcherImpl appInfoFetcher = (AppInfoFetcherImpl) service;
					appInfoFetcher.transitionTo(AppInfoFetcherImpl.AppState.READY);
					logger.debug("AppInfoFetcher Service retrieved successfully. Invoking method.");
				} else {
					logger.debug("AppInfoFetcher Service object is null.");
				}
			} finally {
				if (service != null) {
					context.ungetService(reference);
					logger.debug("AppInfoFetcher Service released.");
				}
			}
		} else {
			logger.debug("Service reference for AppInfoFetcher not found.");
		}
	}	
	
	public static void enableAllStarterServices() {
		StartManagementActivatorUtility.enableAppInfoService();
		StartManagementActivatorUtility.enableStartManagerService();
	}
}