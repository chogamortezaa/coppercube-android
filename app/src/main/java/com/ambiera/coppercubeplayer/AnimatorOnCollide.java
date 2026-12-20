package com.ambiera.coppercubeplayer;

public class AnimatorOnCollide extends Animator
{
	private int TimeLastClicked;
	private SceneManager sceneManager;
	
	private static final int EPT_THE_ACTIVE_CAMERA = 0;
	private static final int EPT_SOME_SCENE_NODE = 1;
	private static final int EPT_SCENE_NODE_LIKE = 2;
	private static final int EPET_ENTER = 0;
	private static final int EPET_LEAVE = 1;
	
	public int EnterType;
	public int AreaType;
	public int ProximityType;
	public float Range;
	public int SceneNodeToTest;
	public ActionHandler TheActionHandler;
	public Vect3dF RangeBox;
	
	private boolean IsInsideRadius;		
			
	public AnimatorOnCollide(SceneManager mgr)
	{			
		sceneManager = mgr;
		IsInsideRadius = false;
	}		
	
	public Animator createClone(SceneNode node, SceneManager newManager, int oldNodeId, int newNodeId)
	{
		AnimatorOnCollide a = new AnimatorOnCollide(sceneManager);
		a.EnterType = EnterType;
		a.ProximityType = ProximityType;
		a.Range = Range;
		a.SceneNodeToTest = SceneNodeToTest;
		a.TheActionHandler = (TheActionHandler != null) ? TheActionHandler.createClone(oldNodeId, newNodeId) : null;
		return a;
	}
		
		
	 public boolean animateNode(SceneNode n,int timeMs)
	{
		if (n == null || sceneManager == null)
			return false;
	
		boolean actionInvoked = false;
		
		SceneNode nodeToHandle = null;
		if (ProximityType == EPT_THE_ACTIVE_CAMERA)
			nodeToHandle = sceneManager.getActiveCamera();
		else
		if (SceneNodeToTest != -1)
			nodeToHandle = sceneManager.getSceneNodeFromId(SceneNodeToTest);

		if (nodeToHandle != null)
		{
			if (n == nodeToHandle)
				return false; // same node
				
			Vect3dF posNode1 = nodeToHandle.getAbsolutePosition();
			Vect3dF posNode2 = n.getAbsolutePosition();
			
			boolean isInside = false; 
			
			switch(this.AreaType)
			{
			case 0: // sphere
				isInside = posNode1.getDistanceTo(posNode2) < Range; 
				break;
			case 1: // box
				{
					Matrix4 mat = new Matrix4(false);
					if (n.AbsoluteTransformation.getInverse(mat))
					{
						Vect3dF test = posNode1.clone();
						mat.transformVect(test);
						Box3dF box = new Box3dF();
						box.MinEdge = RangeBox.multiplyWithScal(-0.5f);
						box.MaxEdge = RangeBox.multiplyWithScal(0.5f);
						isInside = box.isPointInside(test);
					}
				}
			}
        
			switch(EnterType)
			{
			case EPET_ENTER:
				if (isInside && !IsInsideRadius)
				{
					invokeAction(nodeToHandle);
					actionInvoked = true;
				}
				break;
			case EPET_LEAVE:
				if (!isInside && IsInsideRadius)
				{
					invokeAction(nodeToHandle);
					actionInvoked = true;
				}
				break;
			}

			IsInsideRadius = isInside;
		}
		
		return actionInvoked;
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
	
}

