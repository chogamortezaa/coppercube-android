package com.ambiera.coppercubeplayer;

public class FlaceLightSceneNode extends SceneNode 
{
	public Box3dF Box;
	public Light LightData;
	
	public FlaceLightSceneNode()
	{
		LightData = new Light();
	}
	
	public void OnRegisterSceneNode(SceneManager mgr)
	{
		if (Visible)
			mgr.registerNodeForRendering(this, SceneManager.REGISTER_MODE_LIGHTS);
		
		super.OnRegisterSceneNode(mgr);
		LightData.position = getAbsolutePosition();
	}
	
	 public Box3dF getBoundingBox()
	{
		return Box;
	}
	
	
	 public void render(Renderer renderer)
	{
		 if (LightData.IsDirectional)
			renderer.setDirectionalLight(LightData);
		else
			renderer.addDynamicLight(LightData);
	}
	
	 public SceneNode createClone(SceneNode newparent, int oldNodeId, int newNodeId)
	{
		FlaceLightSceneNode c = new FlaceLightSceneNode();
		cloneMembers(c, newparent, oldNodeId, newNodeId);
			
		if (LightData != null)
			c.LightData = LightData.clone();
		
		if (Box != null)
			c.Box = Box.clone();
		
		return c;
	}
	
	public String getTypeAsString()
	{
		return "light";
	}
	
}

