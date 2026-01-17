package com.ceva.eai.bwce.generic.cfw.businessrules.proxy;

public interface BusinessRulesFunctionInterface {
	public String initRequest(final String jobID, final String ruleName);

	public String setContext(final String key, String name, String value);

	public String setArgument(final String key, final String name, final String value);

	public boolean executeRequest(final String key);

	public String getResult(final String key, final String name);

	public String getResultAsXML(final String key, final String nodeName);

	public String getResultDelimited(final String key, final String valueDelimiter, final String resultDelimiter);

	public String getResultNamesDelimited(final String key, final String delimiter);

	public String getResultNames(final String key);

	public String getResults(final String key);

	public String getResultsDelimited(final String key, final String valueDelimiter, final String resultDelimiter, final String rowDelimiter);

	public String getResultWithExpression(final String key, final String expression);

	public String getResultsAsXML(final String key);

	public String getResultsAsXMLExt(final String key, final String rootName, final String nodeName);

	public boolean removeRequest(final String key);

	public boolean clearProcess(final String jobID);

	public int getRowCount(final String key);

	public String getRowNumbers(final String key);

	public String getDelimitedRowNumbers(final String key, final String delimiter);

	public int getRowNumber(final String key);

	public int setRowNumber(final String key, int rowNumber);

}
