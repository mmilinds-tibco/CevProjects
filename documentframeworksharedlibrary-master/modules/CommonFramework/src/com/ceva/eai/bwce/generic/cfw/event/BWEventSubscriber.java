package com.ceva.eai.bwce.generic.cfw.event;

import java.lang.reflect.Method;

import org.osgi.service.event.Event;
import org.osgi.service.event.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.context.GlobalInstanceLocatorUtility;
import com.tibco.bw.runtime.AuditEvent;
import com.tibco.bw.runtime.event.ProcessAuditEvent;
import com.tibco.bw.runtime.event.State;

// referenced in component.xml
public class BWEventSubscriber implements EventHandler {
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	static final String NAME = "[" + BWEventSubscriber.class.getSimpleName() + "]";
	static final String DOC_MANAGER_GLOBAL_INSTANCE = "CommonCore.GlobalInstance.DocumentManagedFactoryGlobalInstance";
	static final String RULES_MANAGER_GLOBAL_INSTANCE = "CommonCore.GlobalInstance.BusinessRuleManagerGlobalInstance";
	static final String LOCK_MANAGER_GLOBAL_INSTANCE = "CommonCore.GlobalInstance.DistributedLockManagerGlobalInstance";
	static private Object docManager;
	static private Object rulesManager;
	static private Object lockManager;
	static private GlobalInstanceLocatorUtility globalInstanceUtil = new GlobalInstanceLocatorUtility();
	
	private Object getDocManager(String applicationName, String applicationVersion) throws Exception {
		if (docManager == null) {
			synchronized (this) {
				docManager = globalInstanceUtil.getJavaGlobalInstanceObject(DOC_MANAGER_GLOBAL_INSTANCE, applicationName, applicationVersion);
			}
		}
		return docManager;
	}

	private Object getRuleManager(String applicationName, String applicationVersion) throws Exception {
		if (rulesManager == null) {
			synchronized (this) {
				rulesManager = globalInstanceUtil.getJavaGlobalInstanceObject(RULES_MANAGER_GLOBAL_INSTANCE, applicationName, applicationVersion);
			}
		}
		return rulesManager;
	}

	private Object getLockManager(String applicationName, String applicationVersion) throws Exception {
		if (lockManager == null) {
			synchronized (this) {
				lockManager = globalInstanceUtil.getJavaGlobalInstanceObject(LOCK_MANAGER_GLOBAL_INSTANCE, applicationName, applicationVersion);
			}
		}
		return lockManager;
	}
	
	private void handleProcessAuditEvent(ProcessAuditEvent processEvent) {
		// ProcessInstance data
		State state = processEvent.getProcessInstanceState();
		if (state.equals(State.COMPLETED) || state.equals(State.FAULTED) || state.equals(State.CANCELLED)) {
			if (processEvent.getParentProcessInstanceId() != null && !processEvent.getParentProcessInstanceId().isEmpty()) {
				return;
			}
			StringBuilder sb = new StringBuilder();
			sb.append("Job Cleanup Event {").append("ProcessState:").append(processEvent.getProcessInstanceState()).append(",")
			.append("ApplicationName:").append(processEvent.getApplicationName()).append(",")
			.append("ApplicationVersion:").append(processEvent.getApplicationVersion()).append(",")
			.append("ModuleName:").append(processEvent.getModuleName()).append(",")
			.append("ModuleVersion:").append(processEvent.getModuleVersion()).append(",")
			.append("JobId:").append(processEvent.getJobId()).append(",")
			.append("CustomJobId:").append(processEvent.getCustomJobId()).append(",")
			.append("ParentProcessInstanceId:").append(processEvent.getParentProcessInstanceId()).append(",")
			.append("ParentProcess Name:").append(processEvent.getParentProcessName()).append(",")
			.append("ProcessInstanceId:").append(processEvent.getProcessInstanceId()).append(",")
			.append("ProcessName:").append(processEvent.getProcessName()).append(",")
			.append("ComponentName:").append(processEvent.getComponentName()).append(",")
			.append("ComponentProcess Name:").append(processEvent.getComponentProcessName()).append("}");
			logger.debug("{} **** Process ended event:{}", NAME, sb.toString());
			try {
				Object _docManager = getDocManager(processEvent.getApplicationName(), processEvent.getApplicationVersion());
				if (_docManager != null) {
					logger.debug("{} Found document manager {}. Job with ID {} will be cleaned ", NAME, _docManager.getClass().toString(), processEvent.getJobId());
					Class<?> docManagerClass = _docManager.getClass();
					Method removeDocumentsInJobMethod = docManagerClass.getMethod("removeDocumentsInJob", String.class);
					removeDocumentsInJobMethod.invoke(_docManager, processEvent.getJobId());
					Method removeDocumentBuildersInJobMethod = docManagerClass.getMethod("removeDocumentBuildersInJob", String.class);
					removeDocumentBuildersInJobMethod.invoke(_docManager, processEvent.getJobId());

				} else {
					logger.warn("{} Document manager could not be found. Job with ID {} will not be cleaned", NAME, processEvent.getJobId());
				}
			} catch (Exception e) {
				logger.warn("{} Error in Job Documents cleanup event for job with ID {}", NAME, processEvent.getJobId());
			}
			try {
				Object _rulesManager = getRuleManager(processEvent.getApplicationName(), processEvent.getApplicationVersion());
				if (_rulesManager != null) {
					logger.debug("{} Found rules manager {}. Job with ID {} will be cleaned ", NAME, _rulesManager.getClass().toString(), processEvent.getJobId());
					Class<?> rulesManagerClass = _rulesManager.getClass();
					Method clearProcessMethod = rulesManagerClass.getMethod("clearProcess", String.class);
					clearProcessMethod.invoke(_rulesManager, processEvent.getJobId());
				} else {
					logger.warn("{} Rules manager could not be found. Job with ID {} will not be cleaned", NAME, processEvent.getJobId());
				}
			} catch (Exception e) {
				logger.warn("{} Error in Job Rules cleanup event for job with ID {}", NAME, processEvent.getJobId());
			}

			try {
				Object _lockManager = getLockManager(processEvent.getApplicationName(), processEvent.getApplicationVersion());
				if (_lockManager != null) {
					logger.debug("{} Found lock manager {}. Job with ID {} will be cleaned ", NAME, _lockManager.getClass().toString(), processEvent.getJobId());
					Class<?> lockManagerClass = _lockManager.getClass();
					Method clearProcessMethod = lockManagerClass.getMethod("clearProcess", String.class);
					clearProcessMethod.invoke(_lockManager, processEvent.getJobId());
				} else {
					logger.warn("{} Lock manager could not be found. Job with ID {} will not be cleaned", NAME, processEvent.getJobId());
				}
			} catch (Exception e) {
				logger.warn("{} Error in Job Lock cleanup event for job with ID {}", NAME, processEvent.getJobId());
			}
			
		}

	}

	@Override
	public void handleEvent(Event event) {
		AuditEvent auditEvent = (AuditEvent) event.getProperty("eventData");
		if (auditEvent instanceof ProcessAuditEvent) {
			handleProcessAuditEvent((ProcessAuditEvent) auditEvent);
		}
	}

}