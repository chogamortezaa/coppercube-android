package com.ambiera.coppercubeplayer;

import java.util.ArrayList;
    public class FlaceDocument
	{
		public int CurrentScene;
		public ArrayList<FlaceScene> Scenes; // Flace Scenes
		
		public int AndroidDocumentFPS;
		public int AndroidDocumentUpdateMode;
		
		public static final int EFTF_SHOW_PAUSE_BUTTON_ALWAYS 					= 0x00000001;
		public static final int EFTF_SHOW_PAUSE_BUTTON_DURING_CAMERA_FLIGHTS 	= 0x00000002;
		public static final int EFTF_START_PAUSED 								= 0x00000004;
		public static final int EFTF_HIGH_PRECISION 							= 0x00000008;
		public static final int EFTF_HIGH_CHARACTER_ANIMATION_PRECISION 		= 0x00000010;
		public static final int EFTF_SHOW_COPYRIGHT_IN_CONTEXT_MENU				= 0x00000020;
		public static final int EFTF_TRANSPARENT_BACKGROUND						= 0x00000040;
		
		public FlaceDocument()
		{
			Scenes = new ArrayList<FlaceScene>();
			AndroidDocumentUpdateMode = SceneManager.REDRAW_WHEN_SCENE_CHANGED;
		}
		
		public boolean needsPauseButton()
		{
			return false;
		}
		
		public FlaceScene getCurrentScene()
		{
			if (CurrentScene < 0 || CurrentScene >= Scenes.size())
				return null;
				
			return Scenes.get(CurrentScene);
		}
		
		public void addScene(FlaceScene s)
		{
			if (s != null)
				Scenes.add(s);
		}
		
		public void replaceScene(int idx,FlaceScene s)
		{
			if (idx < 0 || idx >= Scenes.size())
				return;
				
			Scenes.set(idx, s);
		}
    }
    
