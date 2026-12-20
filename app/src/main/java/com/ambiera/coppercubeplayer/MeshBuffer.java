package com.ambiera.coppercubeplayer;

import java.util.ArrayList;

public class MeshBuffer
{
	public static final int EVT_STANDARD = 0;
	public static final int EVT_2TCOORDS = 1;
	public static final int EVT_TANGENTS = 2;

	public Box3dF Box;
	public Material Mat;
	public int[] Indices; // u16
	//public ArrayList<S3DVertexUnified> Vertices; // S3DVertexUnified instead of (S3DVertex or S3DVertex2TCoords or S3DVertexTangents)
	public S3DVertexUnified[] Vertices;
	
	public int VertexType;
	public RendererNativeArray RendererBufferObject; // to be used by the renderer, usually a RendererNativeArray
	public boolean OnlyPositionsChanged = false;
	public boolean UpdateContentOnly = false;
	
	public Vect3dF[] Binormals = null;
	public Vect3dF[] Tangents= null;
	
	public Matrix4 Transformation; // usually null, only used for rigid bodies in skinned meshes
	
	public MeshBuffer()
	{
		Mat = new Material();
		Indices = null;
		Vertices = null; //new ArrayList<S3DVertexUnified>();
		RendererBufferObject = null;
	}
	
	public int getVertexCount()
	{
		if (Vertices != null)
			return Vertices.length;
			
		return 0;
	}		
	
	public MeshBuffer clone()
	{
		MeshBuffer mb = new MeshBuffer();
		
		if (Box != null)
			mb.Box = Box.clone();
			
		if (Mat != null)
			mb.Mat = Mat.clone();
			
		if (Indices != null)
			mb.Indices = Indices.clone();
			
		if (Vertices != null)
			mb.Vertices = Vertices.clone();
		
		if (Binormals != null)
			mb.Binormals = Binormals.clone();
		
		if (Binormals != null)
			mb.Tangents = Tangents.clone();
			
		mb.VertexType = VertexType;
		
		return mb;						
	}
	
	
	public void recalculateBoundingBox()
	{
		if (Vertices == null || Vertices.length == 0)
			Box.reset(0,0,0);
		else
		{
			S3DVertexUnified vtx = Vertices[0];
			Box.resetByVector(vtx.Pos);
			
			for (int i=1; i<Vertices.length; ++i)
			{
				vtx = Vertices[i];
				Box.addInternalPointByVector(vtx.Pos);
			}
		}
	}
	
	public void update(boolean onlyPositionsChanged, boolean updateContentOnly)
	{
		// marks this buffer to be needed to be updated
		
		if (updateContentOnly)
			this.UpdateContentOnly = true;
		else
		if (onlyPositionsChanged)
			this.OnlyPositionsChanged = true;
		else
			this.RendererBufferObject = null;		
	}
}

