package com.ambiera.coppercubeplayer;

import java.util.ArrayList;
	
    public class AnimatorFlyStraight extends Animator
	{
		public Vect3dF Start;
		public Vect3dF End;
		public Vect3dF Vector;
		
		private float WayLength;
		private float TimeFactor;
		private int StartTime;
		public int TimeForWay;
		public boolean Loop;		
		
		public boolean DeleteMeAfterEndReached = false;
		public boolean AnimateCameraTargetInsteadOfPosition = false;
		
		public boolean DeleteSceneNodeAfterEndReached = false;
		
		public boolean TestShootCollisionWithBullet = false;
		public SceneNode ShootCollisionNodeToIgnore = null;
		public int ShootCollisionDamage = 0;
		public ActionHandler ActionToExecuteOnEnd = null;
		public int ExecuteActionOnEndOnlyIfTimeSmallerThen = 0;
		
		
		public AnimatorFlyStraight()
		{		
			StartTime = FlaceTimer.getTime();
		}		
		
		public Animator createClone(SceneNode node, SceneManager newManager, int oldNodeId, int newNodeId)
		{
			AnimatorFlyStraight a = new AnimatorFlyStraight();
			a.Start = Start.clone();
			a.End = End.clone();
			a.Vector = Vector.clone();
			a.WayLength = WayLength;
			a.TimeFactor = TimeFactor;
			a.TimeForWay = TimeForWay;
			a.Loop = Loop;
			a.AnimateCameraTargetInsteadOfPosition = AnimateCameraTargetInsteadOfPosition;
			a.DeleteSceneNodeAfterEndReached = DeleteSceneNodeAfterEndReached;
			a.ActionToExecuteOnEnd = (ActionToExecuteOnEnd != null) ? ActionToExecuteOnEnd.createClone(oldNodeId, newNodeId) : null;
			a.ExecuteActionOnEndOnlyIfTimeSmallerThen = ExecuteActionOnEndOnlyIfTimeSmallerThen;
			return a;
		}
		
		 public boolean animateNode(SceneNode n,int timeMs)
		{
			int t = (timeMs-StartTime);
			boolean endReached = false;

			if (t != 0)
			{
				Vect3dF pos = Start.clone();

				if (!Loop && t >= TimeForWay)
				{
					pos = End.clone();
					endReached = true;
				}
				else
				{
					pos.addToThis(Vector.multiplyWithScal( (t % TimeForWay) * TimeFactor));
				}
					
				if (AnimateCameraTargetInsteadOfPosition)
				{
					CameraSceneNode cam = (CameraSceneNode)n;
					if (cam != null)
					{
						cam.setTarget(pos);
						
						AnimatorCameraFPS fpsanimator = (AnimatorCameraFPS)cam.findAnimator(AnimatorCameraFPS.class);
						if (fpsanimator != null)
							fpsanimator.lookAt(pos);
					}
				}
				else
				{
					n.Pos = pos;
				}
				
				if (TestShootCollisionWithBullet && StartTime != timeMs) // the node must not be in the exact same frame it was created in,
																	     // otherwise, we risk an endless loop if the bullet is shot in the onHit handler
				{
					endReached = doShootCollisionTest(n) || endReached;
				}
				
				if (endReached)
				{				
					if (n.TheSceneManager != null)
						n.TheSceneManager.LastBulletImpactPosition = n.Pos.clone();
					
					if (ActionToExecuteOnEnd != null)
					{
						boolean runAction = true;
						if (this.ExecuteActionOnEndOnlyIfTimeSmallerThen > 0 && t > this.ExecuteActionOnEndOnlyIfTimeSmallerThen)
							runAction = false;
						
						if (runAction)
							ActionToExecuteOnEnd.execute(n);
					}
						
					if (DeleteMeAfterEndReached)
						n.removeAnimator(this);
					
					if (DeleteSceneNodeAfterEndReached && n.Parent != null)
						n.TheSceneManager.addToDeletionQueue(n, 0);
				}
				
				return true;
			}
			
			return false;
		}		
		
		
		public void recalculateImidiateValues()
		{
			Vector = End.substract(Start);
			WayLength = Vector.getLength();
			Vector.normalize();
			TimeFactor = WayLength / (float)TimeForWay;
		}
		
		private boolean doShootCollisionTest(SceneNode bulletNode)
		{
			if (bulletNode == null)
				return false;

			bulletNode.updateAbsolutePosition();
			Box3dF box = bulletNode.getTransformedBoundingBox();

			boolean hit = false;

			ArrayList<SceneNode> nodes = 
				bulletNode.TheSceneManager.getAllSceneNodesWithAnimator(AnimatorGameAI.class);

			for (int i=0; i<nodes.size(); ++i)
			{				
				SceneNode currentNode = nodes.get(i);
				
				if (currentNode == ShootCollisionNodeToIgnore)
					continue;
					
				AnimatorGameAI enemyAI = (AnimatorGameAI)currentNode.findAnimator(AnimatorGameAI.class);

				if (enemyAI != null && !enemyAI.isAlive()) // don't test collision against dead items
					continue;

				if (box.intersectsWithBox(currentNode.getTransformedBoundingBox()))
				{
					// hit found
					enemyAI.OnHit(ShootCollisionDamage, currentNode);
					hit = true;
					break;
				}
			}

			return hit;
		}
		
    }
    
