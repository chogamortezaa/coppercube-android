package com.ambiera.coppercubeplayer;

import java.util.ArrayList;
public class BoundingBoxTriangleSelector extends MeshTriangleSelector 
{		
	public BoundingBoxTriangleSelector(Box3dF box, SceneNode scenenode)
	{
		super(null, scenenode, 0, 0);
		
		Node = scenenode;
			
		// create triangle array
		
		this.Triangles = new ArrayList<Triangle3d>();
		
		if (box != null)
		{
			Vect3dF[] edges = box.getEdges();
			
			this.Triangles.add(new Triangle3d( edges[3], edges[0], edges[2]));
			this.Triangles.add(new Triangle3d( edges[3], edges[1], edges[0]));

			this.Triangles.add(new Triangle3d( edges[3], edges[2], edges[7]));
			this.Triangles.add(new Triangle3d( edges[7], edges[2], edges[6]));

			this.Triangles.add(new Triangle3d( edges[7], edges[6], edges[4]));
			this.Triangles.add(new Triangle3d( edges[5], edges[7], edges[4]));

			this.Triangles.add(new Triangle3d( edges[5], edges[4], edges[0]));
			this.Triangles.add(new Triangle3d( edges[5], edges[0], edges[1]));

			this.Triangles.add(new Triangle3d( edges[1], edges[3], edges[7]));
			this.Triangles.add(new Triangle3d( edges[1], edges[7], edges[5]));

			this.Triangles.add(new Triangle3d(edges[0], edges[6], edges[2]));
			this.Triangles.add(new Triangle3d(edges[0], edges[4], edges[6]));
		}
	}
	
	
	// clones a triangle selector
	public TriangleSelector createClone(SceneNode node)
	{
		BoundingBoxTriangleSelector clone = new BoundingBoxTriangleSelector(null, node);
		clone.Triangles = Triangles;
		clone.Node = node;
		return clone;
	}
	
}

