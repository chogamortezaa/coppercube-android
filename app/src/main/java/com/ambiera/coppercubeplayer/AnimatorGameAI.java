package com.ambiera.coppercubeplayer;

public class AnimatorGameAI extends Animator
{
	private static final int EMT_PLAYER = 0;
	private static final int EMT_STAND_STILL = 1;
	private static final int EMT_RANDOMLY_PATROL = 2;
	private static final int EMT_FOLLOW_PATH_ROUTE = 3;
	
	private static final int EMT_DO_NOTHING = 0;
	private static final int EMT_REACH_POSITION = 1;
	private static final int EMT_ATTACK_ITEM = 2;
	private static final int EMT_DIE_AND_STOP = 3;
	
	private static final int EAT_STAND = 0;
	private static final int EAT_WALK = 1;
	private static final int EAT_ATTACK = 2;
	private static final int EAT_DIE = 3;
			
	public int AIType = 0;
	public float MovementSpeed = 0;
	public float ActivationRadius = 0;
	public boolean CanFly = false;
	public int Health = 100;
	public String Tags;
	public String AttacksAIWithTags;
	public int PatrolRadius = 100;
	public int RotationSpeedMs;
	public Vect3dF AdditionalRotationForLooking;
	public String StandAnimation;
	public String WalkAnimation;
	public String DieAnimation;
	public String AttackAnimation;
	public int PathIdToFollow;
	public int PatrolWaitTimeMs;
	
	public ActionHandler ActionHandlerOnAttack;
	public ActionHandler ActionHandlerOnActivate;
	public ActionHandler ActionHandlerOnHit;
	public ActionHandler ActionHandlerOnDie;
	
	// runtime data
	
	private int CurrentCommand;

	private int NextAttackTargetScanTime;
	private int LastPatrolStartTime;

	private Vect3dF CurrentCommandTargetPos;
	private int CurrentCommandStartTime;
	private int CurrentCommandTicksDone;
	private int CurrentCommandExpectedTickCount;
	private Vect3dF BeginPositionWhenStartingCurrentCommand;		
	private SceneNode HandleCurrentCommandTargetNode;
	private boolean AttackCommandExecuted;
	private boolean Activated;
	private boolean CurrentlyShooting; // flag to be queried shoot action
	private Line3D CurrentlyShootingLine = new Line3D(); // data to be queried shoot action
			
	public TriangleSelector World;
	private SceneNode TheObject;
	private SceneManager TheSceneManager;
	private int LastTime;
	private Vect3dF StartPositionOfActor;
	private int NextPathPointToGoTo;
	
	// finalructor
			
	public AnimatorGameAI(SceneManager mgr)
	{			
		TheSceneManager = mgr;
		
		CurrentCommand = EMT_DO_NOTHING;
		NextAttackTargetScanTime = 0;
		Activated = false;
		CurrentlyShooting = false;
		PathIdToFollow = -1;
		PatrolWaitTimeMs = 3000;
		NextPathPointToGoTo = 0;
	}		
	
	public Animator createClone(SceneNode node, SceneManager newManager, int oldNodeId, int newNodeId)
	{
		AnimatorGameAI a = new AnimatorGameAI(TheSceneManager);
		a.AIType = AIType;
		a.MovementSpeed = MovementSpeed;
		a.ActivationRadius = ActivationRadius;
		a.CanFly = CanFly;
		a.Health = Health;
		a.Tags = Tags;
		a.AttacksAIWithTags = AttacksAIWithTags;
		a.PatrolRadius = PatrolRadius;
		a.RotationSpeedMs = RotationSpeedMs;
		a.AdditionalRotationForLooking = (AdditionalRotationForLooking != null) ? AdditionalRotationForLooking.clone() : null;
		a.StandAnimation = StandAnimation;
		a.WalkAnimation = WalkAnimation;
		a.DieAnimation = DieAnimation;
		a.AttackAnimation = AttackAnimation;
		a.PathIdToFollow = PathIdToFollow;
		a.PatrolWaitTimeMs = PatrolWaitTimeMs;
		
		a.ActionHandlerOnAttack = (ActionHandlerOnAttack != null) ? ActionHandlerOnAttack.createClone(oldNodeId, newNodeId) : null;
		a.ActionHandlerOnActivate = (ActionHandlerOnActivate != null) ? ActionHandlerOnActivate.createClone(oldNodeId, newNodeId) : null;
		a.ActionHandlerOnHit = (ActionHandlerOnHit != null) ? ActionHandlerOnHit.createClone(oldNodeId, newNodeId) : null;
		a.ActionHandlerOnDie = (ActionHandlerOnDie != null) ? ActionHandlerOnDie.createClone(oldNodeId, newNodeId) : null;
		return a;
	}
		
		
	 public boolean animateNode(SceneNode node,int timeMs)
	{
		if (node == null || TheSceneManager == null)
			return false;
			
		int diff = timeMs - LastTime;
		if (diff > 150) diff = 150;
		LastTime = timeMs;
		
		float characterSize = 0;			
		boolean changedNode = false;
		
		if (!(TheObject == node))
		{
			TheObject = node;
			node.updateAbsolutePosition();
			StartPositionOfActor = node.getAbsolutePosition();
		}
				
		Vect3dF currentPos = node.getAbsolutePosition();
		
		if (CurrentCommand == EMT_DIE_AND_STOP)
		{
			// do nothing
		}
		else
		if (CurrentCommand == EMT_REACH_POSITION)
		{
			// check if we reached the position

			characterSize = getCharacterWidth(node);
			if (CurrentCommandTargetPos.substract(currentPos).getLength() < characterSize)
			{
				// target reached.

				CurrentCommand = EMT_DO_NOTHING;
				setAnimation(node, EAT_STAND);
				changedNode = true;
			}
			else
			{
				// not reached position yet
				// check if we possibly hit a wall. This can be done easily by getting the moving speed and 
				// checking the start position and start time

				boolean cancelled = false;

				if (CurrentCommandTicksDone > 2)
				{
					float expectedLengthMoved = CurrentCommandTicksDone * (MovementSpeed / 1000.0f);
					float lengthMoved = BeginPositionWhenStartingCurrentCommand.substract(currentPos).getLength();

					if ( lengthMoved * 1.2 < expectedLengthMoved )
					{
						// cancel movement, moved (long)twice as we should have already.
						CurrentCommand = EMT_DO_NOTHING;
						setAnimation(node, EAT_STAND);
						cancelled = true;
					}
				}	

				if (!cancelled)
				{
					// move on to the position

					CurrentCommandTicksDone += diff;

					Vect3dF movementVec = CurrentCommandTargetPos.substract(currentPos);
					movementVec.setLength((MovementSpeed / 1000.0f) * diff);
					
					if (!this.CanFly)
						movementVec.Y = 0;

					node.Pos.addToThis(movementVec); 
				}

				// additionally, animate looking direction

				changedNode = animateRotation(node, (timeMs - CurrentCommandStartTime), 
					CurrentCommandTargetPos.substract(currentPos), RotationSpeedMs);
			}
		}
		else
		if (CurrentCommand == EMT_ATTACK_ITEM)
		{
			// attack enemy in the middle of the animation

			CurrentCommandTicksDone += diff;

			if (!AttackCommandExecuted && 
				CurrentCommandTicksDone > (CurrentCommandExpectedTickCount / 2))
			{
				// execute attack action

				CurrentlyShooting = true;

				if (ActionHandlerOnAttack != null)
					ActionHandlerOnAttack.execute(node);

				CurrentlyShooting = false;
				AttackCommandExecuted = true;
				changedNode = true;
			}

			if (CurrentCommandTicksDone > CurrentCommandExpectedTickCount)
			{
				// finished
				CurrentCommand = EMT_DO_NOTHING;
			}
			else
			{
				// rotate to attack target
				changedNode = animateRotation(node, (timeMs - CurrentCommandStartTime), 
					CurrentCommandTargetPos.substract(currentPos), 
					Math.min(RotationSpeedMs, CurrentCommandExpectedTickCount));
			}
		}
		else
		if (CurrentCommand == EMT_DO_NOTHING)
		{
			// see if we can check for the target

			// now do high level ai calculation here
			
			if (AIType == EMT_STAND_STILL ||
				AIType == EMT_RANDOMLY_PATROL ||
				AIType == EMT_FOLLOW_PATH_ROUTE ) 
			{							
				SceneNode attackTargetNode = scanForAttackTargetIfNeeded(timeMs, currentPos);
				if (attackTargetNode != null)
				{						
					// found an attack target
					float weaponDistance = getAttackDistanceFromWeapon();

					if (!Activated && ActionHandlerOnActivate != null)
						ActionHandlerOnActivate.execute(node);
					Activated = true;
					changedNode = true;

					if (attackTargetNode.getAbsolutePosition().getDistanceFrom(currentPos) < weaponDistance)
					{
						// attack target is in distance to be attacked by our weapon. Attack now, but
						// first check if there is a wall between us.
						if (isNodeVisibleFromNode(attackTargetNode, node))
						{
							// attack target is visible, attack now

							CurrentlyShootingLine.start = node.getTransformedBoundingBox().getCenter();
							CurrentlyShootingLine.end = attackTargetNode.getTransformedBoundingBox().getCenter();
							
							attackTarget( node, attackTargetNode, attackTargetNode.getAbsolutePosition(), currentPos, timeMs );
						}
						else
						{
							// attack target is not visible. move to it.
							moveToTarget( node, attackTargetNode.getAbsolutePosition(), currentPos, timeMs );
						}
					}
					else
					{
						// attack target is not in distance to be attacked by the weapon. move to it.
						moveToTarget( node, attackTargetNode.getAbsolutePosition(), currentPos, timeMs );
					}
				}
				else
				{
					// no attack target found. Do something idle, maybe patrol a bit.
					if ( AIType == EMT_RANDOMLY_PATROL || AIType == EMT_FOLLOW_PATH_ROUTE )
					{
						if (LastPatrolStartTime == 0 || timeMs > LastPatrolStartTime + PatrolWaitTimeMs)
						{
							characterSize = getCharacterWidth(node);
							Vect3dF newPos = null;
							
							if (AIType == EMT_FOLLOW_PATH_ROUTE)
							{
								// find next path point to go to
															
								FlacePathSceneNode path = null;
								SceneNode pnode = null;
								
								if (this.PathIdToFollow != -1 && this.TheSceneManager != null)
									pnode = this.TheSceneManager.getSceneNodeFromId(this.PathIdToFollow);
									
								if (pnode != null && pnode instanceof FlacePathSceneNode)
								{
									path = (FlacePathSceneNode)pnode;
											
									if (this.NextPathPointToGoTo >= path.getPathNodeCount())
										this.NextPathPointToGoTo = 0;
									
									newPos = path.getPathNodePosition(this.NextPathPointToGoTo);
								}
								
								++this.NextPathPointToGoTo;
							}
							else
							{
								// find random position to patrol to
	
								float walklen = PatrolRadius;
								LastPatrolStartTime = timeMs;
								newPos = new Vect3dF(((float)Math.random() - 0.5f) * walklen,
																((float)Math.random() - 0.5f)* walklen,
																((float)Math.random() -0.5f)* walklen);
								
								newPos.addToThis(StartPositionOfActor);
	
								if (!CanFly)
									newPos.Y = StartPositionOfActor.Y;								
							}

							
							if (!(newPos.substract(currentPos).getLength() < characterSize))
							{
								// move to patrol target
								moveToTarget( node, newPos, currentPos, timeMs );
								changedNode = true;
							}
						}
					}
				}
			}
		}
		
		return changedNode;
	}		
	
			
	// returns if rotation changed
	private boolean animateRotation(SceneNode node,int timeSinceStartRotation,Vect3dF lookvector,int rotationSpeedMs)
	{
		if (node == null)
			return false;

		boolean isCamera = (node.Type == 0x6d616366);
		if (isCamera)
			return false;

		if (!CanFly)
			lookvector.Y = 0;
			
		Matrix4 matrot = new Matrix4();
		matrot.setRotationDegrees(lookvector.getHorizontalAngle());
		Matrix4 matrot2 = new Matrix4();
		matrot2.setRotationDegrees(AdditionalRotationForLooking);
		matrot = matrot.multiply(matrot2);

		// matrot now is the wanted rotation, now interpolate with the current rotation
		Vect3dF wantedRot = matrot.getRotationDegrees();
		Vect3dF currentRot = node.Rot.clone();					

		float interpol = Math.min(timeSinceStartRotation, rotationSpeedMs) / (float)rotationSpeedMs;
		interpol = Core.clamp(interpol, 0.0f, 1.0f);

		//node->setRotation(wantedRot.getInterpolated(currentRot, interpol));

		wantedRot.multiplyThisWithScal( Core.DEGTORAD);
		currentRot.multiplyThisWithScal( Core.DEGTORAD);
		
		Quaternion q1 = new Quaternion();
		q1.setFromEuler(wantedRot.X, wantedRot.Y, wantedRot.Z);
		
		Quaternion q2 = new Quaternion();
		q2.setFromEuler(currentRot.X, currentRot.Y, currentRot.Z);
		
		q2.slerp(q2, q1, interpol);
		q2.toEuler(wantedRot);

		wantedRot.multiplyThisWithScal( Core.RADTODEG);
		
		if (node.Rot.equals(wantedRot))
			return false;
			
		node.Rot = wantedRot;
		return true;
	}
	
	public void aiCommandCancel(SceneNode node)
	{
		CurrentCommand = EMT_DO_NOTHING;
		setAnimation(node, EAT_STAND);
	}
	
	// returns if rotation changed
	public void moveToTarget(SceneNode node,Vect3dF target,Vect3dF currentPos,int now)
	{
		CurrentCommand = EMT_REACH_POSITION;
		CurrentCommandTargetPos = target;
		CurrentCommandStartTime = now;
		BeginPositionWhenStartingCurrentCommand = currentPos;
		CurrentCommandTicksDone = 0;
		CurrentCommandExpectedTickCount = 0; // invalid for this command
		setAnimation(node, EAT_WALK);
	}
	
	// returns if rotation changed
	public void attackTarget(SceneNode node,SceneNode targetnode,Vect3dF target,Vect3dF currentPos,int now)
	{
		CurrentCommand = EMT_ATTACK_ITEM;
		CurrentCommandTargetPos = target;
		CurrentCommandStartTime = now;
		HandleCurrentCommandTargetNode = targetnode;
		BeginPositionWhenStartingCurrentCommand = currentPos;
		CurrentCommandTicksDone = 0;
		CurrentCommandExpectedTickCount = 500; // seems to be a nice default value
		AttackCommandExecuted = false;

		int animDuration = setAnimation(node, EAT_ATTACK);

		if (animDuration != 0)
		{
			CurrentCommandExpectedTickCount = animDuration;
		}
	}
	
	// returns if rotation changed
	private void die(SceneNode node,Vect3dF currentPos,int now)
	{
		CurrentCommand = EMT_DIE_AND_STOP;
		CurrentCommandStartTime = now;
		BeginPositionWhenStartingCurrentCommand = currentPos;
		CurrentCommandTicksDone = 0;
		CurrentCommandExpectedTickCount = 500; // seems to be a nice default value

		int animDuration = setAnimation(node, EAT_DIE);
	}
	
	private boolean isNodeVisibleFromNode(SceneNode node1,SceneNode node2)
	{
		if (node1 == null || node2 == null)
			return false;
		
		// instead of checking the positions of the nodes, we use the centers of the boxes of the nodes
	
		Vect3dF pos1 = node1.getTransformedBoundingBox().getCenter();
		Vect3dF pos2 = node2.getTransformedBoundingBox().getCenter();

		// if this is a node with collision box enabled, move the test start position outside of the collision box (otherwise the test would collide with itself)

		if (this.TheObject == node2)
		{
			FlaceMeshSceneNode n = node2 instanceof FlaceMeshSceneNode ? (FlaceMeshSceneNode)node2 : null;
			
			if (n != null)
			{
				if (n.DoesCollision)
				{
					float extendLen = n.getBoundingBox().getExtent().getLength() * 0.5f;
					Vect3dF vect = pos2.substract(pos1);
					vect.normalize();
					vect.multiplyThisWithScal( extendLen + (extendLen * 0.02f));
					pos1.addToThis(vect);
				}
			}
		}

		return isPositionVisibleFromPosition(pos1, pos2);
	}
	
	private boolean isPositionVisibleFromPosition(Vect3dF pos1,Vect3dF pos2)
	{
		if (World == null || TheSceneManager == null)
			return true;

		if (SceneCollisionManager.getCollisionPointOfWorldWithLine(World, pos1, pos2, true, true) != null)
		{
			return false;
		}

		return true;
	}
	
	private SceneNode NearestSceneNodeFromAIAnimator_NodeOut = null;
	private float NearestSceneNodeFromAIAnimator_maxDistance = 0;
	
	private void getNearestSceneNodeFromAIAnimatorAndDistance(SceneNode node,Vect3dF currentpos,String tag)
	{
		if (node == null || !node.Visible)
			return;

		// check if the node is in the max distance

		boolean isMatching = false;
		float dist = currentpos.getDistanceFrom(node.getAbsolutePosition());	

		if (dist < NearestSceneNodeFromAIAnimator_maxDistance)
		{
			// find ai animator in the node

			AnimatorGameAI ainode = (AnimatorGameAI)node.findAnimator(AnimatorGameAI.class);

			if (ainode != null && !tag.equals("") &&
				!(ainode == this) &&
				ainode.isAlive() )
			{
				// check if animator tags are the ones we need
				isMatching = ainode.Tags.indexOf(tag) != -1;
			}
		}

		if (isMatching)
		{
			NearestSceneNodeFromAIAnimator_maxDistance = dist;
			NearestSceneNodeFromAIAnimator_NodeOut = node;
		}

		// search children of the node
		
		for (int i = 0; i<node.Children.size(); ++i)
		{				
			SceneNode child = node.Children.get(i);
			getNearestSceneNodeFromAIAnimatorAndDistance(child, currentpos, tag);
		}
	}
	
	
	private SceneNode scanForAttackTargetIfNeeded(int timems,Vect3dF currentpos)
	{
		if (ActivationRadius <= 0 || TheObject == null || AttacksAIWithTags.length() == 0 || TheSceneManager == null)
			return null;

		if (NextAttackTargetScanTime == 0 || timems > NextAttackTargetScanTime)
		{
			NearestSceneNodeFromAIAnimator_maxDistance = ActivationRadius;
			NearestSceneNodeFromAIAnimator_NodeOut = null;
			
			getNearestSceneNodeFromAIAnimatorAndDistance(TheSceneManager.getRootSceneNode(),
														 currentpos, AttacksAIWithTags );

			NextAttackTargetScanTime = timems + 500 + (int)((float)Math.random() * 1000.0f);

			return NearestSceneNodeFromAIAnimator_NodeOut;	
		}

		return null;
	}
	
	
	private float getAttackDistanceFromWeapon()
	{
		float ret = 1000;

		if (ActionHandlerOnAttack != null)
		{
			ActionShoot action = (ActionShoot)ActionHandlerOnAttack.findAction(ActionShoot.class);
			if (action != null)
			{
				ret = action.getWeaponRange();
			}
		}

		return ret;
	}
	
	private float getCharacterWidth(SceneNode node)
	{
		if (node == null)
			return 10;

		Vect3dF sz = node.getTransformedBoundingBox().getExtent();
		sz.Y = 0;
		return sz.getLength();
	}
	
	private String getAnimationNameFromType(int t)
	{
		switch(t)
		{
		case EAT_STAND: return StandAnimation;
		case EAT_WALK:  return WalkAnimation;
		case EAT_ATTACK:return AttackAnimation;
		case EAT_DIE:   return DieAnimation;
		}

		return "";
	}
	
	
	private int setAnimation(SceneNode node, int animationType)
	{
		if (node == null)
			return 0;

		// find mesh and node type

		FlaceAnimatedMeshSceneNode animatedMesh = node instanceof FlaceAnimatedMeshSceneNode ? (FlaceAnimatedMeshSceneNode)node : null;
		if (animatedMesh == null)
			return 0;
				
		SkinnedMesh skinnedmesh = animatedMesh.Mesh instanceof SkinnedMesh ? (SkinnedMesh)animatedMesh.Mesh : null;
		if (skinnedmesh == null)
			return 0;

		// find range for animation
		
		NamedAnimationRange range = skinnedmesh.getNamedAnimationRangeByName(getAnimationNameFromType(animationType));
			
		if (range != null)
		{
			animatedMesh.setFrameLoop((int)range.Begin, (int)range.End);
			if (range.FPS != 0)
				animatedMesh.setAnimationSpeed(range.FPS);
			animatedMesh.setLoopMode(animationType == EAT_WALK || animationType == EAT_STAND);
			
			return (int)((range.End - range.Begin) * range.FPS * 1000f);
		}
		else
		{
			// note: temporary bug fix. The flash animation player is
			// not able to stop an animation at (0,0), so we stop at (1,1)
			animatedMesh.setFrameLoop(1, 1);
			animatedMesh.setLoopMode(false);
		}

		return 0;
	}
		
	public boolean isCurrentlyShooting()
	{
		return CurrentlyShooting;
	}
	
	public Line3D getCurrentlyShootingLine()
	{
		return CurrentlyShootingLine;
	}
	
	public boolean isAlive()
	{
		return Health > 0;
	}

	public void OnHit(int damage,SceneNode node)
	{
		if (node == null)
			return;

		if (Health == 0)
			return; // already dead

		Health -= damage;
		if (Health < 0)
			Health = 0;

		if (Health == 0)
		{
			if (ActionHandlerOnDie != null) 
				ActionHandlerOnDie.execute(node);

			die(node, node.getAbsolutePosition(), 0);
		}
		else
		{
			if (ActionHandlerOnHit != null)
				ActionHandlerOnHit.execute(node);
		}
	}		
	
	 public Action findAction(Class<?> c)
	{
		Action ac = null;
		
		if (ActionHandlerOnAttack != null)
		{
			ac = ActionHandlerOnAttack.findAction(c);
			if (ac != null)
				return ac;
		}
		
		if (ActionHandlerOnActivate != null)
		{
			ac = ActionHandlerOnActivate.findAction(c);
			if (ac != null)
				return ac;
		}
		
		if (ActionHandlerOnHit != null)
		{
			ac = ActionHandlerOnHit.findAction(c);
			if (ac != null)
				return ac;
		}
		
		if (ActionHandlerOnDie != null)
		{
			ac = ActionHandlerOnDie.findAction(c);
			if (ac != null)
				return ac;
		}
			
		return null;
	}
}

