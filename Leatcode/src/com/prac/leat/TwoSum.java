package com.prac.leat;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class TwoSum {
	
	public static void main(String[] arg) {
		Arrays.stream(twoSum(new int[] {2,7,11,15}, 9)).forEach(System.out::println);
	}
	
//    public static int[] twoSum(int[] nums, int target) {
//
//        for(int i = 0; i<nums.length; i++){
//            for(int j = 0 ; j<nums.length; j++){
//                if(i==j)
//                    continue;
//                
//                if(nums[i]+nums[j] == target){
//                	int[] result = {i,j};
//                    return  result;
//                }else {
//                	continue;
//                }
//            }
//        }
//        
//        // return int array with 0 value of length 2		
//        
//		return	new int[2];
//    }
	
	
	public static int[] twoSum(int[] nums, int target) {

	    Map<Integer, Integer> seen = new HashMap<>();

	    for (int i = 0; i < nums.length; i++) {
	        int complement = target - nums[i];

	        if (seen.containsKey(complement)) {
	            return new int[]{seen.get(complement), i};
	        }

	        seen.put(nums[i], i);
	    }

	    return new int[0];
	}
	

}
