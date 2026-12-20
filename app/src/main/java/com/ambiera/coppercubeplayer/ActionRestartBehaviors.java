package com.ambiera.coppercubeplayer;
		
    public class ActionRestartBehaviors extends Action
	{
		public int SceneNodeToRestart;
		public boolean ChangeCurrentSceneNode;
				
		public ActionRestartBehaviors()
		{			
		}	
		
		public Action createClone(int oldNodeId, int newNodeId)
		{
			ActionRestartBehaviors a = new ActionRestartBehaviors();
			a.SceneNodeToRestart = SceneNodeToRestart;
			a.ChangeCurrentSceneNode = ChangeCurrentSceneNode;
			
			if (a.SceneNodeToRestart == oldNodeId)
				a.SceneNodeToRestart = newNodeId;
			return a;
		}
		
		public void execute(SceneNode currentNode,SceneManager sceneManager)
		{
			if (currentNode == null || sceneManager == null)
				return;

			SceneNode nodeToHandle = null;
			if (ChangeCurrentSceneNode)
				nodeToHandle = currentNode;
			else
			if (SceneNodeToRestart != -1)
				nodeToHandle = sceneManager.getSceneNodeFromId(SceneNodeToRestart);

			if (nodeToHandle != null)
			{
				for (int ai=0; ai<nodeToHandle.Animators.size(); ++ai)
				{
					Animator an = (Animator)nodeToHandle.Animators.get(ai);
					if (an != null)
						an.reset();							
				}
			}
		}
    }
    
