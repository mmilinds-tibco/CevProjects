package com.ceva.eai.bwce.generic.cfw.context;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.tibco.bw.runtime.ActivityContext;
import com.tibco.bw.runtime.ModulePropertyNotFoundException;
import com.tibco.bw.runtime.ModulePropertyNotRegisteredException;
import com.tibco.bw.runtime.ProcessPropertyNotFoundException;
import com.tibco.bw.runtime.ProcessPropertyNotRegisteredException;

public class ActivityContextUtils {
	private static Logger logger = LoggerFactory.getLogger(ActivityContextUtils.class);
	protected static final String TIBCO_GV_MODULE_NAME = "//CommonFramework//";

	public static String retrieveEnvString(final ActivityContext<?> ac, final String name) {
		String result = null;
		try {
			result = ac.getProcessProperty(name);
		} catch (ProcessPropertyNotRegisteredException | ProcessPropertyNotFoundException e) {
			logger.debug("Error on retrieving process property " + e, e);
		}
		if (result == null) {
			try {
				ac.registerModuleProperty(TIBCO_GV_MODULE_NAME + name);
				result = ac.getModuleProperty(TIBCO_GV_MODULE_NAME + name);
			} catch (ModulePropertyNotRegisteredException e) {
				logger.debug("Error on retrieving module property " + e, e);
			} catch (ModulePropertyNotFoundException e) {
				logger.error("Error on retrieving module property " + e, e);
				throw new RuntimeException(String.format("Env property: %s cannot be found.", name));
			}
		}
		return result;
	}

	public static long retrieveEnvLong(final ActivityContext<?> ac, final String name) {
		long result = Long.parseLong(retrieveEnvString(ac, name));
		return result;
	}

	public static int retrieveEnvInt(final ActivityContext<?> ac, final String name) {
		int result = Integer.parseInt(retrieveEnvString(ac, name));
		return result;
	}
}
