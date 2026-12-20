package com.ambiera.coppercubeplayer;

public class ActionQuit extends Action 
{
	ICursorControl C;
	
	public ActionQuit(ICursorControl c)
	{			
		C = c;
	}	
	
	public Action createClone(int oldNodeId, int newNodeId)
	{
		ActionQuit a = new ActionQuit(C);
		return a;
	}
	
	public void execute(SceneNode currentNode, SceneManager sceneManager)
	{
		if (sceneManager == null || C == null)
			return;
					
		C.quit();
	}
}
