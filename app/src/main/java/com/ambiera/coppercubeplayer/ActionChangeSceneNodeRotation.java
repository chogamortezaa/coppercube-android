package com.ambiera.coppercubeplayer;
		
    public class ActionChangeSceneNodeRotation extends Action
	{
		private static final int EIT_ABSOLUTE_ROTATION				= 0;
		private static final int EIT_RELATIVE_ROTATION				= 1;
		
		public int RotationChangeType;
		public int SceneNodeToChangeRotation;
		public boolean ChangeCurrentSceneNode;
		public Vect3dF Vector;
		public boolean RotateAnimated = false;
		public int TimeNeededForRotationMs = 0;
			
		public ActionChangeSceneNodeRotation()
		{			
		}	
		
		public Action createClone(int oldNodeId, int newNodeId)
		{
			ActionChangeSceneNodeRotation a = new ActionChangeSceneNodeRotation();
			a.RotationChangeType = RotationChangeType;
			a.SceneNodeToChangeRotation = SceneNodeToChangeRotation;
			a.ChangeCurrentSceneNode = ChangeCurrentSceneNode;
			a.Vector = (Vector != null) ? Vector.clone() : null;
			a.RotateAnimated = RotateAnimated;
			a.TimeNeededForRotationMs = TimeNeededForRotationMs;
			
			if (a.SceneNodeToChangeRotation == oldNodeId)
				a.SceneNodeToChangeRotation = newNodeId;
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
			if (SceneNodeToChangeRotation != -1)
				nodeToHandle = sceneManager.getSceneNodeFromId(SceneNodeToChangeRotation);

			if (nodeToHandle != null)
			{
				Vect3dF finalRot = null;
				
				switch(RotationChangeType)
				{
				case EIT_ABSOLUTE_ROTATION:
					finalRot = Vector.clone();
					break;
				case EIT_RELATIVE_ROTATION:
					finalRot = nodeToHandle.Rot.add(Vector);
					break;
				}
				
				if (finalRot != null)
				{
					if (!RotateAnimated)
					{
						// not animated, set rotation directly
						nodeToHandle.Rot = finalRot;
					}
					else
					{
						// rotate animated to target
						
						AnimatorRotation anim = new AnimatorRotation();
						anim.setRotateToTargetAndStop(finalRot, nodeToHandle.Rot, TimeNeededForRotationMs);
												
						nodeToHandle.addAnimator(anim);
					}
				}
				
				
			}
		}
    }
    
