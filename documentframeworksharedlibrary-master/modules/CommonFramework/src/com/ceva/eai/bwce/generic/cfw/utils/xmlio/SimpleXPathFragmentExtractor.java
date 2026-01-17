package com.ceva.eai.bwce.generic.cfw.utils.xmlio;

import java.io.IOException;
import java.io.Reader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.InputSource;
import org.xml.sax.helpers.AttributesImpl;

import com.ceva.eai.bwce.generic.cfw.utils.xmlio.in.SimpleImportHandler;
import com.ceva.eai.bwce.generic.cfw.utils.xmlio.in.SimpleImporter;
import com.ceva.eai.bwce.generic.cfw.utils.xmlio.in.SimplePath;
import com.ceva.eai.bwce.generic.cfw.utils.xmlio.out.XMLWriter;

public class SimpleXPathFragmentExtractor {

	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	protected boolean silent = false;
	protected boolean useQNames = true;

	/**
	 * Creates a new instance of SimpleXPathExtractor
	 */
	public SimpleXPathFragmentExtractor() {
	}

	public void setNamespaceAware(boolean aware) {
		useQNames = aware;
	}

	public boolean getNamespaceAware() {
		return useQNames;
	}

	public void setSilent(boolean silent) {
		this.silent = silent;
	}

	public boolean getSilent() {
		return silent;
	}

	private class ExtractHandler implements SimpleImportHandler {

		private final List<ExtractXPathExpression> expressions = new ArrayList<>();
		private boolean namespaceAware = true;
		private boolean silent = false;
		private String currentData;
		private final AttributesImpl namespaces = new AttributesImpl();

		private class ExtractXPathExpression {

			static final public int SUM = 0;
			static final public int COUNT = 1;
			static final public int FRAG = 2;
			static final public int DATA = 3;
			static final public int NAME = 4;
			private int type;
			private String name;
			private String path;
			private boolean isRegexp = false;
			private Pattern pattern;
			private String defaultValue = "";
			private double doubleVal = 0;
			private long longVal = 0;
			private final StringWriter fragVal = new StringWriter();
			private final XMLWriter out = new XMLWriter(fragVal);
			private boolean valueWritten = false;

			public ExtractXPathExpression() {
			}

			public boolean matchesRegexp(String matchPath) {
				boolean result;
				if (pattern == null) {
					pattern = Pattern.compile(path);
				}
				Matcher matcher = pattern.matcher(SimplePath.stripEndingSlash(matchPath));
				result = matcher.matches();
				return result;
			}

			public boolean matches(SimplePath spath) {
				boolean result;
				if (type == FRAG || type == DATA) {
					if (isRegexp || path.indexOf('*') >= 0 || path.indexOf('+') >= 0 || path.indexOf('^') >= 0 || path.indexOf('$') >= 0) {
						result = matchesRegexp(spath.toString());
					} else {
						result = SimplePath.stripEndingSlash(spath.toString()).contains(SimplePath.stripEndingSlash(path));
					}
				} else {
					if (isRegexp || path.indexOf('*') >= 0 || path.indexOf('+') >= 0 || path.indexOf('^') >= 0 || path.indexOf('$') >= 0) {
						result = matchesRegexp(spath.toString());
					} else {
						result = spath.matches(this.path);
					}
				}
				return result;
			}

			public String value() {
				String val = "";
				switch (type) {
				case ExtractXPathExpression.FRAG:
				case ExtractXPathExpression.DATA:
				case ExtractXPathExpression.NAME:
					val = fragVal.toString();
					if ("".equals(val)) {
						val = defaultValue;
					}
					break;
				case ExtractXPathExpression.COUNT:
					val = Long.toString(longVal);
					break;
				case ExtractXPathExpression.SUM:
					val = Double.toString(doubleVal);
					break;
				default:
					break;
				}
				return val;
			}
		}

		private boolean containsOptions(String name, ExtractExpression expr) {
			boolean result = false;
			if (expr.getOption() != null) {
				for (String opt : expr.getOption()) {
					if (name.equalsIgnoreCase(opt)) {
						result = true;
						break;
					}
				}
			}
			return result;
		}

		public ExtractHandler(List<ExtractExpression> expressionList, boolean nameSpaceAware, boolean silent) {
			this.namespaceAware = nameSpaceAware;
			this.silent = silent;
			for (ExtractExpression xtrExpr : expressionList) {
				String name = xtrExpr.getName();
				String path = xtrExpr.getExpression();
				ExtractXPathExpression xpathExpr = new ExtractXPathExpression();
				xpathExpr.name = name;
				xpathExpr.isRegexp = containsOptions("regexp", xtrExpr);
				if (xtrExpr.getDefaultResult()!=null) {
					xpathExpr.defaultValue = xtrExpr.getDefaultResult();
				}
				if (path.startsWith("sum(")) {
					xpathExpr.type = ExtractXPathExpression.SUM;
					path = path.substring(4).replaceAll("\\)", "");
				} else if (path.startsWith("count(")) {
					xpathExpr.type = ExtractXPathExpression.COUNT;
					path = path.substring(6).replaceAll("\\)", "");
				} else if (path.contains("/text()")) {
					xpathExpr.type = ExtractXPathExpression.DATA;
					path = path.replaceAll("/text\\(\\)", "");
				} else if (path.contains("/name()")) {
					xpathExpr.type = ExtractXPathExpression.NAME;
					path = path.replaceAll("/name\\(\\)", "");
				} else {
					xpathExpr.type = ExtractXPathExpression.FRAG;
				}
				xpathExpr.path = path;
				logger.debug("name: " + xpathExpr.name + " path:" + xpathExpr.path + " default:" + xpathExpr.defaultValue + " regexp:" + xpathExpr.isRegexp);
			}
		}

		@Override
		public void startDocument() {
		}

		@Override
		public void endDocument() {
		}

		@Override
		public void cData(SimplePath path, String cdata) {
			currentData = cdata;
		}

		public void getNamespaces(AttributesImpl attributes) {
			if (attributes != null) {
				for (int i = 0; i < attributes.getLength(); i++) {
					if (attributes.getQName(i).contains("xmlns")) {
						namespaces.addAttribute(attributes.getURI(i), attributes.getLocalName(i), attributes.getQName(i), attributes.getType(i), attributes.getValue(i));
					}
				}
			}
		}

		public AttributesImpl addAttributes(AttributesImpl in, AttributesImpl add) {
			if (in != null && add != null) {
				for (int i = 0; i < add.getLength(); i++) {
					in.addAttribute(add.getURI(i), add.getLocalName(i), add.getQName(i), add.getType(i), add.getValue(i));
					// System.out.println("added" + in.getValue(i));
				}
			}
			return in;
		}

		@Override
		public void startElement(SimplePath path, String name, AttributesImpl attributes, String leadingCDdata) {
			if (namespaceAware) {
				getNamespaces(attributes);
			}
			// System.out.println(path);
			for (ExtractXPathExpression expression : expressions) {
				try {
					ExtractXPathExpression exp = expression;
					if (exp.matches(path)) {
						switch (exp.type) {
						case ExtractXPathExpression.FRAG:
							try {
								if (path.matches(exp.path)) {
									addAttributes(attributes, namespaces);
								}
								exp.out.writeStartTag(XMLWriter.createStartTag(name, attributes), false);
								if (leadingCDdata != null) {
									exp.out.writeCData(leadingCDdata);
								}
							} catch (IOException ioe) {
								throw new RuntimeException(ioe);
							}
							break;
						case ExtractXPathExpression.DATA:
							try {
								if (leadingCDdata != null) {
									exp.out.writeCData(leadingCDdata);
								}
							} catch (IOException ioe) {
								throw new RuntimeException(ioe);
							}
							break;
						case ExtractXPathExpression.NAME:
							try {
								exp.out.writeCData(name);
							} catch (IOException ioe) {
								throw new RuntimeException(ioe);
							}
							break;
						default:
							break;
						}

					}
				} catch (Throwable t) {
					if (!silent) {
						throw new RuntimeException(t);
					} else {
						logger.debug("Error in startElement:" + t, t);
					}
				}
			}
		}

		@Override
		public void endElement(SimplePath path, String name) {
			boolean hasMatches = false;
			for (ExtractXPathExpression expression : expressions) {
				try {
					ExtractXPathExpression exp = expression;
					if (exp.matches(path)) {
						switch (exp.type) {
						case ExtractXPathExpression.FRAG:
							try {
								exp.out.writeCData(currentData);
								hasMatches = true;
								exp.out.writeEndTag(XMLWriter.createEndTag(name));
							} catch (IOException ioe) {
								throw new RuntimeException(ioe);
							}
							break;
						case ExtractXPathExpression.DATA:
							try {
								if (!exp.valueWritten) {
									exp.out.writeCData(currentData);
								}
								exp.valueWritten = true;
								hasMatches = true;
							} catch (IOException ioe) {
								throw new RuntimeException(ioe);
							}
							break;
						case ExtractXPathExpression.COUNT:
							exp.longVal = exp.longVal + 1;
							break;
						case ExtractXPathExpression.SUM:
							exp.doubleVal = exp.doubleVal + Double.parseDouble(currentData);
							hasMatches = true;
							break;
						default:
							break;
						}
					}
				} catch (Throwable t) {
					if (!silent) {
						throw new RuntimeException(t);
					} else {
						logger.debug("Error in endElement:" + t, t);
					}
				}
			}
			if (hasMatches) {
				currentData = "";
			}
		}

		public Map<String, Object> getValues() {
			Map<String, Object> values = new TreeMap<>();
			for (ExtractXPathExpression exp : expressions) {
				values.put(exp.name, exp.value());
			}
			return values;
		}
	}

	public Map<String, Object> extract(Reader reader, List<ExtractExpression> expressionList) throws Exception {
		SimpleImporter importer = new SimpleImporter();
		ExtractHandler extractHandler = new ExtractHandler(expressionList, useQNames, silent);
		try {
			importer.addSimpleImportHandler(extractHandler);
			importer.setIncludeLeadingCDataIntoStartElementCallback(false);
			importer.setTrimContent(true);
			importer.setZeroLengthIsNull(true);
			importer.setMakeCopy(false);
			importer.setFullDebugMode(false);
			importer.setValidating(false);
			importer.setLoadExternal(false);
			importer.setFailOnErr(!silent);
			importer.setFailOnFatal(!silent);
			importer.setFailOnWarn(false);
			importer.setUseQName(useQNames);
			importer.parse(new InputSource(reader));
		} catch (Exception e) {
			if (!silent) {
				throw e;
			} else {
				logger.debug("Error during extract:" + e, e);
			}
		}
		return extractHandler.getValues();
	}

}
