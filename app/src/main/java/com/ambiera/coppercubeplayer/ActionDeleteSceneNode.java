package com.ambiera.coppercubeplayer;
		
public class ActionDeleteSceneNode extends Action
{
	public int SceneNodeToDelete;
	public boolean DeleteCurrentSceneNode;
	public int TimeAfterDelete;
	
	public ActionDeleteSceneNode()
	{			
	}		
	
	public Action createClone(int oldNodeId, int newNodeId)
	{
		ActionDeleteSceneNode a = new ActionDeleteSceneNode();
		a.SceneNodeToDelete = SceneNodeToDelete;
		a.DeleteCurrentSceneNode = DeleteCurrentSceneNode;
		a.TimeAfterDelete = TimeAfterDelete;
		
		if (a.SceneNodeToDelete == oldNodeId)
			a.SceneNodeToDelete = newNodeId;
		return a;
	}
	
	public void execute(SceneNode currentNode, SceneManager sceneManager)
	{
		if (currentNode == null || sceneManager == null)
			return;

		SceneNode nodeToHandle = null;
		if (DeleteCurrentSceneNode)
			nodeToHandle = currentNode;
		else
		if (SceneNodeToDelete != -1)
			nodeToHandle = sceneManager.getSceneNodeFromId(SceneNodeToDelete);
		
		if (nodeToHandle != null)
			sceneManager.addToDeletionQueue(nodeToHandle, TimeAfterDelete);
	}
}

