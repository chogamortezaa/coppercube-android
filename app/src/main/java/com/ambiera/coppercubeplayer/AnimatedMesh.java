package com.ambiera.coppercubeplayer;

import java.util.ArrayList;

public class AnimatedMesh
{
	public String Name;
	public ArrayList<FlaceAnimatedMeshSceneNode> AnimatedMeshesToLink; // only needed for the loading process because skinned meshes are loaded _after_ the 
	                                       								// scene nodes, so we can link them
	
	public AnimatedMesh()
	{
		
	}
			
	public AnimatedMesh clone()
	{
		AnimatedMesh clone = new AnimatedMesh();
		clone.Name = Name;
		return clone;
	}
	
	public int getFrameCount()
	{
		return 0;
	}
	
	public Box3dF getBoundingBox()
	{
		return new Box3dF();
	}
	
	public Box3dF getStaticCollisionBoundingBox()
	{
		return new Box3dF();
	}
	
	public Boolean isStatic()
	{
		return false;
	}
}

