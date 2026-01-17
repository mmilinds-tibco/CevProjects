package com.ceva.eai.bwce.generic.cfw.utils.xmlio;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.xml.namespace.QName;
import javax.xml.stream.XMLInputFactory;
import javax.xml.xpath.XPathFunction;
import javax.xml.xpath.XPathFunctionException;
import javax.xml.xpath.XPathFunctionResolver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.NodeItem;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.NodeType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.XMLDog;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.EvaluationListener;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Expression;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.InstantEvaluationListener;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sax.SAXUtil;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.DOMBuilder;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.stax.STAXXMLReader;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.xml.DefaultNamespaceContext;

@SuppressWarnings("rawtypes")
public class XmlDogFragmentExtractor {

	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	protected boolean silent = false;
	protected boolean createDOM = false;
	protected boolean useQNames = true;
	protected boolean useSTAX = false;
	private XMLInputFactory staxXmlInputfactory;

	public void setStaxXmlInputfactory(XMLInputFactory staxXmlInputfactory) {
		this.staxXmlInputfactory = staxXmlInputfactory;
	}

	public XMLInputFactory getStaxXmlInputfactory() {
		return staxXmlInputfactory;
	}

	/**
	 * Creates a new instance of SimpleXPathExtractor
	 */
	public XmlDogFragmentExtractor() {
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

	public void setUseSTAX(boolean useSTAX) {
		this.useSTAX = useSTAX;
	}

	public boolean useSTAX() {
		return useSTAX;
	}

	public boolean isCreateDOM() {
		return createDOM;
	}

	public void setCreateDOM(boolean createDOM) {
		this.createDOM = createDOM;
	}

	static public class FunctionResolver implements XPathFunctionResolver {

		private final XPathFunction DEFAULT = new XPathFunction() {
			@Override
			public Object evaluate(List args) throws XPathFunctionException {
				if (args.size() != 2) {
					throw new XPathFunctionException("Expected 2 arguments");
				}
				Object result;
				Object deflt = args.get(1);
				if (args.get(0) == null || args.get(0).toString().length() == 0) {
					result = deflt;
				} else {
					result = args.get(0);
				}

				return result;
			}
		};
		private final XPathFunction IFTHENELSE = new XPathFunction() {
			@Override
			public Object evaluate(List args) throws XPathFunctionException {
				if (args.size() != 3) {
					throw new XPathFunctionException("Expected 3 arguments");
				}
				Object result;
				Object fi = args.get(0);
				Object then = args.get(1);
				Object elseif = args.get(2);
				if ("true".equalsIgnoreCase(fi.toString())) {
					result = then;
				} else {
					result = elseif;
				}
				return result;
			}
		};
		private final XPathFunction MATCHREGEXP = new XPathFunction() {
			@Override
			public Object evaluate(List args) throws XPathFunctionException {
				if (args.size() != 2) {
					throw new XPathFunctionException("Expected 2 arguments");
				}
				Boolean result;
				Object value = args.get(0);
				Object regexp = args.get(1);
				Pattern pattern = Pattern.compile(regexp.toString());
				Matcher matcher = pattern.matcher(value.toString());
				result = matcher.matches();
				return result;
			}
		};
		private final XPathFunction CURRENTDATETIME = new XPathFunction() {
			@Override
			public Object evaluate(List args) throws XPathFunctionException {
				String result;
				String format = "yyyy-MM-dd'T'HH:mm:ss.SSS";
				if (args.size() > 0) {
					String dformat = args.get(0).toString();
					if (dformat.length() > 0) {
						format = dformat;
					}
				}
				SimpleDateFormat sdf = new SimpleDateFormat(format);
				result = sdf.format(new Date());
				return result;
			}
		};
        private final XPathFunction TIMESTAMP = new XPathFunction() {
            @Override
            public Object evaluate(List args) throws XPathFunctionException {
                return System.currentTimeMillis();
            }
        };		
		private final XPathFunction FORMATDATETIME = new XPathFunction() {
			@Override
			public Object evaluate(List args) throws XPathFunctionException {
				String result;
				if (args.size() != 2) {
					throw new XPathFunctionException("Expected 2 arguments");
				}
				try {
					String format = args.get(0).toString();
					String dateTime = args.get(1).toString().trim();
					if (dateTime.length() == 10) {
						format = "yyyy-MM-dd";
					} else if (dateTime.length() == 19) {
						format = "yyyy-MM-dd'T'HH:mm:ss";
					} else if (dateTime.length() == 23) {
						format = "yyyy-MM-dd'T'HH:mm:ss.SSS";
					} else if (dateTime.length() > 23) {
						String[] dateStrA = dateTime.split("\\+");
						dateTime = dateStrA[0] + "+" + dateStrA[1].replaceAll(":", "");
					}
					SimpleDateFormat sdf = new SimpleDateFormat(format);
					Date date = sdf.parse(dateTime);
					sdf.applyPattern(format);
					result = sdf.format(date);
				} catch (Exception e) {
					throw new XPathFunctionException(e);
				}
				return result;
			}
		};
		private final XPathFunction VALUEIN = new XPathFunction() {
			@Override
			public Object evaluate(List args) throws XPathFunctionException {
				Boolean match = Boolean.FALSE;
				if (args.size() != 3) {
					throw new XPathFunctionException("Expected 3 arguments");
				}
				String value = args.get(0).toString();
				String list = args.get(1).toString();
				String delim = args.get(2).toString();
				String[] listArray = list.split(delim);
				for (String listItem : listArray) {
					if (value.equals(listItem)) {
						match = true;
						break;
					}
				}
				return match;
			}
		};

		@Override
		public XPathFunction resolveFunction(QName functionName, int arity) {
			if (functionName.equals(new QName("http://ceva/extract/functions", "default"))) {
				return DEFAULT;
			} else if (functionName.equals(new QName("http://ceva/extract/functions", "if"))) {
				return IFTHENELSE;
			} else if (functionName.equals(new QName("http://ceva/extract/functions", "match"))) {
				return MATCHREGEXP;
            } else if (functionName.equals(new QName("http://ceva/extract/functions", "timestamp"))) {
                return TIMESTAMP;				
			} else if (functionName.equals(new QName("http://ceva/extract/functions", "current-dateTime"))) {
				return CURRENTDATETIME;
			} else if (functionName.equals(new QName("http://ceva/extract/functions", "format-dateTime"))) {
				return FORMATDATETIME;
			} else if (functionName.equals(new QName("http://ceva/extract/functions", "valueIn"))) {
				return VALUEIN;
			} else {
				return null;
			}
		}
	}

	public Map<String, Object> extract(String source, String encoding, List<ExtractExpression> expressionList)
			throws Exception {
		Map<String, Object> result = null;
		Reader reader = new BufferedReader(new InputStreamReader(new FileInputStream(source), encoding));
		try {
			result = extract(reader, expressionList);
		} finally {
			reader.close();
		}
		return result;
	}

	public Map<String, Object> extract(String data, List<ExtractExpression> expressionList) throws Exception {
		Map<String, Object> result = null;
		Reader reader = new BufferedReader(new StringReader(data));
		try {
			result = extract(reader, expressionList);
		} finally {
			reader.close();
		}
		return result;
	}

	protected class NameDefault {

		private final static char RETURN_ALL = 'R';
		private final static char APPEND = 'A';
		private final static char STOP_ON_FIRST = 'S';
		private String name;
		private String defaultVal;
		private String[] options;
		private boolean returnAll = false;
		private boolean append = false;
		private boolean stopOnFirst = false;
		private char appendDelimiter = '|';

		private void parse_optionsArray(String... options) {
			if (options != null && options.length > 0) {
				for (String opt : options) {
					parse_options(opt);
				}
			}
		}

		private void parse_options(String options) {
			for (int i = 0; i < options.length(); i++) {
				switch (options.charAt(i)) {
				case STOP_ON_FIRST:
					stopOnFirst = true;
					break;
				case RETURN_ALL:
					returnAll = true;
					break;
				case APPEND:
					append = true;
					if (i < options.length() - 1) {
						appendDelimiter = options.charAt(++i);

					}
					break;
				default:
					throw new RuntimeException("No valid parameter " + options.charAt(i));
				}
			}
		}

		public NameDefault(String name, String defaultVal, String... options) {
			this.name = name;
			this.defaultVal = defaultVal;
			this.options = options;
			this.parse_optionsArray(options);
		}

		public String getDefaultVal() {
			return defaultVal;
		}

		public String getName() {
			return name;
		}

		public String[] getOptions() {
			return options;
		}

		public boolean isAppend() {
			return append;
		}

		public boolean isReturnAll() {
			return returnAll;
		}

		public char getAppendDelimiter() {
			return appendDelimiter;
		}

		public boolean isStopOnFirst() {
			return stopOnFirst;
		}
	}

	public Map<String, Object> extract(Reader reader, List<ExtractExpression> expressionList) throws Exception {
		final Map<Expression, NameDefault> expressionMap = new HashMap<>();
		final Map<NameDefault, Object> resultMap = new HashMap<>();

		final DefaultNamespaceContext nsContext = new DefaultNamespaceContext();
		nsContext.declarePrefix("", "*");
		nsContext.declarePrefix("fn", "http://ceva/extract/functions");
		final XMLDog dog = new XMLDog(nsContext, null, new FunctionResolver());
		dog.setAllowDefaultPrefixMapping(true);
		for (ExtractExpression xexp : expressionList) {
			Expression exp = dog.addXPath(xexp.getExpression());
			String[] options = new String[] { "" };
			if (xexp.getOption() != null && xexp.getOption().length > 0) {
				options = xexp.getOption();
			}
			String dflt = "";
			if (xexp.getDefaultResult() != null && xexp.getDefaultResult().length() > 0) {
				dflt = xexp.getDefaultResult();
			}

			NameDefault nameDefault = new NameDefault(xexp.getName(), dflt, options);
			expressionMap.put(exp, nameDefault);
		}

		XMLReader xmlreader;
		if (useSTAX) {
			if (staxXmlInputfactory != null) {
				xmlreader = new STAXXMLReader(staxXmlInputfactory);
			} else {
				xmlreader = new STAXXMLReader();
			}
		} else {
			xmlreader = SAXUtil.newSAXFactory(true, false, false).newSAXParser().getXMLReader();
		}
		xmlreader.setEntityResolver(new EntityResolver() {
			@Override
			public InputSource resolveEntity(String publicId, String systemId) throws SAXException, IOException {
				return new org.xml.sax.InputSource(new java.io.StringReader(""));
			}
		});
		Event event = dog.createEvent();
		if (createDOM) {
			event.setXMLBuilder(new DOMBuilder());
		}
		EvaluationListener listener;

		listener = new InstantEvaluationListener() {
			@Override
			public void onNodeHit(Expression expression, NodeItem nodeItem) {
				String value;
				switch (nodeItem.type) {
				case NodeType.ELEMENT:
					//if ((nodeItem.xml != null && nodeItem.xmlBuilt)) {
					//	System.out.println(nodeItem.xml.getClass());
					//	value = nodeItem.xml.toString();
					//} else {
						value = nodeItem.toString();
					//}
					break;
				default:
					value = nodeItem.value;
					break;
				}
				evaluateResult(expression, value);
			}

			@Override
			public void finishedNodeSet(Expression expression) {
				// ignore
			}

			@Override
			public void onResult(Expression expression, Object result) {
				evaluateResult(expression, result);
			}

			@SuppressWarnings("unchecked")
			private void evaluateResult(Expression expression, Object value) {
				NameDefault nameDefault = expressionMap.get(expression);
				if (value == null || value.toString().length() == 0) {
					value = nameDefault.getDefaultVal();
				}
				if (nameDefault.isReturnAll() || nameDefault.isAppend()) {
					HashSet<Object> values;
					if (resultMap.containsKey(nameDefault)) {
						values = (HashSet<Object>) resultMap.get(nameDefault);
					} else {
						values = new HashSet<Object>();
					}
					values.add(value.toString());
					resultMap.put(nameDefault, values);
				} else {
                    if (!resultMap.containsKey(nameDefault) || !nameDefault.isStopOnFirst()) {
                        resultMap.put(nameDefault, value);
                    }
				}
			}
		};

		event.setListener(listener);
		try {
			dog.sniff(event, new InputSource(reader), xmlreader);
		} catch (Exception e) {
			if (silent) {
				logger.warn("Error occurred during extraction:" + e, e);
			} else {
				throw e;
			}
		}

		Map<String, Object> returnMap = new HashMap<String, Object>();
		for (Map.Entry<Expression, NameDefault> entry : expressionMap.entrySet()) {
			NameDefault ndefault = entry.getValue();
			Object val = resultMap.get(ndefault);
			if (val == null && ndefault.getDefaultVal() != null) {
				val = ndefault.getDefaultVal();
			} else if (ndefault.isAppend() && val instanceof Set) {
				StringBuilder sb = new StringBuilder();
				Set vals = (Set) val;
				Iterator it = vals.iterator();
				while (it.hasNext()) {
					Object obj = it.next();
					sb.append(obj.toString());
					if (it.hasNext()) {
						sb.append(ndefault.getAppendDelimiter());
					}
				}
				val = sb.toString();
			}
			returnMap.put(ndefault.getName(), val);
		}

		return returnMap;
	}

}
