package com.ambiera.coppercubeplayer;
		
public class ActionStopSound extends Action
{
	private static int EIT_STOP_ALL_SOUNDS = 0;
	private static int EIT_STOP_ONE_SOUND = 1;
	
	public int SoundChangeType;
	public String SoundFileName;
	private SoundManager SM;
	
	public ActionStopSound(SoundManager sm)
	{			
		SM = sm;
	}	
	
	public Action createClone(int oldNodeId, int newNodeId)
	{
		ActionStopSound a = new ActionStopSound(SM);
		a.SoundChangeType = SoundChangeType;
		a.SoundFileName = SoundFileName;
		return a;
	}
	
	public void execute(SceneNode currentNode, SceneManager sceneManager)
	{
		if (sceneManager == null || SM == null)
			return;
					
		try
		{
			SM.stopAllSounds();
		}
		catch(Exception e)
		{
		}
	}
}

