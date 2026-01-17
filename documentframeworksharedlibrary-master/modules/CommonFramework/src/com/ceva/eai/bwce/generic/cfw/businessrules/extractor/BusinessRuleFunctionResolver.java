package com.ceva.eai.bwce.generic.cfw.businessrules.extractor;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.xml.namespace.NamespaceContext;
import javax.xml.namespace.QName;
import javax.xml.xpath.XPathFunction;
import javax.xml.xpath.XPathFunctionException;
import javax.xml.xpath.XPathFunctionResolver;
import org.apache.commons.jxpath.ClassFunctions;
import org.apache.commons.jxpath.FunctionLibrary;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class BusinessRuleFunctionResolver {

	private static FunctionLibrary xpathFunctionsLibrary;
	private static XPathFunctionResolver xpathFunctionsResolver;
	private static NamespaceContext xpathFunctionsNamespaceContext;
	public final static String FUNCTIONS_NAMESPACE = "http://www.cevalogistics.com/xpath/function/ext";
	public final static String FUNCTIONS_NAMESPACE_PREFIX = "fnc";

	public static FunctionLibrary getXPathFunctionLibrary() {
		if (xpathFunctionsLibrary == null) {
			xpathFunctionsLibrary = new FunctionLibrary();
			xpathFunctionsLibrary.addFunctions(new ClassFunctions(BusinessRuleFunctions.class, FUNCTIONS_NAMESPACE_PREFIX));
		}
		return xpathFunctionsLibrary;
	}

	public static XPathFunctionResolver getXPathFunctionResolver() {
		if (xpathFunctionsResolver == null) {
			xpathFunctionsResolver = new XPathFunctionsResolver();
		}
		return xpathFunctionsResolver;
	}

	public static NamespaceContext getXPathFunctionNamespaceContext() {
		if (xpathFunctionsNamespaceContext == null) {
			xpathFunctionsNamespaceContext = new XPathFunctionsNSContext();
		}
		return xpathFunctionsNamespaceContext;
	}

	private static class XPathFunctionsNSContext implements NamespaceContext {

		@Override
		public String getNamespaceURI(String prefix) {
			if (prefix == null) {
				throw new IllegalArgumentException("The prefix cannot be null.");
			}

			if (prefix.equals(FUNCTIONS_NAMESPACE_PREFIX)) {
				return FUNCTIONS_NAMESPACE;
			} else {
				return null;
			}
		}

		@Override
		public String getPrefix(String namespace) {
			if (namespace == null) {
				throw new IllegalArgumentException("The namespace uri cannot be null.");
			}
			if (namespace.equals(FUNCTIONS_NAMESPACE)) {
				return FUNCTIONS_NAMESPACE_PREFIX;
			} else {
				return null;
			}
		}

		@Override
		public Iterator<String> getPrefixes(String namespace) {
			return Collections.emptyIterator();
		}
	}

	private static class XPathFunctionsResolver implements XPathFunctionResolver {

		private final static Map<String, XPathFunction> FUNCTION_MAP = new HashMap<>();

		private XPathFunctionsResolver() {
			registerStaticMethods();
		}

		static private void registerStaticMethods() {
			Method[] methods = BusinessRuleFunctions.class.getDeclaredMethods();
			for (Method method : methods) {
				int mod = method.getModifiers();
				if ((mod & Modifier.STATIC) != 0 && (mod & Modifier.PUBLIC) != 0) {
					String name = "{" + FUNCTIONS_NAMESPACE + "}" + method.getName();
					FUNCTION_MAP.put(name, new StaticXPathFunction(name, method));
				}
			}
		}

		@Override
		public XPathFunction resolveFunction(QName fname, int arity) {
			if (fname == null) {
				throw new NullPointerException("The function name cannot be null.");
			}
			return FUNCTION_MAP.get(fname.toString());
		}

	}

	static private class StaticXPathFunction implements XPathFunction {

		private final String name;
		private final Method method;

		private StaticXPathFunction(String name, Method method) {
			this.name = name;
			this.method = method;
		}

		private List<Object> convertParams(List<?> args) throws Exception {
			Class<?>[] expectedTypes = method.getParameterTypes();
			if (expectedTypes.length != args.size()) {
				throw new Exception(String.format("number of parameters %d given does not match %d for function %s", args.size(), expectedTypes.length, name));
			}
			List<Object> xargs = new ArrayList<>(args.size());
			for (int i = 0; i < args.size(); i++) {
				Object arg = args.get(i);
				String xarg = "";
				if (arg instanceof NodeList) {
					NodeList nl = (NodeList) arg;
					StringBuilder sb = new StringBuilder();
					for (int j = 0; j < nl.getLength(); j++) {
						sb.append(nl.item(j).getTextContent());
					}
					xarg = sb.toString();
					// xargs.add(sb.toString());
				} else if (arg instanceof Node) {
					Node n = (Node) arg;
					// xargs.add(n.getTextContent());
					xarg = n.getTextContent();
				} else if (arg != null) {
					xarg = arg.toString();
				}
				Class<?> expectedType = expectedTypes[i];
				if (expectedType == java.lang.String.class) {
					xargs.add(xarg);
				} else if (expectedType == Boolean.TYPE) {
					xargs.add(Boolean.valueOf(xarg));
				} else if (expectedType == Integer.TYPE) {
					if (arg instanceof Number) {
						xargs.add(((Number) arg).intValue());
					} else {
						xargs.add(Integer.parseInt(xarg));
					}
				} else if (expectedType == Long.TYPE) {
					if (arg instanceof Number) {
						xargs.add(((Number) arg).longValue());
					} else {
						xargs.add(Long.parseLong(xarg));
					}
				} else if (expectedType == Double.TYPE) {
					if (arg instanceof Number) {
						xargs.add(((Number) arg).doubleValue());
					} else {
						xargs.add(Double.parseDouble(xarg));
					}
				} else if (expectedType == Float.TYPE) {
					if (arg instanceof Number) {
						xargs.add(((Number) arg).floatValue());
					} else {
						xargs.add(Float.parseFloat(xarg));

					}
				} else if (expectedType == Short.TYPE) {
					if (arg instanceof Number) {
						xargs.add(((Number) arg).shortValue());
					} else {
						xargs.add(Short.valueOf(xarg));
					}
				} else if (expectedType == Byte.TYPE) {
					if (arg instanceof Number) {
						xargs.add(((Number) arg).byteValue());
					} else {
						xargs.add(Byte.parseByte(xarg));
					}
				} else if (expectedType == Character.TYPE) {
					xargs.add(xarg.charAt(0));
				}
			}
			return xargs;
		}

		@Override
		public Object evaluate(List<?> args) throws XPathFunctionException {
			try {
				List<Object> xargs = convertParams(args);
				return method.invoke(null, xargs.toArray());
			} catch (Exception e) {
				throw new XPathFunctionException(String.format("Evaluation error in function %s: %s", name, e));
			}
		}

	}
}
