package com.ambiera.coppercubeplayer;

	
public class ColorTool 
{
	public static int getAlpha(int clr)
	{
		return ((clr & 0xFF000000) >>> 24);
	}
	
	public static int getRed(int clr)
	{
		return ((clr & 0x00FF0000) >> 16);
	}
	
	public static int getGreen(int clr)
	{
		return ((clr & 0x0000FF00) >> 8);
	}
	
	public static int getBlue(int clr)
	{
		return ((clr & 0x000000FF));
	}
	
	public static int getClr(int a,int r,int g,int b)
	{
		a = a & 0xff;
		r = r & 0xff;
		g = g & 0xff;
		b = b & 0xff;
		
		return (a<<24) | (r<<16) | (g<<8) | b;
	}	
	
	public static int toColor(ColorF clr)
	{
		return getClr((int)(clr.a * 255.0), (int)(clr.r * 255.0), (int)(clr.g * 255.0), (int)(clr.b * 255.0));
	}
	
	public static ColorF getColorF(int clr)
	{
		ColorF c = new ColorF();
		c.r = getRed(clr) / 255.0f;
		c.g = getGreen(clr) / 255.0f;
		c.b = getBlue(clr) / 255.0f;
		c.a = getAlpha(clr) / 255.0f;
		return c;
	}

	public static int getInterpolated(int clr1,int clr2,float f)
	{
		float invf = 1.0f - f;
		return getClr(128,
			(int)(getRed  (clr1)*f + getRed  (clr2)*invf),
			(int)(getGreen(clr1)*f + getGreen(clr2)*invf),
			(int)(getBlue (clr1)*f + getBlue (clr2)*invf));
	}
	
	public static int getInterpolatedWithAlpha(int clr1,int clr2, float f)
	{
		float invf = 1.0f - f;
		return getClr(
				(int)(getAlpha(clr1)*f + getAlpha(clr2)*invf),
				(int)(getRed  (clr1)*f + getRed  (clr2)*invf),
				(int)(getGreen(clr1)*f + getGreen(clr2)*invf),
				(int)(getBlue (clr1)*f + getBlue (clr2)*invf));
	}
}

