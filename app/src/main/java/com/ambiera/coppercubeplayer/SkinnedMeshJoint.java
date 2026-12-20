package com.ambiera.coppercubeplayer;

import java.util.ArrayList;

public class SkinnedMeshJoint
{
	public String Name;
	public Matrix4 LocalMatrix = new Matrix4();
	public ArrayList<SkinnedMeshJoint> Children = new ArrayList<SkinnedMeshJoint>(); // SkinnedMeshJoint
	public ArrayList<Integer> AttachedMeshes = new ArrayList<Integer>(); // int
	public ArrayList<SkinnedMeshPositionKey> PositionKeys = new ArrayList<SkinnedMeshPositionKey>(); // SkinnedMeshPositionKey
	public ArrayList<SkinnedMeshScaleKey> ScaleKeys = new ArrayList<SkinnedMeshScaleKey>(); // SkinnedMeshScaleKey
	public ArrayList<SkinnedMeshRotationKey> RotationKeys = new ArrayList<SkinnedMeshRotationKey>(); // SkinnedMeshRotationKey
	//public ArrayList<SkinnedMeshWeight> Weights = new ArrayList<SkinnedMeshWeight>(); // SkinnedMeshWeight
	
	public SkinnedMeshWeight[] Weights;
	
	// runtime:
	public Matrix4 GlobalMatrix = new Matrix4();
	public Matrix4 GlobalAnimatedMatrix = new Matrix4();
	public Matrix4 LocalAnimatedMatrix = new Matrix4();
	public Vect3dF Animatedposition = new Vect3dF(0,0,0);
	public Vect3dF Animatedscale = new Vect3dF(1,1,1);
	public Quaternion Animatedrotation = new Quaternion();
	public Matrix4 GlobalInversedMatrix = new Matrix4(); //the x format pre-calculates this
	
	// private:
	//public SkinnedMeshJoint UseAnimationFrom = null;
	//public boolean LocalAnimatedMatrix_Animated = false;
	public boolean GlobalSkinningSpace = false;
	
	public int positionHint = -1;
	public int scaleHint = -1;
	public int rotationHint = -1;
	
	public SkinnedMeshJoint()
	{
		
	}
}

