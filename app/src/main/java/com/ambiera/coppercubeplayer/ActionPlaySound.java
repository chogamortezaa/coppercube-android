package com.ambiera.coppercubeplayer;
			
public class ActionPlaySound extends Action
{
	public int SceneNodeToPlayAt;
	public boolean PlayAtCurrentSceneNode;
	public Vect3dF Position3D;

	public float MinDistance;
	public float MaxDistance;
	public boolean PlayLooped;

	public float Volume;
	public boolean PlayAs2D;

	public SoundRef TheSound;
	public SoundManager TheSoundManager;
	
	public ActionPlaySound(SoundManager sm)
	{			
		TheSoundManager = sm;
	}		
	
	public Action createClone(int oldNodeId, int newNodeId)
	{
		ActionPlaySound a = new ActionPlaySound(TheSoundManager);
		a.SceneNodeToPlayAt = SceneNodeToPlayAt;
		a.PlayAtCurrentSceneNode = PlayAtCurrentSceneNode;
		a.Position3D = (Position3D != null) ? Position3D.clone() : null;
		a.MinDistance = MinDistance;
		a.MaxDistance = MaxDistance;
		a.PlayLooped = PlayLooped;
		a.Volume = Volume;
		a.PlayAs2D = PlayAs2D;
		a.TheSound = TheSound;
		
		if (a.SceneNodeToPlayAt == oldNodeId)
			a.SceneNodeToPlayAt = newNodeId;
		return a;
	}
	
	public void execute(SceneNode currentNode, SceneManager sceneManager)
	{
		if (sceneManager == null || TheSound == null)
			return;
					
		if (PlayAs2D || true) // currently no 3d playing supported
		{
			try
			{
				TheSoundManager.play2D(TheSound, PlayLooped, Volume);	
			}				
			catch(Exception e)
			{
				Debug.print("could not play sound" + e);
			}	
		}
	}
}

