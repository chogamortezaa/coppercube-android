package com.ambiera.coppercubeplayer;

import java.util.TreeSet;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.os.Build;
import android.os.Bundle;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.drawable.GradientDrawable.Orientation;
import android.opengl.GLSurfaceView;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.SurfaceHolder;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ProgressBar;


public class CopperCubePlayerActivity extends Activity {

    private GLSurfaceView mGLView;
    private SoundManager SM;
    private DisplayEngine DE;
    private TextureManager TM;
    private MeshCache MC;
    public static CopperCubePlayerActivity lastActitivy;
    private Dialog CurrentLoadingDialog;
    private static boolean shownOutOfMemoryError = false;

    @Override
    public void onCreate(Bundle savedInstanceState)
    {
    	Debug.print("CCB-EVENT - On Create");
    	
        super.onCreate(savedInstanceState);
        
        // get global font scale
        
        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);
        Config.Runtime_FontScaleFactor = metrics.scaledDensity;
        Config.Runtime_InputScaleFactor = 1.0f / metrics.density;
                
        // get startup info (preferred orientation and such)
        
        FlaceLoader configLoader = new FlaceLoader(null, null, null, null);
        configLoader.quicklyOnlyReadAndroidConfig(this);
        configLoader = null;        
        this.setRequestedOrientation(Config.Runtime_PreferredOrientationModeIsPortrait ?
        		ActivityInfo.SCREEN_ORIENTATION_PORTRAIT : ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        
        // create window
        
    	requestWindowFeature(Window.FEATURE_NO_TITLE);       
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        
        lastActitivy = this;
        
        boolean runningInEmulator = "generic".equals( Build.DEVICE );    	
    	Config.RunningInEmulator = runningInEmulator;
    	
    	if (SM == null)
    		SM = new SoundManager();
    	
    	if (TM == null)
    		TM = new TextureManager();
    	
    	if (MC == null)
    		MC = new MeshCache();
    	
    	if (DE == null)
    	{   		   
    		ProgressDialog dialog = new ProgressDialog(this);
    		
    		CurrentLoadingDialog = dialog; 
    		dialog.setMessage("Loading...");
    		dialog.setIndeterminate(true);
    		dialog.setCancelable(false);
    		CurrentLoadingDialog.show();
    	   
    		// set window size
    		Display display = getWindowManager().getDefaultDisplay(); 
    		int width = display.getWidth();  
    		int height = display.getHeight();  
    		
        	DE = new DisplayEngine(width, height, TM, SM, MC);
    	}
    	
        mGLView = new CopperCubeGLSurfaceView(this, DE, TM, SM, this);
        
       // mGLView.setBackgroundColor(Color.argb(255, 255, 255, 255));
        
        setContentView(mGLView);

		// set nav bar to hide in fullscreen mode

		// this.getWindow().getDecorView().setSystemUiVisibility(
		// 		android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
		// 				| android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
		// 				| android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
		// 				| android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
		// 				| android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
		// 				| android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);

		// profiling
        
        if (Config.doProfiling)
        	android.os.Debug.startMethodTracing("/sdcard/coppercube.trace", 10*1024*1024);
    }
    
    public void showOutOfMemoryDialog()
    {    	    	
    	if (!shownOutOfMemoryError)
    	{
    		shownOutOfMemoryError = true;
    		
	    	runOnUiThread(
					new Runnable() 
					{
				        public void run() 
				        {
					    	AlertDialog.Builder dlgAlert  = new AlertDialog.Builder(CopperCubePlayerActivity.lastActitivy);
					
					    	dlgAlert.setMessage("Warning: There is not enough memory available on this device for this app.");
					    	dlgAlert.setTitle(Config.ApplicationTitle);
					    	dlgAlert.setPositiveButton("OK", null);
					    	dlgAlert.setCancelable(true);
					    	dlgAlert.create().show();
				        }
					}
				);
    	}
    }
    
    public void hideLoadingDialog()
    {
    	if (CurrentLoadingDialog != null)
    	{
    		CurrentLoadingDialog.dismiss();
    		CurrentLoadingDialog = null;
    	}
    }
    
    public void updateLoadingText(boolean loadedTexture, final String strProgress)
    {
    	if (CurrentLoadingDialog != null &&
    		CurrentLoadingDialog instanceof ProgressDialog)
    	{
    		runOnUiThread(
    				new Runnable() 
    				{
    			        public void run() 
    			        {
    			        	if (CurrentLoadingDialog != null)
    			        	{
    			        		String strMsg = "";
    			        		int pos = Config.Runtime_LoadingText.indexOf("$PROGRESS$");
    			        		if (pos != -1)
    			        			strMsg = Config.Runtime_LoadingText.substring(0, pos) + strProgress + Config.Runtime_LoadingText.substring(pos+10);
    			        		
    			        		((ProgressDialog)CurrentLoadingDialog).setMessage(strMsg);
    			        	}
    			        }
    			    });
    	}
    }

    
    @Override
    protected void onStop()
    {    	
    	Debug.print("CCB-EVENT - On Stop");
    	
    	hideLoadingDialog();
    	
    	super.onStop();
    }
    
    
    @Override
    protected void onDestroy()
    {
    	if (SM != null)
        	SM.stopAllSounds();
    	
    	super.onDestroy();
    }
    
    
    @Override
    protected void onPause() 
    {
    	Debug.print("CCB-EVENT - On Pause");
    	
    	hideLoadingDialog();
    	
    	if (Config.doProfiling)
    		android.os.Debug.stopMethodTracing();
    	
        super.onPause();
        
        if (SM != null)
        {
        	//SM.stopAllSounds();
        	SM.pauseAllSounds(true);
        }
        
        // The following call pauses the rendering thread.
        // If your OpenGL application is memory intensive,
        // you should consider de-allocating objects that
        // consume significant memory here.
        mGLView.onPause();
    }

    @Override
    protected void onResume()
    {
    	Debug.print("CCB-EVENT - On Resume");
    	
        super.onResume();
        
        if (SM != null)
        {
        	// unpause all previously paused sounds
        	SM.pauseAllSounds(false);
        }
        
        if (DE != null)
			DE.forceRedrawNextFrame();
        
        // The following call resumes a paused rendering thread.
        // If you de-allocated graphic objects for onPause()
        // this is a good place to re-allocate them.
        mGLView.onResume();
    }
    
    // because we added a android:configChanges="orientation|keyboardHidden" into the confuration,
    // we will receive this when the configuration changes, instead of a restarted activity
    // @Override
    public void onConfigurationChanged (Configuration newConfig)
    {
    	Debug.print("CCB-EVENT - Configuration changed!");
    	
    	super.onConfigurationChanged(newConfig);
    }
}

class CopperCubeGLSurfaceView extends GLSurfaceView 
{
    DisplayEngineBase displayEngine;
	SoundManager soundManager;
  	PaintThread thread;
  	Activity activity;
  	TextureManager textureManager;
  	 protected TreeSet<Integer> pointerIdSet = new TreeSet<Integer>();

    private ScaleGestureDetector mScaleDetector; // for detecting mouse wheel gestures

    public CopperCubeGLSurfaceView(Context c, DisplayEngineBase de, TextureManager tm, SoundManager sm, Activity a) 
    {
        super(c);
        
        setKeepScreenOn(true);
        
        boolean useOwnThread = false; // without thread, it runs faster on the actual hardware
        
        displayEngine = de;
        soundManager = sm;
        activity = a;
        displayEngine.PointerIdSet = pointerIdSet;
 
        // Create an OpenGL ES 2.0 context.
        setEGLContextClientVersion(2);
        setEGLConfigChooser(true);

        // Set the Renderer for drawing on the GLSurfaceView
        displayEngine.setRenderer(new RendererOpenGLES2(displayEngine, 320, 200, tm));
        setRenderer((GLSurfaceView.Renderer)displayEngine.getRenderer());

        // Render the view only when there is a change in the drawing data
        if (useOwnThread)
        	setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
        else
        	setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
        
        SurfaceHolder holder = getHolder();
		holder.addCallback( this );
        
        //initialize the Thread class. A call will be made to start it later
		if (useOwnThread)
			thread = new PaintThread(holder, de, a, this);
		
		setFocusable(true);
		setFocusableInTouchMode(true);
		
		mScaleDetector = new ScaleGestureDetector(c, new ScaleListener(this));
    }
    
    private boolean isMultiTouchMouseWheelSimulationInprocess()
    {
    	if (mScaleDetector != null && mScaleDetector.isInProgress())
    	{
    		return false; // we always return 'false'. That way, a scale gesture will cause a click to happen, but it won't overlap a multitouch 
    					  // on two input buttons for example.
    	}
    	
    	return false;
    }
    
    
    @Override
    public boolean onTouchEvent(MotionEvent e) 
    {  
    	if (mScaleDetector != null)
    		mScaleDetector.onTouchEvent(e);
    	   	
    	/*
        int actionidx = e.getActionIndex();
    	int pointerid = e.getPointerId(actionidx);
    	float x = e.getX(actionidx);
        float y = e.getY(actionidx);	       
                        
        switch(action) */
    	   	
        // int action = e.getAction();        
        //int pointerIndex = (action & MotionEvent.ACTION_POINTER_INDEX_MASK) >> MotionEvent.ACTION_POINTER_INDEX_SHIFT;
		//int pointerid = e.getPointerId(pointerIndex);
		
		
    	int action = e.getActionMasked();
    	int actionidx = e.getActionIndex();    	
    	
		switch(action)
		{
		case MotionEvent.ACTION_DOWN: // For the first pointer that touches the screen. This starts the gesture.
				// The pointer data for this pointer is always at index 0 in the MotionEvent.
			{
				float x = e.getX(0);
		        float y = e.getY(0);
		        int pointerid = e.getPointerId(actionidx);
		        
		        pointerIdSet.add(pointerid);
		        
				if (displayEngine != null)
					displayEngine.onMouseDown((int)x, (int)y, 0, pointerid);
			}
			break;
		case MotionEvent.ACTION_MOVE: // A change has happened during a press gesture.
			if (displayEngine != null)
			{
				if (!isMultiTouchMouseWheelSimulationInprocess())
				{
					// multitouch: we always need to iterate through all items to make this work correctly
					
					int pointerCount = e.getPointerCount();
			        for(int i = 0; i < pointerCount; ++i)
			        {
			            int pointerIndex = i;
			            int pointerid = e.getPointerId(pointerIndex);
			            
			            pointerIdSet.add(pointerid);
	
		                float x = e.getX(pointerIndex);
			            float y = e.getY(pointerIndex);
			                
			            displayEngine.onMouseMove((int)x, (int)y, pointerid);		           
			        }
			}
		        break;
			}
			break;
		case MotionEvent.ACTION_CANCEL:
		case MotionEvent.ACTION_UP: // Sent when the last pointer leaves the screen.
			{						        				
				int pointerCount = e.getPointerCount();
		        for(int i = 0; i < pointerCount; ++i)
		        {
		        	int pointerIndex = i;
		            int pointerid = e.getPointerId(pointerIndex);
		            
		            pointerIdSet.remove(pointerid);

	                float x = e.getX(pointerIndex);
		            float y = e.getY(pointerIndex);
		            
		        	if (displayEngine != null)
						displayEngine.onMouseUp((int)x, (int)y, 0, pointerid, true);
		        }
			}
			break;
		case MotionEvent.ACTION_POINTER_DOWN: // For extra pointers that enter the screen beyond the first. 
				// The pointer data for this pointer is at the index returned by getActionIndex().
			{
				if (!isMultiTouchMouseWheelSimulationInprocess())
				{
					int pointerid = e.getPointerId(actionidx);
				    float x = e.getX(actionidx);
				    float y = e.getY(actionidx);	  
				    
				    pointerIdSet.add(pointerid);
				        
					if (displayEngine != null)
						displayEngine.onMouseDown((int)x, (int)y, 0, pointerid);
				}						    	
			}
			break;
		case MotionEvent.ACTION_POINTER_UP: // Sent when a non-primary pointer goes up.
			{				
				if (!isMultiTouchMouseWheelSimulationInprocess())
				{
					int pointerid = e.getPointerId(actionidx);
				    float x = e.getX(actionidx);
				    float y = e.getY(actionidx);
				    
				    pointerIdSet.remove(pointerid);
				    
					if (displayEngine != null)
						displayEngine.onMouseUp((int)x, (int)y, 0, pointerid, false);
				}				
			}
			break;
		}
		
		if (displayEngine != null)
			displayEngine.forceRedrawNextFrame();
		
		return true; //super.onTouchEvent(e);
    }
    
    
    public boolean onKeyDown(int keyCode, KeyEvent event) 
	{
    	if (displayEngine != null)
    	{
    		switch(keyCode)
    		{
    		case KeyEvent.KEYCODE_MENU:
    			displayEngine.onKeyDown((char)0x5D);
    			return true;
    		case KeyEvent.KEYCODE_DPAD_LEFT:
    			displayEngine.onKeyDown((char)37);
    			return true;
    		case KeyEvent.KEYCODE_DPAD_RIGHT:
    			displayEngine.onKeyDown((char)39);
    			return true;
    		case KeyEvent.KEYCODE_DPAD_UP:
    			displayEngine.onKeyDown((char)38);
    			return true;
    		case KeyEvent.KEYCODE_DPAD_DOWN:
    			displayEngine.onKeyDown((char)40);
    			return true;
    		}
    	}
	   
	    return false;
	}
    
    
    public boolean onKeyUp(int keyCode, KeyEvent event) 
	{
	    if (keyCode == KeyEvent.KEYCODE_MENU) 
	    {
	    	if (displayEngine != null)
	    	{
				displayEngine.onKeyUp((char)0x5D);
				return true;
	    	}
	    }
	    /*else
	    if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT ||
	    	keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ||
	    	keyCode == KeyEvent.KEYCODE_DPAD_UP ||
	    	keyCode == KeyEvent.KEYCODE_DPAD_DOWN ||
	    	keyCode == KeyEvent.KEYCODE_DPAD_CENTER)
	    {
	    	gameEngine.OnDPadKeyPressed(true, keyCode);
	    	return true;
	    }*/
	   
	    return false;
	}
    
    
    // to be called by the ScaleGestureDetector
    public void onScale(float factor)
    {
    	if (displayEngine != null)
    	{
    		int delta = factor < 1.0f ? -1 : 1;
    		
    		//System.out.println("wheel: " + delta + " factor:" + factor);
    		
    		displayEngine.onMouseWheel(delta);
			displayEngine.forceRedrawNextFrame();
    	}
    }
    
    //these methods are overridden from the SurfaceView super class. They are automatically called 
  	// when a SurfaceView is created, resumed or suspended.
  	//@Override 
  	public void surfaceChanged(SurfaceHolder arg0, int format, int w, int h) 
  	{
  		super.surfaceChanged(arg0, format, w, h);
  		
  		if (displayEngine != null)
  			displayEngine.updateSize(w, h);
  	}
  	

  	@Override 
  	public void surfaceDestroyed(SurfaceHolder arg0) 
  	{
  		super.surfaceDestroyed(arg0);
  		
  		if (displayEngine != null && displayEngine.getRenderer() != null)
  			displayEngine.getRenderer().surfaceDestroyed();  			
  		
  		if (thread != null)
  		{
	  		// code to end game loop
	  		
	  		boolean retry = true;
	  				
	  		thread.state = PaintThread.PAUSED;
	  		
	  		while (retry)
	  		{
	  			try 
	  			{
	  				//code to kill Thread
	  				thread.join();
	  				retry = false;
	  				
	  				// really ensure that there is no music playing anymore. We check this also
	  				// on another place, but it could still be that the thread was executing that 
	  				// part which was restarting a music again in the meantime
	  				
	  				 if (soundManager != null)
	  			       soundManager.stopAllSounds();  
	  			} 
	  			catch (InterruptedException e) 
	  			{
	  			}
	  		}
  		}
  	}
  	

  	@Override 
  	public void surfaceCreated(SurfaceHolder arg0) 
  	{ 		
  		super.surfaceCreated(arg0);
  		
  		if (thread != null)
  		{
	  		if (thread.state == PaintThread.PAUSED)
	  		{
	  			// When game is opened again in the Android OS
	  			thread = new PaintThread(getHolder(), displayEngine, activity, this);
	  			thread.start();
	  		}
	  		else
	  		{
	  			// creating the game Thread for the first time
	  			thread.start();
	  		}
  		}
  	}
  	
} // End class myGLSurfaceView


// for simulating mouse wheels through scale gestures
class ScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener 
{
	CopperCubeGLSurfaceView CCView;
	
	ScaleListener(CopperCubeGLSurfaceView c)
	{
		CCView = c;
	}
	
    @Override
    public boolean onScale(ScaleGestureDetector detector) 
    {
    	CCView.onScale(detector.getScaleFactor());
        return true;
    }
}

class PaintThread extends Thread
{
	private SurfaceHolder mSurfaceHolder;
		
	DisplayEngineBase gEngine;
	Activity theActivity;
	CopperCubeGLSurfaceView surfaceView;
	
	//amount of time to sleep for (in milliseconds)
	private long wantedFPS = 1000 / 30; // 30 fps
	
	//state of game (Running or Paused).
	int state = 1;
	public final static int RUNNING = 1;
	public final static int PAUSED = 2;

	public PaintThread(SurfaceHolder surfaceHolder, DisplayEngineBase gEngineS, Activity _activity, CopperCubeGLSurfaceView v) 
	{
		theActivity = _activity;
		surfaceView = v;
			
		//data about the screen
		
		mSurfaceHolder = surfaceHolder;
		gEngine = gEngineS;
	}
	
	
	private void updateAndPaintGame()
	{
		try
		{
			surfaceView.requestRender();			
		}
		catch(RuntimeException e)
		{
			Debug.print("Error in update: " + e);
			
			if (!Config.SwallowAllCrashes)
				throw e;
		}
	}


	// run the thread and sleep if there is extra time to crush after fullfilling the exact wanted frames per second amount
	@Override
	public void run() 
	{
		long lastFrameBegin = (System.nanoTime()/ 1000000L) - wantedFPS;
		
		while (state == RUNNING) 
		{			
			long currenttime = System.nanoTime() / 1000000L;
			
			if ( currenttime < (lastFrameBegin + wantedFPS) )
			{
				int remainingTime = ((int)(lastFrameBegin + wantedFPS) - (int)currenttime);
					
				if (!Config.RunningInEmulator) // in the emulator, calling sleep() slows it down very much
				{
					try 
					{
						if (remainingTime > wantedFPS / 4) // if there is a slot enough big to sleep a bit without dangering the fps count to drop, do it
							Thread.sleep(1); // limit maximum frames per second 
					} 
					catch (InterruptedException ex) 
					{
					}
				}
			}
			else
			{	
				lastFrameBegin = currenttime;
				
				updateAndPaintGame();	
				if (gEngine.wantsToQuit())
				{
					theActivity.finish();
					return;
				}
			}
		}
	}
	
} // end class Paint thread