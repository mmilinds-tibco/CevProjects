package com.ceva.eai.bwce.generic.cfw.context;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.tibco.bw.palette.shared.java.BWActivityContext;
import com.tibco.bw.runtime.ActivityContext;

public class ContextManagerHelper {
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	private Map<String, String> props = new HashMap<>();

	@SuppressWarnings("unchecked")
	@BWActivityContext
	public void assignContext(final ActivityContext<?> context) {
		if (context==null) {
			return;
		}
		try {
			Class<?> noparams[] = {};
			Method method = context.getClass().getDeclaredMethod("getModuleProperties", noparams);
			if (method.canAccess(context)) {
				Map<String, String> _props = (Map<String, String>) method.invoke(context);
				props.putAll(_props);
			}
		} catch (Exception e) {
			logger.warn("Warning issued at assigning context: {}", e.getMessage() );
		}
	}
	
	public Map<String, String> getProps() {
		return props;
	}

}