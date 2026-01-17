package com.ceva.eai.bwce.generic.cfw.model;

import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

public class DocumentPropertySet<E extends DocumentProperty> extends AbstractSet<E> implements Set<E>, Cloneable, java.io.Serializable {
	private static final long serialVersionUID = -7980667361421005757L;
	private transient TreeMap<String, E> map;

	public DocumentPropertySet() {
		map = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
	}

	@Override
	public Iterator<E> iterator() {
		return map.values().iterator();
	}

	@Override
	public int size() {
		return map.size();
	}

	@Override
	public boolean isEmpty() {
		return map.isEmpty();
	}

	@Override
	public boolean contains(Object o) {
		if (!(o instanceof DocumentProperty)) {
			return false;
		}
		DocumentProperty op = (DocumentProperty) o;
		Iterator<E> it = iterator();
		while (it.hasNext()) {
			if (op.getKey().equals(it.next().getKey())) {
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean add(E e) {
		E oldValue = map.put(e.getKey(), e);
	    // returns true if new entry was added or replaced an old value
	    return oldValue == null || !oldValue.equalsFully(e);
	}

	@Override
	public boolean remove(Object o) {
		if (!(o instanceof DocumentProperty)) {
			return false;
		}
		DocumentProperty dp = (DocumentProperty) o;
		return map.remove(dp.getKey()) != null;
	}

	@Override
	public void clear() {
		map.clear();
	}

	// In DocumentPropertySet.java
	@Override
	@SuppressWarnings("unchecked")
	public Object clone() {
	    try {
	        DocumentPropertySet<E> newSet = (DocumentPropertySet<E>) super.clone();
	        
	        // 1. Create a new, empty map for the clone
	        newSet.map = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

	        // 2. Iterate and DEEP CLONE EACH PROPERTY
	        for (E originalProperty : map.values()) {
	            // Call the clone() method now available on DocumentProperty
	            DocumentProperty clonedProperty = (DocumentProperty) originalProperty.clone();	            
	            // Add the cloned property to the new map
	            newSet.map.put(clonedProperty.getKey(), (E) clonedProperty);
	        }
	        
	        return newSet;
	    } catch (CloneNotSupportedException e) {
	        throw new InternalError(e);
	    }
	}

	public boolean removeProperty(String name, String category) {
		boolean removed = false;
		if (category != null && category.length() > 0) {
			String key = category + DocumentConstants.PROP_CATEGORY_SEP + name;
			removed = (map.remove(key) != null);
		} else {
			String configKey = DocumentConstants.CONFIG + DocumentConstants.PROP_CATEGORY_SEP + name;
			String docKey = DocumentConstants.CATEGORY + DocumentConstants.PROP_CATEGORY_SEP + name;
			removed = (map.remove(configKey) != null) ||  (map.remove(docKey) != null);			
		}	
		return removed;
	}

	public boolean removeProperty(String name) {
		String key = DocumentConstants.CATEGORY + DocumentConstants.PROP_CATEGORY_SEP + name;
		return map.remove(key) != null;
	}

	public DocumentProperty findProperty(String name, String category) {
		String key;
		if (category != null && category.length() > 0) {
			key = category + DocumentConstants.PROP_CATEGORY_SEP + name;
		} else {
			key = DocumentConstants.CATEGORY + DocumentConstants.PROP_CATEGORY_SEP + name;
		}
		return map.get(key);
	}

	public DocumentProperty findProperty(String name) {
		String key = DocumentConstants.CATEGORY + DocumentConstants.PROP_CATEGORY_SEP + name;
		return map.get(key);
	}

	public boolean containsProperty(String name, String category) {
		String key;
		if (category != null && category.length() > 0) {
			key = category + DocumentConstants.PROP_CATEGORY_SEP + name;
		} else {
			key = DocumentConstants.CATEGORY + DocumentConstants.PROP_CATEGORY_SEP + name;
		}
		return map.containsKey(key);
	}

	public boolean containsProperty(String name) {
		String key = DocumentConstants.CATEGORY + DocumentConstants.PROP_CATEGORY_SEP + name;
		return map.containsKey(key);
	}

	public void deleteDocumentProperties(String categoryMask, String nameMask) {
		Pattern catPattern = null;
		if (!DocumentPropertyUtils.isEmpty(categoryMask)) {
			catPattern = Pattern.compile(categoryMask,Pattern.CASE_INSENSITIVE);
		}
		Pattern namePattern = null;
		if (!DocumentPropertyUtils.isEmpty(nameMask)) {
			namePattern = Pattern.compile(nameMask, Pattern.CASE_INSENSITIVE);
		}
		if (namePattern != null || catPattern != null) {
			for (Iterator<E> it = iterator(); it.hasNext();) {
				DocumentProperty docProperty = it.next();
				if (docProperty == null) {
					continue;
				}
				if (DocumentConstants.CATEGORY.equalsIgnoreCase(docProperty.getCategory())) {
					continue;
				}
				boolean cat_matches = false;
				boolean name_matches = false;
				if (catPattern != null && docProperty.getCategory() != null) {
					cat_matches = catPattern.matcher(docProperty.getCategory()).matches();
				}
				if (namePattern != null && docProperty.getName() != null) {
					name_matches = namePattern.matcher(docProperty.getName()).matches();
				}

				if (name_matches || cat_matches) {
					it.remove();
				}
			}
		}
	}
	

}
