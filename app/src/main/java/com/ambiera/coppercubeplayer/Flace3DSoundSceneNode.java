package com.ambiera.coppercubeplayer;

public class Flace3DSoundSceneNode extends SceneNode 
{
	public SoundRef TheSound;
	public SoundManager TheSoundManager;
	
	public Box3dF Box;
	public float MinDistance;
	public float MaxDistance;
	public int PlayMode;
	public boolean DeleteWhenFinished;
	public int MaxTimeInterval;
	public int MinTimeInterval;
	public float Volume;
	public boolean PlayAs2D;
	
	private PlayingSound ThePlayingSound;
	//private SoundTransform PlayingSoundTransform;
	private float RollOffFactor = 1.0f;
	
	private boolean SoundPlayCompleted = false;
	private int TimeMsDelayFinished = 0;
	private int PlayedCount = 0;
	
	private static final int EPM_NOTHING = 0;
	private static final int EPM_RANDOM = 1;
	private static final int EPM_LOOPING = 2;
	private static final int EPM_ONCE = 3;
	
	public Flace3DSoundSceneNode(SoundManager theSoundManager)
	{
		TheSoundManager = theSoundManager;
	}
	
	
	 public void OnRegisterSceneNode(SceneManager mgr)
	{						
		if (this.Visible)
		{
			//mgr.registerNodeForRendering(this, SceneManager.REGISTER_MODE_LIGHTS);
			super.OnRegisterSceneNode(mgr);
		}
	}
	
	
	 public Box3dF getBoundingBox()
	{
		return Box;
	}
	
			
	 public void render(Renderer renderer)
	{
		
	}
	
	
	private float get2DAngle(float X,float Y)
	{
		if (Y == 0.0) // corrected thanks to a suggestion by Jox
			return X < 0 ? 180 : 0;
		else if (X == 0.0)
			return Y < 0 ? 90 : 270;

		float tmp = (float)(Y / Math.sqrt(X*X + Y*Y));
		tmp = (float)Math.atan(Math.sqrt(1.0 - (tmp*tmp)) / tmp) * Core.RADTODEG;

		if (X>0.0 && Y>0.0)
			return tmp + 270;
		else
		if (X>0.0 && Y<0.0)
			return tmp + 90;
		else
		if (X<0.0 && Y<0.0)
			return 90 - tmp;
		else
		if (X<0.0 && Y>0.0)
			return 270 - tmp;

		return tmp;
	}
	
	//! normalizes an angle, returns the same angle clamped into (0;360)
	private float normalizeAngle(float angleInGrad)
	{
		return (float)(( angleInGrad % 360.0f) + 360.0) % 360.0f;
	}

	//! normalizes an angle to an angle between -180 and +180 grad. 
	/** If you need to find the smallest amount to turn a gun or head or whatever
	to a certain angle, or find the smallest amount to turn to go a certain direction,
	you shouldn't have to go more than 180 degrees in either direction. */
	private float normalizeRelativeAngle(float angleInGrad)
	{
		return (float)((angleInGrad + (7*180.0f)) % (360.0f)) - 180.0f; 
	}
	
	private void updateSoundFor3DSound(PlayingSound playingSound, Vect3dF Position, SceneManager mgr)
	{
		float effectiveVolume = Volume;
		
		if (mgr == null)
			return;
			
		if (playingSound == null)
			return;

		// calculate distance
		
		CameraSceneNode cam = mgr.getActiveCamera();
		if (cam == null)
			return;	
			
		Vect3dF listenerPos = cam.getAbsolutePosition();
		Vect3dF lookdir = cam.getTarget().substract(listenerPos);
		lookdir.normalize();
		
		float distanceToListener = listenerPos.getDistanceTo(Position);

		if ( distanceToListener < MinDistance )
		{
			// no change in volume, listener is inside minDistance
		}
		else
		{
			// calculate volume attenuation/rolloff

			distanceToListener -= MinDistance;
			float fact = MaxDistance - MinDistance;

			if (fact > 0)
			{
				/*if (false) // linear
				{
					// linear rolloff

					float interpol = distanceToListener / fact; // interpol is 0 if far away, 1 if close
					effectiveVolume = effectiveVolume * (10.0f - interpol);
				}
				else*/
				{
					// logarithmic rolloff

					if ( distanceToListener > fact ) // keep volume at same level at max distance
						distanceToListener = fact;

					float loga = 10.0f;

					if (distanceToListener != 0)
						loga = MinDistance / distanceToListener;

					distanceToListener *= RollOffFactor;

					effectiveVolume = effectiveVolume * loga;
				}

				if (effectiveVolume > 10.0f)
					effectiveVolume = 10.0f;
			}
			else
				effectiveVolume = 10.0f;
		}

		// set pan
		// we assume here that the upvector will either be (1,0,0), (0,1,0) or (0,0,1)
		// TODO: transform point into that plane if not

		/*float lookangle = 0;
		float toSoundAngle = 0;

		Vect3dF normUp = cam.getUpVector().clone();
		normUp.normalize();
		normUp.X *= normUp.X;
		normUp.Y *= normUp.Y;
		normUp.Z *= normUp.Z;

		if (normUp.Y >= normUp.X && normUp.Y >= normUp.Z)
		{
			// irrlicht default, Y is up
			lookangle = get2DAngle(lookdir.X, lookdir.Z);
			toSoundAngle = get2DAngle(Position.X - listenerPos.X, Position.Z - listenerPos.Z);
		}
		else
		if (normUp.X >= normUp.Y && normUp.X >= normUp.Z)
		{
			// X is up
			lookangle = get2DAngle(lookdir.Y, lookdir.Z);
			toSoundAngle = get2DAngle(Position.Y - listenerPos.Y, Position.Z - listenerPos.Z);
		}
		else
		{
			// Z is up
			lookangle = get2DAngle(lookdir.X, lookdir.Y);
			toSoundAngle = get2DAngle(Position.X - listenerPos.X, Position.Y - listenerPos.Y);
		}

		lookangle = normalizeAngle(lookangle);
		toSoundAngle = normalizeAngle(toSoundAngle);

		float lookAngleToSoundAngle = lookangle - toSoundAngle;

		lookAngleToSoundAngle = normalizeRelativeAngle(lookAngleToSoundAngle);

		// we need to set the pan between -1.0 and 1.0, the realAngle
		float effectivePan = (lookAngleToSoundAngle / 180.0);
		if (effectivePan > 1.0)
			effectivePan = 1.0;
		if (effectivePan < -1.0)
			effectivePan = -1.0;
			
		strans.pan = effectivePan;*/
		
		// set volume
		if (effectiveVolume > 1.0f)
			effectiveVolume = 1.0f;
			
		TheSoundManager.setVolume(playingSound, effectiveVolume);
	}
	
	private void startSound(boolean loop /* = false */)
	{
		if (ThePlayingSound == null && TheSound != null)
		{
			try
			{
				SoundPlayCompleted = false;
				ThePlayingSound = TheSoundManager.play2D(this.TheSound, loop);

				if (!this.PlayAs2D)
				{
					Vect3dF pos = getAbsolutePosition();
					updateSoundFor3DSound(ThePlayingSound, pos, TheSceneManager);					
				}
			}				
			catch(Exception e)
			{
				Debug.print("could not play sound");
			}	
		}
	}
	
	//private void soundCompleteHandler(Event e) 
	//{
     //   SoundPlayCompleted = true;
    //}
	
	// returns true if something was changed
	public boolean OnAnimate(SceneManager mgr,int timeMs)
	{		 
		super.OnAnimate(mgr, timeMs);
		
		try
		{		
			Vect3dF pos = getAbsolutePosition();
			
			if (ThePlayingSound != null && !PlayAs2D)
			{
				// update 3d position of the sound
				updateSoundFor3DSound(ThePlayingSound, pos, mgr);		
			}
			
			
			switch(PlayMode)
			{
			case EPM_NOTHING:
				break;
			case EPM_RANDOM:
				{
					if (ThePlayingSound != null && SoundPlayCompleted)
					{
						ThePlayingSound = null;

						// calculate next play time

						int delta = MaxTimeInterval - MinTimeInterval;

						if (delta < 2)
							delta = 2;

						TimeMsDelayFinished = timeMs + (int)(Math.random() * delta) + MinTimeInterval;
					}
					else
					if (ThePlayingSound == null && (TimeMsDelayFinished == 0 || timeMs > TimeMsDelayFinished))
					{
						// play new sound		

						if (TheSound != null)
							startSound(false);
					}
				}
				break;
			case EPM_LOOPING:
				{
					if (ThePlayingSound == null)
					{
						if (TheSound != null)
						{
							startSound(true);
						}
					}
				}
				break;
			case EPM_ONCE:
				{
					if (PlayedCount > 0)
					{
						// stop
					}
					else
					{
						// start

						if (TheSound != null)
						{
							startSound(true);
							++PlayedCount;
						}
					}
				}
				break;
			}
		}
		catch(Exception e)
		{
			Debug.print("Error:" + e);
		}
	
		return false;
	}	
	
	
	 public SceneNode createClone(SceneNode newparent, int oldNodeId, int newNodeId)
	{
		Flace3DSoundSceneNode c = new Flace3DSoundSceneNode(TheSoundManager);
		cloneMembers(c, newparent, oldNodeId, newNodeId);
			
		if (Box != null)
			c.Box = Box.clone();
		
		return c;
	}
	
	
	public String getTypeAsString()
	{
		return "sound";
	}
}

