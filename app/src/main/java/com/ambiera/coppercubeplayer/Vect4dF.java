package com.ambiera.coppercubeplayer;

public class Vect4dF 
{
	public float X;
	public float Y;
	public float Z;
	public float W;
	
	public Vect4dF(float x,float y,float z,float w)
	{
		X = x;
		Y = y;
		Z = z;
		W = w;
	}
	
	public Vect4dF()
	{
		X = 0;
		Y = 0;
		Z = 0;
		W = 0;
	}
	
	public Vect4dF clone()
	{
		return new Vect4dF(X,Y,Z,W);
	}
}

