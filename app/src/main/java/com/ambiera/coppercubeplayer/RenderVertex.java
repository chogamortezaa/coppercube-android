package com.ambiera.coppercubeplayer;

	
// render vertex for software rendering (RendererFlash10)
public class RenderVertex 
{	
	public Vect3dF pos3d; // x,y positions, z is depth and w is z
	public float w;
	
	public float screenx;	// x pixel position on screen
	public float screeny; // x pixel position on screen
			
	public float tCoord1x;
	public float tCoord1y;
	
	public float tCoord2x;
	public float tCoord2y;
	
	public int color;
	
	public Vect3dF normal;
		
	public RenderVertex()
	{
		
	}
	
	// clones only values needed before the projection transformation
	public RenderVertex partialClone()
	{
		RenderVertex r = new RenderVertex();
		r.pos3d = pos3d.clone();
		r.tCoord1x = tCoord1x;
		r.tCoord1y = tCoord1y;
		r.tCoord2x = tCoord2x;
		r.tCoord2y = tCoord2y;
		r.color = color;
		if (normal != null)
			r.normal = normal.clone();
		return r;
	}
	
	public static RenderVertex fromS3DVertex(S3DVertexUnified vtx,Matrix4 mattransform,boolean translateOnly,boolean needsNormals)
	{
		RenderVertex rvtx = new RenderVertex();
		
		if (translateOnly)
		{
			rvtx.pos3d = mattransform.getTranslatedVect(vtx.Pos);				
			rvtx.normal = vtx.Normal;
		}
		else
		{
			rvtx.pos3d = mattransform.getTransformedVect(vtx.Pos);
			if (needsNormals)
				rvtx.normal = mattransform.getRotatedVect(vtx.Normal);
			else
				rvtx.normal = vtx.Normal;
		}
		
		rvtx.tCoord1x = vtx.TCoords.X;
		rvtx.tCoord1y = vtx.TCoords.Y;
		
		rvtx.tCoord2x = vtx.TCoords2.X;
		rvtx.tCoord2y = vtx.TCoords2.Y;
		
		rvtx.color = vtx.Color;
		
		return rvtx;
	}
	
	
	
	public float getDistanceFrom(RenderVertex other)
	{
		float x = other.screenx - screenx;
		float y = other.screeny - screeny;
		return (float)Math.sqrt(x*x + y*y);
	}
}

