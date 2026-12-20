package com.ambiera.coppercubeplayer;

import java.util.ArrayList;
public class MeshTriangleSelector extends TriangleSelector 
{
	protected SceneNode Node;
	protected ArrayList<Triangle3d> Triangles;
			
	public MeshTriangleSelector(Mesh mesh,SceneNode n, int materialToIgnore, int materialToIgnore2)
	{
		if (mesh == null)
			return;
						
		Node = n;
			
		// create triangle array
		
		Triangles = new ArrayList<Triangle3d>();
		
		for (int b=0; b<mesh.MeshBuffers.size(); ++b)
		{
			MeshBuffer mb = mesh.MeshBuffers.get(b);
			if (mb != null)
			{
				if (materialToIgnore != 0 && mb.Mat != null && mb.Mat.Type == materialToIgnore)
					continue;
				
				if (materialToIgnore2 != 0 && mb.Mat != null && mb.Mat.Type == materialToIgnore2)
					continue;				
				
				int idxcnt = mb.Indices.length;
				for (int j=0; j<idxcnt; j+=3)
				{
					S3DVertexUnified vtx1 = mb.Vertices[mb.Indices[j]];
					S3DVertexUnified vtx2 = mb.Vertices[mb.Indices[j+1]];
					S3DVertexUnified vtx3 = mb.Vertices[mb.Indices[j+2]];
					
					Triangles.add(new Triangle3d(vtx1.Pos, vtx2.Pos, vtx3.Pos));
				}
			}
		}
	}
	
	
	public static void getAllTriangles_static(Matrix4 transform, ArrayList<Triangle3d> outArray, SceneNode Node, ArrayList<Triangle3d> Triangles)
	{
		if (Node.AbsoluteTransformation == null)
			return;
			
		Matrix4 mat;
		
		if (transform != null)
			mat = transform.multiply(Node.AbsoluteTransformation);
		else
			mat = Node.AbsoluteTransformation;
			
		int i;
		
		if (mat.isIdentity())
		{
			// copy directly
			for (i=0; i<Triangles.size(); ++i)
				outArray.add(Triangles.get(i));
		}
		else
		{
			// transform before copying
			if (mat.isTranslateOnly())
			{
				// translate only
				for (i=0; i<Triangles.size(); ++i)
				{
					outArray.add(new Triangle3d(
						mat.getTranslatedVect(Triangles.get(i).pointA),
						mat.getTranslatedVect(Triangles.get(i).pointB),
						mat.getTranslatedVect(Triangles.get(i).pointC)));
				}
			}
			else
			{
				// do full transform
				for (i=0; i<Triangles.size(); ++i)
				{
					outArray.add(new Triangle3d(
						mat.getTransformedVect(Triangles.get(i).pointA),
						mat.getTransformedVect(Triangles.get(i).pointB),
						mat.getTransformedVect(Triangles.get(i).pointC)));
				}
			}
		}
	}
	
	 public void getAllTriangles(Matrix4 transform, ArrayList<Triangle3d> outArray)
	{
		getAllTriangles_static(transform, outArray, Node, Triangles);			
	}
	
	
	public void getTrianglesInBox(Box3dF box,Matrix4 transform, ArrayList<Triangle3d> outArray,boolean ignoreInvisibleItems)
	{
		// TODO: check bounding box
		
		if (ignoreInvisibleItems && Node != null && Node.Visible == false)
			return;
			
		getAllTriangles(transform, outArray);
	}
	
	
	// Returns the scenenode this selector is for
	public SceneNode getRelatedSceneNode()
	{
		return Node;
	}		
	 
	// clones a triangle selector
	public TriangleSelector createClone(SceneNode node)
	{
		MeshTriangleSelector clone = new MeshTriangleSelector(null, node, 0, 0);
		clone.Triangles = Triangles;
		clone.Node = node;
		return clone;
	}
	
}

