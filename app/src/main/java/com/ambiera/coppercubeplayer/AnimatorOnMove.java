package com.ambiera.coppercubeplayer;

public class AnimatorOnMove extends AnimatorOnClick
{
	public ActionHandler ActionHandlerOnEnter;
	public ActionHandler ActionHandlerOnLeave;
	
	private int TimeLastChecked = 0;
	private boolean bLastTimeWasInside = false;
	protected ICursorControl CursorControl;
	
	public AnimatorOnMove(SceneManager mgr,ICursorControl c)
	{			
		super(mgr, false, c);				
		
		CursorControl = c;
	}		
		
	public Animator createClone(SceneNode node, SceneManager newManager, int oldNodeId, int newNodeId)
	{
		AnimatorOnMove a = new AnimatorOnMove(SMGr, CursorControl);
		a.BoundingBoxTestOnly = BoundingBoxTestOnly;
		a.CollidesWithWorld = CollidesWithWorld;
		a.TheActionHandler = (TheActionHandler != null) ? TheActionHandler.createClone(oldNodeId, newNodeId) : null;
		a.World = World;
		a.ActionHandlerOnEnter = (ActionHandlerOnEnter != null) ? ActionHandlerOnEnter.createClone(oldNodeId, newNodeId) : null;
		a.ActionHandlerOnLeave = (ActionHandlerOnLeave != null) ? ActionHandlerOnLeave.createClone(oldNodeId, newNodeId) : null;
		return a;
	}
		
	public boolean animateNode(SceneNode node,int timeMs)
	{
		boolean firstCheck = (TimeLastChecked == 0);
		int now = FlaceTimer.getCurrentTimeMs();

		if (firstCheck || now - TimeLastChecked > 100)
		{
			TimeLastChecked = now;

			//  now test for collision

			boolean bIsInside = (CursorControl != null) && isOverNode(node, CursorControl.getMouseX(), CursorControl.getMouseY());

			if (firstCheck)
				bLastTimeWasInside = bIsInside;
			else
			{
				// invoke action

				if (bIsInside != bLastTimeWasInside)
				{
					bLastTimeWasInside = bIsInside;

					if (bIsInside && ActionHandlerOnEnter != null)
						ActionHandlerOnEnter.execute(node);
					else
					if (!bIsInside && ActionHandlerOnLeave != null)
						ActionHandlerOnLeave.execute(node);
						
					//Debug.pr((int)"change, inside:" + bIsInside + " x:" +  CursorControl.getMouseX() + " y:" + CursorControl.getMouseY() );
						
					return true;
				}
			}
		}
		
		return false;
	}


	public Action findAction(Class<?> c)
	{
		Action ac = null;
		
		if (ActionHandlerOnEnter != null)
		{
			ac = ActionHandlerOnEnter.findAction(c);
			if (ac != null)
				return ac;
		}
		
		if (ActionHandlerOnLeave != null)
		{
			ac = ActionHandlerOnLeave.findAction(c);
			if (ac != null)
				return ac;
		}
			
		return null;
	}
	
}

