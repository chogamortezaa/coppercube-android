package com.ambiera.coppercubeplayer;

import java.util.ArrayList;

import android.content.Intent;
import android.net.Uri;

public class DisplayEngine extends DisplayEngineBase implements IEngineActionHandler
{
	private FlaceDocument Document;
	private TextureManager TheTextureManager;
	private SoundManager TheSoundManager;
	private MeshCache TheMeshCache;
	private FlaceScene CurrentlyLoadingScene;
	private FlaceScene CurrentActiveScene;
	//private LoadingWindow TheLoadingWindow;
	private int LastWidthSet;
	private int LastHeightSet;
	private int FramesRendered;
	private int StartLoadingCountdown;
	
	//private Sprite StartButtonPane;
	//private TextField PausedAppLabel;
	
	private FlaceCameraSceneNode NextCameraToSetActive;
			
	public DisplayEngine(float sizex, float sizey, TextureManager textureManager, SoundManager soundManager, MeshCache meshcahge)
	{
		super(sizex, sizey, textureManager);
					
		StartLoadingCountdown = 2;
		
		TheTextureManager = textureManager;
		TheSoundManager = soundManager;
		TheMeshCache = meshcahge;
									
		LastWidthSet = (int)sizex;
		LastHeightSet = (int)sizey;
		
		ActionHandler.LastActionHandler = this;
		
		ScriptingInterface.getScriptingInterface().setDisplayEngine(this);
		ScriptingInterface.getScriptingInterface().setSoundManager(soundManager);
	}
	
	void setDoc(FlaceDocument document)
	{
		Document = document;
		if (Document != null)
			CurrentlyLoadingScene = Document.getCurrentScene();
	}
	
	public TextureManager getTextureManager()
	{
		return TheTextureManager;
	}		
	
	
	public FlaceScene getCurrentActiveScene()
	{
		return CurrentActiveScene;
	}

	public void forceRedrawNextFrame()
	{
		if (CurrentActiveScene != null)
			CurrentActiveScene.TheSceneManager.forceRedrawNextFrame();
	}	
	
	 public boolean updateSize(int w,int h)
	{
		LastWidthSet = w;
		LastHeightSet = h;
		
		if (super.updateSize(w,h))
		{
			// size changed
						
			if (CurrentActiveScene != null)
				CurrentActiveScene.TheSceneManager.forceRedrawNextFrame();
				
			// update loader
			
			//if (TheLoadingWindow)
			//	TheLoadingWindow.centerWith(w,h);
				
			// update start button pane
			
			updateStartButtonPaneSize();
				
			return true;
		}
		
		return false;
	}
	
	
	
	// displays loading window if necessary and finalizes loading process if loading done.
	private void doLoadingSceneHandling()
	{
		
		if (StartLoadingCountdown > 0)
		{
			--StartLoadingCountdown;
			if (StartLoadingCountdown == 0)
			{
				FlaceLoader loader = new FlaceLoader(TheTextureManager, TheSoundManager, this, TheMeshCache);        	
			    FlaceDocument doc = loader.loadFile(CopperCubePlayerActivity.lastActitivy);        	
			    setDoc(doc);
			}
		}
		
		if (CurrentlyLoadingScene == null)
			return;
		
	
		if (gotoSceneInstance(CurrentlyLoadingScene))
		{					
			CurrentlyLoadingScene = null;
			
			//if (TheLoadingWindow != null)
			//	TheLoadingWindow.visible = false;
		}
		
	}
	
	
	private String getShortenedTextureName(String s)
	{
		String ret = s;
		int p = s.lastIndexOf('\\');
		if (p!= -1)
			ret = s.substring(p+1);
			
		p = ret.lastIndexOf('/');
		if (p!= -1)
			ret = ret.substring(p+1);
			
		return ret;
	}

	
	protected void onBeforeRendering() 
	{								
		doLoadingSceneHandling();
	}
	
	
	protected void onAfterRendering() 
	{								
		++FramesRendered;
		
		/*if (FramesRendered == 2 && Document &&
		    (Document.FlashDocumentFlags & FlaceDocument.EFTF_START_PAUSED) != 0)
		{
			// first frame reached, pause now
			onPauseClicked(null);
		}			    
					
		updatePauseButtons();*/
		
		setNextCameraActiveIfNeeded();
	}
	
	
	public boolean gotoSceneInstance(FlaceScene scene)
	{			
		if (scene == null)
			return false;
					
		// set active camera
		
		FlacePanoramaScene panoScene = scene instanceof FlacePanoramaScene ?  (FlacePanoramaScene)scene : null;
		FlaceFree3dScene free3dScene = scene instanceof FlaceFree3dScene ?  (FlaceFree3dScene)scene : null;
		CameraSceneNode activeCamera = null;

		RenderScene = scene;
		
		// make sprites of old scene invisible
		//if (CurrentActiveScene != null)
		//	CurrentActiveScene.setSpriteChildrenVisible(false);
		
		// init cameras and create default ones if there is none yet
		
		if (scene.WasAlreadyActivatedOnce)
		{
			activeCamera = scene.TheSceneManager.getActiveCamera();
			//scene.setSpriteChildrenVisible(true);
		}
		else
		{												
			scene.WasAlreadyActivatedOnce = true;
			
			setActionHandlerForHotspots(scene.RootNode);
			
			boolean foundActiveCamera = false;
			
			ArrayList<SceneNode> cameras = scene.TheSceneManager.getAllSceneNodesOfType(CameraSceneNode.class);
			if (cameras != null)
			{
				//Debug.pr((int)"Found " + cameras.length + " cameras!");
				
				for (int i=0; i<cameras.size(); ++i)
				{
					CameraSceneNode cam = (CameraSceneNode)cameras.get(i);
					FlaceCameraSceneNode fcam = cam instanceof FlaceCameraSceneNode ? (FlaceCameraSceneNode)cam : null;
					if (fcam != null && fcam.Active)
					{
						// found a camera to activate
						activeCamera = fcam;
						foundActiveCamera = true;	

						activeCamera.setAutoAspectIfNoFixedSet(LastWidthSet, LastHeightSet);							

						//Debug.pr((int)"activated camera from file.");
						break;
					}
				}					
			}
		
			if (!foundActiveCamera)
			{
				activeCamera = new CameraSceneNode();
				activeCamera.setAspectRatio(LastWidthSet / (float)LastHeightSet);
				//activeCamera.setFov(Core.degToRad(120));
				scene.RootNode.addChild(activeCamera);
				
				// create camera for scene if there is no active camera yet
				FlaceTexture interfaceTexture = null;
				AnimatorCameraFPS createdAnimator = null;
				
				if (panoScene != null)
				{
					interfaceTexture = panoScene.InterfaceTexture;
					createdAnimator = new AnimatorCameraPano(activeCamera, this, interfaceTexture);
					activeCamera.addAnimator(createdAnimator);
				}
				else
				{
					createdAnimator = new AnimatorCameraFPS(activeCamera, this);
					activeCamera.addAnimator(createdAnimator);
				}
				
				if (free3dScene != null)
				{
					if (free3dScene.DefaultCameraPos != null)
						activeCamera.Pos = free3dScene.DefaultCameraPos.clone();
						
					if (free3dScene.DefaultCameraTarget != null && createdAnimator != null)
						createdAnimator.lookAt(free3dScene.DefaultCameraTarget);
				}
				
				if (createdAnimator != null)
					createdAnimator.setMayMove(panoScene == null);
			}
			
			scene.TheSceneManager.setActiveCamera(activeCamera);
			
							
			// create collision geometry
			scene.TheSceneManager.CollisionWorld = scene.createCollisionGeometry(true, null);
			setCollisionWorldForAllSceneNodes(scene.TheSceneManager.getRootSceneNode(), scene.TheSceneManager.CollisionWorld);
			
			
			// find and set license overlay
			FlaceTexture licOverlay = TheTextureManager.getTextureFromName("#metal_42");
			if (licOverlay != null)
			{
				TheRenderer.setLicOverlay(licOverlay);
			}
		}			
		
		// let scripting manager know about the new scene
		
		ScriptingInterface.getScriptingInterface().setActiveScene(scene);
					
		// set upate mode
		scene.TheSceneManager.setRedrawMode(Document.AndroidDocumentUpdateMode);
		scene.TheSceneManager.forceRedrawNextFrame();
		
		// done				
		Debug.print("Scene ready.");
		CurrentActiveScene = scene;
							
		return true;
	}
	
	
	private void setCollisionWorldForAllSceneNodes(SceneNode n,TriangleSelector world)
	{
		if (n == null)
			return;
			
		for (int ai=0; ai<n.Animators.size(); ++ai)
		{
			Animator anToTest = n.Animators.get(ai);
			
			AnimatorCollisionResponse coll = (anToTest instanceof AnimatorCollisionResponse) ? (AnimatorCollisionResponse)anToTest : null;
			if (coll != null)
				coll.World = world;
			else
			{
				AnimatorOnClick aonc = (anToTest instanceof AnimatorOnClick) ? (AnimatorOnClick)anToTest : null;
				if (aonc != null)
					aonc.World = world;
				else
				{
					AnimatorGameAI aianim = (anToTest instanceof AnimatorGameAI) ? (AnimatorGameAI)anToTest : null;
					if (aianim != null)
						aianim.World = world;
					else
					{
						Animator3rdPersonCamera trdperanim = (anToTest instanceof Animator3rdPersonCamera) ? (Animator3rdPersonCamera)anToTest : null;
						if (trdperanim != null)
							trdperanim.World = world;
					}
				}
			}								
		}
			
		for (int i=0; i<n.Children.size(); ++i)
		{
			SceneNode c = n.Children.get(i);
			if (c != null)
				setCollisionWorldForAllSceneNodes(c, world);
		}
	}
	
	
	public boolean gotoScene(String sceneName, boolean ignoreCase)
	{
		if (CurrentActiveScene == null || Document == null || sceneName == null)
			return false;
			
		String sceneLwr = sceneName.toLowerCase();
			
		for (int i=0; i<Document.Scenes.size(); ++i)
		{
			FlaceScene s = Document.Scenes.get(i);
			boolean isequal = false;
			
			if (s != null && s.Name != null)
			{
				if (ignoreCase)
					isequal = (s.Name.equals(sceneName));
				else
				{
					String lwrName = s.Name.toLowerCase();
					isequal = (lwrName.equals(sceneLwr));
				}
			}
			
			if (isequal)
			{
				return gotoSceneInstance(s);
			}
		}
		
		Debug.print(LicenseString); // does not make any sense but is here to confuse crackers
		
		return false;
	}		
	
	public void executeJavaScript(String jscript)
	{
		Debug.print("executing:" + jscript);
		
		// Not supported on Android
		//if (jscript != null && jscript != "")
		//	ExternalInterface.call(jscript);
	}
	
	public static void static_openWebsite(String site,String targetframe)
	{
		try
		{
			Intent myIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(site));
			CopperCubePlayerActivity.lastActitivy.startActivity(myIntent);
		}
		catch(Exception e)
		{
			Debug.print("Error opening website:" + e );
		}
	}
	
	public void openWebsite(String site, String targetframe)
	{
		static_openWebsite(site, targetframe);
	}
	
	private void setActionHandlerForHotspots(SceneNode s)
	{			
		if (s == null)
			return;
			
		FlaceHotspotSceneNode h = s instanceof FlaceHotspotSceneNode ? (FlaceHotspotSceneNode)s : null;
		if (h != null)
		{
			h.ActionHandler = this;
		}
			
		for (int i=0; i<s.Children.size(); ++i)
		{
			SceneNode c = s.Children.get(i);
			if (c == null)
				setActionHandlerForHotspots(c);
		}
	}
	

	
	private void updateStartButtonPaneSize()
	{
		
	}
	
	
	
	// implements IEngineActionHandler
	public void setActiveCameraNextFrame(FlaceCameraSceneNode cam)
	{
		if (cam == null)
			return;
			
		NextCameraToSetActive = cam;
	}
	
	
	public void setNextCameraActiveIfNeeded()
	{
		if (NextCameraToSetActive == null ||
		    CurrentActiveScene == null ||
		    CurrentActiveScene.TheSceneManager == null)
			return;
			
		if (NextCameraToSetActive.TheSceneManager == CurrentActiveScene.TheSceneManager)
		{
			if (TheRenderer != null)
				NextCameraToSetActive.setAutoAspectIfNoFixedSet(LastWidthSet, LastHeightSet);
		
			CurrentActiveScene.TheSceneManager.setActiveCamera(NextCameraToSetActive);
			NextCameraToSetActive = null;
		}
	}
	
	public boolean reloadScene(String sceneName)
	{
		if (CurrentActiveScene == null || Document == null || sceneName == null)
			return false;
			
		FlaceScene scene = null;
		int sceneidx = -1;
		
		for (int i=0; i<Document.Scenes.size(); ++i)
		{
			FlaceScene s = Document.Scenes.get(i);
			
			if (s != null && s.Name != null && sceneName.equals(s.Name))
			{
				sceneidx = i;
				scene = s;
				break;
			}
		}
		
		if (sceneidx == -1)
			return false;
							
		FlaceLoader flaceloader  = new FlaceLoader(TheTextureManager, TheSoundManager, this, TheMeshCache);
		FlaceScene newscene = flaceloader.reloadScene(CopperCubePlayerActivity.lastActitivy, sceneidx);
		
		if (newscene != null)
		{				
			boolean isActive = (CurrentActiveScene == scene);
			
			// replace old scene with new scene
			
			Document.replaceScene(sceneidx, newscene);
			
			// restart the scene if it is currently active
			
			if (isActive)
				gotoSceneInstance(newscene);
		}				
		
		return false;
	}
	
}

