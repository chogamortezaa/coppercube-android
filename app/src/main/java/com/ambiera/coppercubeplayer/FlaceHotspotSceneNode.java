package com.ambiera.coppercubeplayer;

import java.util.Date;

public class FlaceHotspotSceneNode extends SceneNode 
{
	public Box3dF Box;
	public int Width;
	public int Height;
	public Hotspot HotspotData;
	
	private ICursorControl CursorControl;
	private boolean DateOK;
	private boolean DateChecked;
	public IEngineActionHandler ActionHandler;
		
	public FlaceHotspotSceneNode(ICursorControl control,IEngineActionHandler actionHandler)
	{
		DateChecked = false;
		ActionHandler = actionHandler;
		CursorControl = control;
	}
	
	 public Box3dF getBoundingBox()
	{
		return Box;
	}
	
	 public SceneNode createClone(SceneNode newparent, int oldNodeId, int newNodeId)
	{
		FlaceHotspotSceneNode c = new FlaceHotspotSceneNode(CursorControl, ActionHandler);
		cloneMembers(c, newparent, oldNodeId, newNodeId);
			
		c.Width = Width;
		c.Height = Height;
		c.HotspotData = HotspotData;
		
		if (Box != null)
			c.Box = Box.clone();
		
		return c;
	}
	
	
	 public void OnRegisterSceneNode(SceneManager mgr)
	{
		if (Visible)
		{				
			/*if (CursorControl)
			{
				if (!DateChecked)
					DateOK = !HotspotData.useDateLimit || isDateOK(HotspotData.dateLimit);
					
				DateChecked = true;
					
				if (DateOK)
				{
					Bitmap bmp = null;
					
					if (HotspotData.TheTexture != null)
						bmp = HotspotData.TheTexture.(Bitmap)ImageData;
							
					if (bmp != null)
					{								
						TheButton = new AmbSimpleButton(null, 
											bmp, null, HotspotData.caption, Width, Height, false);
											
						CursorControl.addSpriteChild(TheButton);
						
						TheButton.addEventListener(MouseEvent.MOUSE_DOWN, onHotspotMouseDown, false, 0, true);
					}
				}
			}		

			if (TheButton)
				TheButton.visible = true;*/
			
			if (DateOK)
			{
				mgr.registerNodeForRendering(this, SceneManager.REGISTER_MODE_DEFAULT);
				super.OnRegisterSceneNode(mgr);
			}
		}
		else
		{
			
		}
	}
	
	
	 public void render(Renderer renderer)
	{
		
	}
	
	
	
	private boolean isDateOK(String datestr)
	{
		try
		{
			if (datestr == null || datestr == "")
				return true;
				
			Date dateNow = new Date();
			
			// parse input date
			
			int yearendpos = datestr.indexOf("-");
			if (yearendpos == -1)
				return true;
				
			int year = Integer.parseInt((datestr.substring(0, yearendpos)));
			
			int dayendpos = datestr.indexOf("-", yearendpos+1);
			if (dayendpos == -1)
				return true;
			int day = Integer.parseInt((datestr.substring(yearendpos+1, dayendpos)));
			
			int month = Integer.parseInt((datestr.substring(dayendpos+1)));
			
			// date parsed, now get difference
			
			Date wantedDate = new Date(year, month-1, day);
			if (dateNow.before(wantedDate))
				return false;
				
			return true;
		}
		catch(Exception e)
		{
			Debug.print("Error parsing date");
		}
		
		return true;
	}
	
	
	public void onHotspotMouseDown(int x, int y, int key)
	{		
		try
		{
			if (HotspotData.bExecuteJavaScript && HotspotData.executeJavaScript != "")
			{
				if (ActionHandler != null)
					ActionHandler.executeJavaScript(HotspotData.executeJavaScript);
			}
			
			if (HotspotData.bGotoScene && HotspotData.gotoScene != "")
			{			
				if (ActionHandler != null)
					ActionHandler.gotoScene(HotspotData.gotoScene, true);
			}
			
			if (HotspotData.bOpenWebsite && HotspotData.website != "")
			{
				if (ActionHandler != null)
					ActionHandler.openWebsite(HotspotData.website, HotspotData.websiteTarget);
			}
		}
		catch(Exception e)
		{
		}
	}
	
	
}

