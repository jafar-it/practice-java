package com.jef.prac.cache;

import java.util.Date;
import java.util.LinkedList;
import java.util.concurrent.ConcurrentHashMap;

public class CacheLRU <K, V> {
	
	private LinkedList<Element<K, V>> head = new LinkedList<>();
	private ConcurrentHashMap<K, Element<K, V>> map = new ConcurrentHashMap<>();
	
	int capacity;

	public static void main(String[] args) {
		// TODO Auto-generated method stub

	}
	
	public static record Element<K,V>(K key, V value, Date timestamp ) {};
	
	public V get(K key) {
		Element<K, V> element = map.get(key);
		if(element != null) {
			head.remove(element);
			head.addFirst(element);
			return element.value();
		}else {
			
		}
		return null;
	}
	
	public void put(K key, V value) {
		Element<K, V> element = new Element<>(key, value, new Date());
		
		map.computeIfPresent(key, (k, v) -> {
			if(map.size() >= capacity) {
				removeLastElement();
			}
			head.remove(v);
			head.addFirst(element);
			return element;
		});
		
		map.computeIfAbsent(key, k -> {
			if(map.size() >= capacity) {
				removeLastElement();
			}
			head.addFirst(element);
			return element;
		});
	}

	private void removeLastElement() {
		Element<K, V> last = head.removeLast();
		map.remove(last.key());
	}
	
	V fetchFromDB(K key) {
		return null;
	}


}
