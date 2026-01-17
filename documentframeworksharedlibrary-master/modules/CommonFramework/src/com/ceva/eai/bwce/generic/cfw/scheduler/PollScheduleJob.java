package com.ceva.eai.bwce.generic.cfw.scheduler;

import java.text.ParseException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.scheduler.cron.CronExpression;
import com.ceva.eai.bwce.generic.cfw.scheduler.cron.CronThreadPoolExecutor;

public class PollScheduleJob implements Runnable {

    static private final String NAME = "[" + PollScheduleJob.class.getSimpleName() + "]";
    private Logger logger = LoggerFactory.getLogger(getClass().getName());
    private String jobID;
    private String xmlConfig;
    private long interval;
    private CronExpression cronExpression;
    private AtomicBoolean started = new AtomicBoolean(true);
    private AtomicBoolean eventDone = new AtomicBoolean(false);
    private PollScheduleJobEngine jobEngine;

    public PollScheduleJob() {
    }

    private PollScheduleJobEngine getScheduleEngine() {
        return jobEngine;
    }

    protected PollScheduleJob(PollScheduleJobEngine jobEngine, String jobID, String schedule, String xmlConfig) {
        this.jobID = jobID;
        this.xmlConfig = xmlConfig;
        try {
            if (CronExpression.isValidExpression(schedule)) {
                this.cronExpression = new CronExpression(schedule);
                this.interval = -1;
            } else {
                this.interval = Long.parseLong(schedule);
            }
        } catch (ParseException | NumberFormatException pe) {
            throw new RuntimeException(pe);
        }
        this.jobEngine = jobEngine;
    }

    public String getJobID() {
        return jobID;
    }

    public String getCronExpression() {
        String result = "";
        if (cronExpression != null) {
            result = cronExpression.getCronExpression();
        }
        return result;
    }

    public String getCronExpressionSummary() {
        String result = "";
        if (cronExpression != null) {
            result = cronExpression.getExpressionSummary();
        }
        return result;
    }

    public double getInterval() {
        return interval;
    }

    public String getXmlConfig() {
        return xmlConfig;
    }

    public void start() {
        if (started.compareAndSet(false, true)) {
            if (getScheduleEngine().getExecutor() instanceof CronThreadPoolExecutor && cronExpression instanceof CronExpression) {
                ((CronThreadPoolExecutor) getScheduleEngine().getExecutor()).schedule(this, cronExpression);
            } else {
                getScheduleEngine().getExecutor().scheduleWithFixedDelay(this, interval, interval, TimeUnit.MILLISECONDS);
            }
            //stopped.set(false);
            logger.debug(NAME + " Scheduled " + jobID);
        }
    }

    public void stop() {
        if (started.compareAndSet(true, false)) {
            logger.debug(NAME + " Stopped " + jobID);
        }
    }

    public boolean isStopped() {
        return !started.get();
    }
    
    public boolean isStarted() {
        return started.get();
    }

    public void cleanup() {
        this.xmlConfig = null;
    }

    public boolean isEventDone() {
        return eventDone.get();
    }
    
    protected void setStopped(boolean flag) {
        this.started.set(flag);
    }
           
    protected void setEventDone(boolean flag) {
        logger.debug(NAME + "setEventDone("+ flag + ")");
        this.eventDone.set(flag);
    }

    private PollScheduleJobInfo getJobInfo() throws Exception {
        PollScheduleJobInfo ji = new PollScheduleJobInfo(
                jobEngine.getStarter().getPollScheduleGlobalInstance().getInstanceID(),
                jobEngine.getStarter().getStarterID(),
                jobEngine.getConfigurationReference().toString(),
                jobID,
                xmlConfig);
        return ji;
    }

    @Override
    public void run() {
        if (started.get()) {
            try {
                logger.debug(NAME + " onEvent begin" + jobID);      
                setEventDone(false);
                long startTS = System.currentTimeMillis();
                getScheduleEngine().getStarter().onEvent(getJobInfo());
                logger.debug(NAME + " onEvent waiting to finish" + jobID);                      
                while (!isEventDone()) {
                    Thread.currentThread().join(100);
                }
                long endTS = System.currentTimeMillis();
                logger.debug(NAME + " onEvent finished in "  +(endTS - startTS) + " milliseconds: " + jobID);      
                logger.debug(NAME + " onEvent end " + jobID);
            } catch (Exception e) {
                logger.error(NAME + " onEvent error " + jobID + " " + e, e);
                try {
                    getScheduleEngine().getStarter().onError(e);
                } catch (Exception oe) {
                    logger.error(NAME + " Error on starter.onError:" + oe, oe);
                }
            }
        }
    }


}
