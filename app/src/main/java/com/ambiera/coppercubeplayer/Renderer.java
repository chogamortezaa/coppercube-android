package com.ambiera.coppercubeplayer;

import java.util.ArrayList;

import android.graphics.Bitmap;
	
// Base class for all renderer implementations
public class Renderer //extends Sprite
{
	protected int Width;
	protected int Height;
	
	protected Matrix4 View;
	protected Matrix4 Projection;
	protected Matrix4 World;
		
	protected int fpsFrames;
	protected int fpsLastTime;
	protected int lastMeasuredFPS;
			
	protected ArrayList<Light> Lights;
	protected ColorF AmbientLight;
	protected Light DirectionalLight;
	
	protected boolean FogEnabled;
	protected ColorF FogColor;
	protected float FogDensity;
	
	public float WindSpeed;
	public float WindStrength;
	
	protected FlaceTexture LicOverlay;
	protected int LiceOverlayPosX;
	protected int LiceOverlayPosY;
	protected int LiceOverlaySecondCounter;
	
	protected boolean InvertedDepthTest;
	protected int LastBackgroundColor;
	
	//protected TextField debugTextField;
	
	public Renderer(int sizex, int sizey)
	{						
		InvertedDepthTest = false;
		AmbientLight = new ColorF();
		AmbientLight.a = 1.0f;
		AmbientLight.r = 0.0f;
		AmbientLight.g = 0.0f;
		AmbientLight.b = 0.0f;
		
		FogEnabled = false;
		FogColor = new ColorF();
		FogColor.a = 1.0f;
		FogColor.r = 0.0f;
		FogColor.g = 0.0f;
		FogColor.b = 0.0f;
		FogDensity = 0.01f;
		
		WindSpeed = 1.0f;
		WindStrength = 1.0f;
		
		Projection = new Matrix4();
		View = new Matrix4();
		World = new Matrix4();
		
		Width = sizex;
		Height = sizey;
								
		fpsFrames = 0;
		fpsLastTime = FlaceTimer.getCurrentTimeMs();
		
		//if (Config.ShowCameraDebugTexts)
		//	addDebugTextField();
	}
	
	public void setLicOverlay(FlaceTexture t)
	{
		LicOverlay = t;
	}
	
	public int getFPS()
	{
		return lastMeasuredFPS;
	}
	
	public int getViewWidth()
	{
		return Width;
	}
	
	public int getViewHeight()
	{
		return Height;
	}
	
	public void cleanMemory()
	{
		// TBimplemented in sub class
	}
	
	public void deleteTexture(FlaceTexture tex)
	{
		// TBimplemented in sub class
	}
	
	// returns if size changed
	public boolean updateSize(int w,int h)
	{
		if (Width != w || Height != h)
		{
			Width = w;
			Height = h;
			return true;
		}
		
		return false;
	}
	
	public void surfaceDestroyed()
	{
	}
	
	
	//private void addDebugTextField()
	//{
	//	if (debugTextField)
	//		return;
	//		
	//	debugTextField = new TextField();
	//	addChild(debugTextField);
	//	
	//	debugTextField.y = 25;
	//	debugTextField.text = "";
	//	debugTextField.textColor = 0xffffff;
	//	debugTextField.selectable = false;
	//	debugTextField.wordWrap = false;
	//	debugTextField.multiline = false;
	//	debugTextField.autoSize = TextFieldAutoSize.LEFT;	
	//}
	
	public void clearDynamicLights()
	{
		Lights = new ArrayList<Light>();
		DirectionalLight = null;
	}
	
	public void addDynamicLight(Light l)
	{
		if (Lights != null && Lights.size() < getMaxLightAmount())
			Lights.add(l);
	}
	
	public void setDirectionalLight(Light l)
	{
		DirectionalLight = l;
	}
	
	public int getMaxLightAmount()
	{
		return 8;
	}
	
	public void setAmbientLight(ColorF c)
	{
		AmbientLight = c;
	}
	
	public void setFog(boolean enabled, float density, int color)
	{
		FogEnabled = enabled;
		FogColor.r = ColorTool.getRed(color) / 255.0f;
		FogColor.g = ColorTool.getGreen(color) / 255.0f;
		FogColor.b = ColorTool.getBlue(color) / 255.0f;
		FogDensity = density;
	}
	
	public void setProjection(Matrix4 m)
	{
		m.copyTo(Projection);
	}
	
	public Matrix4 getProjection()
	{
		return Projection;
	}
	
	public void setView(Matrix4 m)
	{
		m.copyTo(View);
	}
	
	public Matrix4 getView()
	{
		return View;
	}
	
	public void setWorld(Matrix4 m)
	{
		m.copyTo(World);	
	}
	
	
	public void setAllowPrecisionReduction(boolean bAllowPrecisionReduction)
	{
		// to be implemented in derived renderer if at all
	}
	
	public void setAutoPrecisionChangeEnabled(boolean bAllowPrecisionReduction)
	{
		// to be implemented in derived renderer if at all
	}
	
	
	public void setMaterialPrecision(float p)
	{
		// to be implemented in derived renderer if at all
	}
	
	public void setMaterial(Material mat,boolean zWriteEnabled)
	{
	
	}
	
	
	public void registerFrame()
	{
		fpsFrames += 1;
		int stopTime = FlaceTimer.getCurrentTimeMs();
		
		if (stopTime - fpsLastTime > 1000)
		{
			int fps = fpsFrames / (stopTime - fpsLastTime) * 1000;
			
			// done
			
			fpsLastTime = stopTime;
			fpsFrames = 0;
			lastMeasuredFPS = fps;
			
			doLicOverlayPositioning();
		}
	}
	
	
	protected void doLicOverlayPositioning()
	{
		if (LicOverlay == null)
			return;
			
		// lic overlay handling
		++LiceOverlaySecondCounter;
		if (LiceOverlaySecondCounter % 5 == 0)
		{
			int rnd = FlaceTimer.getCurrentTimeMs() % 3;
			switch(rnd)
			{
			case 0:
				LiceOverlayPosX = 0;
				LiceOverlayPosY = 0;
				break;
			case 1:
				LiceOverlayPosX = 0;
				LiceOverlayPosY = Height - (int)(LicOverlay.OriginalHeight * Config.Runtime_FontScaleFactor);
				break;
			case 2:
				LiceOverlayPosX = Width - (int)(LicOverlay.OriginalWidth * Config.Runtime_FontScaleFactor);
				LiceOverlayPosY = Height - (int)(LicOverlay.OriginalHeight * Config.Runtime_FontScaleFactor);
				break;
			}	

			if (LiceOverlaySecondCounter > 40)
			{
				rnd = (FlaceTimer.getCurrentTimeMs()*20) % (int)(Height - (LicOverlay.OriginalHeight * Config.Runtime_FontScaleFactor));
				LiceOverlayPosY = rnd;
			}
		}
	}

	public void beginScene(int backgroundColor)
	{
		// to be overridden in derived renderer			
	}
	
	
	public void endScene()
	{
		// to be overridden in derived renderer	
	}
	
			
	public void drawMesh(Mesh m,boolean zOrdered)
	{
		// to be overridden in derived renderer			
	}
	
	
	public void drawMeshBuffer(MeshBuffer buf,boolean zOrdered)
	{
		// to be overridden in derived renderer			
	}
	
	public void drawLimitedMeshBuffer(MeshBuffer buf, int indexCountToUse, boolean zOrdered)
	{
		// to be overridden in derived renderer			
	}
	
	
	public void draw3DLine(Vect3dF from,Vect3dF to,int color)
	{
		// to be overridden in derived renderer		
	}
	
	public void drawIndexedTriangleList(Material Mat, ArrayList<Integer> Indices, ArrayList<S3DVertexUnified> Vertices, boolean zOrdered)
	{
		// to be overridden in derived renderer		
	}
	
	
	public Vect2dF get2DPosFrom3DPos(Vect3dF pos3d)
	{
		Matrix4 mat = new Matrix4(false);
		Projection.copyTo(mat);
		mat = mat.multiply(View);
		//mat = mat.multiply(World);
		
		int hWidth = Width / 2;
		int hHeight = Height / 2;
		int render2DTranslationX = hWidth;
		int render2DTranslationY = hHeight;		
		
		Vect4dF v4df = new Vect4dF(pos3d.X, pos3d.Y, pos3d.Z, 1);
		mat.multiplyWith1x4Matrix(v4df);
		float zDiv = v4df.W == 0.0f ? 1.0f : (1.0f / v4df.W);
		
		if (v4df.Z < 0)
			return null;		

		Vect2dF ret = new Vect2dF();
				
		ret.X = hWidth * (v4df.X * zDiv) + render2DTranslationX;
		ret.Y = render2DTranslationY - (hHeight * (v4df.Y * zDiv));
		
		return ret;
	}
		
	
	/**
	 * Draws a 2d rectangle
	 * @param x {Number} x coordinate in pixels 
	 * @param y {Number} y coordinate in pixels 
	 * @param width {Number} width of the rectangle in pixels 
	 * @param height {Number} height of the rectangle in pixels 
	 * @param color {Number} color of the rectangle. See CL3D.createColor()
	 * @param blend {Boolean} (optional) set to true to enable alpha blending (using the alpha component of the color) and false not to blend
	 */
	public void draw2DRectangle(float x, float y, float width, float height, int color, boolean blend)
	{
		// to be implemented in sub class
	}
	
	/**
	 * Draws a 2d image
	 * @param x {Number} x coordinate in pixels 
	 * @param y {Number} y coordinate in pixels 
	 * @param width {Number} width of the rectangle in pixels 
	 * @param height {Number} height of the rectangle in pixels 
	 * @param tex {Texture} texture to draw
	 * @param blend {Boolean} (optional) set to true to enable alpha blending (using the alpha component of the color) and false not to blend
	 * @param shaderToUse (optional) shader to be used or null if the default shader should be used. Set this to something returned by getGLProgramFromMaterialType() for example.
	 */
	public void draw2DImage(float x, float y, float width, float height, FlaceTexture tex, boolean blend, RendererMaterialProgram shaderToUse, float srcRightX, float srcBottomY)
	{
		// to be implemented in sub class
	}
	
	/**
	 * Draws a 2d image
	 * */
	public void draw2DFontImage(float x, float y, float width, float height, FlaceTexture tex, int color)
	{
		// to be implemented in sub class
	}
	
	public FlaceTexture createTextureFrom2DBitmap(Bitmap bmp, boolean nonscaling)
	{
		// to be implemented in sub class
		return null;
	}
	
	public boolean ensureTextureIsLoaded(FlaceTexture tex)
	{
		// to be implemented in sub class
		return false;
	}
	
	// useful when updating a texture from a video without needing to recreate the texture object
	public void updateTextureFromBitmap(FlaceTexture tex)
	{
		// to be implemented in derived class
	}
	
	public FlaceTexture getRenderTarget()
	{
		// to be implemented in derived class
		return null;
	}
	
	
	public FlaceTexture addRenderTargetTexture(int sx, int sy)
	{
		// to be implemented in derived class
		return null;
	}
	
	public Boolean setRenderTarget(FlaceTexture texture, Boolean clearBackBuffer, Boolean clearZBuffer, int bgcolor)
	{
		// to be implemented in derived class
		return false;
	}
	
	public void setInvertedDepthTest(Boolean t)
	{
		InvertedDepthTest = t;
	}
		
	public int getNextHighestPowerOfTwo(int x)
	{
		--x;
		for (int i = 1; i < 32; i <<= 1) {
			x = x | x >> i;
		}
		return x + 1;
	}
	
	public int createMaterialType(String vertexShader, String fragmentShader, IShaderConstanctCallback callback, boolean blendEnabled, 
			int blendSrc, int blendDst)
	{
		// to be implemented in derived class
		return 0;
	}
	
	public int getLastBackgroundColor()
	{
		// to be overridden in derived renderer			
		return LastBackgroundColor;
	}

} // end class
