package com.ambiera.coppercubeplayer;

public class Config
{	
	public static boolean RunningInEmulator = 							false;
	public static final boolean isDebugCompilation =					false;
	public static final boolean SwallowAllCrashes = 					!isDebugCompilation;
	public static final boolean doProfiling =							false; //isDebugCompilation;
	
	public static boolean ShowFPSCounter = 								isDebugCompilation;
	public static final boolean DebugLogEnabled = 						isDebugCompilation;
	public static final boolean ShowCameraDebugTexts = 					false; //isDebugCompilation;
	
	public static final int PanoramaCubeSize = 							100;
	
	// finalants changeable at runtime
	
	public static boolean Runtime_LowPrecisionSkinnedAnimation 			=	true;
	public static boolean Runtime_PreferredOrientationModeIsPortrait	 =	false;
	public static float Runtime_FontScaleFactor 						=	1.0f;
	public static float Runtime_InputScaleFactor 						=	1.0f;
	public static int Runtime_LoadingBackgroundColor					=	0xff000000;
	public static String Runtime_LoadingText							=	"";
	
	public static String DefaultAssetName =							"def.ccb";
	public static String ApplicationTitle = ""; // read by flace loader
	
} // end class

