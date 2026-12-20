package com.ambiera.coppercubeplayer;

	
public class FlaceMeshSceneNode extends SceneNode 
{
	public Mesh OwnedMesh;
	public boolean ReadonlyMaterials;
	public Box3dF Box;
	public boolean DoesCollision;
	
	public FlaceMeshSceneNode()
	{
		DoesCollision = false;
	}
	
	 public Box3dF getBoundingBox()
	{
		return Box;
	}
	
	 public void OnRegisterSceneNode(SceneManager mgr)
	{
		if (Visible)
		{
			boolean hasTransparentMaterials = false;
			boolean hasSolidMaterials = false;
			
			if (OwnedMesh != null)
			{
				for (int i=0; i<OwnedMesh.MeshBuffers.size(); ++i)
				{
					MeshBuffer buf = OwnedMesh.MeshBuffers.get(i);
					if (buf.Mat.isTransparent())
						hasTransparentMaterials = true;
					else
						hasSolidMaterials = true;					
				}
			}
			
			if (hasTransparentMaterials)
				mgr.registerNodeForRendering(this, SceneManager.REGISTER_MODE_TRANSPARENT);

			if (hasSolidMaterials)
				mgr.registerNodeForRendering(this, SceneManager.REGISTER_MODE_DEFAULT);
				
			super.OnRegisterSceneNode(mgr);
		}
	}
	
	
	public void render(Renderer renderer)
	{
		//renderer.setWorld(AbsoluteTransformation);
		//renderer.drawMesh(OwnedMesh, true);
		
		if (OwnedMesh != null)
		{
			renderer.setWorld(AbsoluteTransformation);
			
			boolean trans = TheSceneManager.getCurrentRenderMode() == SceneManager.RENDER_MODE_TRANSPARENT; 
					
			for (int i=0; i<OwnedMesh.MeshBuffers.size(); ++i)
			{
				MeshBuffer buf = OwnedMesh.MeshBuffers.get(i);
				if ( trans == buf.Mat.isTransparent() )
				{
					renderer.setMaterial(buf.Mat, true);
					renderer.drawMeshBuffer(buf, true);
				}					
			}
		}
	}
	
	
	 public int getMaterialCount()
	{
		if (OwnedMesh != null)
			return OwnedMesh.MeshBuffers.size();
			
		return 0;
	}
	
	 public Material getMaterial(int i)
	{
		if (OwnedMesh != null)
		{
			if (i>=0 && i<OwnedMesh.MeshBuffers.size())
			{
				MeshBuffer buf = OwnedMesh.MeshBuffers.get(i);
				return buf.Mat;
			}
		}
		return null;
	}
	
	 public SceneNode createClone(SceneNode newparent, int oldNodeId, int newNodeId)
	{
		FlaceMeshSceneNode c = new FlaceMeshSceneNode();
		cloneMembers(c, newparent, oldNodeId, newNodeId);
			
		if (OwnedMesh != null)
			c.OwnedMesh = OwnedMesh.clone();
			
		c.ReadonlyMaterials = ReadonlyMaterials;
		c.DoesCollision = DoesCollision;
				
		if (Box != null)
			c.Box = Box.clone();
		
		return c;
	}
	
	public String getTypeAsString()
	{
		return "mesh";
	}
}

