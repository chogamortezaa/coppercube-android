package com.ambiera.coppercubeplayer;
	
    public class AnimatorRotation extends Animator
	{
		public Vect3dF Rotation;
		private int StartTime;
		
		private boolean RotateToTargetAndStop = false; // for setRotateToTargetAndStop
		private int RotateToTargetEndTime; // for setRotateToTargetAndStop
		private Vect3dF BeginRotation; // for setRotateToTargetAndStop
		
		public AnimatorRotation()
		{		
			StartTime = FlaceTimer.getTime();
		}		
		
		public Animator createClone(SceneNode node, SceneManager newManager, int oldNodeId, int newNodeId)
		{
			AnimatorRotation a = new AnimatorRotation();
			a.Rotation = Rotation.clone();
			a.StartTime = StartTime;
			return a;
		}
		
		public boolean animateNode(SceneNode n,int timeMs)
		{
			int difftime = timeMs - StartTime;

			if (!RotateToTargetAndStop)
			{
				if (difftime != 0)
				{
					n.Rot.addToThis( Rotation.multiplyWithScal(difftime / 10.0f) );
					
					StartTime = timeMs;
					return true;
				}
			}
			else
			{
				// rotate to a target rotation and then stop
			
				if (RotateToTargetEndTime - StartTime == 0)
					return false;

				float interpol = (timeMs - StartTime) / (float)(RotateToTargetEndTime - StartTime);
				if (interpol > 1.0)
				{
					// end reached, destroy this animator
					n.Rot = Rotation.clone();
					n.removeAnimator(this);
				}
				else
				{
					// interpolate 
					
					Quaternion q1 = new Quaternion();
					q1.setFromEuler(Rotation.X * Core.DEGTORAD, Rotation.Y * Core.DEGTORAD, Rotation.Z * Core.DEGTORAD);
					
					Quaternion q2 = new Quaternion();
					q2.setFromEuler(BeginRotation.X * Core.DEGTORAD, BeginRotation.Y * Core.DEGTORAD, BeginRotation.Z * Core.DEGTORAD);
					
					q2.slerp(q2, q1, interpol);
					Vect3dF newRot = new Vect3dF();
					q2.toEuler(newRot);

					newRot.multiplyThisWithScal(Core.RADTODEG);
					n.Rot = newRot;	
					
					return true;
				}
			}
			
			return false;
		}	

		public void setRotateToTargetAndStop(Vect3dF targetRot,Vect3dF beginRot,int timeForMovement)
		{		
			RotateToTargetAndStop = true;
			Rotation = targetRot.clone();
			BeginRotation = beginRot.clone();
			RotateToTargetEndTime = StartTime + timeForMovement;
		}			
    }
    
