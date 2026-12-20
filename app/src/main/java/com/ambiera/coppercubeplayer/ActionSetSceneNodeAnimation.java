package com.ambiera.coppercubeplayer;
		
    public class ActionSetSceneNodeAnimation extends Action
	{
		public int SceneNodeToChangeAnim;
		public boolean ChangeCurrentSceneNode;
		public boolean Loop;
		public String AnimName;
			
		public ActionSetSceneNodeAnimation()
		{			
		}		
		
		public Action createClone(int oldNodeId, int newNodeId)
		{
			ActionSetSceneNodeAnimation a = new ActionSetSceneNodeAnimation();
			a.SceneNodeToChangeAnim = SceneNodeToChangeAnim;
			a.ChangeCurrentSceneNode = ChangeCurrentSceneNode;
			a.Loop = Loop;
			a.AnimName = AnimName;
			
			if (a.SceneNodeToChangeAnim == oldNodeId)
				a.SceneNodeToChangeAnim = newNodeId;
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
			if (SceneNodeToChangeAnim != -1)
				nodeToHandle = sceneManager.getSceneNodeFromId(SceneNodeToChangeAnim);

			if (nodeToHandle != null)
			{
				// set animation
				
				FlaceAnimatedMeshSceneNode animatedMesh = nodeToHandle instanceof FlaceAnimatedMeshSceneNode ? (FlaceAnimatedMeshSceneNode)nodeToHandle : null;
				if (animatedMesh == null)
					return;
					
				SkinnedMesh smesh = (SkinnedMesh)animatedMesh.Mesh;
				if (smesh == null)
					return;
				
				NamedAnimationRange range = smesh.getNamedAnimationRangeByName(AnimName);
				
				if (range != null)
				{
					animatedMesh.setFrameLoop((int)range.Begin, (int)range.End);
					if (range.FPS != 0)
						animatedMesh.setAnimationSpeed(range.FPS);
					animatedMesh.setLoopMode(Loop);
				}
				else
				if (AnimName != null)
				{
					// set 'all' or 'none' animation
					
					String lwrAnimName = AnimName.toLowerCase();
					if (lwrAnimName == "all")
					{
						animatedMesh.setFrameLoop(0, smesh.getFrameCount());
						if (smesh.DefaultFPS != 0)
							animatedMesh.setAnimationSpeed(smesh.DefaultFPS);
						animatedMesh.setLoopMode(Loop);
					}
					else
					if (lwrAnimName == "none")
					{
						animatedMesh.setFrameLoop(0, 0);
						animatedMesh.setLoopMode(Loop);
					}
				}
			}
		}
    }
    
