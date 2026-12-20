package com.ambiera.coppercubeplayer;
		
public class ActionExecuteJavaScript extends Action
{
	public String JScript;
		
	public ActionExecuteJavaScript()
	{			
	}	
	
	public Action createClone(int oldNodeId, int newNodeId)
	{
		ActionExecuteJavaScript a = new ActionExecuteJavaScript();
		a.JScript = JScript;
		return a;
	}
	
	public void execute(SceneNode currentNode,SceneManager sceneManager)
	{
		if (JScript != null && JScript != "")
		{
			try
			{
				ScriptingInterface engine = ScriptingInterface.getScriptingInterface();
				engine.currentNode = currentNode;
				
				engine.executeCode(JScript, "jscript_Action");
				
				engine.currentNode = null;
			}
			catch(Exception e)
			{
				Debug.print("Error calling javascript " + e);
			}
		}
	}
}

