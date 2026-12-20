package com.ambiera.coppercubeplayer;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import org.mozilla.javascript.Function;

import android.os.AsyncTask;


	
// documentation here: http://help.adobe.com/en_US/FlashPlatform/reference/actionscript/3/flash/external/ExternalInterface.html

public class ScriptingInterface
{	
	private static ScriptingInterface TheScriptingInterface = null;		
	
	private int nUniqueCounterID;
	private ArrayList<ActionHandler> StoredExtensionScriptActionHandlers;
	private ArrayList<String> RegisteredFunctionNames;
	private FlaceScene CurrentlyActiveScene;
	private AnimatorExtensionScript CurrentlyRunningExtensionScriptAnimator;
	
	private TextureManager TheTextureManager;
	private Renderer TheRenderer;
	private DisplayEngine TheDisplayEngine;
	private SoundManager TheSoundManager;
	
	private int FrameEventFunctionsRegistered;
	private boolean IsInDrawCallback;
	
	private boolean IsInitialized = false;
	private org.mozilla.javascript.Scriptable JsScope;
	
	private int LastHTTPRequestID;
	private ArrayList<HTTPRequestConnectionThread> RunningRequests;
	
	public SceneNode currentNode;
	
	public ScriptingInterface()
	{		
		LastHTTPRequestID = 0;
		nUniqueCounterID = -1;
		StoredExtensionScriptActionHandlers = new ArrayList<ActionHandler>();
		RegisteredFunctionNames = new ArrayList<String>();
		IsInDrawCallback = false;
		FrameEventFunctionsRegistered = 0;
		RunningRequests = new ArrayList<HTTPRequestConnectionThread>();
		currentNode = null;
		
		initIfNotYetDone();
	}		
	
	
	public static ScriptingInterface getScriptingInterface()
	{
		if (TheScriptingInterface == null)
			TheScriptingInterface = new ScriptingInterface();
			
		return TheScriptingInterface;
	}		
	
	public static ScriptingInterface getScriptingInterfaceReadOnly()
	{
		return TheScriptingInterface;
	}		
	
	public void setTextureManager(TextureManager t)
	{
		TheTextureManager = t;
	}	
	
	public void setSoundManager(SoundManager s)
	{
		TheSoundManager = s;
	}

	public void setDisplayEngine(DisplayEngine t)
	{
		TheDisplayEngine = t;
	}					
	
	public boolean needsRedraw()
	{
		return FrameEventFunctionsRegistered != 0;
	}
			
	public void setCurrentlyRunningExtensionScriptAnimator(AnimatorExtensionScript s)
	{
		CurrentlyRunningExtensionScriptAnimator = s;
	}
			
	public void setActiveScene(FlaceScene s)
	{
		CurrentlyActiveScene = s;
	}
	
	private boolean initIfNotYetDone()
	{
		if (IsInitialized)
			return JsScope != null;
		
		IsInitialized = true;
		
		initRhinoEngine();
		registerScriptingFunctions();
		registerVectorClass();
		
		return JsScope != null;
	}
	
	private void setContextClassShutter(org.mozilla.javascript.Context ctx)
	{
		 // restrict access to other stuff (and ignore stuff accessed already before)
		ctx.setClassShutter(new org.mozilla.javascript.ClassShutter() 
        {
	       	public boolean visibleToScripts(String className) 
	       	{					
	       		if (className.startsWith("java.lang.") ||
	       			className.endsWith("jsretvector3d") ||
	       			className.endsWith("jsretobj") )
	       		{
	       			return true;
	       		}
	       		
	       		return false;
	       	}
       });
	}
	
	public void initRhinoEngine()
	{
		if (JsScope != null)
			return;
				
		// Create an execution environment.
		org.mozilla.javascript.Context jsContext = org.mozilla.javascript.Context.enter();

        // Turn compilation off.
		jsContext.setOptimizationLevel(-1);
       
        try 
        {
            // Initialize a variable scope with bindings for  
            // standard objects (Object, Function, etc.)
        	JsScope = jsContext.initStandardObjects();
        		
            // Set a global variable that holds the activity instance.
        	org.mozilla.javascript.ScriptableObject.putProperty(
        			JsScope, "_ccbObj", org.mozilla.javascript.Context.javaToJS(this, JsScope));
        	
        	setContextClassShutter(jsContext);
        } 
        catch(Exception e)
		{
			System.out.println("Error preparing javaScript:" + e);
		}
        finally 
        {
        	org.mozilla.javascript.Context.exit();
        }
	}
	
	public void exeucteFunctionWithIntAndStringParam(String functionaname, int paramInt, String paramString)
	{
		try
		{		
			org.mozilla.javascript.Context jsContext = org.mozilla.javascript.Context.enter();
			jsContext.setOptimizationLevel(-1);
			setContextClassShutter(jsContext);
			
			// run function
			Object f = JsScope.get(functionaname, JsScope);
			if (f != null)
			{
				Function fct = (Function)f;
				
				if (fct != null)
				{
					fct.call(jsContext, JsScope, JsScope, new Object[] {paramInt, paramString});
				}
			}
		}
		catch(Exception e)
		{
			if (Config.isDebugCompilation)
			{	
				System.out.println("Error running javaScript:" + functionaname + " " + e);
				e.printStackTrace();
			}
		}
		finally 
        {
        	org.mozilla.javascript.Context.exit();
        }
		
		 
	}
	
	public void executeCode(String code, String sourceFileName)
	{
		try
		{		
			org.mozilla.javascript.Context jsContext = org.mozilla.javascript.Context.enter();
			jsContext.setOptimizationLevel(-1);
			setContextClassShutter(jsContext);
			
			// Evaluate the script.
			jsContext.evaluateString(JsScope, code, sourceFileName, 1, null);
		}
		catch(RuntimeException e)
		{
			if (Config.isDebugCompilation)
			{
				String cdSnipped = code;
				int maxchar = 80;
				
				if (cdSnipped.length() > maxchar)
				{
					cdSnipped = code.substring(0, maxchar);
					cdSnipped += "...";
				}
				
				System.out.println("Error running javaScript:" + cdSnipped);
				e.printStackTrace();
			}
		}
		finally 
        {
        	org.mozilla.javascript.Context.exit();
        }
	}
	
	
	public int getUniqueCounterID()
	{
		++nUniqueCounterID;
		return nUniqueCounterID;
	}
	
	public int registerExtensionScriptActionHandler(ActionHandler handler)
	{
		for (int i=0; i<StoredExtensionScriptActionHandlers.size(); ++i)
		{
			ActionHandler a = StoredExtensionScriptActionHandlers.get(i);
			if (a == handler)
				return i;
		}
		
		StoredExtensionScriptActionHandlers.add(handler);
		
		return StoredExtensionScriptActionHandlers.size() -1;
	}
	
	private void registerVectorClass()
	{
		String code =
				    " vector3d = function(_x, _y, _z)			\n";
		 code += 	"{											\n";
		 code += 	"		if(!(_x === null))					\n";
		 code += 	"		{									\n";
		 code += 	"			this.x = _x;					\n";
		 code += 	"			this.y = _y;					\n";
		 code += 	"			this.z = _z;					\n";
		 code += 	"		}									\n";
		 code += 	"		else								\n";
		 code += 	"		{									\n";
		 code += 	"			this.x = 0;						\n";
		 code += 	"			this.y = 0;						\n";
		 code += 	"			this.z = 0;						\n";
		 code += 	"		}									\n";
		 code += 	" }											\n";
		 code += 	"											\n";
		 code += 	" vector3d.prototype.add = function(other)	\n";
		 code += 	" {											\n";
		 code += 	"   return new vector3d( this.x+other.x, this.y+other.y, this.z+other.z);	\n";
		 code += 	" }													\n";
		 code += 	"													\n";
		 code += 	" vector3d.prototype.substract = function(other)	\n";
		 code += 	" {													\n";
		 code += 	"   return new vector3d( this.x-other.x, this.y-other.y, this.z-other.z);	\n";
		 code += 	" }															\n";
		 code += 	"															\n";
		 code += 	" vector3d.prototype.getLength = function()					\n";
		 code += 	" {															\n";
		 code += 	"   return Math.sqrt( this.x*this.x + this.y*this.y + this.z*this.z );					\n";
		 code += 	" }															\n";
		 code += 	"															\n";
		 code += 	" vector3d.prototype.normalize = function()					\n";
		 code += 	" {															\n";
		 code += 	"   var l = this.getLength();								\n";
		 code += 	"	if ( l != 0)											\n";
		 code += 	"	{													\n";
		 code += 	"		l = 1 / l;										\n";
		 code += 	"		this.x *= l;									\n";
		 code += 	"		this.y *= l;									\n";
		 code += 	"		this.z *= l;									\n";
		 code += 	"	}													\n";
		 code += 	" }														\n";
		 code += 	"														\n";
		 code += 	"	vector3d.prototype.toString = function()			\n";
		 code += 	"	{													\n";
		 code += 	"		return \"(\" + this.x + \", \" + this.y + \", \" + this.z + \")\";	\n";
		 code += 	"	}													\n";

		try
		{
			executeCode(code, "vector3d");			 
		}
		catch(Exception e)
		{
			// cannot run javascript from local file
			
			Debug.print("Error registering vector class:" + e);
		}	
	}
	
	private void registerScriptingFunctions()
	{		
		try
		{
			addFunction("ccbCloneSceneNode");
			addFunction("ccbGetActiveCamera");
			addFunction("ccbGetChildSceneNode");
			addFunction("ccbGetRootSceneNode");
			addFunction("ccbGetSceneNodeChildCount");
			addFunction("ccbGetSceneNodePropertyImpl");
			addFunction("ccbGetSceneNodeFromName");
			addFunction("ccbGetSceneNodeFromId");
			addFunction("ccbGetSceneNodeMaterialCount");
			addFunction("ccbGetSceneNodeMaterialProperty");
			addFunction("ccbRemoveSceneNode");
			addFunction("ccbSetSceneNodeParent");
			addFunction("ccbSetActiveCamera");
			addFunction("ccbSetSceneNodeMaterialProperty");
			addFunction("ccbSetSceneNodeProperty");
			addFunction("ccbSetSceneNodePositionWithoutCollision");
			addFunction("ccbRegisterOnFrameEvent");
			addFunction("ccbDrawColoredRectangle");
			addFunction("ccbDrawTextureRectangle");
			addFunction("ccbDrawTextureRectangleWithAlpha");
			addFunction("ccbGet3DPosFrom2DPosImpl");
			addFunction("ccbGet2DPosFrom3DPos");
			addFunction("ccbGetCollisionPointOfWorldWithLineImpl");
			addFunction("ccbDoesLineCollideWithBoundingBoxOfSceneNode");
			addFunction("ccbEndProgram");
			addFunction("ccbLoadTexture");
			addFunction("ccbGetMousePosX");
			addFunction("ccbGetMousePosY");
			addFunction("ccbGetScreenWidth");
			addFunction("ccbGetScreenHeight");
			addFunction("ccbSetCloseOnEscapePressed");
			addFunction("ccbSetCursorVisible");
			addFunction("ccbSwitchToScene");
			addFunction("ccbPlaySound");
			addFunction("ccbStopSound");
			addFunction("ccbGetCopperCubeVariable");
			addFunction("ccbSetCopperCubeVariable");
			addFunction("ccbReadFileContent");
			addFunction("ccbWriteFileContent");
			addFunction("ccbGetPlatform");
			addFunction("ccbInvokeAction");
			addFunction("ccbCleanMemory");
			addFunction("ccbDoHTTPRequestImpl");
			addFunction("ccbCancelHTTPRequest");
			addFunction("ccbSetPhysicsVelocity");
			addFunction("ccbUpdatePhysicsGeometry");
			addFunction("ccbSetShaderConstant");
			addFunction("ccbCreateMaterial");
			addFunction("ccbAICommand");
			addFunction("ccbGetCurrentNode");			
			addFunction("print");
			addFunction("system");
			
			addFunction("ccbRegisterBehaviorEventReceiver");
			addFunction("ccbInternalSetRegisteredFunctionCount");
			
			
			// now, all the functions are available only in the object by calling _ccbObj.ccbGetSceneNodeFromId().
			// we need to move them to the global namespace. Do it like this:
			// String code = "ccbWriteFileContent = function(arg0, arg1, arg2) { _ccbObj.ccbWriteFileContent(arg0, arg1, arg2); };
			
			Method[] methods = ScriptingInterface.class.getDeclaredMethods();
	        						
			String codeToRun = "try { ";
			for (int i=0; i<RegisteredFunctionNames.size(); ++i)
			{
				String functionName = RegisteredFunctionNames.get(i);
				codeToRun += functionName;
				codeToRun += " = function(";
				
				// find related method and get its parameter count
				int paramCount = 0;
				boolean returnsStuff = false;
				
		        for (Method method : methods) 
		        {
		        	String mname = method.getName(); 
		        	if (mname.equals(functionName))
		        	{
		        		returnsStuff = !method.getReturnType().equals(void.class);		        		
		        		paramCount = method.getParameterTypes().length;
		        		
		        		break;
		        	}		            
		        }
		        
		        // print parameter array string
		        String paramArray = "";
		        for (int p=0; p<paramCount; ++p)
		        {
		        	paramArray += "arg";
		        	paramArray += p;
		        	if (p < paramCount -1)
		        		paramArray += ", ";
		        }
								
				codeToRun += paramArray;
				if (returnsStuff)
					codeToRun += ") { return _ccbObj.";
				else
					codeToRun += ") { _ccbObj.";
				codeToRun += functionName;
				codeToRun += "(";
				codeToRun += paramArray;
				codeToRun += "); };\n";
			}
			
			codeToRun += " } catch(e) { }";
							
			executeCode(codeToRun, "bindfunctions");	
			
			RegisteredFunctionNames = null;
			
			// also, add wrapper code for functions which need to return the js vector class.
			// we need this ret obj type because rhino is marshalling the types as 'objects' and 'string' sometimes
			// even if we return Integer or Number types.
			 codeToRun = 	"";
			 codeToRun +=	"try { ccbGetSceneNodeProperty = function(node, propname) \n";
			 codeToRun += 	"{											\n";
			 codeToRun += 	"	var ret = ccbGetSceneNodePropertyImpl(node, propname); \n";
			 codeToRun += 	"	if (ret != null)  \n";
			 codeToRun += 	"	{  \n";
			 codeToRun += 	"      if (ret.retType == 0) return ret.retObj; \n";
			 codeToRun += 	"      if (ret.retType == 1) return ret.retFloat; \n";
			 codeToRun += 	"      if (ret.retType == 2) return new vector3d(ret.retVect.x, ret.retVect.y, ret.retVect.z); \n";
			 codeToRun += 	"      if (ret.retType == 3) return ret.retString; \n";
			 codeToRun += 	"	}  \n";
			 codeToRun += 	"   return null;  \n";
			 codeToRun += 	"}; } catch(e) { print('Error in wrapper' + e); } \n"; 
			 
			 codeToRun +=	"try { ccbGetCollisionPointOfWorldWithLine = function(a, b, c, d, e, f) \n";
			 codeToRun += 	"{											\n";
			 codeToRun += 	"	var ret = ccbGetCollisionPointOfWorldWithLineImpl(a, b, c, d, e, f); \n";
			 codeToRun += 	"	if (ret != null)  \n";
			 codeToRun += 	"	{  return new vector3d(ret.retVect.x, ret.retVect.y, ret.retVect.z); \n";
			 codeToRun += 	"	}  \n";
			 codeToRun += 	"   return null;  \n";
			 codeToRun += 	"}; } catch(e) { print('Error in wrapper' + e); } \n";
			 
			 codeToRun +=	"try { ccbGet3DPosFrom2DPos = function(a, b) \n";
			 codeToRun += 	"{											\n";
			 codeToRun += 	"	var ret = ccbGet3DPosFrom2DPosImpl(a, b); \n";
			 codeToRun += 	"	if (ret != null)  \n";
			 codeToRun += 	"	{  return new vector3d(ret.retVect.x, ret.retVect.y, ret.retVect.z); \n";
			 codeToRun += 	"	}  \n";
			 codeToRun += 	"   return null;  \n";
			 codeToRun += 	"}; } catch(e) { print('Error in wrapper' + e); } \n";
				 
			executeCode(codeToRun, "wrappercode");
			
			// add the new registerOnFrameEvent functionality
				
			codeToRun = 	"";
			codeToRun +=	"var ccbRegisteredFunctionArray = new Array(); \n";
			codeToRun +=	"function ccbRegisterOnFrameEvent(fobj) {	ccbRegisteredFunctionArray.push(fobj); ccbInternalSetRegisteredFunctionCount(ccbRegisteredFunctionArray.length); }  \n";
			codeToRun +=	"function ccbUnregisterOnFrameEvent(fobj) {	var pos = ccbRegisteredFunctionArray.indexOf(fobj); if (pos == -1) return; ccbRegisteredFunctionArray.splice(pos, 1); ccbInternalSetRegisteredFunctionCount(ccbRegisteredFunctionArray.length); }  \n";
			codeToRun +=	"function ccbInternalCallFrameEventFunctions() {	for (var i=0; i<ccbRegisteredFunctionArray.length; ++i) ccbRegisteredFunctionArray[i](); } \n";
			
			executeCode(codeToRun, "wrappercode2");
			
			// add HTTP request functionality
			
			codeToRun = 	"";
			codeToRun +=	"var ccbRegisteredHTTPCallbackArray = new Array(); \n";
			codeToRun +=	"function ccbDoHTTPRequest(url, fobj) { var id = ccbDoHTTPRequestImpl(url); if (fobj != null) { var f=new Object(); f.id=id; f.func = fobj; ccbRegisteredHTTPCallbackArray.push(f); } return id; } \n";
			codeToRun +=	"function ccbDoHTTPRequestFinishImpl(id, data) { for (var i=0; i<ccbRegisteredHTTPCallbackArray.length; ++i) if (ccbRegisteredHTTPCallbackArray[i].id == id) { ccbRegisteredHTTPCallbackArray[i].func(data); ccbRegisteredHTTPCallbackArray.splice(i, 1); break; } } \n";

			executeCode(codeToRun, "wrappercode3");
		}
		catch(Exception e)
		{
			// cannot run javascript from local file
			
			Debug.print("Error registering functions:" + e);
		}			
	}
	
	private void addFunction(String functionName)
	{
		RegisteredFunctionNames.add(functionName);
	}
	
	public void runDrawCallbacks(Renderer theRenderer)
	{
		IsInDrawCallback = true;
		
		if (FrameEventFunctionsRegistered != 0)
		{
			TheRenderer = theRenderer;
			executeCode("ccbInternalCallFrameEventFunctions();", "drawCallback");
			TheRenderer = null;
		}
		
		IsInDrawCallback = false;
	}
	
	private SceneNode getSceneNodeFromJSRef(int jsref)
	{
		if (CurrentlyActiveScene == null)
			return null;
			
		return CurrentlyActiveScene.TheSceneManager.getSceneNodeFromId(jsref);
	}
	
	private int getJSRefFromSceneNode(SceneNode s)
	{
		if (s == null) 
			return -1;	
			
		return s.Id;
	}
	
	
	public int ccbGetSceneNodeFromId(int node)
	{
		// in this implementation, we return the (id)id of the scene node
		
		return getJSRefFromSceneNode(getSceneNodeFromJSRef(node));
	}
	
	
	public int ccbCloneSceneNode(int noderef)
	{
		if (CurrentlyActiveScene == null)
			return -1;
			
		SceneNode node = getSceneNodeFromJSRef(noderef);
		
		if (node == null)
			return -1;
			
		int oldId = node.Id;
		int newId = CurrentlyActiveScene.TheSceneManager.getUnusedSceneNodeId();						
			
		// clone		
		
		SceneNode cloned = node.createClone(node.Parent, oldId, newId);
		
		if (cloned != null)
		{
			cloned.Id = newId;
			CurrentlyActiveScene.TheSceneManager.replaceAllReferencedNodes(node, cloned);
			node.Parent.addChild(cloned);
			
			// also clone collision detection of the node in the world
			
			TriangleSelector selector = node.Selector;
			if (selector != null)
			{
				TriangleSelector newSelector = selector.createClone(cloned);
				if (newSelector != null)
				{
					// set to node

					cloned.Selector = newSelector;

					// also, copy into world

					if (CurrentlyActiveScene.TheSceneManager.CollisionWorld != null) 
						CurrentlyActiveScene.TheSceneManager.CollisionWorld.addSelector(newSelector);
				}
			}
		}
		
		return getJSRefFromSceneNode(cloned);
	}
	
	
	public int ccbGetActiveCamera()
	{
		if (CurrentlyActiveScene == null)
			return -1;
			
		SceneNode s = CurrentlyActiveScene.TheSceneManager.getActiveCamera();
			
		return getJSRefFromSceneNode(s);
	}		
	
	
	public void ccbSetActiveCamera(int noderef)
	{
		if (CurrentlyActiveScene == null)
			return;
			
		SceneNode node = getSceneNodeFromJSRef(noderef);
		CameraSceneNode cam = node instanceof CameraSceneNode ? (CameraSceneNode)node : null;
		if (cam != null)
			CurrentlyActiveScene.TheSceneManager.setActiveCamera(cam);
	}
	
	
	public int ccbGetChildSceneNode(int parent,int childidx)
	{
		SceneNode node = getSceneNodeFromJSRef(parent);
		if (node == null)
			return -1;
			
		if (childidx < 0 || childidx >= node.Children.size())
			return -1;

		SceneNode s = node.Children.get(childidx);
		return getJSRefFromSceneNode(s);
	}		
	
	
	public int ccbGetRootSceneNode()
	{
		if (CurrentlyActiveScene == null)
			return -1;
			
		SceneNode s = CurrentlyActiveScene.RootNode;
		return getJSRefFromSceneNode(s);
	}
	
	
	public int ccbGetSceneNodeChildCount(int noderef)
	{
		SceneNode node = getSceneNodeFromJSRef(noderef);
		if (node == null)
			return 0;
			
		return node.Children.size();
	}
	
	
	public int ccbGetSceneNodeFromName(String n)
	{
		if (CurrentlyActiveScene == null)
			return -1;
		
		SceneNode node = CurrentlyActiveScene.TheSceneManager.getSceneNodeFromName(n);
		
		return getJSRefFromSceneNode(node);
	}
	
	
	public void ccbRemoveSceneNode(int noderef)
	{
		SceneNode node = getSceneNodeFromJSRef(noderef);
		if (node == null)
			return;
			
		if (CurrentlyActiveScene == null)
			return;
			
		CurrentlyActiveScene.TheSceneManager.addToDeletionQueue(node, 0);
	}
	
	
	public void ccbSetSceneNodeParent(int noderef, int noderef2)
	{
		SceneNode node = getSceneNodeFromJSRef(noderef);
		if (node == null)
			return;
			
		SceneNode parent = getSceneNodeFromJSRef(noderef2);
		if (parent == null)
			return;
			
		if (CurrentlyActiveScene == null)
			return;
			
		if (node.Parent != null)
			node.Parent.removeChild(node);
			
		parent.addChild(node);
	}
	
	
	public int ccbGetSceneNodeMaterialCount(int noderef)
	{
		SceneNode node = getSceneNodeFromJSRef(noderef);
		if (node == null)
			return 0;
			
		return node.getMaterialCount();
	}
	
	
	public Object ccbGetSceneNodeMaterialProperty(int noderef,int matidx,String propName)
	{
		SceneNode node = getSceneNodeFromJSRef(noderef);
		if (node == null)
			return null;
			
		if (matidx < 0 || matidx >= node.getMaterialCount())
			return null;
							
		Material mat = node.getMaterial(matidx);
		if (mat == null)
			return null;
			
		if (propName.equals("Type"))
		{
			switch(mat.Type)
			{
			case 0: return "solid";
			case 2: return "lightmap";
			case 3: return "lightmap_add";
			case 4: return "lightmap_m2";
			case 5: return "lightmap_m4";
			case 11: return "reflection_2layer";
			case 12: return "trans_add";
			case 13: return "trans_alphach";
			case 16: return "trans_reflection_2layer";
			}	
		}
		else
		if (propName.equals("Texture1"))
			return (mat.Tex1 == null) ? "" : mat.Tex1.Name;
		else
		if (propName.equals("Texture2"))
			return (mat.Tex2 == null) ? "" : mat.Tex2.Name;
		else
		if (propName.equals("Lighting"))
			return mat.Lighting;
		else
		if (propName.equals("Backfaceculling"))
			return mat.Backfaceculling;
			
		return null;
	}
	
	
	public void ccbSetSceneNodeMaterialProperty(int noderef,int matidx,String propName, Object arg0)
	{
		SceneNode node = getSceneNodeFromJSRef(noderef);
		if (node == null)
			return;
			
		if (matidx < 0 || matidx >= node.getMaterialCount())
			return;
						
		Material mat = node.getMaterial(matidx);
		if (mat == null)
			return;
			
		if (arg0 == null)
			return;
		
		String paramAsString = "";
		FlaceTexture tex = null;
		int intParam = 0;
		
		if ((arg0 instanceof Integer))
			intParam = ((Integer)arg0).intValue();
		else
		if ((arg0 instanceof Number))
			intParam = (int)((Number)arg0).doubleValue();
		else
		if ((arg0 instanceof String))
			paramAsString = (String)arg0;
		else
		if ((arg0 instanceof Boolean))
			intParam = ((Boolean)arg0).booleanValue() ? 1 : 0;
		
	
		if (propName.equals("Type"))
		{
			// mat.Type = intParam;
			
			if (paramAsString.equals("solid"))
			{			
				mat.Type = 0;
				return;
			}
			else
			if (paramAsString.equals("lightmap") ||
			    paramAsString.equals("lightmap_add") ||
				paramAsString.equals("lightmap_m2") ||
				paramAsString.equals("lightmap_m4"))
			{
				mat.Type = 2;
				return;
			}
			else
			if (paramAsString.equals("reflection_2layer"))
			{			
				mat.Type = 11;
				return;
			}
			else
			if (paramAsString.equals("trans_add"))
			{			
				mat.Type = 12;
				return;
			}
			else
			if (paramAsString.equals("trans_alphach"))
			{			
				mat.Type = 13;
				return;
			}
			else
			if (paramAsString.equals("trans_reflection_2layer"))
			{			
				mat.Type = 16;
				return;
			}
		}
		else
		if (propName.equals("Texture1"))
		{
			if (paramAsString != null && TheTextureManager != null)
			{
				tex = TheTextureManager.getTextureFromName(paramAsString);
				if (tex != null)
					mat.Tex1 = tex; 
			}
		}
		else
		if (propName.equals("Texture2"))
		{
			if (paramAsString != null && TheTextureManager != null)
			{
				tex = TheTextureManager.getTextureFromName(paramAsString);
				if (tex != null)
					mat.Tex2 = tex; 
			}
		}
		else
		if (propName.equals("Lighting"))
			mat.Lighting = intParam != 0;
		else
		if (propName.equals("Backfaceculling"))
			mat.Backfaceculling = intParam != 0;
	}
	
	
	private Vect3dF getVectorFromJSObject(Object arg)
	{
		org.mozilla.javascript.NativeObject no = arg instanceof org.mozilla.javascript.NativeObject ? (org.mozilla.javascript.NativeObject)arg : null;
		
		if (no != null)
		{			
			if (no.containsKey("x"))
			{
				Vect3dF v = new Vect3dF();
				
				Object obj = no.get("x");
				if (obj != null && obj instanceof Number)
					v.X = (float)((Number)obj).doubleValue();
				
				if (no.containsKey("y"))
				{
					obj = no.get("y");
					if (obj != null && obj instanceof Number)
						v.Y = (float)((Number)obj).doubleValue();
				}
				
				if (no.containsKey("z"))
				{
					obj = no.get("z");
					if (obj != null && obj instanceof Number)
						v.Z = (float)((Number)obj).doubleValue();
				}
				
				return v;
			}
		}
		
		return null;
	}
	
	public void ccbSetSceneNodeProperty(int nodeid,String propName, Object arg0, Object arg1, Object arg2)
	{
		SceneNode node = getSceneNodeFromJSRef(nodeid);
		if (node == null)
			return;
		
		Object firstParam = arg0;	
		
		if (firstParam == null)
			return;
		
		double x = 0.0; 
		double y = 0.0; 
		double z = 0.0;
		
		// get vector if possible
		
		Vect3dF vFromJs = getVectorFromJSObject(firstParam);
		
		int argsAsColor = 0;
		if (arg0 != null && arg0 instanceof Integer)
			argsAsColor = ((Integer)firstParam).intValue();
		
		if (vFromJs != null)
		{
			x = vFromJs.X;
			y = vFromJs.Y;
			z = vFromJs.Z;
		}
		else
		if (arg0 != null && arg1 != null && arg2 != null)
		{
			Object p1 = arg0;
			if (p1 != null && p1 instanceof Number)
				x = ((Number)p1).doubleValue();
			
			p1 = arg1;
			if (p1 != null && p1 instanceof Number)
				y = ((Number)p1).doubleValue();
			
			p1 = arg2;
			if (p1 != null && p1 instanceof Number)
				z = ((Number)p1).doubleValue();
			
			argsAsColor = ColorTool.getClr(255, (int)Math.floor(x), (int)Math.floor(y), (int)Math.floor(z));
		}
				
		
		// temp variables
		CameraSceneNode cam = node instanceof CameraSceneNode ? (CameraSceneNode)node : null;
		FlaceAnimatedMeshSceneNode animnode = node instanceof FlaceAnimatedMeshSceneNode ? (FlaceAnimatedMeshSceneNode)node : null;
		FlaceLightSceneNode lightnode = node instanceof FlaceLightSceneNode ? (FlaceLightSceneNode)node : null;
		Flace2DOverlaySceneNode overlaynode = node instanceof Flace2DOverlaySceneNode ? (Flace2DOverlaySceneNode)node : null;
		
		// set property
		
		if (propName.equals( "Visible"))
		{				
			if (arg0 instanceof Boolean)
				node.Visible = (Boolean)firstParam;
			else
			if (arg0 instanceof Integer)
				node.Visible = ((Integer)firstParam).intValue() != 0;
		}			
		else
		if (propName.equals( "Position"))
		{				
			node.Pos.X = (float)x;
			node.Pos.Y = (float)y;
			node.Pos.Z = (float)z;
		}
		else
		if (propName.equals( "Rotation"))
		{				
			node.Rot.X = (float)x;
			node.Rot.Y = (float)y;
			node.Rot.Z = (float)z;
		}
		else
		if (propName.equals( "Scale"))
		{				
			node.Scale.X = (float)x;
			node.Scale.Y = (float)y;
			node.Scale.Z = (float)z;
		}
		else
		if (overlaynode != null)
		{
			setSceneNodePropertyFromOverlay(overlaynode, propName, firstParam, argsAsColor);
		}
		else
		if (propName.equals( "Target"))
		{				
			if (cam != null)
				cam.setTarget(new Vect3dF((float)x,(float)y,(float)z));
		}
		else
		if (propName.equals( "UpVector"))
		{				
			if (cam != null)
				cam.UpVector = new Vect3dF((float)x,(float)y,(float)z);
		}
		else
		if (propName.equals( "FieldOfView_Degrees"))
		{						
			if (cam != null && (arg0 instanceof Number))
				cam.setFov(Core.degToRad(((Number)arg0).floatValue()));
		}
		else
		if (propName.equals( "AspectRatio"))
		{				
			if (cam != null && (arg0 instanceof Number))
				cam.setAspectRatio(((Number)arg0).floatValue());
		}
		else
		if (propName.equals( "Animation"))
		{				
			if (animnode != null && (arg0 instanceof String))
				setSceneNodeAnimation(animnode, (String)arg0);
		}
		else
		if (propName.equals( "Looping"))
		{				
			if (animnode != null && (arg0 instanceof Boolean))
				animnode.setLoopMode(((Boolean)arg0).booleanValue());
			else
				if (animnode != null && (arg0 instanceof Integer))
					animnode.setLoopMode(((Integer)arg0).intValue() != 0);
		}
		else
		if (propName.equals( "FramesPerSecond"))
		{				
			if (animnode != null && (arg0 instanceof Number))
				animnode.setAnimationSpeed(((Number)arg0).floatValue() * 0.001f);
		}
		else
		if (propName.equals("AnimationBlending"))
		{				
			if (animnode != null)
				animnode.AnimationBlendingEnabled = ((Boolean)arg0).booleanValue();
		}
		else
		if (propName.equals("BlendTimeMs"))
		{				
			if (animnode != null)
				animnode.BlendTimeMs = ((Integer)arg0).intValue();
		}
		else
		if (propName.equals( "Radius"))
		{				
			if (lightnode != null && (arg0 instanceof Number))
				lightnode.LightData.radius = ((Number)arg0).floatValue();
		}
		else
		if (propName.equals("Color"))
		{				
			if (lightnode != null)
				lightnode.LightData.color = ColorTool.getColorF(argsAsColor);
		}
		else
		if (propName.equals("Direction"))
		{				
			if (lightnode != null)
			{
				lightnode.LightData.Direction = new Vect3dF((float)x,(float)y,(float)z);
				lightnode.LightData.Direction.normalize();
			}
		}
		else
		if (propName == "BackgroundColor" && node == CurrentlyActiveScene.RootNode )
		{				
			CurrentlyActiveScene.BackgroundColor = argsAsColor;
		}
		else
		if (propName == "AmbientLight" )
		{				
			CurrentlyActiveScene.RootNode.TheSceneManager.setAmbientLight(ColorTool.getColorF(argsAsColor));
		}
		else
		if (propName.equals("Name"))
		{
			if (arg0 instanceof String)
				node.Name = (String)arg0;
		}
	}
	
	
	private void setSceneNodePropertyFromOverlay( Flace2DOverlaySceneNode overlaynode, String propName, Object arg0, int argsAsColor )
	{
		Number arg0num = 0.0; 
		if (arg0 instanceof Number)
			arg0num = (Number)arg0;
			
		String arg0str = "";
		if (arg0 instanceof String)
			arg0str = (String)arg0;
		
		boolean boolValue = false;
			
		if (arg0 instanceof Boolean)
			boolValue = ((Boolean)(arg0)).booleanValue();
		else
		if (arg0num != null)
			boolValue = arg0num.intValue() != 0;
			
		
		if (propName.equals("Position Mode")) //    <- relative (percent) | absolute (pixels)
			overlaynode.SizeModeIsAbsolute = (arg0str != null && arg0str.equals("absolute (pixels)"));
		else
		if (propName.equals("Pos X (percent)") && (arg0num != null))
			overlaynode.PosRelativeX = arg0num.floatValue() / 100.0f; 
		if (propName.equals("Pos Y (percent)") && (arg0num != null))
			overlaynode.PosRelativeY = arg0num.floatValue() / 100.0f; 
		else
		if (propName.equals("Width (percent)") && (arg0num != null))
			overlaynode.SizeAbsoluteWidth = arg0num.intValue();
		else
		if (propName.equals("Height (percent)") && (arg0num != null))
			overlaynode.SizeAbsoluteHeight = arg0num.intValue();
		else
		if (propName.equals("Pos X (pixels)") && (arg0num != null))
			overlaynode.PosAbsoluteX = arg0num.intValue();
		else
		if (propName.equals("Pos Y (pixels)") && (arg0num != null))
			overlaynode.PosAbsoluteY = arg0num.intValue();
		else
		if (propName.equals("Width (pixels)") && (arg0num != null))
			overlaynode.SizeRelativeWidth = arg0num.floatValue() / 100.0f;
		else
		if (propName.equals("Height (pixels)") && (arg0num != null))
			overlaynode.SizeRelativeHeight = arg0num.floatValue() / 100.0f;
		else
		if (propName.equals("Alpha") && (arg0num != null))
			overlaynode.BackGroundColor = ((arg0num.intValue() & 0xff)<<24) | (overlaynode.BackGroundColor & 0x00ffffff);
		else
		if (propName.equals("Image"))
		{
			FlaceTexture tex = TheTextureManager.getTextureFromName(arg0str);
			overlaynode.Tex = tex;
		}
		else
		if (propName.equals("Background Color") && (arg0num != null))
			overlaynode.BackGroundColor = argsAsColor;
		else
		if (propName.equals("Draw Text") && (arg0num != null)) // (true/false)
			overlaynode.DrawText = boolValue;
		else
		if (propName.equals("TextColor") && (arg0num != null))
			overlaynode.TextColor = argsAsColor; 
		else
		if (propName.equals("Text") && arg0str != null)
			overlaynode.Text = arg0str;
	}		
	
	
	private void getSceneNodePropertyFromOverlay( Flace2DOverlaySceneNode overlaynode, String propName, jsretobj retobj )
	{
		if (propName.equals("Position Mode")) //    <- relative (percent) | absolute (pixels)
			retobj.setRetBool(overlaynode.SizeModeIsAbsolute);
		else
		if (propName.equals("Pos X (percent)"))
			retobj.setRetFloat(overlaynode.PosRelativeX * 100.0f);
		else
		if (propName.equals("Pos Y (percent)"))
			retobj.setRetFloat(overlaynode.PosRelativeY * 100.0f);
		else
		if (propName.equals("Width (percent)"))
			retobj.setRetFloat(overlaynode.SizeAbsoluteWidth);
		else
		if (propName.equals("Height (percent)"))
			retobj.setRetFloat(overlaynode.SizeAbsoluteHeight);
		else
		if (propName.equals("Pos X (pixels)"))
			retobj.setRetFloat(overlaynode.PosAbsoluteX);
		else
		if (propName.equals("Pos Y (pixels)"))
			retobj.setRetFloat(overlaynode.PosAbsoluteY);
		else
		if (propName.equals("Width (pixels)"))
			retobj.setRetFloat(overlaynode.SizeRelativeWidth * 100.0f);
		else
		if (propName.equals("Height (pixels)"))
			retobj.setRetFloat(overlaynode.SizeRelativeHeight * 100.0f);
		else
		if (propName.equals("Alpha"))
			retobj.setRetFloat((float)ColorTool.getAlpha(overlaynode.BackGroundColor));
		else
		if (propName.equals("Image"))
			retobj.setRetString((overlaynode.Tex != null) ? overlaynode.Tex.Name : null);
		else
		if (propName.equals("Background Color"))
			retobj.setRetFloat(overlaynode.BackGroundColor);
		else
		if (propName.equals("Draw Text")) // (true/false)
			retobj.setRetBool(overlaynode.DrawText);
		else
		if (propName.equals("TextColor"))
			retobj.setRetFloat(overlaynode.TextColor);
		else
		if (propName.equals("Text"))
			retobj.setRetString(overlaynode.Text);
	}		
	
			
	public Object ccbGetSceneNodePropertyImpl(int nodeid,String propname)
	{
		SceneNode node = getSceneNodeFromJSRef(nodeid);
		if (node == null)
			return null;
		
		jsretobj ret = new jsretobj();
					
		CameraSceneNode cam = node instanceof CameraSceneNode ? (CameraSceneNode)node : null;
		FlaceAnimatedMeshSceneNode animnode = node instanceof FlaceAnimatedMeshSceneNode ? (FlaceAnimatedMeshSceneNode)node : null;
		FlaceLightSceneNode lightnode = node instanceof FlaceLightSceneNode ? (FlaceLightSceneNode)node : null; 
		Flace2DOverlaySceneNode overlaynode = node instanceof Flace2DOverlaySceneNode ? (Flace2DOverlaySceneNode)node : null;
		
		if (propname.equals("Visible"))
			ret.setRetBool(node.Visible);
		else
		if (propname.equals( "Position"))
			ret.setRetVect(new jsretvector3d(node.Pos.X, node.Pos.Y, node.Pos.Z));
		else
		if (propname.equals( "PositionAbs"))
		{
			Vect3dF retabspos = node.getAbsolutePosition();
			ret.setRetVect(new jsretvector3d(retabspos.X, retabspos.Y, retabspos.Z));
		}
		else
		if (propname.equals( "Rotation"))
			ret.setRetVect(new jsretvector3d(node.Rot.X, node.Rot.Y, node.Rot.Z));
		else
		if (propname.equals( "Scale"))
			ret.setRetVect(new jsretvector3d(node.Scale.X, node.Scale.Y, node.Scale.Z));
		else
		if (overlaynode != null)
		{
			getSceneNodePropertyFromOverlay(overlaynode, propname, ret);
		}
		else
		if (propname.equals( "Target"))
			ret.setRetVect(new jsretvector3d(cam.Target.X, cam.Target.Y, cam.Target.Z));
		else
		if (propname.equals( "UpVector"))
		{
			if (cam != null)
				ret.setRetVect(new jsretvector3d(cam.UpVector.X, cam.UpVector.Y, cam.UpVector.Z));
		}
		else
		if (propname.equals( "FieldOfView_Degrees"))
		{
			if (cam != null)
				ret.setRetFloat(Core.radToDeg(cam.Fovy));
		}
		else
		if (propname.equals( "AspectRatio"))
		{
			if (cam != null)
				ret.setRetFloat(cam.Aspect);
		}
		else
		if (propname.equals( "Animation"))
			ret.setRetString(""); // not implemented yet
		else
		if (propname.equals( "Looping"))
		{
			if (animnode != null)
				ret.setRetBool(animnode.Looping); 
		}
		else
		if (propname.equals( "FramesPerSecond"))
		{
			if (animnode != null)
				ret.setRetFloat(animnode.FramesPerSecond * 1000.0f);
		}
		else
		if (propname.equals("AnimationBlending"))
		{				
			if (animnode != null)
				ret.setRetBool(animnode.AnimationBlendingEnabled);
		}
		else
		if (propname.equals("BlendTimeMs"))
		{				
			if (animnode != null)
				ret.setRetFloat(animnode.BlendTimeMs);
		}
		else
		if (propname.equals( "Radius"))
		{
			if (lightnode != null)
				ret.setRetFloat(lightnode.LightData.radius);
		}
		else
		if (propname.equals("Name"))
		{
			ret.setRetString(node.Name);
		}
		else
		if (propname.equals("Type"))
		{
			ret.setRetString(node.getTypeAsString());
		}
		else
			return null;
		
		return ret;
	}
	
	
	public void ccbSetSceneNodePositionWithoutCollision(int nodeid, float x, float y, float z)
	{
		SceneNode node = getSceneNodeFromJSRef(nodeid);
		if (node == null)
			return;
			
		node.Pos.X = x;
		node.Pos.Y = y;
		node.Pos.Z = z;
			
		AnimatorCollisionResponse a = (AnimatorCollisionResponse)node.findAnimator(AnimatorCollisionResponse.class);
		
		if (a != null)
			a.reset();				
	}
	
		
	
	public void ccbDrawColoredRectangle(int c,int x,int y,int x2,int y2)
	{
		if (!IsInDrawCallback || TheRenderer == null)
			return;
			
		TheRenderer.draw2DRectangle(x, y, x2-x, y2-y, c, true);
	}
	
	
	public void ccbDrawTextureRectangle(int f,int x,int y,int x2,int y2)
	{
		if (!IsInDrawCallback || TheRenderer == null)
			return;
			
		// TODO: implement
		TheRenderer.draw2DRectangle(x, y, x2-x, y2-y, 0xff000000, true);
	}
	
	
	public void ccbDrawTextureRectangleWithAlpha(int f,int x,int y,int x2,int y2)
	{
		if (!IsInDrawCallback || TheRenderer == null)
			return;
			
		// TODO: implement
		TheRenderer.draw2DRectangle(x, y, x2-x, y2-y, 0xff000000, true);
	}		
	
	
	public Object ccbGet3DPosFrom2DPosImpl(double x,double y)
	{
		Vect3dF ret = SceneCollisionManager.get3DPositionFrom2DPosition(TheDisplayEngine.getRenderer(), x,y);
		if (ret == null)
			return null;
			
		jsretobj reto = new jsretobj();
		reto.setRetVect(new jsretvector3d(ret.X, ret.Y, ret.Z));
		return reto;
	}
	
	
	public jsretvector3d ccbGet2DPosFrom3DPos(float x, float y, float z)
	{
		Vect2dF ret = TheDisplayEngine.getRenderer().get2DPosFrom3DPos(new Vect3dF(x,y,z));
		if (ret == null)
			return null;
				
		return new jsretvector3d(ret.X, ret.Y, 0.0);
	}
	
	
	public Object ccbGetCollisionPointOfWorldWithLineImpl(double startX,double startY,double startZ,double endX,double endY,double endZ)
	{
		if (CurrentlyActiveScene == null)
			return null;
		
		FlaceScene s = CurrentlyActiveScene; 
		
		TriangleSelector triangleSelector = s.TheSceneManager.CollisionWorld;
		if (triangleSelector == null)
			return null;
			
		Vect3dF ret = SceneCollisionManager.getCollisionPointOfWorldWithLine(triangleSelector, 
			new Vect3dF((float)startX, (float)startY, (float)startZ), 
			new Vect3dF((float)endX, (float)endY, (float)endZ),
			true, true);
			
		if (ret != null)
		{		
			jsretobj reto = new jsretobj();
			reto.setRetVect(new jsretvector3d(ret.X, ret.Y, ret.Z));
			return reto;
		}
		
		return null;
	}
	
	public boolean ccbDoesLineCollideWithBoundingBoxOfSceneNode(int nodeRef,double startX,double startY,double startZ,double endX,double endY,double endZ)
	{
		SceneNode s = getSceneNodeFromJSRef(nodeRef);
		if (s == null)
			return false;
			
		if (s.AbsoluteTransformation == null)
			return false;
			
		Vect3dF lineStart = new Vect3dF((float)startX, (float)startY, (float)startZ);
		Vect3dF lineEnd = new Vect3dF((float)endX, (float)endY, (float)endZ);
			
		return s.getTransformedBoundingBox().intersectsWithLine(lineStart, lineEnd);
	}
	
	
	public void ccbEndProgram()
	{
		// not possible
	}
	
	public String ccbLoadTexture(String name)
	{
		return name;
	}
	
	public int ccbGetMousePosX()
	{
		if (TheDisplayEngine != null)
			return TheDisplayEngine.getMouseX();
			
		return 0;
	}
	
	public int ccbGetMousePosY()
	{
		if (TheDisplayEngine != null)
			return TheDisplayEngine.getMouseY();
			
		return 0;
	}
	
	public int ccbGetScreenWidth()
	{
		if (TheDisplayEngine != null)
			return TheDisplayEngine.getFrameRectWidth();
			
		return 0;
	}
	
	public int ccbGetScreenHeight()
	{
		if (TheDisplayEngine != null)
			return TheDisplayEngine.getFrameRectHeight();
			
		return 0;
	}
	
	public void ccbSetCloseOnEscapePressed()
	{
		// not used
	}
	
	public void ccbSetCursorVisible()
	{
		// not used
	}
	
	public boolean ccbSwitchToScene(String name)
	{
		if (TheDisplayEngine.gotoScene(name, false))
			return true;
			
		return false;
	}
	
	public void ccbPlaySound(String name)
	{
		if (TheSoundManager == null)
			return;
			
		SoundRef snd = TheSoundManager.getSoundFromName(name);
		if (snd != null)
			TheSoundManager.play2D(snd, false);
	}
	
	public void ccbStopSound(String name)
	{
		if (TheSoundManager == null)
			return;
			
		SoundRef snd = TheSoundManager.getSoundFromName(name);
		if (snd != null)
			TheSoundManager.stopSound(snd);
	}
	
	public Object ccbGetCopperCubeVariable(String varname)
	{
		FlaceScene activescene = CurrentlyActiveScene; 
		SceneManager smgr = null;
		if (activescene != null)
			smgr = activescene.TheSceneManager;
			
		FlaceVariable var1 = FlaceVariable.getVariable(varname, false, smgr);
				
		if (var1 == null)
			return null;
			
		if (var1.isString())
			return var1.getValueAsString();
			
		if (var1.isInt())
			return var1.getValueAsInt();
			
		if (var1.isFloat())
			return var1.getValueAsFloat();
			
		return null;
	}
	
	public void ccbSetCopperCubeVariable(String varname, Object value)
	{
		FlaceScene activescene = CurrentlyActiveScene;
		SceneManager smgr = null;
		if (activescene != null)
			smgr = activescene.TheSceneManager;
					
		FlaceVariable var1 = FlaceVariable.getVariable(varname, true, smgr);
		if (var1 == null)
			return;
			
						
		if (value instanceof Double)
			var1.setValueAsFloat(((Double)value).floatValue());
		else
		if (value != null)
			var1.setValueAsString(value.toString());
			
		// also, save if it was a temporary variable
		FlaceVariable.saveContentOfPotentialTemporaryVariableIntoSource(var1, smgr);
	}
	
	
	public Object ccbReadFileContent(String filename)
	{
		// not possible
		return null;
	}
	
	public void ccbWriteFileContent(String filename, Object content)
	{
		// not possible
	}
	
	public String ccbGetPlatform()
	{
		return "android";
	}
	

	public void ccbCleanMemory()
	{
		Renderer r = TheDisplayEngine.getRenderer();
		if (r != null)
			r.cleanMemory();
	}
	
	public void ccbInvokeAction(int actionid, Object currentNoderef)
	{
		if (CurrentlyActiveScene == null)
			return;
		
		SceneNode s = null;
		
		if (currentNoderef != null && currentNoderef instanceof Number)
		{
			Number p1 = (Number)currentNoderef;
			s = getSceneNodeFromJSRef(p1.intValue());
		}
		
		if (s == null)
			s = CurrentlyActiveScene.RootNode;
			
		if (actionid >= 0 && actionid < StoredExtensionScriptActionHandlers.size())
		{
			ActionHandler a = StoredExtensionScriptActionHandlers.get(actionid);
			if (a != null)
				a.execute(s);
		}
	}
	
	public void print(String s)
	{
		System.out.println(s);
	}
	
	public void system(String s)
	{
		// not used
	}
	
	public void ccbInternalSetRegisteredFunctionCount(int cnt)
	{
		FrameEventFunctionsRegistered = cnt;
	}
	
	public void ccbRegisterBehaviorEventReceiver(boolean bForMouse,boolean bForKeyboard)
	{
		if (CurrentlyRunningExtensionScriptAnimator != null)
		{
			CurrentlyRunningExtensionScriptAnimator.setAcceptsEvents(bForMouse, bForKeyboard);
		}
	}		
	
	private void setSceneNodeAnimation(FlaceAnimatedMeshSceneNode animatedMesh,String AnimName)
	{
		SkinnedMesh smesh = (SkinnedMesh)animatedMesh.Mesh;		
		if (smesh == null)
			return;
		
		NamedAnimationRange range = smesh.getNamedAnimationRangeByName(AnimName);
			
		if (range != null)
		{
			animatedMesh.setFrameLoop((int)range.Begin, (int)range.End);
			if (range.FPS != 0)
				animatedMesh.setAnimationSpeed(range.FPS);
		}
		else
		if (AnimName != null)
		{
			// set 'all' or 'none' animation
			
			String lwrAnimName = AnimName.toLowerCase();
			if (lwrAnimName == "all")
			{
				animatedMesh.setFrameLoop(0, smesh.getFrameCount());
			}
			else
			if (lwrAnimName == "none")
			{
				animatedMesh.setFrameLoop(0, 0);
			}
		}
	}
	
	public int ccbDoHTTPRequestImpl(String url)
	{
		++LastHTTPRequestID;
		int httpid = LastHTTPRequestID;
		
		HTTPRequestConnectionThread t = new HTTPRequestConnectionThread(httpid, this);
		
		RunningRequests.add(t);
		
		t.execute(url);		
		
		return httpid;
	}
	
	public void ccbSetPhysicsVelocity(int nodeid, double x, double y, double z)
	{
		// not implemented
	}
	
	public void ccbUpdatePhysicsGeometry()
	{
		// not implemented
	}
	
	
	public void ccbSetShaderConstant(int type, String name, double x, double y, double z, double w)
	{
		// not implemented
	}
	
	public int ccbCreateMaterial(String shader1, String shader2, int baseMat, Object callback)
	{
		// not implemented
		return -1;
	}
	
	public void ccbAICommand(int nodeid, String command, Object param)
	{
		SceneNode node = getSceneNodeFromJSRef(nodeid);
		if (node == null)
			return;
			
		AnimatorGameAI gameai = (AnimatorGameAI)node.findAnimator(AnimatorGameAI.class);
		if (gameai == null)
			return;
			
		if (command.equals("cancel"))
			gameai.aiCommandCancel(node);
		else
		if (command.equals("moveto"))
		{
			Vect3dF vFromJs = getVectorFromJSObject(param);
			if (vFromJs != null)
			{				
				gameai.moveToTarget(node, vFromJs, node.getAbsolutePosition(), FlaceTimer.getTime());
			}			
		}
		else
		if (command.equals("attack"))
		{
			int targetid = -1;
			
			if ((param instanceof Integer))
				targetid = ((Integer)param).intValue();
			else
			if ((param instanceof Double))
				targetid = ((Double)param).intValue();			
			
			if (targetid != -1)
			{
				SceneNode target = getSceneNodeFromJSRef(targetid);
				if (target != null)
					gameai.attackTarget(node, target, target.getAbsolutePosition(), node.getAbsolutePosition(), FlaceTimer.getTime());
			}
		}
	}
	
	
	public int ccbGetCurrentNode()
	{		
		SceneNode node = currentNode;
		
		return getJSRefFromSceneNode(node);
	}
	
	
	public void ccbCancelHTTPRequest(int id)
	{
		String strExecute = "ccbInternalCallFrameEventFunctions(";
		strExecute += id;
		strExecute += ", \"\");";
		
		for (int i=0; i<RunningRequests.size(); ++i)
		{
			HTTPRequestConnectionThread r = RunningRequests.get(i);
			if (r.ID == id)
			{
				try
				{
					r.cancel(true);
				}
				catch(Exception e)
				{
					
				}
				
				RunningRequests.remove(i);
				break;
			}
		}
		
		executeCode(strExecute, "cancelHTTPRequest");
	}
	
	private void removeRunningRequestWithId(int id)
	{
		for (int i=0; i<RunningRequests.size(); ++i)
		{
			HTTPRequestConnectionThread r = RunningRequests.get(i);
			if (r.ID == id)
			{
				RunningRequests.remove(i);
				break;
			}
		}
	}
	
	public void doCallbacksAfterRequestFinished(int id, String data)
	{	
		removeRunningRequestWithId(id);
		exeucteFunctionWithIntAndStringParam("ccbDoHTTPRequestFinishImpl", id, data);
	}
	
	
	private class HTTPRequestConnectionThread extends AsyncTask<String, Void, String>
	{
		public StringBuffer strResponse;
		public int ID;
		ScriptingInterface TheScriptingInterface;
		
		public HTTPRequestConnectionThread(int id, ScriptingInterface si)
		{
			ID = id;
			TheScriptingInterface = si;
			strResponse = new StringBuffer();
		}
		
		@Override
        protected String doInBackground(String... strings) 
		{
			request(strings[0]);
			return "";			
		}
		
		public boolean request(String strUrl)
		{
			// build URL
			
			URL url = null;
			
			try
			{
				url = new URL(strUrl);
			}
			catch(Exception e)
			{
				// malformatted url
				return false;
			}
			
			
			// connect 
			
			HttpURLConnection urlConnection = null;
			
			try
			{
				urlConnection = (HttpURLConnection) url.openConnection();
			}
			catch(Exception e)
			{
				// io exception when opening connection
				return false;
			}
			
			
			// read
			
			try 
			{
				urlConnection.setChunkedStreamingMode(0);

				BufferedReader reader = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
				
				String line;
				while ((line = reader.readLine()) != null) 
				{
					if (this.isCancelled())
						break;
					
					if (strResponse.length() != 0)
						strResponse.append("\n");
					
					strResponse.append(line);
		        };
			}
			catch(Exception e)
			{
				
			}
			
			
			// disconnect
		 
			try 
			{
				if (urlConnection != null)
					urlConnection.disconnect();
			}
			catch(Exception e)
			{
				
			}
			
			return true;
		}
		
		// onPostExecute displays the results of the AsyncTask.
        @Override
        protected void onPostExecute(String result) 
        {
        	TheScriptingInterface.doCallbacksAfterRequestFinished(this.ID, this.strResponse.toString());
        }
	} // end class HTTPRequestConnectionThread
	
}

