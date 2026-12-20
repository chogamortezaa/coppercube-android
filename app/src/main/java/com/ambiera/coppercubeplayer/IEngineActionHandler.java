package com.ambiera.coppercubeplayer;

public interface IEngineActionHandler
{ 
	boolean gotoScene(String sceneName,boolean ignoreCase); 
	boolean reloadScene(String sceneName); 
	void executeJavaScript(String script); 
	void openWebsite(String site,String targetframe); 
	void setActiveCameraNextFrame(FlaceCameraSceneNode cam);
	
} 
