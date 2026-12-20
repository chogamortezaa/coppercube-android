package com.ambiera.coppercubeplayer;

public class AnimatorCameraPano extends AnimatorCameraFPS
{
	public AnimatorCameraPano(CameraSceneNode cam,ICursorControl control,FlaceTexture texture)
	{		
		super(cam, control);
		
		mayMove = false;
		mayZoom = true;
		moveByMouseDown = false;
		moveByMouseMove = false;
		moveByPanoDrag = true;
		
		//InterfaceTexture = texture;
	}		
	
	
	
	 public boolean animateNode(SceneNode n,int timeMs)
	{
		//if (UserInterface != null && CursorControl != null)
		//{
		//	UserInterface.x = (CursorControl.getFrameRectWidth() - UserInterface.width) / 2;
		//	UserInterface.y = CursorControl.getFrameRectHeight() - UserInterface.height - 10;
		//}
		
		return super.animateNode(n, timeMs);
	}
	
	
	 protected void createInterface()
	{
		/*if (InterfaceCreated || CursorControl == null )
			return;
			
		//if (InterfaceTexture == null)
		//{
		//	Debug.pr((int)"Warning: No interface texture set!");
		//	return;
		//}
			
		// create button bitmaps 
		
		Bitmap bmp = InterfaceTexture.(Bitmap)ImageData;
		if (bmp == null)
		{
			Debug.pr((int)"Warning: interface is not a bitmap.");
			return;
		}			
						
		// create buttons
			
		Sprite spr = new Sprite();
		
		int margin = 4;
		int dist = (bmp.width / 6) + margin;			
		
		ButtonLeft = new AmbSimpleButton(spr, ColorTool.getBitmapFromUIBitmapData(0, bmp), null);
		
		ButtonRight = new AmbSimpleButton(spr, ColorTool.getBitmapFromUIBitmapData(1, bmp), null);
		ButtonRight.x = dist;
		
		ButtonUp = new AmbSimpleButton(spr, ColorTool.getBitmapFromUIBitmapData(2, bmp), null);
		ButtonUp.x = dist * 2;
		
		ButtonDown = new AmbSimpleButton(spr, ColorTool.getBitmapFromUIBitmapData(3, bmp), null);
		ButtonDown.x = dist * 3;
		
		ButtonZoomIn = new AmbSimpleButton(spr, ColorTool.getBitmapFromUIBitmapData(4, bmp), null);
		ButtonZoomIn.x = dist * 4;
		
		ButtonZoomOut = new AmbSimpleButton(spr, ColorTool.getBitmapFromUIBitmapData(5, bmp), null);
		ButtonZoomOut.x = dist * 5;
		
		UserInterface = spr;
					
		spr.x = (CursorControl.getFrameRectWidth() - UserInterface.width) / 2;
		spr.y = CursorControl.getFrameRectHeight() - UserInterface.height - 10;
		
		//Debug.pr((int)"StageWidth: " + TheStage.width);
		
		CursorControl.addSpriteChild(spr);			
		
		// add debug text field
		
		if (Config.ShowCameraDebugTexts)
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
		}
		
		InterfaceCreated = true;*/
	}
	
	
	// for adding force to look to left or right
	protected float getAdditionalZoomDiff()
	{
		float diff = 0;
		
		/*if (ButtonZoomIn != null && ButtonZoomIn.IsButtonDown())
			diff += zoomSpeed / 20;
			
		if (ButtonZoomOut != null && ButtonZoomOut.IsButtonDown())
			diff -= zoomSpeed / 20;*/
			
		return diff;
	}
	
	
	// for adding force to look to left or right
	 protected int getAdditionalXLookDiff()
	{
		int diff = 0;
		
		/*if (ButtonLeft && ButtonLeft.IsButtonDown())
			diff -= 30;
			
		if (ButtonRight && ButtonRight.IsButtonDown())
			diff += 30;*/
			
		return diff;
	}
	
	
	// for adding force to look up or down
	 protected int getAdditionalYLookDiff()
	{
		int diff = 0;
		
		/*if (ButtonUp && ButtonUp.IsButtonDown())
			diff -= 30;
			
		if (ButtonDown && ButtonDown.IsButtonDown())
			diff += 30;*/
			
		return diff;
	}
	
}

