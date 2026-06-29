package com.jef.prac;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringBootTempApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringBootTempApplication.class, args);
		
		
		List<List<String>> listOfList = new ArrayList<>();
		List<String> listOfStering = listOfList.stream().collect(ArrayList::new, List::addAll, List::addAll);
		HashMap<String, String> map = new HashMap<>();
		ConcurrentHashMap< String, String> concurrentMap = new ConcurrentHashMap<>();
		
		
	}

}
