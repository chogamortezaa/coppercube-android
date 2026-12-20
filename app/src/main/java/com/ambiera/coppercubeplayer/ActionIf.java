package com.ambiera.coppercubeplayer;
		
public class ActionIf extends Action
{
	public String VariableName;
	public int ComparisonType;
	public int ValueType;
	public String Value;
	public ActionHandler TheActionHandler;
	public ActionHandler TheElseActionHandler;
	
	public ActionIf()
	{			
	}	
	
	public Action createClone(int oldNodeId, int newNodeId)
	{
		ActionIf a = new ActionIf();
		a.VariableName = VariableName;
		a.ComparisonType = ComparisonType;
		a.ValueType = ValueType;
		a.Value = Value;
		a.TheActionHandler = (TheActionHandler != null) ? TheActionHandler.createClone(oldNodeId, newNodeId) : null;
		a.TheElseActionHandler = (TheElseActionHandler != null) ? TheElseActionHandler.createClone(oldNodeId, newNodeId) : null;
		return a;
	}
	
	public void execute(SceneNode currentNode, SceneManager sceneManager)
	{		
		if (currentNode == null || sceneManager == null)
			return;
			
		if (VariableName == null)
			return;
			
		FlaceVariable var1 = FlaceVariable.getVariable(VariableName, true, sceneManager);
		if (var1 == null) // should not happen since the function above creates if not found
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
		
		boolean execute = false;

		switch(ComparisonType)
		{
		case 0: //EO_EQUAL:
		case 1: //EO_NOT_EQUAL:
			{
				if (var1.isString() && var2.isString())
					// string compare
					execute = var1.getValueAsString().equals(var2.getValueAsString());
				else
					// number compare
					execute = Core.equals(var1.getValueAsFloat(), var2.getValueAsFloat());

				if (ComparisonType == 1) //EO_NOT_EQUAL)
					execute = !execute;	
				break;
			}
		case 2: //EO_BIGGER_THAN:
			{
				execute = var1.getValueAsFloat() > var2.getValueAsFloat();
			}
			break;
		case 3: //EO_SMALLER_THAN:
			{
				execute = var1.getValueAsFloat() < var2.getValueAsFloat();
			}
			break;
		}			
		
		if (execute)
		{
			if (TheActionHandler != null)
				TheActionHandler.execute(currentNode);
		}
		else
		{
			if (TheElseActionHandler != null)
				TheElseActionHandler.execute(currentNode);
		}
	}
}

