package com.ambiera.coppercubeplayer;
		
    public class ActionSetActiveCamera extends Action
	{
		public int CameraToSetActive;
			
		public ActionSetActiveCamera()
		{			
		}	
		
		public Action createClone(int oldNodeId, int newNodeId)
		{
			ActionSetActiveCamera a = new ActionSetActiveCamera();
			a.CameraToSetActive = CameraToSetActive;
			
			if (a.CameraToSetActive == oldNodeId)
				a.CameraToSetActive = newNodeId;
			return a;
		}
		
		public void execute(SceneNode currentNode,SceneManager sceneManager)
		{		
			if (currentNode == null || sceneManager == null)
				return;

			SceneNode nodeToHandle = null;
			if (CameraToSetActive != -1)
				nodeToHandle = sceneManager.getSceneNodeFromId(CameraToSetActive);

			if (nodeToHandle != null)
			{
				if (ActionHandler.LastActionHandler == null)
					return;
				
				ActionHandler.LastActionHandler.setActiveCameraNextFrame((FlaceCameraSceneNode)nodeToHandle);
			}
		}
    }
    
