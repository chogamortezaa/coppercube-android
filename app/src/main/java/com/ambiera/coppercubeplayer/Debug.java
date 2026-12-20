package com.ambiera.coppercubeplayer;

	
public class Debug
{				
	public static void printError(Error err, String msg)
	{
		//dump(msg + err.message + " stack: " + err.getStackTrace(), ERROR);
	}
	
	public static void print(String msg)
	{
		System.out.println(msg);
	}
	
} // end class
