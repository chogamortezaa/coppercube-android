package com.ambiera.coppercubeplayer;
		
    public class ActionSetOverlayText extends Action
	{
		public String Text;
		public int SceneNodeToChange;
		public boolean ChangeCurrentSceneNode;
			
		public ActionSetOverlayText()
		{			
		}		
		
		public Action createClone(int oldNodeId, int newNodeId)
		{
			ActionSetOverlayText a = new ActionSetOverlayText();
			a.Text = Text;
			a.SceneNodeToChange = SceneNodeToChange;
			a.ChangeCurrentSceneNode = ChangeCurrentSceneNode;
			
			if (a.SceneNodeToChange == oldNodeId)
				a.SceneNodeToChange = newNodeId;
			return a;
		}
		
		public void execute(SceneNode currentNode,SceneManager sceneManager)
		{
			if (currentNode == null || sceneManager == null)
				return;

			SceneNode nodeToHandle = null;
			if (ChangeCurrentSceneNode)
				nodeToHandle = currentNode;
			else
			if (SceneNodeToChange != -1)
				nodeToHandle = sceneManager.getSceneNodeFromId(SceneNodeToChange);

			if (nodeToHandle != null)
			{
				Flace2DOverlaySceneNode overlay = (Flace2DOverlaySceneNode)nodeToHandle;
				if (overlay != null)
				{
					int posVar = Text.indexOf('$');
					if (posVar != -1)
					{
						// text probably contains variables. Find and replace them with their values

						String textModified = Text;
						int currentPos = 0;
						boolean found = true;
						
						while(found)
						{
							found = false;

							posVar = textModified.indexOf('$', currentPos);
							if (posVar != -1)
							{
								currentPos = posVar + 1;
								int posEndVar = textModified.indexOf('$', posVar+1);
								if (posEndVar != -1)
								{
									found = true;

									String varName = textModified.substring(posVar+1, posEndVar);
									FlaceVariable v = FlaceVariable.getVariable(varName, false, sceneManager);

									if (v != null)
									{
										// replace with content of v
										String newStr = textModified.substring(0, posVar);
										newStr += v.getValueAsString();
										currentPos = newStr.length() + 1;
										newStr += textModified.substring(posEndVar+1, textModified.length());

										textModified = newStr;
									}
								}
							}
						}

						overlay.setText(textModified);		
					}
					else
					{
						// text doesn't contain variables, set (it)it is
						
						overlay.setText(Text);
					}
				}				
			}
		}
    }
    
