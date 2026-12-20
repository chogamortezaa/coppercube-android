package com.ambiera.coppercubeplayer;
	public class AnimatorOnFirstFrame extends Animator
	{
		protected SceneManager SMGr;		
		public ActionHandler TheActionHandler;
		public boolean RunAlready;
		public boolean AlsoOnReload;		
		
		public AnimatorOnFirstFrame(SceneManager mgr)
		{			
			SMGr = mgr;
			RunAlready = false;
		}		
			
		 public boolean animateNode(SceneNode n,int timeMs)
		{
			if (RunAlready)
				return false;
			
			RunAlready = true;
			
			if (TheActionHandler != null)
			{
				TheActionHandler.execute(n);
				return true;
			}
			
			return false;
		}	
	
    }
    
