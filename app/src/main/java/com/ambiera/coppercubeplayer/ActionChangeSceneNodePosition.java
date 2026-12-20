package com.ambiera.coppercubeplayer;
		
public class ActionChangeSceneNodePosition extends Action
{
	private static final int EIT_ABSOLUTE_POSITION				= 0;
	private static final int EIT_RELATIVE_POSITION				= 1;
	private static final int EIT_RELATIVE_TO_SCENE_NODE			= 2;
	private static final int EIT_RELATIVE_IN_FACING_DIRECTION	= 3;
	private static final int EIT_RANDOM_POSITION				= 4;
	private static final int EIT_RELATIVE_TO_LAST_BULLET_IMPACT	= 5;
	
	public int PositionChangeType;
	public int SceneNodeToChangePosition;
	public int SceneNodeRelativeTo;
	public boolean ChangeCurrentSceneNode;
	public boolean RelativeToCurrentSceneNode;
	public Vect3dF Vector;
	public Vect3dF Area3DEnd;
		
	public boolean UseAnimatedMovement = false;
	public int TimeNeededForMovementMs = 0;
	
	public ActionChangeSceneNodePosition()
	{			
	}		
	
	public Action createClone(int oldNodeId, int newNodeId)
	{
		ActionChangeSceneNodePosition a = new ActionChangeSceneNodePosition();
		a.PositionChangeType = PositionChangeType;
		a.SceneNodeToChangePosition = SceneNodeToChangePosition;
		a.SceneNodeRelativeTo = SceneNodeRelativeTo;
		a.ChangeCurrentSceneNode = ChangeCurrentSceneNode;
		a.RelativeToCurrentSceneNode = RelativeToCurrentSceneNode;
		a.Vector = (Vector != null) ? Vector.clone() : null;
		a.Area3DEnd = (Area3DEnd != null) ? Area3DEnd.clone() : null;
		a.UseAnimatedMovement = UseAnimatedMovement;
		a.TimeNeededForMovementMs = TimeNeededForMovementMs;
		
		if (a.SceneNodeToChangePosition == oldNodeId)
			a.SceneNodeToChangePosition = newNodeId;
		if (a.SceneNodeRelativeTo == oldNodeId)
			a.SceneNodeRelativeTo = newNodeId;
			
		return a;
	}
	
	public void execute(SceneNode currentNode, SceneManager sceneManager)
	{
		if (currentNode == null || sceneManager == null)
			return;

		SceneNode nodeToHandle = null;
		if (ChangeCurrentSceneNode)
			nodeToHandle = currentNode;
		else
		if (SceneNodeToChangePosition != -1)
			nodeToHandle = sceneManager.getSceneNodeFromId(SceneNodeToChangePosition);

		if (nodeToHandle != null)
		{
			Vect3dF finalpos = null;
			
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
			case EIT_RELATIVE_IN_FACING_DIRECTION:
				{
					float len = Vector.getLength();
					Matrix4 matr = nodeToHandle.AbsoluteTransformation;
					
					Vect3dF moveVect = new Vect3dF(1,0,0);						
					matr.rotateVect(moveVect);
					
					CameraSceneNode camera = nodeToHandle instanceof CameraSceneNode ? (CameraSceneNode)nodeToHandle : null;
					if (camera != null)
						moveVect = camera.getTarget().substract(camera.Pos);
					
					moveVect.setLength(len);
					
					finalpos = nodeToHandle.Pos.add(moveVect);
				}
				break;
			case EIT_RANDOM_POSITION:
			{
				Box3dF box = new Box3dF();
				box.resetByVector(Vector);
				box.addInternalPointByVector(Area3DEnd);

				finalpos = new Vect3dF();
				finalpos.X = box.MinEdge.X + (float)(Math.random() * (box.MaxEdge.X - box.MinEdge.X));
				finalpos.Y = box.MinEdge.Y + (float)(Math.random() * (box.MaxEdge.Y - box.MinEdge.Y));
				finalpos.Z = box.MinEdge.Z + (float)(Math.random() * (box.MaxEdge.Z - box.MinEdge.Z));
			}
			break;
			case EIT_RELATIVE_TO_LAST_BULLET_IMPACT:
			{
				finalpos = sceneManager.LastBulletImpactPosition.add(Vector);
			}
			break;
			}
			
			if (finalpos != null)
			{
				if (UseAnimatedMovement && TimeNeededForMovementMs > 0)
				{
					// move animated to target
					AnimatorFlyStraight anim = new AnimatorFlyStraight();
					anim.Start = nodeToHandle.Pos.clone();
					anim.End = finalpos;
					anim.TimeForWay = TimeNeededForMovementMs;
					anim.DeleteMeAfterEndReached = true;
					anim.recalculateImidiateValues();
					
					nodeToHandle.addAnimator(anim);
				}
				else
				{
					// set position directly
					nodeToHandle.Pos = finalpos;
				}
			}
		}
	}
}

