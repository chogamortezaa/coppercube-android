package com.ambiera.coppercubeplayer;

public class AnimatorCameraModelViewer extends Animator
{
	public float RotateSpeed = 0.06f;
	public float Radius = 100;
	
	private int lastAnimTime;
	public boolean NoVerticalMovement = false;
			
	protected CameraSceneNode Camera;
	protected ICursorControl CursorControl;
	
	public boolean SlideAfterMovementEnd = false;
	public float SlidingSpeed = 0;
	
	private float SlidingMoveX = 0;
	private float SlidingMoveY = 0;
	
	public boolean AllowZooming = false;
	public float MinZoom = 50;
	public float MaxZoom = 100;
	public float ZoomSpeed = 1.6f;
	private float TargetZoomValue = 90;
	private float NoVerticalMovementYPos = -66666.0f;
	
	public AnimatorCameraModelViewer(CameraSceneNode cam,ICursorControl control)
	{			
		lastAnimTime = FlaceTimer.getTime();
		Camera = cam;
		CursorControl = control;
	}		
		
	
	 public boolean animateNode(SceneNode n,int timeMs)
	{
		if (Camera == null)
			return false;
			
		if (n != null && n.getSceneManager() != null && !(n.getSceneManager().getActiveCamera() == Camera))
			return false;
			
		int now = FlaceTimer.getTime();
		int timeDiff = now - lastAnimTime;			
		if (timeDiff > 250)
			timeDiff = 250;
		lastAnimTime = now;
		
		// move forwards/backwards
		
		Vect3dF pos = Camera.Pos.clone();
		Vect3dF target = Camera.Target.clone();
		Vect3dF targetvect = target.substract(Camera.getAbsolutePosition());
		
		float moveX = 0;			
		float moveY = 0;		
		
		if (CursorControl.isMouseDown())
		{
			moveX = (CursorControl.getMouseX() - CursorControl.getMouseDownX()) * RotateSpeed / 50000.0f * Config.Runtime_InputScaleFactor;			
			moveY = (CursorControl.getMouseY() - CursorControl.getMouseDownY()) * RotateSpeed / 50000.0f * Config.Runtime_InputScaleFactor;			
		}
		
		// sliding after movement ended
		
		if ( SlideAfterMovementEnd &&
			 SlidingSpeed != 0 )
		{		
			if ( Core.iszero(moveX) )
			{
				// slide a bit after movement has finished
				moveX = SlidingMoveX;

				SlidingMoveX *= 0.9f * Config.Runtime_InputScaleFactor; // this is not frame independent, but since the fps is capped, its quite ok

				if (SlidingMoveX > 0)
					SlidingMoveX = Math.max(0.0f, SlidingMoveX - (timeDiff / SlidingSpeed));				
				else
				if (SlidingMoveX < 0)
					SlidingMoveX = Math.min(0.0f, SlidingMoveX + (timeDiff / SlidingSpeed));
			}
			else
				SlidingMoveX = moveX * (SlidingSpeed / 1000.0f) * Config.Runtime_InputScaleFactor;

			if (Core.iszero(moveY) )
			{
				// slide a bit after movement has finished
				moveY = SlidingMoveY;

				SlidingMoveY *= 0.9 * Config.Runtime_InputScaleFactor; // this is not frame independent, but since the fps is capped, its quite ok

				if (SlidingMoveY > 0)
					SlidingMoveY = Math.max(0.0f, SlidingMoveY - (timeDiff / SlidingSpeed));
				else
				if (SlidingMoveY < 0)
					SlidingMoveY = Math.min(0.0f, SlidingMoveY + (timeDiff / SlidingSpeed));
			}		
			else
				SlidingMoveY = moveY * (SlidingSpeed / 1000.0f) * Config.Runtime_InputScaleFactor;
		}
					
		// horizontal movement
		
		Vect3dF strafevect = targetvect.crossProduct(Camera.UpVector);
		strafevect.Y = 0.0f;
		strafevect.normalize();
		
		if (!Core.iszero(moveX))
		{
			strafevect.multiplyThisWithScal(timeDiff * moveX);
			pos.addToThis(strafevect);
		}
					
		// vertical movement
		
		if (!NoVerticalMovement && !Core.iszero(moveY))
		{
			Vect3dF upv = Camera.UpVector.clone();
			upv.normalize();
			
			Vect3dF newpos = pos.add(upv.multiplyWithScal(timeDiff * moveY));
			Vect3dF newPosNoY = newpos.clone();
			newPosNoY.Y = target.Y;
			
			float minRadius = Radius / 10.0f;
			if (newPosNoY.getDistanceTo(target) > minRadius)
				pos = newpos;
		}
		
		// also correct vertical position if bool NoVerticalMovement is on
	
		if (NoVerticalMovement)
		{
			if (Core.equals(NoVerticalMovementYPos, -66666.0f))
				NoVerticalMovementYPos = pos.Y;

			pos.Y = NoVerticalMovementYPos;
		}
	
		// set mouse
		
		CursorControl.setMouseDownWhereMouseIsNow();
		
		
		// zoom

		if (AllowZooming)
		{	
			float newFov = Core.radToDeg(Camera.getFov());
								
			if (TargetZoomValue < MinZoom)
				TargetZoomValue = MinZoom;
			if (TargetZoomValue > MaxZoom)
				TargetZoomValue = MaxZoom;
				
			float  localZoomSpeed = ZoomSpeed;				
			localZoomSpeed = Math.abs(TargetZoomValue - newFov) / 8.0f;
			if (localZoomSpeed  < ZoomSpeed)
				localZoomSpeed  = ZoomSpeed;
										
			if (newFov < MaxZoom-localZoomSpeed && newFov < TargetZoomValue)
			{
				newFov += localZoomSpeed;
				if (newFov > MaxZoom)
					newFov = MaxZoom;
			}
			
			if (newFov > MinZoom+localZoomSpeed && newFov > TargetZoomValue)
			{
				newFov -= localZoomSpeed;
				if (newFov < MinZoom)
					newFov = MinZoom;
			}	

			Camera.setFov(Core.degToRad(newFov));
		}
		
		
		// force circle on radius
		
		targetvect = pos.substract(target);
		targetvect.setLength(Radius);
		pos = target.add(targetvect);
		
		Camera.Pos = pos;
		
		return false;
	}		
	 
	public void onMouseWheel(int delta) 
	{		
		 TargetZoomValue += delta * ZoomSpeed;
		 
		 if (TargetZoomValue < MinZoom)
			TargetZoomValue = MinZoom;
			
		 if (TargetZoomValue > MaxZoom)
			TargetZoomValue = MaxZoom;
	}
	
	
}

