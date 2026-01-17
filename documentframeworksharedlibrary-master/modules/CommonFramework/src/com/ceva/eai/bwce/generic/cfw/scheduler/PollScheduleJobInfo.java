package com.ceva.eai.bwce.generic.cfw.scheduler;

import java.io.Serializable;



public class PollScheduleJobInfo  implements Serializable {

	private static final long serialVersionUID = 2855927551991106559L;
    private String jobID;
    private String configurationReference;
    private String configurationAlias;
    private String xmlConfig;
    private String processStarterID;
    private String schedulerEngineID;
    private String globalInstanceID;

    public PollScheduleJobInfo() {
    }


    protected PollScheduleJobInfo(String globalInstanceID, String starterID, String schedulerEngineID, String jobID, String xmlConfig) {
        this.xmlConfig = xmlConfig;
        this.globalInstanceID = globalInstanceID;
        this.processStarterID = starterID;
        this.schedulerEngineID = schedulerEngineID;
        this.jobID = jobID;
    }

    public String getProcessStarterID() {
        return processStarterID;
    }

    public String getGlobalInstanceID() {
        return globalInstanceID;
    }

    public String getSchedulerEngineID() {
        return schedulerEngineID;
    }
        
    public String getConfigurationReference() {
        return configurationReference;
    }

    public String getConfigurationAlias() {
        return configurationAlias;
    }

    public String getJobID() {
        return jobID;
    }

    public String getXmlConfig() {
        return xmlConfig;
    }

}
