package com.ambiera.coppercubeplayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
	
	
public class SceneManager 
{
	public static final int REGISTER_MODE_DEFAULT = 0;
	public static final int REGISTER_MODE_SKYBOX = 1;
	public static final int REGISTER_MODE_CAMERA = 2;
	public static final int REGISTER_MODE_LIGHTS = 3;
	public static final int REGISTER_MODE_2DOVERLAY = 4;
	public static final int REGISTER_MODE_TRANSPARENT = 5;
	public static final int REGISTER_MODE_RTT = 6;
	
	public static final int REDRAW_WHEN_CAM_MOVED = 0;
	public static final int REDRAW_WHEN_SCENE_CHANGED = 1;
	public static final int REDRAW_EVERY_FRAME = 2;
	
	public static final int RENDER_MODE_DEFAULT = 0;
	public static final int RENDER_MODE_SKYBOX = 1;
	public static final int RENDER_MODE_LIGHTS = 2;
	public static final int RENDER_MODE_CAMERA = 3;
	public static final int RENDER_MODE_2DOVERLAY = 4;
	public static final int RENDER_MODE_TRANSPARENT = 5;
	public static final int RENDER_MODE_RTT = 6;
	
	private SceneNode RootNode;		
	private ArrayList<SceneNode> SceneNodesToRender;
	private ArrayList<SceneNode> SceneNodesToRenderTransparent;
	private ArrayList<SceneNode> LightsToRender;
	private ArrayList<SceneNode> Overlay2DToRender;
	private ArrayList<SceneNode> RenderToTextureNodes;
	private CameraSceneNode ActiveCamera;
	private ArrayList<SceneNode> SkyBoxSceneNodes;
	private ArrayList<Animator> RegisteredSceneNodeAnimatorsForEventsList;
	private ArrayList<Animator> RegisteredHighPrioritySceneNodeAnimatorsForEventsList;
	private ArrayList<DeletionEntry> DeletionList;
	
	private int RedrawMode;
	private Matrix4 LastViewProj;
	private int LastHighPrecisionFrameDrawCount;
	private boolean ForceRedrawThisFrame;
	private int StartTime; // animation start time
	private int CurrentRenderMode;
	private ViewFrustrum CurrentCameraFrustrum;
			
	private Renderer LastUsedRenderer;
	private ColorF AmbientLight;
	
	public Vect3dF LastBulletImpactPosition = new Vect3dF(); // hack for IRR_SCENE_MANAGER_LAST_BULLET_IMPACT_POSITION parameter
	
	public MetaTriangleSelector CollisionWorld;
	public float Gravity = 1.0f;
	
	public boolean FogEnabled = false;
	public float FogDensity = 0.01f;
	public int FogColor = 0;
	
	public float WindSpeed = 1.0f;
	public float WindStrength = 1.0f;
	
    protected class DeletionEntry
	{
		public SceneNode node;
		public int timeAfterToDelete;
	};
			
	public SceneManager(SceneNode rootNode)
	{
		AmbientLight = new ColorF();
		AmbientLight.a = 1.0f;
		AmbientLight.r = 0.0f;
		AmbientLight.g = 0.0f;
		AmbientLight.b = 0.0f;
		
		RedrawMode = REDRAW_WHEN_SCENE_CHANGED;
		RootNode = rootNode;

		LastViewProj = new Matrix4();
		LastHighPrecisionFrameDrawCount = 0;
		ForceRedrawThisFrame = false;
		StartTime = 0;
		RegisteredSceneNodeAnimatorsForEventsList = new ArrayList<Animator>();
		RegisteredHighPrioritySceneNodeAnimatorsForEventsList = new ArrayList<Animator>();
		DeletionList = new ArrayList<DeletionEntry>();
	}
	
	public ViewFrustrum getCurrentCameraFrustrum()
	{
		return CurrentCameraFrustrum;
	}
	
	public int getCurrentRenderMode()
	{
		return CurrentRenderMode;
	}
	
	
	public Renderer getLastUsedRenderer()
	{
		return LastUsedRenderer;
	}
	
	
	public void setRedrawMode(int mode)
	{
		RedrawMode = mode;
	}
	
	public void setAmbientLight(ColorF c)
	{
		AmbientLight = c;
	}
	
	
	public void setActiveCamera(CameraSceneNode activeCamera)
	{
		ActiveCamera = activeCamera;
	}	

	public CameraSceneNode getActiveCamera()
	{
		return ActiveCamera;
	}			
	
	public void forceRedrawNextFrame()
	{
		ForceRedrawThisFrame = true;
	}
	
	public int getStartTime()
	{
		return StartTime;
	}
	
	// returns true if rendering needs to be done at all
	public boolean doAnimate(Renderer renderer)
	{
		LastUsedRenderer = renderer;
		
		if (StartTime == 0)
			StartTime = FlaceTimer.getTime();
		
		// animate 
		boolean sceneChanged = false;
		
		if (clearDeletionList(false))
			sceneChanged = true;
		
		if (RootNode.OnAnimate(this, FlaceTimer.getTime()))
			sceneChanged = true;		
		
		boolean viewHasChanged = HasViewChangedSinceLastRedraw();
		
		// check if we need to redraw at all
		
		boolean needToRedraw = 
		    ForceRedrawThisFrame ||
			(RedrawMode == REDRAW_WHEN_CAM_MOVED && viewHasChanged) ||
		    (RedrawMode == REDRAW_WHEN_SCENE_CHANGED && (viewHasChanged || sceneChanged)) ||
			(RedrawMode == REDRAW_EVERY_FRAME) ||
			ScriptingInterface.getScriptingInterface().needsRedraw(); 
		
		if (!needToRedraw)
		{
			renderer.setMaterialPrecision(1.0f);
			renderer.setAutoPrecisionChangeEnabled(false);
			
			// view did not change last rendering
			if (LastHighPrecisionFrameDrawCount < 1)
			{								
				// draw last frame before freezing with high precision
				++LastHighPrecisionFrameDrawCount;
				return true;
			}

			//Debug.pr((int)"Don't need to redraw at all.");				
			return false;	
		}
		
		renderer.setAutoPrecisionChangeEnabled(true);
		LastHighPrecisionFrameDrawCount = 0;
		ForceRedrawThisFrame = false;
		return true;
	}
	
	// - compare(a,a) returns zero for all a
	// -the sign of compare(a,b) must be the opposite of the sign of compare(b,a) for all pairs of (a,b)
	// - From compare(a,b) > 0 and compare(b,c) > 0 it must follow compare(a,c) > 0 for all possible combinations of (a,b,c)
	public class SortNodeByCamDistanceInvComparator implements Comparator<SceneNode> 
	{
		public Vect3dF camPos;
		
		public SortNodeByCamDistanceInvComparator(Vect3dF c)
		{
			camPos = c;
		}		
		
	    //@Override
	    public int compare(SceneNode a, SceneNode b)
	    {
	    	float distance1 = camPos.getDistanceFromSQ(a.getAbsolutePosition());
			float distance2 = camPos.getDistanceFromSQ(b.getAbsolutePosition());
			if ( distance1 > distance2 )
				return 1;
			if ( distance1 < distance2 )
				return -1;
			return 0;
	    }
	}
	
	public class SortNodeByCamDistanceComparator implements Comparator<SceneNode> 
	{
		public Vect3dF camPos;
		
		public SortNodeByCamDistanceComparator(Vect3dF c)
		{
			camPos = c;
		}		
		
	    //@Override
	    public int compare(SceneNode a, SceneNode b)
	    {
	    	float distance1 = camPos.getDistanceFromSQ(a.getAbsolutePosition());
			float distance2 = camPos.getDistanceFromSQ(b.getAbsolutePosition());
			if ( distance1 < distance2 )
				return 1;
			if ( distance1 > distance2 )
				return -1;
			return 0;
	    }
	}
	
	public void drawRegistered3DNodes(Renderer renderer, ISceneDrawAllCallback callbackForOnAfterSkyboxRendering)
	{
		CurrentRenderMode = RENDER_MODE_CAMERA;
		
		// active camera
		if (ActiveCamera != null)
		{
			ActiveCamera.render(renderer);
			CamPosForTransparentSort = ActiveCamera.getAbsolutePosition();
		}
			
		SceneNode s;
		int i;
		
		CurrentRenderMode = RENDER_MODE_SKYBOX;
			
		// skyboxes
		for (i=0; i<SkyBoxSceneNodes.size(); ++i)
		{
			s = SkyBoxSceneNodes.get(i);
			s.render(renderer);
		}
				
		
		// draw lights
		
		CurrentRenderMode = RENDER_MODE_LIGHTS;
		
		renderer.clearDynamicLights();			
		renderer.setAmbientLight(AmbientLight);
		renderer.setFog(FogEnabled, FogDensity, FogColor);
		
		renderer.WindSpeed = WindSpeed;
		renderer.WindStrength = WindStrength;
		
		if (LightsToRender.size() > 0 && CamPosForTransparentSort != null)
		{
			// sort all lights
			
			SortNodeByCamDistanceInvComparator comp = new SortNodeByCamDistanceInvComparator(CamPosForTransparentSort);
			Collections.sort(LightsToRender, comp);
			
			int cnt = Math.min(LightsToRender.size(), 4);
			
			for ( i=0; i<LightsToRender.size(); ++i)
			{
				s = LightsToRender.get(i);
				s.render(renderer);
			}
		}
		
		// call callback
		
		if (callbackForOnAfterSkyboxRendering != null)
			callbackForOnAfterSkyboxRendering.OnAfterDrawSkyboxes(renderer);
		
		// prepare for frustrum culling
		
		{
			ViewFrustrum frustrum = null;		
			Matrix4 proj = renderer.getProjection();
			Matrix4 view = renderer.getView();
			
			if (proj != null && view != null && CamPosForTransparentSort != null)
			{
				frustrum = new ViewFrustrum();
				frustrum.setFrom(proj.multiply(view)); // calculate view frustrum planes
			}
			
			this.CurrentCameraFrustrum = frustrum;
		}	
		
		// draw nodes
		
		CurrentRenderMode = RENDER_MODE_DEFAULT;
		
		for (i= 0; i<SceneNodesToRender.size(); ++i)
		{
			s = SceneNodesToRender.get(i);
			s.render(renderer);
		}
		
		CurrentRenderMode = RENDER_MODE_TRANSPARENT;
		
		if (SceneNodesToRenderTransparent.size() > 0)
		{
			// draw transparent nodes. For this we need to sort them and then draw them
			
			SortNodeByCamDistanceComparator comp = new SortNodeByCamDistanceComparator(CamPosForTransparentSort);
			Collections.sort(SceneNodesToRenderTransparent, comp);
			
			// draw transparent nodes
			for (i=0; i<SceneNodesToRenderTransparent.size(); ++i)
			{
				s = SceneNodesToRenderTransparent.get(i);
				s.render(renderer);
			}
		}
	}
			
	public void drawAll(Renderer renderer)
	{			
		// register for rendering
		SceneNodesToRender = new ArrayList<SceneNode>();
		SceneNodesToRenderTransparent = new ArrayList<SceneNode>();
		SkyBoxSceneNodes = new ArrayList<SceneNode>();
		LightsToRender = new ArrayList<SceneNode>();
		RenderToTextureNodes = new ArrayList<SceneNode>();
		Overlay2DToRender = new ArrayList<SceneNode>();
		RootNode.OnRegisterSceneNode(this);
		this.CurrentCameraFrustrum = null;
		
		int i = 0;
		
		// draws all render to texture passes of the scene
		for (i=0; i<RenderToTextureNodes.size(); ++i)
		{
			CurrentRenderMode = REGISTER_MODE_RTT; // note: this is done inside the loop because calling the 'render'
																	   // method might likely cause this object to render the scene into
																	   // a RTT, and then this gets set to something differently 
																	   // before the next RTT, so we set it back
			 
			RenderToTextureNodes.get(i).render(renderer);
		} 			
		
		drawRegistered3DNodes(renderer, null);	
		
		// draw overlays
		
		CurrentRenderMode = RENDER_MODE_2DOVERLAY;
		
		for (i= 0; i<Overlay2DToRender.size(); ++i)
		{
			SceneNode s = Overlay2DToRender.get(i);
			s.render(renderer);
		}
		
		StoreViewMatrixForRedrawCheck();
	}
	
	
	private Vect3dF CamPosForTransparentSort;
	
	public int sortNodeByCamDistance(SceneNode a,SceneNode b)
	{
		// if (a < b) return -1 if (a == b) return 0; return 1; 
		
		float distaa = a.getAbsolutePosition().getDistanceFromSQ(CamPosForTransparentSort);
		float distab = b.getAbsolutePosition().getDistanceFromSQ(CamPosForTransparentSort);
		
		if (distaa > distab) return -1;
		if (distaa == distab) return 0;
	
		return 1;
	}
	
	public int sortNodeByCamDistanceInv(SceneNode a,SceneNode b)
	{		
		float distaa = a.getAbsolutePosition().getDistanceFromSQ(CamPosForTransparentSort);
		float distab = b.getAbsolutePosition().getDistanceFromSQ(CamPosForTransparentSort);
		
		if (distaa < distab) return -1;
		if (distaa == distab) return 0;
	
		return 1;
	}
	
	
	public void registerNodeForRendering(SceneNode s)
	{
		registerNodeForRendering(s, REGISTER_MODE_DEFAULT);
	}
	
	public void registerNodeForRendering(SceneNode s, int mode)
	{
		switch(mode)
		{
		case REGISTER_MODE_SKYBOX:
			SkyBoxSceneNodes.add(s);
			break;
		case REGISTER_MODE_DEFAULT:
			SceneNodesToRender.add(s);
			break;
		case REGISTER_MODE_TRANSPARENT:
			SceneNodesToRenderTransparent.add(s);
			break;
		case REGISTER_MODE_LIGHTS:
			LightsToRender.add(s);
			break;
		case REGISTER_MODE_CAMERA:
			// ignore for now
			break;
		case REGISTER_MODE_2DOVERLAY:
			Overlay2DToRender.add(s);
			break;
		case REGISTER_MODE_RTT:
			RenderToTextureNodes.add(s);
			break;
		}
	}
	
	
	private void StoreViewMatrixForRedrawCheck()
	{
		if (ActiveCamera == null)
			return;
			
		ActiveCamera.Projection.copyTo(LastViewProj);
		LastViewProj = LastViewProj.multiply(ActiveCamera.ViewMatrix);
	}
	
	private boolean HasViewChangedSinceLastRedraw()
	{
		if (ActiveCamera == null)
			return true;
			
		Matrix4 mat = new Matrix4(false);
		ActiveCamera.Projection.copyTo(mat);
		mat = mat.multiply(ActiveCamera.ViewMatrix);
		
		return !mat.equals(LastViewProj);
	}
	
	
	public ArrayList<SceneNode> getAllSceneNodesOfType(Class<?> c)
	{
		if (RootNode == null)
			return null;
			
		ArrayList<SceneNode> ar = new ArrayList<SceneNode>();
		getAllSceneNodesOfTypeImpl(RootNode, c, ar);
		return ar;
	}
			
	
	private void getAllSceneNodesOfTypeImpl(SceneNode n, Class<?> c, ArrayList<SceneNode> a)
	{
		if (c.isAssignableFrom(n.getClass()))
			a.add(n);
			
		for (int i = 0; i<n.Children.size(); ++i)
		{				
			SceneNode child = n.Children.get(i);
			getAllSceneNodesOfTypeImpl(child, c, a);
		}
	}
	
	
	public SceneNode getSceneNodeFromName(String name)
	{
		if (RootNode == null)
			return null;
			
		return getSceneNodeFromNameImpl(RootNode, name);
	}
			
	
	private SceneNode getSceneNodeFromNameImpl(SceneNode n,String name)
	{
		if (n.Name.equals(name))
			return n;
			
		for (int i = 0; i<n.Children.size(); ++i)
		{				
			SceneNode child = n.Children.get(i);
			SceneNode s = getSceneNodeFromNameImpl(child, name);
			if (s != null)
				return s;
		}
		
		return null;
	}
	
	
	public SceneNode getSceneNodeFromId(int id)
	{
		if (RootNode == null)
			return null;
			
		return getSceneNodeFromIdImpl(RootNode, id);
	}
			
	
	public SceneNode getSceneNodeFromIdImpl(SceneNode n,int id)
	{
		if (n.Id == id)
			return n;
			
		for (int i = 0; i<n.Children.size(); ++i)
		{				
			SceneNode child = n.Children.get(i);
			SceneNode s = getSceneNodeFromIdImpl(child, id);
			if (s != null)
				return s;
		}
		
		return null;
	}
	
	
	public ArrayList<SceneNode> getAllSceneNodesWithAnimator(Class<?> c)
	{
		if (RootNode == null)
			return null;
			
		ArrayList<SceneNode> ar = new ArrayList<SceneNode>();
		getAllSceneNodesWithAnimatorImpl(RootNode, c, ar);
		return ar;
	}
	
	public void getAllSceneNodesWithAnimatorImpl(SceneNode n, Class<?> c, ArrayList<SceneNode> a)
	{
		if (n.findAnimator(c) != null)
			a.add(n);
			
		for (int i = 0; i<n.Children.size(); ++i)
		{				
			SceneNode child = n.Children.get(i);
			getAllSceneNodesWithAnimatorImpl(child, c, a);
		}
	}
	
	
	public SceneNode getRootSceneNode()
	{
		return RootNode;
	}
	
	
	public void registerSceneNodeAnimatorForEvents(Animator a, boolean highPriority)
	{
		if (a == null)
			return;
		
		ArrayList<Animator> list = highPriority ? RegisteredHighPrioritySceneNodeAnimatorsForEventsList : RegisteredSceneNodeAnimatorsForEventsList;
			
		for (int i=0; i<list.size(); ++i)
		{
			Animator s = list.get(i);
			if (s == a)
				return;
		}
		
		list.add(a);
	}
	
	
	public void unregisterSceneNodeAnimatorForEvents(Animator a, boolean highPriority)
	{
		if (a == null)
			return;
		
		ArrayList<Animator> list = highPriority ? RegisteredHighPrioritySceneNodeAnimatorsForEventsList : RegisteredSceneNodeAnimatorsForEventsList;
					
		for (int i=0; i<list.size(); ++i)
		{
			Animator s = list.get(i);
			if (s == a)
			{
				list.remove(i);
				return;
			}
		}
	}
	
	// returns true if event has been processed and doesn't need to be processed by anything following
	public boolean postMouseDownToAnimators(int x, int y, int key, int pointerid, boolean highPriority)
	{
		ArrayList<Animator> list = highPriority ? RegisteredHighPrioritySceneNodeAnimatorsForEventsList : RegisteredSceneNodeAnimatorsForEventsList;
		
		for (int i=0; i<list.size(); ++i)
		{
			Animator s = list.get(i);
			if (s.onMouseDown(x, y, key, pointerid))
				return true;
		}
		
		return false;
	}
	
	// returns true if event has been processed and doesn't need to be processed by anything following
	public boolean postMouseUpToAnimators(int x, int y, int key, int pointerid, boolean highPriority)
	{
		ArrayList<Animator> list = highPriority ? RegisteredHighPrioritySceneNodeAnimatorsForEventsList : RegisteredSceneNodeAnimatorsForEventsList;
		
		for (int i=0; i<list.size(); ++i)
		{
			Animator s = list.get(i);
			if (s.onMouseUp(x, y, key, pointerid))
				return true;
		}
		
		return false;
	}
	
	// returns true if event has been processed and doesn't need to be processed by anything following
	public boolean postMouseMoveToAnimators(int x, int y, int pointerid, boolean highPriority)
	{
		ArrayList<Animator> list = highPriority ? RegisteredHighPrioritySceneNodeAnimatorsForEventsList : RegisteredSceneNodeAnimatorsForEventsList;
		
		for (int i=0; i<list.size(); ++i)
		{
			Animator s = list.get(i);
			if (s.onMouseMove(x, y, pointerid))
				return true;
		}
		
		return false;
	}
	
	public void postMouseWheelToAnimators(int delta)
	{
		for (int i=0; i<RegisteredSceneNodeAnimatorsForEventsList.size(); ++i)
		{
			Animator s = RegisteredSceneNodeAnimatorsForEventsList.get(i);
			s.onMouseWheel(delta);
		}
	}
	
	public void postKeyDownToAnimators(char key)
	{
		for (int i=0; i<RegisteredSceneNodeAnimatorsForEventsList.size(); ++i)
		{
			Animator s = RegisteredSceneNodeAnimatorsForEventsList.get(i);
			s.onKeyDown(key);
		}
	}
	
	public void postKeyUpToAnimators(char key)
	{
		for (int i=0; i<RegisteredSceneNodeAnimatorsForEventsList.size(); ++i)
		{
			Animator s = RegisteredSceneNodeAnimatorsForEventsList.get(i);
			s.onKeyUp(key);
		}
	}
	
	public void addToDeletionQueue(SceneNode node, int afterTimeMs)
	{
		DeletionEntry e = new DeletionEntry();
		e.node = node;
		e.timeAfterToDelete = afterTimeMs + FlaceTimer.getTime();

		DeletionList.add(e);
	}
	
	public boolean clearDeletionList(boolean deleteAll)
	{
		if (DeletionList.size() == 0)
			return false;
			
		int now = FlaceTimer.getTime();
		boolean ret = false;
		
		for (int i=0; i<DeletionList.size();)
		{
			DeletionEntry e = (DeletionEntry)DeletionList.get(i);
			
			if (deleteAll || e.timeAfterToDelete < now)
			{
				if (e.node.Parent != null)
					e.node.Parent.removeChild(e.node);
				DeletionList.remove(i);
				ret = true;
				
				if (this.CollisionWorld != null && e.node.Selector != null)
					this.CollisionWorld.removeSelector(e.node.Selector);
			}
			else
				++i;
		}
		
		return ret;
	}
	
	public SceneNode isCoordOver2DOverlayNode(int x, int y, boolean onlyThoseWhoBlockCameraInput)
	{
		if (RootNode == null)
			return null;
			
		return isCoordOver2DOverlayNodeImpl(RootNode, x, y, onlyThoseWhoBlockCameraInput);
	}
			
	
	private SceneNode isCoordOver2DOverlayNodeImpl(SceneNode n, int x, int y, boolean onlyThoseWhoBlockCameraInput)
	{
		Flace2DOverlaySceneNode sn = n instanceof Flace2DOverlaySceneNode ? (Flace2DOverlaySceneNode)n : null;
		if (sn != null && sn.Visible)
		{
			if (!onlyThoseWhoBlockCameraInput || (onlyThoseWhoBlockCameraInput && sn.blocksCameraInput()))
			{
				Rectangle r = sn.getScreenCoordinatesRect(this.LastUsedRenderer);
				if (r.x <= x && r.y <= y &&
					r.x + r.width >= x &&
					r.y + r.height >= y)
				{
					return sn;
				}
			}
		}
			
		for (int i = 0; i<n.Children.size(); ++i)
		{				
			SceneNode child = n.Children.get(i);
			SceneNode s = isCoordOver2DOverlayNodeImpl(child, x, y, onlyThoseWhoBlockCameraInput);
			if (s != null)
				return s;
		}
		
		return null;
	}
	
	public int getUnusedSceneNodeId()
	{
		for (int tries=0; tries<1000; ++tries)
		{
			int testId = (int)(Math.random()*10000)+10;
			
			if (getSceneNodeFromId(testId) == null)
			{
				return testId;
			}
		}
		
		return -1;
	}
	
	public void replaceAllReferencedNodes(SceneNode nold, SceneNode nnew)
	{
		if (nold == null || nnew == null)
			return;
			
		for (int i=0; i<nold.Children.size() && i<nnew.Children.size(); ++i)
		{
			SceneNode cold = nold.Children.get(i);
			SceneNode cnew = nnew.Children.get(i);
			
			if (cold != null && cnew != null && (cold.getClass().equals(cnew.getClass())))
			{
				nnew.replaceAllReferencedNodes(cold, cnew);
			}
		}
	}
}

