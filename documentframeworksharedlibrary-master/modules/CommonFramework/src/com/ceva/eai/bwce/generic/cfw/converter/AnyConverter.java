package com.ceva.eai.bwce.generic.cfw.converter;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.ErrorListener;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Result;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.sax.SAXResult;
import javax.xml.transform.sax.SAXSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;

import org.w3c.dom.Document;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXNotSupportedException;
import org.xml.sax.SAXParseException;
import org.xml.sax.XMLReader;

import com.ceva.eai.bwce.generic.cfw.converter.edixml.EDISAXParser;
import com.ceva.eai.bwce.generic.cfw.converter.format.EntityCleaner;
import com.ceva.eai.bwce.generic.cfw.converter.format.FormatDescription;
import com.ceva.eai.bwce.generic.cfw.converter.utils.DefaultErrorHandler;
import com.ceva.eai.bwce.generic.cfw.converter.utils.WrappedRuntimeException;
import com.ceva.eai.bwce.generic.cfw.converter.xmledi.XMLEDISaxHandler;
import com.ceva.eai.bwce.generic.cfw.resources.Resource;

public class AnyConverter implements ErrorHandler, ErrorListener {

	/*
	 * ======================================================================
	 * Options and Features
	 * ======================================================================
	 */
	public static final String TRANSF_FEATURE_ANYC_INSTANCE = "AnyConverterInstance";
	private static final String UNSUPPORTED_PROPERTY = "Unsupported property ";
	private static final String DEFAULT_TRANSFORMER_FACTORY_PROPERTY = "default_transformer_factory";
	private static final String DEFAULT_DOCUMENTBUILDER_FACTORY_PROPERTY = "default_documentbuilder_factory";
	private static final String DEFAULT_SAXPARSER_FACTORY_PROPERTY = "default_saxparser_factory";
	/*
	 * ====================================================================== local
	 * class variables
	 * ======================================================================
	 */
	private FormatDescription inFormat = null;
	private FormatDescription outFormat = null;
	private Resource inputFormat = null;
	private Resource stylesheet = null;
	private StreamSource styleSheetSS = null;
	private Resource outputFormat = null;
	private PrintStream debugStream = null;
	private boolean debug = false;
	private List<Throwable> errorStack = new ArrayList<>();
	private Map<String, Object> transformParams = new HashMap<>();
	private Map<String, Object> resultParams = new HashMap<>();
	private Result result = null; // current active result instance
	private String systemID = null;
	private String encoding_in = null;
	private String encoding_out = null;
	private boolean loadExternal = false;
	private boolean isValidating = false;
	private boolean incrementalOutput = true;
	private XMLEDISaxHandler saxHandler = null;
	private XMLReader customXMLReader = null;
	private TransformerFactory transformerFactory = null;

	/*
	 * ======================================================================
	 * Constructor
	 * ======================================================================
	 */
	public AnyConverter() {
		debugStream = System.err;
	}

	public void setCustomXMLReader(XMLReader customXMLReader) {
		this.customXMLReader = customXMLReader;
	}

	public XMLReader getCustomXMLReader() {
		return customXMLReader;
	}

	/*
	 * ======================================================================
	 * getter/setter methods
	 * ======================================================================
	 */
	public void setCustomTransformerFactory(TransformerFactory factory) {
		if (factory != null) {
			this.transformerFactory = factory;
			if (transformerFactory != null) {
				if (debug) {
					this.debugStream.println("Setting transformer factory:" + transformerFactory.getClass().toString());
				}
			}
		}
	}

	public TransformerFactory getTransformerFactory() {
		if (transformerFactory != null) {
			if (debug) {
				this.debugStream.println("Using transformer factory:" + transformerFactory.getClass().toString());
			}
			return transformerFactory;
		} else {
			String defaultFactory = System.getProperty(getClass().getName() + "." + DEFAULT_TRANSFORMER_FACTORY_PROPERTY, "");
			if (!"".equals(defaultFactory)) {
				this.transformerFactory = TransformerFactory.newInstance(defaultFactory, getClass().getClassLoader());
			} else {
				this.transformerFactory = TransformerFactory.newDefaultInstance();
			}

			if (debug) {
				this.debugStream.println("Using transformer factory:" + transformerFactory.getClass().getName());
			}
			return transformerFactory;
		}
	}

	public DocumentBuilderFactory getDocumentBuilderFactory() {
		DocumentBuilderFactory factory = null;
		String defaultFactory = System.getProperty(getClass().getName() + "." + DEFAULT_DOCUMENTBUILDER_FACTORY_PROPERTY, "");
		if (!"".equals(defaultFactory)) {
			factory = DocumentBuilderFactory.newInstance(defaultFactory,getClass().getClassLoader());
		} else {
			factory = DocumentBuilderFactory.newDefaultInstance();
		}
		if (debug) {
			this.debugStream.println("Using document builder factory:" + factory.getClass().getName());
		}
		return factory;
	}

	public SAXParserFactory getSAXParserFactory() {
		SAXParserFactory factory = null;
		String defaultFactory = System.getProperty(getClass().getName() + "." + DEFAULT_SAXPARSER_FACTORY_PROPERTY, "");
		if (!"".equals(defaultFactory)) {
			factory = SAXParserFactory.newInstance(defaultFactory, getClass().getClassLoader());
		} else {
			factory = SAXParserFactory.newDefaultInstance();
		}
		if (debug) {
			this.debugStream.println("Using saxparser factory:" + factory.getClass().getName());
		}
		return factory;
	}

	public void setValidating(boolean value) {
		this.isValidating = value;
		if (debug) {
			this.debugStream.println("Validating xml set to: " + value);
		}
	}

	public void setSystemID(String path) {
		this.systemID = path;
		if (debug) {
			this.debugStream.println("SystemID set to: " + path);
		}
	}

	public void setIncrementalOutput(boolean value) {
		this.incrementalOutput = value;
	}

	public void setIncrementalOutput(String value) {
		this.incrementalOutput = Boolean.getBoolean(value);
	}

	public void setLoadExternal(boolean value) {
		this.loadExternal = value;
	}

	public void setDebug(boolean value) {
		debug = value;
	}

	public void setDebugStream(PrintStream dstream) {
		debugStream = dstream;
	}

	public void debugMsg(String msg) {
		if (debug) {
			debugStream.println(msg);
		}
	}

	public void setInputFormat(Resource resource) {
		inputFormat = resource;
		if (debug) {
			this.debugStream.println("InputFormat set to " + resource.getName());
		}
	}

	public void setXSLTResource(Resource resource) {
		stylesheet = resource;
		if (debug) {
			this.debugStream.println("XSLT file set to " + resource.getName());
		}
	}

	public void setXSLStreamSource(StreamSource ss) {
		this.styleSheetSS = ss;
	}

	public void setOutputFormat(Resource resource) {
		outputFormat = resource;
		if (debug) {
			this.debugStream.println("OutputFormat set to " + resource.getName());
		}
	}

	public void addError(Throwable t) {
		errorStack.add(t);
	}

	public String getErrorMsg() {
		StringBuilder errorMsg = new StringBuilder();

		for (int i = 0; i < errorStack.size(); i++) {
			Throwable exc = (Throwable) errorStack.get(i);
			errorMsg.append(i);
			errorMsg.append(':');
			errorMsg.append(exc);
			errorMsg.append("\r\n");
		}

		return errorMsg.toString();
	}

	public void setTransformParam(String name, Object value) {
		this.transformParams.put(name, value);
	}

	public Object getTransformParam(String name) {
		return this.transformParams.get(name);
	}

	public void setResultParam(String name, Object value) {
		if (debug) {
			this.debugStream.println("Set result param name:" + name + " = " + value.toString());
		}
		this.resultParams.put(name, value);
	}

	public String[] getResultParamNames() {
		return (String[]) this.resultParams.keySet().toArray();
	}

	public Map<String, Object> getResultParamsMap() {
		return this.resultParams;
	}

	public Object getResultParam(String name) {
		return this.resultParams.get(name);
	}

	public void setEncodingIn(String encoding) {
		this.encoding_in = encoding;
	}

	public String getEncodingIn() {
		return this.encoding_in;
	}

	public void setEncodingOut(String encoding) {
		this.encoding_out = encoding;
	}

	public String getEncodingOut() {
		return this.encoding_out;
	}

	/*
	 * ======================================================================= EVENT
	 * HANDLERS SAX PARSERS / TRANSFORMER LISTENER
	 * =======================================================================
	 */
	public void abortXMLEDISaxHandler() {
		if (saxHandler != null) {
			saxHandler.abort();
		}
	}

	/**
	 * Receive notification of a warning through the Transformer.
	 */
	@Override
	public void warning(TransformerException te) throws TransformerException {
		if ((this.debug) && (te != null)) {
			DefaultErrorHandler.printLocation(this.debugStream, te);
			debugStream.println("TRANSFORMER WARNING: " + te.getMessage());
		}
	}

	/**
	 * Receive notification of a recoverable error through the Transformer.
	 */
	@Override
	public void error(TransformerException te) throws TransformerException {
		if ((this.debug) && (te != null)) {
			DefaultErrorHandler.printLocation(this.debugStream, te);
			debugStream.println("TRANSFORMER ERROR: " + te.getMessage());
			addError(te);
		}
		abortXMLEDISaxHandler();
		throw new WrappedRuntimeException(te);
	}

	/**
	 * Receive notification of a non-recoverable error through the Transformer.
	 */
	@Override
	public void fatalError(TransformerException te) throws TransformerException {
		if ((this.debug) && (te != null)) {
			DefaultErrorHandler.printLocation(this.debugStream, te);
			debugStream.println("TRANSFORMER FATAL ERROR: " + te.getMessage());
			addError(te);
		}
		abortXMLEDISaxHandler();
		throw new WrappedRuntimeException(te);
	}

	/**
	 * Receive notification of a recoverable error through the SAXParser.
	 */
	@Override
	public void error(SAXParseException spe) throws SAXException {
		if ((this.debug) && (spe != null)) {
			DefaultErrorHandler.printLocation(this.debugStream, spe);
			debugStream.println("SAX ERROR: " + spe.getMessage());
		}
	}

	/**
	 * Receive notification of a non-recoverable error through the SAXParser.
	 */
	@Override
	public void fatalError(SAXParseException spe) throws SAXException {
		if ((this.debug) && (spe != null)) {
			DefaultErrorHandler.printLocation(this.debugStream, spe);
			debugStream.println("SAX FATAL ERROR: " + spe.getMessage());
		}
		abortXMLEDISaxHandler();
		throw new WrappedRuntimeException(spe);
	}

	/**
	 * Receive notification of a warning through the SAXParser
	 */
	@Override
	public void warning(SAXParseException spe) throws SAXException {
		if ((this.debug) && (spe != null)) {
			DefaultErrorHandler.printLocation(this.debugStream, spe);
			debugStream.println("SAX WARNING: " + spe.getMessage());
		}
	}

	/*
	 * ======================================================================
	 * Conversion methods
	 * ======================================================================
	 */
	protected FormatDescription createFormatDescription(DocumentBuilder builder, Resource formatResource)
			throws Exception {
		FormatDescription format = null;
		ByteArrayInputStream bais = new ByteArrayInputStream(formatResource.getContent("UTF-8").getBytes());
		try {
			Document doc = builder.parse(bais);
			EntityCleaner cleaner = new EntityCleaner();
			format = new FormatDescription(cleaner.clean(doc));
			if (!format.getDisableDefaultingDelimiters()) {
				format.resolveReferencedDelimiters();
				debugMsg("Delimiter references were resolved to defaults");
			}
		} finally {
			bais.close();
		}
		return format;
	}

	/**
	 * Returns UNKNOWN message attibutes to be set in the first node
	 */
	protected Map<String, String> getUnknownAttributes() {
		HashMap<String, String> hashMap = new HashMap<String, String>();
		hashMap.put("standard", "UNKNOWN");
		hashMap.put("version", "UNKNOWN");
		hashMap.put("release", "UNKNOWN");
		return hashMap;
	}

	//	public boolean doConversion(File outputFile) {
	//		boolean hasErrors = false;
	//		try {
	//			// if an outputPath was set, correct this
	//			// otherwise, try to extract it from the outputfile
	//			if (this.outputPath != null) {
	//				String path = outputFile.getCanonicalPath();
	//				String name = path.substring(path.lastIndexOf(File.separatorChar));
	//				outputFile = new File(outputPath, name);
	//			} else {
	//				this.outputPath = outputFile.getCanonicalPath();
	//				this.outputPath = outputPath.substring(0, outputPath.lastIndexOf(File.separatorChar));
	//			}
	//			ByteArrayInputStream in = new ByteArrayInputStream(new byte[0]);
	//			try {
	//				FileOutputStream out = new FileOutputStream(outputFile);
	//				try {
	//					hasErrors = this.doConversion(in, out);
	//				} finally {
	//					out.close();
	//				}
	//			} finally {
	//				in.close();
	//			}
	//		} catch (IOException ioe) {
	//			// I/O error
	//			hasErrors = true;
	//			// errorMsg.append(ioe);
	//			addError(ioe);
	//			if (debug) {
	//				ioe.printStackTrace(debugStream);
	//			}
	//		}
	//		return hasErrors;
	//	}

	public boolean doConversion(OutputStream outputStream) {
		boolean hasErrors = false;
		try {
			ByteArrayInputStream in = new ByteArrayInputStream(new byte[0]);
			try {
				hasErrors = this.doConversion(in, outputStream);
			} finally {
				in.close();
			}
		} catch (IOException ioe) {
			// I/O error
			hasErrors = true;
			// errorMsg.append(ioe);
			addError(ioe);
			if (debug) {
				ioe.printStackTrace(debugStream);
			}
		}
		return hasErrors;
	}

	//	public boolean doConversion(File inputFile, File outputFile) {
	//		boolean hasErrors = false;
	//		try {
	//			// if an outputPath was set, correct this
	//			// otherwise, try to extract it from the outputfile
	//			if (this.outputPath != null) {
	//				String path = outputFile.getCanonicalPath();
	//				String name = path.substring(path.lastIndexOf(File.separatorChar));
	//				outputFile = new File(outputPath, name);
	//			} else {
	//				this.outputPath = outputFile.getCanonicalPath();
	//				this.outputPath = outputPath.substring(0, outputPath.lastIndexOf(File.separatorChar));
	//			}
	//			FileInputStream in = new FileInputStream(inputFile);
	//			try {
	//				FileOutputStream out = new FileOutputStream(outputFile);
	//				try {
	//					hasErrors = this.doConversion(in, out);
	//				} finally {
	//					out.close();
	//				}
	//			} finally {
	//				in.close();
	//			}
	//		} catch (IOException ioe) {
	//			// I/O error
	//			hasErrors = true;
	//			// errorMsg.append(ioe);
	//			addError(ioe);
	//			if (debug) {
	//				ioe.printStackTrace(debugStream);
	//			}
	//		}
	//		return hasErrors;
	//	}

	private BufferedReader getInputReader(InputStream input, String inputEncoding) throws Exception {
		BufferedReader br;
		if (inputEncoding == null || inputEncoding.length() == 0) {
			br = new BufferedReader(new InputStreamReader(input));
		} else {
			if (debug) {
				debugStream.println("Using input encoding" + inputEncoding);
			}
			br = new BufferedReader(new InputStreamReader(input, inputEncoding));
		}
		return br;
	}

	private BufferedWriter getOutputWriter(OutputStream output, String outputEncoding) throws Exception {
		BufferedWriter bw;
		if (outputEncoding == null || outputEncoding.length() == 0) {
			bw = new BufferedWriter(new OutputStreamWriter(output));
		} else {
			if (debug) {
				debugStream.println("Using output encoding" + outputEncoding);
			}
			bw = new BufferedWriter(new OutputStreamWriter(output, outputEncoding));
		}
		return bw;
	}

	private void setTransformerOutputProperty(Transformer transformer, String name, String value) throws Exception {
		try {
			transformer.setOutputProperty(name, value);
			if (debug) {
				debugStream.println("Transformer output property " + name + " set to " + value);
			}
		} catch (IllegalArgumentException ex) {
			// Ignore errors for "Unsupported property"
			if (!ex.getMessage().startsWith(UNSUPPORTED_PROPERTY)) {
				throw ex;
			} else if (debug) {
				debugStream.println("Unable to set transformer output property " + name + " to " + value + ":" + ex);
			}
		} catch (UnsupportedOperationException uex) {
			if (debug) {
				debugStream.println("Unable to set transformer output property " + name + " to " + value + ":" + uex);
			}
		}
	}

	public boolean doConversion(InputStream inputStream, OutputStream outputStream) {
		boolean hasErrors = false;
		errorStack.clear();
		saxHandler = null;
		try {
			try {
				// setup the documentbuilder in order to create the formatDescriptions
				DocumentBuilderFactory factory = getDocumentBuilderFactory();
				factory.setValidating(false);
				factory.setNamespaceAware(false);
				factory.setIgnoringComments(true);
				try {
					factory.setAttribute("http://apache.org/xml/features/dom/defer-node-expansion", Boolean.FALSE);
				} catch (IllegalArgumentException iae) {
					if (debug) {
						debugStream.println("Warning defer-node-expansion not supported.");
					}
				}
				// for Xerces features see: http://xml.apache.org/xerces2-j/features.html
				// create the formatDescriptions
				DocumentBuilder builder = factory.newDocumentBuilder();
				if (inputFormat != null) {
					if (debug) {
						debugStream.println("Creating inputformat description.");
					}
					inFormat = createFormatDescription(builder, inputFormat);
				}
				if (outputFormat != null) {
					if (debug) {
						debugStream.println("Creating outputformat description.");
					}
					outFormat = createFormatDescription(builder, outputFormat);
				}
				// Set up the input stream, and transformation source
				BufferedReader bis = getInputReader(inputStream, encoding_in);
				try {
					XMLReader reader = customXMLReader;
					if (reader == null) {
						if (inputFormat != null) {
							/*
							 * input is in edi/flat format
							 */
							if (debug) {
								debugStream.println("Setting up edisaxparser.");
							}
							reader = new EDISAXParser(inFormat, getUnknownAttributes());
							((EDISAXParser) reader).setDebug(debug);
							((EDISAXParser) reader).setDebugStream(debugStream);
							// incremental should be set to true, write warning if true
							if (debug && this.incrementalOutput) {
								debugStream.println(
										"Warning incremental was turned on, this may cause transformation to succeed,even if the EDI->XML fails.");
							}
						} else {
							/*
							 * input is an xml file
							 */
							if (debug) {
								debugStream.println("Setting up normal saxparser.");
							}
							SAXParserFactory spf = getSAXParserFactory();
							spf.setValidating(this.isValidating);
							spf.setNamespaceAware(true);
							try {
								spf.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd",
										loadExternal);
							} catch (SAXNotSupportedException e) {
								if (debug) {
									debugStream.println("Warning load-external-dtd is not supported.");
								}
							}
							try {
								spf.setFeature("http://xml.org/sax/features/namespaces", true);
							} catch (SAXNotSupportedException e) {
								if (debug) {
									debugStream.println("Warning namespaces are not supported.");
								}
							}
							try {
								spf.setFeature("http://xml.org/sax/features/namespace-prefixes", true);
							} catch (SAXNotSupportedException e) {
								if (debug) {
									debugStream.println("Warning namespace-prefixes not supported.");
								}
							}
							SAXParser parser = spf.newSAXParser();
							reader = parser.getXMLReader();
						}
					}
					// set errorHandler of the created reader
					reader.setErrorHandler(this);
					// setup the SAXSource for input in the Transformer
					SAXSource source = new SAXSource(reader, new InputSource(bis));
					// set encoding of input source if specified
					if (this.encoding_in != null) {
						source.getInputSource().setEncoding(this.encoding_in);
					}
					if (this.systemID != null) {
						source.setSystemId(this.systemID);
					}
					// setup the outputstream and transformation result
					BufferedWriter bw = getOutputWriter(outputStream, encoding_out);
					try {
						// Result result; made this a class variable in order to write
						// multiple output files
						if (outputFormat != null) {
							/*
							 * output is in edi/flat format
							 */
							if (debug) {
								debugStream.println("Setting up xmledisaxhandler.");
							}
							/*
							 * XMLEDISaxHandler
							 */
							saxHandler = new XMLEDISaxHandler(outFormat, bw);
							saxHandler.setDebug(debug);
							saxHandler.setDebugStream(debugStream);
							saxHandler.setErrorHandler(this);
							saxHandler.createEscapeReferences();
							result = new SAXResult(saxHandler);
						} else {
							/*
							 * output is in other format
							 */
							result = new StreamResult(bw);
						}
						TransformerFactory stf = getTransformerFactory();
						// setting features...
						try {
							stf.setAttribute("http://xml.apache.org/xalan/features/incremental",
									Boolean.valueOf(this.incrementalOutput));
							if (this.incrementalOutput && debug) {
								debugStream.println(
										"Incremental feature set: Produce output incrementally, rather than waiting to finish parsing the input before generating any output");
							}
						} catch (IllegalArgumentException iae) {
							if (debug) {
								debugStream.println("Incremental feature not supported.");
							}
						}
						// create the transformer and do the transformation
						Transformer transformer;
						if (stylesheet != null || styleSheetSS != null) {
							if (debug) {
								debugStream.println("Setting up transformer on stylesheet level.");
							}
							StreamSource ss;
							if (styleSheetSS != null) {
								ss = styleSheetSS;
							} else {
								ss = new StreamSource(new StringReader(stylesheet.getContent("UTF-8")));
							}
							transformer = stf.newTransformer(ss);
							// set optional transformer parameters
							transformer.clearParameters();
							// put this instance in transformer parameters in order
							// be able to retrieve it in xslt sheets...but only
							// if non custom transformerfactory was specified
							if (transformerFactory == null) {
								transformer.setParameter(TRANSF_FEATURE_ANYC_INSTANCE, this);
							}
							Iterator<String> itps = transformParams.keySet().iterator();
							while (itps.hasNext()) {
								Object key = itps.next();
								Object value = transformParams.get(key);
								if (key instanceof String && value instanceof String) {
									transformer.setParameter(key.toString(), value.toString());
									if (debug) {
										debugStream.println(key + "=" + value);
									}
								}
							}
						} else {
							if (debug) {
								debugStream.println("Setting up normal transformer.");
							}
							transformer = stf.newTransformer();
						}
						transformer.setErrorListener(this);
						setTransformerOutputProperty(transformer, OutputKeys.METHOD, "xml");

						if (encoding_out != null && !"".equalsIgnoreCase(encoding_out)) {
							setTransformerOutputProperty(transformer, OutputKeys.ENCODING, encoding_out);
						}
						if (debug) {
							debugStream.println("Starting conversion.");
						}
						transformer.transform(source, result);
						if (debug) {
							debugStream.println("Ending conversion.");
						}
						bw.flush();
					} finally {
						bw.close();
					}
				} finally {
					bis.close();
				}
			} catch (TransformerConfigurationException tce) {
				// Error generated by the parser
				hasErrors = true;
				// errorMsg.append("Transformer Factory error:" + tce);
				addError(tce);
				// Use the contained exception, if any
				if (debug) {
					Throwable x = tce;
					if (tce.getException() != null) {
						x = tce.getException();
					}
					x.printStackTrace(debugStream);
				}
			} catch (TransformerException te) {
				// Error generated by the parser
				hasErrors = true;
				// errorMsg.append("Transformation error:" + te);
				addError(te);
				// Use the contained exception, if any
				if (debug) {
					Throwable x = te;
					if (te.getException() != null) {
						x = te.getException();
					}
					x.printStackTrace(debugStream);
				}
			} catch (SAXException sxe) {
				// Error generated by this application
				// (or a parser-initialization error)
				hasErrors = true;
				// errorMsg.append("SAXException:" + sxe);
				addError(sxe);
				if (debug) {
					Exception x = sxe;
					if (sxe.getException() != null) {
						x = sxe.getException();
					}
					x.printStackTrace(debugStream);
				}
			} catch (ParserConfigurationException pce) {
				// Parser with specified options can't be built
				hasErrors = true;
				// errorMsg.append("ParserConfigurationException:" + pce);
				addError(pce);
				if (debug) {
					pce.printStackTrace(debugStream);
				}
			} catch (IOException ioe) {
				// I/O error
				hasErrors = true;
				// errorMsg.append(ioe);
				addError(ioe);
				if (debug) {
					ioe.printStackTrace(debugStream);
				}
			} catch (Exception e) {
				hasErrors = true;
				// errorMsg.append(e);
				addError(e);
				if (debug) {
					e.printStackTrace(debugStream);
				}
			}
		} finally {
			if (debugStream != null) {
				try {
					try {
						debugStream.flush();
					} finally {
						if (debugStream != System.err) {
							debugStream.close();
						}
					}
				} catch (Exception e) {
					// ignore ??
				}
			}
		}
		return hasErrors;
	}

}
