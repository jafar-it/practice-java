package com.jef.prac;

public class InterviewScriptStatic {
		   static int a = 20;
		   InterviewScriptStatic() {
		      a++;
		   }
		   void m1()  {
		      a++;
		      System.out.println(a);
		   }
		public static void main(String[] args) 
		{
			InterviewScriptStatic obj = new InterviewScriptStatic();
			InterviewScriptStatic obj2 = new InterviewScriptStatic();
			InterviewScriptStatic obj3 = new InterviewScriptStatic();
		       obj3.m1();
		   }
		}

