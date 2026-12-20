package com.ambiera.coppercubeplayer;
		
    public class ActionSetOrChangeAVariable extends Action
	{
		public String VariableName;
		public int Operation;
		public int ValueType;
		public String Value;
			
		public ActionSetOrChangeAVariable()
		{			
		}	
		
		public Action createClone(int oldNodeId, int newNodeId)
		{
			ActionSetOrChangeAVariable a = new ActionSetOrChangeAVariable();
			a.VariableName = VariableName;
			a.Operation = Operation;
			a.ValueType = ValueType;
			a.Value = Value;
			return a;
		}
		
		public void execute(SceneNode currentNode,SceneManager sceneManager)
		{		
			if (currentNode == null || sceneManager == null)
				return;
				
			if (VariableName == null)
				return;
				
			FlaceVariable var1 = FlaceVariable.getVariable(VariableName, true, sceneManager);
			if (var1 == null)
				return;
				
			FlaceVariable var2 = null;

			if (ValueType == 1) //EO_VARIABLE)
			{
				var2 = FlaceVariable.getVariable(Value, false, sceneManager);	
				if (var2 == null)
					return; // operand variable not existing
			}

			if (var2 == null)
			{
				var2 = new FlaceVariable();
				var2.setValueAsString(Value);
			}

			switch(Operation)
			{
			case 0: //EO_SET:
				var1.setAsCopy(var2);
				break;
			case 1: //EO_ADD:
				var1.setValueAsFloat(var1.getValueAsFloat() + var2.getValueAsFloat());
				break;
			case 2: //EO_SUBSTRACT:
				var1.setValueAsFloat(var1.getValueAsFloat() - var2.getValueAsFloat());
				break;
			case 3: //EO_DIVIDE:
				{
					float diva = var2.getValueAsFloat();
					var1.setValueAsFloat((diva != 0) ? (var1.getValueAsFloat() / diva) : 0);
				}
				break;
			case 4: //EO_DIVIDE_INT:
				{
					float divb = var2.getValueAsFloat();
					var1.setValueAsInt((int)((divb != 0) ? ((int)var1.getValueAsFloat() / divb) : 0));
				}
				break;
			case 5: //EO_MULTIPLY:
				var1.setValueAsFloat(var1.getValueAsFloat() * var2.getValueAsFloat());
				break;
			case 6: //EO_MULTIPLY_INT:
				var1.setValueAsInt((int)(((int)var1.getValueAsFloat() * var2.getValueAsFloat())));
				break;
			}			
			
			FlaceVariable.saveContentOfPotentialTemporaryVariableIntoSource(var1, sceneManager);
		}
    }
    
