package com.ambiera.coppercubeplayer;
	
public class FpsCounter
{	
	private int frames;
	private int lasttime;
	public static String debugText = "";
	public static float lastFPS = 0.0f; 
	
	public FpsCounter()
	{
		frames = 0;
		lasttime = FlaceTimer.getCurrentTimeMs();
	}
	
	
	public void onGraphicsFrame()
	{
		frames += 1;
		int stopTime = FlaceTimer.getCurrentTimeMs();
		
		int fpsTime = 5000;
		
		if (stopTime - lasttime > fpsTime)
		{
			float fps = (float)frames / (stopTime - lasttime) * 1000.0f;
			lastFPS = fps;
			
			//CopperCubePlayerActivity.lastActitivy.setTitle("FPS: " + fps);
			Debug.print("FPS: " + fps);
			
			lasttime = stopTime;
			frames = 0;
		}
	}
	
	
} // end class
