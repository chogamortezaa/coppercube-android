package com.ambiera.coppercubeplayer;

import java.util.ArrayList;

	
public class AnimatorExtensionScript extends Animator
{
	// settings
	public String JsClassName;
	public ArrayList<ExtensionScriptProperty> Properties;
	
	// runtime
	private int ScriptIndex;
	private boolean bAcceptsMouseEvents;
	private boolean bAcceptsKeyboardEvents;		
	private boolean bIsAttachedToCamera;
	
	protected SceneManager SMGr;
	
	public AnimatorExtensionScript(SceneManager theSceneManager)
	{			
		Properties = new ArrayList<ExtensionScriptProperty>();
		bAcceptsMouseEvents = false;
		bAcceptsKeyboardEvents = false;
		ScriptIndex = -1;
		bIsAttachedToCamera = false;
		SMGr = theSceneManager;

	}		
	
	public void setAcceptsEvents(boolean bForMouse,boolean bForKeyboard)
	{		
		bAcceptsMouseEvents = bForMouse;
		bAcceptsKeyboardEvents = bForKeyboard;
		
		if (!bIsAttachedToCamera && SMGr != null)
			SMGr.registerSceneNodeAnimatorForEvents(this, false);
	}
	
	public boolean animateNode(SceneNode n,int timeMs)
	{
		if (n == null)
			return false;
			
		if (JsClassName == null || JsClassName.length() == 0)
			return false;
			
		ScriptingInterface engine = ScriptingInterface.getScriptingInterface();
		String executeCode = "";
		
		engine.setCurrentlyRunningExtensionScriptAnimator(this);
		
		if (ScriptIndex == -1)
		{
			// need to initialize script

			// call something to register in global scriptCache:
			// if (typeof _ccbScriptCache == 'undefined') _ccbScriptCache = new Array();
			// _ccbScriptCache[0] = new behavior_MoveForward();
			
			ScriptIndex = engine.getUniqueCounterID();				
			
			executeCode += "if (typeof _ccbScriptCache == 'undefined') _ccbScriptCache = new Array(); ";
			executeCode += "_ccbScriptCache[";
			executeCode += ScriptIndex;					
			executeCode += "] = new ";
			executeCode += JsClassName;
			executeCode += "();";
			
			engine.executeCode(executeCode, JsClassName + "_init0");
			
			// also, we need to init the instance with the properties the user set for this extension
			// like here:
			// _ccbScriptCache[0].PropName = 23;

			String objPrefix = "_ccbScriptCache[";
			objPrefix += ScriptIndex;					
			objPrefix += "].";

			executeCode = "try {";
			executeCode += ExtensionScriptProperty.generateInitJavaScriptCode(objPrefix, Properties);
			executeCode += "} catch(e) { }";

			engine.executeCode(executeCode, JsClassName + "_init1");	

			// and lastly, we need to register for getting events if the script has this feature

			boolean bNodeIsCamera = false;
			
			FlaceCameraSceneNode fcam =  n instanceof FlaceCameraSceneNode ? (FlaceCameraSceneNode)n : null;
			if (fcam != null)
				bNodeIsCamera = true;

			bIsAttachedToCamera = bNodeIsCamera;	

			// call something like
			// try { 
			//   ccbRegisterBehaviorEventReceiver(typeof _ccbScriptCache[0].onMouseEvent != 'undefined',
			//          typeof _ccbScriptCache[0].onKeyEvent != 'undefined'); 
			// } catch(e) {}
			
			executeCode = "try { ccbRegisterBehaviorEventReceiver(typeof ";
			executeCode += objPrefix;
			executeCode += "onMouseEvent != 'undefined', typeof ";
			executeCode += objPrefix;
			executeCode += "onKeyEvent != 'undefined'); } catch(e) { }";

			engine.executeCode(executeCode, JsClassName + "_register");				
		}
		
		if (ScriptIndex != -1)
		{
			// run script like this:
			// _ccbScriptCache[0].onAnimate(ccbGetSceneNodeFromId(thescenenodeid), timeMs);

			executeCode = "try {  _ccbScriptCache[";
			executeCode += ScriptIndex;					
			executeCode += "].onAnimate(ccbGetSceneNodeFromId(";
			executeCode += n.Id;
			executeCode += "), ";
			executeCode += timeMs;
			executeCode += "); } catch(e) { print('Error running animator: ' + e); }";
			
			engine.executeCode(executeCode, JsClassName);
		}
		
		engine.setCurrentlyRunningExtensionScriptAnimator(null);

		return true;
	}	
		
	
	 public Animator createClone(SceneNode node,SceneManager newManager,int oldNodeId,int newNodeId)
	{
		AnimatorExtensionScript a = new AnimatorExtensionScript(newManager);
		a.JsClassName = JsClassName;
		
		for (int i=0; i<Properties.size(); ++i)
		{
			ExtensionScriptProperty prop = Properties.get(i);
			
			if (prop != null)
				a.Properties.add(prop.createClone(oldNodeId, newNodeId));
			else
				a.Properties.add(null);
		}			
	
		return a;
	}
	
	
	 public Action findAction(Class<?> c)
	{
		for (int i=0; i<Properties.size(); ++i)
		{
			ExtensionScriptProperty prop = Properties.get(i);
			
			if (prop != null && prop.Type == 9 && prop.ActionHandlerValue != null)
			{
				Action a = prop.ActionHandlerValue.findAction(c);
				if (a != null)
					return a;
			}
		}
			
		return null;
	}

	private void sendMouseEvent(int mouseEvtId, int delta)
	{
		if (bAcceptsMouseEvents)
		{
			String str = "_ccbScriptCache[";
			str += this.ScriptIndex;
			str += "].onMouseEvent(";
			str += mouseEvtId;
			str += ",";
			str += delta;
			str += ");";
			
			ScriptingInterface.getScriptingInterface().executeCode(str, JsClassName + "_onmouse");
		}
	}
	
	private void sendKeyEvent(int keycode,boolean pressed)
	{
		if (bAcceptsKeyboardEvents)
		{
			String str = "_ccbScriptCache[";
			str += this.ScriptIndex;
			str += "].onKeyEvent(";
			str += keycode;
			str += ", ";
			str += pressed ? "true);" : "false);";

			ScriptingInterface.getScriptingInterface().executeCode(str, JsClassName + "_onkey");
		}
	}
	
	public boolean onMouseDown(int x, int y, int key, int pointerid) 
	{	
		sendMouseEvent(3,0);
		return false;
	}		
	 
	public void onMouseWheel(int delta) 
	{
		 sendMouseEvent(1, delta);
	}
	
	public boolean onMouseUp(int x, int y, int key, int pointerid) 
	{
		sendMouseEvent(2,0);
		return false;
	}
	
	public boolean onMouseMove(int x, int y, int pointerid)
	{
		sendMouseEvent(0,0);
		return false;
	}
	
	public void onKeyDown(char key)
	{
		sendKeyEvent(key, true);
	}
	
	public void onKeyUp(char key)
	{
		sendKeyEvent(key, false);
	}
	
}

