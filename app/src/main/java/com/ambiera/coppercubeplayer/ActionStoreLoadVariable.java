package com.ambiera.coppercubeplayer;

import android.content.SharedPreferences;

//import android.content.SharedPreferences;
	
public class ActionStoreLoadVariable extends Action
{
	public boolean Load;
	public String VariableName;
		
	public ActionStoreLoadVariable()
	{			
	}		
	
	public Action createClone(int oldNodeId, int newNodeId)
	{
		ActionStoreLoadVariable a = new ActionStoreLoadVariable();
		a.Load = Load;
		a.VariableName = VariableName;
		return a;
	}
	
	public void execute(SceneNode currentNode,SceneManager sceneManager)
	{
		if (VariableName == null || VariableName == "")
			return;
			
		FlaceVariable var1 = FlaceVariable.getVariable(VariableName, Load, sceneManager);
		if (var1 != null)
		{
			try
			{								
				if (Load)
				{
					// load
					
					SharedPreferences prefs = CopperCubePlayerActivity.lastActitivy.getPreferences(android.content.Context.MODE_PRIVATE);
					
					String varstr = prefs.getString(var1.getName(), "");
					if (varstr != null)
						var1.setValueAsString(varstr);
				}
				else
				{
					// save
					
					SharedPreferences settings = CopperCubePlayerActivity.lastActitivy.getPreferences(android.content.Context.MODE_PRIVATE); //getSharedPreferences(PREFS_NAME, 0);
	        		SharedPreferences.Editor editor = settings.edit();
						        		
	        		String valueAsString = var1.getValueAsString();

					editor.putString(var1.getName(), valueAsString);
					
					editor.commit();
				}
			}
			catch(Exception e)
			{
				Debug.print("error loading/saving data " + e);
			}
		}
	}
}

