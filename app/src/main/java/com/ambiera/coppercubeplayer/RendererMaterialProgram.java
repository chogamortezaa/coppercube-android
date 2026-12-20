package com.ambiera.coppercubeplayer;

import android.opengl.GLES20;
	
public class RendererMaterialProgram
{
	int programId; 
 
	public boolean blendenabled; 
	public int blendsfactor; 
	public int blenddfactor; 
	
	public int locWorldViewProj;   // = gl.getUniformLocation(program, "worldviewproj");
	public int locNormalMatrix;    // = gl.getUniformLocation(program, "normaltransform");
	public int locModelViewMatrix; // = gl.getUniformLocation(program, "modelviewtransform");
	public int locLightPositions;  // = gl.getUniformLocation(program, "arrLightPositions");
	public int locLightColors;     // = gl.getUniformLocation(program, "arrLightColors");
	public int locModelWorldMatrix;// = gl.glGetUniformLocation(program.programId, "worldtransform");
	public int locDirectionalLight;
	public int locDirectionalLightColor;
	public int locFogColor;
	public int locFogDensity;
	public int locGrassMovement;
	public int locWindStrength;
	public boolean UsesNormals;
	public boolean UsesTCoords2;
	public boolean UsesColors;
	public boolean UsesLights;
	
	public IShaderConstanctCallback ShaderCallback;
}

