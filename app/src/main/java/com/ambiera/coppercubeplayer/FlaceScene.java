package com.ambiera.coppercubeplayer;

import java.util.ArrayList;

public class FlaceScene 
{
	public String Name;
	public SceneNode RootNode;
	public SceneManager TheSceneManager;
	public int BackgroundColor;
	
	// runtime generated data
	public boolean WasAlreadyActivatedOnce;
				
	public FlaceScene()
	{
		Name = "";
		RootNode = new SceneNode();
		RootNode.Id = -1;
		TheSceneManager = new SceneManager(RootNode);
		RootNode.TheSceneManager = TheSceneManager;
		WasAlreadyActivatedOnce = false;
	}
	
	
	public MetaTriangleSelector createCollisionGeometry(boolean storeInNodes, MetaTriangleSelector selectorToReuse)
	{
		ArrayList<SceneNode> ar = TheSceneManager.getAllSceneNodesOfType(FlaceMeshSceneNode.class);
		if (ar == null)
			return null;
			
		MetaTriangleSelector metaselector = null;
		if (selectorToReuse != null)
		{
			selectorToReuse.clear();
			metaselector = selectorToReuse;
		}
		else
		{
			metaselector = new MetaTriangleSelector();
		}
		
		// static meshes 
		
		for (int i=0; i<ar.size(); ++i)
		{
			SceneNode nodeToTest = ar.get(i);
			FlaceMeshSceneNode fnode = (nodeToTest instanceof FlaceMeshSceneNode) ? (FlaceMeshSceneNode)nodeToTest : null;
			FlaceSkyBoxSceneNode skynode = (nodeToTest instanceof FlaceSkyBoxSceneNode) ? (FlaceSkyBoxSceneNode)nodeToTest : null;
			
			if (skynode == null && fnode != null && fnode.DoesCollision)
			{
				TriangleSelector selector = null;
				
				if (fnode.Selector != null)
					selector = fnode.Selector;
				else
				{
					int materialTypeToIgnore = 0;
					int materialTypeToIgnore2 = 0;
					
					if (fnode.Parent != null && (fnode.Parent instanceof FlaceTerrainSceneNode))
					{
						materialTypeToIgnore = Material.EMT_TRANSPARENT_ALPHA_CHANNEL_REF;
						materialTypeToIgnore2 = Material.EMT_TRANSPARENT_ALPHA_CHANNEL_REF_MOVING_GRASS;
					}
				
					if (fnode.OwnedMesh != null && fnode.OwnedMesh.GetPolyCount() > 100)
						selector = new OctTreeTriangleSelector(fnode.OwnedMesh, fnode, 64, materialTypeToIgnore, materialTypeToIgnore2);
					else
						selector = new MeshTriangleSelector(fnode.OwnedMesh, fnode, materialTypeToIgnore, materialTypeToIgnore2);
				}
				
				if (storeInNodes && fnode.Selector == null)
					fnode.Selector = selector;
				
				metaselector.addSelector(selector);
			}
		}
		
		// static animated meshes
		
		ar = TheSceneManager.getAllSceneNodesOfType(FlaceAnimatedMeshSceneNode.class);
		
		for (int i=0; i<ar.size(); ++i)
		{
			FlaceAnimatedMeshSceneNode fanimnode = (FlaceAnimatedMeshSceneNode)ar.get(i);
			
			if (fanimnode != null && fanimnode.Mesh != null && fanimnode.Mesh.isStatic() &&
				!fanimnode.Mesh.getStaticCollisionBoundingBox().isEmpty() )
			{
				TriangleSelector selector = null;
				
				if (fanimnode.Selector != null)
					selector = fanimnode.Selector;
				else
					selector = new BoundingBoxTriangleSelector(fanimnode.Mesh.getStaticCollisionBoundingBox(), fanimnode);
				
				if (storeInNodes && fanimnode.Selector == null)
					fanimnode.Selector = selector;
				
				metaselector.addSelector(selector);
			}
		}
		
		return metaselector;
	}
}

