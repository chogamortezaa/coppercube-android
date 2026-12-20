package com.ambiera.coppercubeplayer;
		
    public class ActionChangeSceneNodeScale extends Action
	{
		private static final int EIT_ABSOLUTE_SCALE				= 0;
		private static final int EIT_RELATIVE_SCALE				= 1;
		
		public int ScaleChangeType;
		public int SceneNodeToChangeScale;
		public boolean ChangeCurrentSceneNode;
		public Vect3dF Vector;
			
		public ActionChangeSceneNodeScale()
		{			
		}	
		
		public Action createClone(int oldNodeId, int newNodeId)
		{
			ActionChangeSceneNodeScale a = new ActionChangeSceneNodeScale();
			a.ScaleChangeType = ScaleChangeType;
			a.SceneNodeToChangeScale = SceneNodeToChangeScale;
			a.ChangeCurrentSceneNode = ChangeCurrentSceneNode;
			a.Vector = (Vector != null) ? Vector.clone() : null;
			
			if (a.SceneNodeToChangeScale == oldNodeId)
				a.SceneNodeToChangeScale = newNodeId;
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
			if (SceneNodeToChangeScale != -1)
				nodeToHandle = sceneManager.getSceneNodeFromId(SceneNodeToChangeScale);

			if (nodeToHandle != null)
			{
				switch(ScaleChangeType)
				{
				case EIT_ABSOLUTE_SCALE:
					nodeToHandle.Scale = Vector.clone();
					break;
				case EIT_RELATIVE_SCALE:
					nodeToHandle.Scale = nodeToHandle.Scale.multiplyWithVect(Vector);
					break;
				}
			}
		}
    }
    
