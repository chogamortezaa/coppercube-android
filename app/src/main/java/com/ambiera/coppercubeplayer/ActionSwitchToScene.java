package com.ambiera.coppercubeplayer;
		
    public class ActionSwitchToScene extends Action
	{
		public String SceneName;
			
		public ActionSwitchToScene()
		{			
		}	
		
		public Action createClone(int oldNodeId, int newNodeId)
		{
			ActionSwitchToScene a = new ActionSwitchToScene();
			a.SceneName = SceneName;
			return a;
		}
		
		public void execute(SceneNode currentNode,SceneManager sceneManager)
		{
			if (currentNode == null || sceneManager == null)
				return;

			if (ActionHandler.LastActionHandler == null)
				return;
				
			ActionHandler.LastActionHandler.gotoScene(SceneName, true);
		}
    }
    
