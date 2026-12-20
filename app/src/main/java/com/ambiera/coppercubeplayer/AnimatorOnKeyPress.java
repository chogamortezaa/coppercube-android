package com.ambiera.coppercubeplayer;

public class AnimatorOnKeyPress extends Animator
{
	public int KeyPressType; // EKPT_PRESSED_DOWN = 0,	EKPT_LEFT_UP = 1
	public boolean IfCameraOnlyDoIfActive;
	public int KeyCode;
	private boolean Registered;
	protected SceneManager SMGr;
	private SceneNode TheObject;
	private boolean LastTimeDoneSomething = false;

	public ActionHandler TheActionHandler;
	
	
	public AnimatorOnKeyPress(SceneManager mgr)
	{			
		SMGr = mgr;
		SMGr.registerSceneNodeAnimatorForEvents(this, false);
	}	
	
	public AnimatorOnKeyPress(SceneManager mgr, boolean register)
	{			
		SMGr = mgr;
		if (register)
			SMGr.registerSceneNodeAnimatorForEvents(this, false);
	}		
		
	public Animator createClone(SceneNode node, SceneManager newManager, int oldNodeId, int newNodeId)
	{
		AnimatorOnKeyPress a = new AnimatorOnKeyPress(SMGr, true);
		a.KeyPressType = KeyPressType;
		a.IfCameraOnlyDoIfActive = IfCameraOnlyDoIfActive;
		a.KeyCode = KeyCode;
		a.TheActionHandler = (TheActionHandler != null) ? TheActionHandler.createClone(oldNodeId, newNodeId) : null;
		return a;
	}
		
	 public boolean animateNode(SceneNode n,int timeMs)
	{
		if (n == null)
			return false;
	
		this.TheObject = n;
		boolean done = this.LastTimeDoneSomething;
		this.LastTimeDoneSomething = false;
		return done;
	}		
	
	public void onKeyDown(char key)
	{
		if (KeyPressType == 0 && key == KeyCode)
		{
			directlyRunKeypressEvent();
		}
	}
	
	public void onKeyUp(char key)
	{
		if (KeyPressType == 1 && key == KeyCode)
		{
			directlyRunKeypressEvent();
		}
	}
	
	public boolean onMouseDown(int x, int y, int button, int pointerid) 
	{	
		if (KeyPressType == 0 && KeyCode == 0x01)
			directlyRunKeypressEvent();
		
		return false;
	}
	
			
	public boolean onMouseUp(int x, int y, int button, int pointerid) 
	{			
		if (KeyPressType == 1 && KeyCode == 0x01)
			directlyRunKeypressEvent();
		
		return false;
	}
			
	private void invokeAction(SceneNode node)
	{
		if (TheActionHandler != null)
			TheActionHandler.execute(node);
	}
	
	public Action findAction(Class<?> c)
	{
		if (TheActionHandler != null)
			return TheActionHandler.findAction(c);
			
		return null;
	}	
	
	private void directlyRunKeypressEvent()
	{
		if (TheObject != null &&
			TheObject.TheSceneManager == SMGr &&
			TheObject.isActuallyVisible()	)
		{
			if (TheObject.Parent == null && // deleted
				!(TheObject.TheSceneManager != null && TheObject.TheSceneManager.getRootSceneNode() == TheObject)) // root scene node
			{
				// object seems to be deleted 
				TheObject = null;
				return;
			}
			
			LastTimeDoneSomething = true;			
				
			invokeAction(TheObject);		

			SMGr.forceRedrawNextFrame(); // the animate might not be recalled after this element has been made invisible in this invokeAction()					
			return;
		}
		
		return;
	}
	
}

