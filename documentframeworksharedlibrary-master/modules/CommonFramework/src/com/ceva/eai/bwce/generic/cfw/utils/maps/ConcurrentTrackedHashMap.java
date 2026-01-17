package com.ceva.eai.bwce.generic.cfw.utils.maps;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ConcurrentTrackedHashMap<K, V> extends ConcurrentHashMap<K, V> {

	private static final long serialVersionUID = 1L;
	// Thread-safe list to track the insertion order of keys
	private final List<K> insertionOrder = Collections.synchronizedList(new ArrayList<>());
	private final Object lock = new Object(); // Separate lock for synchronizing the removal

	@Override
	public V put(K key, V value) {
		V result = super.put(key, value); // Insert into the map (ConcurrentHashMap is thread-safe)
		// Synchronize only the modification of the insertionOrder list
		synchronized (lock) {
			if (!insertionOrder.contains(key)) {
				insertionOrder.add(key);
			}
		}
		return result;
	}

	@Override
	public V remove(Object key) {
		V result = super.remove(key); // Remove from the map first (ConcurrentHashMap is thread-safe)
		// Synchronize only the modification of the insertionOrder list
		synchronized (lock) {
			insertionOrder.remove(key);
		}

		return result;
	}

	// Method to get the last inserted entry in a thread-safe manner
	public Map.Entry<K, V> getLastEntry() {
		// Retrieve the last key from the insertion order list
		K lastKey;
	    synchronized (insertionOrder) {
	        if (insertionOrder.isEmpty()) {
	            return null;
	        }
	        lastKey = insertionOrder.get(insertionOrder.size() - 1);
	    }
	    
	    return new SimpleEntry<>(lastKey, super.get(lastKey));
	}
	
	public Map.Entry<K, V> getFirstEntry() {
		// Retrieve the last key from the insertion order list
		K firstKey;
	    synchronized (insertionOrder) {
	        if (insertionOrder.isEmpty()) {
	            return null;
	        }
	        firstKey = insertionOrder.get(0);
	    }
	    
	    return new SimpleEntry<>(firstKey, super.get(firstKey));
	}

	public List<K> getInsertOrderList() {
		return insertionOrder;
	}

}