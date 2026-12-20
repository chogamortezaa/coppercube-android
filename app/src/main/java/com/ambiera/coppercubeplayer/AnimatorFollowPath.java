package com.ambiera.coppercubeplayer;

public class AnimatorFollowPath extends Animator
{
	public static final int EFPFEM_START_AGAIN 		= 0;
	public static final int EFPFEM_STOP 			= 1;
	public static final int EFPFEM_SWITCH_TO_CAMERA	= 2;
	
	// settings
	public int TimeNeeded;
	public boolean LookIntoMovementDirection;
	public boolean OnlyMoveWhenCameraActive;
	public String PathToFollow;
	public int TimeDisplacement;
	public Vect3dF AdditionalRotation;
	public int EndMode;
	public String CameraToSwitchTo;
	public ActionHandler TheActionHandler;
	
	// runtime		
	private int StartTime;
	private boolean TriedToLinkWithPath;
	private SceneNode LastObject;
	private boolean IsCamera;
	private FlacePathSceneNode PathNodeToFollow;
	private boolean LastTimeCameraWasInactive;
	private boolean SwitchedToNextCamera;
	private SceneManager Manager;
	private Boolean bActionFired;
	private float LastPercentageDoneActionFired;
	
	public AnimatorFollowPath(SceneManager theSceneManager)
	{			
		TimeNeeded = 5000;
		TriedToLinkWithPath = false;
		IsCamera = false;
		LookIntoMovementDirection = false;
		OnlyMoveWhenCameraActive = true;
		TimeDisplacement = 0;
		LastTimeCameraWasInactive = true;
		EndMode = EFPFEM_START_AGAIN;
		SwitchedToNextCamera = false;
		Manager = theSceneManager;
		bActionFired = false;
		LastPercentageDoneActionFired = 0;
	}		
	
	public Animator createClone(SceneNode node, SceneManager newManager, int oldNodeId, int newNodeId)
	{
		AnimatorFollowPath a = new AnimatorFollowPath(newManager);
		a.TimeNeeded = TimeNeeded;
		a.LookIntoMovementDirection = LookIntoMovementDirection;
		a.OnlyMoveWhenCameraActive = OnlyMoveWhenCameraActive;
		a.PathToFollow = PathToFollow;
		a.TimeDisplacement = TimeDisplacement;
		a.AdditionalRotation = (AdditionalRotation != null) ? AdditionalRotation.clone() : null;
		a.EndMode = EndMode;
		a.CameraToSwitchTo = CameraToSwitchTo;
		a.TheActionHandler = (TheActionHandler != null) ? TheActionHandler.createClone(oldNodeId, newNodeId) : null;
		return a;
	}
	
	
	 public boolean animateNode(SceneNode n,int timeMs)
	{
		if (n == null || Manager == null || TimeNeeded == 0)
			return false;

		if (!(n == LastObject))
		{
			setNode(n);
			return false;
		}

		linkWithPath();

		if (PathNodeToFollow == null)
			return false;
			
		boolean changed = false;
		CameraSceneNode cam;

		if (IsCamera && OnlyMoveWhenCameraActive)
		{
			// only move the camera when the active flag is set

			boolean oldActive = !LastTimeCameraWasInactive;

			cam = (CameraSceneNode)n; 
			if (!(Manager.getActiveCamera() == cam))
			{
				if (PathNodeToFollow.Nodes.size() != 0) // for the editor only, set the position to the first path node
					cam.Pos = PathNodeToFollow.getPathNodePosition(0);

				LastTimeCameraWasInactive = true;
				return false;
			}
			else
				LastTimeCameraWasInactive = false;

			if (StartTime == 0 || !oldActive)
				StartTime = timeMs;
		}

		if (StartTime == 0)
		{
			// use start time of scene
			StartTime = Manager.getStartTime();
		}	

		float percentageDone = (timeMs - StartTime + TimeDisplacement) / (float)TimeNeeded;

		// when path finished, do what set in settings
		if (percentageDone > 1.0 && !PathNodeToFollow.IsClosedCircle)
		{
			switch(EndMode)
			{
			case EFPFEM_START_AGAIN:
				percentageDone = percentageDone % 1.0f;
				break;
			case EFPFEM_STOP:
				percentageDone = 1.0f;
				break;
			case EFPFEM_SWITCH_TO_CAMERA:
				percentageDone = 1.0f;
				if (!SwitchedToNextCamera)
				{
					switchToNextCamera();
					SwitchedToNextCamera = true;
				}
				break;
			case 3: // EFPFEM_START_AGAIN_AND_DO_ACTION
				if (percentageDone > this.LastPercentageDoneActionFired + 1.0f && this.TheActionHandler != null)
				{
					this.TheActionHandler.execute(n);
					this.LastPercentageDoneActionFired = percentageDone;
				}
				percentageDone = percentageDone % 1.0f;
				break;
			case 4: // EFPFEM_STOP_AND_DO_ACTION
				percentageDone = 1.0f;
				if (!this.bActionFired && this.TheActionHandler != null)
				{
					this.TheActionHandler.execute(n);
					this.bActionFired = true;
				}
				break;
			}
		}
		else
			SwitchedToNextCamera = false;
		
		// advance node on path

		Vect3dF pos = PathNodeToFollow.getPointOnPath(percentageDone);
		changed = !pos.equals(n.Pos);
		n.Pos = pos;

		if (LookIntoMovementDirection && PathNodeToFollow.Nodes.size() > 0)
		{
			// set lookat target of moving object

			float nextOnWay = percentageDone + 0.001f;
			Vect3dF nextPos;

			if (PathNodeToFollow.IsClosedCircle)
			{
				nextPos = PathNodeToFollow.getPointOnPath(nextOnWay);
			}
			else
				nextPos = PathNodeToFollow.getPointOnPath(nextOnWay);

			if (!Core.iszero(nextPos.getDistanceTo(pos)))
			{
				Vect3dF lookvector = nextPos.substract(pos);
				lookvector.setLength(100.0f);

				if (IsCamera)
				{
					cam = (CameraSceneNode)n;
					Vect3dF newTarget = pos.add(lookvector);
					changed = changed || !newTarget.equals(cam.Target);
					cam.setTarget(newTarget);
				}
				else
				{
					//node->setRotation(AdditionalRotation + lookvector.getHorizontalAngle());
					Vect3dF newRot;
					
					if (AdditionalRotation == null || AdditionalRotation.equalsZero())
					{
						newRot = lookvector.getHorizontalAngle();
						changed = changed || !newRot.equals(n.Rot);
						n.Rot = newRot;
					}
					else
					{
						// TODO: in this part, there is a bug somewhere, but only in the flash version.
						// that's because the above version is implemented which at least works correctly
						// when AdditionalRotation is zero, and is faster additionally.
						
						Matrix4 matrot = new Matrix4();
						matrot.setRotationDegrees(lookvector.getHorizontalAngle());
						Matrix4 matrot2 = new Matrix4();
						matrot2.setRotationDegrees(AdditionalRotation);
						matrot = matrot.multiply(matrot2);

						newRot = matrot.getRotationDegrees();
						changed = changed || !newRot.equals(n.Rot);
						n.Rot = newRot;
					}
				}
			}		
		}			
		
		return changed;
	}	
		
		
	private void setNode(SceneNode n)
	{
		LastObject = n;
		if (LastObject != null)
			IsCamera = (LastObject instanceof CameraSceneNode);
	}
	
	
	private void linkWithPath()
	{
		if (TriedToLinkWithPath)
			return;

		if (PathToFollow.length() == 0)
			return;

		if (Manager == null)
			return;

		SceneNode node = Manager.getSceneNodeFromName(PathToFollow);
		if (node != null)
		{
			FlacePathSceneNode path = (node instanceof FlacePathSceneNode) ? ((FlacePathSceneNode)node) : null;
			setPathToFollow(path);
		}
	}
	
	private void setPathToFollow(FlacePathSceneNode path)
	{
		PathNodeToFollow = path;
	}
	
	private void switchToNextCamera()
	{
	    if (Manager == null)
			return;

		if (CameraToSwitchTo.length() == 0)
			return;

		SceneNode node = Manager.getSceneNodeFromName(CameraToSwitchTo);
		if (node != null)
		{
			CameraSceneNode cam = (CameraSceneNode)node;
			if (cam != null)
			{
				Renderer renderer = Manager.getLastUsedRenderer();
				if (renderer != null)
					cam.setAutoAspectIfNoFixedSet(renderer.getViewWidth(), renderer.getViewHeight());
					
				Manager.setActiveCamera(cam);
			}
		}
	}
	
	 public Action findAction(Class<?> c)
	{
		if (TheActionHandler != null)
			return TheActionHandler.findAction(c);
			
		return null;
	}

	
}

