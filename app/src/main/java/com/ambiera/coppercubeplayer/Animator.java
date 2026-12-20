package com.ambiera.coppercubeplayer;

public class Animator 
{
	public Animator()
	{		
	}		
	
	// returns true if scene node was modified
	public boolean animateNode(SceneNode n,int timeMs)
	{
		return false;
	}		
	
	public boolean onMouseDown(int x, int y, int key, int pointerid) 
	{
		return false;
	}
	
	public void onMouseWheel(int delta) 
	{
	}
	
	public boolean onMouseUp(int x, int y, int key, int pointerid) 
	{
		return false;
	}
	
	public boolean onMouseMove(int x, int y, int pointerid)
	{
		return false;
	}
	
	public void onKeyDown(char key)
	{
	}
	
	public void onKeyUp(char key)
	{
	}
	
	public void reset()
	{
	}
	
	public Action findAction(Class<?> c)
	{
		return null;
	}
	
	public Animator createClone(SceneNode node, SceneManager newManager, int oldNodeId, int newNodeId)
	{
		return null;
	}
}

