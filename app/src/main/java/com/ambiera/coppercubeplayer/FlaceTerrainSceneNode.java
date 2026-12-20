package com.ambiera.coppercubeplayer;

public class FlaceTerrainSceneNode extends SceneNode 
{
	public Box3dF Box;
	
	public FlaceTerrainSceneNode()
	{
	}
	
		
	 public Box3dF getBoundingBox()
	{
		return Box;
	}
	
		
	 public SceneNode createClone(SceneNode newparent, int oldNodeId, int newNodeId)
	{
		 FlaceTerrainSceneNode c = new FlaceTerrainSceneNode();
		 cloneMembers(c, newparent, oldNodeId, newNodeId);
				
			if (Box != null)
				c.Box = Box.clone();

		return c;
	}
	
	public String getTypeAsString()
	{
		return "terrain";
	}
	
}

