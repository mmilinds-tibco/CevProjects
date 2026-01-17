package com.ceva.eai.bwce.generic.cfw.scheduler;

import com.ceva.eai.bwce.generic.cfw.resources.Resource;

public interface PollSchedulerReloadListener {

	public void onReload(final String configurationAlias, final Resource resource);

}
