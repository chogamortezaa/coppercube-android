package com.ambiera.coppercubeplayer;

public class FlaceDummyTransformationSceneNode extends SceneNode 
{
	public Box3dF Box;
	public Matrix4 RelativeTransformationMatrix;
	
	public FlaceDummyTransformationSceneNode()
	{
		RelativeTransformationMatrix = new Matrix4();
	}
	
		
	 public Box3dF getBoundingBox()
	{
		return Box;
	}
	
			
	public Matrix4 getRelativeTransformation()
	{
		return RelativeTransformationMatrix;
	}
	
	 public SceneNode createClone(SceneNode newparent, int oldNodeId, int newNodeId)
	{
		FlaceDummyTransformationSceneNode c = new FlaceDummyTransformationSceneNode();
		cloneMembers(c, newparent, oldNodeId, newNodeId);
				
		if (Box != null)
			c.Box = Box.clone();
			
		if (RelativeTransformationMatrix != null)
			c.RelativeTransformationMatrix = RelativeTransformationMatrix;
		
		return c;
	}
	
}

