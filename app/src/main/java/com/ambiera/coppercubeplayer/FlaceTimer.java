package com.ambiera.coppercubeplayer;


public class FlaceTimer 
{
	//public static VirtualTimerSpeed:float = 1.0f;
	public static int VirtualTimerStopCounter = 0;
	public static int LastVirtualTime = 0;
	public static int StartRealTime = 0;
	public static int StaticTime = 0;
	
	public static int getCurrentTimeMs()
	{
		//java.util.Date d = new java.util.Date();
		//return d.getTime();
		//return java.lang.System.currentTimeMillis();
		
		// current second would be this:
		// return java.lang.System.nanoTime() / 1000000000;
		
		// so current milli second is this:
		return (int)((java.lang.System.nanoTime()) / 1000000);
	}


	public static boolean isStopped()
	{
		return VirtualTimerStopCounter != 0;
	}
	
	
	public static int getTime()
	{
		if (isStopped())
			return LastVirtualTime;
			
		//return LastVirtualTime + (u32)((StaticTime - StartRealTime) * VirtualTimerSpeed);
		return LastVirtualTime + (StaticTime - StartRealTime);
	}
	
	
	public static void tick()
	{
		StaticTime = getCurrentTimeMs();
	}
	
	
	public static void setTime(int t)
	{
		StaticTime = getCurrentTimeMs();
		LastVirtualTime = t;
		StartRealTime = StaticTime;
	}
	
	
	public static void stopTimer()
	{
		if (!isStopped())
		{
			// stop the virtual timer
			LastVirtualTime = getTime();
		}

		--VirtualTimerStopCounter;
	}
	
	
	public static void startTimer()
	{
		++VirtualTimerStopCounter;

		if (!isStopped())
		{
			// restart virtual timer
			setTime(LastVirtualTime);
		}
	}
	
	
	public static void initVirtualTimer()
	{
		StaticTime = getCurrentTimeMs();
		StartRealTime = StaticTime;
	}
}

