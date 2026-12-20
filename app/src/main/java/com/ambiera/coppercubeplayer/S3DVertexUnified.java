package com.ambiera.coppercubeplayer;

public class S3DVertexUnified
{
	public Vect3dF Pos;
	public Vect3dF Normal;
	public int Color;
	public Vect2dF TCoords;		
	public Vect2dF TCoords2;		
	
	public S3DVertexUnified()
	{
	}
	
	public static S3DVertexUnified createInitialized()
	{
		S3DVertexUnified vtxstd = new S3DVertexUnified();
		vtxstd.Pos = new Vect3dF();
		vtxstd.Normal = new Vect3dF();
		vtxstd.Color = 0xff404040; //0xffffffff;
		vtxstd.TCoords = new Vect2dF();
		vtxstd.TCoords2 = new Vect2dF();
		
		return vtxstd;
	}
}

