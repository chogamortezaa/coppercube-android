package com.ambiera.coppercubeplayer;

import android.opengl.GLES20;
	
public class WaterSurfaceSceneNode extends FlaceMeshSceneNode implements ISceneDrawAllCallback, IShaderConstanctCallback
{
	public int Details = 0;
	public Vect2dF WaterFlowDirection = new Vect2dF(1.0f, 1.0f);
	public double WaveLength = 0.5;
	public double WaveHeight = 0.5;
	public int WaterColor;
	public boolean ColorWhenUnderwater = true;
	public int UnderWaterColor;
	
	public boolean DrawDebugTexture;
	
	// runtime
	
	public int LastRTTUpdateTime = 0;
	public Matrix4 LastRTTUpdateViewMatrix = new Matrix4();
	public boolean CurrentlyRenderingIntoRTT = false;
	
	public Material Mat = new Material();
	
	public FlaceTexture RTTexture = null;
	public Matrix4 FrustumCullingProjection = null;
	
	private boolean PreparedForRendering = false;
	
	public WaterSurfaceSceneNode()
	{
		Mat.Lighting = false;
		Mat.Type = -1;
		Mat.Backfaceculling = false;
	}
	
	 public void OnRegisterSceneNode(SceneManager mgr)
	{		
		if (this.Visible)
		{
			mgr.registerNodeForRendering(this, SceneManager.REGISTER_MODE_TRANSPARENT);
			
			// also, register for RTT rendering, so we can update our render texture. But only
			// do this every few frames, if possible

			CameraSceneNode cam = mgr.getActiveCamera();
			int now = FlaceTimer.getTime();

			boolean bNeedsRTTUpdate = false;		

			if (this.LastRTTUpdateTime != 0)
				bNeedsRTTUpdate = true;
			else
			{
				int updateEveryMs = 100;

				if (cam != null)
				{
					// based on distance from camera, update not that often

					Vect3dF camWorldPos = cam.getAbsolutePosition();
					double waterSize = this.getBoundingBox().getExtent().getLength();				
					Vect3dF pos = this.getAbsolutePosition();
					double centerDistanceFromCamera = pos.getDistanceTo(camWorldPos);

					if (centerDistanceFromCamera > waterSize)
						updateEveryMs *= (centerDistanceFromCamera / waterSize);

					if (updateEveryMs > 1000)
						updateEveryMs = 1000;

					// also, update if camera position / rotation changed a lot 
				
					if (!cam.ViewMatrix.equals(this.LastRTTUpdateViewMatrix))
						updateEveryMs = 10;

					this.LastRTTUpdateViewMatrix = cam.ViewMatrix.clone();
				}

				bNeedsRTTUpdate = this.LastRTTUpdateTime + updateEveryMs < now;
			}

			if (bNeedsRTTUpdate)
			{
				this.LastRTTUpdateTime = now;
				mgr.registerNodeForRendering(this, SceneManager.REGISTER_MODE_RTT);
			}

			// register for water color if camera is below water surface
			
			if (this.DrawDebugTexture)
				mgr.registerNodeForRendering(this, SceneManager.REGISTER_MODE_2DOVERLAY);
			else
			if (cam != null)
			{
				Vect3dF camPos = cam.getAbsolutePosition();
				Vect3dF waterPos = this.getAbsolutePosition();
				if (camPos.Y < waterPos.Y)
				{
					Box3dF box = this.getTransformedBoundingBox();
					if (camPos.X >= box.MinEdge.X && camPos.X <= box.MaxEdge.X &&
						camPos.Z >= box.MinEdge.Z && camPos.Z <= box.MaxEdge.Z)
					{
						mgr.registerNodeForRendering(this, SceneManager.REGISTER_MODE_2DOVERLAY);
					}
				}
			}
		}
	}
	
	// returns true if something was changed
	 public boolean OnAnimate(SceneManager mgr,int timeMs)
	{
		super.OnAnimate(mgr, timeMs);				
		return true; // water is animated, so force redraw
	}	
	
	
	public void render(Renderer renderer)
	{
		CameraSceneNode cam = TheSceneManager.getActiveCamera();
		
		if (cam == null || OwnedMesh == null)
			return;
			
		// skip if the mesh isn't visible in the frustum
		
		ViewFrustrum frustrum = TheSceneManager.getCurrentCameraFrustrum();
		if (frustrum != null && TheSceneManager.getCurrentRenderMode() != SceneManager.RENDER_MODE_2DOVERLAY)
		{
			if (!frustrum.isBoxInside(this.getTransformedBoundingBox()))
				return;
		}
		
		// draw
		
		if (TheSceneManager.getCurrentRenderMode() == SceneManager.REGISTER_MODE_TRANSPARENT)
		{
			if (this.Mat.Type == -1 || this.RTTexture == null)
				return;
				
			// render normally

			if (!this.CurrentlyRenderingIntoRTT)
			{
				renderer.setWorld(this.AbsoluteTransformation);
				
				Mesh mesh = this.OwnedMesh;
				if (mesh == null)
					return;

				this.Box = mesh.Box;
				this.Mat.Tex1 = this.RTTexture;

				if (mesh.MeshBuffers != null && mesh.MeshBuffers.size() > 0)
					this.Mat.Tex2 = mesh.MeshBuffers.get(0).Mat.Tex1;
				
				for (int i=0; i<mesh.MeshBuffers.size(); ++i)
				{
					MeshBuffer mb = mesh.MeshBuffers.get(i);
					if (mb != null)
					{
						renderer.setMaterial(this.Mat, true);
						renderer.drawMeshBuffer(mb, true);
					}
				}
			}
		}
		else
		if (TheSceneManager.getCurrentRenderMode() == SceneManager.REGISTER_MODE_RTT)
		{
			// render scene into our RTT

			if (!this.prepareForRendering(renderer))
				return;

			FlaceTexture oldRenderTarget = renderer.getRenderTarget();

			renderer.setInvertedDepthTest(true);

			if (renderer.setRenderTarget(this.RTTexture, true, true, renderer.getLastBackgroundColor()))
			{
				this.CurrentlyRenderingIntoRTT = true;

				// set reflection and culling matrices

				Matrix4 origProjection = cam.Projection;
				Matrix4 origView = cam.ViewMatrix;
				Vect3dF origUpVector = cam.UpVector;
				Vect3dF origTarget = cam.Target;
				Vect3dF origPosition = cam.Pos;
				boolean origBinding = cam.TargetAndRotationAreBound;
				boolean origByUser = cam.ViewMatrixIsSetByUser;

				cam.ViewMatrixIsSetByUser = true;
				cam.TargetAndRotationAreBound = false;

				float planeY = this.getAbsolutePosition().Y;
			
				Vect3dF reflTarget = origTarget.clone();
				Vect3dF reflPosition = origPosition.clone();

				reflPosition.Y = -origPosition.Y + 2.0f * planeY; //position of the water
				cam.Pos = reflPosition;

				reflTarget.Y = -origTarget.Y + 2.0f * planeY;
				cam.Target = reflTarget;
				
				Matrix4 viewMatrixRefl = new Matrix4();
				viewMatrixRefl.buildCameraLookAtMatrixLH(reflPosition, reflTarget, new Vect3dF(0.0f, 1.0f, 0.0f));
				cam.ViewMatrix = viewMatrixRefl;

				
				// cull by plane

				Plane3DF reflectionPlane = new Plane3DF();
				reflectionPlane.setPlane(new Vect3dF(0,planeY,0), new Vect3dF(0f, 1.0f, 0.0f));

				Plane3DF reflectionPlaneInCameraSpace = reflectionPlane.clone();
				viewMatrixRefl.transformPlane(reflectionPlaneInCameraSpace);
				
				Matrix4 culledProjection = new Matrix4();
				culledProjection = origProjection.clone();
				
				{
					Matrix4 m = culledProjection;
					float x = Core.sgn(reflectionPlaneInCameraSpace.Normal.X + m.m08) / m.m00;
					float y = Core.sgn(reflectionPlaneInCameraSpace.Normal.Y + m.m09) / m.m05;
					float z = -1.0f;
					float w = (1.0f + m.m10) / m.m14;

					float dotproduct = -2.0f / (x * reflectionPlaneInCameraSpace.Normal.X +
							  y * reflectionPlaneInCameraSpace.Normal.Y + 
							  z * reflectionPlaneInCameraSpace.Normal.Z +
							  w * reflectionPlaneInCameraSpace.D);					

					m.m02 = reflectionPlaneInCameraSpace.Normal.X * dotproduct;
					m.m06 = reflectionPlaneInCameraSpace.Normal.Y * dotproduct;
					m.m10 = (reflectionPlaneInCameraSpace.Normal.Z * dotproduct) + 1.0f;
					m.m14 = reflectionPlaneInCameraSpace.D * dotproduct;
				}			
				
				this.FrustumCullingProjection = culledProjection;				


				// draw everything

				TheSceneManager.drawRegistered3DNodes(renderer, this);	

				// reset old view and settings

				cam.ViewMatrixIsSetByUser = origByUser;
				cam.Projection = origProjection;
				cam.ViewMatrix = origView;
				cam.Target = origTarget;
				cam.Pos =  origPosition;
				cam.UpVector = origUpVector;
				cam.TargetAndRotationAreBound = origBinding;
				
				renderer.setInvertedDepthTest(false);
				renderer.setRenderTarget(oldRenderTarget, false, true, renderer.getLastBackgroundColor());

				this.CurrentlyRenderingIntoRTT = false;
			} 

			renderer.setInvertedDepthTest(false); // set back
		}		
		else
		if (TheSceneManager.getCurrentRenderMode() == SceneManager.RENDER_MODE_2DOVERLAY && !this.CurrentlyRenderingIntoRTT)
		{
			if (this.ColorWhenUnderwater && !this.DrawDebugTexture)
				renderer.draw2DRectangle(0, 0, renderer.getViewWidth(), renderer.getViewHeight(), this.UnderWaterColor, true);
				
			if (this.DrawDebugTexture)
				renderer.draw2DImage(10.0f, 10.0f, 250.0f, 200.0f, this.RTTexture, false, null, 0.0f, 0.0f);
		}
	}
	
	 public SceneNode createClone(SceneNode newparent,int oldNodeId,int newNodeId)
	{
		WaterSurfaceSceneNode c = new WaterSurfaceSceneNode();
		cloneMembers(c, newparent, oldNodeId, newNodeId);
			
		c.OwnedMesh = OwnedMesh;
		c.ReadonlyMaterials = ReadonlyMaterials;
				
		if (Box != null)
			c.Box = Box.clone();
		
		return c;
	}
	
	public boolean prepareForRendering(Renderer renderer)
	{
		if (this.PreparedForRendering)
			return this.RTTexture != null;

		this.PreparedForRendering = true;
		
		this.initRTT(renderer);
		
		if (this.RTTexture == null)
			return false;
							
		Mat.Type = 0; // solid, for debugging only
		
		this.Mat.Type = renderer.createMaterialType(
			this.vs_water, this.fs_water,  this,
			true, GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
			
		return true;
	}
	
	public void initRTT(Renderer renderer)
	{
		if (renderer == null)
			return;

		int sx = renderer.getViewWidth();
		int sy = renderer.getViewHeight();
		int rttX = 512;
		int rttY = 512;

		switch(this.Details)
		{
		case 0: // high
			rttX = sx / 2; rttY = sy / 2;
			break;
		case 1: // middle
			rttX = sx / 3; rttY = sy / 3;
			break;
		case 2: // low
			rttX = sx / 4; rttY = sy / 4;
			break;
		};
		
		rttX = renderer.getNextHighestPowerOfTwo(rttX);
		rttY = renderer.getNextHighestPowerOfTwo(rttY);
		
		rttX = Math.min(rttX, rttY);
		rttY = Math.min(rttX, rttY);

		if (rttX < 64) rttX = 64;
		if (rttY < 64) rttY = 64;

		this.RTTexture = renderer.addRenderTargetTexture(rttX, rttY);
	}
	
	public void OnSetContants(Renderer renderer)
	{			
		RendererOpenGLES2 r = (RendererOpenGLES2)renderer;
		if (r == null)
			return;
		
		RendererMaterialProgram program = r.getCurrentProgram();
		
		int locWaterFlowDir = GLES20.glGetUniformLocation(program.programId, "mWaveMovement");
		
		float now = (FlaceTimer.getTime() / 1000.0f);
		
		GLES20.glUniform2f(locWaterFlowDir, WaterFlowDirection.X * now, WaterFlowDirection.Y * now);
		
		
		
		int locWaterWaveHeight = GLES20.glGetUniformLocation(program.programId, "mWaveHeight");		
				
		GLES20.glUniform1f(locWaterWaveHeight, (float)WaveHeight);
		
		int locWaterWaveLenght = GLES20.glGetUniformLocation(program.programId, "mWaveLength");		
		
		GLES20.glUniform1f(locWaterWaveLenght, (float)WaveLength * 100.0f);
		
		
		int locWaterColor = GLES20.glGetUniformLocation(program.programId, "mWaterColor");		
		
		float RGBTOFLOAT = 1.0f / 255.0f;
		float red = ColorTool.getRed(WaterColor) * RGBTOFLOAT;
		float g = ColorTool.getGreen(WaterColor) * RGBTOFLOAT;
		float b = ColorTool.getBlue(WaterColor) * RGBTOFLOAT;
		float a = ColorTool.getAlpha(WaterColor) * RGBTOFLOAT;
		
		GLES20.glUniform4f(locWaterColor, red, g, b, a);
		
	}
	
	public void OnAfterDrawSkyboxes(Renderer renderer)
	{
		renderer.setProjection(this.FrustumCullingProjection);
	}
	
	public String getTypeAsString()
	{
		return "water";
	}
	
	
	protected final String vs_water = 
			"#ifdef GL_ES												\n" +
			"precision highp float;										\n" +
			"#endif														\n" +
			"uniform mat4 worldviewproj;								\n" +
			"uniform float mWaveLength;									\n" +
			"uniform vec2 mWaveMovement;								\n" +
			"															\n" +
			"attribute vec4 vPosition;									\n" +
		    "attribute vec4 vNormal;									\n" +
			"															\n" +
			"varying vec2 WavesTexCoord;								\n" +
			"varying vec3 TexCoord;										\n" +
			"															\n" +
		    "void main()												\n" +
		    "{															\n" +
			"	vec4 pos = worldviewproj * vPosition;					\n" +
		    "    gl_Position = pos;										\n" +
			"	WavesTexCoord = (vPosition.xz / mWaveLength) + mWaveMovement;	\n" +
			"	TexCoord.x = 0.5 * (pos.w + pos.x);						\n" +
			"	TexCoord.y = 0.5 * (pos.w + pos.y);						\n" +
			"	TexCoord.z = pos.w;										\n" +
		    "}															\n";
	
				
	protected final String fs_water = 
			"#ifdef GL_ES												\n" +
			"precision highp float;										\n" +
			"#endif														\n" +
			"uniform sampler2D texture1;								\n" +
			"uniform sampler2D texture2;								\n" +
			"uniform float		mWaveHeight;							\n" +
			"uniform vec4		mWaterColor;							\n" +
			"															\n" +
		    "varying vec2 WavesTexCoord;								\n" +
			"varying vec3 TexCoord;										\n" +
			"															\n" +
		    "void main()												\n" +
		    "{															\n" +
			"	vec4 normalClr = texture2D(texture2, WavesTexCoord.xy);	\n" +
			"	vec2 waveMovement = mWaveHeight * (normalClr.xy - 0.5);	\n" +
			"															\n" +
			"	vec2 projTexCoord = clamp((TexCoord.xy / TexCoord.z) + waveMovement, 0.0, 1.0);		\n" +
			"	vec4 reflectiveColor = texture2D(texture1, vec2(projTexCoord.x, -projTexCoord.y) );	\n" +
			"															\n" +
			"	gl_FragColor = mWaterColor * reflectiveColor;			\n" +
			"	gl_FragColor.a = mWaterColor.a;							\n" +
		    "}															";
}

