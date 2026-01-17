package com.ceva.eai.bwce.generic.cfw.xpathfnc.utils;

import com.tibco.bw.sharedresource.java.runtime.JavaGlobalInstanceResource;
import com.tibco.bw.sharedresource.runtime.Activator;

import org.osgi.framework.Constants;
import org.osgi.framework.ServiceReference;
import org.osgi.util.tracker.ServiceTracker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GlobalInstanceUtilityOsgi {
	private static Logger LOGGER = LoggerFactory.getLogger(GlobalInstanceUtilityOsgi.class.getName());

	static public Object retrieveJavaGlobalInstanceObject(String javaGlobalSharedResourceName, String applicationName, String applicationVersion) throws Exception {
		JavaGlobalInstanceResource jgiReference;
		Object javaGlobalInstance = null;
		LOGGER.debug("Retrieving JavaGlobalInstanceObject for resourceName:{}, applicationName:{} and applicationVersion:{}", javaGlobalSharedResourceName, applicationName, applicationVersion);

		String secondSharedResourceFilter = String.format("(&(%s=%s)(%s=%s)(%s=%s))", 
				new Object[] { Constants.OBJECTCLASS, JavaGlobalInstanceResource.class.getCanonicalName(), 
						".deployment.name", applicationName, 
						".deployment.version", applicationVersion });

		String lowerStr = javaGlobalSharedResourceName;
		boolean removeExtension = javaGlobalSharedResourceName.equals(null) ? false : (lowerStr.trim().toLowerCase().endsWith(".javaglobalinstanceresource")) ? true : false;
		javaGlobalSharedResourceName = removeExtension ? javaGlobalSharedResourceName.substring(0, javaGlobalSharedResourceName.lastIndexOf(".")) : javaGlobalSharedResourceName;

		if (javaGlobalSharedResourceName != null && !javaGlobalSharedResourceName.trim().isEmpty()) {
			try {
				ServiceTracker<JavaGlobalInstanceResource, JavaGlobalInstanceResource> javaSharedResourceTracker = new ServiceTracker<JavaGlobalInstanceResource, JavaGlobalInstanceResource>(Activator.getBundleContext(), Activator.getBundleContext().createFilter(secondSharedResourceFilter), null);
				javaSharedResourceTracker.open();
				try {

					for (ServiceReference<JavaGlobalInstanceResource> serviceRef : javaSharedResourceTracker.getServiceReferences()) {
						// Users must indicate the full path of the SR including package name, example:
						// abc.xyz.MySR, as opposed to just provide the name of the SR without full path
						String jgiSRname = (String) serviceRef.getProperty(".name");

						if (jgiSRname.equals(javaGlobalSharedResourceName)) {
							jgiReference = javaSharedResourceTracker.getService(serviceRef);
							try {
								javaGlobalInstance = jgiReference.getDeclaredClassObject();
								if (LOGGER.isDebugEnabled()) {
								   LOGGER.debug("Retrieved JavaGlobalInstanceObject for resourceName:{}, applicationName:{} and applicationVersion:{}, InstanceClass:{}", javaGlobalSharedResourceName, applicationName, applicationVersion, javaGlobalInstance.getClass().getName());
								}
								
								break;
							} catch (Exception e) {
									LOGGER.error("Exception while Retrieving JavaGlobalInstanceObject for resourceName:{}, applicationName:{} and applicationVersion:{}, Error:{}", javaGlobalSharedResourceName, applicationName, applicationVersion, e.getMessage() ,e);
							}
						}
					}
				} finally {
					javaSharedResourceTracker.close();
				}
			} catch (Exception ise) {
				LOGGER.error("Exception while Retrieving JavaGlobalInstanceObject for resourceName:{}, applicationName:{} and applicationVersion:{}, Error:{}", javaGlobalSharedResourceName, applicationName, applicationVersion, ise.getMessage() ,ise);
			}
		}
		return javaGlobalInstance;
	}

}
