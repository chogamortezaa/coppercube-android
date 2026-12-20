package com.ambiera.coppercubeplayer;

import java.util.ArrayList;

	
public class ActionExtensionScript extends Action
{
	// settings
	public String JsClassName;
	public ArrayList<ExtensionScriptProperty> Properties;
	
	
	public ActionExtensionScript()
	{			
		Properties = new ArrayList<ExtensionScriptProperty>();
	}		

	
	public void execute(SceneNode currentNode,SceneManager sceneManager)
	{
		if (JsClassName == null || JsClassName.length() == 0 || currentNode == null)
			return;
			
		ScriptingInterface engine = ScriptingInterface.getScriptingInterface();
		String executeCode = "";
		
		// need to initialize script

		// call something to register in global scriptCache:
		// call something to register in global scriptCache:
		// _ccbScriptTmp = new action_MakeInvisible();
					
		executeCode = "_ccbScriptTmp = new ";
		executeCode += JsClassName;
		executeCode += "();";
			
		engine.executeCode(executeCode, JsClassName + "_init");
			
		// also, we need to init the instance with the properties the user set for this extension
		// like here:
		// _ccbScriptTmp.PropName = 23;

		String objPrefix = "_ccbScriptTmp.";

		executeCode = "try { ";
		executeCode += ExtensionScriptProperty.generateInitJavaScriptCode(objPrefix, Properties);
		executeCode += "} catch(e) { }";

		engine.executeCode(executeCode, JsClassName + "_init2");	

		// run script like this:
		// _ccbScriptTmp.execute(ccbGetSceneNodeFromId(currentNodeId));
		
		executeCode = "try { _ccbScriptTmp.execute(ccbGetSceneNodeFromId(";
		executeCode += currentNode.Id;
		executeCode += ")); } catch(e) { }";

		engine.executeCode(executeCode, JsClassName);				
	}	
		
	 public Action createClone(int oldNodeId,int newNodeId)
	{
		ActionExtensionScript a = new ActionExtensionScript();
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
}

