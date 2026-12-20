package com.ambiera.coppercubeplayer;
	public class SkinnedMeshWeight
	{		
		public int buffer_id;
		public int vertex_id;
		public float strength;
		
		// private, to be used during skinning only
		public Vect3dF StaticPos;
		public Vect3dF StaticNormal;
		
		public SkinnedMeshWeight()
		{
			
		}
    }
    
