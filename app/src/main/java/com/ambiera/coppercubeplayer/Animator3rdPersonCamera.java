package com.ambiera.coppercubeplayer;
		
public class Animator3rdPersonCamera extends Animator
{
	public int SceneNodeIDToFollow;
	public float FollowSmoothingSpeed = 15;
	public Vect3dF AdditionalRotationForLooking;
	public int FollowMode = 0;
	public float TargetHeight = 0;
	public boolean CollidesWithWorld = false;
	public TriangleSelector World;
	
	// runtime variables
				
	private int LastAnimationTime;
	private Vect3dF InitialDeltaToObject;
	private Vect3dF DeltaToCenterOfFollowObject;
	private SceneNode NodeToFollow;
	public boolean TriedToLinkWithNode = false;
	
	protected boolean firstUpdate = true;

	
	public Animator3rdPersonCamera()
	{			
		LastAnimationTime = FlaceTimer.getTime();
		DeltaToCenterOfFollowObject = new Vect3dF();
		AdditionalRotationForLooking = new Vect3dF();
		InitialDeltaToObject = new Vect3dF();
	}		
	
	
	public Animator createClone(SceneNode node, SceneManager newManager, int oldNodeId, int newNodeId)
	{
		Animator3rdPersonCamera a = new Animator3rdPersonCamera();
		a.SceneNodeIDToFollow = SceneNodeIDToFollow;
		a.FollowSmoothingSpeed = FollowSmoothingSpeed;
		a.AdditionalRotationForLooking = AdditionalRotationForLooking.clone();
		a.FollowMode = FollowMode;
		a.TargetHeight = TargetHeight;
		a.CollidesWithWorld = CollidesWithWorld;
		a.World = World;
		return a;
	}
	
	 public boolean animateNode(SceneNode node,int timeMs)
	{
		if (node == null)
			return false;
		
		int now = FlaceTimer.getTime();
		int timeDiff = now - LastAnimationTime;			
		if (timeDiff > 250)
			timeDiff = 250;
		LastAnimationTime = now;
		
		CameraSceneNode camera = node instanceof CameraSceneNode ? (CameraSceneNode)node : null;
		if (camera == null)
			return false;
				
		linkWithNode(node.TheSceneManager);

		if (NodeToFollow == null)
			return false;
			
		boolean bChanged = false;

		Vect3dF oldTarget = camera.Target.clone();
		
		camera.Target = NodeToFollow.getAbsolutePosition();
		camera.Target.addToThis(DeltaToCenterOfFollowObject);
		camera.Target.Y += TargetHeight;
		
		if (!camera.Target.equals(oldTarget))
			bChanged = true;

		if (firstUpdate)
		{
			NodeToFollow.updateAbsolutePosition();
			camera.updateAbsolutePosition();

			DeltaToCenterOfFollowObject = NodeToFollow.getBoundingBox().getExtent();
			DeltaToCenterOfFollowObject.Y = DeltaToCenterOfFollowObject.Y / 2;
			DeltaToCenterOfFollowObject.X = 0;
			DeltaToCenterOfFollowObject.Z = 0;

			LastAnimationTime = timeMs;

			firstUpdate = false;
		}
		
		if (camera.TheSceneManager != null && !(camera.TheSceneManager.getActiveCamera() == camera))
			return false;
		
		if (InitialDeltaToObject.equalsZero())
		{
			InitialDeltaToObject = NodeToFollow.getAbsolutePosition().substract(camera.getAbsolutePosition());
			
			// this line didn't work with scale
			//NodeToFollow.AbsoluteTransformation.inverseRotateVect(InitialDeltaToObject);
			// this one does
			Matrix4 matrotinit = new Matrix4();
			matrotinit.setRotationDegrees(NodeToFollow.Rot);
			matrotinit.inverseRotateVect(InitialDeltaToObject);
		}

		Vect3dF currentRot = NodeToFollow.Rot;	

		Matrix4 matrot = new Matrix4();
		matrot.setRotationDegrees(currentRot);
		
		Matrix4 matrot2 = new Matrix4();
		matrot2.setRotationDegrees(AdditionalRotationForLooking);
		matrot = matrot.multiply(matrot2);
		
		Vect3dF finalpos = camera.Pos.clone();

		// animate camera position

		switch(FollowMode)
		{
		case 0: //ECFM_FIXED:
			// don't change position
			break;
		case 2: //ECFM_FOLLOW_FIXED:
			{
				// only add position

				finalpos = NodeToFollow.getAbsolutePosition().substract(InitialDeltaToObject);
			}
			break;
		case  1: //ECFM_FOLLOW:
			{
				// add position and rotation

				Vect3dF newdelta = InitialDeltaToObject.clone();
				matrot.rotateVect(newdelta);

				Vect3dF desiredPos = NodeToFollow.getAbsolutePosition().substract(newdelta);
				float distanceToDesiredPos = camera.getAbsolutePosition().getDistanceTo(desiredPos);
				float userSetDefaultCameraDistance = InitialDeltaToObject.getLength();

				boolean bTooFarAway = distanceToDesiredPos > userSetDefaultCameraDistance * 2.2;

				if (Core.equals(FollowSmoothingSpeed, 0.0f) || bTooFarAway)
				{
					// smoothing speed is disabled or camera is too far away from the object
					// directly set position of camera		

					finalpos = desiredPos.clone();
				}
				else
				{
					// move camera position smoothly to desired position

					// the more away the distance is, the faster move toward the new target
					float distanceToMove = (float)Math.sqrt(distanceToDesiredPos) * (timeDiff / 1000.0f) * FollowSmoothingSpeed;
					if (distanceToMove > distanceToDesiredPos) 
						distanceToMove = distanceToDesiredPos;

					Vect3dF moveVect = desiredPos.substract(camera.Pos);
					moveVect.setLength(distanceToMove);
					moveVect.addToThis(camera.Pos);
									
					finalpos = moveVect;
				}
			}
			break;
		}
		
		// collide with world
		
		if (CollidesWithWorld &&
			World != null &&
			!camera.Pos.equals(finalpos))
		{
			World.setNodeToIgnore(NodeToFollow);

			Line3D ray = new Line3D();
			
			ray.start = camera.Target.clone();
			ray.end = finalpos.clone();

			Vect3dF rayVect = ray.getVector();
			float wantedDistanceToTarget = rayVect.getLength();
			float distanceToNextWall = InitialDeltaToObject.getLength() / 10.0f;

			rayVect.setLength(distanceToNextWall);
			ray.end.addToThis(rayVect);

			Vect3dF pos = SceneCollisionManager.getCollisionPointOfWorldWithLine(World, ray.start, ray.end, true, true);
			if (pos != null)
			{
				// ensure final collision position is at least distanceToNextWall away from the collision point.
				Vect3dF collisionVect = pos.substract(ray.start);
				float collisionVectLen = collisionVect.getLength();
				if (collisionVectLen < distanceToNextWall) collisionVectLen = distanceToNextWall;
				collisionVectLen -= distanceToNextWall;
				if (collisionVectLen > wantedDistanceToTarget) collisionVectLen = wantedDistanceToTarget;

				collisionVect.setLength(collisionVectLen);
				finalpos = ray.start.add(collisionVect);
			}					

			World.setNodeToIgnore(null);
		}				
		
		// set final position
		
		if (!camera.Pos.equals(finalpos))
		{
			bChanged = true;
			camera.Pos = finalpos;
		}
		
		return bChanged;
	}		
	
	public SceneNode getNodeToFollow()
	{
		return NodeToFollow;
	}
	
	// for adding force to look to left or right
	protected void linkWithNode(SceneManager smgr)
	{
		if (TriedToLinkWithNode)
			return;

		if (SceneNodeIDToFollow == -1)
			return;

		if (smgr == null)
			return;

		SceneNode node = smgr.getSceneNodeFromId(SceneNodeIDToFollow);
		if (node != null && !(node == NodeToFollow))
		{
			NodeToFollow = node;
			firstUpdate = true;
		}

		TriedToLinkWithNode = true;
	}
}

