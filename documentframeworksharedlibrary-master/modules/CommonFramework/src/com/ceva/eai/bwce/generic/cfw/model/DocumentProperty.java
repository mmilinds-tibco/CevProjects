package com.ceva.eai.bwce.generic.cfw.model;

import java.io.Serializable;
import java.util.Objects;

/**
 *
 * @author nlou
 */
public class DocumentProperty implements Serializable, Cloneable {

	private static final long serialVersionUID = 8017842335655242137L;
	private String name;
	private String value;
	private String category = DocumentConstants.CATEGORY;
	private String type = DocumentConstants.PROP_STRING_TYPE;
	private String key;
	private boolean convertCase = true;

	static public DocumentProperty create() {
		DocumentProperty p = new DocumentProperty();
		return p;
	}

	static public DocumentProperty create(boolean convertCase) {
		DocumentProperty p = new DocumentProperty();
		p.convertCase = convertCase;
		return p;
	}

	private String toPascalCase(String input) {
		if (!convertCase || input == null || input.isEmpty()) {
			return input;
		}
		String[] words = input.split("\\s");
		StringBuilder sb = new StringBuilder();
		for (String word : words) {
			sb.append(word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase());
		}
		return sb.toString();
	}

	public DocumentProperty build() {
		key = getKey();
		return this;
	}

	private DocumentProperty() {
	}

	public String getCategory() {
		return category;
	}

	public DocumentProperty setCategory(String category) {
		if (category != null && !category.isEmpty()) {
			this.category = toPascalCase(category);
		}
		return this;
	}

	public String getValue() {
		return value;
	}

	public DocumentProperty setValue(String value) {
		this.value = value;
		return this;
	}

	public String getName() {
		return toPascalCase(name);
	}

	public DocumentProperty setName(String name) {
		this.name = toPascalCase(name);
		return this;
	}

	public DocumentProperty setType(String type) {
		if (type != null && !type.isEmpty()) {
			this.type = type;
		}
		return this;
	}

	public String getType() {
		return type;
	}

	public String getKey() {
		if (category != null && category.length() > 0) {
			key = category + DocumentConstants.PROP_CATEGORY_SEP + name;
		} else {
			key = DocumentConstants.CATEGORY + DocumentConstants.PROP_CATEGORY_SEP + name;
		}
		return key;
	}

	public String toFullPropString() {
		// cat--name@@type==value
		StringBuilder b = new StringBuilder();
		if (getCategory() != null && getCategory().length() > 0) {
			b.append(getCategory());
		} else {
			b.append(DocumentConstants.CATEGORY);
		}
		b.append(DocumentConstants.PROP_CATEGORY_SEP).append(getName());
		if (getType() != null && getType().length() > 0) {
			b.append(DocumentConstants.PROP_TYPE_SEP).append(getType());
		}
		b.append(DocumentConstants.PROP_VALUE_SEP).append(getValue());
		return b.toString();
	}

	public String toBasicPropString() {
		// name==value
		StringBuilder b = new StringBuilder();
		b.append(getName()).append(DocumentConstants.PROP_VALUE_SEP).append(getValue());
		return b.toString();
	}

	@Override
	public int hashCode() {
		return Objects.hash(getCategory(), getName(), getKey());
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof DocumentProperty)) {
			return false;
		}
		DocumentProperty other = (DocumentProperty) obj;
		return Objects.equals(getCategory(), other.getCategory()) 
				&&  Objects.equals(getName(), other.getName()) 
				&& Objects.equals(getKey(), other.getKey());
	}
	
	public boolean equalsFully(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof DocumentProperty)) {
			return false;
		}
		DocumentProperty other = (DocumentProperty) obj;
		return Objects.equals(getCategory(), other.getCategory()) 
				&& Objects.equals(getName(), other.getName()) 
				&& Objects.equals(getKey(), other.getKey())
				&& Objects.equals(getValue(), other.getValue());
	}	

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("{");
		sb.append("\"category\":\"").append(getCategory()).append("\",");
		sb.append("\"name\":\"").append(getName()).append("\",");
		sb.append("\"type\":\"").append(getType()).append("\",");
		sb.append("\"value\":\"").append(getValue()).append("\",");
		sb.append("\"key\":\"").append(getKey()).append("\"");
		sb.append("}");
		return sb.toString();
	}

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }	
}