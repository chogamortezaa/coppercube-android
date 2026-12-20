package com.ambiera.coppercubeplayer;

import java.util.ArrayList;

public class TriangleSelector 
{
	public TriangleSelector()
	{
	}
	
	public void getAllTriangles(Matrix4 transform, ArrayList<Triangle3d> outArray)
	{

	}
	
	public void getTrianglesInBox(Box3dF box,Matrix4 transform, ArrayList<Triangle3d> outArray, boolean ignoreInvisibleItems)
	{
		getAllTriangles(transform, outArray);
	}
	
	// Returns the scenenode this selector is for
	public SceneNode getRelatedSceneNode()
	{
		return null;
	}
	
	// If there are multiple scene nodes in this selector, it is possible to let it ignore one 
	// specific node, for example to prevent colliding it against itself. Note: this doesn't work in all implementations
	public void setNodeToIgnore(SceneNode node)
	{
		// to be implemented in derived selectors
	}
	
	// clones a triangle selector
	public TriangleSelector createClone(SceneNode node)
	{
		// to be implemented in derived selectors
		return null;
	}
}

