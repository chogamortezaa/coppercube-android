package com.ambiera.coppercubeplayer;

import java.util.ArrayList;
 
public class ExtensionScriptProperty 
{
	public int Type;
	public String Name;
	
	public String StringValue;
	public Vect3dF VectorValue;
	public double FloatValue;
	public int IntValue;
	public ActionHandler ActionHandlerValue;
	public FlaceTexture TextureValue;
	
	public ExtensionScriptProperty createClone(int oldNodeId,int newNodeId)
	{
		ExtensionScriptProperty c = new ExtensionScriptProperty();
		
		c.Type = Type;
		c.Name = Name;
		
		c.StringValue = StringValue;
		c.VectorValue = (VectorValue != null) ? VectorValue.clone() : null;
		c.FloatValue = FloatValue;
		c.IntValue = IntValue;
		
		if (ActionHandlerValue != null)
			c.ActionHandlerValue = ActionHandlerValue.createClone(oldNodeId, newNodeId);
			
		c.TextureValue = TextureValue;
		
		return c;
	}
	
	private static String stringReplace(String source,String find,String replacement) 
	{
		return source.replace(find, replacement);
	}
	
	public static String generateInitJavaScriptCode(String objPrefix,ArrayList<ExtensionScriptProperty> properties)
	{
		String executeCode = "";

		for (int i=0; i<properties.size(); ++i)
		{
			ExtensionScriptProperty prop = properties.get(i);
			if (prop == null)
				continue;

			executeCode += objPrefix;
			executeCode += prop.Name;
			executeCode += " = ";

			switch(prop.Type)
			{
			case 1: //irr::scene::EESAT_FLOAT:
				executeCode += prop.FloatValue;
				executeCode += "; ";
				break;
			case 2: //irr::scene::EESAT_STRING:
				{
					executeCode += "\"";
					String escapedString = stringReplace(prop.StringValue, "\"", "\\" + "\""); // last one is same as "\\\"", or \" in short, but irrfuscator cannot handle it.
					executeCode += escapedString;
					executeCode += "\"; ";
				}
				break;
			case 3: //irr::scene::EESAT_BOOL:
				executeCode += (prop.IntValue != 0) ? "true" : "false";
				executeCode += "; ";
				break;
			case 6: //irr::scene::EESAT_VECTOR3D:
				executeCode += "new vector3d(";
				executeCode += prop.VectorValue.X;
				executeCode += ", ";
				executeCode += prop.VectorValue.Y;
				executeCode += ", ";
				executeCode += prop.VectorValue.Z;
				executeCode += "); ";
				break;
			case 7: //irr::scene::EESAT_TEXTURE:
				executeCode += "\"";
				executeCode += (prop.TextureValue != null) ? prop.TextureValue.Name : "";
				executeCode += "\"; ";
				break;
			case 8: //irr::scene::EESAT_SCENE_NODE_ID:
				executeCode += "ccbGetSceneNodeFromId(";
				executeCode += prop.IntValue;
				executeCode += "); ";
				break;
			case 9: //irr::scene::EESAT_ACTION_REFERENCE:
				{
					int id = ScriptingInterface.getScriptingInterface().registerExtensionScriptActionHandler(prop.ActionHandlerValue);
					
					executeCode += id;
					executeCode += "; ";
				}
				break;
			case 0: //irr::scene::EESAT_INT:
			case 5: //irr::scene::EESAT_COLOR:
			case 4: //irr::scene::EESAT_ENUM:
			default:
				executeCode += prop.IntValue;
				executeCode += "; ";
				break;
			}
		}

		return executeCode;
	}
}

