package com.ambiera.coppercubeplayer;
			
public class ActionStopSpecificSound extends Action
{
	public SoundRef TheSound;
	public SoundManager TheSoundManager;
	
	public ActionStopSpecificSound(SoundManager sm)
	{			
		TheSoundManager = sm;
	}		
	
	public Action createClone(int oldNodeId, int newNodeId)
	{
		ActionStopSpecificSound a = new ActionStopSpecificSound(TheSoundManager);
		a.TheSound = TheSound;
		
		return a;
	}
	
	public void execute(SceneNode currentNode, SceneManager sceneManager)
	{
		if (sceneManager == null || TheSound == null)
			return;
		
		try
		{
			TheSoundManager.stopSound(TheSound);	
		}				
		catch(Exception e)
		{
			Debug.print("could not stop sound" + e);
		}
	}
}

