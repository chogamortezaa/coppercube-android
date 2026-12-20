package com.ambiera.coppercubeplayer;
		
public class ActionCloneSceneNode extends Action
{
	public int SceneNodeToClone;
	public boolean CloneCurrentSceneNode;
	public ActionHandler TheActionHandler;
		
	public ActionCloneSceneNode()
	{			
	}		
	
	public Action createClone(int oldNodeId, int newNodeId)
	{
		ActionCloneSceneNode a = new ActionCloneSceneNode();
		a.SceneNodeToClone = SceneNodeToClone;
		a.CloneCurrentSceneNode = CloneCurrentSceneNode;
		a.TheActionHandler = (TheActionHandler != null) ? TheActionHandler.createClone(oldNodeId, newNodeId) : null;
		
		if (a.SceneNodeToClone == oldNodeId)
			a.SceneNodeToClone = newNodeId;
		return a;
	}
	
	public void execute(SceneNode currentNode, SceneManager sceneManager)
	{
		if (currentNode == null || sceneManager == null)
			return;

		SceneNode nodeToHandle = null;
		if (CloneCurrentSceneNode)
			nodeToHandle = currentNode;
		else
		if (SceneNodeToClone != -1)
			nodeToHandle = sceneManager.getSceneNodeFromId(SceneNodeToClone);
		
		if (nodeToHandle != null)
		{
			int oldId = nodeToHandle.Id;
			int newId = -1;
			
			// get new, unused id
			
			for (int tries=0; tries<1000; ++tries)
			{
				int testId = (int)(Math.random()*10000)+10;
				
				if (sceneManager.getSceneNodeFromId(testId) == null)
				{
					newId = testId;
					break;
				}
			}
		
			SceneNode cloned = nodeToHandle.createClone(nodeToHandle.Parent, oldId, newId);
			
			if (cloned != null)
			{
				cloned.Id = newId;
				nodeToHandle.Parent.addChild(cloned);
				
				// update refernced ids which haven't been updated yet
				
				sceneManager.replaceAllReferencedNodes(nodeToHandle, cloned);
				
				// also clone collision detection of the node in the world
				
				TriangleSelector selector = nodeToHandle.Selector;
				if (selector != null)
				{
					TriangleSelector newSelector = selector.createClone(cloned);
					if (newSelector != null)
					{
						// set to node

						cloned.Selector = newSelector;

						// also, copy into world

						if (sceneManager.CollisionWorld != null) 
							sceneManager.CollisionWorld.addSelector(newSelector);
					}
				}
				
				// run action on clone
			
				if (TheActionHandler != null && cloned != null)
					TheActionHandler.execute(cloned);
			}
		}
	}
}

