package com.ceva.eai.bwce.generic.cfw.context;

import com.tibco.bw.sharedresource.java.runtime.JavaGlobalInstanceResource;
import com.tibco.bw.sharedresource.runtime.Activator;

import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.osgi.framework.Constants;
import org.osgi.framework.ServiceReference;
import org.osgi.util.tracker.ServiceTracker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GlobalInstanceLocatorUtility {
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	static final String NAME = "[" + GlobalInstanceLocatorUtility.class.getSimpleName() + "]";

	public Object getJavaGlobalInstanceObject(final String javaGlobalSharedResourceName, final String applicationName, final String applicationVersion) throws Exception {
		Object javaGlobalInstance = null;

		String secondSharedResourceFilter = String.format("(&(%s=%s)(%s=%s)(%s=%s))",
				new Object[] { Constants.OBJECTCLASS, JavaGlobalInstanceResource.class.getCanonicalName(), 
						".deployment.name", applicationName, 
						".deployment.version", applicationVersion });
		logger.debug("Trying to locate globalinstance {}:{}", javaGlobalSharedResourceName, secondSharedResourceFilter);

		boolean removeExtension = javaGlobalSharedResourceName.equals(null) ? false : (javaGlobalSharedResourceName.trim().toLowerCase().endsWith(".javaglobalinstanceresource")) ? true : false;
		String _javaGlobalSharedResourceName = removeExtension ? javaGlobalSharedResourceName.substring(0, javaGlobalSharedResourceName.lastIndexOf(".")) : javaGlobalSharedResourceName;

		if (_javaGlobalSharedResourceName != null && !_javaGlobalSharedResourceName.trim().isEmpty()) {
			try {
				JavaGlobalInstanceResource jgiReference;
				ServiceTracker<JavaGlobalInstanceResource, JavaGlobalInstanceResource> javaSharedResourceTracker = new ServiceTracker<JavaGlobalInstanceResource, JavaGlobalInstanceResource>(Activator.getBundleContext(), Activator.getBundleContext().createFilter(secondSharedResourceFilter), null);
				javaSharedResourceTracker.open();
				try {
					if (javaSharedResourceTracker != null && javaSharedResourceTracker.getServiceReferences() != null) {
						for (ServiceReference<JavaGlobalInstanceResource> serviceRef : javaSharedResourceTracker.getServiceReferences()) {
							// Users must indicate the full path of the SR including package name, example:
							// abc.xyz.MySR, as opposed to just provide the name of the SR without full path
							String jgiSRname = (String) serviceRef.getProperty(".name");

							if (jgiSRname!=null && jgiSRname.equals(_javaGlobalSharedResourceName)) {
								jgiReference = javaSharedResourceTracker.getService(serviceRef);
								try {
									javaGlobalInstance = jgiReference.getDeclaredClassObject();
									logger.debug("Found globalinstance {} for class {}", jgiSRname, javaGlobalInstance.getClass().getName());
									break;
								} catch (Exception e) {
									throw e;
								}
							}
						}
					}
				} finally {
					javaSharedResourceTracker.close();
				}
			} catch (Exception ise) {
				throw ise;
			}
		}

		return javaGlobalInstance;
	}

	public DataSource getDataSourceSharedResource(final String sharedResourceName, final String applicationName, final String applicationVersion) throws Exception {
		DataSource datasourceReference = null;

		String secondSharedResourceFilter = String.format("(&(%s=%s)(%s=%s)(%s=%s))",
				new Object[] { Constants.OBJECTCLASS, DataSource.class.getCanonicalName(), 
						".deployment.name", applicationName, 
						".deployment.version", applicationVersion });
		logger.debug("Trying to locate Datasource {}:{}", sharedResourceName, secondSharedResourceFilter);

		boolean removeExtension = sharedResourceName.equals(null) ? false : (sharedResourceName.trim().toLowerCase().endsWith(".jdbcresource")) ? true : false;
		String _sharedResourceName = removeExtension ? sharedResourceName.substring(0, sharedResourceName.lastIndexOf(".")) : sharedResourceName;

		if (_sharedResourceName != null && !_sharedResourceName.trim().isEmpty()) {
			try {
				ServiceTracker<DataSource, DataSource> dbSourceTracker = new ServiceTracker<DataSource, DataSource>(Activator.getBundleContext(), Activator.getBundleContext().createFilter(secondSharedResourceFilter), null);
				dbSourceTracker.open();
				try {
					if (dbSourceTracker != null && dbSourceTracker.getServiceReferences() != null) {
						for (ServiceReference<DataSource> serviceRef : dbSourceTracker.getServiceReferences()) {
							String dbSRname = (String) serviceRef.getProperty(".name");
							if (dbSRname!=null && dbSRname.equals(_sharedResourceName)) {
								datasourceReference = (DataSource)dbSourceTracker.getService(serviceRef);
								//String dsOptionalURL = ConnectionUtils.getJDBCUrlForBWDataSource(datasourceReference);
								break;
							}
						}
					}
				} finally {
					dbSourceTracker.close();
				}
			} catch (Exception ise) {
				throw ise;
			}
		}

		return datasourceReference;
	}

	public <T> List<T> listJavaGlobalInstanceReferencesByClass(Class<T> clazz) throws Exception {
		List<T> result = new ArrayList<>();
		JavaGlobalInstanceResource jgiReference;
		Object javaGlobalInstance = null;

		String secondSharedResourceFilter = String.format("(&(%s=%s))", new Object[] { Constants.OBJECTCLASS, JavaGlobalInstanceResource.class.getCanonicalName() });

		try {
			ServiceTracker<JavaGlobalInstanceResource, JavaGlobalInstanceResource> javaSharedResourceTracker = new ServiceTracker<JavaGlobalInstanceResource, JavaGlobalInstanceResource>(Activator.getBundleContext(), Activator.getBundleContext().createFilter(secondSharedResourceFilter), null);
			javaSharedResourceTracker.open();
			try {

				for (ServiceReference<JavaGlobalInstanceResource> serviceRef : javaSharedResourceTracker.getServiceReferences()) {
					// Users must indicate the full path of the SR including package name, example:
					// abc.xyz.MySR, as opposed to just provide the name of the SR without full path
					String jgiSRname = (String) serviceRef.getProperty(".name");
					String jgiSRDepName = (String) serviceRef.getProperty(".deployment.name");
					String jgiSRDepVersion = (String) serviceRef.getProperty(".deployment.version");
					jgiReference = javaSharedResourceTracker.getService(serviceRef);
					if (jgiReference!=null) {
						try {
							javaGlobalInstance = jgiReference.getDeclaredClassObject();
							if (clazz.isInstance(javaGlobalInstance)) {
								result.add(clazz.cast(javaGlobalInstance));
								logger.debug("Adding globalinstance  {}:{}:{}, class:{}", jgiSRname, jgiSRDepName, jgiSRDepVersion, javaGlobalInstance.getClass().getName());
							}
						} catch (Exception e) {
							throw e;
						}
					}
				}
			} finally {
				javaSharedResourceTracker.close();
			}
		} catch (Exception ise) {
			throw ise;
		}

		return result;
	}

	public void listAllJavaGlobalInstanceReferences() throws Exception {
		JavaGlobalInstanceResource jgiReference;
		Object javaGlobalInstance = null;

		String secondSharedResourceFilter = String.format("(&(%s=%s))", new Object[] { Constants.OBJECTCLASS, JavaGlobalInstanceResource.class.getCanonicalName() });

		try {
			ServiceTracker<JavaGlobalInstanceResource, JavaGlobalInstanceResource> javaSharedResourceTracker = new ServiceTracker<JavaGlobalInstanceResource, JavaGlobalInstanceResource>(Activator.getBundleContext(), Activator.getBundleContext().createFilter(secondSharedResourceFilter), null);
			javaSharedResourceTracker.open();
			try {

				for (ServiceReference<JavaGlobalInstanceResource> serviceRef : javaSharedResourceTracker.getServiceReferences()) {
					// Users must indicate the full path of the SR including package name, example:
					// abc.xyz.MySR, as opposed to just provide the name of the SR without full path
					String jgiSRname = (String) serviceRef.getProperty(".name");
					String jgiSRDepName = (String) serviceRef.getProperty(".deployment.name");
					String jgiSRDepVersion = (String) serviceRef.getProperty(".deployment.version");
					jgiReference = javaSharedResourceTracker.getService(serviceRef);
					if (jgiReference!=null) {
						try {
							javaGlobalInstance = jgiReference.getDeclaredClassObject();
							logger.debug("Adding globalinstance  {}:{}:{}, class:{}", jgiSRname, jgiSRDepName, jgiSRDepVersion, javaGlobalInstance.getClass().getName());
							// String[] propKeys = serviceRef.getPropertyKeys();
							// for (String propKey : propKeys) {
							// System.out.println(propKey+":" + serviceRef.getProperty(propKey));
							// }
						} catch (Exception e) {
							throw e;
						}
					}
				}
			} finally {
				javaSharedResourceTracker.close();
			}
		} catch (Exception ise) {
			throw ise;
		}

	}
}
