package com.ambiera.coppercubeplayer;
	
public class AnimatorTimer extends Animator
{
	private int TimeLastTimed;
	protected SceneManager SMGr;
	
	public ActionHandler TheActionHandler;		
	public int TickEverySeconds;		
	
	public AnimatorTimer(SceneManager mgr)
	{			
		SMGr = mgr;
		TimeLastTimed = FlaceTimer.getCurrentTimeMs();
	}		
		
	public Animator createClone(SceneNode node, SceneManager newManager, int oldNodeId, int newNodeId)
	{
		AnimatorTimer a = new AnimatorTimer(SMGr);
		a.TheActionHandler = (TheActionHandler != null) ? TheActionHandler.createClone(oldNodeId, newNodeId) : null;
		a.TimeLastTimed = TimeLastTimed;
		a.TickEverySeconds = TickEverySeconds;
		return a;
	}
		
	 public boolean animateNode(SceneNode n,int timeMs)
	{
		if (n == null)
			return false;
	
		if (TickEverySeconds > 0)
		{
			int now = FlaceTimer.getCurrentTimeMs();	
			if (now - TimeLastTimed > TickEverySeconds)
			{				
				invokeAction(n);						
				
				TimeLastTimed = now;
				return true;
			}
		}
		
		return false;
	}		

	
	private void invokeAction(SceneNode node)
	{
		if (TheActionHandler != null)
			TheActionHandler.execute(node);
	}
	
}

