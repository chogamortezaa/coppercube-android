package com.ambiera.coppercubeplayer;
	
public class Line3D
{
	public Vect3dF start = new Vect3dF();
	public Vect3dF end = new Vect3dF();
	
	public Line3D()
	{
	}
	
	public Vect3dF getVector()
	{
		return end.substract(start);
	}
	
	public float getLength()
	{
		return getVector().getLength();
	}
}

