package com.ceva.eai.bwce.generic.cfw.scheduler;

import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.URL;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import javax.xml.xpath.XPathFactoryConfigurationException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import com.ceva.eai.bwce.generic.cfw.scheduler.cron.CronExpression;

public class PollScheduleJobEngineBuilder {

	static private final String NAME = "[" + PollScheduleJobEngineBuilder.class.getSimpleName() + "]";
	static private final String XPATH_FACTORY_IMP = "org.apache.xpath.jaxp.XPathFactoryImpl";//"net.sf.saxon.xpath.XPathFactoryImpl";
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	private PollSchedulerGlobalInstance globalInstance;
	private PollSchedulerStarter starter;
	private URL configurationReference;
	private String configurationPayload;
	private String configurationAlias;

	private XPathFactory getXPathFactory() throws XPathFactoryConfigurationException {
		XPathFactory xpf;
		try {
		    xpf = XPathFactory.newInstance(XPathFactory.DEFAULT_OBJECT_MODEL_URI, XPATH_FACTORY_IMP, getClass().getClassLoader());
		} catch (XPathFactoryConfigurationException ce) {
			xpf = XPathFactory.newDefaultInstance();
			logger.warn(NAME+"Fallback to default xpathfactory " + xpf.getClass().toString() +" as exception getting " + XPATH_FACTORY_IMP + " factory:  "+ce);
		}
		// ClassLoader.getSystemClassLoader());
		return xpf;
	}

	private String nodeToString(Node node) throws TransformerException {
		StringWriter buf = new StringWriter();
		Transformer xform = TransformerFactory.newInstance().newTransformer();
		xform.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
		xform.transform(new DOMSource(node), new StreamResult(buf));
		return (buf.toString());
	}

	private Node filterDocument(Node node, String[] filterExpression) throws XPathExpressionException, XPathFactoryConfigurationException {
		Node n = node;// .cloneNode(true);
		for (int k = 0; k < filterExpression.length; k++) {
			XPath xp = getXPathFactory().newXPath();
			xp.setNamespaceContext(globalInstance.getNsContext());
			NodeList nl = (NodeList) xp.compile(filterExpression[k]).evaluate(n, XPathConstants.NODESET);
			for (int i = nl.getLength() - 1; i >= 0; i--) {
				nl.item(i).getParentNode().removeChild(nl.item(i));
			}
		}
		return n;
	}

	public PollScheduleJobEngineBuilder setGlobalInstance(PollSchedulerGlobalInstance globalInstance) {
		this.globalInstance = globalInstance;
		return this;
	}

	public PollScheduleJobEngineBuilder setConfigurationReference(URL configurationReference) {
		this.configurationReference = configurationReference;
		return this;
	}

	public PollScheduleJobEngineBuilder setConfigurationPayload(String configurationPayload) {
		this.configurationPayload = configurationPayload;
		return this;
	}

	public PollScheduleJobEngineBuilder setConfigurationAlias(String configurationAlias) {
		this.configurationAlias = configurationAlias;
		return this;
	}

	public PollScheduleJobEngineBuilder setStarter(PollSchedulerStarter starter) {
		this.starter = starter;
		return this;
	}
	
	public PollScheduleJobEngine build() throws Exception {
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		dbf.setNamespaceAware(true);
		Document doc;
		Reader reader;
		if (configurationReference != null) {
			reader = new InputStreamReader(configurationReference.openStream(),"UTF-8");

		} else {
			reader = new StringReader(configurationPayload);
		}
		try {
			doc = dbf.newDocumentBuilder().parse(new InputSource(reader));
		} finally {
			reader.close();
		}
		PollScheduleJobEngine jobEngine = new PollScheduleJobEngine(starter);
		jobEngine.setConfigurationAlias(configurationAlias);
		jobEngine.setConfigurationReference(configurationReference);
		XPath xPath = getXPathFactory().newXPath();
		xPath.setNamespaceContext(globalInstance.getNsContext());
		logger.debug(NAME + " Finding nodes for " + globalInstance.getLoopExpression());
		NodeList list = (NodeList) xPath.evaluate(globalInstance.getLoopExpression(), doc, XPathConstants.NODESET);
		if (list != null) {
			logger.debug(NAME + " Routes " + list.getLength());
			XPath iPath = getXPathFactory().newXPath();
			for (int id = 0; id < list.getLength(); id++) {
				Node node = list.item(id);
				String xmlStr = nodeToString(filterDocument(node, globalInstance.getFilterExpressions()));
				String schedule = null;
				if (globalInstance.getCronExpression() != null && globalInstance.getCronExpression().trim().length() > 0) {
					schedule = ((String) iPath.evaluate(globalInstance.getCronExpression(), node, XPathConstants.STRING)).toString();
					if (schedule != null && schedule.trim().length() > 0) {
						if (!CronExpression.isValidExpression(schedule)) {
							schedule = null;
							logger.error("Cron expression " + schedule + " is not valid!");
							throw new Exception("Cron expression " + schedule + " is not valid!");
						}
						logger.debug(NAME + " CronExpression:" + schedule);
					}
				}
				if (schedule == null || schedule.trim().length() == 0) {
					if (globalInstance.getIntervalExpression() != null && globalInstance.getIntervalExpression().trim().length() > 0) {
						schedule = ((String) iPath.evaluate(globalInstance.getIntervalExpression(), node, XPathConstants.STRING)).toString();
						try {
							Long.parseLong(schedule);
						} catch (NumberFormatException nfe) {
							schedule = null;
							logger.error("Interval expression " + schedule + " is not valid!");
						}
						logger.debug(NAME + " IntervalExpression:" + schedule);
					}
				}
				if (schedule == null || schedule.length() == 0) {
					schedule = "60000";
					logger.info(NAME + " Default schedule:60000");
				}
				String jobEngineID = jobEngine.getConfigurationReference().toString();
				String jobID = jobEngineID + "_" + Integer.toString(id);
				PollScheduleJob job = new PollScheduleJob(jobEngine, jobID, schedule, xmlStr);
				jobEngine.addScheduleJob(job);
				logger.info(NAME + " Added id:" + id + " schedule:" + schedule);
				logger.debug(NAME + " Added id:" + id + " schedule:" + schedule + " xml:" + xmlStr);
			}
		} else {
			logger.debug(NAME + " No routes found!");
		}
		return jobEngine;
	}
}