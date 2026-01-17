package com.ceva.eai.bwce.generic.cfw.model;

public class DocumentPropertyUtils {

	static public boolean isEmpty(String str) {
		return str == null || str.length() == 0;
	}
	
	static public DocumentProperty getPropFromKeyValue(final String entry, final String value) {

		String key = entry;
		// split type from key
		String ptype = "string";
		if (key.contains(DocumentConstants.PROP_TYPE_SEP)) {
			String[] nameTypePair = key.split(DocumentConstants.PROP_TYPE_SEP, 2);
		    key = nameTypePair[0];
			if (!isEmpty(nameTypePair[1])) {
				ptype = nameTypePair[1];
			}
		}

		// get name and category
		String name = key;
		String cat = DocumentConstants.CATEGORY;

		String cat_sep = DocumentConstants.PROP_CATEGORY_SEP;
		String[] nameCatPair = key.split(cat_sep, 2);
		if (nameCatPair.length == 2) {
			if (!isEmpty(nameCatPair[0])) {
				cat = nameCatPair[0];
			}
			if (!isEmpty(nameCatPair[1])) {
				name = nameCatPair[1];
			}
		} else {
			if (!isEmpty(nameCatPair[0])) {
				name = nameCatPair[0];
			}
		}

		DocumentProperty p = DocumentProperty.create(true)
				.setCategory(cat)				
				.setName(name)
				.setType(ptype)
				.setValue(value)
				.build();
		return p;
	} 	

	static public DocumentProperty getPropFromString(final String entry, boolean convertCase) {
		// split key from value
		String[] keyValPair = entry.split(DocumentConstants.PROP_VALUE_SEP, 2);
		String key = keyValPair[0];

		// split type from key
		String ptype = "string";
		if (key.contains(DocumentConstants.PROP_TYPE_SEP)) {
			String[] nameTypePair = key.split(DocumentConstants.PROP_TYPE_SEP, 2);
			key = nameTypePair[0];
			if (!isEmpty(nameTypePair[1])) {
				ptype = nameTypePair[1];
			}
		}

		// get name and category
		String name = key;
		String cat = DocumentConstants.CATEGORY;

		String cat_sep = DocumentConstants.PROP_CATEGORY_SEP;
		String[] nameCatPair = key.split(cat_sep, 2);
		if (nameCatPair.length == 2) {
			if (!isEmpty(nameCatPair[0])) {
				cat = nameCatPair[0];
			}
			if (!isEmpty(nameCatPair[1])) {
				name = nameCatPair[1];
			}
		} else {
			if (!isEmpty(nameCatPair[0])) {
				name = nameCatPair[0];
			}
		}

		String value = "";
		if (keyValPair.length == 2) {
			value = keyValPair[1];
		}

		DocumentProperty p = DocumentProperty.create(convertCase)
				.setCategory(cat)				
				.setName(name)
				.setType(ptype)
				.setValue(value)
				.build();
		return p;
	}

	static public DocumentPropertySet<DocumentProperty> parsePropertyArray(final String[] properties) {
		return parsePropertyArray(properties, true);
	}
	
	static public DocumentPropertySet<DocumentProperty> parsePropertyArray(final String[] properties, boolean convertCase) {
		DocumentPropertySet<DocumentProperty> propMap = new DocumentPropertySet<>();
		if (properties != null && properties.length > 0) {
			for (String entry : properties) {
				DocumentProperty p = getPropFromString(entry, convertCase);
				propMap.add(p);
			}
		}
		return propMap;
	}

	static public DocumentPropertySet<DocumentProperty> parsePropertyString(final String properties) {
        return parsePropertyString(properties, true);
	}
	
	static public DocumentPropertySet<DocumentProperty> parsePropertyString(final String properties, boolean convertCase) {
		DocumentPropertySet<DocumentProperty> propMap = new DocumentPropertySet<>();
		if (!isEmpty(properties)) {
			String[] entries = properties.split("\\|\\|");
			for (String entry : entries) {
				DocumentProperty p = getPropFromString(entry, convertCase);
				propMap.add(p);
			}
		}
		return propMap;
	}
	
	static public String[] documentPropertySetAsFullPropArray(DocumentPropertySet<DocumentProperty> docpropset) {
		if (docpropset==null) {
			return new String[0];
		}
		return docpropset.stream()
			    .map(DocumentProperty::toFullPropString)
			    .toArray(String[]::new);
	}
	
	static public String[] documentPropertySetAsBasePropArray(DocumentPropertySet<DocumentProperty> docpropset) {
		if (docpropset==null) {
			return new String[0];
		}
		return docpropset.stream()
			    .map(DocumentProperty::toBasicPropString)
			    .toArray(String[]::new);
	}	
}
