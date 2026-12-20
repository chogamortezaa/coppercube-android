package com.ambiera.coppercubeplayer;

	
public class FlaceCameraSceneNode extends CameraSceneNode 
{
	public boolean Active;
	
	public FlaceCameraSceneNode()
	{
	
	}
	
	 public SceneNode createClone(SceneNode newparent, int oldNodeId, int newNodeId)
	{
		FlaceCameraSceneNode c = new FlaceCameraSceneNode();
		cloneMembers(c, newparent, oldNodeId, newNodeId);
		
		c.Active = Active;
		
		if (Target != null)
			c.Target = Target.clone();
		
		if (UpVector != null)
			c.UpVector = UpVector.clone(); 
		
		if (Projection != null)
			c.Projection = Projection.clone();
		
		if (ViewMatrix != null)
			c.ViewMatrix = ViewMatrix.clone();

		c.Fovy = Fovy;
		c.Aspect = Aspect;
		c.ZNear = ZNear;
		c.ZFar = ZFar;
		
		if (Box != null)
			c.Box = Box.clone();
		
		return c;
	}
	
	public String getTypeAsString()
	{
		return "camera";
	}
}

