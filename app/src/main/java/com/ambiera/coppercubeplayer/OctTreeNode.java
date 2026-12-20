package com.ambiera.coppercubeplayer;

import java.util.ArrayList;

public class OctTreeNode 
{
	public ArrayList<Triangle3d> Triangles = new ArrayList<Triangle3d>();
	public Box3dF Box = new Box3dF();
	public ArrayList<OctTreeNode> Child = new ArrayList<OctTreeNode>(); // always 8 childs
	
	public OctTreeNode()
	{
	}
}

