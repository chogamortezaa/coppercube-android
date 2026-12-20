package com.ambiera.coppercubeplayer;
	
public class AnimatorCameraFPS extends Animator
{
	public float MaxVerticalAngle = 88.0f;
	public float moveSpeed = 0.06f;
	public float rotateSpeed = 200.0f;
	public float jumpSpeed;
	
	public boolean moveByMouseDown = true; // move camera look direction only when the mouse is dragged and down
	public boolean moveByMouseMove = false; // move camera look direction by mouse movement, relative to distance of screen center
	public boolean moveByPanoDrag = false; // move camera look direction only when the mouse is dragged and down, but don't reset down position
	
	protected final float moveByMouseMoveSpeedFactor = 100.0f;
			
	private int lastAnimTime;
	public boolean NoVerticalMovement = false;
	
	protected boolean leftKeyDown = false;
	protected boolean rightKeyDown = false;
	protected boolean upKeyDown = false;
	protected boolean downKeyDown = false;
	protected boolean jumpKeyDown = false;
	
	private float relativeRotationX = 0;
	private float relativeRotationY = 0;
	
	//protected TextField debugTextField;
		
	public float minZoom = 20; 
	public float maxZoom = 100;
	public float zoomSpeed = (maxZoom - minZoom) / 50.0f;
	
	public float targetZoomValue = 90;
	public boolean mayZoom;
	protected boolean mayMove;
	
	public int MoveSmoothing = 0; // milliseconds needed to slow down movement
	protected Vect3dF lastMoveVector = new Vect3dF(0,0,0);
	protected int lastMoveTime = 0;
	
	protected CameraSceneNode Camera;
	protected ICursorControl CursorControl;
	protected boolean InterfaceCreated;
	
	protected boolean LastTimeJumpKeyWasUp;
	
	protected int LastMouseDownLookX;
	protected int LastMouseDownLookY;
	
	public AnimatorCameraFPS(CameraSceneNode cam,ICursorControl control)
	{			
		lastAnimTime = FlaceTimer.getTime();
		Camera = cam;
		CursorControl = control;
		
		mayMove = true;
		mayZoom = true;
		
		LastMouseDownLookX = -1;
		LastMouseDownLookY = -1;
		
		LastTimeJumpKeyWasUp = true;
		
		if (cam != null)
			lookAt(Camera.getTarget());
	}		
	
	
	public void setMayMove(boolean b)
	{
		mayMove = b;
	}
	
	public void lookAt(Vect3dF target)
	{
		Vect3dF vect = target.substract(Camera.Pos);
		vect = vect.getHorizontalAngle();
		relativeRotationX = vect.X;
		relativeRotationY = vect.Y;
		
		if (relativeRotationX > MaxVerticalAngle)
			relativeRotationX -= 360.0;
	}
	
	
	 public boolean animateNode(SceneNode n,int timeMs)
	{
		if (Camera == null)
			return false;
			
		if (n != null && n.getSceneManager() != null && !(n.getSceneManager().getActiveCamera() == Camera))
			return false;
			
		createInterface();
		
		int now = FlaceTimer.getTime();
		int timeDiff = now - lastAnimTime;			
		if (timeDiff > 250)
			timeDiff = 250;
		lastAnimTime = now;
		
		// update input settings: Android is a touch screen os, so 'moveByMouseMove' doesn't make any sense and 
		// must be replaced by 'moveByMouseDown'
		
		if (moveByMouseMove)
		{
			moveByMouseMove = false;
			moveByMouseDown = true;
		}
		
		
		// move forwards/backwards
		
		Vect3dF pos = Camera.Pos.clone();
		
		if (mayMove && (upKeyDown || downKeyDown))
		{
			Vect3dF moveVect = Camera.Pos.substract(Camera.getTarget());
			
			if (NoVerticalMovement)
				moveVect.Y = 0;
			
			moveVect.normalize();
			
			
			if (upKeyDown)
			{
				pos.addToThis(moveVect.multiplyWithScal(moveSpeed * -timeDiff));
			}
			
			if (downKeyDown)
			{
				pos.addToThis(moveVect.multiplyWithScal(moveSpeed * timeDiff));
			}
		}
		
		// strafe
				
		if (mayMove && (leftKeyDown || rightKeyDown))
		{
			Vect3dF strafeVect = Camera.Pos.substract(Camera.getTarget()).crossProduct(Camera.getUpVector());
			strafeVect.normalize(); 
			
			if (leftKeyDown)
			{
				strafeVect = strafeVect.multiplyWithScal(moveSpeed * -timeDiff);
				
				pos.addToThis(strafeVect);
				Camera.setTarget(Camera.getTarget().add(strafeVect));
			}
			
			if (rightKeyDown)
			{
				strafeVect = strafeVect.multiplyWithScal(moveSpeed * timeDiff);
				
				pos.addToThis(strafeVect);
				Camera.setTarget(Camera.getTarget().add(strafeVect));
			}
		}
		
		// move smoothing
	
		if (this.MoveSmoothing != 0)
		{
			Vect3dF lastMove = pos.substract(this.Camera.Pos);
			if (!lastMove.equalsZero())
			{
				// moved by user this frame, no smoothing, but record movement
				this.lastMoveVector = lastMove;
				this.lastMoveVector.multiplyThisWithScal(1.0f / timeDiff);
				this.lastMoveTime = now;
			}
			else
			{
				// not moved by user this frame, add movement smoothing
				
				if (this.lastMoveTime != 0 && !this.lastMoveVector.equalsZero())
				{				
					int smoothTime = now - this.lastMoveTime;
					if (smoothTime > 0 && smoothTime < this.MoveSmoothing )
					{
						float smoothLength = this.lastMoveVector.getLength() * (1.0f - (smoothTime / this.MoveSmoothing)) * timeDiff;
						
						Vect3dF v = this.lastMoveVector.clone();
						v.normalize();				
						v.multiplyThisWithScal(smoothLength * 0.5f);
					
						pos.addToThis(v);
					}
					else
						this.lastMoveVector.set(0.0f,0.0f,0.0f);
				}
			}
		}
			
		
		Camera.Pos = pos;
		
		// zoom
		
		/*if (mayZoom)
		{	
			float newFov = Core.radToDeg(Camera.getFov());
			
			targetZoomValue += getAdditionalZoomDiff() * timeDiff;
								
			if (targetZoomValue < minZoom)
				targetZoomValue = minZoom;
			if (targetZoomValue > maxZoom)
				targetZoomValue = maxZoom;
				
			float localZoomSpeed = zoomSpeed;				
			localZoomSpeed = Math.abs(targetZoomValue - newFov) / 8.0f;
			if (localZoomSpeed  < zoomSpeed)
				localZoomSpeed  = zoomSpeed;
										
			if (newFov < maxZoom-localZoomSpeed && newFov < targetZoomValue)
			{
				newFov += localZoomSpeed;
				if (newFov > maxZoom)
					newFov = maxZoom;
			}
			
			if (newFov > minZoom+localZoomSpeed && newFov > targetZoomValue)
			{
				newFov -= localZoomSpeed;
				if (newFov < minZoom)
					newFov = minZoom;
			}	

			Camera.setFov(Core.degToRad(newFov));
		}*/
				
		// change camera target with mouse
		
		Vect3dF target = new Vect3dF(0,0,1);
		Matrix4 mat = new Matrix4();
		mat.setRotationDegrees(new Vect3dF( relativeRotationX, relativeRotationY, 0));
		mat.transformVect(target);			

		// move lookat target up / down
		
		final int maxdiff = 300; // to limit the maximum diff in pixels			
		float ydiff = 0;
		float rotateSpeedFact = 1.0f / 50000.0f * Config.Runtime_InputScaleFactor;
		
		// this is inconsistent, removed in 2.5.4 temporarily, but it simply feels better
		if (moveByMouseDown)
			rotateSpeedFact *= 3.0;
		
		boolean bOver2DOverlay = false;
		if (n != null && n.getSceneManager() != null && CursorControl != null)
			bOver2DOverlay = n.getSceneManager().isCoordOver2DOverlayNode(CursorControl.getMouseX(), CursorControl.getMouseY(), true) != null;
			
		float distanceToCenter=0;
			
		if (!bOver2DOverlay)
		{
			// this works nice, but not for touch controls
			//if (CursorControl.isMouseDown())
			//	ydiff = CursorControl.getMouseY() - CursorControl.getMouseDownY();
			
			if ( CursorControl.isMouseDown() )
			{
				int my = CursorControl.getMouseY();				
				ydiff = LastMouseDownLookY == -1 ? 0 : (my - LastMouseDownLookY);		
				//if (ydiff != 0)
				//	CursorControl.LastCameraDragTime = now;
					
				LastMouseDownLookY = my;
			}
			else
				LastMouseDownLookY = -1;
		}
		else
			LastMouseDownLookY = -1;
			
		ydiff += getAdditionalYLookDiff();
		
		if (ydiff > maxdiff) ydiff = maxdiff;
		if (ydiff < -maxdiff) ydiff = -maxdiff;
		relativeRotationX += ydiff * (timeDiff * (rotateSpeed * rotateSpeedFact));
		
		if (relativeRotationX < -MaxVerticalAngle)
			relativeRotationX = -MaxVerticalAngle;
		if (relativeRotationX > MaxVerticalAngle)
			relativeRotationX = MaxVerticalAngle;
			
		// move lookat target left / right
			
		int xdiff = 0;
		
		if (!bOver2DOverlay)
		{
			//if (CursorControl.isMouseDown())
			//	xdiff = (CursorControl.getMouseX() - CursorControl.getMouseDownX());
			
			if ( CursorControl.isMouseDown() )
			{
				int mx = CursorControl.getMouseX();				
				xdiff = LastMouseDownLookX == -1 ? 0 : (mx - LastMouseDownLookX);		
				//if (xdiff != 0)
				//	CursorControl.LastCameraDragTime = now;
					
				LastMouseDownLookX = mx;
			}
			else
				LastMouseDownLookX = -1;
		}
		else
			LastMouseDownLookX = -1;
			
		xdiff += getAdditionalXLookDiff();
			
		if (xdiff > maxdiff) xdiff = maxdiff;
		if (xdiff < -maxdiff) xdiff = -maxdiff;
		relativeRotationY += xdiff * (timeDiff * (rotateSpeed * rotateSpeedFact));	

		if (moveByMouseDown)
			CursorControl.setMouseDownWhereMouseIsNow();
			
		// jump control
		
		if (mayMove)
		{
			if (jumpKeyDown)
			{				
				if (LastTimeJumpKeyWasUp)
				{
					AnimatorCollisionResponse a = (AnimatorCollisionResponse)n.findAnimator(AnimatorCollisionResponse.class);
					if (a != null && !a.isFalling())
					{
						LastTimeJumpKeyWasUp = false;
						a.jump(jumpSpeed);
					}
				}
			}
			else
				LastTimeJumpKeyWasUp = true;
		}
		
			
		// finally set target
		
		Camera.setTarget(Camera.Pos.add(target));
				
		
		return false;
	}		
	
	
	 public boolean onMouseDown(int x, int y, int key, int pointerid) 
	{	
		super.onMouseDown(x, y, key, pointerid);
		return false;
	}
	
	
	public void onMouseWheel(int delta) 
	{	 

		// on android, we disable zooming with mousewheel if this is an actual fps camera, because this can easily happen by accident in fps mode
		/*if (mayMove && !Core.equals(moveSpeed,0.0f))
			return;
		
		 targetZoomValue += delta * zoomSpeed;
		 
		 if (targetZoomValue < minZoom)
			targetZoomValue = minZoom;
			
		 if (targetZoomValue > maxZoom)
			targetZoomValue = maxZoom;*/
	}
	
	
	 public boolean onMouseUp(int x, int y, int key, int pointerid) 
	{
		super.onMouseUp(x, y, key, pointerid);
		return false;
	}
	
	
	 public boolean onMouseMove(int x, int y, int pointerid)
	{
		super.onMouseMove(x, y, pointerid);
		return false;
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
		setKeyBool(true, key);
	}
	
	
	 public void onKeyUp(char key)
	{
		setKeyBool(false, key);
	}
	
	
	protected void createInterface()
	{
		if (InterfaceCreated || CursorControl == null)
			return;
						
		// add debug text field
		
		/*if (Config.ShowCameraDebugTexts)
		{
			debugTextField = new TextField();
			
			CursorControl.addSpriteChild(debugTextField);

			debugTextField.y = 40;
			debugTextField.text = "";
			debugTextField.textColor = 0xffffff;
			debugTextField.selectable = false;
			debugTextField.wordWrap = false;
			debugTextField.multiline = false;
			debugTextField.autoSize = TextFieldAutoSize.LEFT;	
		}*/
		
		InterfaceCreated = true;
	}
	
	// for adding force to look to left or right
	protected int getAdditionalXLookDiff()
	{
		return 0;
	}
	
	// for adding force to look up or down
	protected int getAdditionalYLookDiff()
	{
		return 0;
	}
	
	// for adding force to look to left or right
	protected float getAdditionalZoomDiff()
	{
		return 0;
	}
}

