package com.ambiera.coppercubeplayer;
		
    public class ActionMakeSceneNodeInvisible extends Action
	{
		private static final int EIT_MAKE_INVISIBLE				= 0;
		private static final int EIT_MAKE_VISIBLE				= 1;
		private static final int EIT_TOGGLE_VISIBILITY			= 2;
		
		public int InvisibleMakeType;
		public int SceneNodeToMakeInvisible;
		public boolean ChangeCurrentSceneNode;
			
		public ActionMakeSceneNodeInvisible()
		{			
		}		
		
		public Action createClone(int oldNodeId, int newNodeId)
		{
			ActionMakeSceneNodeInvisible a = new ActionMakeSceneNodeInvisible();
			a.InvisibleMakeType = InvisibleMakeType;
			a.SceneNodeToMakeInvisible = SceneNodeToMakeInvisible;
			a.ChangeCurrentSceneNode = ChangeCurrentSceneNode;
			
			if (a.SceneNodeToMakeInvisible == oldNodeId)
				a.SceneNodeToMakeInvisible = newNodeId;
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
			if (SceneNodeToMakeInvisible != -1)
				nodeToHandle = sceneManager.getSceneNodeFromId(SceneNodeToMakeInvisible);

			if (nodeToHandle != null)
			{
				switch(InvisibleMakeType)
				{
				case EIT_MAKE_INVISIBLE:
					nodeToHandle.Visible = false;
					break;
				case EIT_MAKE_VISIBLE:
					nodeToHandle.Visible = true;
					break;
				case EIT_TOGGLE_VISIBILITY:
					{
						nodeToHandle.Visible = !nodeToHandle.Visible;
					}
					break;
				}
			}
		}
    }
    
