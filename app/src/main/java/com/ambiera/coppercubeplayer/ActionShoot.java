package com.ambiera.coppercubeplayer;

import java.util.ArrayList;
				
public class ActionShoot extends Action
{		
	private static final int EST_DIRECT = 0;
	private static final int ESIT_BULLET = 1;
	
	public int ShootType = 0;
	public int Damage = 0;
	public float BulletSpeed;
	public int SceneNodeToUseAsBullet = -1;
	public float WeaponRange = 100;
	public int SceneNodeToShootFrom = -1;
	public boolean ShootToCameraTarget = false;
	public Vect3dF AdditionalDirectionRotation = null;
	public ActionHandler ActionHandlerOnImpact;
	public Vect3dF ShootDisplacement = new Vect3dF();
	
	public ActionShoot()
	{			
	}		
	
	public Action createClone(int oldNodeId, int newNodeId)
	{
		ActionShoot a = new ActionShoot();
		a.ShootType = ShootType;
		a.Damage = Damage;
		a.BulletSpeed = BulletSpeed;
		a.SceneNodeToUseAsBullet = SceneNodeToUseAsBullet;
		a.WeaponRange = WeaponRange;
		a.SceneNodeToShootFrom = SceneNodeToShootFrom;
		a.ShootToCameraTarget = ShootToCameraTarget;
		a.AdditionalDirectionRotation = AdditionalDirectionRotation;
		a.ActionHandlerOnImpact = (ActionHandlerOnImpact != null) ? ActionHandlerOnImpact.createClone(oldNodeId, newNodeId): null;
		a.ShootDisplacement = ShootDisplacement.clone();
		
		if (a.SceneNodeToUseAsBullet == oldNodeId)
			a.SceneNodeToUseAsBullet = newNodeId;
		if (a.SceneNodeToShootFrom == oldNodeId)
			a.SceneNodeToShootFrom = newNodeId;
		return a;
	}
	
	public void execute(SceneNode currentNode,SceneManager sceneManager)
	{
		if (sceneManager == null)
			return;
					
		// calculate ray, depending on how we were shot: If shot by an AI, use its target.
		// it not, use the active camera and shoot into the center of the screen.

		Line3D ray = new Line3D();
		boolean rayFound = false;
		SceneNode shooterNode = null;
		CameraSceneNode cam = null; // temp variable, used multiple times below
		
		ArrayList<SceneNode> ainodes = sceneManager.getAllSceneNodesWithAnimator(AnimatorGameAI.class);
		
		if (SceneNodeToShootFrom != -1)
		{
			SceneNode userSpecifiedNode = sceneManager.getSceneNodeFromId(SceneNodeToShootFrom);
			
			if (userSpecifiedNode != null)
			{
				rayFound = true;
				shooterNode = userSpecifiedNode;
				
				// ray.start = userSpecifiedNode.getTransformedBoundingBox().getCenter();
				
				ray.start = userSpecifiedNode.getBoundingBox().getCenter();
				ray.start.addToThis(ShootDisplacement);
				userSpecifiedNode.AbsoluteTransformation.transformVect(ray.start);

				cam = sceneManager.getActiveCamera();

				if (ShootToCameraTarget && cam != null)
				{
					// in order to shoot to the camera target, we need to collide the camera with the world and
					// all AIs to test were to shoot at

					Line3D lookLine = new Line3D();
					lookLine.start = cam.getAbsolutePosition();
					lookLine.end = cam.getTarget();
					lookLine.end = lookLine.start.add(lookLine.getVector().setLength(WeaponRange));

					shortenRayToClosestCollisionPointWithWorld(lookLine, ainodes, WeaponRange, sceneManager);
					shortenRayToClosestCollisionPointWithAIAnimator(lookLine, ainodes, WeaponRange, shooterNode, sceneManager);

					// now simply shoot from shooter node center to ray end

					ray.end = lookLine.end;
				}
				else
				{
					// set ray end based on rotation of scene node and add AdditionalDirectionRotation
					
					Matrix4 matrot = userSpecifiedNode.AbsoluteTransformation;
					
					if (AdditionalDirectionRotation != null)
					{
						Matrix4 matrot2 = new Matrix4();
						matrot2.setRotationDegrees(AdditionalDirectionRotation);
						matrot = matrot.multiply(matrot2);
					}

					ray.end.set(1,0,0);
					matrot.rotateVect(ray.end);
					ray.end.addToThis(ray.start);
				}
			}
		}
		else
		if (currentNode != null)
		{
			shooterNode = currentNode;
			
			AnimatorGameAI shootingAI = (AnimatorGameAI)currentNode.findAnimator(AnimatorGameAI.class);
			if (shootingAI != null && shootingAI.isCurrentlyShooting())
			{
				ray = shootingAI.getCurrentlyShootingLine();
				rayFound = true;
			}
		}

		if (!rayFound)
		{
			cam = sceneManager.getActiveCamera();
			if (cam != null)
			{
				shooterNode = cam;
				ray.start = cam.getAbsolutePosition();
				ray.end = cam.getTarget();
				rayFound = true;
			}
		}
		
		if (!rayFound)
			return; // no current node?

		// normalize ray to weapon range

		Vect3dF vect = ray.getVector();
		vect.setLength(WeaponRange);
		ray.end = ray.start.add(vect);

		// get all game ai nodes and get the world from them, to
		// shorten the shoot distance again until the nearest wall
		
		shortenRayToClosestCollisionPointWithWorld(ray, ainodes, WeaponRange, sceneManager);

		// decide if we do a bullet or direct shot

		if (ShootType == ESIT_BULLET)
		{
			SceneNode bulletTemplate = null;

			if (SceneNodeToUseAsBullet != -1)
				bulletTemplate = sceneManager.getSceneNodeFromId(SceneNodeToUseAsBullet);
			
			if (bulletTemplate != null)
			{
				// create bullet now

				SceneNode cloned = 
					bulletTemplate.createClone(sceneManager.getRootSceneNode(), -1, -1);
				sceneManager.getRootSceneNode().addChild(cloned);
			
				if (cloned != null)
				{
					cloned.Pos = ray.start;
					cloned.updateAbsolutePosition();
					cloned.Visible = true;
					cloned.Id = -1;
					cloned.Name = "";
					
					// rotate to target
					
					Vect3dF rotvect = ray.getVector();
					rotvect = rotvect.getHorizontalAngle();
					cloned.Rot = rotvect;

					// move to target

					float speed = BulletSpeed;
					if (speed == 0) speed = 1.0f;
						
					AnimatorFlyStraight anim = new AnimatorFlyStraight();
					anim.Start = ray.start;
					anim.End = ray.end;
					anim.TimeForWay = (int)(ray.getLength() / speed);
					anim.DeleteMeAfterEndReached = true;
					anim.recalculateImidiateValues();
					
					anim.TestShootCollisionWithBullet = true;
					anim.ShootCollisionNodeToIgnore = shooterNode;
					anim.ShootCollisionDamage = Damage;
					anim.DeleteSceneNodeAfterEndReached = true;
					anim.ActionToExecuteOnEnd = ActionHandlerOnImpact;
					anim.ExecuteActionOnEndOnlyIfTimeSmallerThen = (int)(WeaponRange / speed);
					
					cloned.addAnimator(anim);
				}
			}
		}
		else
		if (ShootType == EST_DIRECT)
		{
			// directly hit the target instead of creating a bullet

			// only check the nearest collision point with all the nodes
			// and take the nearest hit (target)node

			SceneNode bestHitNode = shortenRayToClosestCollisionPointWithAIAnimator(ray, ainodes, WeaponRange, shooterNode, sceneManager);

			if (bestHitNode != null)
			{
				sceneManager.LastBulletImpactPosition = ray.end.clone();
				
				// finally found a node to hit. Hit it.
				AnimatorGameAI targetanimAi = (AnimatorGameAI)bestHitNode.findAnimator(AnimatorGameAI.class);

				if (targetanimAi != null)
					targetanimAi.OnHit(Damage, bestHitNode);
			}

		} // end direct shot
	}
	
	public float getWeaponRange()
	{
		return WeaponRange;
	}
	
	private void shortenRayToClosestCollisionPointWithWorld(Line3D ray, ArrayList<SceneNode> ainodes, float maxLen, SceneManager sceneManager)
	{
		if (ainodes.size() != 0)
		{
			// find world to test against collision so we do not need to do this with every
			// single node, to improve performance

			AnimatorGameAI animAi = (AnimatorGameAI)ainodes.get(0).findAnimator(AnimatorGameAI.class);
			if (animAi != null)
			{
				TriangleSelector world = animAi.World;
				if (world != null)
				{
					float len = 
						AnimatorOnClick.static_getDistanceToNearestCollisionPointWithWorld(sceneManager, ray.start, ray.end, world, true);

					if (len < maxLen)
					{
						// shorten our ray because it collides with a world wall

						Vect3dF vect2 = ray.getVector();
						vect2.setLength(len);
						ray.end = ray.start.add(vect2);
					}
				}
			}
		}
	}
	
	
	private SceneNode shortenRayToClosestCollisionPointWithAIAnimator(Line3D ray, ArrayList<SceneNode> ainodes, float maxLen, SceneNode toIgnore, SceneManager sceneManager)
	{
		float bestDistance = maxLen;
		SceneNode bestHitNode = null;
	
		for (int i=0; i<ainodes.size(); ++i)
		{				
			if (ainodes.get(i) == toIgnore) // don't collide against myself
				continue;

			AnimatorGameAI enemyAI = (AnimatorGameAI)ainodes.get(i).findAnimator(AnimatorGameAI.class);

			if (enemyAI != null && !enemyAI.isAlive()) // don't test collision against dead items
				continue;

			FloatRef collisionDistance = new FloatRef();
			if (AnimatorOnClick.static_getCollisionDistanceWithNode(sceneManager, ainodes.get(i), ray, false,
																		false, null, collisionDistance))
			{
				if (collisionDistance.N < bestDistance)
				{
					bestDistance = (float)collisionDistance.N;
					bestHitNode = ainodes.get(i);
				}
			}
		}
		
		if (bestHitNode != null)
		{
			Vect3dF vect2 = ray.getVector();
			vect2.setLength(bestDistance);
			ray.end = ray.start.add(vect2);				
		}
		
		return bestHitNode;
	}
}



