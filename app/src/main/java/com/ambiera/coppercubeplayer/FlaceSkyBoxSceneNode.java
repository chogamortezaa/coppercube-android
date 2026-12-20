package com.ambiera.coppercubeplayer;
	
public class FlaceSkyBoxSceneNode extends FlaceMeshSceneNode 
{
	public FlaceSkyBoxSceneNode()
	{
	}
	
	 public void OnRegisterSceneNode(SceneManager mgr)
	{
		if (Visible)
		{
			mgr.registerNodeForRendering(this);
			super.OnRegisterSceneNode(mgr);
		}
	}
	
	
	 public void render(Renderer renderer)
	{
		CameraSceneNode cam = TheSceneManager.getActiveCamera();
		if (cam == null || OwnedMesh == null)
			return;
		
		Matrix4 translate = new Matrix4(false);
		AbsoluteTransformation.copyTo(translate);
		translate.setTranslation(cam.getAbsolutePosition());
		
		float viewDistance = (cam.getNearValue() + cam.getFarValue()) * 0.5f;
		Matrix4 scale = new Matrix4();
		scale.setScale(new Vect3dF(viewDistance, viewDistance, viewDistance));
						
		// Draw the sky box between the near and far clip plane

		renderer.setWorld(translate.multiply(scale));		
		renderer.drawMesh(OwnedMesh, false);
	}
	
	 public SceneNode createClone(SceneNode newparent, int oldNodeId, int newNodeId)
	{
		FlaceSkyBoxSceneNode c = new FlaceSkyBoxSceneNode();
		cloneMembers(c, newparent, oldNodeId, newNodeId);
			
		c.OwnedMesh = OwnedMesh;
		c.ReadonlyMaterials = ReadonlyMaterials;
				
		if (Box != null)
			c.Box = Box.clone();
		
		return c;
	}
	
	public String getTypeAsString()
	{
		return "sky";
	}
}

