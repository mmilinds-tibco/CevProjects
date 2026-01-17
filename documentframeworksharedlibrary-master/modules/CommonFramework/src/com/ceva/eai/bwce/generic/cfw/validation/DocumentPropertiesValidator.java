package com.ceva.eai.bwce.generic.cfw.validation;

import java.nio.charset.Charset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.tika.mime.MimeTypeException;
import org.apache.tika.mime.MimeTypes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.model.DocumentConstants;
import com.ceva.eai.bwce.generic.cfw.model.DocumentProperty;
import com.ceva.eai.bwce.generic.cfw.model.DocumentPropertySet;
import com.ceva.eai.bwce.generic.cfw.scripting.ScriptFunctionFactory;
import com.ceva.eai.bwce.generic.cfw.utils.xmlio.out.XMLStringWriter;
import com.ceva.eai.bwce.generic.cfw.validation.DocumentPropertiesValidator.SimpleValidator.ValidationRuleKey;

public class DocumentPropertiesValidator {
	static private Logger logger = LoggerFactory.getLogger(DocumentPropertiesValidator.class);
	static final String NAME = "[" + DocumentPropertiesValidator.class.getSimpleName() + "]";
	
	private String alias;
	
	public String getAlias() {
		return alias;
	}
	
	public DocumentPropertiesValidator withAlias(String alias) {
		this.alias = alias;
		return this;
	}
	
	public static ValidationDataSetContext createValidationContext(DocumentPropertySet<DocumentProperty> data) {
		return new ValidationDataSetContext(data);
	}

	private SimpleValidator validator;

	public interface RuleTarget {
		RuleTarget rule(ValidationRuleKey field, Predicate<ValidationPropertyContext> condition, String message);
		
		public RuleTarget required(ValidationRuleKey field, String message) ;

		public RuleTarget mimeType(ValidationRuleKey field, String message);

		public RuleTarget charset(ValidationRuleKey field, String message);

		public RuleTarget email(ValidationRuleKey field, String message);

		public RuleTarget regex(ValidationRuleKey field, String pattern, String message);

		public RuleTarget minLength(ValidationRuleKey field, int min, String message);

		public RuleTarget maxLength(ValidationRuleKey field, int max, String message);

		public RuleTarget range(ValidationRuleKey field, int min, int max, String message);

		public RuleTarget url(ValidationRuleKey field, String message);

		public RuleTarget numeric(ValidationRuleKey field, String message);

		public RuleTarget alpha(ValidationRuleKey field, String message);

		public RuleTarget alphaNumeric (ValidationRuleKey field, String message);

		public RuleTarget internetdatetime (ValidationRuleKey field, String message);

		public RuleTarget internetutcdatetime (ValidationRuleKey field, String message);
		
		public RuleTarget oneOf(ValidationRuleKey field, String message, String... validValues);
		
		public RuleTarget matchScript(ValidationRuleKey field, String message, String expression, String engine);

		public RuleTarget custom(ValidationRuleKey field, Predicate<ValidationPropertyContext> condition, String message);		
	}

	/**
	 * Ultra-simple validation framework for Java Maps and Properties Zero
	 * dependencies for core functionality, with optional configuration support
	 * Extended with conditional validation groups and external configuration
	 */

	public static DocumentPropertiesValidator instance() {
		return new DocumentPropertiesValidator();
	}
	
	public static class ValidationDataSetContext {
		private final DocumentPropertySet<DocumentProperty> data;
		private Map<String, Object> context = new HashMap<>();
		
		public DocumentPropertySet<DocumentProperty> getData() {
			return data;
		}
		
		public Map<String, Object> getContextMap() {
			return context;
		}
		
		public ValidationDataSetContext(DocumentPropertySet<DocumentProperty> data) {
			this.data = data;
		}
		
		public ValidationDataSetContext withContext(String key, Object value) {
			this.context.put(key, value);
			return this;
		}
	}
	
	public static class ValidationPropertyContext {
		private final ValidationRuleKey key;
		private final Object value;
		private final ValidationDataSetContext context;

		public ValidationPropertyContext(ValidationRuleKey key, Object value, ValidationDataSetContext context) {
            this.key = key;
            this.value = value;
			this.context = context;
		}
		public ValidationDataSetContext getContext() {
			return context;
		}
		
		public ValidationRuleKey getKey() {
			return key;
		}
				
		public Object getValue() {
			return value;
		}
				

	}

	public SimpleValidator config() {
		if (this.validator == null) {
			this.validator = new SimpleValidator();
		}
		return validator;
	}

	static public class SimpleValidator implements RuleTarget {

		private final Map<ValidationRuleKey, List<ValidationRule>> rules = new HashMap<>();
		private final Map<String, ValidationGroup> groups = new HashMap<>();

		/**
		 * Add a validation rule for a field
		 */
		@Override
		public SimpleValidator rule(ValidationRuleKey field, Predicate<ValidationPropertyContext> condition, String message) {
			rules.computeIfAbsent(field, k -> new ArrayList<>()).add(new ValidationRule(condition, message));
			return this;
		}

		/**
		 * Create a new validation group
		 */
		public ValidationGroup group(String name) {
			ValidationGroup group = new ValidationGroup(name, this);
			groups.put(name, group);
			return group;
		}

		/**
		 * Validate a Map using default rules only
		 */
		public ValidationResult validateDefault(ValidationDataSetContext data) {
			return validateByGroup(data, new String[0]);
		}

		/**
		 * Validate a Map using default rules plus specified groups
		 */
		public ValidationResult validateByGroup(ValidationDataSetContext data, String... groupNames) {
			ValidationResult result = new ValidationResult();

			// Apply default rules
			applyRules(data, rules, result);

			// Apply group rules
			for (String groupName : groupNames) {
				ValidationGroup group = groups.get(groupName);
				if (group != null && group.shouldApply(data)) {
					applyRules(data, group.getRules(), result);
				}
			}

			return result;
		}

		/**
		 * Validate a Map using conditional group evaluation
		 */
		public ValidationResult validateAll(ValidationDataSetContext data) {
			ValidationResult result = new ValidationResult();
			if (data!=null && rules!=null) {
				// Apply default rules
				applyRules(data, rules, result);

				// Apply all groups that meet their conditions
				if (groups!=null && groups.values()!=null) {
					for (ValidationGroup group : groups.values()) {
						if (group.shouldApply(data)) {
							applyRules(data, group.getRules(), result);
						}
					}
				}
			}

			return result;
		}

		private String getPropertyValue(DocumentPropertySet<DocumentProperty> data, ValidationRuleKey key) {
			DocumentProperty prop = data.findProperty(key.getName(), key.getCategory());
			String value = null;
			if (prop != null) {
				value = prop.getValue();
			}
			return value;
		}

		private void applyRules(ValidationDataSetContext data, Map<ValidationRuleKey, List<ValidationRule>> rulesToApply, ValidationResult result) {
			if (data == null || rulesToApply==null || result == null ) {
				return;
			}
			
			for (Map.Entry<ValidationRuleKey, List<ValidationRule>> entry : rulesToApply.entrySet()) {
				ValidationRuleKey field = entry.getKey();				
				String value = getPropertyValue(data.getData(), field);
				logger.debug("apply validation rules for field:{} with value:{}", field, value );
				
				ValidationPropertyContext vpc = new ValidationPropertyContext(field, value, data);
				for (ValidationRule rule : entry.getValue()) {
					if (!rule.condition.test(vpc)) {
						result.addError(field, rule.message);
					}
				}
			}
		}

		// ==================== FLUENT BUILDER METHODS ====================

		public RuleTarget required(ValidationRuleKey field, String message) {
			return RuleBuilders.required(this, field, message);
		}

		public RuleTarget email(ValidationRuleKey field, String message) {
			return RuleBuilders.email(this, field, message);
		}
		
		public RuleTarget mimeType(ValidationRuleKey field, String message) {
			return RuleBuilders.mimeType(this, field, message);
		}		

		public RuleTarget charset(ValidationRuleKey field, String message) {
			return RuleBuilders.charset(this, field, message);
		}		
		
		public RuleTarget regex(ValidationRuleKey field, String pattern, String message) {
			return RuleBuilders.regex(this, field, pattern, message);
		}

		public RuleTarget minLength(ValidationRuleKey field, int min, String message) {
			return RuleBuilders.minLength(this, field, min, message);
		}

		public RuleTarget maxLength(ValidationRuleKey field, int max, String message) {
			return RuleBuilders.maxLength(this, field, max, message);
		}

		public RuleTarget range(ValidationRuleKey field, int min, int max, String message) {
			return RuleBuilders.range(this, field, min, max, message);
		}

		public RuleTarget url(ValidationRuleKey field, String message) {
			return RuleBuilders.url(this, field, message);
		}

		public RuleTarget numeric(ValidationRuleKey field, String message) {
			return RuleBuilders.numeric(this, field, message);
		}
		
		public RuleTarget alpha(ValidationRuleKey field, String message) {
			return RuleBuilders.alpha(this, field, message);
		}

		public RuleTarget alphaNumeric (ValidationRuleKey field, String message) {
			return RuleBuilders.alphaNumeric(this, field, message);
		}	
		
		public RuleTarget internetdatetime (ValidationRuleKey field, String message) {
			return RuleBuilders.internetdatetime(this, field, message);
		}

		public RuleTarget internetutcdatetime (ValidationRuleKey field, String message) {
			return RuleBuilders.internetutcdatetime(this, field, message);				
		}

		public RuleTarget oneOf(ValidationRuleKey field, String message, String... validValues) {
			return RuleBuilders.oneOf(this, field, validValues, message);
		}
		
		@Override
		public RuleTarget matchScript(ValidationRuleKey field, String message, String expression, String engine) {
			return RuleBuilders.matchScript(this, field, message, expression, engine);
		}

		public RuleTarget custom(ValidationRuleKey field, Predicate<ValidationPropertyContext> condition, String message) {
			return RuleBuilders.custom(this, field, condition, message);
		}

		private static class RuleBuilders {
			
			public static String getOrDefaultMessage(String message, String defaultMessage) {
			    if (message != null && !message.trim().isEmpty()) {
			        return message;
			    }
			    return defaultMessage;
			}

			/* public static boolean isNull(ValidationPropertyContext value) {
				return value==null || value.getValue()==null;
			}*/
			
			public static boolean isNullOrEmpty(ValidationPropertyContext value) {
				return value==null || value.getValue()==null || Objects.toString(value.getValue()).isEmpty();
			}

			public static boolean isNotNullOrEmpty(ValidationPropertyContext value) {
				return value!=null && value.getValue()!=null && !Objects.toString(value.getValue()).trim().isEmpty();
			}

			public static RuleTarget required(RuleTarget target, ValidationRuleKey field, String message) {				
			    String finalMessage = getOrDefaultMessage(message, field + " is required");
			    return target.rule(field, value -> isNotNullOrEmpty(value), finalMessage);
			}
			
			private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
			
			public static RuleTarget email(RuleTarget target, ValidationRuleKey field, String message) {
				String finalMessage = getOrDefaultMessage(message,field  + " must be a valid email");
				return target.rule(field, value -> isNullOrEmpty(value) || EMAIL_PATTERN.matcher(Objects.toString(value.getValue())).matches(), finalMessage);
			}

			public static RuleTarget charset(RuleTarget target, ValidationRuleKey field, String message) {
				String finalMessage = getOrDefaultMessage(message,field  + " must be a valid characterset");
				return target.rule(field, value -> {
					if (isNullOrEmpty(value)) {
						return true;
					}
					try {
						String charSet = Objects.toString(value.getValue());
						return Charset.isSupported(charSet);
					} catch (Exception e) {
						return false;
					}
				}, finalMessage);				
			}
			
			public static RuleTarget mimeType(RuleTarget target, ValidationRuleKey field, String message) {
				String finalMessage = getOrDefaultMessage(message,field  + " must be a valid mimeType");
				MimeTypes allTypes = MimeTypes.getDefaultMimeTypes();
				return target.rule(field, value -> {
					if (isNullOrEmpty(value)) {
						return true;
					}
					try {
						String mimeType = Objects.toString(value.getValue());
						return allTypes.forName(mimeType)!=null;
					} catch (MimeTypeException e) {
						return false;
					}
				}, finalMessage);				
			}			
			
			public static RuleTarget regex(RuleTarget target, ValidationRuleKey field, String pattern, String message) {
				Pattern regexPattern = Pattern.compile(pattern);
				String finalMessage = getOrDefaultMessage(message,field + " format is invalid");
				return target.rule(field, value -> isNullOrEmpty(value) || regexPattern.matcher(Objects.toString(value.getValue())).matches(), finalMessage);
			}

			public static RuleTarget minLength(RuleTarget target, ValidationRuleKey field, int min, String message) {
				String finalMessage = getOrDefaultMessage(message,field  +  " must be at least " + min + " characters");
				return target.rule(field, value -> isNullOrEmpty(value) || Objects.toString(value.getValue()).length() >= min, finalMessage);
			}

			public static RuleTarget maxLength(RuleTarget target, ValidationRuleKey field, int max, String message) {
				String finalMessage = getOrDefaultMessage(message,field  +  " must not exceed " + max + " characters");
				return target.rule(field, value -> isNullOrEmpty(value) || Objects.toString(value.getValue()).length() <= max, finalMessage);
			}

			public static RuleTarget range(RuleTarget target, ValidationRuleKey field, int min, int max, String message) {
				String finalMessage = getOrDefaultMessage(message,field  +  " must be between " + min + " and " + max);
				return target.rule(field, value -> {
					if (isNullOrEmpty(value)) {
						return true;
					}
					try {
						int intValue = Integer.parseInt(Objects.toString(value.getValue()));
						return intValue >= min && intValue <= max;
					} catch (NumberFormatException e) {
						return false;
					}
				}, finalMessage);
			}

			public static RuleTarget url(RuleTarget target, ValidationRuleKey field, String message) {
				String finalMessage = getOrDefaultMessage(message,field  +  " must be a valid URL");
				return target.rule(field, value -> {
					if (isNullOrEmpty(value)) {
						return true;
					}
					String str = Objects.toString(value.getValue());
					return str.startsWith("http://") || str.startsWith("https://");
				}, finalMessage);
			}

			public static RuleTarget numeric(RuleTarget target, ValidationRuleKey field, String message) {
				String finalMessage = getOrDefaultMessage(message,field  +  " must be a number");
				return target.rule(field, value -> {
					if (isNullOrEmpty(value)) {
						return true;
					}
					try {
						Double.parseDouble(Objects.toString(value.getValue()));
						return true;
					} catch (NumberFormatException e) {
						return false;
					}
				}, finalMessage);
			}

			public static RuleTarget alpha(RuleTarget target, ValidationRuleKey field, String message) {
				String finalMessage = getOrDefaultMessage(message,field  +  " must be a alpha");
				return target.rule(field, value -> {
					if (isNullOrEmpty(value)) {
						return true;
					}
					String val = Objects.toString(value.getValue());
					for (char c : val.toCharArray()) {
				        if (!Character.isLetter(c)) {
				            return false;
				        }
				    }	
					return true;
				}, finalMessage);
			}
			
			
			public static RuleTarget alphaNumeric(RuleTarget target, ValidationRuleKey field, String message) {
				String finalMessage = getOrDefaultMessage(message,field  +  " must be a alphanumeric");
				return target.rule(field, value -> {
					if (isNullOrEmpty(value)) {
						return true;
					}
					String val = Objects.toString(value.getValue());
					for (char c : val.toCharArray()) {
				        if (!Character.isLetterOrDigit(c)) {
				            return false;
				        }
				    }	
					return true;
				}, finalMessage);
			}	
			
			public static RuleTarget internetdatetime (RuleTarget target, ValidationRuleKey field, String message) {
				String finalMessage = getOrDefaultMessage(message,field  +  " must be a internet datetime format");
				return target.rule(field, value -> {
					if (isNullOrEmpty(value)) {
						return true;
					}
					String val = Objects.toString(value.getValue());
				    DateTimeFormatter formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
				    try {
				        formatter.parse(val);
				        return true;
				    } catch (DateTimeParseException e) {
				        return false;
				    }
				}, finalMessage);								
			}

			public static RuleTarget internetutcdatetime (RuleTarget target, ValidationRuleKey field, String message) {
				String finalMessage = getOrDefaultMessage(message,field  +  " must be a internet UTC datetime format");
				return target.rule(field, value -> {
					if (isNullOrEmpty(value)) {
						return true;
					}
					String val = Objects.toString(value.getValue());
				    DateTimeFormatter formatter = DateTimeFormatter.ISO_INSTANT;
				    try {
				        formatter.parse(val);
				        return true;
				    } catch (DateTimeParseException e) {
				        return false;
				    }
				}, finalMessage);				
			}
			
			public static RuleTarget oneOf(RuleTarget target, ValidationRuleKey field, String[] validValues, String message) {
			    if (validValues == null || validValues.length == 0) {
			        throw new IllegalArgumentException("validValues cannot be null or empty for oneOf rule.");
			    }				
				Set<String> validSet = new HashSet<>(Arrays.asList(validValues));
				String finalMessage = getOrDefaultMessage(message,field  + " must be one of: " + Arrays.toString(validValues));
				return target.rule(field, value -> isNullOrEmpty(value)|| validSet.contains(Objects.toString(value.getValue())), finalMessage);
			}
			
			public static RuleTarget matchScript(RuleTarget target, ValidationRuleKey field, String message, String expression, String engine) {
				if (expression == null || expression.length()==0) {
			        throw new IllegalArgumentException("expression cannot be null for matchScript rule.");					
				}
				String finalMessage = getOrDefaultMessage(message,field  + " must match outcome of script: " + expression);
				return target.rule(field, value -> {
					if (isNullOrEmpty(value)) {
						return true;
					}
					try {	
						//ValueWithContext valContext = new ValueWithContext(value.getValue().toString()).withContext(value.getContext().getContextMap());
						return Boolean.parseBoolean(ScriptFunctionFactory.compile(expression, engine).apply(value.getValue().toString(), value.getContext().getContextMap()));
					} catch (Exception e) {
						logger.error("Error on matchScript evaluation:"+e.getMessage(), e);
						return false;
					}
				}, finalMessage);
				
				
			}

			public static RuleTarget custom(RuleTarget target, ValidationRuleKey field, Predicate<ValidationPropertyContext> condition, String message) {
				return target.rule(field, condition, message);
			}
		}

		// ==================== ENUMS ====================

		public enum LogicalOperator {
			AND, OR
		}

		private class ValidationRule {
			final Predicate<ValidationPropertyContext> condition;
			final String message;

			ValidationRule(Predicate<ValidationPropertyContext> condition, String message) {
				this.condition = condition;
				this.message = message;
			}
		}

		public class ValidationGroup implements RuleTarget {
			private final String name;
			private final SimpleValidator validator;
			private final Map<ValidationRuleKey, List<ValidationRule>> rules = new HashMap<>();
			private final List<Predicate<ValidationDataSetContext>> conditions = new ArrayList<>();
			private LogicalOperator logicalOperator = LogicalOperator.AND; // Default: all conditions must be true

			ValidationGroup(String name, SimpleValidator validator) {
				this.name = name;
				this.validator = validator;
			}
			
			private String getPropertyStringValue(ValidationDataSetContext data, ValidationRuleKey field) {
			    Object val = getPropertyValue(data.getData(), field);
			    return val == null ? null : Objects.toString(val);
			}			

			/**
			 * Set logical operator for multiple conditions (AND/OR)
			 */
			public ValidationGroup withLogicalOperator(LogicalOperator operator) {
				this.logicalOperator = operator;
				return this;
			}

			/**
			 * Add a custom condition (can be called multiple times)
			 */
			public ValidationGroup when(Predicate<ValidationDataSetContext> condition) {
				this.conditions.add(condition);
				return this;
			}

			/**
			 * Convenience method: apply group when field has specific value
			 */
			public ValidationGroup whenFieldEquals(ValidationRuleKey field, Object value) {
				return when(data -> Objects.equals(getPropertyValue(data.getData(), field), value));
			}

			/**
			 * Convenience method: apply group when field is not null/empty
			 */
			public ValidationGroup whenFieldPresent(ValidationRuleKey field) {
				return when(data -> {
					String val = getPropertyStringValue(data, field);
			        return val != null && !val.trim().isEmpty();
				});
			}

			/**
			 * Convenience method: apply group when field is null/empty
			 */
			public ValidationGroup whenFieldAbsent(ValidationRuleKey field) {
				return when(data -> {
					String val = getPropertyStringValue(data, field);
					return val == null || val.trim().isEmpty();
				});
			}

			/**
			 * Convenience method: apply group when field contains specific value
			 */
			public ValidationGroup whenFieldContains(ValidationRuleKey field, String substring) {
				return when(data -> {
					String val = getPropertyStringValue(data, field);
					return val != null && val.contains(substring);
				});
			}

			/**
			 * Convenience method: apply group when field matches regex
			 */
			public ValidationGroup whenFieldMatches(ValidationRuleKey field, String regex) {
				Pattern pattern = Pattern.compile(regex);
				return when(data -> {
					String val = getPropertyStringValue(data, field);
					return val != null && pattern.matcher(val).matches();
				});
			}

			/**
			 * Convenience method: apply group when field is one of specified values
			 */
			public ValidationGroup whenFieldIsOneOf(ValidationRuleKey field, String... values) {
				Set<String> validValues = new HashSet<>(Arrays.asList(values));
				return when(data -> {
					String val = getPropertyStringValue(data, field);
					return val != null && validValues.contains(val);
				});
			}

			/**
			 * Convenience method: apply group when field is numeric and within range
			 */
			public ValidationGroup whenFieldInRange(ValidationRuleKey field, int min, int max) {
				return when(data -> {
					String val = getPropertyStringValue(data, field);
					if (val == null)
						return false;
					try {
						int intValue = Integer.parseInt(val);
						return intValue >= min && intValue <= max;
					} catch (NumberFormatException e) {
						return false;
					}
				});
			}
			
			public ValidationGroup whenFieldMatchesCustomScript (ValidationRuleKey field, String expression, String engine) {
				return when(data -> {
					String val = getPropertyStringValue(data, field);
					if (val == null)
						return false;
					try {
						//ValueWithContext valWithContext = new ValueWithContext(val).withContext(data.getContextMap());
						return Boolean.parseBoolean(ScriptFunctionFactory.compile(expression, engine).apply(val, data.getContextMap()));						
						//return Boolean.parseBoolean(ScriptFunctionFactory.compile(expression, engine).apply(val));
					} catch (Exception e) {
						logger.error("Unable to compile custom script " + e, e);
						return false;
					}
				});
				
			}

			boolean shouldApply(ValidationDataSetContext data) {
				if (conditions.isEmpty()) {
					return true; // No conditions means always apply
				}

				if (logicalOperator == LogicalOperator.AND) {
					// ALL conditions must be true
					return conditions.stream().allMatch(condition -> condition.test(data));
				} else {
					// ANY condition must be true (OR)
					return conditions.stream().anyMatch(condition -> condition.test(data));
				}
			}

			Map<ValidationRuleKey, List<ValidationRule>> getRules() {
				return rules;
			}

			// ==================== GROUP BUILDER METHODS ====================

			public RuleTarget rule(ValidationRuleKey field, Predicate<ValidationPropertyContext> condition,String message) {
				rules.computeIfAbsent(field, k -> new ArrayList<>()).add(new ValidationRule(condition, message));
				return this;
			}
					  
			public RuleTarget required(ValidationRuleKey field, String message) {
				return RuleBuilders.required(this, field, message);
			}

			public RuleTarget email(ValidationRuleKey field, String message) {
				return RuleBuilders.email(this, field, message);
			}

			public RuleTarget mimeType(ValidationRuleKey field, String message) {
				return RuleBuilders.mimeType(this, field, message);
			}

			public RuleTarget charset(ValidationRuleKey field, String message) {
				return RuleBuilders.charset(this, field, message);
			}

			public RuleTarget regex(ValidationRuleKey field, String pattern, String message) {
				return RuleBuilders.regex(this, field, pattern, message);
			}

			public RuleTarget minLength(ValidationRuleKey field, int min, String message) {
				return RuleBuilders.minLength(this, field, min, message);
			}

			public RuleTarget maxLength(ValidationRuleKey field, int max, String message) {
				return RuleBuilders.maxLength(this, field, max, message);
			}

			public RuleTarget range(ValidationRuleKey field, int min, int max, String message) {
				return RuleBuilders.range(this, field, min, max, message);
			}

			public RuleTarget url(ValidationRuleKey field, String message) {
				return RuleBuilders.url(this, field, message);
			}

			@Override
			public RuleTarget numeric(ValidationRuleKey field, String message) {
				return RuleBuilders.numeric(this, field, message);
			}
			
			public RuleTarget alpha(ValidationRuleKey field, String message) {
				return RuleBuilders.alpha(this, field, message);
			}

			public RuleTarget alphaNumeric (ValidationRuleKey field, String message) {
				return RuleBuilders.alphaNumeric(this, field, message);
			}	
			
			
			public RuleTarget internetdatetime (ValidationRuleKey field, String message) {
				return RuleBuilders.internetdatetime(this, field, message);
			}

			public RuleTarget internetutcdatetime (ValidationRuleKey field, String message) {
				return RuleBuilders.internetutcdatetime(this, field, message);				
			}			

			@Override
			public RuleTarget oneOf(ValidationRuleKey field, String message, String... validValues) {
				return RuleBuilders.oneOf(this, field, validValues, message);
			}

			@Override
			public RuleTarget custom(ValidationRuleKey field, Predicate<ValidationPropertyContext> condition, String message) {
				return RuleBuilders.custom(this, field, condition, message);
			}
			
			@Override
			public RuleTarget matchScript(ValidationRuleKey field, String message, String expression, String engine) {
				return RuleBuilders.matchScript(this, field, message, expression, engine);
			}

			/**
			 * Return to the main validator for method chaining
			 */
			public SimpleValidator and() {
				return validator;
			}

			public String getName() {
				return name;
			}
		}
		
		static public class ValidationRuleKey {

			private final String category;
			private final String name;
			private String groupName;
			
			public ValidationRuleKey(String category, String name) {
				if (category == null || category.isEmpty()) {
					this.category = DocumentConstants.CATEGORY;
				} else {
				    this.category = category;
				}
				this.name = name;
			}
			
			public ValidationRuleKey withGroupName(String groupName) {
				this.groupName = groupName;
				return this;
			}
			
			public String getGroupName() {
				return groupName;
			}
			
			public String getCategory() {
				return category;
			}
			
			public String getName() {
				return name;
			}
			
			@Override
			public int hashCode() {
				return Objects.hash(category, name);
			}

			@Override
			public boolean equals(Object obj) {
				if (this == obj) {
					return true;
				}
				if (!(obj instanceof ValidationRuleKey)) {
					return false;
				}
				ValidationRuleKey other = (ValidationRuleKey) obj;
				return Objects.equals(category, other.category) && Objects.equals(name, other.name);
			}
			
			@Override
			public String toString() {
				return String.format("%s.%s", category, name);

			}
			
		}

		static public class ValidationResult {
			private final Map<ValidationRuleKey, List<String>> errors = new HashMap<>();

			private void addError(ValidationRuleKey field, String message) {
				errors.computeIfAbsent(field, k -> new ArrayList<>()).add(message);
			}

			public boolean isValid() {
				return errors.isEmpty();
			}

			public Map<ValidationRuleKey, List<String>> getErrors() {
				return new HashMap<>(errors);
			}

			public List<String> getFieldErrors(ValidationRuleKey field) {
				return errors.getOrDefault(field, new ArrayList<>());
			}

			public List<String> getAllErrors() {
				return errors.values().stream().flatMap(List::stream).collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
			}

			@Override
			public String toString() {
			    if (isValid()) {
			        return "Validation passed";
			    }
			    String errorsString = errors.entrySet().stream()
			        .map(entry -> "  " + entry.getKey() + ": " + String.join(", ", entry.getValue()))
			        .collect(Collectors.joining("\n"));
			    return "Validation failed:\n" + errorsString;
			}
			
			public String toXMLString(String rootName, String xmlns) {
			    XMLStringWriter w = XMLStringWriter.create();

			    String rootStartTag = XMLStringWriter.createStartTag(rootName, "xmlns", xmlns);
			    String rootEndTag = XMLStringWriter.createEndTag(rootName);

			    w.writeStartTag(rootStartTag);
			    w.writeElementWithPCData(
			        XMLStringWriter.createStartTag("isValid"),
			        Boolean.toString(isValid()),
			        XMLStringWriter.createEndTag("isValid")
			    );

			    if (!isValid()) {
			        String errorsStartTag = XMLStringWriter.createStartTag("Errors");
			        String errorsEndTag = XMLStringWriter.createEndTag("Errors");
			        String errorEndTag = XMLStringWriter.createEndTag("Error");

			        w.writeStartTag(errorsStartTag);
			        errors.forEach((field, messages) -> {
			            String errorStartTagWithField = XMLStringWriter.createStartTag("Error", new String[] {"group", "category","field"}, new String[] {field.getGroupName(), field.getCategory(), field.getName()} );
			            messages.forEach((message) -> {
			                w.writeElementWithPCData(errorStartTagWithField, message, errorEndTag);
			            });
			        });
			        w.writeEndTag(errorsEndTag);
			    }
			    
			    w.writeEndTag(rootEndTag);
			    return w.toString();
			}			
		}

	}

	public SimpleValidator.ValidationResult validate(ValidationDataSetContext properties) {		
		SimpleValidator.ValidationResult result = this.validator.validateAll(properties);
		return result;
	}
	
}
