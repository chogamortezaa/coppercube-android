package com.ambiera.coppercubeplayer;
		
    public class ActionSetCameraTarget extends Action
	{
		private static final int EIT_ABSOLUTE_POSITION				= 0;
		private static final int EIT_RELATIVE_POSITION				= 1;
		private static final int EIT_RELATIVE_TO_SCENE_NODE			= 2;
		
		public int PositionChangeType;
		public int SceneNodeToChangePosition;
		public int SceneNodeRelativeTo;
		public boolean ChangeCurrentSceneNode;
		public boolean RelativeToCurrentSceneNode;
		public Vect3dF Vector;
			
		public boolean UseAnimatedMovement = false;
		public int TimeNeededForMovementMs = 0;
		
		public ActionSetCameraTarget()
		{			
		}
		
		public Action createClone(int oldNodeId, int newNodeId)
		{
			ActionSetCameraTarget a = new ActionSetCameraTarget();
			a.PositionChangeType = PositionChangeType;
			a.SceneNodeToChangePosition = SceneNodeToChangePosition;
			a.SceneNodeRelativeTo = SceneNodeRelativeTo;
			a.ChangeCurrentSceneNode = ChangeCurrentSceneNode;
			a.RelativeToCurrentSceneNode = RelativeToCurrentSceneNode;
			a.Vector = (Vector != null) ? Vector.clone() : null;
			a.UseAnimatedMovement = UseAnimatedMovement;
			a.TimeNeededForMovementMs = TimeNeededForMovementMs;
			
			if (a.SceneNodeToChangePosition == oldNodeId)
				a.SceneNodeToChangePosition = newNodeId;
			if (a.SceneNodeRelativeTo == oldNodeId)
				a.SceneNodeRelativeTo = newNodeId;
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
			if (SceneNodeToChangePosition != -1)
				nodeToHandle = sceneManager.getSceneNodeFromId(SceneNodeToChangePosition);
				
			CameraSceneNode cam = (CameraSceneNode)nodeToHandle;
			if (cam == null)
				return;

			Vect3dF finalpos = cam.getTarget().clone();
			
			switch(PositionChangeType)
			{
			case EIT_ABSOLUTE_POSITION:
				finalpos = Vector.clone();
				break;
			case EIT_RELATIVE_POSITION:
				finalpos = nodeToHandle.Pos.add(Vector);
				break;
			case EIT_RELATIVE_TO_SCENE_NODE:
				{
					SceneNode nodeRelativeTo = null;
					if (RelativeToCurrentSceneNode)
						nodeRelativeTo = currentNode;
					else
					if (SceneNodeRelativeTo != -1)
						nodeRelativeTo = sceneManager.getSceneNodeFromId(SceneNodeRelativeTo);

					if (nodeRelativeTo != null)
						finalpos = nodeRelativeTo.Pos.add(Vector);
				}
				break;
			}
			
			if (finalpos != null)
			{
				if (UseAnimatedMovement && TimeNeededForMovementMs > 0)
				{
					// move animated to target
					AnimatorFlyStraight anim = new AnimatorFlyStraight();
					anim.Start = cam.getTarget().clone();
					anim.End = finalpos;
					anim.TimeForWay = TimeNeededForMovementMs;
					anim.DeleteMeAfterEndReached = true;
					anim.AnimateCameraTargetInsteadOfPosition = true;
					anim.recalculateImidiateValues();
					
					nodeToHandle.addAnimator(anim);
				}
				else
				{
					// set target directly
					cam.setTarget(finalpos);
					
					AnimatorCameraFPS fpsanimator =  (AnimatorCameraFPS)cam.findAnimator(AnimatorCameraFPS.class);
					if (fpsanimator != null)
						fpsanimator.lookAt(finalpos);
				}
			}
		}
    }
    
