package com.ceva.eai.bwce.generic.cfw.scripting;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.jexl3.JexlBuilder;
import org.apache.commons.jexl3.JexlContext;
import org.apache.commons.jexl3.JexlEngine;
import org.apache.commons.jexl3.JexlExpression;
import org.apache.commons.jexl3.MapContext;
import org.apache.commons.jxpath.JXPathContext;

import com.ceva.eai.bwce.generic.cfw.businessrules.extractor.BusinessRuleFunctionResolver;
import com.ceva.eai.bwce.generic.cfw.http.uritemplate.URITemplateUtility;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateExceptionHandler;

public class ScriptFunctionFactory {
	
	/**
	 * Compiles an expression that accepts a value and DocumentPropertySet context
	 * 
	 * @param expr   the expression to compile
	 * @param engine the script engine to use (jexl, jxpath)
	 * @return BiFunction that takes value and DocumentPropertySet context
	 * @throws Exception if compilation fails
	 */
	static public BiFunction<String, Map<String, Object>, String> compile(String expr, String engine) throws Exception {
		if (expr == null || expr.trim().isEmpty()) {
			return null;
		}

		BiFunction<String, Map<String, Object>, String> func = null;
		if (engine != null) {
			switch (engine) {
			case "jexl":
				func = new JExlFunction(expr);
				break;
			case "mregexp":
				func = new RegexMatchingFunction(expr);
				break;
			case "sregexp":
				func = new RegexSubstitutionFunction(expr);
				break;			
			case "stemplate":
				func = new SimpleTemplateFunction(expr);
				break;
			case "ftemplate":
				func = new FreemarkerTemplateFunction(expr);
				break;
			case "jxpath":
			default:
				func = new JXPathFunction(expr);
				break;
			}
		}
		if (func == null) {
			func = new JXPathFunction(expr);
		}
		return func;
	}	

	static private class RegexMatchingFunction implements BiFunction<String, Map<String,Object>, String> {
		private final Pattern pattern;

		/**
		 * Constructs a RegexFunction that performs value.replaceAll(regex, replacement)
		 *
		 * @param regex       the regular expression to match
		 * @param replacement the replacement string
		 */
		public RegexMatchingFunction(String regex) {
			this.pattern = Pattern.compile(regex);
		}

		@Override
		public String apply(String value, Map<String,Object> properties) {
			if (value == null)
				return null;
			Matcher matcher = pattern.matcher(value);
			return Boolean.toString(matcher.matches());
			// return matcher.replaceAll(replacement);
		}
	}

	static private class RegexSubstitutionFunction implements BiFunction<String, Map<String,Object>, String> {
		private final Pattern pattern;
		private final String replacement;
		private final boolean global;

		public RegexSubstitutionFunction(String replaceScript) {
			// Supports format: s/pattern/replacement/gi
			if (!replaceScript.startsWith("s")) {
				throw new IllegalArgumentException("Expected script to start with 's'");
			}

			char delimiter = replaceScript.charAt(1);
			String[] parts = replaceScript.substring(2).split(Pattern.quote(String.valueOf(delimiter)), -1);

			if (parts.length < 3) {
				throw new IllegalArgumentException("Invalid substitution format: " + replaceScript);
			}

			String regex = parts[0];
			String replacement = parts[1];
			String options = parts.length > 2 ? parts[2] : "";

			int flags = 0;
			boolean global = false;

			for (char option : options.toCharArray()) {
				switch (option) {
				case 'i':
					flags |= Pattern.CASE_INSENSITIVE;
					break;
				case 'm':
					flags |= Pattern.MULTILINE;
					break;
				case 'g':
					global = true;
					break;
				default:
					throw new IllegalArgumentException("Unsupported flag: " + option);
				}
			}

			this.pattern = Pattern.compile(regex, flags);
			this.replacement = replacement;
			this.global = global;
		}

		@Override
		public String apply(String input, Map<String,Object> properties) {
			if (input == null)
				return null;
			Matcher matcher = pattern.matcher(input);
			if (global) {
				return matcher.replaceAll(replacement);
			} else {
				return matcher.replaceFirst(replacement);
			}
		}
	}
	
	/**
	 * JEXL function that accepts value and DocumentPropertySet context
	 */
	static private class JExlFunction implements BiFunction<String, Map<String,Object>, String> {
		private final JexlExpression expression;
		private final JexlEngine engine;

		public JExlFunction(String expr) {
			this.engine = new JexlBuilder().create();
			this.expression = engine.createExpression(expr);
		}

		@Override
		public String apply(String value, Map<String,Object> properties) {
			JexlContext context = new MapContext();
			context.set("value", value);
			
			// Add all properties to context
			if (properties != null) {
				for (Map.Entry<String, Object> entry : properties.entrySet()) {
					context.set(entry.getKey(), entry.getValue());
				}
				// Also add the full properties object
				context.set("properties", properties);
			}
			
			Object result = expression.evaluate(context);
			return result != null ? result.toString() : null;
		}
	}

	/**
	 * JXPath function that accepts value and DocumentPropertySet context
	 */
	static private class JXPathFunction implements BiFunction<String, Map<String,Object>, String> {

		private final String expression;

		public JXPathFunction(String expression) {
			this.expression = expression;
		}

		@Override
		public String apply(String value, Map<String,Object> properties) {
			try {
				JXPathContext ctx = JXPathContext.newContext(null);
				ctx.setFunctions(BusinessRuleFunctionResolver.getXPathFunctionLibrary());
				ctx.getVariables().declareVariable("value", value);
				
				// Add all properties to context
				if (properties != null) {
					for (Map.Entry<String, Object> entry : properties.entrySet()) {
						ctx.getVariables().declareVariable(entry.getKey(), entry.getValue());
					}
					// Also add the full properties object
					ctx.getVariables().declareVariable("properties", properties);
				}

				Object result = ctx.getValue(expression);
				return result != null ? result.toString() : null;
			} catch (Exception e) {
				throw new RuntimeException("JXPath evaluation failed: " + expression, e);
			}
		}
	}
	
	static private class SimpleTemplateFunction implements BiFunction<String, Map<String,Object>, String> {

		private final String expression;

		public SimpleTemplateFunction(String expression) {
			this.expression = expression;
		}

		@Override
		public String apply(String value, Map<String,Object> properties) {
			try {
				Map<String,Object> contextMap =  new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
				contextMap.putAll(properties);
				contextMap.put("value", value);				
				return URITemplateUtility.renderURITemplate(expression, contextMap);
			} catch (Exception e) {
				throw new RuntimeException("Simple template evaluation failed: " + expression, e);
			}
		}
	}	
	
	static private class FreemarkerTemplateFunction implements BiFunction<String, Map<String, Object>, String> {
	    private final String expression;
	    private static final Configuration FREEMARKER_CFG;

	    static {
	        FREEMARKER_CFG = new Configuration(Configuration.VERSION_2_3_33);
	        FREEMARKER_CFG.setDefaultEncoding("UTF-8");
	        FREEMARKER_CFG.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
	        FREEMARKER_CFG.setLogTemplateExceptions(false);
	        FREEMARKER_CFG.setWrapUncheckedExceptions(true);
	    }

	    public FreemarkerTemplateFunction(String expression) {
	        this.expression = expression;
	    }

	    @Override
	    public String apply(String value, Map<String, Object> properties) {
	        try {
	            // Case-insensitive context map
	            Map<String, Object> contextMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
	            contextMap.putAll(properties);
	            contextMap.put("value", value);

	            // Create and process template
	            Template template = new Template("inline", new StringReader(expression), FREEMARKER_CFG);
	            StringWriter writer = new StringWriter();
	            template.process(contextMap, writer);
	            return writer.toString();

	        } catch (Exception e) {
	            throw new RuntimeException("Freemarker template evaluation failed: " + expression, e);
	        }
	    }
	}	


//	public static void main(String[] args) throws Exception {
//		System.out.println(ScriptFunctionFactory.compile("fnc:uppercase(concat($value, '123'))", "jxpath").apply("test", Collections.emptyMap()));
//		System.out.println(ScriptFunctionFactory.compile("[Tt].*", "mregexp").apply("Test",Collections.emptyMap()));
//		System.out.println(ScriptFunctionFactory.compile("{value}_{myfield}_{UUID}", "stemplate").apply("val",Map.of("myfield", "test")));
//
//	}

}