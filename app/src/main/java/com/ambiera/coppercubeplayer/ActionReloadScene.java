package com.ambiera.coppercubeplayer;
		
    public class ActionReloadScene extends Action
	{
		public String SceneName;
			
		public ActionReloadScene()
		{			
		}	
		
		public Action createClone(int oldNodeId, int newNodeId)
		{
			ActionReloadScene a = new ActionReloadScene();
			a.SceneName = SceneName;
			return a;
		}
		
		public void execute(SceneNode currentNode,SceneManager sceneManager)
		{
			if (currentNode == null || sceneManager == null)
				return;

			if (ActionHandler.LastActionHandler == null)
				return;
				
			ActionHandler.LastActionHandler.reloadScene(SceneName);
		}
    }
    
