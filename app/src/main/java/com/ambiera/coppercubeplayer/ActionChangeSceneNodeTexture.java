package com.ambiera.coppercubeplayer;
		
    public class ActionChangeSceneNodeTexture extends Action
	{
		private static final int EIT_REPLACE_ALL			= 0;
		private static final int EIT_CHANGE_SPECIFIC_INDEX	= 1;
		
		public int TextureChangeType;
		public int SceneNodeToChange;
		public boolean ChangeCurrentSceneNode;
		public FlaceTexture TheTexture;
		public int IndexToChange;
			
		public ActionChangeSceneNodeTexture()
		{			
		}		
		
		public Action createClone(int oldNodeId, int newNodeId)
		{
			ActionChangeSceneNodeTexture a = new ActionChangeSceneNodeTexture();
			a.TextureChangeType = TextureChangeType;
			a.SceneNodeToChange = SceneNodeToChange;
			a.ChangeCurrentSceneNode = ChangeCurrentSceneNode;
			a.TheTexture = TheTexture;
			a.IndexToChange = IndexToChange;
			
			if (a.SceneNodeToChange == oldNodeId)
				a.SceneNodeToChange = newNodeId;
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
			if (SceneNodeToChange != -1)
				nodeToHandle = sceneManager.getSceneNodeFromId(SceneNodeToChange);

			if (nodeToHandle != null)
			{
				Flace2DOverlaySceneNode overlay = (nodeToHandle instanceof Flace2DOverlaySceneNode) ? (Flace2DOverlaySceneNode)nodeToHandle : null;
				if (overlay != null)
				{
					overlay.setTexture(TheTexture);
				}
				else
				{
					int mcnt = nodeToHandle.getMaterialCount();
					Material mat = null;
					
					if (TextureChangeType == EIT_REPLACE_ALL)
					{
						for (int i=0; i<mcnt; ++i)
						{
							mat = nodeToHandle.getMaterial(i);
							mat.Tex1 = TheTexture;
						}
					}
					else
					if (TextureChangeType == EIT_CHANGE_SPECIFIC_INDEX)
					{
						mat = nodeToHandle.getMaterial(IndexToChange);
						if (mat != null)
							mat.Tex1 = TheTexture;
					}
				}
			}
		}
    }
    
