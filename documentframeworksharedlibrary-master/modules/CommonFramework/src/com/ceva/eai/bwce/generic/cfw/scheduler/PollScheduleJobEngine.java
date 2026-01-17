package com.ceva.eai.bwce.generic.cfw.scheduler;

import java.util.concurrent.ConcurrentMap;
import java.net.URL;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.scheduler.cron.CronThreadPoolExecutor;

public class PollScheduleJobEngine {

	static private final String NAME = "[" + PollScheduleJobEngine.class.getSimpleName() + "]";
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	private URL configurationReference;
	private String configurationAlias;
	private ConcurrentMap<String, PollScheduleJob> jobs = new ConcurrentHashMap<>();
	private ScheduledExecutorService executor;
	private PollSchedulerStarter starter;
	private static final int STOP_ATTEMPTS = 10;
	private static final int WAIT_DELAY_SEC = 2;
	private static final int TERMINATE_DELAY_SEC = 10;

	public PollScheduleJobEngine(PollSchedulerStarter starter) {
		this.starter = starter;
	}

	public PollSchedulerStarter getStarter() {
		return starter;
	}

	protected void setConfigurationAlias(String configurationAlias) {
		this.configurationAlias = configurationAlias;
	}

	protected void setConfigurationReference(URL configurationReference) {
		this.configurationReference = configurationReference;
	}

	public URL getConfigurationReference() {
		return configurationReference;
	}

	public String getConfigurationAlias() {
		return configurationAlias;
	}

	public ScheduledExecutorService getExecutor() {
		return executor;
	}

	public boolean isStarted() {
		boolean started = false;
		if (executor != null) {
			started = executor.isShutdown();
		}
		return started;
	}

	public void onStart() {
		logger.debug(NAME + " Starting");
		if (executor != null) {
			if (!executor.isTerminated()) {
				onStop();
			}
		}
		executor = new CronThreadPoolExecutor(this.jobs.size());
		// Executors.newScheduledThreadPool(this.jobs.size());
		for (PollScheduleJob job : jobs.values()) {
			job.setStopped(false);
			job.start();
		}
		logger.debug(NAME + " Started");

	}

	public void onStop() {
		if (executor != null && !executor.isTerminated()) {
			logger.debug(NAME + " Stopping");
			for (PollScheduleJob job : jobs.values()) {
				try {
					job.stop();
				} catch (Exception e) {
					logger.warn("Warning while stopping schedule:" + e);
				}
			}
			executor.shutdown();
			try {
				if (!executor.isTerminated()) {
					logger.debug(NAME + " Waiting for stop");
					int attempt = 0;
					while (++attempt < STOP_ATTEMPTS && !executor.awaitTermination(WAIT_DELAY_SEC, TimeUnit.SECONDS)) {
						logger.debug(NAME + " Waiting for stop");
					}
					executor.awaitTermination(TERMINATE_DELAY_SEC, TimeUnit.SECONDS);
					if (!executor.isTerminated()) {
						logger.debug(NAME + " Forcing stop");
						executor.shutdownNow();
						attempt = 0;
						while (++attempt < STOP_ATTEMPTS && !executor.awaitTermination(WAIT_DELAY_SEC, TimeUnit.SECONDS)) {
							logger.debug(NAME + " Waiting for stop");
						}
					}
				}
			} catch (InterruptedException ie) {
			}
		}
		executor = null;
		logger.debug(NAME + " Stopped");

	}

	public void cleanup() {
		onStop();
		for (PollScheduleJob job : jobs.values()) {
			job.cleanup();
		}
		this.jobs.clear();
		this.executor = null;
		this.starter = null;
		this.jobs = null;
		this.configurationAlias = null;
		this.configurationReference = null;
	}

	public void addScheduleJob(final PollScheduleJob job) {
		this.jobs.putIfAbsent(job.getJobID(), job);
	}

	public PollScheduleJob getScheduleJob(final String jobID) {
		if (!this.jobs.containsKey(jobID)) {
			throw new RuntimeException("Job with ID:" + jobID + " cannot be found in engine:" + getConfigurationAlias());
		}
		return this.jobs.get(jobID);
	}
}
