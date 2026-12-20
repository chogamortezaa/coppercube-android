package com.ambiera.coppercubeplayer;
	
// this is an object for returning meta data: some info about the object and the object itself
	
public class jsretobj
{	
	public jsretobj()
	{
		retType = 0;
	}
	
	public void setRetBool(boolean v)
	{
		retType = 1;
		retFloat = v ? 1 : 0;
	}
	
	public void setRetVect(jsretvector3d v)
	{
		retType = 2;
		retVect = v;
	}
	
	public void setRetFloat(float v)
	{
		retType = 1;
		retFloat = v;
	}
	
	public void setRetString(String v)
	{
		retType = 3;
		retString = v;
	}
	
	public int retType; // 0 = retObj, 1 = retFloat; 2 = retVect; 3 = retString
	
	public Object retObj;
	public float retFloat;
	public jsretvector3d retVect;
	public String retString;
}