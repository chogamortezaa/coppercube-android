package com.ambiera.coppercubeplayer;

import java.text.DecimalFormat;
import java.util.ArrayList;


		
    public class FlaceVariable
	{
		private static ArrayList<FlaceVariable> VariableContainer = new ArrayList<FlaceVariable>(); // static container holding all variables
		
		private String Name;		
		private String StringValue;
		private int ActiveValueType; // 0=string, 1=int, 2=float
		private int IntValue;
		private float FloatValue;
		
		public static ArrayList<FlaceVariable> getVariableContainer()
		{
			return VariableContainer;
		}
		
		public static FlaceVariable getVariable(String n)
		{
			return getVariable(n, false, null);
		}
		
		public static FlaceVariable getVariable(String n, boolean createIfNotExisting)
		{
			return getVariable(n, createIfNotExisting, null);
		}
		
		public static FlaceVariable getVariable(String n, boolean createIfNotExisting,SceneManager scenemanager)
		{
			if (n == null)
				return null;
							
			String toFind = n.toLowerCase();
			ArrayList<FlaceVariable> ar = getVariableContainer();
			
			for (int i=0; i<ar.size(); ++i)
			{
				FlaceVariable v = ar.get(i);
				if (v != null && v.getName().toLowerCase().equals(toFind))
					return v;
			}
			
			// for temporary virtual variables like "#player.health", create one now
			FlaceVariable tmpvar = createTemporaryVariableIfPossible(n, scenemanager);
			if (tmpvar != null)
				return tmpvar;
			
			// not found, so create new
			if (createIfNotExisting)
			{
				FlaceVariable nv = new FlaceVariable();
				nv.setName(n);
				ar.add(nv);
				
				return nv;
			}
			
			return null;
		}
		
		// Creates a coppercube variable of the type "#player.health" with the correct expected content
		private static FlaceVariable createTemporaryVariableIfPossible(String varname,SceneManager scene)
		{
			AttributeNameAndSceneNode ret = getSceneNodeAndAttributeNameFromTemporaryVariableName(varname, scene);
			if (ret == null)
				return null;
				
			SceneNode node = ret.node;
			FlaceVariable nv = new FlaceVariable();
			nv.setName(varname);
			nv.setValueAsInt(0);
			
			if (ret.attrname.equals("health") && node != null)
			{
				AnimatorGameAI gameai = (AnimatorGameAI)node.findAnimator(AnimatorGameAI.class);
				if (gameai != null)
					nv.setValueAsInt(gameai.Health);
			}
			else
			if (ret.attrname.equals("movementspeed") && node != null)
			{
				AnimatorGameAI an = (AnimatorGameAI)node.findAnimator(AnimatorGameAI.class);
				AnimatorKeyboardControlled an2 = (AnimatorKeyboardControlled)node.findAnimator(AnimatorKeyboardControlled.class);
				AnimatorCameraFPS an3 = (AnimatorCameraFPS)node.findAnimator(AnimatorCameraFPS.class);
				
				if (an3 != null)
					nv.setValueAsFloat(an3.moveSpeed);
				else
				if (an2 != null)
					nv.setValueAsFloat(an2.MoveSpeed);
				else
				if (an != null)
					nv.setValueAsFloat(an.MovementSpeed);
			}
			else
			if (ret.attrname.equals("damage") && node != null)
			{
				ActionShoot theaction = (ActionShoot)node.findAction(ActionShoot.class);
				if (theaction != null)
					nv.setValueAsInt(theaction.Damage); 
			}
			else
			if (ret.attrname.equals("colsmalldistance") && node != null)
			{
				AnimatorCollisionResponse acr = (AnimatorCollisionResponse)node.findAnimator(AnimatorCollisionResponse.class);
				if (acr != null)
					nv.setValueAsFloat(acr.SlidingSpeed); 
			}
			else
			if (ret.attrname.equals("soundvolume"))
			{
				SoundManager sndmgr = SoundManager.getLastSoundManager();
				if (sndmgr != null)
				{
					nv.setValueAsFloat(sndmgr.getGlobalVolume() * 100.0f);
				}
			}
			
			
			return nv;
		}
		
		// Saves the content of a coppercube variable of the type "#player.health" back into the correct scene node
		public static void saveContentOfPotentialTemporaryVariableIntoSource(FlaceVariable thevar,SceneManager scene)
		{
			AttributeNameAndSceneNode ret = getSceneNodeAndAttributeNameFromTemporaryVariableName(thevar.Name, scene);
			if (ret == null)
				return;
			
			SceneNode node = ret.node;
				
			if (ret.attrname.equals("health") && node != null)
			{
				AnimatorGameAI gameai = (AnimatorGameAI)node.findAnimator(AnimatorGameAI.class);
				if (gameai != null)
				{
					int healthBefore = gameai.Health;
					int healthNew = thevar.getValueAsInt();
					int damage = healthBefore - healthNew;
					
					if (damage > 0)
						gameai.OnHit(damage, ret.node);
					else
						gameai.Health = healthNew;
				}
			}
			else
			if (ret.attrname.equals("movementspeed") && node != null)
			{
				AnimatorGameAI an = (AnimatorGameAI)node.findAnimator(AnimatorGameAI.class);
				AnimatorKeyboardControlled an2 = (AnimatorKeyboardControlled)node.findAnimator(AnimatorKeyboardControlled.class);
				AnimatorCameraFPS an3 = (AnimatorCameraFPS)node.findAnimator(AnimatorCameraFPS.class);

				if (an3 != null)
					an3.moveSpeed = thevar.getValueAsFloat();
				else
				if (an2 != null)
					an2.MoveSpeed = thevar.getValueAsFloat();
				else
				if (an != null)
					an.MovementSpeed = thevar.getValueAsFloat();
			}
			else
			if (ret.attrname.equals("damage") && node != null)
			{
				ActionShoot theaction = (ActionShoot)node.findAction(ActionShoot.class);
				if (theaction != null)
					theaction.Damage = thevar.getValueAsInt(); 
			}
			else
			if (ret.attrname.equals("colsmalldistance") && node != null)
			{
				AnimatorCollisionResponse acr = (AnimatorCollisionResponse)node.findAnimator(AnimatorCollisionResponse.class);
				if (acr != null)
				{
					acr.SlidingSpeed = thevar.getValueAsInt();
					acr.UseFixedSlidingSpeed = true;
				}
			}
			else
			if (ret.attrname.equals("soundvolume"))
			{
				SoundManager sndmgr = SoundManager.getLastSoundManager();
				if (sndmgr != null)
				{
					sndmgr.setGlobalVolume(thevar.getValueAsFloat() / 100.0f);
				}
			}
		}
		
		
		
		// Parses the variable name of the type "#player.health" and returns attribute name and scene node in the scene
		private static AttributeNameAndSceneNode getSceneNodeAndAttributeNameFromTemporaryVariableName(String varname, SceneManager scene)
		{
			if (varname.length() == 0 || scene == null)
				return null;
				
			// temporary virtual variables have the layout like "#player.health"
			if (varname.charAt(0) != '#')
				return null;
				
			int pos = varname.indexOf('.');
			if (pos == -1)
				return null;
				
			// get attibute name

			String attrname = varname.substring(pos+1, varname.length());
			if (attrname.length() == 0)
				return null;

			// find scene node	
			
			String sceneNodeName = varname.substring(1, pos);
			SceneNode node = null;
			
			if (sceneNodeName.equals("system"))
			{
				// system variable
			}
			else
			{
				node = scene.getSceneNodeFromName(sceneNodeName);
			
				if (node == null)
					return null;
			}
				
			// return
			
			AttributeNameAndSceneNode retobj = new AttributeNameAndSceneNode(); // used for passing scene node and attribute name back if available
			retobj.node = node;
			retobj.attrname = attrname;
			return retobj;
		}


			
		public FlaceVariable()
		{			
		}		
		
		public boolean isString()
		{		
			return ActiveValueType == 0;
		}
		
		public boolean isInt()
		{		
			return ActiveValueType == 1;
		}
		
		public boolean isFloat()
		{		
			return ActiveValueType == 2;
		}
		
		public String getName()
		{		
			return Name;
		}
		
		public void setName(String n)
		{		
			Name = n;
		}
		
		public void setAsCopy(FlaceVariable copyFrom)
		{		
			if (copyFrom == null)
				return;
				
			ActiveValueType = copyFrom.ActiveValueType;

			StringValue = copyFrom.StringValue;
			IntValue = copyFrom.IntValue;
			FloatValue = copyFrom.FloatValue;
		}
		
		public String getValueAsString()
		{		
			switch(ActiveValueType)
			{
			case 1: // int
				return Integer.toString(IntValue);
			case 2: // float
				if ((FloatValue % 1) == 0.0)
					return Integer.toString((int)FloatValue);
				else
				{
					DecimalFormat decimalFormat = new DecimalFormat("0.######");
					return decimalFormat.format(FloatValue);
				}
			}
			
			return (StringValue != null) ? StringValue : "";
		}
		
		public int getValueAsInt()
		{		
			switch(ActiveValueType)
			{
			case 0: // string
				{
					try
					{
						return Integer.parseInt(StringValue);
					}
					catch(Exception e)
					{
						return 0;
					}
				}
			case 1: // int
				return IntValue;
			case 2: // float
				return (int) FloatValue;
			}
			
			return 0;
		}
		
		
		public float getValueAsFloat()
		{		
			switch(ActiveValueType)
			{
			case 0: // string
			{
				try
				{
					return Float.parseFloat(StringValue);
				}
				catch(Exception e)
				{
					return 0;
				}
			}
			case 1: // int
				return IntValue;
			case 2: // float
				return FloatValue;
			}
			
			return 0;
		}
		
		
		public void setValueAsString(String v)
		{
			ActiveValueType = 0;
			StringValue = v;
		}
		
		public void setValueAsInt(int v)
		{
			ActiveValueType = 1;
			IntValue = v;
		}
		
		public void setValueAsFloat(float v)
		{
			ActiveValueType = 2;
			FloatValue = v;
		}		
    }   
