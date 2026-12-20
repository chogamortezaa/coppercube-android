package com.ambiera.coppercubeplayer;

import java.util.ArrayList;

public class Mesh 
{
	public ArrayList<MeshBuffer> MeshBuffers; // MeshBuffer
	public Box3dF Box;
	
	public Mesh()
	{
		MeshBuffers = new ArrayList<MeshBuffer>();
	}
	
	public void AddMeshBuffer(MeshBuffer buf)
	{
		MeshBuffers.add(buf);
	}
	
	public Mesh clone()
	{
		Mesh mesh = new Mesh();
		
		if (MeshBuffers != null)
		{
			for (int i=0; i<MeshBuffers.size(); ++i)
				mesh.MeshBuffers.add(MeshBuffers.get(i).clone());
		}
		
		return mesh;
	}
	
	public int GetPolyCount()
	{
		int cnt = 0;
		
		if (this.MeshBuffers != null)
		{
			for (int i=0; i<this.MeshBuffers.size(); ++i)
				if (this.MeshBuffers.get(i).Indices != null)
					cnt += this.MeshBuffers.get(i).Indices.length;
		}
				
		return cnt / 3;
	}
}

