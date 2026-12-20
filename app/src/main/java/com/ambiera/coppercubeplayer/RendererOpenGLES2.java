package com.ambiera.coppercubeplayer;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.util.ArrayList;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.util.DisplayMetrics;
import android.util.Log;

// renderer using the hardware 3d system starting with flash 11
public class RendererOpenGLES2 extends Renderer implements GLSurfaceView.Renderer
{		
	protected RendererMaterialProgram[] MaterialPrograms;
	protected RendererMaterialProgram[] MaterialProgramsWithLight;
	protected RendererMaterialProgram[] MaterialProgramsFog;
	protected RendererMaterialProgram[] MaterialProgramsWithLightFog;
	private ArrayList<RendererMaterialProgram> ExternallyCreatedMaterialPrograms;
	
	RendererMaterialProgram ProgramStandardMaterial;
	RendererMaterialProgram Program2DDrawingColorOnly;
	RendererMaterialProgram Program2DDrawingTextureOnly;
	RendererMaterialProgram Program2DDrawingCanvasFontColor;
	
	private TextureManager TheTextureManager = null;
	private DisplayEngineBase TheDisplayEngine;
	private RendererMaterialProgram currentGLProgram; 
	private FpsCounter counter = new FpsCounter();
	private int currentInstanceId = 1;
	private int createdShaderInstanceId = 0;
	private int LoadedTextureCount = 0;
	
	private FlaceTexture LastRenderTarget;
				
	public RendererOpenGLES2(DisplayEngineBase d, int sizex, int sizey, TextureManager theTexureManager)
	{		
		super(sizex, sizey);
		
		LastRenderTarget = null;
		TheDisplayEngine = d;
		TheTextureManager = theTexureManager;
		MaterialPrograms = new RendererMaterialProgram[Material.EMT_COUNT];
		MaterialProgramsWithLight = new RendererMaterialProgram[Material.EMT_COUNT];
		MaterialProgramsFog = new RendererMaterialProgram[Material.EMT_COUNT];
		MaterialProgramsWithLightFog = new RendererMaterialProgram[Material.EMT_COUNT];
		ExternallyCreatedMaterialPrograms = new ArrayList<RendererMaterialProgram>();
		
		AmbientLight = new ColorF();
		AmbientLight.r = 0.0f;
		AmbientLight.g = 0.0f;
		AmbientLight.b = 0.0f;
	}		
	
	public RendererMaterialProgram getCurrentProgram()
	{
		return currentGLProgram;
	}
	
	//@Override
    public void onDrawFrame(GL10 unused) 
	{
    	// this is called by android when it thinks it has enough resources to draw a frame.
    	// Use callback of the display engine to draw everything here.
    	
    	try
    	{
    		this.TheDisplayEngine.onEnterFrame();
    	}
    	catch(OutOfMemoryError memerr)
    	{
    		CopperCubePlayerActivity.lastActitivy.showOutOfMemoryDialog();
    	}
    	catch(Throwable e)
		{
		
		}
    }	
    
    
    @Override
    public void surfaceDestroyed()
	{
		// simply reset context. 
    	
    	Debug.print("surfaceDestroyed - OpenGLES");
    	
    	LoadedTextureCount = 0;				
		++currentInstanceId;
	}


	public void onSurfaceChanged(GL10 gl, int width, int height) 
	{
		// surface size has changed.
		
		Debug.print("On Surface changed" + width + " x " + height);
		
		GLES20.glViewport(0, 0, width, height);
		
		Width = width;
		Height = height;
	}
	
	
	//@Override
    public void onSurfaceCreated(GL10 unused, EGLConfig config) 
    {
    	 // Set the background frame color
        GLES20.glClearColor(0.0f, 1.0f, 0.0f, 1.0f);
        
    	Debug.print("onSurfaceCreated - OpenGLES");
    	
    	// called when the Android device wakes up. All OpenGL textures and buffers have been deleted since then.
    	// so we need to recreate them here.     
    	
		if (currentInstanceId != createdShaderInstanceId)
		{
			createdShaderInstanceId = currentInstanceId;
			Debug.print("recreating shaders.");
			createShaders();			
		}
    }
	
	
	private void createShaders()
	{
		// create all shaders with static or no lighting
		
		ProgramStandardMaterial = createMaterialTypeInternal(vs_shader_normaltransform, fs_shader_onlyfirsttexture_gouraud);
		
		RendererMaterialProgram programLightmapMaterial = createMaterialTypeInternal(vs_shader_normaltransform, fs_shader_lightmapcombine);
		RendererMaterialProgram programLightmapMaterial_m4 = createMaterialTypeInternal(vs_shader_normaltransform, fs_shader_lightmapcombine_m4);
		RendererMaterialProgram programTransparentAlphaChannel = createMaterialTypeInternal(vs_shader_normaltransform, fs_shader_onlyfirsttexture_gouraud, true, GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
		RendererMaterialProgram programTransparentAlphaChannelRef = createMaterialTypeInternal(vs_shader_normaltransform, fs_shader_onlyfirsttexture_gouraud_alpharef, true, GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
		RendererMaterialProgram programTransparentAlphaChannelRefMoveGrass = createMaterialTypeInternal(vs_shader_normaltransform_movegrass, fs_shader_onlyfirsttexture_gouraud_alpharef, true, GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
		RendererMaterialProgram programTransparentAdd = createMaterialTypeInternal(vs_shader_normaltransform, fs_shader_onlyfirsttexture_gouraud, true, GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_COLOR);
		RendererMaterialProgram programReflectionMaterial = createMaterialTypeInternal(vs_shader_reflectiontransform, fs_shader_lightmapcombine);
		RendererMaterialProgram programTranspReflectionMaterial = createMaterialTypeInternal(vs_shader_reflectiontransform, fs_shader_lightmapcombine, true, GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
		RendererMaterialProgram programGouraudShaded = createMaterialTypeInternal(vs_shader_normaltransform_gouraud, fs_shader_onlyfirsttexture_gouraud);
		RendererMaterialProgram programNormalmappedMaterial = createMaterialTypeInternal(vs_shader_normalmappedtransform, fs_shader_normalmapped);
		RendererMaterialProgram programSolidVertexAlphaTwoTextureBlendMaterial = createMaterialTypeInternal(vs_shader_normaltransform, fs_shader_vertex_alpha_two_textureblend);
		
		Program2DDrawingColorOnly = createMaterialTypeInternal(vs_shader_2ddrawing_coloronly, fs_shader_simplecolor);
		Program2DDrawingTextureOnly = createMaterialTypeInternal(vs_shader_2ddrawing_texture, fs_shader_onlyfirsttexture);
		Program2DDrawingCanvasFontColor = createMaterialTypeInternal(vs_shader_2ddrawing_texture, fs_shader_2ddrawing_canvasfont);
				
		MaterialPrograms[Material.EMT_SOLID] = ProgramStandardMaterial;
		MaterialPrograms[Material.EMT_SOLID+1] = ProgramStandardMaterial;
		MaterialPrograms[Material.EMT_LIGHTMAP] = programLightmapMaterial;
		MaterialPrograms[Material.EMT_LIGHTMAP+1] = programLightmapMaterial;
		MaterialPrograms[Material.EMT_LIGHTMAP+2] = programLightmapMaterial;
		MaterialPrograms[Material.EMT_LIGHTMAP+3] = programLightmapMaterial_m4;
		MaterialPrograms[Material.EMT_TRANSPARENT_ADD_COLOR] = programTransparentAdd;
		MaterialPrograms[Material.EMT_TRANSPARENT_ALPHA_CHANNEL] = programTransparentAlphaChannel;
		MaterialPrograms[Material.EMT_TRANSPARENT_ALPHA_CHANNEL_REF] = programTransparentAlphaChannelRef;
		MaterialPrograms[Material.EMT_REFLECTION_2_LAYER] = programReflectionMaterial;
		MaterialPrograms[Material.EMT_TRANSPARENT_REFLECTION_2_LAYER] = programTranspReflectionMaterial;
		MaterialPrograms[Material.EMT_NORMAL_MAP_SOLID] = programNormalmappedMaterial; 	
		MaterialPrograms[Material.EMT_SOLID_VERTEX_ALPHA_TWO_TEXTURE_BLEND] = programSolidVertexAlphaTwoTextureBlendMaterial;
		MaterialPrograms[Material.EMT_TRANSPARENT_ALPHA_CHANNEL_REF_MOVING_GRASS] = programTransparentAlphaChannelRefMoveGrass;
		
		// EMT_ONETEXTURE_BLEND
		MaterialPrograms[23] = programGouraudShaded;
		MaterialPrograms[Material.EMT_TRANSPARENT_ALPHA_CHANNEL_AND_VERTEX_ALPHA] = ProgramStandardMaterial; // also unsupported
		
		// now do the same with materials with lighting
		
		RendererMaterialProgram programStandardMaterial = createMaterialTypeInternal(vs_shader_normaltransform_with_light, fs_shader_onlyfirsttexture_gouraud);
		programTransparentAlphaChannel = createMaterialTypeInternal(vs_shader_normaltransform_with_light, fs_shader_onlyfirsttexture_gouraud, true, GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
		programTransparentAlphaChannelRef = createMaterialTypeInternal(vs_shader_normaltransform_with_light, fs_shader_onlyfirsttexture_gouraud_alpharef, true, GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
		programTransparentAlphaChannelRefMoveGrass = createMaterialTypeInternal(vs_shader_normaltransform_with_light_movegrass, fs_shader_onlyfirsttexture_gouraud_alpharef, true, GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
		programTransparentAdd = createMaterialTypeInternal(vs_shader_normaltransform_with_light, fs_shader_onlyfirsttexture_gouraud, true, GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_COLOR);
		
		programReflectionMaterial = createMaterialTypeInternal(vs_shader_reflectiontransform_with_light, fs_shader_lightmapcombine_gouraud);
		programTranspReflectionMaterial = createMaterialTypeInternal(vs_shader_reflectiontransform_with_light, fs_shader_lightmapcombine_gouraud, true, GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
		
		programSolidVertexAlphaTwoTextureBlendMaterial = createMaterialTypeInternal(vs_shader_normaltransform_with_light, fs_shader_vertex_alpha_two_textureblend);
		
		MaterialProgramsWithLight[Material.EMT_SOLID] = programStandardMaterial;
		MaterialProgramsWithLight[Material.EMT_SOLID+1] = programStandardMaterial;
		MaterialProgramsWithLight[Material.EMT_LIGHTMAP] = programLightmapMaterial;
		MaterialProgramsWithLight[Material.EMT_LIGHTMAP+1] = programLightmapMaterial;
		MaterialProgramsWithLight[Material.EMT_LIGHTMAP+2] = programLightmapMaterial;
		MaterialProgramsWithLight[Material.EMT_LIGHTMAP+3] = programLightmapMaterial_m4;
		MaterialProgramsWithLight[Material.EMT_TRANSPARENT_ADD_COLOR] = programTransparentAdd;
		MaterialProgramsWithLight[Material.EMT_TRANSPARENT_ALPHA_CHANNEL] = programTransparentAlphaChannel;
		MaterialProgramsWithLight[Material.EMT_TRANSPARENT_ALPHA_CHANNEL_REF] = programTransparentAlphaChannelRef;
		MaterialProgramsWithLight[Material.EMT_REFLECTION_2_LAYER] = programReflectionMaterial;
		MaterialProgramsWithLight[Material.EMT_TRANSPARENT_REFLECTION_2_LAYER] = programTranspReflectionMaterial;
		MaterialProgramsWithLight[Material.EMT_NORMAL_MAP_SOLID] = programNormalmappedMaterial;
		MaterialProgramsWithLight[Material.EMT_TRANSPARENT_ALPHA_CHANNEL_AND_VERTEX_ALPHA] = programStandardMaterial; // also unsupported
		MaterialProgramsWithLight[Material.EMT_SOLID_VERTEX_ALPHA_TWO_TEXTURE_BLEND] = programSolidVertexAlphaTwoTextureBlendMaterial;
		MaterialProgramsWithLight[Material.EMT_TRANSPARENT_ALPHA_CHANNEL_REF_MOVING_GRASS] = programTransparentAlphaChannelRefMoveGrass;
		
		
		// now create both material types also with fog support
		
		RendererMaterialProgram programStandardMaterialFog = createMaterialTypeInternal(vs_shader_normaltransform, fs_shader_onlyfirsttexture_gouraud_fog);
		
		RendererMaterialProgram programLightmapMaterialFog = createMaterialTypeInternal(vs_shader_normaltransform, fs_shader_lightmapcombine_fog);
		RendererMaterialProgram programLightmapMaterial_m4Fog = createMaterialTypeInternal(vs_shader_normaltransform, fs_shader_lightmapcombine_m4_fog);
		RendererMaterialProgram programTransparentAlphaChannelFog = createMaterialTypeInternal(vs_shader_normaltransform, fs_shader_onlyfirsttexture_gouraud_fog, true, GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
		RendererMaterialProgram programTransparentAlphaChannelRefFog = createMaterialTypeInternal(vs_shader_normaltransform, fs_shader_onlyfirsttexture_gouraud_alpharef_fog, true, GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
		RendererMaterialProgram programTransparentAlphaChannelRefFogMoveGrass = createMaterialTypeInternal(vs_shader_normaltransform, fs_shader_onlyfirsttexture_gouraud_alpharef_fog, true, GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
		RendererMaterialProgram programTransparentAddFog = createMaterialTypeInternal(vs_shader_normaltransform, fs_shader_onlyfirsttexture_gouraud_fog, true, GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_COLOR);
		RendererMaterialProgram programReflectionMaterialFog = createMaterialTypeInternal(vs_shader_reflectiontransform, fs_shader_lightmapcombine_fog);
		RendererMaterialProgram programTranspReflectionMaterialFog = createMaterialTypeInternal(vs_shader_reflectiontransform, fs_shader_lightmapcombine_fog, true, GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
		RendererMaterialProgram programGouraudShadedFog = createMaterialTypeInternal(vs_shader_normaltransform_gouraud, fs_shader_onlyfirsttexture_gouraud_fog);
		RendererMaterialProgram programNormalmappedMaterialFog = createMaterialTypeInternal(vs_shader_normalmappedtransform, fs_shader_normalmapped);
		RendererMaterialProgram programSolidVertexAlphaTwoTextureBlendMaterialFog = createMaterialTypeInternal(vs_shader_normaltransform, fs_shader_vertex_alpha_two_textureblend_fog);
						
		MaterialProgramsFog[Material.EMT_SOLID] = programStandardMaterialFog;
		MaterialProgramsFog[Material.EMT_SOLID+1] = programStandardMaterialFog;
		MaterialProgramsFog[Material.EMT_LIGHTMAP] = programLightmapMaterialFog;
		MaterialProgramsFog[Material.EMT_LIGHTMAP+1] = programLightmapMaterialFog;
		MaterialProgramsFog[Material.EMT_LIGHTMAP+2] = programLightmapMaterialFog;
		MaterialProgramsFog[Material.EMT_LIGHTMAP+3] = programLightmapMaterial_m4Fog;
		MaterialProgramsFog[Material.EMT_TRANSPARENT_ADD_COLOR] = programTransparentAddFog;
		MaterialProgramsFog[Material.EMT_TRANSPARENT_ALPHA_CHANNEL] = programTransparentAlphaChannelFog;
		MaterialProgramsFog[Material.EMT_TRANSPARENT_ALPHA_CHANNEL_REF] = programTransparentAlphaChannelRefFog;
		MaterialProgramsFog[Material.EMT_REFLECTION_2_LAYER] = programReflectionMaterialFog;
		MaterialProgramsFog[Material.EMT_TRANSPARENT_REFLECTION_2_LAYER] = programTranspReflectionMaterialFog;
		MaterialProgramsFog[Material.EMT_NORMAL_MAP_SOLID] = programNormalmappedMaterialFog; 	
		MaterialProgramsFog[Material.EMT_SOLID_VERTEX_ALPHA_TWO_TEXTURE_BLEND] = programSolidVertexAlphaTwoTextureBlendMaterialFog;
		MaterialProgramsFog[Material.EMT_TRANSPARENT_ALPHA_CHANNEL_REF_MOVING_GRASS] = programTransparentAlphaChannelRefFogMoveGrass;
		
		// EMT_ONETEXTURE_BLEND
		MaterialProgramsFog[23] = programGouraudShadedFog;
		MaterialProgramsFog[Material.EMT_TRANSPARENT_ALPHA_CHANNEL_AND_VERTEX_ALPHA] = programStandardMaterialFog; // also unsupported
		
		
		// dynamic light shaders with fog support
		
		programStandardMaterialFog = createMaterialTypeInternal(vs_shader_normaltransform_with_light, fs_shader_onlyfirsttexture_gouraud_fog);
		programTransparentAlphaChannelFog = createMaterialTypeInternal(vs_shader_normaltransform_with_light, fs_shader_onlyfirsttexture_gouraud_fog, true, GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
		programTransparentAlphaChannelRefFog = createMaterialTypeInternal(vs_shader_normaltransform_with_light, fs_shader_onlyfirsttexture_gouraud_alpharef_fog, true, GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
		programTransparentAlphaChannelRefFogMoveGrass = createMaterialTypeInternal(vs_shader_normaltransform_with_light_movegrass, fs_shader_onlyfirsttexture_gouraud_alpharef_fog, true, GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
		programTransparentAddFog = createMaterialTypeInternal(vs_shader_normaltransform_with_light, fs_shader_onlyfirsttexture_gouraud_fog, true, GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_COLOR);
		
		programReflectionMaterialFog = createMaterialTypeInternal(vs_shader_reflectiontransform_with_light, fs_shader_lightmapcombine_gouraud_fog);
		programTranspReflectionMaterialFog = createMaterialTypeInternal(vs_shader_reflectiontransform_with_light, fs_shader_lightmapcombine_gouraud_fog, true, GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
		
		programSolidVertexAlphaTwoTextureBlendMaterialFog = createMaterialTypeInternal(vs_shader_normaltransform_with_light, fs_shader_vertex_alpha_two_textureblend_fog);
		
		MaterialProgramsWithLightFog[Material.EMT_SOLID] = programStandardMaterialFog;
		MaterialProgramsWithLightFog[Material.EMT_SOLID+1] = programStandardMaterialFog;
		MaterialProgramsWithLightFog[Material.EMT_LIGHTMAP] = programLightmapMaterialFog;
		MaterialProgramsWithLightFog[Material.EMT_LIGHTMAP+1] = programLightmapMaterialFog;
		MaterialProgramsWithLightFog[Material.EMT_LIGHTMAP+2] = programLightmapMaterialFog;
		MaterialProgramsWithLightFog[Material.EMT_LIGHTMAP+3] = programLightmapMaterial_m4Fog;
		MaterialProgramsWithLightFog[Material.EMT_TRANSPARENT_ADD_COLOR] = programTransparentAddFog;
		MaterialProgramsWithLightFog[Material.EMT_TRANSPARENT_ALPHA_CHANNEL] = programTransparentAlphaChannelFog;
		MaterialProgramsWithLightFog[Material.EMT_TRANSPARENT_ALPHA_CHANNEL_REF] = programTransparentAlphaChannelRefFog;
		MaterialProgramsWithLightFog[Material.EMT_REFLECTION_2_LAYER] = programReflectionMaterialFog;
		MaterialProgramsWithLightFog[Material.EMT_TRANSPARENT_REFLECTION_2_LAYER] = programTranspReflectionMaterialFog;
		MaterialProgramsWithLightFog[Material.EMT_NORMAL_MAP_SOLID] = programNormalmappedMaterialFog;
		MaterialProgramsWithLightFog[Material.EMT_TRANSPARENT_ALPHA_CHANNEL_AND_VERTEX_ALPHA] = programStandardMaterialFog; // also unsupported
		MaterialProgramsWithLightFog[Material.EMT_SOLID_VERTEX_ALPHA_TWO_TEXTURE_BLEND] = programSolidVertexAlphaTwoTextureBlendMaterialFog;
		MaterialProgramsWithLightFog[Material.EMT_TRANSPARENT_ALPHA_CHANNEL_REF_MOVING_GRASS] = programTransparentAlphaChannelRefFogMoveGrass;
	}
	
	
	public int createMaterialType(String vertexShader, String fragmentShader, IShaderConstanctCallback callback, boolean blendEnabled, 
			int blendSrc, int blendDst)
	{
		RendererMaterialProgram p = createMaterialTypeInternal(vertexShader, fragmentShader, blendEnabled, blendSrc, blendDst);
		
		if (p != null)
		{
			p.ShaderCallback = callback;
			ExternallyCreatedMaterialPrograms.add(p);
		
			return ExternallyCreatedMaterialPrograms.size() + Material.EMT_COUNT - 1;
		}
		
		return -1;
	}
	
	
	private RendererMaterialProgram createMaterialTypeInternal(String vsshader, String fsshader)
	{
		return createMaterialTypeInternal(vsshader, fsshader, false, 0, 0);
	}
	
	
	private RendererMaterialProgram createMaterialTypeInternal(String vsshader, String fsshader, boolean blendenabled, int blendsfactor, int blenddfactor)
	{
		RendererMaterialProgram program = this.createShaderProgram(vsshader, fsshader);
		if (program != null)
		{
			// store blend mode
			program.blendenabled = blendenabled ? blendenabled : false;
			program.blendsfactor = blendsfactor;
			program.blenddfactor = blenddfactor;
						
			// store preset shader attribute locations
			program.locWorldViewProj 			= GLES20.glGetUniformLocation(program.programId, "worldviewproj");
			program.locNormalMatrix 			= GLES20.glGetUniformLocation(program.programId, "normaltransform");
			program.locModelViewMatrix 			= GLES20.glGetUniformLocation(program.programId, "modelviewtransform");
			program.locLightPositions 			= GLES20.glGetUniformLocation(program.programId, "arrLightPositions");
			program.locLightColors 				= GLES20.glGetUniformLocation(program.programId, "arrLightColors");
			program.locModelWorldMatrix 		= GLES20.glGetUniformLocation(program.programId, "worldtransform");
			program.locDirectionalLight 		= GLES20.glGetUniformLocation(program.programId, "vecDirLight");
			program.locDirectionalLightColor 	= GLES20.glGetUniformLocation(program.programId, "colorDirLight");
			program.locFogColor 				= GLES20.glGetUniformLocation(program.programId, "fogColor");
			program.locFogDensity 				= GLES20.glGetUniformLocation(program.programId, "fogDensity");
			program.locGrassMovement 			= GLES20.glGetUniformLocation(program.programId, "grassMovement");
			program.locWindStrength 			= GLES20.glGetUniformLocation(program.programId, "windStrength");	
		}		
			
		return program;
	}
	

	private RendererMaterialProgram createShaderProgram(String vertexShaderSource, String fragmentShaderSource)
	{
		// create shader
		
		int vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, vertexShaderSource);
		int fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderSource);
		
		if (vertexShader == 0 || fragmentShader == 0)
		{
			 Debug.print("Could not create shader program");
			 return null;
		}
			 
		// create program
		
		// create program object

		int program = GLES20.glCreateProgram();
		 
		// attach our two shaders to the program
		GLES20.glAttachShader(program, vertexShader);
		checkGlError("glAttachShader");
		GLES20.glAttachShader(program, fragmentShader);
		checkGlError("glAttachShader");
		
		// setup attributes (optional)
		GLES20.glBindAttribLocation(program, 0, "vPosition");
		GLES20.glBindAttribLocation(program, 1, "vTexCoord1");
		GLES20.glBindAttribLocation(program, 2, "vTexCoord2");
		GLES20.glBindAttribLocation(program, 3, "vNormal");	
		GLES20.glBindAttribLocation(program, 4, "vColor");	
		
		//gl.bindTexture(gl.TEXTURE_2D, mat.Tex1.Texture);
		 
		// linking
		GLES20.glLinkProgram(program);
		
		int[] linkStatus = new int[1];
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, linkStatus, 0);
		
        if (linkStatus[0] != GLES20.GL_TRUE)
		{
			Debug.print("Could not link program:" + GLES20.glGetProgramInfoLog(program));
		}
		else
		{
			GLES20.glUseProgram(program);
		//	GLES20.glUniform1i(GLES20.glGetUniformLocation(program, "texture1"), 0);
		//	GLES20.glUniform1i(GLES20.glGetUniformLocation(program, "texture2"), 1);
		}
		
        RendererMaterialProgram p = new RendererMaterialProgram();
        p.programId = program;
        
		return p;
	}
	
	
	public static int loadShader(int type, String shaderCode)
	{
        // create a vertex shader type (GLES20.GL_VERTEX_SHADER)
        // or a fragment shader type (GLES20.GL_FRAGMENT_SHADER)
        int shader = GLES20.glCreateShader(type);
        checkGlError("glCreateShader");

        if (shader != 0)
        {
        	// add the source code to the shader and compile it
        	GLES20.glShaderSource(shader, shaderCode);
        	checkGlError("glShaderSource");
        	GLES20.glCompileShader(shader);
        	checkGlError("glCompileShader");
        	
        	int[] compiled = new int[1];
            GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0);
            if (compiled[0] == 0)
            {
                Debug.print("Could not compile shader " + type + ":");
                Debug.print(GLES20.glGetShaderInfoLog(shader));
                GLES20.glDeleteShader(shader);
                shader = 0;
            }
        }

        return shader;
    }
	
	private void reloadTextureFromDisk(FlaceTexture tex)
	{
		tex.Loaded = false;
		tex.ErrorLoading = false;
		
		if (tex.Bmp != null)
			return;
		
		if (tex.IsEmbedded && tex.ReadOffsetStart != 0 && tex.BytesSize != 0)
		{
			Debug.print("Reloading texture from disk" + tex.Name);
			
			FlaceLoader loader = new FlaceLoader(null, null, null, null);
			byte[] b = loader.getBytesFromFile(tex.ReadOffsetStart, tex.BytesSize);
			
			if (b != null)
			{
				tex.DirectDataSource = b;
				tex.startLoadingFromDirectDataSource();
			}
			else
				tex.ErrorLoading = true;
		}
	}
	
	
	public boolean ensureTextureIsLoaded(FlaceTexture tex)
	{
		if (tex == null)
			return false;
		
		if (tex.usedInstanceId != currentInstanceId &&
			tex.Loaded && ! tex.ErrorLoading)
		{
			// need to reload texture from disk, the OpenGL device was reset in the meanwhile
			
			if (tex.RTTFBOId != 0)
				return true; // it's a RTT texture
			
			if (tex.IsFor2DBitmapRendering)
				tex.Loaded = false;
			else
				reloadTextureFromDisk(tex);
		}
				
		if (tex.Loaded)
			return false;
		
		if (tex.ErrorLoading)
			return false;
		
		if (tex.Bmp == null)
			return false;
		
		++LoadedTextureCount;
		
		String strMsg = tex.getShortName();
		if (!strMsg.startsWith("#"))
		{
			strMsg = "Texture " + LoadedTextureCount;
			CopperCubePlayerActivity.lastActitivy.updateLoadingText(true, strMsg);
		}
		
		//Debug.print("Loading texture " + tex.Name + " dimensions:" + tex.Bmp.getWidth() + "x" + tex.Bmp.getHeight());
		
		int[] temp = new int[1];
	    GLES20.glGenTextures(1, temp, 0);
	    int textureId = temp[0];
	    
	    GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId);
	        
	    Bitmap bmp = tex.Bmp;
	    
	    if (!isPowerOfTwo(bmp.getWidth()) || !this.isPowerOfTwo(bmp.getHeight()))
		{
			// Scale up the texture to the next highest power of two dimensions.
			
	    	int nextw = nextHighestPowerOfTwo(bmp.getWidth());
	    	int nexth = nextHighestPowerOfTwo(bmp.getHeight());	    	
			bmp = Bitmap.createScaledBitmap(bmp, nextw, nexth, true);
		}
	    
	    GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0);
	    
	    GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D);
	    
	    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
	    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_NEAREST);
		
	    //GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
	    
	    if (!tex.IsFor2DBitmapRendering)
	    {
	    	bmp.recycle();
	    	tex.Bmp = null;
	    }
	    
	    tex.Loaded = true;
	    tex.loadedOpenGLBitmapID = textureId;
	    tex.CachedWidth = bmp.getWidth();
		tex.CachedHeight = bmp.getHeight();
		tex.usedInstanceId = currentInstanceId; 		
	    
	    return true;
	}
	
	
	private boolean isPowerOfTwo(int x) 
	{
	    return (x & (x - 1)) == 0;
	}
	
	
	private int nextHighestPowerOfTwo(int x) 
	{
	    --x;
	    for (int i = 1; i < 32; i <<= 1) 
	    {
	        x = x | x >> i;
	    }
	    
	    return x + 1;
	}
	
	
	public void cleanMemory()
	{
		if (TheTextureManager == null)
			return;
		
		// delete all textures and force to reload them
				
		for (int i=0; i<TheTextureManager.getTextureCount(); ++i)
		{
			FlaceTexture tex = TheTextureManager.getTextureByIndex(i);
			if (tex.Loaded && tex.IsEmbedded && tex.ReadOffsetStart != 0 && tex.BytesSize != 0)
			{
				deleteTexture(tex);
				tex.Loaded = true; // so that reload texture from disk tries to reload it.
			}
		}
		
		// fake device reset with a new instance id
		
		LoadedTextureCount = 0;				
		++currentInstanceId;
	}
	
	
	public void deleteTexture(FlaceTexture tex)
	{
		if (tex == null)
			return;
		
		int[] textures = new int[] { tex.loadedOpenGLBitmapID };
		GLES20.glDeleteTextures(1, textures, 0); 
		
		tex.loadedOpenGLBitmapID = 0;
		tex.Loaded = false;
	}
	
	
	public void beginScene(int backgroundColor)
	{
		LastBackgroundColor = backgroundColor;
		
		GLES20.glClearColor( 
				ColorTool.getRed(backgroundColor)/255.0f,
                ColorTool.getGreen(backgroundColor)/255.0f,
				ColorTool.getBlue(backgroundColor)/255.0f,
				1.0f);
		
		GLES20.glClearDepthf(InvertedDepthTest ? 0.0f : 1.0f);
		
		GLES20.glDepthMask(true);
		 
		GLES20.glClear(GLES20.GL_DEPTH_BUFFER_BIT | GLES20.GL_COLOR_BUFFER_BIT);		 
	}
	
	
	public void endScene()
	{
		if (counter != null)
			counter.onGraphicsFrame();
		
		// draw license overlay
		if (LicOverlay != null) // && LiceOverlaySecondCounter > 5)
		{
			ensureTextureIsLoaded(LicOverlay);
			draw2DImage(LiceOverlayPosX, LiceOverlayPosY, 
					LicOverlay.OriginalWidth * Config.Runtime_FontScaleFactor, 
					LicOverlay.OriginalHeight * Config.Runtime_FontScaleFactor, LicOverlay, true, null, 0, 0);
		}
		
		// if there is still a loading dialog, remove it
		CopperCubePlayerActivity.lastActitivy.hideLoadingDialog();
	}
	
	
			
	public void drawMesh(Mesh m,boolean zOrdered)
	{
		if (m == null)
			return;
			
		for (int i=0; i<m.MeshBuffers.size(); ++i)
		{
			MeshBuffer buf = m.MeshBuffers.get(i);
			setMaterial(buf.Mat, true);
			drawMeshBuffer(buf, zOrdered);
		}
	}
	
	
	public void drawMeshBuffer(MeshBuffer buf,boolean zOrdered)
	{
		if (buf == null || buf.Indices == null)
			return;
		
		drawLimitedMeshBuffer(buf, buf.Indices.length, zOrdered);			
	}
	
	
	public void drawLimitedMeshBuffer(MeshBuffer buf, int indexCountToUse, boolean zOrdered)
	{		
		if (buf == null)
			return;
			
		if (buf.Indices == null ||
			buf.Indices.length == 0 ||
			buf.Vertices == null || 
		    buf.Vertices.length == 0 ||
		    indexCountToUse <= 0)
			return;
			
		// create render array if not done yet
			
		if (buf.RendererBufferObject == null)
			createRendererNativeArray(buf);
		else
		if (buf.UpdateContentOnly)
			updateContentInRendererNativeArray(buf);
		else
		if (buf.OnlyPositionsChanged)
			updatePositionsInRendererNativeArray(buf);
		
		buf.OnlyPositionsChanged = false;
		buf.UpdateContentOnly = false;
		
		boolean usesTangentsAndBinormals = buf.Tangents != null && buf.Binormals != null && buf.Mat.Type == Material.EMT_NORMAL_MAP_SOLID;
		
		GLES20.glEnableVertexAttribArray(0);
		GLES20.glEnableVertexAttribArray(1);
		GLES20.glEnableVertexAttribArray(2);
		GLES20.glEnableVertexAttribArray(3);
		GLES20.glEnableVertexAttribArray(4);
		
		checkGlError("glEnableVertexAttribArray");
		
		GLES20.glVertexAttribPointer(0, 3, GLES20.GL_FLOAT, false, 0, buf.RendererBufferObject.positionsBuffer);
		GLES20.glVertexAttribPointer(1, 2, GLES20.GL_FLOAT, false, 0, buf.RendererBufferObject.tcoordsBuffer);
		GLES20.glVertexAttribPointer(2, 2, GLES20.GL_FLOAT, false, 0, buf.RendererBufferObject.tcoordsBuffer2);
		GLES20.glVertexAttribPointer(3, 3, GLES20.GL_FLOAT, false, 0, buf.RendererBufferObject.normalsBuffer);
		GLES20.glVertexAttribPointer(4, 4, GLES20.GL_FLOAT, false, 0, buf.RendererBufferObject.colorBuffer);
		
		if ( usesTangentsAndBinormals )
		{
			GLES20.glEnableVertexAttribArray(5);
			GLES20.glEnableVertexAttribArray(6);
			
			GLES20.glVertexAttribPointer(5, 3, GLES20.GL_FLOAT, false, 0, buf.RendererBufferObject.tangentsBuffer);
			GLES20.glVertexAttribPointer(6, 3, GLES20.GL_FLOAT, false, 0, buf.RendererBufferObject.binormalsBuffer);
		}
			
		checkGlError("glVertexAttribPointer");
		
		// setup matrices
		
		Matrix4 mat = new Matrix4(false);
		Projection.copyTo(mat);
		mat = mat.multiply(this.View);
		mat = mat.multiply(this.World);
		
		// set world view projection matrix
		RendererMaterialProgram program = this.currentGLProgram;
		
		if (program == null)
			return;
		
		if (program.locWorldViewProj != -1)
		{
			GLES20.glUniformMatrix4fv(program.locWorldViewProj, 1, false, mat.asArray(), 0); 
			checkGlError("glUniformMatrix4fv");
		}
		
		// set normal matrix
		if (program.locNormalMatrix != -1)
		{
			// set the normal matrix
			
			Matrix4 matnormal = new Matrix4(true);
			matnormal = matnormal.multiply(this.View);
			matnormal = matnormal.multiply(this.World);
			matnormal.makeInverse();
			//matnormal = matnormal.getTransposed(); // gets transposed below		
			
			GLES20.glUniformMatrix4fv(program.locNormalMatrix, 1, false, matnormal.asArray(), 0); 
		}

		// set model view
		if (program.locModelViewMatrix != -1)
		{
			// set the model view matrix
			
			Matrix4 matmodelview = new Matrix4(true);
			matmodelview = matmodelview.multiply(this.View);
			matmodelview = matmodelview.multiply(this.World);
			
			GLES20.glUniformMatrix4fv(program.locModelViewMatrix, 1, false, matmodelview.asArray(), 0); 
		}
		
		// set transformed world matrix
		if (program.locModelWorldMatrix!= -1)
		{
			GLES20.glUniformMatrix4fv(program.locModelWorldMatrix, 1, false, this.World.getTransposed().asArray(), 0);
		}
		
		// set light values
		
		if (program.locLightPositions != -1)
			this.setDynamicLightsIntoConstants(program, usesTangentsAndBinormals, usesTangentsAndBinormals);
			
		// set fog values
	
		if (program.locFogColor != -1)
			GLES20.glUniform4f(program.locFogColor, (float)this.FogColor.r, (float)this.FogColor.g, (float)this.FogColor.b, 1.0f);
		if (program.locFogDensity != -1)
			GLES20.glUniform1f(program.locFogDensity, this.FogDensity);
		
		// set grass movement values
		if (program.locGrassMovement != -1)
		{
			float grassMovement = ((FlaceTimer.getTime() * this.WindSpeed) / 500.0f) % 1000.0f;
			GLES20.glUniform1f(program.locGrassMovement, grassMovement);
			GLES20.glUniform1f(program.locWindStrength, this.WindStrength);
		}
		
		// callback
		if (program.ShaderCallback != null)
			program.ShaderCallback.OnSetContants(this);
		
		// draw
				
		GLES20.glDrawElements(GLES20.GL_TRIANGLES, indexCountToUse, GLES20.GL_UNSIGNED_SHORT, buf.RendererBufferObject.indexBuffer);
		checkGlError("glDrawElements");
		
		// unbind optional buffers
		
		if ( usesTangentsAndBinormals )
		{
			GLES20.glDisableVertexAttribArray(5);
			GLES20.glDisableVertexAttribArray(6);
		}
	}
	
	
	private FloatBuffer getMatrixAsFloatBuffer(Matrix4 mat)
	{
		FloatBuffer buf = ByteBuffer.allocateDirect(16 * 4).asFloatBuffer();
		
		buf.put(mat.m00);
		buf.put(mat.m01);
		buf.put(mat.m02);
		buf.put(mat.m03);
		buf.put(mat.m04);
		buf.put(mat.m05);
		buf.put(mat.m06);
		buf.put(mat.m07);
		buf.put(mat.m08);
		buf.put(mat.m09);
		buf.put(mat.m10);
		buf.put(mat.m11);
		buf.put(mat.m12);
		buf.put(mat.m13);
		buf.put(mat.m14);
		buf.put(mat.m15);
		
		return buf;
	}
	
	private void createRendererNativeArray(MeshBuffer buf)
	{
		// create vertices 
		
		RendererNativeArray na = new RendererNativeArray();
		buf.RendererBufferObject = na;
		
		int len = buf.getVertexCount();
		
		{
			ByteBuffer positionsArray = ByteBuffer.allocateDirect(len * 4 * 3);
			ByteBuffer normalsArray = ByteBuffer.allocateDirect(len * 4 * 3);
			ByteBuffer tcoordsArray = ByteBuffer.allocateDirect(len * 4 * 2);
			ByteBuffer tcoordsArray2 = ByteBuffer.allocateDirect(len * 4 * 2);
			ByteBuffer colorArray = ByteBuffer.allocateDirect(len * 4 * 4);
			
			positionsArray.order(ByteOrder.nativeOrder());
			normalsArray.order(ByteOrder.nativeOrder());
			tcoordsArray.order(ByteOrder.nativeOrder());
			tcoordsArray2.order(ByteOrder.nativeOrder());
			colorArray.order(ByteOrder.nativeOrder());
			
			FloatBuffer positionsBuffer = positionsArray.asFloatBuffer();
			FloatBuffer normalsBuffer = normalsArray.asFloatBuffer();
			FloatBuffer tcoordsBuffer = tcoordsArray.asFloatBuffer();
			FloatBuffer tcoordsBuffer2 = tcoordsArray2.asFloatBuffer();
			FloatBuffer colorBuffer = colorArray.asFloatBuffer();
			
			for (int i=0; i<len; ++i)
			{
				S3DVertexUnified vtx = buf.Vertices[i];
				
				positionsBuffer.put(vtx.Pos.X);
				positionsBuffer.put(vtx.Pos.Y);
				positionsBuffer.put(vtx.Pos.Z);
				
				normalsBuffer.put(vtx.Normal.X);
				normalsBuffer.put(vtx.Normal.Y);
				normalsBuffer.put(vtx.Normal.Z);
				
				tcoordsBuffer.put(vtx.TCoords.X);
				tcoordsBuffer.put(vtx.TCoords.Y);
				
				tcoordsBuffer2.put(vtx.TCoords2.X);
				tcoordsBuffer2.put(vtx.TCoords2.Y);
				
				colorBuffer.put(ColorTool.getRed(vtx.Color) / 255.0f);
				colorBuffer.put(ColorTool.getGreen(vtx.Color) / 255.0f);
				colorBuffer.put(ColorTool.getBlue(vtx.Color) / 255.0f);
				colorBuffer.put(ColorTool.getAlpha(vtx.Color) / 255.0f);
			}
			
			positionsBuffer.position(0);
			normalsBuffer.position(0);
			tcoordsBuffer.position(0);
			tcoordsBuffer2.position(0);
			colorBuffer.position(0);
			
			na.positionsBuffer = positionsBuffer;
			na.normalsBuffer = normalsBuffer;
			na.tcoordsBuffer = tcoordsBuffer;
			na.tcoordsBuffer2 = tcoordsBuffer2;
			na.colorBuffer = colorBuffer;
			
			// tangents and binormals, optionally
			
			if (buf.Binormals != null && buf.Tangents != null)
			{
				ByteBuffer binormalsArray = ByteBuffer.allocateDirect(len * 4 * 3);
				binormalsArray.order(ByteOrder.nativeOrder());
				FloatBuffer binormalsBuffer = binormalsArray.asFloatBuffer();
				
				ByteBuffer tangetnsArray = ByteBuffer.allocateDirect(len * 4 * 3);
				tangetnsArray.order(ByteOrder.nativeOrder());
				FloatBuffer tangentsBuffer = tangetnsArray.asFloatBuffer();
				
				for (int i=0; i<len; ++i)
				{
					binormalsBuffer.put(buf.Binormals[i].X);
					binormalsBuffer.put(buf.Binormals[i].Y);
					binormalsBuffer.put(buf.Binormals[i].Z);
					
					tangentsBuffer.put(buf.Tangents[i].X);
					tangentsBuffer.put(buf.Tangents[i].Y);
					tangentsBuffer.put(buf.Tangents[i].Z);
				}
				
				binormalsBuffer.position(0);
				tangentsBuffer.position(0);
				
				na.binormalsBuffer = binormalsBuffer;
				na.tangentsBuffer = tangentsBuffer;
			}
		}
		
		// create indices
		
		{		
			int indexCount = buf.Indices.length;
			ByteBuffer indexArray = ByteBuffer.allocateDirect(indexCount*2);
			indexArray.order(ByteOrder.nativeOrder());
			
			ShortBuffer indexBuffer = indexArray.asShortBuffer(); 
			
			for (int j=0; j<indexCount; j+=3)
			{
				indexBuffer.put((short)buf.Indices[j+0]);
				indexBuffer.put((short)buf.Indices[j+2]);
				indexBuffer.put((short)buf.Indices[j+1]);
			}
			
			indexBuffer.position(0);
			
			na.indexBuffer = indexBuffer;
		}
	}
	
	
	private void updateContentInRendererNativeArray(MeshBuffer buf)
	{		
		RendererNativeArray na = buf.RendererBufferObject;
		if (na == null)
			return;
		
		int newVertexCount = buf.getVertexCount();
		int newIndexCount = buf.Indices.length;
		
		if (na.indexBuffer.capacity() < newIndexCount ||
			na.positionsBuffer.capacity() < newVertexCount * 3)
		{
			// buffer not big enough, create new
			buf.RendererBufferObject = null;
			createRendererNativeArray(buf);
			return;
		}
		
		
		{
			// create new (it's faster on android than updating)
			
			// positions
			
			ByteBuffer positionsArray = ByteBuffer.allocateDirect(newVertexCount * 4 * 3);
			positionsArray.order(ByteOrder.nativeOrder());			
			FloatBuffer positionsBuffer = positionsArray.asFloatBuffer();
			float fb[] = new float[newVertexCount*3];
			
			for (int i=0; i<newVertexCount; ++i)
			{
				Vect3dF pos = buf.Vertices[i].Pos;
				
				int k = i*3;
				fb[k] = pos.X;
				fb[k+1] = pos.Y;
				fb[k+2] = pos.Z;
			}
			
			positionsBuffer.put(fb);
			positionsBuffer.position(0);			
			na.positionsBuffer = positionsBuffer;
			
			// colors
			
			ByteBuffer colorArray = ByteBuffer.allocateDirect(newVertexCount * 4 * 4);
			colorArray.order(ByteOrder.nativeOrder());			
			FloatBuffer colorBuffer = colorArray.asFloatBuffer();
			fb = new float[newVertexCount*4];
			
			for (int i=0; i<newVertexCount; ++i)
			{
				int c = buf.Vertices[i].Color;				
				int k = i*4;
				
				fb[k] = ColorTool.getRed(c) / 255.0f;
				fb[k+1] = ColorTool.getGreen(c) / 255.0f;
				fb[k+2] = ColorTool.getBlue(c) / 255.0f;
				fb[k+3] = ColorTool.getAlpha(c) / 255.0f;
			}
			
			colorBuffer.put(fb);
			colorBuffer.position(0);			
			na.colorBuffer = colorBuffer;
		}
		
		// this is used for particle systems. The indices only update when size of the array changes
		if (na.indexBuffer.capacity() != newIndexCount)
		{
			int indexCount = buf.Indices.length;
			ByteBuffer indexArray = ByteBuffer.allocateDirect(indexCount*2);
			indexArray.order(ByteOrder.nativeOrder());
			
			ShortBuffer indexBuffer = indexArray.asShortBuffer(); 
			
			for (int j=0; j<indexCount; j+=3)
			{
				indexBuffer.put((short)buf.Indices[j+0]);
				indexBuffer.put((short)buf.Indices[j+2]);
				indexBuffer.put((short)buf.Indices[j+1]);
			}
			
			indexBuffer.position(0);
			
			na.indexBuffer = indexBuffer;
		}
	}
	
	
	private void updatePositionsInRendererNativeArray(MeshBuffer buf)
	{
		
		RendererNativeArray na = buf.RendererBufferObject;
		if (na == null)
			return;
		
		int len = buf.getVertexCount();
		
		//	if (na.positionsBuffer.capacity() >= len)
		//	{
		//		// updating possible
		//		
		//		FloatBuffer positionsBuffer = na.positionsBuffer;
		//		positionsBuffer.position(0);
		//		
		//		for (int i=0; i<len; ++i)
		//		{
		//			Vect3dF pos = buf.Vertices.get(i).Pos;
		//			
		//			positionsBuffer.put(pos.X);
		//			positionsBuffer.put(pos.Y);
		//			positionsBuffer.put(pos.Z);
		//		}
		//		
		//		positionsBuffer.position(0);
		//	}
		//	else
		{
			// create new
			
			ByteBuffer positionsArray = ByteBuffer.allocateDirect(len * 4 * 3);
			positionsArray.order(ByteOrder.nativeOrder());			
			FloatBuffer positionsBuffer = positionsArray.asFloatBuffer();
			float fb[] = new float[len*3];
			
			for (int i=0; i<len; ++i)
			{
				Vect3dF pos = buf.Vertices[i].Pos;
				
				int k = i*3;
				fb[k] = pos.X;
				fb[k+1] = pos.Y;
				fb[k+2] = pos.Z;
			}
			
			positionsBuffer.put(fb);
			positionsBuffer.position(0);			
			na.positionsBuffer = positionsBuffer;
			
			// the following below would be the correct way to do this, but it has a bug unfortunately and is slow on android below 3.3
			//	ByteBuffer positionsArray = ByteBuffer.allocateDirect(len * 4 * 3);
			//	positionsArray.order(ByteOrder.nativeOrder());			
			//	FloatBuffer positionsBuffer = positionsArray.asFloatBuffer();
			//	
			//	for (int i=0; i<len; ++i)
			//	{
			//		S3DVertexUnified vtx = buf.Vertices.get(i);
			//		
			//		positionsBuffer.put(vtx.Pos.X);
			//		positionsBuffer.put(vtx.Pos.Y);
			//		positionsBuffer.put(vtx.Pos.Z);
			//	}
			//	
			//	positionsBuffer.position(0);			
			//	na.positionsBuffer = positionsBuffer;
		}
	}
	
	
	private void setDynamicLightsIntoConstants(RendererMaterialProgram program,
			boolean useWorldSpacePositionsForLights, boolean useOldNormalMappingAttenuationCalculation)
	{
		// we use two contants per light, where we pack Position, Color and Attenuation into, like this:
		// (px, py, pz, att) and (cr, cg, cb, 1)
		// position array contains: 4 point light positions (+attenuations)
		// colorArray contains: 4 light colors of the point lights, 1 ambient light color	
		
		float[] positionArray = new float[5 * 4];
		float[] colorArray = new float[6 * 4];

		// calculate matrix to transform light position into object space
		
		Matrix4 mat = new Matrix4(true);
		if (!useWorldSpacePositionsForLights && ((Lights != null && Lights.size() > 0) || DirectionalLight != null))
			World.getInverse(mat);
		
		// add all lights
		
		for (int i=0; i<4; ++i)
		{
			int idx = i*4;
			
			if (Lights != null && i < Lights.size())
			{
				Light l = Lights.get(i);
				
				Vect3dF vt = mat.getTransformedVect(l.position); // we need to set the position of the light in the current object's space
				
				positionArray[idx]   = vt.X; 
				positionArray[idx+1] = vt.Y; 
				positionArray[idx+2] = vt.Z; 
				
				float attenuation = 1.0f;
				
				if (useOldNormalMappingAttenuationCalculation)			
					attenuation = 1.0f / (l.radius * l.radius); 
				else
					attenuation = l.attenuation;
				
				positionArray[idx+3] = attenuation;
				
				colorArray[idx]   = l.color.r; 
				colorArray[idx+1] = l.color.g; 
				colorArray[idx+2] = l.color.b; 
				colorArray[idx+3] = 1; 
			}
			else
			{
				// add a dark light, since the shader expects 4 lights
				
				positionArray[idx]   = 1; 
				positionArray[idx+1] = 0; 
				positionArray[idx+2] = 0; 
				positionArray[idx+3] = 0.1f; 
				
				colorArray[idx]   = 0; 
				colorArray[idx+1] = 0; 
				colorArray[idx+2] = 0; 
				colorArray[idx+3] = 1;
			}
		}
		
		// add ambient light
		
		colorArray[16] = AmbientLight.r; 
		colorArray[17] = AmbientLight.g; 
		colorArray[18] = AmbientLight.b; 
		colorArray[19] = 1.0f; 
		
		// send light positions and colors to 3d card
		
		GLES20.glUniform4fv(program.locLightPositions, positionArray.length / 4, positionArray, 0);
		GLES20.glUniform4fv(program.locLightColors, colorArray.length / 4, colorArray, 0);
		
		// add directional light
		
		if (program.locDirectionalLight != -1)
		{			
			Light dirlight = this.DirectionalLight;
			
			Vect3dF dir = null;
			
			if (dirlight != null && dirlight.Direction != null)
				dir = dirlight.Direction.clone();
			else
				dir = new Vect3dF(1,0,0);
				
			dir.multiplyThisWithScal(-1.0f);
			
			mat.rotateVect(dir);
			dir.normalize();
								
			GLES20.glUniform3f(program.locDirectionalLight, dir.X, dir.Y, dir.Z);
			
			if (dirlight != null)
			{
				GLES20.glUniform4f(program.locDirectionalLightColor, dirlight.color.r, dirlight.color.g, dirlight.color.b, 1.0f);
			}
			else
			{
				GLES20.glUniform4f(program.locDirectionalLightColor, 0.0f, 0.0f, 0.0f, 1.0f);
			}
		}
		
		
	}
	

	
	public void setMaterial(Material mat, boolean zWriteEnabled)
	{
		if (mat == null)
			return;
		
		RendererMaterialProgram program = null;
		try
		{
			if (mat.Type >= Material.EMT_COUNT)
				program = ExternallyCreatedMaterialPrograms.get(mat.Type - Material.EMT_COUNT);
			else
			{
				if (FogEnabled)
				{
					if (mat.Lighting)
						program = MaterialProgramsWithLightFog[mat.Type];
					else
						program = MaterialProgramsFog[mat.Type];
				}
				else
				{
					if (mat.Lighting)
						program = MaterialProgramsWithLight[mat.Type];
					else
						program = MaterialPrograms[mat.Type];
				}
			}
		}
		catch(Exception e) 
		{
			program = ProgramStandardMaterial;
		}
		
		if (program == null)
			return;

		currentGLProgram = program;
		GLES20.glUseProgram(program.programId);
		
		// set program blend mode
		
		if (program.blendenabled)
		{
			GLES20.glEnable(GLES20.GL_BLEND);
			GLES20.glBlendFunc(program.blendsfactor, program.blenddfactor);
		}
		else
			GLES20.glDisable(GLES20.GL_BLEND);
		
		// zwrite mode
			
		if (!mat.ZWriteEnabled || mat.doesNotUseDepthMap())
			GLES20.glDepthMask(false);
		else
			GLES20.glDepthMask(true);
			
		// zread mode
		
		if (true) //mat.ZReadEnabled)
			GLES20.glEnable(GLES20.GL_DEPTH_TEST);
		else
			GLES20.glDisable(GLES20.GL_DEPTH_TEST);
			
		// backface culling
		
		if (mat.Backfaceculling)
			GLES20.glEnable(GLES20.GL_CULL_FACE);
		else
			GLES20.glDisable(GLES20.GL_CULL_FACE);
		//gl.cullFace(gl.BACK);
		
		// depth function
		
		GLES20.glDepthFunc( this.InvertedDepthTest ? GLES20.GL_GREATER : GLES20.GL_LEQUAL );
		
		// -------------------------------------------
		// set textures
		
		// texture 1
		
		ensureTextureIsLoaded(mat.Tex1);
		ensureTextureIsLoaded(mat.Tex2);
		
		int nPosTex1 = GLES20.glGetUniformLocation(program.programId, "texture1");
		int nPosTex2 = GLES20.glGetUniformLocation(program.programId, "texture2");
				
		if (mat.Tex1 != null && mat.Tex1.Loaded)
		{
			GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
			GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, mat.Tex1.loadedOpenGLBitmapID);
			
			// texture clamping
			
			GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, mat.ClampTexture1 ? GLES20.GL_CLAMP_TO_EDGE : GLES20.GL_REPEAT);
			GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, mat.ClampTexture1 ? GLES20.GL_CLAMP_TO_EDGE : GLES20.GL_REPEAT);
		}
		else
		{
			// not yet loaded or inactive
		
			GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
			GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
		}
			
		GLES20.glUniform1i(nPosTex1, 0);
		
		
		// texture 2
		
		if (mat.Tex2 != null && mat.Tex2.Loaded)
		{
			GLES20.glActiveTexture(GLES20.GL_TEXTURE1);
			GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, mat.Tex2.loadedOpenGLBitmapID);
		}
		else
		{
			// not yet loaded or inactive
		
			GLES20.glActiveTexture(GLES20.GL_TEXTURE1);
			GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
		}
		
		GLES20.glUniform1i(nPosTex2, 1);
	}
	
	
	
	//! returns the size of a texture which would be the optimize size for rendering it
	private int getTextureSizeFromSurfaceSize(int s)
	{
		int ts = 1;

		while(ts < s)
			ts <<= 1;

		return ts;
	}
	
	
	public void draw3DLine(Vect3dF from,Vect3dF to,int color)
	{
		// todo: implement
	}
	
	public void drawIndexedTriangleList(Material Mat, ArrayList<Integer> Indices, ArrayList<S3DVertexUnified> Vertices,boolean zOrdered)
	{
		// todo: implement
	}		
	
	
	
	public void surfaceRecreated()
	{
		// simply reset context. This happens usually in the beginning (if the size isn't right, or when the renderer gets resized)
				
		Debug.print("resetting context (TODO: implement)");
	}
	
	
	// returns if size changed
	public boolean updateSize(int w,int h)
	{
		if (super.updateSize(w,h))
		{
			// size changed. Update stage
			
			Debug.print("recreate context with w" + w + " and h" + h);
			
			return true;
		}
		
		return false;
	}

	
	public static void checkGlError(String glOperation) 
	{
        int error;
        while ((error = GLES20.glGetError()) != GLES20.GL_NO_ERROR) 
        {
            Debug.print(glOperation + ": glError " + error); // + " :" + GLUtils.getEGLErrorString(error));
        }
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
		if (width <= 0 || height <= 0 || Width == 0 || Height == 0)
			return;
			
		boolean doblend = blend;
					
		GLES20.glEnableVertexAttribArray(0);
		GLES20.glDisableVertexAttribArray(1);
		GLES20.glDisableVertexAttribArray(2);
		GLES20.glDisableVertexAttribArray(3);
		GLES20.glDisableVertexAttribArray(4);
		
		// transform to view
		
		y = Height - y; // upside down
		float xFact = 2.0f / Width;
		float yFact = 2.0f / Height;
		
		x = (x * xFact) - 1;
		y = (y * yFact) - 1;
		width *= xFact;
		height *= yFact;
			
		// positions 
		
		ByteBuffer positionsArray = ByteBuffer.allocateDirect(4 * 4 * 3);
		positionsArray.order(ByteOrder.nativeOrder());
		FloatBuffer positionsBuffer = positionsArray.asFloatBuffer();
		
		positionsBuffer.put(x);
		positionsBuffer.put(y);
		positionsBuffer.put(0);
		
		positionsBuffer.put(x + width);
		positionsBuffer.put(y);
		positionsBuffer.put(0);
		
		positionsBuffer.put(x + width);
		positionsBuffer.put(y - height);
		positionsBuffer.put(0);
		
		positionsBuffer.put(x);
		positionsBuffer.put(y-height);
		positionsBuffer.put(0);
		
		positionsBuffer.position(0);
		
		GLES20.glVertexAttribPointer(0, 3, GLES20.GL_FLOAT, false, 0, positionsBuffer);
		
		// indices
		
		int indexCount = 6;
		ByteBuffer indexBuffer = ByteBuffer.allocateDirect(indexCount*2);
		indexBuffer.order(ByteOrder.nativeOrder());		
		ShortBuffer indexArray = indexBuffer.asShortBuffer(); 
			
		indexArray.put((short) 0);
		indexArray.put((short) 2);
		indexArray.put((short) 1);
		
		indexArray.put((short) 0);
		indexArray.put((short) 3);
		indexArray.put((short) 2);
				
		indexBuffer.position(0);
		
		// set shader
		
		currentGLProgram = Program2DDrawingColorOnly;
		GLES20.glUseProgram(currentGLProgram.programId);
		
		// set color
		
		GLES20.glUniform4f(GLES20.glGetUniformLocation(currentGLProgram.programId, "vColor"), 
				ColorTool.getRed(color)   / 255.0f,
				ColorTool.getGreen(color) / 255.0f,
				ColorTool.getBlue(color)  / 255.0f,
				doblend ? (ColorTool.getAlpha(color) / 255.0f) : 1.0f);
			
			
		// set blend mode and other tests
		
		GLES20.glDepthMask(false);
		GLES20.glDisable(GLES20.GL_DEPTH_TEST);
		
		if (!doblend)
		{
			GLES20.glDisable(GLES20.GL_BLEND);
		}
		else
		{
			GLES20.glEnable(GLES20.GL_BLEND);
			GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
		}
			
		// draw
				
		GLES20.glDrawElements(GLES20.GL_TRIANGLES, indexCount, GLES20.GL_UNSIGNED_SHORT, indexBuffer);	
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
		if (width <= 0 || height <= 0 || Width == 0 || Height == 0)
			return;
		
		if (srcRightX == 0.0f)
			srcRightX = 1.0f;
		if (srcBottomY == 0.0f)
			srcBottomY = 1.0f;
			
		boolean doblend = blend;
					
		GLES20.glEnableVertexAttribArray(0);
		GLES20.glEnableVertexAttribArray(1);
		GLES20.glDisableVertexAttribArray(2);
		GLES20.glDisableVertexAttribArray(3);
		GLES20.glDisableVertexAttribArray(4);
		
		// transform to view
		
		y = Height - y; // upside down
		float xFact = 2.0f / Width;
		float yFact = 2.0f / Height;
		
		x = (x * xFact) - 1;
		y = (y * yFact) - 1;
		width *= xFact;
		height *= yFact;
			
		// positions 
		
		ByteBuffer positionsArray = ByteBuffer.allocateDirect(4 * 4 * 3);
		positionsArray.order(ByteOrder.nativeOrder());
		FloatBuffer positionsBuffer = positionsArray.asFloatBuffer();
		
		positionsBuffer.put(x);
		positionsBuffer.put(y);
		positionsBuffer.put(0);
		
		positionsBuffer.put(x + width);
		positionsBuffer.put(y);
		positionsBuffer.put(0);
		
		positionsBuffer.put(x + width);
		positionsBuffer.put(y - height);
		positionsBuffer.put(0);
		
		positionsBuffer.put(x);
		positionsBuffer.put(y-height);
		positionsBuffer.put(0);
		
		positionsBuffer.position(0);
		
		GLES20.glVertexAttribPointer(0, 3, GLES20.GL_FLOAT, false, 0, positionsBuffer);
		
		// texture coordinates
		
		ByteBuffer tcoordsArray = ByteBuffer.allocateDirect(4 * 4 * 2);
		tcoordsArray.order(ByteOrder.nativeOrder());
		FloatBuffer tcoordsBuffer = tcoordsArray.asFloatBuffer();
		
		tcoordsBuffer.put(0);
		tcoordsBuffer.put(0);
		
		tcoordsBuffer.put(srcRightX);
		tcoordsBuffer.put(0);
		
		tcoordsBuffer.put(srcRightX);
		tcoordsBuffer.put(srcBottomY);
		
		tcoordsBuffer.put(0);
		tcoordsBuffer.put(srcBottomY);
		
		tcoordsBuffer.position(0);
		
		GLES20.glVertexAttribPointer(1, 2, GLES20.GL_FLOAT, false, 0, tcoordsBuffer);
		
		// indices
		
		int indexCount = 6;
		ByteBuffer indexBuffer = ByteBuffer.allocateDirect(indexCount*2);
		indexBuffer.order(ByteOrder.nativeOrder());		
		ShortBuffer indexArray = indexBuffer.asShortBuffer(); 
			
		indexArray.put((short) 0);
		indexArray.put((short) 2);
		indexArray.put((short) 1);
		
		indexArray.put((short) 0);
		indexArray.put((short) 3);
		indexArray.put((short) 2);
				
		indexBuffer.position(0);
		
		// set shader
		
		if (shaderToUse == null)
			currentGLProgram = Program2DDrawingTextureOnly;
		else
			currentGLProgram = shaderToUse;
		
		GLES20.glUseProgram(currentGLProgram.programId);
			
		// set blend mode and other tests
		
		GLES20.glDepthMask(false);
		GLES20.glDisable(GLES20.GL_DEPTH_TEST);
		
		if (!doblend)
		{
			GLES20.glDisable(GLES20.GL_BLEND);
		}
		else
		{
			GLES20.glEnable(GLES20.GL_BLEND);
			GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
		}
		
		// set texture
		
		ensureTextureIsLoaded(tex);
		
		GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
		GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex.loadedOpenGLBitmapID);
			
		// texture clamping
			
		GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
		GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
			
		// disable texture 2 
		
		GLES20.glActiveTexture(GLES20.GL_TEXTURE1);
		GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
			
		// draw
				
		GLES20.glDrawElements(GLES20.GL_TRIANGLES, indexCount, GLES20.GL_UNSIGNED_SHORT, indexBuffer);	
	}
	
	
	/**
	 * Draws a 2d image
	 * */
	public void draw2DFontImage(float x, float y, float width, float height, FlaceTexture tex, int color)
	{
		if (tex == null || width <= 0 || height <= 0 || Width == 0 || Height == 0)
			return;
			
		boolean doblend = true;
			
		currentGLProgram = Program2DDrawingCanvasFontColor;
		GLES20.glUseProgram(currentGLProgram.programId);
		
		// in the latest release, non-power-of-two textures do not work anymore, so ALL
		// out font textures are scaled up. we need to fix this later by drawing them with the actual size and not scaling them up
		
		// set color
		
		GLES20.glUniform4f(GLES20.glGetUniformLocation(currentGLProgram.programId, "vColor"), 
			ColorTool.getRed(color)   / 255.0f,
			ColorTool.getGreen(color) / 255.0f,
			ColorTool.getBlue(color)  / 255.0f,
			doblend ? (ColorTool.getAlpha(color) / 255.0f) : 1.0f);
			
		//this.draw2DImage(x, y, width, height, tex, doblend, this.Program2DDrawingCanvasFontColor, );
		
		//gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MAG_FILTER, gl.NEAREST);
	    //gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.NEAREST);
		
		draw2DImage(x, y, width, height, tex, doblend, this.Program2DDrawingCanvasFontColor, 
				tex.OriginalWidth / (float)tex.CachedWidth, tex.OriginalHeight / (float)tex.CachedHeight);
	}
	
	
	public FlaceTexture createTextureFrom2DBitmap(Bitmap bmp, boolean nonscaling)
	{	
		if (bmp == null)
			return null;
		
		//Debug.print("Creating font texture");
				
		int[] temp = new int[1];
	    GLES20.glGenTextures(1, temp, 0);
	    int textureId = temp[0];
	    
	    GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId);
	    
	    int origwidth = bmp.getWidth();
		int origheight = bmp.getHeight();
		int scaledUpWidth = origwidth;
		int scaledUpHeight = origheight;
	    
	    if (!isPowerOfTwo(bmp.getWidth()) || !this.isPowerOfTwo(bmp.getHeight()))
		{
			// Scale up the texture to the next highest power of two dimensions.
			
	    	int nextw = nextHighestPowerOfTwo(bmp.getWidth());
	    	int nexth = nextHighestPowerOfTwo(bmp.getHeight());	
	    	
	    	if (nonscaling)
	    	{
	    		Bitmap tmpBmp = Bitmap.createBitmap(nextw, nexth, bmp.getConfig());
	    		Canvas canvas = new Canvas(tmpBmp);
	    		
	    		Paint paint = new Paint();    			    		
	    		canvas.drawBitmap(bmp, 0, 0, paint);
	    		
	    		bmp = tmpBmp;
	    	}
	    	else
	    	{
	    		bmp = Bitmap.createScaledBitmap(bmp, nextw, nexth, true);
	    	}
			
			scaledUpWidth = nextw;
			scaledUpHeight = nexth;
		}
	    
	    GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0);
	    
	    GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D);
	    
	    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
	    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_NEAREST);
		
	    //GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
	    
	    FlaceTexture tex = new FlaceTexture();
	    tex.Name = "";
	    tex.Bmp = bmp;
	    tex.Loaded = true;
	    tex.loadedOpenGLBitmapID = textureId;
	    tex.CachedWidth = scaledUpWidth;
		tex.CachedHeight = scaledUpHeight;
		tex.OriginalWidth = origwidth;
		tex.OriginalHeight = origheight;
		tex.usedInstanceId = currentInstanceId;
		tex.IsFor2DBitmapRendering = true;
		
		return tex;
	}
	
	

	// to add shader validation compatible shaders:
	// add this on top of every shader:
	// #ifdef GL_ES
	// precision highp float;
	// #endif
	// The GL_ES define is not present on desktop, so that line is ignored; however it is present
	// when running under validation, because the translator implements GLSL ES.  Note that the precision qualifiers will have // no effect on the desktop (I believe they're just ignored by the translator), but may have an impact on mobile.

	// drawing 2d rectangles with a color and a position only
	private static final String vs_shader_2ddrawing_coloronly = "			\n" +
		"	#ifdef GL_ES												\n" +
		"	precision highp float;										\n" +
		"	#endif														\n" +
		"																\n" +
		"	attribute vec4 vPosition;									\n" +
		"																\n" +
		"    void main()													\n" +
		"    {															\n" +
		"        gl_Position = vPosition;								\n" +
		"    }															\n" +
		"	";
		
	// drawing 2d rectangles with an image only
	private static final String vs_shader_2ddrawing_texture = "				\n" +
		"	#ifdef GL_ES												\n" +
		"	precision highp float;										\n" +
		"	#endif														\n" +
		"																\n" +
		"	attribute vec4 vPosition;									\n" +
		"	attribute vec4 vTexCoord1;									\n" +
		"	varying vec2 v_texCoord1;									\n" +
		"																\n" +
		"    void main()													\n" +
		"    {															\n" +
		"        gl_Position = vPosition;								\n" +
		"		v_texCoord1 = vTexCoord1.st;							\n" +
		"    }															\n" +
		"	";	
		
	// 2D Fragment shader: simply set the color from a shader parameter (used for 2d drawing rectangles)
	private static final String fs_shader_simplecolor = "					\n" +
		"	#ifdef GL_ES												\n" +
		"	precision highp float;										\n" +
		"	#endif														\n" +
		"	uniform vec4 vColor;										\n" +
		"																\n" +
		"    void main()													\n" +
		"    {															\n" +
		"         gl_FragColor = vColor;									\n" +
		"    }															\n" +
		"	";								
		
	// 2D fragment shader for drawing fonts: The font texture is white/gray on black. Draw the font using the white as alpha,
	// multiplied by a color as parameter
	private static final String fs_shader_2ddrawing_canvasfont = "			\n" +
		"	#ifdef GL_ES												\n" +
		"	precision highp float;										\n" +
		"	#endif														\n" +
		"	uniform vec4 vColor;										\n" +
		"	uniform sampler2D texture1;									\n" +
		"	uniform sampler2D texture2;									\n" +
		"																\n" +
		"    varying vec2 v_texCoord1;									\n" +
		"																\n" +
		"    void main()													\n" +
		"    {															\n" +
		"	    vec2 texCoord = vec2(v_texCoord1.s, v_texCoord1.t);		\n" +
		"        float alpha = texture2D(texture1, texCoord).r;		\n" +
		"        gl_FragColor = vec4(vColor.rgb, alpha);						\n" +
		"    }															\n" +
		"	";								


	// simple normal 3d world 3d transformation shader
	private static final String vs_shader_normaltransform = "				\n" +
		"	#ifdef GL_ES												\n" +
		"	precision highp float;										\n" +
		"	#endif														\n" +
		"	uniform mat4 worldviewproj;									\n" +
		"																\n" +
		"	attribute vec4 vPosition;									\n" +
		"   attribute vec4 vNormal;										\n" +
		"	attribute vec4 vColor;										\n" +
		"   attribute vec2 vTexCoord1;									\n" +
		"	attribute vec2 vTexCoord2;									\n" +
		"																\n" +
		"   varying vec2 v_texCoord1;									\n" +
		"	varying vec2 v_texCoord2;									\n" +
		"	varying vec4 v_color;										\n" +
		"																\n" +
		"    void main()													\n" +
		"    {															\n" +
		"        gl_Position = worldviewproj * vPosition;				\n" +
		"        v_texCoord1 = vTexCoord1.st;							\n" +
		"		v_texCoord2 = vTexCoord2.st;							\n" +
		"		v_color = vColor;										\n" +
		"    }															\n" +
		"	";
	
	// just like vs_shader_normaltransform but moves the positions a bit, like grass by the wind
	private static final String  vs_shader_normaltransform_movegrass = 
	"		uniform mat4 worldviewproj;									" +
	"		uniform mat4 worldtransform;								\n" +
	"		uniform float grassMovement;								\n" +
	"		uniform float windStrength;									\n" +
	"																	" +
	"		attribute vec4 vPosition;									" +
	"	    attribute vec4 vNormal;										" +
	"		attribute vec4 vColor;										" +
	"	    attribute vec2 vTexCoord1;									" +
	"		attribute vec2 vTexCoord2;									" +
	"																	" +
	"		varying vec4 v_color;										" +
	"	    varying vec2 v_texCoord1;									" +
	"		varying vec2 v_texCoord2;									" +
	"																	" +
	"	    void main()													" +
	"	    {															" +
	"			v_color = vColor;										" +
	"			vec4 grasspos = vPosition;							" +
	"			grasspos.x += sin(grassMovement + ((worldtransform[3].x + vPosition.x) / 10.0)) * (1.0 - vTexCoord1.y) * windStrength;	" +
	"	        gl_Position = worldviewproj * grasspos;					" +
	"	        v_texCoord1 = vTexCoord1.st;							" +
	"			v_texCoord2 = vTexCoord2.st;							" +
	"	    }															" +
	"		";
	
	// reusable part of vertex shaders calculating the light from directional, ambient and up to 4 point lights		
	private static final String  vs_shader_light_part =  
			"			vec3 n = normalize(vec3(vNormal.xyz));					" + 
			"			vec4 currentLight = vec4(0, 0, 0, 1.0);					" + 
			"			for(int i=0; i<4; ++i)									" + 
			"			{														" + 
			"				vec3 lPos = vec3(arrLightPositions[i].xyz);			" + 
			"				vec3 vertexToLight = lPos - vec3(vPosition.xyz);	" + 
			"				float distance = length( vertexToLight );			" + 
			"				float distanceFact = 1.0 / (arrLightPositions[i].w * distance); " + 
			"				vertexToLight = normalize(vertexToLight); 			" + 
			"				float angle = max(0.0, dot(n, vertexToLight));		" + 
			"				float intensity = angle * distanceFact * 0.25;				" + 
			"				currentLight = currentLight + vec4(arrLightColors[i].x*intensity, arrLightColors[i].y*intensity, arrLightColors[i].z*intensity, 1.0);		" + 
			"			}														" + 
			"																	" + 
			"			// directional light									\n" + 
			"			float dirlight = max(0.0, dot(n, vecDirLight));			" + 
			"			currentLight = currentLight + vec4(colorDirLight.x*dirlight, colorDirLight.y*dirlight, colorDirLight.z*dirlight, 1.0) *  vec4(0.25, 0.25, 0.25, 1.0);		" + 
			"																	" + 
			"			// ambient light										\n" + 
			"			//currentLight = max(currentLight, arrLightColors[4]);	\n" + 
			"			//currentLight = min(currentLight, vec4(1.0,1.0,1.0,1.0));\n" + 
			"			currentLight = currentLight + arrLightColors[4];	\n" + 
			"			";
		
	// simple normal 3d world 3d transformation shader, which also calculates the light of up to 4 point light sources
	// // our lighting works like this:
	// vertexToLight = lightPos - vertexPos;
	// distance = length(vertexToLight)
	// distanceFact = 1 /( lightAttenuation * distance )
	// vertexToLight = normalize(vertexToLight)
	// angle = sin(normal.dotproduct(vertexToLight));
	// if (angle < 0) angle = 0;
	// intensity = angle * distanceFact;
	// color = intensity * lightcolor;		
	private static final String vs_shader_normaltransform_with_light = "				\n" +
		"	#ifdef GL_ES												\n" +
		"	precision highp float;										\n" +
		"	#endif														\n" +
		"																\n" +
		"	uniform mat4 worldviewproj;									\n" +
		"	uniform vec4 arrLightPositions[4];							\n" +
		"	uniform vec4 arrLightColors[5]; 							\n" +
		"	uniform vec3 vecDirLight; 									\n" +
		"	uniform vec4 colorDirLight; 								\n" +
		"																\n" +
		"	attribute vec4 vPosition;									\n" +
		"   attribute vec4 vNormal;										\n" +
		"	attribute vec4 vColor;										\n" +
		"   attribute vec2 vTexCoord1;									\n" +
		"	attribute vec2 vTexCoord2;									\n" +
		"																\n" +
		"   varying vec2 v_texCoord1;									\n" +
		"	varying vec2 v_texCoord2;									\n" +
		"	varying vec4 v_color;										\n" +
		"																\n" +
		"    void main()													\n" +
		"    {															\n" +
		"        gl_Position = worldviewproj * vPosition;				\n" +
		"        v_texCoord1 = vTexCoord1.st;							\n" +
		"		v_texCoord2 = vTexCoord2.st;							\n" +
		"																\n" +
		"		vec3 n = normalize(vec3(vNormal.xyz));					\n" +
		"		vec4 currentLight = vec4(0, 0, 0, 1.0);					\n" +
		"		for(int i=0; i<4; ++i)									\n" +
		"		{														\n" +
		"			vec3 lPos = vec3(arrLightPositions[i].xyz);			\n" +
		"			vec3 vertexToLight = lPos - vec3(vPosition.xyz);	\n" +
		"			float distance = length( vertexToLight );			\n" +
		"			float distanceFact = 1.0 / (arrLightPositions[i].w * distance); \n" +
		"			vertexToLight = normalize(vertexToLight); 			\n" +
		"			float angle = max(0.0, dot(n, vertexToLight));		\n" +
		"			float intensity = angle * distanceFact * 0.25;				\n" +
		"			currentLight = currentLight + vec4(arrLightColors[i].x*intensity, arrLightColors[i].y*intensity, arrLightColors[i].z*intensity, 1.0);		\n" +
		"		}														\n" +
		"																\n" +
		"		// directional light									\n" +
		"		float dirlight = max(0.0, dot(n, vecDirLight));			\n" +
		"		currentLight = currentLight + vec4(colorDirLight.x*dirlight, colorDirLight.y*dirlight, colorDirLight.z*dirlight, 1.0) * vec4(0.5, 0.5, 0.5, 1.0);		\n" + 
		"																\n" +
		"		// ambient light										\n" +
		"		currentLight = max(currentLight, arrLightColors[4]);		" + 
		"		currentLight = min(currentLight, vec4(1.0,1.0,1.0,1.0));\n" + 
		"		currentLight = currentLight * vec4(vColor.x, vColor.y, vColor.z, 1.0) * 4.0;	\n" +
		"		v_color = min(currentLight, vec4(1.0,1.0,1.0,1.0));		\n" +
		"		v_color.a = vColor.a;	// preserve vertex alpha 		\n" +
		"    }															\n" +
		"	";
		
	// simple normal 3d world 3d transformation shader
	private static final String vs_shader_normaltransform_gouraud = "				\n" +
		"	#ifdef GL_ES												\n" +
		"	precision highp float;										\n" +
		"	#endif														\n" +
		"	uniform mat4 worldviewproj;									\n" +
		"																\n" +
		"	attribute vec4 vPosition;									\n" +
		"    attribute vec2 vTexCoord1;									\n" +
		"	attribute vec2 vTexCoord2;									\n" +
		"	attribute vec4 vNormal;										\n" +
		"	attribute vec4 vColor;										\n" +
		"																\n" +
		"    varying vec2 v_texCoord1;									\n" +
		"	varying vec2 v_texCoord2;									\n" +
		"	varying vec4 v_color;										\n" +
		"																\n" +
		"    void main()													\n" +
		"    {															\n" +
		"        gl_Position = worldviewproj * vPosition;				\n" +
		"        v_texCoord1 = vTexCoord1.st;							\n" +
		"		v_texCoord2 = vTexCoord2.st;							\n" +
		"		v_color = vColor;										\n" +
		"    }															\n" +
		"	";

		
	 // 3d world 3d transformation shader generating a reflection in texture coordinate 2
	 // normaltransform is the inverse transpose of the upper 3x3 part of the modelview matrix.
	private static final String vs_shader_reflectiontransform = "		\n" +
		"	#ifdef GL_ES												\n" +
		"	precision highp float;										\n" +
		"	#endif														\n" +
		"	uniform mat4 worldviewproj;									\n" +
		"	uniform mat4 normaltransform;								\n" +
		"	uniform mat4 modelviewtransform;							\n" +
		"																\n" +
		"	attribute vec4 vPosition;									\n" +
		"    attribute vec3 vNormal;										\n" +
		"    attribute vec2 vTexCoord1;									\n" +
		"	attribute vec2 vTexCoord2;									\n" +
		"																\n" +
		"    varying vec2 v_texCoord1;									\n" +
		"	varying vec2 v_texCoord2;									\n" +
		"																\n" +
		"    void main()													\n" +
		"    {															\n" +
		"        gl_Position = worldviewproj * vPosition;					\n" +
		"																	\n" +
		"		//	use reflection											\n" +
		"		vec4 pos = modelviewtransform * vPosition;					\n" +
		"		vec4 n = normalize(normaltransform * vec4(vNormal, 1));		\n" +
		"		vec3 r = reflect( pos.xyz, n.xyz );							\n" +
		"		float m = sqrt( r.x*r.x + r.y*r.y + (r.z+1.0)*(r.z+1.0) ); \n" +
		"															\n" +
		"		//	texture coordinates								\n" +
		"		v_texCoord1 = vTexCoord1.st;						\n" +
		"		v_texCoord2.x = r.x / m  + 0.5;						\n" +
		"		v_texCoord2.y = r.y / m  + 0.5;						\n" +
		"    }														\n" +
		"	";	
		
		
		// same shader as before, but now with light
	private static final String vs_shader_reflectiontransform_with_light = "		\n" +
		"	#ifdef GL_ES												\n" +
		"	precision highp float;										\n" +
		"	#endif														\n" +
		"	uniform mat4 worldviewproj;									\n" +
		"	uniform mat4 normaltransform;								\n" +
		"	uniform mat4 modelviewtransform;							\n" +
		"	uniform vec4 arrLightPositions[4];							\n" +
		"	uniform vec4 arrLightColors[5]; 							\n" +
		"	uniform vec3 vecDirLight; 									\n" +
		"	uniform vec4 colorDirLight; 								\n" +
		"																\n" +
		"	attribute vec4 vPosition;									\n" +
		"    attribute vec3 vNormal;										\n" +
		"    attribute vec2 vTexCoord1;									\n" +
		"	attribute vec2 vTexCoord2;									\n" +
		"																\n" +
		"    varying vec2 v_texCoord1;									\n" +
		"	varying vec2 v_texCoord2;									\n" +
		"	varying vec4 v_color;										\n" +
		"																\n" +
		"    void main()													\n" +
		"    {															\n" +
		"        gl_Position = worldviewproj * vPosition;					\n" +
		"																	\n" +
		"		//	use reflection											\n" +
		"		vec4 pos = modelviewtransform * vPosition;					\n" +
		"		vec4 nt = normalize(normaltransform * vec4(vNormal, 1));		\n" +
		"		vec3 r = reflect( pos.xyz, nt.xyz );							\n" +
		"		float m = sqrt( r.x*r.x + r.y*r.y + (r.z+1.0)*(r.z+1.0) ); \n" +
		"		//	texture coordinates								\n" +
		"		v_texCoord1 = vTexCoord1.st;						\n" +
		"		v_texCoord2.x = r.x / m  + 0.5;						\n" +
		"		v_texCoord2.y = r.y / m  + 0.5;						\n" +
		"															\n" +
		"		vec3 n = normalize(vec3(vNormal.xyz));					\n" +
		"		vec4 currentLight = vec4(0.0, 0.0, 0.0, 1.0);	 		\n" +
		"		for(int i=0; i<4; ++i)									\n" +
		"		{														\n" +
		"			vec3 lPos = vec3(arrLightPositions[i].xyz);			\n" +
		"			vec3 vertexToLight = lPos - vec3(vPosition.xyz);	\n" +
		"			float distance = length( vertexToLight );			\n" +
		"			float distanceFact = 1.0 / (arrLightPositions[i].w * distance); \n" +
		"			vertexToLight = normalize(vertexToLight); 			\n" +
		"			float angle = max(0.0, dot(n, vertexToLight));		\n" +
		"			float intensity = angle * distanceFact * 0.25;				\n" +
		"			currentLight = currentLight + vec4(arrLightColors[i].x*intensity, arrLightColors[i].y*intensity, arrLightColors[i].z*intensity, 1.0);		\n" +
		"		}														\n" +
		"		// directional light									\n" +
		"		float dirlight = max(0.0, dot(n, vecDirLight));			\n" +
		"		currentLight = currentLight + vec4(colorDirLight.x*dirlight, colorDirLight.y*dirlight, colorDirLight.z*dirlight, 1.0);		\n" + 
		"																\n" +
		"		// ambient light										\n" +
		"		currentLight = max(currentLight, arrLightColors[4]);		" + 
		"		currentLight = min(currentLight, vec4(1.0,1.0,1.0,1.0));\n" + 
		"		//v_color = currentLight;								\n" +
		"		v_color = min(currentLight * 4.0, vec4(1.0,1.0,1.0,1.0));		\n" +
		"																\n" +
		"    }														\n" +
		"	";	
	
	private static final String vs_shader_normalmappedtransform = 
		"	#ifdef GL_ES												\n" +
		"	precision highp float;										\n" +
		"	#endif														\n" +
		"																\n" +
		"	uniform mat4 worldviewproj;									\n" +
		"	uniform mat4 normaltransform;								\n" +
		"	uniform mat4 worldtransform;								\n" +
		"	uniform vec4 arrLightPositions[4];							\n" +
		"	uniform vec4 arrLightColors[5]; 							\n" +
		"																\n" +
		"	attribute vec4 vPosition;									\n" +
	    "	attribute vec3 vNormal;										\n" +
		"	attribute vec4 vColor;										\n" +
	    "	attribute vec2 vTexCoord1;									\n" +
		"	attribute vec2 vTexCoord2;									\n" +
		"	attribute vec3 vBinormal;									\n" +
		"	attribute vec3 vTangent;									\n" +
		"																\n" +
		"	// Output:													\n" +
	    "	varying vec2 v_texCoord1;									\n" +
		"	varying vec2 v_texCoord2;									\n" +
		"	varying vec3 v_lightVector[4];								\n" +
		"	varying vec3 v_lightColor[4];								\n" +
		"	varying vec3 ambientLight;									\n" +
		"																\n" +
	    "	void main()													\n" +
	    "	{															\n" +
	    "	   gl_Position = worldviewproj * vPosition;				\n" +
	    "	    v_texCoord1 = vTexCoord1.st;							\n" +
		"		v_texCoord2 = vTexCoord2.st;							\n" +
		"																\n" +
		"		vec4 pos = vec4(dot(vPosition, worldtransform[0]), dot(vPosition, worldtransform[1]), dot(vPosition, worldtransform[2]), dot(vPosition, worldtransform[3]));							\n" +
		"																\n" +
		"		// transform normal, binormal and tangent					\n" +
		"		vec3 normal = vec3(dot(vNormal.xyz, worldtransform[0].xyz), dot(vNormal.xyz, worldtransform[1].xyz), dot(vNormal.xyz, worldtransform[2].xyz));		\n" +
		"		vec3 tangent = vec3(dot(vTangent.xyz, worldtransform[0].xyz), dot(vTangent.xyz, worldtransform[1].xyz), dot(vTangent.xyz, worldtransform[2].xyz));     \n" +
		"		vec3 binormal = vec3(dot(vBinormal.xyz, worldtransform[0].xyz), dot(vBinormal.xyz, worldtransform[1].xyz), dot(vBinormal.xyz, worldtransform[2].xyz));     \n" +
		"																\n" +
		"		vec3 temp = vec3(0.0, 0.0, 0.0);						\n" +
		"		for(int i=0; i<4; ++i) 									\n" +
		"		{														\n" +
		"			vec3 lightPos = vec3(arrLightPositions[i].xyz);		\n" +
		"			vec3 vertexToLight = lightPos - vec3(pos.xyz); \n" +
		"																\n" +
		"			// transform the light vector 1 with U, V, W		\n" +
		"			temp.x = dot(tangent.xyz, vertexToLight);				\n" +
		"			temp.y = dot(binormal.xyz, vertexToLight);				\n" +
		"			temp.z = dot(normal.xyz, vertexToLight);				\n" +
		"																\n" +
		"			// normalize light vector					\n" +
		"			temp = normalize(temp); 					\n" +
		"																\n" +
		"			// move from -1..1 to 0..1 and put into output		\n" +
		"			temp = temp * 0.5;							\n" +
		"			temp = temp + vec3(0.5,0.5,0.5);			\n" +
		"			v_lightVector[i] = temp;				\n" +
		"														\n" +
		"			// calculate attenuation					\n" +
		"			float distanceFact = 1.0 / sqrt(dot(vertexToLight, vertexToLight) * arrLightPositions[i].w); \n" +
		"			v_lightColor[i] = min(vec3(arrLightColors[i].x*distanceFact, arrLightColors[i].y*distanceFact, arrLightColors[i].z*distanceFact), vec3(1,1,1));		\n" +
		"			\n" +
		"		}														\n" +
		"		// ambient light										\n" +
		"		ambientLight = arrLightColors[4].xyz;					\n" +
	    "	}																\n" +
		"	";	
		
	private static final String fs_shader_onlyfirsttexture = "				\n" +
		"	#ifdef GL_ES												\n" +
		"	precision highp float;										\n" +
		"	#endif														\n" +
		"	uniform sampler2D texture1;									\n" +
		"	uniform sampler2D texture2;									\n" +
		"																\n" +
		"    varying vec2 v_texCoord1;									\n" +
		"	varying vec2 v_texCoord2;									\n" +
		"																\n" +
		"    void main()													\n" +
		"    {															\n" +
		"        vec2 texCoord = vec2(v_texCoord1.s, v_texCoord1.t);		\n" +
		"        gl_FragColor = texture2D(texture1, texCoord);			\n" +
		"    }															\n" +
		"	";							

	private static final String fs_shader_onlyfirsttexture_gouraud	 = "	\n" +
		"	#ifdef GL_ES												\n" +
		"	precision highp float;										\n" +
		"	#endif														\n" +
		"	uniform sampler2D texture1;									\n" +
		"	uniform sampler2D texture2;									\n" +
		"																\n" +
		"    varying vec2 v_texCoord1;									\n" +
		"	varying vec2 v_texCoord2;									\n" +
		"	varying vec4 v_color;										\n" +
		"																\n" +
		"    void main()													\n" +
		"    {															\n" +
		"        vec2 texCoord = vec2(v_texCoord1.s, v_texCoord1.t);		\n" +
		"        gl_FragColor = texture2D(texture1, texCoord) * v_color * 4.0;	\n" +
		"    }															\n" +
		"	";	
	
	private static final String fs_shader_vertex_alpha_two_textureblend = "	\n" +
			"	#ifdef GL_ES												\n" +
			"	precision highp float;										\n" +
			"	#endif														\n" +
			"	uniform sampler2D texture1;									\n" +
			"	uniform sampler2D texture2;									\n" +
			"\n" +
			"varying vec4 v_color;										\n" +
		    "varying vec2 v_texCoord1;									\n" +
			"varying vec2 v_texCoord2;									\n" +
			"\n" +
		    "void main()												\n" +
		    "{															\n" +
		    "    vec2 texCoord = vec2(v_texCoord1.s, v_texCoord1.t);	\n" +
		    "	vec4 color1 = texture2D(texture1, texCoord);			\n" +
			"	vec4 color2 = texture2D(texture2, texCoord);			\n" +
			"	color1 = ((1.0 - v_color.w) * color1) + (v_color.w * color2);	// interpolate texture colors based on vertex alpha	 \n" +
			"	gl_FragColor = color1 * v_color * 4.0;					\n" +
		    "}															\n" +
			"";		
	
	private static final String fs_shader_onlyfirsttexture_gouraud_alpharef	 = "	\n" +
			"	#ifdef GL_ES												\n" +
			"	precision highp float;										\n" +
			"	#endif														\n" +
			"	uniform sampler2D texture1;									\n" +
			"	uniform sampler2D texture2;									\n" +
			"																\n" +
			"   varying vec2 v_texCoord1;									\n" +
			"	varying vec2 v_texCoord2;									\n" +
			"	varying vec4 v_color;										\n" +
			"																\n" +
			"    void main()												\n" +
			"    {															\n" +
			"        vec2 texCoord = vec2(v_texCoord1.s, v_texCoord1.t);	\n" +
			"		 vec4 clr = texture2D(texture1, texCoord) * v_color;	\n" +
			"		 if(clr.a < 0.5)										\n" +
			"			discard;											\n" +
			"        gl_FragColor = clr * 4.0;	\n" +
			"    }															\n" +
			"	";	
		
	private static final String fs_shader_lightmapcombine = "				\n" +
		"	#ifdef GL_ES												\n" +
		"	precision highp float;										\n" +
		"	#endif														\n" +
		"	uniform sampler2D texture1;									\n" +
		"	uniform sampler2D texture2;									\n" +
		"																\n" +
		"    varying vec2 v_texCoord1;									\n" +
		"	varying vec2 v_texCoord2;									\n" +
		"																\n" +
		"    void main()													\n" +
		"    {															\n" +
		"       vec2 texCoord1 = vec2(v_texCoord1.s, v_texCoord1.t);	\n" +
		"		vec2 texCoord2 = vec2(v_texCoord2.s, v_texCoord2.t);	\n" +
		"       vec4 col1 = texture2D(texture1, texCoord1);				\n" +
		"		vec4 col2 = texture2D(texture2, texCoord2);				\n" +
		"		gl_FragColor = col1 * col2;								\n" +
		"    }															\n" +
		"	";		

	private static final String fs_shader_lightmapcombine_m4 = "		\n" +
		"	#ifdef GL_ES												\n" +
		"	precision highp float;										\n" +
		"	#endif														\n" +
		"	uniform sampler2D texture1;									\n" +
		"	uniform sampler2D texture2;									\n" +
		"																\n" +
		"    varying vec2 v_texCoord1;									\n" +
		"	varying vec2 v_texCoord2;									\n" +
		"																\n" +
		"    void main()													\n" +
		"    {															\n" +
		"        vec2 texCoord1 = vec2(v_texCoord1.s, v_texCoord1.t);	\n" +
		"		vec2 texCoord2 = vec2(v_texCoord2.s, v_texCoord2.t);	\n" +
		"        vec4 col1 = texture2D(texture1, texCoord1);				\n" +
		"		vec4 col2 = texture2D(texture2, texCoord2);				\n" +
		"		gl_FragColor = col1 * col2 * 3.0;						\n" +
		"    }															\n" +
		"	";			
		
	private static final String fs_shader_lightmapcombine_gouraud = "	\n" +
		"	#ifdef GL_ES												\n" +
		"	precision highp float;										\n" +
		"	#endif														\n" +
		"	uniform sampler2D texture1;									\n" +
		"	uniform sampler2D texture2;									\n" +
		"																\n" +
		"    varying vec2 v_texCoord1;									\n" +
		"	varying vec2 v_texCoord2;									\n" +
		"	varying vec4 v_color;										\n" +
		"																\n" +
		"    void main()												\n" +
		"    {															\n" +
		"        vec2 texCoord1 = vec2(v_texCoord1.s, v_texCoord1.t);	\n" +
		"		vec2 texCoord2 = vec2(v_texCoord2.s, v_texCoord2.t);	\n" +
		"        vec4 col1 = texture2D(texture1, texCoord1);			\n" +
		"		vec4 col2 = texture2D(texture2, texCoord2);				\n" +
		"		vec4 final = col1 * col2 * v_color * 4.0;				\n" +
		"		gl_FragColor = vec4(final.x, final.y, final.z, col1.w);	\n" +
		"    }															\n" +
		"	";		
	
	private static final String fs_shader_normalmapped = "		\n" +
		"	#ifdef GL_ES												\n" + 
		"	precision highp float;										\n" + 
		"	#endif														\n" + 
		"	uniform sampler2D texture1;									\n" + 
		"	uniform sampler2D texture2;									\n" + 
		"																\n" + 
		"   varying vec2 v_texCoord1;									\n" + 
		"	varying vec2 v_texCoord2;									\n" + 
		"	varying vec3 v_lightVector[4];								\n" + 
		"	varying vec3 v_lightColor[4];								\n" + 
		"	varying vec3 ambientLight;									\n" + 
		"																\n" + 
		"    void main()													\n" + 
		"    {															\n" + 
		"		vec4 colorMapSample = texture2D(texture1, v_texCoord1);	\n" + 
		"		vec3 normalMapVector = texture2D(texture2, v_texCoord1).xyz;\n" + 
		"		//normalMapVector -= vec3(0.5, 0.5, 0.5);					\n" + 
		"		//normalMapVector = normalize(normalMapVector); 			\n" + 
		"		normalMapVector *= vec3(2.0, 2.0, 2.0);					\n" + 
		"		normalMapVector -= vec3(1.0, 1.0, 1.0);					\n" + 
		"																\n" + 
		"		vec3 totallight = vec3(0.0, 0.0, 0.0);						\n" + 
		"		for(int i=0; i<4; ++i) 									\n" + 
		"		{														\n" + 
		"			// process light									\n" + 
		"			//vec3 lightvect = v_lightVector[i] + vec3(-0.5, -0.5, -0.5); \n" + 
		"			vec3 lightvect = (v_lightVector[i] * vec3(2.0, 2.0, 2.0)) - vec3(1.0, 1.0, 1.0); \n" + 
		"			lightvect = normalize(lightvect);					\n" + 
		"			float luminance = dot(lightvect, normalMapVector); // normal DOT light		\n" + 
		"			luminance = clamp(luminance, 0.0, 1.0);	// clamp result to positive numbers		\n" + 
		"			lightvect = luminance * v_lightColor[i];	// luminance * light color \n" + 
		"																\n" + 
		"			// add to previously calculated lights				\n" + 
		"			totallight = totallight + lightvect;				\n" + 
		"		}														\n" + 
		"																\n" + 
		"		totallight = totallight + ambientLight;					\n" + 
		"		// 0.25 because of new modulatex4 mode					\n" +
		"		gl_FragColor = colorMapSample * 0.25 * vec4(totallight.x, totallight.y, totallight.z, 0.0) * 4.0;	\n" + 
		"   }															\n" + 
		"	";
		
	// ----------------------------------------------------------------------------
	// Same shaders as above, but with fog
	// ----------------------------------------------------------------------------

	// the 1.442695 is because we use fixed function like exponential fog, like this:
	// Exponantial fog:
	//   const float LOG2E = 1.442695; // = 1 / log(2)
	//   fog = exp2(-gl_Fog.density * gl_FogFragCoord * LOG2E);
	// Exponantial squared fog:
	//   fog = exp2(-gl_Fog.density * gl_Fog.density * gl_FogFragCoord * gl_FogFragCoord * LOG2E);
	private static final String fs_shader_onlyfirsttexture_gouraud_fog	 = 
		"	#ifdef GL_ES												\n" + 
		"	precision highp float;										\n" + 
		"	#endif														\n" + 
		"uniform sampler2D texture1;									" + 
		"uniform sampler2D texture2;									" + 
		"uniform vec4 fogColor;										" + 
		"uniform float fogDensity;									" + 
		"															" + 
		"varying vec4 v_color;										" + 
		"varying vec2 v_texCoord1;									" + 
		"varying vec2 v_texCoord2;									" + 
		"															" + 
		"void main()													" + 
		"{															" + 
		"	vec2 texCoord = vec2(v_texCoord1.s, v_texCoord1.t);		" + 
		"	vec4 tmpFragColor = texture2D(texture1, texCoord) * v_color;							" + 
		"	float z = gl_FragCoord.z / gl_FragCoord.w; 												\n" + 
		"	float fogFactor = clamp(exp2( -fogDensity * z * 1.442695), 0.0, 1.0); 	\n" + 
		"	gl_FragColor = mix(fogColor, tmpFragColor * 4.0, fogFactor);									\n" + 
		"	gl_FragColor.a = tmpFragColor.a;														\n" + 
		"}";	
		
	// see fs_shader_onlyfirsttexture_gouraud_fog for details
	private static final String fs_shader_lightmapcombine_fog = "				" +
		"	#ifdef GL_ES												\n" + 
		"	precision highp float;										\n" + 
		"	#endif														\n" + 
		"uniform sampler2D texture1;									" +
		"uniform sampler2D texture2;									" +
		"uniform vec4 fogColor;										" +
		"uniform float fogDensity;									" +
		"															" +
		"varying vec2 v_texCoord1;									" +
		"varying vec2 v_texCoord2;									" +
		"															" +
		"void main()													" +
		"{															" +
		"	vec2 texCoord1 = vec2(v_texCoord1.s, v_texCoord1.t);	" +
		"	vec2 texCoord2 = vec2(v_texCoord2.s, v_texCoord2.t);	" +
		"	vec4 col1 = texture2D(texture1, texCoord1);				" +
		"	vec4 col2 = texture2D(texture2, texCoord2);				" +
		"	vec4 tmpFragColor = col1 * col2;							" +
		"	float z = gl_FragCoord.z / gl_FragCoord.w; 												\n" +
		"	float fogFactor = clamp(exp2( -fogDensity * z * 1.442695), 0.0, 1.0); 	\n" +
		"	gl_FragColor = mix(fogColor, tmpFragColor * 4.0, fogFactor);									\n" +
		"	gl_FragColor.a = tmpFragColor.a;														\n" +
		"}															" +
		"";	
		
	private static final String fs_shader_onlyfirsttexture_gouraud_alpharef_fog	= "		" +
		"	#ifdef GL_ES											\n" + 
		"	precision highp float;									\n" + 
		"	#endif													\n" + 
		"uniform sampler2D texture1;								" +
		"uniform sampler2D texture2;								" +
		"uniform vec4 fogColor;										" +
		"uniform float fogDensity;									" +
		"															" +
		"varying vec4 v_color;										" +
		"varying vec2 v_texCoord1;									" +
		"varying vec2 v_texCoord2;									" +
		"															" +
		"void main()												" +
		"{															" +
		"	vec2 texCoord = vec2(v_texCoord1.s, v_texCoord1.t);		" +
		"	vec4 tmpFragColor = texture2D(texture1, texCoord) * v_color;							" +
		"	if(tmpFragColor.a < 0.5)								" +
		"		discard;											" +
		"	float z = gl_FragCoord.z / gl_FragCoord.w; 												\n" +
		"	float fogFactor = clamp(exp2( -fogDensity * z * 1.442695), 0.0, 1.0); 	\n" +
		"	gl_FragColor = mix(fogColor, tmpFragColor * 4.0, fogFactor);									\n" +
		"	gl_FragColor.a = tmpFragColor.a;														\n" +
		"}															" +
		"";

	private static final String fs_shader_lightmapcombine_m4_fog = "		" +
		"	#ifdef GL_ES											\n" + 
		"	precision highp float;									\n" + 
		"	#endif													\n" + 
		"uniform sampler2D texture1;								" +
		"uniform sampler2D texture2;								" +
		"uniform vec4 fogColor;										" +
		"uniform float fogDensity;									" +
		"															" +
		"varying vec2 v_texCoord1;									" +
		"varying vec2 v_texCoord2;									" +
		"															" +
		"void main()													" +
		"{															" +
		"	vec2 texCoord1 = vec2(v_texCoord1.s, v_texCoord1.t);	" +
		"	vec2 texCoord2 = vec2(v_texCoord2.s, v_texCoord2.t);	" +
		"	vec4 col1 = texture2D(texture1, texCoord1);				" +
		"	vec4 col2 = texture2D(texture2, texCoord2);				" +
		"	vec4 tmpFragColor = col1 * col2 * 3.0;							" +
		"	float z = gl_FragCoord.z / gl_FragCoord.w; 												\n" +
		"	float fogFactor = clamp(exp2( -fogDensity * z * 1.442695), 0.0, 1.0); 	\n" +
		"	gl_FragColor = mix(fogColor, tmpFragColor * 4.0, fogFactor);									\n" +
		"	gl_FragColor.a = tmpFragColor.a;														\n" +
		"}															" +
		"";			
		
	private static final String fs_shader_vertex_alpha_two_textureblend_fog	 = "	" +
		"	#ifdef GL_ES											\n" + 
		"	precision highp float;									\n" + 
		"	#endif													\n" + 
		"uniform sampler2D texture1;								" +
		"uniform sampler2D texture2;								" +
		"uniform vec4 fogColor;										" +
		"uniform float fogDensity;									" +
		"															" +
		"varying vec4 v_color;										" +
		"varying vec2 v_texCoord1;									" +
		"varying vec2 v_texCoord2;									" +
		"															" +
		"void main()												" +
		"{															" +
		"	vec2 texCoord = vec2(v_texCoord1.s, v_texCoord1.t);		" +
		"	vec4 color1 = texture2D(texture1, texCoord);			" +
		"	vec4 color2 = texture2D(texture2, texCoord);			" +
		"	color1 = ((1.0 - v_color.w) * color1) + (v_color.w * color2);	// interpolate texture colors based on vertex alpha	 \n" +
		"	vec4 tmpFragColor = color1 * v_color;							" +
		"	float z = gl_FragCoord.z / gl_FragCoord.w; 												\n" +
		"	float fogFactor = clamp(exp2( -fogDensity * z * 1.442695), 0.0, 1.0); 	\n" +
		"	gl_FragColor = mix(fogColor, tmpFragColor * 4.0, fogFactor);									\n" +
		"	gl_FragColor.a = tmpFragColor.a;														\n" +
		"}															" +
		"";	
		
	private static final String fs_shader_lightmapcombine_gouraud_fog = "	" +
		"	#ifdef GL_ES											\n" + 
		"	precision highp float;									\n" + 
		"	#endif													\n" + 
		"uniform sampler2D texture1;								" +
		"uniform sampler2D texture2;								" +
		"uniform vec4 fogColor;										" +
		"uniform float fogDensity;									" +
		"															" +
		"varying vec4 v_color;										" +
		"varying vec2 v_texCoord1;									" +
		"varying vec2 v_texCoord2;									" +
		"															" +
		"void main()												" +
		"{															" +
		"	vec2 texCoord1 = vec2(v_texCoord1.s, v_texCoord1.t);	" +
		"	vec2 texCoord2 = vec2(v_texCoord2.s, v_texCoord2.t);	" +
		"	vec4 col1 = texture2D(texture1, texCoord1);				" +
		"	vec4 col2 = texture2D(texture2, texCoord2);				" +
		"	vec4 final = col1 * col2 * v_color;						" +
		"	vec4 tmpFragColor = vec4(final.x, final.y, final.z, col1.w);							" +
		"	float z = gl_FragCoord.z / gl_FragCoord.w; 												\n" +
		"	float fogFactor = clamp(exp2( -fogDensity * z * 1.442695), 0.0, 1.0); 	\n" +
		"	gl_FragColor = mix(fogColor, tmpFragColor * 4.0, fogFactor);									\n" +
		"	gl_FragColor.a = tmpFragColor.a;														\n" +
		"}															" +
		"";	
	
	// same as vs_shader_normaltransform_with_light but alsow with grass movement
	private static final String vs_shader_normaltransform_with_light_movegrass =
	"	uniform mat4 worldviewproj;									\n" + 
	"	uniform mat4 worldtransform;								\n" + 
	"	uniform vec4 arrLightPositions[4];							\n" + 
	"	uniform vec4 arrLightColors[5]; 							\n" + 
	"	uniform vec3 vecDirLight; 									\n" + 
	"	uniform vec4 colorDirLight; 								\n" + 
	"	uniform float grassMovement;								\n" + 
	"	uniform float windStrength;									\n" + 
	"																" + 
	"	attribute vec4 vPosition;									" + 
	"    attribute vec4 vNormal;										" + 
	"	attribute vec4 vColor;										" + 
	"    attribute vec2 vTexCoord1;									" + 
	"	attribute vec2 vTexCoord2;									" + 
	"																" + 
	"	varying vec4 v_color;										" + 
	"    varying vec2 v_texCoord1;									" + 
	"	varying vec2 v_texCoord2;									" + 
	"																" + 
	"    void main()													" + 
	"    {															" + 
	"		vec4 grasspos = vPosition;							" + 
	"		grasspos.x += sin(grassMovement + ((worldtransform[3].x + vPosition.x) / 10.0)) * (1.0 - vTexCoord1.y) * windStrength;	" + 
	"        gl_Position = worldviewproj * grasspos;					" + 
	"        v_texCoord1 = vTexCoord1.st;							" + 
	"		v_texCoord2 = vTexCoord2.st;							" + 
	"																\n"
			+ vs_shader_light_part + 		
		"	currentLight = currentLight * vec4(vColor.x, vColor.y, vColor.z, 1.0);	" + 
	"		v_color = min(currentLight * 4.0, vec4(1.0,1.0,1.0,1.0));		" + 
	"		v_color.a = vColor.a;	// preserve vertex alpha \n" + 
	"    }															" + 
	"	";
	
	public FlaceTexture getRenderTarget()
	{
		return LastRenderTarget;
	}
	
	
	public FlaceTexture addRenderTargetTexture(int sx, int sy)
	{
		int fboId = 0;
		int textureId = 0;
		int renderBufferId = 0;
		
		int[] temp = new int[1];
		//generate fbo id
		GLES20.glGenFramebuffers(1, temp, 0);
		fboId = temp[0];
		
		//generate texture
		GLES20.glGenTextures(1, temp, 0);
		textureId = temp[0];
		
		//generate render buffer
		GLES20.glGenRenderbuffers(1, temp, 0);
		renderBufferId = temp[0];
		
		//Bind Frame buffer 
		GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, fboId);
		
		//Bind texture
		GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId);
		
		//Define texture parameters 
		GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, sx, sy, 0, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, null);
		GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
		GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
		GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
		GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
		
		//Bind render buffer and define buffer dimension
		GLES20.glBindRenderbuffer(GLES20.GL_RENDERBUFFER, renderBufferId);
		GLES20.glRenderbufferStorage(GLES20.GL_RENDERBUFFER, GLES20.GL_DEPTH_COMPONENT16, sy, sy);
		
		//Attach texture FBO color attachment
		GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER, GLES20.GL_COLOR_ATTACHMENT0, GLES20.GL_TEXTURE_2D, textureId, 0);
		
		//Attach render buffer to depth attachment
		GLES20.glFramebufferRenderbuffer(GLES20.GL_FRAMEBUFFER, GLES20.GL_DEPTH_ATTACHMENT, GLES20.GL_RENDERBUFFER, renderBufferId);
		
		//we are done, reset
		GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
		GLES20.glBindRenderbuffer(GLES20.GL_RENDERBUFFER, 0);
		GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
		
		// create texture
		FlaceTexture tex = new FlaceTexture();
	    tex.Name = "";
	    tex.Bmp = null;
	    tex.Loaded = true;
	    tex.loadedOpenGLBitmapID = textureId;
	    tex.CachedWidth = sx;
		tex.CachedHeight = sy;
		tex.OriginalWidth = sx;
		tex.OriginalHeight = sy;
		tex.usedInstanceId = currentInstanceId;
		tex.IsFor2DBitmapRendering = true;
		tex.RTTFBOId = fboId;
		
		return tex;
	}
	
	public Boolean setRenderTarget(FlaceTexture texture, Boolean clearBackBuffer, Boolean clearZBuffer, int bgcolor)
	{
		if (texture != null)
		{
			GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, texture.RTTFBOId);
			GLES20.glViewport(0, 0, texture.CachedWidth, texture.CachedHeight);
		}
		else
		{
			GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
			GLES20.glViewport(0, 0, Width, Height);
		}
		
		if (clearBackBuffer || clearZBuffer)
		{
			int mask = 0;
			
			if (clearBackBuffer)
			{
				mask |= GLES20.GL_COLOR_BUFFER_BIT;
				GLES20.glClearColor( 
						ColorTool.getRed(bgcolor)/255.0f,
		                ColorTool.getGreen(bgcolor)/255.0f,
						ColorTool.getBlue(bgcolor)/255.0f,
						1.0f);
			}
			
			if (clearZBuffer)
			{
				GLES20.glClearDepthf(InvertedDepthTest ? 0.0f : 1.0f);
				
				mask |= GLES20.GL_DEPTH_BUFFER_BIT;
			}
			
			GLES20.glDepthMask(true);
			 
			GLES20.glClear(mask);	
		}
		
		return true;
	}
			
}

