package com.ambiera.coppercubeplayer;
	
public interface ICursorControl
{ 
	boolean isMouseDown(); 
	int getMouseDownX(); 
	int getMouseDownY(); 
	int getMouseX(); 
	int getMouseY(); 
	boolean getIsMouseInContainer(); 
	void setMouseDownWhereMouseIsNow(); 
	int getFrameRectWidth(); 
	int getFrameRectHeight();
	void quit();
	
	boolean isInPointerLockMode();
	
	boolean isPointerIdStillValid(int pointerid);
}
