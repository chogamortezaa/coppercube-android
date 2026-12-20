package com.ambiera.coppercubeplayer;

import java.util.ArrayList;

  public class ActionHandler
	{
		private ArrayList<Action> Actions;
		private SceneManager SMGr;
		public static IEngineActionHandler LastActionHandler = null; // to be set after loading
	
	public ActionHandler(SceneManager mgr)
	{			
		Actions = new ArrayList<Action>();
		SMGr = mgr;
	}		
	
	public void execute(SceneNode node)
	{
		for (int i=0; i<Actions.size(); ++i)
		{
			Action s = Actions.get(i);
			s.execute(node, SMGr);
		}
	}
	
	public void addAction(Action a)
	{
		if (a == null)
			return;
			
		Actions.add(a);
	}
	
	public Action findAction(Class<?> c)
	{
		for (int i = 0; i<Actions.size(); ++i)
		{
			if (Actions.get(i).getClass() == c)
				return Actions.get(i);
		}
		
		return null;
	}
	
	public ActionHandler createClone(int oldNodeId, int newNodeId)
	{
		ActionHandler a = new ActionHandler(SMGr);
		
		for (int i = 0; i<Actions.size(); ++i)
		{
			Action s = Actions.get(i);
			a.addAction(s.createClone(oldNodeId, newNodeId));				
		}
		
		return a;
	}
}

