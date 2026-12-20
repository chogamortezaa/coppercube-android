package com.ambiera.coppercubeplayer;
	
public class AnimatorKeyboardControlled extends Animator
{
	public float MoveSpeed;
	public float RunSpeed;
	public float RotateSpeed;
	public float JumpSpeed;
	public boolean PauseAfterJump = false;
	
	public float FollowSmoothingSpeed;
	public Vect3dF AdditionalRotationForLooking;
	
	public String StandAnimation;
	public String WalkAnimation;
	public String JumpAnimation;
	public String RunAnimation;
	
	public int LastJumpTime; 
	
	public boolean UseAcceleration = false;
	public float AccelerationSpeed;
	public float DecelerationSpeed;

	public boolean DisableWithoutActiveCamera;
	
	private int LastAnimationTime;		
	private boolean WasMovingLastFrame;		
	private boolean ShiftIsDown;		
	
	private boolean Registered;
	protected SceneManager SMGr;
	
	protected boolean leftKeyDown = false;
	protected boolean rightKeyDown = false;
	protected boolean upKeyDown = false;
	protected boolean downKeyDown = false;
	protected boolean jumpKeyDown = false;
	
	protected float AcceleratedSpeed = 0;
	protected boolean AccelerationIsForward = false;
	
	private float lastAnimTime;
	private boolean firstUpdate = true;
		
	public AnimatorKeyboardControlled(SceneManager mgr,boolean register /* true */)
	{			
		lastAnimTime = FlaceTimer.getTime();
		LastJumpTime = (int)lastAnimTime;
		
		DisableWithoutActiveCamera = false;
		
		SMGr = mgr;
		if (register)
			SMGr.registerSceneNodeAnimatorForEvents(this, false);
	}		
	
	public Animator createClone(SceneNode node, SceneManager newManager, int oldNodeId, int newNodeId)
	{
		AnimatorKeyboardControlled a = new AnimatorKeyboardControlled(SMGr, true);
		a.MoveSpeed = MoveSpeed;
		a.RunSpeed = RunSpeed;
		a.RotateSpeed = RotateSpeed;
		a.JumpSpeed = JumpSpeed;				
		a.FollowSmoothingSpeed = FollowSmoothingSpeed;
		a.AdditionalRotationForLooking = (AdditionalRotationForLooking != null) ? AdditionalRotationForLooking.clone() : null;		
		a.StandAnimation = StandAnimation;
		a.WalkAnimation = WalkAnimation;
		a.JumpAnimation = JumpAnimation;
		a.RunAnimation = RunAnimation;
		a.UseAcceleration = UseAcceleration;
		a.AccelerationSpeed = AccelerationSpeed;
		a.DecelerationSpeed = DecelerationSpeed;
		a.DisableWithoutActiveCamera = DisableWithoutActiveCamera;
		return a;
	}
		
	private void setKeyBool(boolean down,int code)
	{
		// 37 = left arrow key
		// 38 = up arrow key
		// 39 = right arrow key
		// 40 = down arrow key
		// 65 = a or A
		// 87 = w or W
		// 68 = d or D
		// 83 = s or S
		// 32 = space

		if (code == 37 || code == 65 )
			leftKeyDown = down;
			
		if (code == 39 || code == 68 )
			rightKeyDown = down;
			
		if (code == 38 || code == 87 )
			upKeyDown = down;			
			
		if (code == 40 || code == 83 )
			downKeyDown = down;
			
		if (code == 32)
			jumpKeyDown = down;
	}		
	
	 public void onKeyDown(char key)
	{
		ShiftIsDown = false; 
		setKeyBool(true, key);
	}
	
	
	 public void onKeyUp(char key)
	{
		ShiftIsDown = false;
		setKeyBool(false, key);
	}
	
	 public boolean animateNode(SceneNode node,int timeMs)
	{
		if (node == null)
			return false;
	
		int now = FlaceTimer.getTime();
		int timeDiff = now - LastAnimationTime;			
		if (timeDiff > 250)
			timeDiff = 250;
			
		boolean bChanged = false;
			
		LastAnimationTime = timeMs;
		
		// disable if user wants disabled without active camera following the object we are controlling
		
		if (DisableWithoutActiveCamera)
		{
			SceneNode cam = node.getSceneManager().getActiveCamera();
			if (cam != null)
			{
				Animator anToTest = cam.findAnimator(Animator3rdPersonCamera.class);
				if (anToTest != null)
				{
					Animator3rdPersonCamera an = (Animator3rdPersonCamera)anToTest;
					if (!(an.getNodeToFollow() == node))
						return false;
				}
				else
					return false;
			}
		}

		// Update rotation

		Vect3dF currentRot = node.Rot;	

		if (leftKeyDown)
		{
			currentRot.Y -= timeDiff * RotateSpeed * 0.001;
			bChanged = true;
		}

		if (rightKeyDown)
		{
			currentRot.Y += timeDiff * RotateSpeed * 0.001;
			bChanged = true;
		}

		// move forward/backward

		Vect3dF pos = node.Pos;

		Matrix4 matrot = new Matrix4();
		matrot.setRotationDegrees(currentRot);
		Vect3dF directionForward = new Vect3dF(0,0,1);

		Matrix4 matrot2 = new Matrix4();
		matrot2.setRotationDegrees(AdditionalRotationForLooking);
		matrot = matrot.multiply(matrot2);

		matrot.rotateVect(directionForward);

		boolean bRun = ShiftIsDown;
		float speed = (bRun ? RunSpeed : MoveSpeed) * (float)timeDiff;
		float origSpeed = 0;
		
		boolean bBackward = downKeyDown;
		boolean bForward = upKeyDown;
		
		if (UseAcceleration && timeDiff != 0)
		{
			if (bForward || bBackward)
			{
				// accelerate normally 

				if (AccelerationIsForward != bForward)
				{
					// user change direction.
					if (DecelerationSpeed == 0)
						AcceleratedSpeed *= -1.0; //  We need to invert the force so he has to work against it
					else
						AcceleratedSpeed = 0.0f; // no deceleration, stop immediately
				}

				AccelerationIsForward = !bBackward;

				origSpeed = speed / (float)timeDiff;
				AcceleratedSpeed += (AccelerationSpeed) * origSpeed * (timeDiff / 1000.0);
				if (AcceleratedSpeed > origSpeed) AcceleratedSpeed = origSpeed;

				speed = AcceleratedSpeed * timeDiff;
			}
			else
			{
				// no key pressed, decellerate

				if (DecelerationSpeed == 0.0)
					AcceleratedSpeed = 0;
				else
				{
					origSpeed = speed / (float)timeDiff;
					AcceleratedSpeed -= (DecelerationSpeed) * origSpeed * (timeDiff / 1000.0);
					if (AcceleratedSpeed < 0) AcceleratedSpeed = 0;
					speed = AcceleratedSpeed * timeDiff;
				}
			}
		}

		directionForward.setLength(speed);

		
		if (bForward || bBackward || (UseAcceleration && AcceleratedSpeed != 0))
		{
			Vect3dF moveVect = directionForward.clone();

			if (bBackward || (!(bForward || bBackward) && !AccelerationIsForward))
				moveVect.multiplyThisWithScal(-1.0f);

			node.Pos.addToThis(moveVect);
			bChanged = true;
			WasMovingLastFrame = true;
		}
		
		if (bForward || bBackward)
		{
			setAnimation(node, bRun ? 3 : 1, bBackward, false);

			WasMovingLastFrame = true;
			bChanged = true;
		}
		else
		{
			// stand animation, only if not falling

			boolean bFalling = false;

			AnimatorCollisionResponse a = (AnimatorCollisionResponse)node.findAnimator(AnimatorCollisionResponse.class);
			if (a != null)
				bFalling = a.isFalling();
			
			if (!bFalling && (this.hasAnimationType(node, 1) || this.hasAnimationType(node, 3) || this.hasAnimationType(node, 2)))
				setAnimation(node, 0, false, false);
		}

		// jump

		// For jumping, we find the collision response animator attached to our camera
		// and if it's not falling, we tell it to jump.
		if (jumpKeyDown)
		{
			AnimatorCollisionResponse b = (AnimatorCollisionResponse)node.findAnimator(AnimatorCollisionResponse.class);
			if (b != null && !b.isFalling())
			{
				int minJumpTime = 0;
				if (SMGr != null && SMGr.Gravity != 0)
					minJumpTime = (int)Math.floor(((float)JumpSpeed * (1.0f / SMGr.Gravity)) * 2000.0f);

				if (!PauseAfterJump ||
					(PauseAfterJump && (timeMs - LastJumpTime) > minJumpTime))
				{
					b.jump(JumpSpeed);
					setAnimation(node, 2, false, false);

					LastJumpTime = timeMs;
					
					bChanged = true;
				}
			}
		}
		
		return bChanged;
	}
	
	
	private String getAnimationNameFromType(int n)
	{
		switch(n)
		{
		case 0: return StandAnimation;
		case 1:  return WalkAnimation;
		case 2:  return JumpAnimation;
		case 3:  return RunAnimation;
		}

		return "";
	}
	
	private boolean hasAnimationType(SceneNode node, int animationType)
	{
		return setAnimation(node, animationType, false, true);
	}	
	
	private boolean setAnimation(SceneNode node,int animationType, boolean breverse, boolean testIfIsSetOnly)
	{
		if (node == null)
			return false;

		// find mesh and node type

		FlaceAnimatedMeshSceneNode animatedMesh = node instanceof FlaceAnimatedMeshSceneNode ? (FlaceAnimatedMeshSceneNode)node : null;
		if (animatedMesh == null)
			return false;
				
		SkinnedMesh skinnedmesh = animatedMesh.Mesh instanceof SkinnedMesh ? (SkinnedMesh)animatedMesh.Mesh : null;
		if (skinnedmesh == null)
			return false;

		// find range for animation
		
		NamedAnimationRange range = skinnedmesh.getNamedAnimationRangeByName(getAnimationNameFromType(animationType));
			
		if (range != null)
		{
			float wantedFPS = 1.0f * range.FPS;
			if (breverse)
				wantedFPS *= -1.0;
				
			if (testIfIsSetOnly)
			{
				return animatedMesh.EndFrame == range.End &&
					   animatedMesh.StartFrame == range.Begin;
			}
				
			if (!(animatedMesh.EndFrame == range.End &&
				 animatedMesh.StartFrame == range.Begin &&
				 Core.equals(animatedMesh.FramesPerSecond, wantedFPS)))
			{			
				animatedMesh.setFrameLoop((int)range.Begin, (int)range.End);
				if (wantedFPS != 0)
					animatedMesh.setAnimationSpeed(wantedFPS);
					
				animatedMesh.setLoopMode(animationType == 0 || animationType == 1  || animationType == 3);
			}
				
			return false;
		}
		else
		{
			// note: temporary bug fix. The flash animation player is
			// not able to stop an animation at (0,0), so we stop at (1,1)
			
			if (!testIfIsSetOnly)
			{
				animatedMesh.setFrameLoop(1, 1);
				animatedMesh.setLoopMode(false);
			}
		}

		return false;
	}
	
} // end class