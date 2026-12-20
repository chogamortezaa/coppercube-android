package com.ambiera.coppercubeplayer;

	
public class AnimatorCollisionResponse extends Animator
{
	public Vect3dF Radius;
	public boolean AffectedByGravity = true;
	public Vect3dF Translation;
	public Vect3dF LastPosition;
	public boolean UseInclination;
	
	private int LastAnimationTime;
	public float SlidingSpeed;
	public TriangleSelector World;
	
	private boolean Falling;
	private SceneNode Node;
	private int FallStartTime;
	public boolean UseFixedSlidingSpeed = false;
	
	private float JumpForce = 0;
	
	public AnimatorCollisionResponse()
	{		
		reset();
	}		
	
	public Animator createClone(SceneNode node, SceneManager newManager, int oldNodeId, int newNodeId)
	{
		AnimatorCollisionResponse a = new AnimatorCollisionResponse();
		a.Radius = Radius.clone();
		a.AffectedByGravity = AffectedByGravity;
		
		if (Translation != null)
			a.Translation = Translation.clone();
		
		if (LastPosition != null)
			a.LastPosition = LastPosition.clone();
		
		a.UseInclination = UseInclination;
		a.World = World;
		return a;
	}
	
	// resets the animator, in this case, makes it possible to set a scene node postition
	// while moving through walls
	public void reset()
	{
		Node = null;
		LastAnimationTime = FlaceTimer.getTime();
	}		
	
	 public boolean animateNode(SceneNode n,int timeMs)
	{
		if (World == null)
			return false;
			
		int difftime = timeMs - LastAnimationTime;
		if (difftime > 150) difftime = 150;
		LastAnimationTime = timeMs;
		
		if (!(Node == n))
		{
			Node = n;
			LastPosition = Node.Pos.clone();
		}

		Vect3dF pos = Node.Pos.clone();
		Vect3dF vel = Node.Pos.substract(LastPosition);
		
		Vect3dF gravity = new Vect3dF(0.0f, -0.1f * Node.TheSceneManager.Gravity, 0.0f);
		if (!AffectedByGravity)
			gravity.Y = 0.0f;
		
		Vect3dF gravityPerFrame = gravity.multiplyWithScal(difftime);
		
		// calculate acceleration of gravity when falling
		if (!Falling)
		{
			gravityPerFrame.multiplyThisWithScal(0.001f); // disable acceleration of gravity
		}
		else
		{
			float fact = ((timeMs - FallStartTime) / 1000.0f);
			if (fact > 5) fact = 5;
			gravityPerFrame.multiplyThisWithScal(fact);
		}
		
		// jump

		if (JumpForce > 0)
		{
			vel.Y += (JumpForce * 0.001f * difftime);
			
			JumpForce -= difftime;
			if (JumpForce < 0) JumpForce = 0;		
		}
		
		// now finally collide
		
		Vect3dF force = vel.add(gravityPerFrame);
		
		if (!force.equalsZero())
		{
			// this is the sliding speed on other targets
			if (!UseFixedSlidingSpeed)
				SlidingSpeed = Radius.getLength() * 0.001f; //* 0.000001f;
			  
			CameraSceneNode cam = (n instanceof CameraSceneNode) ? (CameraSceneNode)n : null;
			Vect3dF camvect = null;
			if (cam != null)
				camvect = cam.Target.substract(cam.Pos);
				
			Triangle3d triangle = new Triangle3d();
			FloatRef objFalling = new FloatRef();
			objFalling.N = 0;
			
			World.setNodeToIgnore(n);
			
			pos = SceneCollisionManager.getCollisionResultPosition(
				World, LastPosition.substract(Translation), Radius, vel, 
				triangle, objFalling, SlidingSpeed, gravityPerFrame);
				
			World.setNodeToIgnore(null);
				
			pos.addToThis(Translation);
			
			if (objFalling.N < 0.5)
			{
				Falling = false;
			}
			else
			{
				if (!Falling)
					FallStartTime = timeMs;
					
				Falling = true;
			}
			
			if (n.Pos.equals(pos))
			{
				LastPosition = n.Pos.clone();
				return false;
			}
				
			n.Pos = pos.clone();
			
			// rotate object if inclination is enabled (for vehicles)
			if (UseInclination)
			{
				if (!Falling)
				{						
					if (!(triangle.pointA.equalsZero() && triangle.pointB.equalsZero() && triangle.pointC.equalsZero()))
					{
						// rotate triangle with rotation of car 

						float rot = n.Rot.Y;
						Vect3dF center = triangle.pointA.add(triangle.pointB).add(triangle.pointC);
						center.multiplyThisWithScal(1.0f / 3.0f);

						triangle.pointA.X -= center.X;
						triangle.pointA.Z -= center.Z;
						triangle.pointB.X -= center.X;
						triangle.pointB.Z -= center.Z;
						triangle.pointC.X -= center.X;
						triangle.pointC.Z -= center.Z;
						
						triangle.pointA.rotateXZBy(rot);
						triangle.pointB.rotateXZBy(rot);
						triangle.pointC.rotateXZBy(rot);
						
						triangle.pointA.X += center.X;
						triangle.pointA.Z += center.Z;
						triangle.pointB.X += center.X;
						triangle.pointB.Z += center.Z;
						triangle.pointC.X += center.X;
						triangle.pointC.Z += center.Z;

						// get rotation of triangle normal
						
						Vect3dF nrm = triangle.getNormal();
						Vect3dF wantedRot = new Vect3dF();
						
						wantedRot.X = (float)Math.atan2(nrm.Z, nrm.Y) * Core.RADTODEG;
						wantedRot.Y = n.Rot.Y;
						wantedRot.Z = (float)-Math.atan2(nrm.X, nrm.Y) * Core.RADTODEG;

						n.Rot = wantedRot;
					}
				}
			}
		
			if (cam != null && camvect != null)
			{
				boolean bAnimateTarget = true;
				for (int i = 0; i<n.Animators.size(); ++i)
				{
					Animator totest = n.Animators.get(i);
					if (totest instanceof AnimatorCameraModelViewer)
					{
						bAnimateTarget = false;
						break;
					}
				}
			
				if (bAnimateTarget)
					cam.Target = n.Pos.add(camvect);
			}
		}		
		
		boolean changed = LastPosition.equals(n.Pos);
		LastPosition = n.Pos.clone();
		return changed;
	}	

	public boolean isFalling()
	{		
		return Falling;
	}
	
	public void jump(float speed)
	{
		if (JumpForce == 0)
			JumpForce = speed * 100;
	}
}

