package com.ambiera.coppercubeplayer;

import java.util.ArrayList;

public class OctTreeTriangleSelector  extends TriangleSelector 
{
	private int DebugNodeCount = 0;
	private int DebugPolyCount = 0;
	private int MinimalPolysPerNode = 0;
	private OctTreeNode Root;
	private ArrayList<Triangle3d> Triangles;
	private SceneNode Node;
	
	public OctTreeTriangleSelector(Mesh mesh,FlaceMeshSceneNode scenenode,int minimalPolysPerNode, int materialToIgnore, int materialToIgnore2)
	{			
		this.DebugNodeCount = 0;
		this.DebugPolyCount = 0;
		
		if (minimalPolysPerNode <= 0)
			this.MinimalPolysPerNode = 64; //32;
		else
			this.MinimalPolysPerNode = minimalPolysPerNode;
		
		if (mesh == null)
			return;
		
		this.Node = scenenode;
		this.Root = new OctTreeNode();
		this.Triangles = new ArrayList<Triangle3d>(); // Additional array to store all triangles to be able to return all quickly without iterating the tree
		
		// create triangle array
			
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
					
					Triangle3d tri = new Triangle3d(vtx1.Pos, vtx2.Pos, vtx3.Pos);
					this.Root.Triangles.add(tri);
					this.Triangles.add(tri); // also store all triangles in a separate array to be able to retrieve all later
				}
			}
		}
		
		this.constructTree(this.Root);
		
		Debug.print("Constructed Octtree with " + this.DebugNodeCount + 
			" nodes and triangles:" + this.DebugPolyCount);
		
	}

	private void constructTree(OctTreeNode node)
	{	
		++this.DebugNodeCount;
		
		node.Box.MinEdge = node.Triangles.get(0).pointA.clone();
		node.Box.MaxEdge = node.Box.MinEdge.clone();
		
		Triangle3d tri;
		int cnt = node.Triangles.size();
		int i;
		
		for (i=0; i<cnt; ++i)
		{
			tri = node.Triangles.get(i);
			node.Box.addInternalPointByVector(tri.pointA);
			node.Box.addInternalPointByVector(tri.pointB);
			node.Box.addInternalPointByVector(tri.pointC);
		}
		
		if (!node.Box.MinEdge.equals(node.Box.MaxEdge) && cnt > this.MinimalPolysPerNode)
		{		
			Vect3dF middle = node.Box.getCenter();
			Vect3dF[] edges = node.Box.getEdges();
			Box3dF box = new Box3dF();
			
			for (int ch=0; ch<8; ++ch)
			{
				ArrayList<Triangle3d> keepTriangles = new ArrayList<Triangle3d>();
				box.MinEdge = middle.clone();
				box.MaxEdge = middle.clone();
				box.addInternalPointByVector(edges[ch]);
				
				node.Child.add(new OctTreeNode());

				for (i=0; i<node.Triangles.size(); ++i)
				{
					tri = node.Triangles.get(i);
					
					if (tri.isTotalInsideBox(box))
						node.Child.get(ch).Triangles.add(tri);
					else
						keepTriangles.add(tri);
				}
				
				node.Triangles = keepTriangles;
				
				if (node.Child.get(ch).Triangles.size() == 0)
					node.Child.set(ch, null);
				else
					this.constructTree(node.Child.get(ch));
			}	
		}
		
		if (node.Triangles != null)
			this.DebugPolyCount += node.Triangles.size();
	}

	
	public void getAllTriangles(Matrix4 transform, ArrayList<Triangle3d> outArray)
	{
		MeshTriangleSelector.getAllTriangles_static(transform, outArray, Node, Triangles);
	}
	


	/**
	 * Returns all triangles inside a bounding box, for the scene node associated with this selector. This method will 
	 * return at least the triangles that intersect the box, but may return other (well)triangles.
	 * @public
	 * @param box {Box3d} 
	 * @param transform {Matrix4} a transformation matrix which transforms all triangles before returning them
	 * @param outArray {Array} output array of the triangles
	 * @returns the new CL3D.TriangleSelector
	 */
	public void getTrianglesInBox(Box3dF box,Matrix4 transform, ArrayList<Triangle3d> outArray,boolean ignoreInvisibleItems)
	{
		if (this.Node.AbsoluteTransformation == null)
			return;
			
		if (ignoreInvisibleItems && Node != null && Node.Visible == false)
			return;
			
		Matrix4 mat = new Matrix4();
		Box3dF invbox = box.clone();

		if (this.Node != null)
		{
			mat = this.Node.AbsoluteTransformation.clone();
			mat.makeInverse();
			mat.transformBoxEx(invbox);
		}

		mat.makeIdentity();

		if (transform != null)
			mat = transform.clone();

		if (this.Node != null)
			mat = mat.multiply(this.Node.AbsoluteTransformation);

		if (this.Root != null)
		{
			this.getTrianglesFromOctTree(this.Root, outArray, invbox, mat);
		}
	}


	private void getTrianglesFromOctTree(OctTreeNode node, ArrayList<Triangle3d> outArray,Box3dF box,Matrix4 transform)
	{
		if (!node.Box.intersectsWithBox(box))
			return;
			
		int cnt = node.Triangles.size();

		int i;
		
		if (transform.isIdentity())
		{
			// copy directly
			for (i=0; i<cnt; ++i)
				outArray.add(node.Triangles.get(i));
		}
		else
		{
			// transform before copying
			
			if (transform.isTranslateOnly())
			{
				// translate only
				for (i=0; i<cnt; ++i)
				{
					outArray.add(new Triangle3d(
						transform.getTranslatedVect(node.Triangles.get(i).pointA),
						transform.getTranslatedVect(node.Triangles.get(i).pointB),
						transform.getTranslatedVect(node.Triangles.get(i).pointC)));
				}
			}
			else
			{
				// do full transform
				for (i=0; i<cnt; ++i)
				{
					outArray.add(new Triangle3d(
						transform.getTransformedVect(node.Triangles.get(i).pointA),
						transform.getTransformedVect(node.Triangles.get(i).pointB),
						transform.getTransformedVect(node.Triangles.get(i).pointC)));
				}
			}
		}
		
		// also for children

		for (i=0; i<node.Child.size(); ++i)
		{
			OctTreeNode c = node.Child.get(i);
			if (c != null)
				this.getTrianglesFromOctTree(c, outArray, box, transform);
		}
	}
	
	
	// Returns the scenenode this selector is for
	public SceneNode getRelatedSceneNode()
	{
		return Node;
	}		
	
	private OctTreeNode createOcTreeNodeClone(OctTreeNode toclone)
	{
		OctTreeNode clone = new OctTreeNode();
		clone.Triangles = toclone.Triangles;
		clone.Box = toclone.Box.clone();
		
		for (int i=0; i<toclone.Child.size(); ++i)
		{
			OctTreeNode c = toclone.Child.get(i);
			OctTreeNode clonedchild = null;
			
			if (c != null)
				clonedchild = this.createOcTreeNodeClone(c);
			
			clone.Child.add(clonedchild);
		}
		
		return clone;
	}
	
	// clones a triangle selector
	public TriangleSelector createClone(SceneNode node)
	{
		OctTreeTriangleSelector clone = new OctTreeTriangleSelector(null, (FlaceMeshSceneNode)node, this.MinimalPolysPerNode, 0, 0);
		clone.Triangles = Triangles;
		clone.Node = node;
		clone.Root = null;
		
		if (Root != null)
			clone.Root = createOcTreeNodeClone(Root);
			
		return clone;
	}
	
	
} // end class
    
