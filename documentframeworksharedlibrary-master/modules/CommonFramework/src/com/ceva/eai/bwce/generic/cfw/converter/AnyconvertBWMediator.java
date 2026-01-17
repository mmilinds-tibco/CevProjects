package com.ceva.eai.bwce.generic.cfw.converter;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;

import org.apache.commons.codec.binary.Base64InputStream;
import org.apache.commons.codec.binary.Base64OutputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.config.ConfigResourcesGlobalInstance;
import com.ceva.eai.bwce.generic.cfw.model.Document;
import com.ceva.eai.bwce.generic.cfw.model.DocumentBuilder;
import com.ceva.eai.bwce.generic.cfw.model.DocumentManagedFactory;
import com.ceva.eai.bwce.generic.cfw.model.DocumentProperties;
import com.ceva.eai.bwce.generic.cfw.resources.Resource;
import com.ceva.eai.bwce.generic.cfw.utils.io.Slf4jPrintStream;


public class AnyconvertBWMediator {
	private static final Logger logger = LoggerFactory.getLogger(AnyconvertBWMediator.class);
	protected String transformationXSLT = "";
	protected String[] transformationParam = null;
	protected String inputFormatDescription = "";
	protected String outputFormatDescription = "";
	protected String parentDocumentID = "";
	protected Object inputDocAttributes = null;
	protected String inputDataText = "";
	protected byte[] inputDataBinary = new byte[0];
	protected String outputDocumentID = "";
	protected Object outputDocAttributes = null;
	protected String outputDataText = "";
	protected byte[] outputDataBinary = new byte[0];
	protected boolean debug = false;
	protected Object resourceManager = null;
	protected Object documentManager = null;
	protected String jobID = "";
	protected String inputSource = "";
	protected String outputTarget = "";
	protected boolean hasErrors = false;
	protected String errorCode = "";
	protected String errorStack = "";
	protected String errorMsg = "";
	public AnyconvertBWMediator() {
	}

	private ConfigResourcesGlobalInstance castResourceManager() {
		if (!(resourceManager instanceof ConfigResourcesGlobalInstance)) {
			throw new RuntimeException("Config Resource manager was not assigned");
		}
		return (ConfigResourcesGlobalInstance) resourceManager;
	}

	private DocumentManagedFactory castDocumentManager() {
		if (!(documentManager instanceof DocumentManagedFactory)) {
			throw new RuntimeException("Document manager was not assigned");
		}
		return (DocumentManagedFactory) documentManager;
	}

	private DocumentProperties castInputDocProperties() {
		return (DocumentProperties) inputDocAttributes;
	}

	public String getInputFormatDescription() {
		return inputFormatDescription;
	}

	public void setInputFormatDescription(String inputFormatDescription) {
		this.inputFormatDescription = inputFormatDescription;
	}

	private LayoutType castInputSource() {
		return LayoutType.fromValue(inputSource);
	}

	public String getParentDocumentID() {
		return parentDocumentID;
	}

	public void setParentDocumentID(String val) {
		parentDocumentID = val;
	}

	public String getInputDataText() {
		return inputDataText;
	}

	public void setInputDataText(String val) {
		inputDataText = val;
	}

	public byte[] getInputDataBinary() {
		return inputDataBinary;
	}

	public void setInputDataBinary(byte[] inputDataBinary) {
		this.inputDataBinary = inputDataBinary;
	}

	public String getTransformationXSLT() {
		return transformationXSLT;
	}

	public void setTransformationXSLT(String val) {
		transformationXSLT = val;
	}

	public String[] getTransformationParam() {
		return transformationParam;
	}

	public void setTransformationParam(String[] val) {
		transformationParam = val;
	}

	private LayoutType castOutputTarget() {
		return LayoutType.fromValue(outputTarget);
	}

	public String getOutputFormatDescription() {
		return outputFormatDescription;
	}

	public void setOutputFormatDescription(String val) {
		outputFormatDescription = val;
	}

	public Object getOutputDocAttributes() {
		return outputDocAttributes;
	}

	public void setOutputDocAttributes(Object val) {
		outputDocAttributes = val;
	}

	public String getOutputDocumentID() {
		return outputDocumentID;
	}

	public void setOutputDocumentID(String val) {
		outputDocumentID = val;
	}

	public void setInputDocAttributes(Object inputDocAttributes) {
		this.inputDocAttributes = inputDocAttributes;
	}

	public void setOutputDataBinary(byte[] outputDataBinary) {
		this.outputDataBinary = outputDataBinary;
	}

	public void setOutputDataText(String outputDataText) {
		this.outputDataText = outputDataText;
	}

	public Object getInputDocAttributes() {
		return inputDocAttributes;
	}

	public byte[] getOutputDataBinary() {
		return outputDataBinary;
	}

	public String getOutputDataText() {
		return outputDataText;
	}

	public boolean isDebug() {
		return debug;
	}

	public void setDebug(boolean val) {
		debug = val;
	}

	private boolean isEmpty(final String s) {
		return s == null || s.length() == 0;
	}

	protected enum LayoutType {
		DOCUMENT("document"), TEXT("text"), BINARY("binary");

		private final String value;

		LayoutType(String value) {
			this.value = value;
		}

		public String getValue() {
			return value;
		}

		public static LayoutType fromValue(String value) {
			for (LayoutType target : values()) {
				if (target.value.equalsIgnoreCase(value)) {
					return target;
				}
			}
			throw new IllegalArgumentException("Unknown output target: " + value);
		}
	}

	private static class ConverterOutputWrapper {
		private final AnyconvertBWMediator anyc;
		private final String jobID;
		private DocumentBuilder docBuilder;
		private ByteArrayOutputStream dataStream;

		public ConverterOutputWrapper(String jobID, AnyconvertBWMediator anyc) {
			this.anyc = anyc;
			this.jobID = jobID;
		}

		public OutputStream retrieveOutputStream() throws Exception {
			OutputStream outputStream = null;
			LayoutType outputTarget = anyc.castOutputTarget();
			switch (outputTarget) {
			case DOCUMENT:
				docBuilder = anyc.castDocumentManager().createDocumentBuilder().withJobID(jobID);
				outputStream = docBuilder.withOutputStream();
				break;
			case BINARY:
				dataStream = new ByteArrayOutputStream();
				outputStream = new Base64OutputStream(dataStream, true);
				break;
			case TEXT:
			default:
				dataStream = new ByteArrayOutputStream();
				outputStream = dataStream;
			}
			return outputStream;
		}

		public String getDataText() {
			return dataStream.toString();
		}

		public byte[] getDataBinary() {
			return dataStream.toByteArray();
		}

		public Document getDocument() throws Exception {
			if (!anyc.isEmpty(anyc.getParentDocumentID())) {
				Document srcdoc = anyc.castDocumentManager().fetchDocument(jobID, anyc.getParentDocumentID());
				docBuilder.withSourceDocument(srcdoc);
			}
			if (anyc.inputDocAttributes != null) {
				docBuilder.withDocumentProperties(anyc.castInputDocProperties());
			}
			Document doc = docBuilder.build();
			return doc;
		}

	}

	private InputStream retrieveInputStream() throws Exception {
		InputStream inputStream = null;
		LayoutType inputSource = castInputSource();
		switch (inputSource) {
		case DOCUMENT:
			Document srcdoc = castDocumentManager().fetchDocument(jobID, parentDocumentID);
			inputStream = srcdoc.retrieveContentStream();
			break;
		case BINARY:
			inputStream = new Base64InputStream(new ByteArrayInputStream(inputDataBinary), false);
			break;
		case TEXT:
		default:
			inputStream = new ByteArrayInputStream(inputDataText.getBytes());
		}
		return inputStream;
	}
	
	private String createStackTrace(Throwable t) {
		StringWriter sw = new StringWriter();
		PrintWriter pw = new PrintWriter(sw);
		t.printStackTrace(pw);
		return sw.toString();		
	}

	public void invoke() throws Exception {
		try {
			ConfigResourcesGlobalInstance resourceManager = castResourceManager();

			AnyConverter converter = new AnyConverter();
			converter.setDebug(isDebug());
			Slf4jPrintStream debugStream = new Slf4jPrintStream(logger, Slf4jPrintStream.DEBUG);
			if (isDebug()) {
				converter.setDebugStream(debugStream);
			}
			if (!isEmpty(getInputFormatDescription())) {
				Resource inputFormatResource = resourceManager.findResource(getInputFormatDescription());
				converter.setInputFormat(inputFormatResource);
			}
			if (!isEmpty(getOutputFormatDescription())) {
				Resource outputFormatResource = resourceManager.findResource(getOutputFormatDescription());
				converter.setOutputFormat(outputFormatResource);
			}
			if (!isEmpty(getTransformationXSLT())) {
				Resource xsltResource = resourceManager.findResource(getTransformationXSLT());
				converter.setXSLTResource(xsltResource);
				if (getTransformationParam() != null) {
					for (String param : getTransformationParam()) {
						String[] nvPair = param.split("==");
						if (nvPair.length == 2) {
							converter.setTransformParam(nvPair[0], nvPair[1]);
						}
					}
				}
			}
			// converter.setEncodingIn(anEncodingIn);
			// converter.setEncodingOut(anEncodingOut);
			converter.setIncrementalOutput(true);
			converter.setValidating(false);
			converter.setLoadExternal(false);

			ConverterOutputWrapper outputWrapper = new ConverterOutputWrapper(getJobID(), this);
			try (InputStream inputStream = retrieveInputStream();
					OutputStream outputStream = outputWrapper.retrieveOutputStream()) {
				boolean hasErrors = converter.doConversion(inputStream, outputStream);
				setHasErrors(hasErrors);
				if (isDebug()) {
					debugStream.flush();
					debugStream.close();
				}
				if (hasErrors) {
					logger.error("ConversionError :" + converter.getErrorMsg());
					setErrorCode("CONVERTER_ERR");
					setErrorMsg(converter.getErrorMsg());
				}
			}
			LayoutType outputTarget = castOutputTarget();
			switch (outputTarget) {
			case DOCUMENT:
				Document doc = outputWrapper.getDocument();
				setOutputDocumentID(doc.getDocumentID());
				setOutputDocAttributes(doc.getProperties());
				break;
			case BINARY:
				setOutputDataBinary(outputWrapper.getDataBinary());
				break;
			case TEXT:
			default:
				setOutputDataText(outputWrapper.getDataText());
			}
		} catch (Exception e) {
			logger.error("Exception in conversion:{}", e.getMessage(), e);
			setHasErrors(true);
			setErrorCode(e.getClass().getName());
			setErrorMsg(e.getMessage());
			setErrorStack(createStackTrace(e));
		}
	}

	public Object getResourceManager() {
		return resourceManager;
	}

	public void setResourceManager(Object val) {
		resourceManager = val;
	}

	public Object getDocumentManager() {
		return documentManager;
	}

	public void setDocumentManager(Object val) {
		documentManager = val;
	}

	public String getJobID() {
		return jobID;
	}

	public void setJobID(String val) {
		jobID = val;
	}

	public String getInputSource() {
		return inputSource;
	}

	public void setInputSource(String val) {
		inputSource = val;
	}

	public String getOutputTarget() {
		return outputTarget;
	}

	public void setOutputTarget(String val) {
		outputTarget = val;
	}

	public boolean isHasErrors() {
		return hasErrors;
	}
	public void setHasErrors(boolean val) {
		hasErrors = val;
	}

	public String getErrorCode() {
		return errorCode;
	}
	public void setErrorCode(String val) {
		errorCode = val;
	}

	public String getErrorStack() {
		return errorStack;
	}
	public void setErrorStack(String val) {
		errorStack = val;
	}

	public String getErrorMsg() {
		return errorMsg;
	}
	public void setErrorMsg(String val) {
		errorMsg = val;
	}

}
