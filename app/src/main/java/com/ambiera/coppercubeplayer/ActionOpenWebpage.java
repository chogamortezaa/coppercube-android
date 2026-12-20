package com.ambiera.coppercubeplayer;


public class ActionOpenWebpage extends Action
{
	public String Webpage;
	public String Target;
		
	public ActionOpenWebpage()
	{			
	}		
	
	public Action createClone(int oldNodeId, int newNodeId)
	{
		ActionOpenWebpage a = new ActionOpenWebpage();
		a.Webpage = Webpage;
		a.Target = Target;
		return a;
	}
	
	public void execute(SceneNode currentNode,SceneManager sceneManager)
	{
		Debug.print(Webpage);
		
		if (Webpage != null && !Webpage.equals(""))
		{
			DisplayEngine.static_openWebsite(Webpage, Target);
		}
	}
}

