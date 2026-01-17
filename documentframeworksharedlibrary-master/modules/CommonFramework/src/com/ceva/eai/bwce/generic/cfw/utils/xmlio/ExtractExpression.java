package com.ceva.eai.bwce.generic.cfw.utils.xmlio;

import java.io.Serializable;

/**
 *
 * @author nlou
 */
public class ExtractExpression implements Serializable {

	private static final long serialVersionUID = -4622368959723920406L;
	private String name;
	private String expression;
	private String defaultResult;
	private String[] option;

	public ExtractExpression() {
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getExpression() {
		return expression;
	}

	public void setExpression(String expression) {
		this.expression = expression;
	}

	public String getDefaultResult() {
		return defaultResult;
	}

	public void setDefaultResult(String defaultResult) {
		this.defaultResult = defaultResult;
	}

	public String[] getOption() {
		return option;
	}

	public void setOption(String[] option) {
		this.option = option;
	}

	static public class Builder {

		private String name;
		private String expression;
		private String defaultResult;
		private String[] option;

		public static Builder newInstance() {
			return new Builder();
		}

		public Builder withName(String name) {
			this.name = name;
			return this;
		}

		public Builder withExpression(String expression) {
			this.expression = expression;
			return this;
		}

		public Builder withDefaultResult(String defaultResult) {
			this.defaultResult = defaultResult;
			return this;
		}

		public Builder withOption(String... options) {
			this.option = options;
			return this;
		}

		public ExtractExpression build() {
			ExtractExpression exp = new ExtractExpression();
			exp.setName(name);
			exp.setExpression(expression);
			exp.setDefaultResult(defaultResult);
			exp.setOption(option);
			return exp;
		}

	}
}
