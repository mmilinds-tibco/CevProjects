package com.ceva.eai.bwce.generic.cfw.xpathfnc.utils;

import java.lang.reflect.Method;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GlobalInstanceUtility {
	private static Logger LOGGER = LoggerFactory.getLogger(GlobalInstanceUtility.class.getName());

	static public Object retrieveJavaGlobalInstanceObject(String javaGlobalSharedResourceName, String applicationName, String applicationVersion) throws Exception {
		LOGGER.debug("Retrieving JavaGlobalInstanceObject for resourceName:{}, applicationName:{} and applicationVersion:{}", javaGlobalSharedResourceName, applicationName, applicationVersion);
		Object javaGlobalInstance = null;

		String lowerStr = javaGlobalSharedResourceName;
		boolean removeExtension = javaGlobalSharedResourceName.equals(null) ? false
				: (lowerStr.trim().toLowerCase().endsWith(".javaglobalinstanceresource")) ? true : false;
		javaGlobalSharedResourceName = removeExtension
				? javaGlobalSharedResourceName.substring(0, javaGlobalSharedResourceName.lastIndexOf("."))
				: javaGlobalSharedResourceName;

		if (javaGlobalSharedResourceName != null && !javaGlobalSharedResourceName.trim().isEmpty()) {
			try {
				// Load the class dynamically
				Class<?> activatorClass = Class.forName("com.tibco.bw.sharedresource.runtime.Activator");
				Class<?> bundleContextClass = Class.forName("org.osgi.framework.BundleContext");
				//Class<?> bundleContextClass = Class.forName("org.eclipse.osgi.internal.framework.BundleContextImpl");
				Class<?> serviceTrackerClass = Class.forName("org.osgi.util.tracker.ServiceTracker");
				Class<?> serviceReferenceClass = Class.forName("org.osgi.framework.ServiceReference");
				Class<?> serviceTrackerCustomizeClass = Class.forName("org.osgi.util.tracker.ServiceTrackerCustomizer");
				Class<?> filterClass = Class.forName("org.osgi.framework.Filter");

				// Get the getBundleContext method from Activator class
				Method getBundleContextMethod = activatorClass.getMethod("getBundleContext");
				// Invoke the getBundleContext method
				Object bundleContext = getBundleContextMethod.invoke(null);
				if (bundleContext==null) {
					LOGGER.error("Could not Retrieve BundleContext for JavaGlobalInstanceObject for resourceName:{}, applicationName:{} and applicationVersion:{}", javaGlobalSharedResourceName, applicationName, applicationVersion);
					throw new RuntimeException("Could not retrieve bundlecontext");
				}
				LOGGER.debug("Retrieved BundleContext for JavaGlobalInstanceObject for resourceName:{}, applicationName:{} and applicationVersion:{}. Instance classname:{}", javaGlobalSharedResourceName, applicationName, applicationVersion, bundleContext.getClass().getName());				
				// Create filter string

				String secondSharedResourceFilter = String.format("(&(%s=%s)(%s=%s)(%s=%s))",
						new Object[] { "objectClass",
								"com.tibco.bw.sharedresource.java.runtime.JavaGlobalInstanceResource",
								".deployment.name", applicationName, ".deployment.version", applicationVersion });

				// Get createFilter method from BundleContext class
				Method createFilterMethod = bundleContextClass.getMethod("createFilter", String.class);
				// Invoke createFilter method to create a filter
				Object filter = createFilterMethod.invoke(bundleContext, secondSharedResourceFilter);

				// Create ServiceTracker instance
				Object javaSharedResourceTracker = serviceTrackerClass
						.getConstructor(bundleContextClass, filterClass, serviceTrackerCustomizeClass)
						.newInstance(bundleContext, filter, null);

				// Open the ServiceTracker
				Method openMethod = serviceTrackerClass.getMethod("open");
				Method closeMethod = serviceTrackerClass.getMethod("close");
				openMethod.invoke(javaSharedResourceTracker);
				try {

					// Get the getServiceReferences method from ServiceTracker class
					Method getServiceReferencesMethod = serviceTrackerClass.getMethod("getServiceReferences");
					// Invoke getServiceReferences method to get service references
					Object serviceReferences = getServiceReferencesMethod.invoke(javaSharedResourceTracker);

					// Iterate through service references using reflection
					if (serviceReferences instanceof Object[]) {
						Object[] serviceRefs = (Object[]) serviceReferences;
						for (Object serviceRef : serviceRefs) {
							Method getPropertyMethod = serviceReferenceClass.getMethod("getProperty", String.class);
							String jgiSRname = (String) getPropertyMethod.invoke(serviceRef, ".name");

							if (jgiSRname.equals(javaGlobalSharedResourceName)) {
								// Get getService method from ServiceTracker class
								Method getServiceMethod = serviceTrackerClass.getMethod("getService",
										serviceReferenceClass);
								// Invoke getService method to get the service
								Object service = getServiceMethod.invoke(javaSharedResourceTracker, serviceRef);

								// Get getDeclaredClassObject method from JavaGlobalInstanceResource class
								Method getDeclaredClassObjectMethod = service.getClass()
										.getMethod("getDeclaredClassObject");
								// Invoke getDeclaredClassObject method to get the Java Global Instance object
								javaGlobalInstance = getDeclaredClassObjectMethod.invoke(service);
								if (LOGGER.isDebugEnabled()) {
									LOGGER.debug("Retrieved JavaGlobalInstanceObject for resourceName:{}, applicationName:{} and applicationVersion:{}, instanceClass:{}", javaGlobalSharedResourceName, applicationName, applicationVersion, javaGlobalInstance.getClass().getName());
								}
								break; // Found the desired service, exit the loop
							}
						}
					}
				} finally {
					closeMethod.invoke(javaSharedResourceTracker);
				}
			} catch (RuntimeException e) {
				LOGGER.error("RuntimeException retrieving JavaGlobalInstanceObject for resourceName:{}, applicationName:{} and applicationVersion:{}, Error:{}", javaGlobalSharedResourceName, applicationName, applicationVersion, e.getMessage(), e);
				throw new Exception("Runtime issue", e);
			} catch (ClassNotFoundException e) {
				LOGGER.error("ClassNotFoundException retrieving JavaGlobalInstanceObject for resourceName:{}, applicationName:{} and applicationVersion:{}, Error:{}", javaGlobalSharedResourceName, applicationName, applicationVersion, e.getMessage(), e);
				throw new Exception("Class not found", e);
			} catch (NoSuchMethodException e) {
				LOGGER.error("NoSuchMethodException retrieving JavaGlobalInstanceObject for resourceName:{}, applicationName:{} and applicationVersion:{}, Error:{}", javaGlobalSharedResourceName, applicationName, applicationVersion, e.getMessage(), e);
				throw new Exception("Method not found", e);
			}
		}
		return javaGlobalInstance;
	}
}
