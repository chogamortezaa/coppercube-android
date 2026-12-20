package com.ambiera.coppercubeplayer;

import java.util.ArrayList;
	public class MeshCache
	{
		private ArrayList<AnimatedMesh> Meshes; // AnimatedMesh
		
		public MeshCache()
		{
			Meshes = new ArrayList<AnimatedMesh>();
		}
		
		
		public AnimatedMesh getMeshFromName(String name)
		{
			for (int i=0; i<Meshes.size(); ++i)
			{
				AnimatedMesh t = Meshes.get(i);
				if (t.Name.equals(name))
					return t;
			}
			
			return null;
		}
		
		
		public void addMesh(AnimatedMesh t)
		{
			if (t != null)
			{
				if (getMeshFromName(t.Name) != null)
					Debug.print("ERROR! Cannot add the mesh multiple times: " + t.Name);
				//else
				//	Debug.pr((int)"adding mesh: " + t.Name);
					
				Meshes.add(t);
			}
		}
    }
    
