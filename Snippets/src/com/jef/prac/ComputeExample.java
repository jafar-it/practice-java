package com.jef.prac;

import java.util.HashMap;

public class ComputeExample {
	
	public static void main(String[] args) {
		HashMap<String, Integer> map = new HashMap<>();
		map.compute("a", (k, v) -> v == null ? 1 : v + 1);
	}

}
