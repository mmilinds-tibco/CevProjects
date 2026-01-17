package com.ceva.eai.bwce.generic.cfw.businessrules;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.businessrules.extractor.BusinessRuleResponseExtractor;
import com.ceva.eai.bwce.generic.cfw.businessrules.extractor.BusinessRuleResponseExtractor.ResultExpression;
import com.ceva.eai.bwce.generic.cfw.businessrules.model.BusinessRule;
import com.ceva.eai.bwce.generic.cfw.businessrules.model.PropertiesType;
import com.ceva.eai.bwce.generic.cfw.businessrules.model.PropertyType;
import com.ceva.eai.bwce.generic.cfw.businessrules.model.Request;
import com.ceva.eai.bwce.generic.cfw.businessrules.model.URLEndpointExpressionType;
import com.ceva.eai.bwce.generic.cfw.http.HttpSimpleClient;
import com.ceva.eai.bwce.generic.cfw.utils.template.TemplateUtil;

public class BusinessRulesVersionUpdater {
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	static final String NAME = "[" + BusinessRulesVersionUpdater.class.getSimpleName() + "]";	

	   private final TemplateUtil templateUtil = TemplateUtil.getInstance();
	    private final BusinessRuleManagerGlobalInstance ruleManager;
	    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
	    private final ScheduleRunner scheduleRunner;
	    private Future<?> scheduleRunnerFuture;
	    private final int interval;
	    private final TimeUnit intervalUnit;
	    private final int poolSize;

	    public int getInterval() {
	        return interval;
	    }

	    public TimeUnit getIntervalUnit() {
	        return intervalUnit;
	    }

	    public int getPoolSize() {
	        return poolSize;
	    }

	    public BusinessRulesVersionUpdater(final BusinessRuleManagerGlobalInstance ruleManager, int poolSize, int interval, TimeUnit intervalUnit) {
	        this.ruleManager = ruleManager;
	        this.interval = interval;
	        this.intervalUnit = intervalUnit;
	        this.poolSize = poolSize;
	        this.scheduleRunner = new ScheduleRunner(ruleManager, poolSize);
	    }

	    public void startSchedule() {
	        if (scheduleRunnerFuture == null) {
	            scheduleRunnerFuture = scheduler.scheduleWithFixedDelay(scheduleRunner, 0, interval, intervalUnit);
	            logger.info("Started update scheduler");
	        }
	    }

	    public void pauzeSchedule() {
	        if (scheduleRunnerFuture != null && !scheduleRunnerFuture.isDone() && !scheduleRunnerFuture.isCancelled()) {
	            scheduleRunnerFuture.cancel(true);
	            scheduleRunnerFuture = null;
	            logger.info("Stopped update scheduler");
	        }
	    }

	    public void shutdownSchedule() {
	        pauzeSchedule();
	        scheduleRunner.executor.shutdown();
	        try {
	            int i = 0;
	            while (!scheduleRunner.executor.awaitTermination(10, TimeUnit.SECONDS) && i++ < 3) {
	                Thread.currentThread().join(100);
	            }
	            if (!scheduleRunner.executor.isTerminated()) {
	                scheduleRunner.executor.shutdownNow();
	            }
	            logger.info("Shutdown scheduler runner pool");
	        } catch (InterruptedException ie) {

	        }
	        scheduler.shutdown();
	        try {
	            int i = 0;
	            while (!scheduler.awaitTermination(10, TimeUnit.SECONDS) && i++ < 3) {
	                Thread.currentThread().join(100);
	            }
	            if (!scheduler.isTerminated()) {
	                scheduler.shutdownNow();
	            }
	            logger.info("Shutdown scheduler");
	        } catch (InterruptedException ie) {

	        }
	    }

	    private class ScheduleRunner implements Runnable {

	        private final ExecutorService executor;
	        private final BusinessRuleManagerGlobalInstance ruleManager;
	        private final ConcurrentMap<String, UpdateWorker> updateWorkers = new ConcurrentHashMap<>();

	        public ScheduleRunner(BusinessRuleManagerGlobalInstance ruleManager, int poolSize) {
	            this.ruleManager = ruleManager;
	            this.executor = Executors.newFixedThreadPool(poolSize);
	        }

	        @Override
	        public void run() {
	            logger.info("RuleVersionUpdate check started");
	            try {
	                List<BusinessRule> rulesList = this.ruleManager.getBusinessRules();
	                // remove workers no longer required
	                for (String workerAlias : updateWorkers.keySet()) {
	                    if (!ruleManager.hasBusinessRule(workerAlias)) {
	                        updateWorkers.remove(workerAlias);
	                        logger.warn("Version Update Worker for rule: {} was removed from update list as no businesrule exists", workerAlias);
	                    }
	                }
	                // update workers if required
	                for (BusinessRule rule : rulesList) {
	                    Request req = rule.getRequest();
	                    URLEndpointExpressionType updUrl = req.getUpdateURL();
	                    if ((updUrl != null) && (updUrl.getValue() != null) && (updUrl.getValue().length() > 0)) {
	                        UpdateWorker worker = updateWorkers.get(rule.getAlias());
	                        if (worker == null) {
	                            worker = new UpdateWorker();
	                        }
	                        worker.setRuleAlias(rule.getAlias());
	                        worker.setUpdateURL(updUrl.getValue());
	                        worker.setUserName(updUrl.getUserName());
	                        worker.setPassword(updUrl.getPassWord());
	                        if (updUrl.getConnectTimeoutMs() != null) {
	                            worker.setConnectionTimeoutMS(updUrl.getConnectTimeoutMs());
	                        }
	                        if (updUrl.getReadTimeoutMs() != null) {
	                            worker.setReadTimeoutMS(updUrl.getReadTimeoutMs());
	                        }
	                        if (req.getProxyURL() != null) {
	                            worker.setProxyURL(req.getProxyURL().getValue());
	                        }
	                        PropertiesType context = rule.getRequest().getContext();
	                        if (context != null) {
	                            for (PropertyType prop : context.getProperty()) {
	                                if (prop.getName() != null && prop.getName().length() > 0 && prop.getValue() != null && prop.getValue().length() > 0) {
	                                    worker.setContext(prop.getName(), prop.getValue());
	                                }
	                            }
	                        }
	                        ResultExpression resExp= new ResultExpression().setName("lastModified")
	                        		.setExpression(updUrl.getExpression())
	                        		.setExpressionType(updUrl.getExpressionType())
	                        		.setDeflt("");
	                        worker.setResultExpression(resExp);
	                        if (!updateWorkers.containsKey(worker.getRuleAlias())) {
	                            updateWorkers.put(worker.getRuleAlias(), worker);
	                            logger.info("Added version update worker for rule {}", worker.getRuleAlias());
	                        }
	                    }
	                }
	                logger.info("Invoking update for " + updateWorkers.size());
	                List<Future<String>> resultList = executor.invokeAll(updateWorkers.values());
	                int doneCount = 0;
	                int cancelledCount = 0;
	                int totalCount = 0;
	                for (Future<String> future : resultList) {
	                    totalCount++;
	                    if (future.isCancelled()) {
	                        cancelledCount++;
	                    } else {
	                        doneCount++;
	                    }
	                }
	                logger.info(String.format("Invoked %d update checks, %d executed ok, %d cancelled", totalCount, doneCount, cancelledCount));
	            } catch (InterruptedException ex) {
	                logger.warn("Update runner was interrupted");
	            } catch (Throwable e) {
	                logger.warn(String.format("Update invocation has an error: %s", e), e);
	            }
	            logger.info("RuleVersionUpdate check ended");
	        }

	    }

	    private class UpdateWorker implements Callable<String> {

	        private String ruleAlias;
	        private String updateURL;
	        private String userName;
	        private String password;
	        private String proxyURL;
	        private int connectionTimeoutMS;
	        private int readTimeoutMS;
	        private final ConcurrentMap<String, String> context = new ConcurrentHashMap<>();
	        private ResultExpression resultExpression;

	        private String getOrDefault(String value, String contextName, String dflt) {
	            String result;
	            if (value != null && value.length() > 0) {
	                result = value;
	            } else {
	                result = context.get(contextName);
	                if (result == null || result.length() == 0) {
	                    result = dflt;
	                }
	            }
	            return result;
	        }

	        private int getOrDefault(int value, String contextName, int dflt) {
	            int result;
	            if (value > 0) {
	                result = value;
	            } else {
	                String contextVal = context.get(contextName);
	                if (contextVal != null && contextVal.length() > 0) try {
	                    result = Integer.parseInt(contextVal);
	                } catch (NumberFormatException nfe) {
	                    result = dflt;
	                } else {
	                    result = dflt;
	                }
	            }
	            return result;
	        }

	        public void setRuleAlias(String ruleAlias) {
	            this.ruleAlias = ruleAlias;
	        }

	        public String getRuleAlias() {
	            return ruleAlias;
	        }

	        public String getUpdateURL() {
	            return updateURL;
	        }

	        public void setUpdateURL(String updateURL) {
	            this.updateURL = updateURL;
	        }

	        public String getProxyURL() {
	            return proxyURL;
	        }

	        public void setProxyURL(String proxyURL) {
	            this.proxyURL = proxyURL;
	        }

	        public String getUserName() {
	            return userName;
	        }

	        public void setUserName(String userName) {
	            this.userName = userName;
	        }

	        public String getPassword() {
	            return password;
	        }

	        public void setPassword(String password) {
	            this.password = password;
	        }

	        public int getConnectionTimeoutMS() {
	            return connectionTimeoutMS;
	        }

	        public void setConnectionTimeoutMS(int connectionTimeoutMS) {
	            this.connectionTimeoutMS = connectionTimeoutMS;
	        }

	        public int getReadTimeoutMS() {
	            return readTimeoutMS;
	        }

	        public void setReadTimeoutMS(int readTimeoutMS) {
	            this.readTimeoutMS = readTimeoutMS;
	        }

	        public ResultExpression getResultExpression() {
	            return resultExpression;
	        }

	        public void setResultExpression(ResultExpression resultExpression) {
	            this.resultExpression = resultExpression;
	        }

	        public void setContext(String name, String value) {
	            this.context.put(name, value);
	        }

	        private String invokeUpdateService() {
	            String remoteVersionKey = "";
	            try {
	                String myUrl = templateUtil.changeMacros(getUpdateURL());
	                logger.debug("Making HTTP Update call for {}, url:{} ", getRuleAlias(), myUrl);
	                HttpSimpleClient httpc = new HttpSimpleClient.Builder()
	                        .setUrl(myUrl)
	                        .setProxyURL(getOrDefault(getProxyURL(), "ProxyURL", null))
	                        .setRequestMethod("GET")
	                        .addRequestHeader("Accept", context.getOrDefault("Accept", "*/*"))
	                        .setRequestContentType(context.getOrDefault("Content-Type", "application/json"))
	                        .setConnectionTimeout(getOrDefault(getConnectionTimeoutMS(), "ConnectionTimeoutMS", 60000))
	                        .setReadTimeout(getOrDefault(getReadTimeoutMS(), "ReadTimeoutMS", 30000))
	                        .setUserName(getOrDefault(getUserName(), "UserName", null))
	                        .setPassword(getOrDefault(getPassword(), "Password", null))
	                        .build();
	                httpc.doRequest();
	                String responseStr = httpc.getResponseBody();
	                if (httpc.responseIsError()) {
	                    throw new Exception(String.format("%s Update query server error:[%s]%s: %s", getRuleAlias(), httpc.getResponseCode(), httpc.getResponseMessage(), responseStr));
	                }
	                String responseContentType = httpc.getResponseContentType();
	                Map<String, String> response = new HashMap<>();
	                Map<String, ResultExpression> rExpressions = new HashMap<>();
	                rExpressions.put("versionKey", getResultExpression());
	                
	    			BusinessRuleResponseExtractor extractor = new BusinessRuleResponseExtractor();
	    			extractor.setTemplateUtil(templateUtil);
	    			extractor.setVariableMap(context);
	    		    response = extractor.extractResults(responseStr, responseContentType, rExpressions).getCurrentRow().getResult();
	                logger.debug("{} Update invoke response: {}", getRuleAlias(), response);
	                remoteVersionKey = response.getOrDefault("versionKey", "");
	            } catch (Exception e) {
	                logger.warn("{} Exception on checking update service: {}", getRuleAlias(), e);
	            }
	            return remoteVersionKey;
	        }

	        @Override
	        public String call() {
	            String remoteVersionKey = invokeUpdateService();
	            if (!"".equals(remoteVersionKey)) {
	                String localVersionKey = ruleManager.getBusinessRuleVersion(getRuleAlias());
	                if (!localVersionKey.equals(remoteVersionKey)) {
	                    logger.info("Rule {} remote version key: {} differs from local version key:{}", getRuleAlias(), remoteVersionKey, localVersionKey);
	                    ruleManager.setBusinessRuleVersion(ruleAlias, remoteVersionKey);
	                }
	            }
	            return ruleManager.getBusinessRuleVersion(ruleAlias);
	        }
	    }

}
