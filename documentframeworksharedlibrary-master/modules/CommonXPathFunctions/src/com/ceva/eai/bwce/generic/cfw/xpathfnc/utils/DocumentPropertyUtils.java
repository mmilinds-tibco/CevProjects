package com.ceva.eai.bwce.generic.cfw.xpathfnc.utils;

public class DocumentPropertyUtils {
	public static final String CATEGORY = "Doc";
	public static final String PROP_CATEGORY_SEP = "--";
	public static final String PROP_TYPE_SEP = "@@";
	public static final String PROP_VALUE_SEP = "==";
	public static final String PROP_STRING_TYPE = "string";
	public static final String PROP_BOOLEAN_TYPE = "boolean";
	public static final String PROP_LONG_TYPE = "long";
	public static final String PROP_INT_TYPE = "integer";
	public static final String PROP_DOUBLE_TYPE = "double";
	public static final String PROP_BYTE_TYPE = "byte";
	public static final String PROP_SHORT_TYPE = "short";
	public static final String PROP_FLOAT_TYPE = "float";

	static public String getHeaderNameFromDocPropertyWithCategory(String category, String name) {
		StringBuilder b = new StringBuilder();
		if (category != null && category.length() > 0) {
			b.append(CommonUtils.toPascalCase(category));
		} else {
			b.append(CommonUtils.toPascalCase(CATEGORY));
		}
		b.append(PROP_CATEGORY_SEP).append(CommonUtils.toPascalCase(name));
		return b.toString();
	}
	
	static public String getHeaderNameFromDocProperty(String name) {
		return getHeaderNameFromDocPropertyWithCategory(CATEGORY, name);
	}	
	
	static public String getDocPropertyString(String category, String name, String type, String value) {
		StringBuilder b = new StringBuilder();
		if (category != null && category.length() > 0) {
			b.append(CommonUtils.toPascalCase(category));
		} else {
			b.append(CommonUtils.toPascalCase(CATEGORY));
		}
		b.append(PROP_CATEGORY_SEP).append(CommonUtils.toPascalCase(name));
		if (type != null && type.length() > 0) {
			b.append(PROP_TYPE_SEP).append(type.toLowerCase());
		}
		b.append(PROP_VALUE_SEP).append(value);
		return b.toString();
	}

	static public String getDocPropertyStringFromKeyValue(final String entry, final String value) {
		return getDocPropertyStringFromKeyValue(entry, null, value);
	}

	static public String getDocPropertyStringFromKeyValue(final String entry, final String datatype,
			final String value) {

		String key = entry;
		// split type from key
		String ptype = "string";
		if (!CommonUtils.isEmpty(datatype)) {
			ptype = datatype.toLowerCase();
		}
		if (key.contains(PROP_TYPE_SEP)) {
			String[] nameTypePair = key.split(PROP_TYPE_SEP, 2);
			key = nameTypePair[0];
			if (!CommonUtils.isEmpty(nameTypePair[1])) {
				ptype = nameTypePair[1].toLowerCase();
			}
		}

		// get name and category
		String name = key;
		String cat = CATEGORY;

		String cat_sep = PROP_CATEGORY_SEP;
		String[] nameCatPair = key.split(cat_sep, 2);
		if (nameCatPair.length == 2) {
			if (!CommonUtils.isEmpty(nameCatPair[0])) {
				cat = nameCatPair[0];
			}
			if (!CommonUtils.isEmpty(nameCatPair[1])) {
				name = nameCatPair[1];
			}
		} else {
			if (!CommonUtils.isEmpty(nameCatPair[0])) {
				name = nameCatPair[0];
			}
		}

		return getDocPropertyString(cat, name, ptype, value);
	}

//	public static void main(String[] args) throws Exception {
//		System.out.println(DocumentPropertyUtils.getHeaderNameFromDocPropertyWithCategory("MyCat", "MyName"));
//		System.out.println(DocumentPropertyUtils.getHeaderNameFromDocProperty("MyName"));
//
//		System.out.println(DocumentPropertyUtils.getDocPropertyString("MyCat", "MyName", "MyType", "MyValue"));
//		System.out.println(DocumentPropertyUtils.getDocPropertyString("", "MyName", "MyType", "MyValue"));
//		System.out.println(DocumentPropertyUtils.getDocPropertyString("", "MyName", "", "MyValue"));
//		System.out.println(DocumentPropertyUtils.getDocPropertyStringFromKeyValue("MyKey@@integer", "boolean", "MyValue"));
//	}
}
