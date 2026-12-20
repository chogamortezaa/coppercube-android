package com.ambiera.coppercubeplayer;

import java.util.ArrayList;

public class MetaTriangleSelector extends TriangleSelector 
{
	private ArrayList<TriangleSelector> Selectors;
	private SceneNode NodeToIgnore;
	
	public MetaTriangleSelector()
	{
		Selectors = new ArrayList<TriangleSelector>();
	}
	
	 public void getAllTriangles(Matrix4 transform, ArrayList<Triangle3d> outArray)
	{			
		SceneNode nodeToIgnore = NodeToIgnore;
		
		for (int i=0; i<Selectors.size(); ++i)
		{
			TriangleSelector sel = Selectors.get(i);
			
			if (nodeToIgnore != null && sel.getRelatedSceneNode() == nodeToIgnore)
				continue;
				
			sel.getAllTriangles(transform, outArray);
		}				
	}
	
	 public void getTrianglesInBox(Box3dF box,Matrix4 transform, ArrayList<Triangle3d> outArray,boolean ignoreInvisibleItems)
	{
		SceneNode nodeToIgnore = NodeToIgnore;
		
		for (int i=0; i<Selectors.size(); ++i)
		{
			TriangleSelector sel = Selectors.get(i);
			
			if (nodeToIgnore != null && sel.getRelatedSceneNode() == nodeToIgnore)
				continue;
			
			sel.getTrianglesInBox(box, transform, outArray, ignoreInvisibleItems);
		}
		
	}
	
	public void addSelector(TriangleSelector t)
	{
		Selectors.add(t);
	}	
	
	public void removeSelector(TriangleSelector t)
	{
		for (int i = 0; i<Selectors.size(); ++i)
		{
			TriangleSelector oa = Selectors.get(i);
			if (oa == t)
			{
				Selectors.remove(i);
				return;
			}				
		}
	}	

	
	public void clear()
	{
		Selectors = new ArrayList<TriangleSelector>();
	}
	

	// If there are multiple scene nodes in this selector, it is possible to let it ignore one 
	// specific node, for example to prevent colliding it against itself. Note: this doesn't work in all implementations
	public void setNodeToIgnore(SceneNode node)
	{
		NodeToIgnore = node;
	}
	
}

