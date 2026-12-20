package com.ambiera.coppercubeplayer;

import java.util.TreeSet;

public class DisplayEngineBase implements ICursorControl
{
	protected Renderer TheRenderer; 
	protected FlaceScene RenderScene;
	
	private boolean MouseIsDown;
	private int MouseDownX;
	private int MouseDownY;
	private int MouseX;
	private int MouseY;
	
	private int LastBGColorSet = -1;
	
	protected boolean IsPaused;
	private boolean MouseInContainer = true;
	private boolean WantsToQuit = false;
	
	protected String LicenseString; // does not make any sense and only to confuse crackers, see below
	
	public TreeSet<Integer> PointerIdSet = null;
	
	public DisplayEngineBase(float sizex,float sizey, TextureManager textureManager)
	{		
		MouseIsDown = false;
		IsPaused = false;
		
		boolean autoScaleToStage = false;
		boolean interactive = false;
		
		//TheRenderer = new RendererOpenGLES2(this, (int)sizex, (int)sizey, textureManager);
		
	
		// listen to frame changes
		//addEventListener(Event.ENTER_FRAME, onEnterFrame);
			
		// mouse events
		
		/*if (thestage)
		{	
			thestage.addEventListener(MouseEvent.MOUSE_DOWN, 	onMouseDown, 	false, 0, true);	
			thestage.addEventListener(MouseEvent.MOUSE_UP, 	 	onMouseUp, 		false, 0, true);	
			thestage.addEventListener(MouseEvent.MOUSE_MOVE,  	onMouseMove, 	false, 0, true);
			thestage.addEventListener(MouseEvent.MOUSE_WHEEL, 	onMouseWheel);
			thestage.addEventListener(Event.MOUSE_LEAVE, 	onMouseLeave);
			//thestage.addEventListener(MouseEvent.MOUSE_OUT, 	onMouseLeave);
			thestage.addEventListener(MouseEvent.MOUSE_OVER, 	onMouseOver);
			
			//thestage.stage.addEventListener(KeyboardEvent.KEY_DOWN, 	onKeyDown);
			//thestage.stage.addEventListener(KeyboardEvent.KEY_UP, 	onKeyUp);	
			
			thestage.addEventListener(KeyboardEvent.KEY_DOWN, 	onKeyDown);
			thestage.addEventListener(KeyboardEvent.KEY_UP, 	onKeyUp);	

			thestage.focus = thestage;				
		}*/
	}
	
	public void forceRedrawNextFrame()
	{
		// implemented in derived class
	}
	
	public void setRenderer(Renderer r)
	{
		TheRenderer = r;
	}
	
	public void quit()
	{
		WantsToQuit = true;
		
		CopperCubePlayerActivity.lastActitivy.finish();
	}
	
	public boolean wantsToQuit()
	{
		return WantsToQuit;
	}
		
	public Renderer getRenderer()
	{
		return TheRenderer;
	}
	
	public boolean updateSize(int w,int h)
	{
		if (TheRenderer != null)
			return TheRenderer.updateSize(w, h);
		
		this.forceRedrawNextFrame();
			
		return false;
	}

  
    protected void onBeforeRendering() 
	{
		// to be implemented in derived class.
    }   

	protected void onAfterRendering() 
	{
		// to be implemented in derived class. 			
    }   	
	
	
	// to be called from the render thread, renders and draws everything
    public void onEnterFrame() 
	{
		try
		{
			onBeforeRendering();
				
			if (!IsPaused)
			{
				if (RenderScene != null)
				{
					FlaceTimer.tick();
					TheRenderer.registerFrame();
					
					if (RenderScene.TheSceneManager.doAnimate(TheRenderer))
					{
						TheRenderer.beginScene(RenderScene.BackgroundColor);
						RenderScene.TheSceneManager.drawAll(TheRenderer);
						
						// scripting frame
						ScriptingInterface sc = ScriptingInterface.getScriptingInterfaceReadOnly();
						if (sc != null)
							sc.runDrawCallbacks(TheRenderer);
						
						TheRenderer.endScene();	
					}
				}
				/*else
				{
					if (LastBGColorSet != Config.Runtime_LoadingBackgroundColor)
					{
						LastBGColorSet = Config.Runtime_LoadingBackgroundColor;
						
						TheRenderer.beginScene(Config.Runtime_LoadingBackgroundColor);
						TheRenderer.endScene();
					}
				}*/
			}
				
			onAfterRendering();
		}
		catch(Exception e)
		{
			Debug.print("problem rendering:" + e);
			
			if (Config.isDebugCompilation)
			{
				e.printStackTrace();
			}
		}
    }      


	
	public boolean isMouseDown()
	{
		return MouseIsDown;
	}
	
	
	public int getMouseDownX()
	{
		return MouseDownX;
	}
	
	
	public int getMouseDownY()
	{
		return MouseDownY;
	}
	
	
	public boolean getIsMouseInContainer()
	{
		return MouseInContainer;
	}
	
	
	public int getMouseX()
	{
		return MouseX;
	}
	
	
	public int getMouseY()
	{
		return MouseY;
	}
	
	public void setMouseDownWhereMouseIsNow()
	{
		MouseDownX = getMouseX();
		MouseDownY = getMouseY();
	}		
	
				
	
	public void onMouseLeave() 
	{
		MouseInContainer = false;
	}
	
	public void onMouseOver() 
	{
		MouseInContainer = true;
	}
	
	
	public void onMouseWheel(int delta) 
	{
		if (RenderScene != null && RenderScene.TheSceneManager != null)
		{
			if (RenderScene.TheSceneManager.getActiveCamera() != null)
				RenderScene.TheSceneManager.getActiveCamera().onMouseWheel(delta);
			
			RenderScene.TheSceneManager.postMouseWheelToAnimators(delta);
		}
	}
	

	public void onMouseDown(int x, int y, int key, int pointerid) 
	{
		MouseInContainer = true;
		
		if (RenderScene != null && RenderScene.TheSceneManager != null)
		{
			// first to high priority animators, and only continue processing if none of them swallowed the event
			if (!RenderScene.TheSceneManager.postMouseDownToAnimators(x, y, key, pointerid, true)) 
			{
				// high priority animators (those are the mobile touch input nodes usually) take the mouse position 
				// and state from the events sent to them. So only 
				// store them here for the other animators if the right (=non high priority processed event) modified it.
				// that way, high priority and low priority animators work nicely togehter (=multitouch)
				
				if (MouseIsDown != true)
				{
					MouseIsDown = true;
					MouseDownX = x;
					MouseDownY = y;
				}
				
				MouseX = x;
				MouseY = y;
				
				if (RenderScene.TheSceneManager.getActiveCamera() != null)
					RenderScene.TheSceneManager.getActiveCamera().onMouseDown(x, y, key, pointerid);
					
				RenderScene.TheSceneManager.postMouseDownToAnimators(x, y, key, pointerid, false); // to low priority animators 
			}
		}
	}
	
	
	public void onMouseUp(int x, int y, int key, int pointerid, boolean allMouseUp) 
	{		
		MouseInContainer = true;
		
		if ( allMouseUp )
			MouseIsDown = false;
		
		if (RenderScene != null && RenderScene.TheSceneManager != null)
		{
			// first to high priority animators, and only continue processing if none of them swallowed the event
			if (!RenderScene.TheSceneManager.postMouseUpToAnimators(x, y, key, pointerid, true))
			{
				// high priority animators (those are the mobile touch input nodes usually) take the mouse position 
				// and state from the events sent to them. So only 
				// store them here for the other animators if the right (=non high priority processed event) modified it.
				// that way, high priority and low priority animators work nicely togehter (=multitouch)
				
				MouseIsDown = false;
				MouseX = x;
				MouseY = y;
				
				if (RenderScene.TheSceneManager.getActiveCamera() != null)
					RenderScene.TheSceneManager.getActiveCamera().onMouseUp(x, y, key, pointerid);
					
				RenderScene.TheSceneManager.postMouseUpToAnimators(x, y, key, pointerid, false); // to low priority animators 
			}
		}
	}
	
	
	public void onMouseMove(int x, int y, int pointerid)
	{
		if (RenderScene != null && RenderScene.TheSceneManager != null)
		{
			// first to high priority animators, and only continue processing if none of them swallowed the event
			if (!RenderScene.TheSceneManager.postMouseMoveToAnimators(x, y, pointerid, true))
			{
				// high priority animators (those are the mobile touch input nodes usually) take the mouse position 
				// and state from the events sent to them. So only 
				// store them here for the other animators if the right (=non high priority processed event) modified it.
				// that way, high priority and low priority animators work nicely togehter (=multitouch)
				
				MouseX = x;
				MouseY = y;
				
				if (RenderScene.TheSceneManager.getActiveCamera() != null)
					RenderScene.TheSceneManager.getActiveCamera().onMouseMove(x, y, pointerid);
				
				RenderScene.TheSceneManager.postMouseMoveToAnimators(x, y, pointerid, false); // to low priority animators 
			}
		}			
	}
	
	
	public void onKeyDown(char key)
	{
		if (RenderScene != null && RenderScene.TheSceneManager != null)
		{
			if (RenderScene.TheSceneManager.getActiveCamera() != null)
				RenderScene.TheSceneManager.getActiveCamera().onKeyDown(key);
				
			RenderScene.TheSceneManager.postKeyDownToAnimators(key);
		}
		
	}
	
	public void onKeyUp(char key)
	{
		if (RenderScene != null && RenderScene.TheSceneManager != null)
		{
			if (RenderScene.TheSceneManager.getActiveCamera() != null)
				RenderScene.TheSceneManager.getActiveCamera().onKeyUp(key);
				
			RenderScene.TheSceneManager.postKeyUpToAnimators(key);
		}
	}
	
	int debuglastSizePrinted = 0;
	
	public boolean isPointerIdStillValid(int pointerid)
	{
    	if (PointerIdSet != null)
    	{
    		/*int currentSize = PointerIdSet.size();
    		if (currentSize != debuglastSizePrinted)
    		{
    			debuglastSizePrinted = currentSize;
    			Debug.print("CCB pointer cache size: " + currentSize);
    		}*/
    		
    		return PointerIdSet.contains(pointerid);
    	}
    	
		return true; 
	}
	
			
	public Vect2dF projectVertex(Vect3dF pos,CameraSceneNode camera)
	{			
		return null;
	}        
	
	
	public int getFrameRectWidth()
	{
		if (this.TheRenderer != null)
			return this.TheRenderer.Width;
		
		return 0;
	}
	
	public int getFrameRectHeight()
	{
		if (this.TheRenderer != null)
			return this.TheRenderer.Height;
		
		return 0;
	}
	
	public boolean isInPointerLockMode()
	{
		return false; 
	}
}

