package com.ambiera.coppercubeplayer;
	
public class AnimatorOnClick extends Animator
{
	private int TimeLastClicked;
	private int PositionClickedX;
	private int PositionClickedY;
	private boolean Registered;
	protected SceneNode LastUsedSceneNode;
	protected SceneManager SMGr;
	
	public boolean BoundingBoxTestOnly;
	public boolean CollidesWithWorld;
	public ActionHandler TheActionHandler;
	public TriangleSelector World;
	
	private boolean LastTimeDoneSomething = false;
	private SceneNode TheObject = null;
	private ICursorControl TheCursorControl = null;
	
	public AnimatorOnClick(SceneManager mgr, ICursorControl cursorControl)
	{			
		SMGr = mgr;
		TheCursorControl = cursorControl;
		SMGr.registerSceneNodeAnimatorForEvents(this, false);
	}	
	
	public AnimatorOnClick(SceneManager mgr, boolean register, ICursorControl cursorControl)
	{			
		SMGr = mgr;
		TheCursorControl = cursorControl;
		if (register)
			SMGr.registerSceneNodeAnimatorForEvents(this, false);
	}	
	
	public Animator createClone(SceneNode node, SceneManager newManager, int oldNodeId, int newNodeId)
	{
		AnimatorOnClick a = new AnimatorOnClick(SMGr, true, TheCursorControl);
		a.BoundingBoxTestOnly = BoundingBoxTestOnly;
		a.CollidesWithWorld = CollidesWithWorld;
		a.TheActionHandler = (TheActionHandler != null) ? TheActionHandler.createClone(oldNodeId, newNodeId) : null;
		a.World = World;
		return a;
	}
		
		
	 public boolean animateNode(SceneNode n,int timeMs)
	{
		this.TheObject = n;
		boolean done = LastTimeDoneSomething;
		this.LastTimeDoneSomething = false;
		return done;
	}		
	
	
	public boolean onMouseDown(int x, int y, int key, int pointerid) 
	{	
		return super.onMouseDown(x, y, key, pointerid);
	}
	
			
	public boolean onMouseUp(int x, int y, int key, int pointerid) 
	{			
		SceneNode n = TheObject;
	
		if (n == null)
			return false;
			
		if (!(n.TheSceneManager == this.SMGr))
			return false;	
	
		if (TheCursorControl.isInPointerLockMode())
		{
			Renderer renderer = this.SMGr.getLastUsedRenderer();
			if (renderer == null)
				return false;
			x = renderer.getViewWidth() / 2; 
			y = renderer.getViewHeight() / 2; 
		}
		
		if (this.TheObject.Parent == null)
		{
			// object seems to be deleted 
			TheObject = null;
			return false;
		}
			
		if (n.isActuallyVisible() &&
			isOverNode(n, x, y))
		{
			LastTimeDoneSomething = true;
			invokeAction(n);						
			
			SMGr.forceRedrawNextFrame(); // the animate might not be recalled after this element has been made invisible in this invokeAction()
		}
		
		return false;
	}
	
	
	private void invokeAction(SceneNode node)
	{
		if (TheActionHandler != null)
			TheActionHandler.execute(node);
	}
	
	protected boolean isOverNode(SceneNode node, int positionX, int positionY)
	{
		if (node == null)
			return false;
						
		
		if (node instanceof Flace2DOverlaySceneNode)
		{
			Flace2DOverlaySceneNode node2d = (Flace2DOverlaySceneNode)node;
			
			Rectangle r = node2d.getScreenCoordinatesRect(null);
			if (r.x <= positionX && r.y <= positionY &&
			    r.x + r.width >= positionX &&
				r.y + r.height >= positionY)
			{
				return true;
			}
		}
						
		Vect3dF posRayEnd = SceneCollisionManager.get3DPositionFrom2DPosition(SMGr.getLastUsedRenderer(), positionX, positionY);
		if (posRayEnd == null)
			return false;
			
		CameraSceneNode cam = SMGr.getActiveCamera();
		if (cam == null)
			return false;
			
		Vect3dF campos = cam.getAbsolutePosition();
		Line3D ray = new Line3D();
		ray.start = campos;
		ray.end = posRayEnd;
		
		return static_getCollisionDistanceWithNode(SMGr, node, ray, BoundingBoxTestOnly, CollidesWithWorld, World, null);
	}
	
	public static float static_getDistanceToNearestCollisionPointWithWorld(SceneManager smgr,Vect3dF begin,Vect3dF end,TriangleSelector world,boolean ignoreInvisibleItems)
	{
		float maxdist = 999999999999.0f;

		if (world == null || smgr == null)
			return maxdist;

		Vect3dF collisionPoint;
		Triangle3d tri;

		collisionPoint = SceneCollisionManager.getCollisionPointOfWorldWithLine(world, begin, end, true, ignoreInvisibleItems);
		if (collisionPoint != null)
		{
			return begin.getDistanceTo(collisionPoint);
		}

		return maxdist;
	}
	
	private float getDistanceToNearestCollisionPointWithWorld(Vect3dF begin,Vect3dF end)
	{
		return static_getDistanceToNearestCollisionPointWithWorld(SMGr, begin, end, World, true);
	}
	
	
	// returns true if collides (and no wall between), false if not
	public static boolean static_getCollisionDistanceWithNode(SceneManager smgr,SceneNode node,Line3D ray,boolean bBoundingBoxTestOnly,boolean collidesWithWorld,TriangleSelector world,FloatRef outDistance)
	{
		Box3dF box = node.getBoundingBox();
		float distance; // temporary variable
		
		Matrix4 mat = new Matrix4(false);
		if (node.AbsoluteTransformation.getInverse(mat))
		{			
			if (box.intersectsWithLine(mat.getTransformedVect(ray.start), mat.getTransformedVect(ray.end)))
			{
				// the click was inside the bounding box 
				//Debug.pr((int)"Click was in BB!");
				
				FlaceMeshSceneNode meshSceneNode = node instanceof FlaceMeshSceneNode ? (FlaceMeshSceneNode)node : null;
				boolean bDoBoundingBoxTestOnly = (meshSceneNode == null) || bBoundingBoxTestOnly;
				
				if (!bDoBoundingBoxTestOnly)
				{
					TriangleSelector selector = meshSceneNode.Selector;
					
					if (selector == null)
					{
						// create and cache triangle selector
						if (meshSceneNode.OwnedMesh != null && meshSceneNode.OwnedMesh.GetPolyCount() > 100)
							selector = new OctTreeTriangleSelector(meshSceneNode.OwnedMesh, meshSceneNode, 64, 0, 0);
						else
							selector = new MeshTriangleSelector(meshSceneNode.OwnedMesh, meshSceneNode, 0, 0);
						meshSceneNode.Selector = selector;
					}
					
					if (selector != null)
					{
						Vect3dF collisionPoint = SceneCollisionManager.getCollisionPointOfWorldWithLine(selector, ray.start, ray.end, true, true);
							
						if (collisionPoint != null)
						{
							// collision found!

							if (collidesWithWorld)
							{
								// test if there is a wall of the world between us and the collision point
								distance = static_getDistanceToNearestCollisionPointWithWorld(smgr, ray.start, collisionPoint, world, true);
								if (distance + Core.TOLERANCE < collisionPoint.getDistanceTo(ray.start))
								{
									return false;  // a wall was between us 
								}
								else
								{
									if (outDistance != null)
										outDistance.N = collisionPoint.getDistanceTo(ray.start);
										
									return true; // no wall between us, collision ok
								}
							}
							else
							{
								// no world collision wanted, we are done here
								if (outDistance != null)
									outDistance.N = ray.start.getDistanceTo(node.getTransformedBoundingBox().getCenter());
									
								return true;
							}
						}	
						//else
						//	Debug.pr((int)"no colluided with geometry!");
					}	
					else
					{
						// no selector possible, but it collided with the bounding box.
						// so check below for collision with world before this one.
						bDoBoundingBoxTestOnly = true;
					}
					
				}

					
				if (bDoBoundingBoxTestOnly)
				{				
					if (!collidesWithWorld)
					{
						// no world collision wanted, we are done here
						if (outDistance != null)
							outDistance.N = ray.start.getDistanceTo(node.getTransformedBoundingBox().getCenter());

						return true;
					}
					else
					{							
						// test if there is a wall of the world between us and the collision point on the
						// bounding box

						Vect3dF rayworldteststart = ray.start;
						box = node.getTransformedBoundingBox();
						Vect3dF extend = box.getExtent();
						extend.multiplyThisWithScal(0.5f);
						
						float maxradius = Core.max3(extend.X, extend.Y, extend.Z);
						maxradius = (float)Math.sqrt((maxradius * maxradius) + (maxradius * maxradius));

						Vect3dF rayworldtestend = node.getTransformedBoundingBox().getCenter();

						distance = static_getDistanceToNearestCollisionPointWithWorld(smgr, rayworldteststart, rayworldtestend, world, true);
						float raytestlen = rayworldtestend.getDistanceTo(rayworldteststart) - maxradius;
						
						if (distance < raytestlen )
							return false; // a wall was between us 
						else
						{
							if (outDistance != null)
								outDistance.N = raytestlen;
							
							return true; // no wall between us, collision ok
						}
					}
				}
			}
		}
		
		return false;		
	}
	
	
	 public Action findAction(Class<?> c)
	{
		if (TheActionHandler != null)
			return TheActionHandler.findAction(c);
			
		return null;
	}

}

