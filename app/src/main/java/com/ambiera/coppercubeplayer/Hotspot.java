package com.ambiera.coppercubeplayer;

 public class Hotspot 
{
	public Hotspot()
	{		
		bExecuteJavaScript = false;
		bGotoScene = false;
		bOpenWebsite = false;
	}
	
	public String caption;
	
	public String dateLimit;
	public boolean useDateLimit;
	
	public boolean bGotoScene;
	public String gotoScene;   
	
	public boolean bOpenWebsite;   
	public String website;   
	public String websiteTarget;   
	
	public boolean bExecuteJavaScript;
	public String executeJavaScript;
	
	public FlaceTexture TheTexture;
}

