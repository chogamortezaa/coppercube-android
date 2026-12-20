package com.ambiera.coppercubeplayer;
	
public class Core
{
	public static final float PI					= 3.14159265359f;
	public static final float RECIPROCAL_PI			= 1.0f / PI;
	public static final float HALF_PI				= PI / 2.0f;
	public static final double PI64					= 3.1415926535897932384626433832795028841971693993751;
	public static final float DEGTORAD 				= PI / 180.0f;
	public static final float RADTODEG 				= 180.0f / PI;
	public static final float TOLERANCE 			= 0.000001f; // tolerance is bigger on android // 0.00000001f;
	
	public static float radToDeg(float radians)
	{
		return radians * RADTODEG;
	}
	
	public static float degToRad(float deg)
	{
		return deg * DEGTORAD;
	}
	
	public static boolean iszero(float a)
	{
		return (a < TOLERANCE) && (a > -TOLERANCE);
	}
	
	public static boolean isone(float a)
	{
		return (a + TOLERANCE >= 1) && (a - TOLERANCE <= 1);
	}
	
	public static boolean equals(float a,float b)
	{
		return (a + TOLERANCE >= b) && (a - TOLERANCE <= b);
	}

	public static double clamp(double n, double low, double high)
	{
		if (n < low)
			return low;
			
		if (n > high)
			return high;
			
		return n;
	}
	
	public static float clamp(float n,float low,float high)
	{
		if (n < low)
			return low;
			
		if (n > high)
			return high;
			
		return n;
	}
	
	public static int clamp(int n,int low,int high)
	{
		if (n < low)
			return low;
			
		if (n > high)
			return high;
			
		return n;
	}
	
	public static float fract(float n)
	{
		return n - (float)Math.floor(n);
	}
	
	
	public static float max3(float a,float b,float c)
	{
		if (a > b)
		{
			if (a > c)
				return a;
			
			return c;
		}
		
		if (b > c)
			return b;
			
		return c;
	}
	
	
	public static float min3(float a,float b,float c)
	{
		if (a < b)
		{
			if (a < c)
				return a;
			
			return c;
		}
		
		if (b < c)
			return b;
			
		return c;
	}
	
	public static float sgn(float a)
	{
		if (a > 0.0f) 
			return 1.0f;

		if (a < 0.0f) 
			return -1.0f;

		return 0.0f;
	}
}
