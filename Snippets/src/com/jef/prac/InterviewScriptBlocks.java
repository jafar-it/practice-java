package com.jef.prac;

public class InterviewScriptBlocks {
	InterviewScriptBlocks() {
	      System.out.println("constructor");
	  }
	  static void m1() {
	      System.out.println("static method");
	  }
	  void m2(){
	      System.out.println("instance method");
	  }
	  static {
	      System.out.println("static block");
	  }
	  {
	      System.out.println("instance block");
	  }
	public static void main(String[] args) 
	{
		InterviewScriptBlocks obj = new InterviewScriptBlocks();
	    m1();
	    obj.m2();
	   }
}
