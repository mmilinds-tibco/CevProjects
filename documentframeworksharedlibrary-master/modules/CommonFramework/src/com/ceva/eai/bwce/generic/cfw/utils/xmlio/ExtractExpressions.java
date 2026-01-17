package com.ceva.eai.bwce.generic.cfw.utils.xmlio;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author nlou
 */
public class ExtractExpressions implements Serializable {

	private static final long serialVersionUID = 74000107028351834L;
	private List<ExtractExpression> expression = new ArrayList<>();

    public ExtractExpressions() {
    }
                
    public List<ExtractExpression> getExpression() {
		return expression;
	}

	public void setExpression(List<ExtractExpression> expression) {
		this.expression = expression;
	}

	static public class Builder {
        private List<ExtractExpression> expressionlist = new ArrayList<>();
        
        public static Builder newInstance() {
            return new Builder();
        }

        public Builder addExpression(ExtractExpression expression) {
            this.expressionlist.add(expression);
            return this;
        }        
        
        public Builder addExpression(String name, String expression, String defaultResult, String... option) {
            ExtractExpression exp = new ExtractExpression();
            exp.setName(name);
            exp.setExpression(expression);
            exp.setDefaultResult(defaultResult);
            exp.setOption(option);
            expressionlist.add(exp);
            return this;
        }
        
        public ExtractExpressions build() {
            ExtractExpressions expressions = new ExtractExpressions();
            expressions.setExpression(expressionlist);
            return expressions;
        }        
    }
}

