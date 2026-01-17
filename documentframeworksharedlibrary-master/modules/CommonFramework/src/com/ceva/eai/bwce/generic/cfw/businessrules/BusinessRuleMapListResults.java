package com.ceva.eai.bwce.generic.cfw.businessrules;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.ceva.eai.bwce.generic.cfw.businessrules.extractor.BusinessRuleMapListExtractor;
import com.ceva.eai.bwce.generic.cfw.utils.xmlio.out.XMLEncode;

public class BusinessRuleMapListResults<K, V> implements Serializable {
	private static final long serialVersionUID = 1L;
	private final List<MapListResult> results = new ArrayList<>();
	private int currentRowNumber = 0;

	public BusinessRuleMapListResults() {
	}

	public void clear() {
		for (MapListResult result : results) {
			result.clear();
		}
		results.clear();
	}

	public boolean isEmpty() {
		return results.isEmpty();
	}

	public int getCurrentRowNumber() {
		return currentRowNumber;
	}

	public void setCurrentRowNumber(int currentRowNumber) {
		if (currentRowNumber < getRowCount()) {
			this.currentRowNumber = currentRowNumber;
		}
	}

	public int getRowCount() {
		return results.size();
	}

	public int[] getRowNumbers() {
		int[] rowNumbers = new int[results.size()];
		for (int i = 0; i < rowNumbers.length; i++) {
			rowNumbers[i] = i;
		}
		return rowNumbers;
	}

	public String toXML(String rootName, String nodeName) {
		StringBuilder sb = new StringBuilder();
		sb.append("<").append(rootName).append(">");
		for (MapListResult result : results) {

			sb.append(result.toXML(nodeName));
		}
		sb.append("</").append(rootName).append(">");
		return sb.toString();
	}

	public MapListResult getCurrentRow() {
		return results.get(currentRowNumber);
	}

	public List<MapListResult> getResults() {
		return results;
	}

	public String getResultsDelimited(String valueDelimiter, String resultDelimiter, String rowDelimiter) {
		StringBuilder sb = new StringBuilder();
		for (BusinessRuleMapListResults<K, V>.MapListResult mapListResult : results) {
			Map<K, V> resultMap = mapListResult.getResult();
			for (Iterator<Map.Entry<K, V>> resultItt = resultMap.entrySet().iterator(); resultItt.hasNext();) {
				Map.Entry<K, V> entry = resultItt.next();
				sb.append(entry.getKey()).append(valueDelimiter);
				sb.append(entry.getValue());
				if (resultItt.hasNext()) {
					sb.append(resultDelimiter);
				}
			}
			sb.append(rowDelimiter);
		}
		return sb.toString();
	}

	public String getResultWithExpression(String expression) {
		String result = "";
		try {
			BusinessRuleMapListExtractor<K,V> extractor = new BusinessRuleMapListExtractor<>(this);
			result = extractor.extractResult(expression);		
		} catch (Exception e) {
			String errMsg = String.format("Error retrieving result from expression %s, error: %s ", expression, e.getMessage());
			throw new RuntimeException(errMsg, e);
		}
		return result;
	}

	public MapListResult addResult() {
		MapListResult mpResult = new MapListResult(new HashMap<>());
		this.results.add(mpResult);
		return mpResult;
	}

	public MapListResult addResult(MapListResult result) {
		this.results.add(result);
		return result;
	}

	public MapListResult addResult(Map<K, V> result) {
		MapListResult mpResult = new MapListResult(result);
		this.results.add(mpResult);
		return mpResult;

	}

	public class MapListResult implements Serializable {

		private static final long serialVersionUID = 1L;
		private final Map<K, V> result;

		public MapListResult(Map<K, V> result) {
			this.result = result;
		}

		public Map<K, V> getResult() {
			return result;
		}

		public V getValue(K name) {
			return result.get(name);
		}

		public V getValue(K name, V deflt) {
			return result.getOrDefault(name, deflt);
		}

		public String[] getResultNames() {
			return result.keySet().stream().toArray(String[]::new);
		}

		public String getResultNamesDelimited(String delimiter) {
			StringBuilder sb = new StringBuilder();
			String[] names = getResultNames();
			for (int i = 0; i < names.length; i++) {
				String name = names[i];
				sb.append(name);
				if (i < names.length - 1) {
					sb.append(delimiter);
				}
			}
			return sb.toString();
		}

		public String getResultsDelimited(String valueDelimiter, String resultDelimiter) {
			StringBuilder sb = new StringBuilder();
			for (Iterator<Map.Entry<K, V>> resultItt = result.entrySet().iterator(); resultItt.hasNext();) {
				Map.Entry<K, V> entry = resultItt.next();
				sb.append(entry.getKey()).append(valueDelimiter);
				sb.append(entry.getValue());
				if (resultItt.hasNext()) {
					sb.append(resultDelimiter);
				}

			}
			return sb.toString();
		}

		public void clear() {
			result.clear();
		}

		public boolean isEmpty() {
			return result.isEmpty();
		}
		
		public String toXML(String nodeName) {
			StringBuilder sb = new StringBuilder();
			sb.append("<").append(nodeName).append(">");
			for (Map.Entry<K, V> entry : result.entrySet()) {
				K key = entry.getKey();
				if (key != null) {
					V value = entry.getValue();
					sb.append("<").append(entry.getKey()).append(">");
					if (value != null) {
						sb.append(XMLEncode.xmlEncodeTextAsPCDATA(value.toString()));
					}
					sb.append("</").append(entry.getKey()).append(">");
				}
			}
			sb.append("</").append(nodeName).append(">");
			return sb.toString();
		}
	}
}
