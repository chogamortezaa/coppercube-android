package com.ambiera.coppercubeplayer;

import java.util.ArrayList;
	
// Note for Android:
// This is very slow on old Android devices without hardware floating point support.
// Only devices with an ArmV7 processor have a hardware floating point support. Maybe write a warning. 
public class SkinnedMesh extends AnimatedMesh
{
	private static final int EIM_CONSTANT = 0;
	private static final int EIM_LINEAR = 1;
	private static final int EIM_COUNT = 2;
	
	private float AnimationFrames = 0.0f;
	public MeshBuffer[] LocalBuffers; // MeshBuffer
	public ArrayList<SkinnedMeshJoint> AllJoints = new ArrayList<SkinnedMeshJoint>(); // Joints
	public ArrayList<SkinnedMeshJoint> RootJoints = new ArrayList<SkinnedMeshJoint>(); // Joints
	public float DefaultFPS = 0;
			
	private boolean HasAnimation;
	private boolean PreparedForSkinning;

	private float LastAnimatedFrame;
	private float LastSkinnedFrame;
	private boolean BoneControlUsed;
	private Box3dF BoundingBox = new Box3dF();
	public Box3dF StaticCollisionBoundingBox = new Box3dF();
	private int InterpolationMode = EIM_LINEAR;
				
	//private ArrayList<ArrayList< Boolean > > Vertices_Moved = new ArrayList< ArrayList< Boolean > >();
	private boolean[] Vertices_Moved[];
	
	public ArrayList<NamedAnimationRange> NamedAnimationRanges = new ArrayList<NamedAnimationRange>(); // NamedAnimationRange
	
	public boolean skinDoesNotMatchJointPositions = true;
	
	public SkinnedMesh()
	{
		
	}
	
	public void AddMeshBuffer(MeshBuffer buf)
	{
		if (LocalBuffers == null)
		{
			LocalBuffers = new MeshBuffer[1];
			LocalBuffers[0] = buf;
		}
		else
		{
			MeshBuffer[] old = LocalBuffers;
			LocalBuffers = new MeshBuffer[old.length+1];
			
			for (int i=0; i<old.length; ++i)
				LocalBuffers[i] = old[i];
			
			LocalBuffers[old.length] = buf;
		}
	}
	
	public int getFrameCount()
	{
		return (int)Math.floor(AnimationFrames);
	}
	
	public Box3dF getBoundingBox()
	{
		return BoundingBox;
	}
	
	public Box3dF getStaticCollisionBoundingBox()
	{
		return StaticCollisionBoundingBox;
	}
	
	public void finalize()
	{
		LastAnimatedFrame = -1;
		LastSkinnedFrame = -1;
		
		// populate RootJoints
		
		int i=0;
		int j=0;
		MeshBuffer mbuffer;
		SkinnedMeshJoint joint;
		
		for (int CheckingIdx=0; CheckingIdx < AllJoints.size(); ++CheckingIdx)
		{
			boolean foundParent = false;
			
			for(i=0; i < AllJoints.size(); ++i)
			{
				joint = AllJoints.get(i);
				
				for (int n=0; n < joint.Children.size(); ++n)
				{
					if (joint.Children.get(n) == AllJoints.get(CheckingIdx))
						foundParent = true;
				}
			}

			if (!foundParent)
				RootJoints.add(AllJoints.get(CheckingIdx));
		}
		
		// Set array sizes
		
		Vertices_Moved = new boolean[LocalBuffers.length][];
					
		for (i=0; i<LocalBuffers.length; ++i)
		{
			mbuffer = LocalBuffers[i];
			int vtxcount = mbuffer.getVertexCount();
			
			boolean buf[] = new boolean[vtxcount];			
			Vertices_Moved[i] = buf;			
			
			for (int v=0; v<vtxcount; ++v)
				buf[v] = false;
		}
		
		checkForAnimation();
		CalculateGlobalMatrices(null, null);
		
		// rigid animation for non animated meshes
		
		for (i=0; i<AllJoints.size(); ++i)
		{	
			joint = AllJoints.get(i);
			for (j=0; j<joint.AttachedMeshes.size(); ++j)
			{
				mbuffer = LocalBuffers[joint.AttachedMeshes.get(j)];
				mbuffer.Transformation = joint.GlobalAnimatedMatrix.clone();
			}
		}
		
		// calculate bounding box
		
		if (LocalBuffers == null || LocalBuffers.length == 0)
			BoundingBox.reset(0,0,0);
		else
		{
			mbuffer = LocalBuffers[0];
			BoundingBox.MinEdge = mbuffer.Box.MinEdge.clone();
			BoundingBox.MaxEdge = mbuffer.Box.MaxEdge.clone();
			
			for (i=1; i<LocalBuffers.length; ++i)
			{
				mbuffer = LocalBuffers[i];
				if (mbuffer.Transformation == null)
					BoundingBox.addInternalBox(mbuffer.Box);
				else
				{
					Box3dF newbox = mbuffer.Box.clone();
					mbuffer.Transformation.transformBoxEx(newbox);
					BoundingBox.addInternalBox(newbox);
				}
			}
		}
		
		// debug output infos
		Debug.print("HasAnimation:" + HasAnimation + " Roots:" + RootJoints.size() + " Frames:" + AnimationFrames);
	}
	
	private void checkForAnimation()
	{
		HasAnimation = false;
		
		int i=0;
		int j=0;
		MeshBuffer mbuffer;
		SkinnedMeshJoint joint;
		
		for (i=0; i<AllJoints.size(); ++i)
		{	
			joint = AllJoints.get(i);
			if (joint.PositionKeys.size() > 0 ||
			    joint.ScaleKeys.size() > 0 ||
				joint.RotationKeys.size() > 0 ||
				joint.Weights != null )
			{
				HasAnimation = true;
				break;
			}
		}
		
		if (HasAnimation)
		{
			// Find the length of the animation
			
			AnimationFrames = 0;
			
			for (i=0; i<AllJoints.size(); ++i)
			{	
				joint = AllJoints.get(i);
				
				if (joint.PositionKeys.size() > 0 )
				{
					SkinnedMeshPositionKey poskey = joint.PositionKeys.get(joint.PositionKeys.size()-1);
					if (poskey.frame > AnimationFrames)
						AnimationFrames = poskey.frame;
				}
				
				if (joint.ScaleKeys.size() > 0 )
				{
					SkinnedMeshScaleKey scalekey = joint.ScaleKeys.get(joint.ScaleKeys.size()-1);
					if (scalekey.frame > AnimationFrames)
						AnimationFrames = scalekey.frame;
				}
				
				if (joint.RotationKeys.size() > 0 )
				{
					SkinnedMeshRotationKey rotkey = joint.RotationKeys.get(joint.RotationKeys.size()-1);
					if (rotkey.frame > AnimationFrames)
						AnimationFrames = rotkey.frame;
				}
			}
		}
		
		if (HasAnimation && !PreparedForSkinning)
		{
			PreparedForSkinning = true;
			
			// For skinning: cache weight values for speed
			
			for (i=0; i<AllJoints.size(); ++i)
			{
				joint = AllJoints.get(i);
				
				if (joint.Weights != null)
				{
					for (j=0; j<joint.Weights.length; ++j)
					{
						SkinnedMeshWeight w = joint.Weights[j];
						
						int buffer_id = w.buffer_id;
						int vertex_id = w.vertex_id;
						
						//w.Moved = 
						mbuffer = LocalBuffers[buffer_id];
						S3DVertexUnified vtx = mbuffer.Vertices[vertex_id];
						w.StaticPos = vtx.Pos.clone();
						w.StaticNormal = vtx.Normal.clone();	
					}
				}
			}
		}
		
	}
	
	private void CalculateGlobalMatrices(SkinnedMeshJoint joint,SkinnedMeshJoint parentJoint)
	{
		if (joint == null && parentJoint != null)
			return;
			
		if (joint == null)
		{
			// go trough root joints
			
			for (int i=0; i<RootJoints.size(); ++i)
				CalculateGlobalMatrices(RootJoints.get(i), null);		
			return;
		}

		if (parentJoint == null)
			joint.GlobalMatrix = joint.LocalMatrix.clone();
		else
			joint.GlobalMatrix = parentJoint.GlobalMatrix.multiply(joint.LocalMatrix);

		joint.LocalAnimatedMatrix = joint.LocalMatrix.clone();
		joint.GlobalAnimatedMatrix = joint.GlobalMatrix.clone();

		if (joint.GlobalInversedMatrix.isIdentity()) // might be pre calculated
		{
			joint.GlobalInversedMatrix = joint.GlobalMatrix.clone();
			joint.GlobalInversedMatrix.makeInverse(); // slow
		}

		for (int j=0; j<joint.Children.size(); ++j)
			CalculateGlobalMatrices(joint.Children.get(j), joint);
	}
	
	//! returns if this mesh isn't animated but actually static
	public Boolean isStatic()
	{
		return !HasAnimation;
	}
	
		
	//! Animates this mesh's joints based on frame input
	//! blend: {0-old position, 1-New position}
	//! returns if animation has changed
	public boolean animateMesh(float frame, float blend)
	{
		if ( !HasAnimation ||
				 (Core.equals(LastAnimatedFrame, frame) && (blend == 1.0)) )
			{
				return false;
			}
			
		LastAnimatedFrame = frame;
		
		if (blend < 0.0f)
			return false; // No need to animate
		
		if (Core.equals(blend, 1.0f))
		{
			// no animation blending
			
			for (int i=0; i<AllJoints.size(); ++i)
			{
				SkinnedMeshJoint joint = AllJoints.get(i);
				
				// animation blending would be done here. This is currently not implemented
				
				Vect3dF position = joint.Animatedposition.clone();
				Vect3dF scale = joint.Animatedscale.clone();
				Quaternion rotation = joint.Animatedrotation.clone();
				
				getFrameData(frame, joint, 
								position, joint.positionHint,
								scale, joint.scaleHint,
								rotation, joint.rotationHint);	
	
				joint.Animatedposition = position.clone();
				joint.Animatedscale = scale.clone();
				joint.Animatedrotation = rotation.clone();
			}
		}
		else
		{
			// with animation blending
			
			for (int i=0; i<AllJoints.size(); ++i)
			{
				SkinnedMeshJoint joint = AllJoints.get(i);
				
				// animation blending would be done here. This is currently not implemented
				
				Vect3dF oldposition = joint.Animatedposition.clone();
				Vect3dF oldscale = joint.Animatedscale.clone();
				Quaternion oldrotation = joint.Animatedrotation.clone();
				
				Vect3dF position = oldposition.clone();
				Vect3dF scale = oldscale.clone();
				Quaternion rotation = oldrotation.clone(); // Quaternion
				
				getFrameData(frame, joint, 
								position, joint.positionHint,
								scale, joint.scaleHint,
								rotation, joint.rotationHint);	
	
				joint.Animatedposition = oldposition.getInterpolated(position, blend);
				joint.Animatedscale = oldscale.getInterpolated(scale, blend);
				joint.Animatedrotation.slerp(oldrotation, rotation, blend);
			}
		}
		
		buildAll_LocalAnimatedMatrices();		
		this.skinDoesNotMatchJointPositions = true;	
		
		return true;
	}
	
	
	private void getFrameData(float frame,SkinnedMeshJoint joint,Vect3dF position,int positionHint,Vect3dF scale,int scaleHint,Quaternion rotation,int rotationHint)
	{
		int foundPositionIndex = -1;
		int foundScaleIndex = -1;
		int foundRotationIndex = -1;

		ArrayList<SkinnedMeshPositionKey> PositionKeys = joint.PositionKeys;
		ArrayList<SkinnedMeshScaleKey> ScaleKeys = joint.ScaleKeys;
		ArrayList<SkinnedMeshRotationKey> RotationKeys = joint.RotationKeys;
		
		SkinnedMeshPositionKey poskey;
		SkinnedMeshScaleKey scalekey;
		SkinnedMeshRotationKey rotkey;
		
		int i;
		float fd1;
		float fd2;

		if (PositionKeys.size() > 0)
		{
			foundPositionIndex = -1;

			// test the Hints...
			if (positionHint>=0 && positionHint < PositionKeys.size())
			{
				//check this hint
				if (positionHint>0 && 
				    PositionKeys.get(positionHint).frame >= frame && 
				    PositionKeys.get(positionHint-1).frame < frame )
				{
					foundPositionIndex=positionHint;
				}
				else 
				if (positionHint+1 < (int)PositionKeys.size())
				{
					//check the next index
					if ( PositionKeys.get(positionHint+1).frame>=frame &&
					     PositionKeys.get(positionHint+0).frame<frame)
					{
						positionHint++;
						foundPositionIndex=positionHint;
					}
				}
			}

			//The hint test failed, do a full scan...
			if (foundPositionIndex==-1)
			{
				for (i=0; i<PositionKeys.size(); ++i)
				{
					poskey = PositionKeys.get(i);
					if (poskey.frame >= frame) //Keys should to be sorted by frame
					{
						foundPositionIndex = i;
						positionHint = i;
						break;
					}
				}
			}

			//Do interpolation...
			if (foundPositionIndex!=-1)
			{
				if (InterpolationMode == EIM_CONSTANT || foundPositionIndex == 0)
				{
					poskey = PositionKeys.get(foundPositionIndex);
					position = poskey.position.clone();
				}
				else if (InterpolationMode==EIM_LINEAR)
				{
					poskey = PositionKeys.get(foundPositionIndex);
					SkinnedMeshPositionKey poskeyb = PositionKeys.get(foundPositionIndex-1);

					fd1 = frame - poskey.frame;
					fd2 = poskeyb.frame - frame;
					
					//position = ((poskeyb.position-poskey.position)/(fd1+fd2))*fd1 + poskey.position;
					
					position.setTo( 
						poskeyb.position.
							substract(poskey.position).
							multiplyThisWithScalReturnMe(1.0f / (fd1+fd2)).
							multiplyThisWithScalReturnMe(fd1).
							addToThisReturnMe(poskey.position));
				}
				
				//if (Config.isDebugCompilation)
				//{
				//	Debug.pr((int)
				//		"joint: " + joint.Name + 
				//		" position: " + position + 
				//		", key:%d" + foundPositionIndex +
				//		", frame:" + frame + 
				//		", keyposition: " + PositionKeys[foundPositionIndex-1].position);
				//}
			}
		}

		//------------------------------------------------------------

		if (ScaleKeys.size() > 0)
		{
			foundScaleIndex = -1;

			//Test the Hints...
			if (scaleHint>=0 && scaleHint < ScaleKeys.size())
			{
				//check this hint
				if (scaleHint>0 && ScaleKeys.get(scaleHint).frame>=frame && ScaleKeys.get(scaleHint-1).frame<frame )
					foundScaleIndex=scaleHint;
				else if (scaleHint+1 < ScaleKeys.size())
				{
					//check the next index
					if ( ScaleKeys.get(scaleHint+1).frame>=frame &&
							ScaleKeys.get(scaleHint+0).frame<frame)
					{
						scaleHint++;
						foundScaleIndex=scaleHint;
					}
				}
			}


			//The hint test failed, do a full scan...
			if (foundScaleIndex == -1)
			{
				for (i=0; i<ScaleKeys.size(); ++i)
				{
					scalekey = ScaleKeys.get(i);
					if (scalekey.frame >= frame) //Keys should to be sorted by frame
					{
						foundScaleIndex=i;
						scaleHint=i;
						break;
					}
				}
			}

			//Do interpolation...
			if (foundScaleIndex!=-1)
			{
				if (InterpolationMode == EIM_CONSTANT || foundScaleIndex==0)
				{
					scalekey = ScaleKeys.get(foundScaleIndex);
					scale = scalekey.scale.clone();
				}
				else 
				if (InterpolationMode == EIM_LINEAR)
				{
					scalekey = ScaleKeys.get(foundScaleIndex);
					SkinnedMeshScaleKey scalekeyb = ScaleKeys.get(foundScaleIndex-1);

					fd1 = frame - scalekey.frame;
					fd2 = scalekeyb.frame - frame;
					
					//scale = ((scalekeyb.scale-scalekey.scale)/(fd1+fd2))*fd1 + scalekey.scale;
					
					scale.setTo( 
						scalekeyb.scale.
							substract(scalekey.scale).
							multiplyThisWithScalReturnMe(1.0f / (fd1+fd2)).
							multiplyThisWithScalReturnMe(fd1).
							addToThisReturnMe(scalekey.scale));
				}
			}
		}

		//-------------------------------------------------------------

		if (RotationKeys.size() > 0)
		{
			foundRotationIndex = -1;

			//Test the Hints...
			if (rotationHint>=0 && rotationHint < RotationKeys.size())
			{
				//check this hint
				if (rotationHint>0 && RotationKeys.get(rotationHint).frame>=frame && RotationKeys.get(rotationHint-1).frame<frame )
					foundRotationIndex=rotationHint;
				else if (rotationHint+1 < RotationKeys.size())
				{
					//check the next index
					if ( RotationKeys.get(rotationHint+1).frame>=frame &&
							RotationKeys.get(rotationHint+0).frame<frame)
					{
						rotationHint++;
						foundRotationIndex=rotationHint;
					}
				}
			}


			//The hint test failed, do a full scan...
			if (foundRotationIndex==-1)
			{
				for (i=0; i<RotationKeys.size(); ++i)
				{
					rotkey = RotationKeys.get(i);
					if (rotkey.frame >= frame) //Keys should be sorted by frame
					{
						foundRotationIndex=i;
						rotationHint=i;
						break;
					}
				}
			}

			//Do interpolation...
			if (foundRotationIndex!=-1)
			{
				if (InterpolationMode == EIM_CONSTANT || foundRotationIndex == 0)
				{
					rotkey = RotationKeys.get(foundRotationIndex);
					rotation = rotkey.rotation.clone();
				}
				else if (InterpolationMode == EIM_LINEAR)
				{
					rotkey = RotationKeys.get(foundRotationIndex);
					SkinnedMeshRotationKey rotkeyb = RotationKeys.get(foundRotationIndex-1);

					fd1 = frame - rotkey.frame;
					fd2 = rotkeyb.frame - frame;

					rotation.slerp(rotkey.rotation, rotkeyb.rotation, fd1/(fd1+fd2));
				}
			}
		}
	}
	
	public void buildAll_LocalAnimatedMatrices()
	{
		for (int i=0; i<AllJoints.size(); ++i)
		{
			SkinnedMeshJoint joint = AllJoints.get(i);
			
			if (joint.PositionKeys.size() > 0 ||
			    joint.ScaleKeys.size() > 0 ||
				joint.RotationKeys.size() > 0 )
			{
				if (joint.Animatedrotation == null)
					joint.Animatedrotation = new Quaternion();
				if (joint.Animatedposition == null)
					joint.Animatedposition = new Vect3dF();
					
				/*Matrix4 translateMatrix = new Matrix4(true);
				translateMatrix.setTranslation(joint.Animatedposition);
				joint.LocalAnimatedMatrix = joint.LocalMatrix.multiply(joint.Animatedrotation.getMatrix());	
				joint.LocalAnimatedMatrix = joint.LocalAnimatedMatrix.multiply(translateMatrix);	*/
										
				joint.LocalAnimatedMatrix = joint.Animatedrotation.getMatrix();

				// --- joint->LocalAnimatedMatrix *= joint->Animatedrotation.getMatrix() ---
				Matrix4 mptr = joint.LocalAnimatedMatrix;
				Vect3dF Pos = joint.Animatedposition;
				
				final float x = Pos.X;
				final float y = Pos.Y;
				final float z = Pos.Z;
				
				mptr.m00 += x*mptr.m03;
				mptr.m01 += y*mptr.m03;
				mptr.m02 += z*mptr.m03;
				mptr.m04 += x*mptr.m07;
				mptr.m05 += y*mptr.m07;
				mptr.m06 += z*mptr.m07;
				mptr.m08 += x*mptr.m11;
				mptr.m09 += y*mptr.m11;
				mptr.m10 += z*mptr.m11;
				mptr.m12 += x*mptr.m15;
				mptr.m13 += y*mptr.m15;
				mptr.m14 += z*mptr.m15;
				
				mptr.bIsIdentity = false;
									
				// -----------------------------------

				joint.GlobalSkinningSpace = false;

				if (joint.ScaleKeys.size() > 0 && joint.Animatedscale != null &&
				    !joint.Animatedscale.equalsBydoubles(1,1,1))
				{
					
					//Matrix4 scalematrix = new Matrix4(true);
					//scalematrix.setScale(joint.Animatedscale);
					//joint.LocalAnimatedMatrix = joint.LocalAnimatedMatrix.multiply(scalematrix);
					

					// -------- joint->LocalAnimatedMatrix *= scaleMatrix -----------------
					Pos = joint.Animatedscale;
					float tmp = Pos.X;
					
					mptr.m00 *= tmp;
					mptr.m01 *= tmp;
					mptr.m02 *= tmp;
					mptr.m03 *= tmp;
					
					tmp = Pos.Y;
					
					mptr.m04 *= tmp;
					mptr.m05 *= tmp;
					mptr.m06 *= tmp;
					mptr.m07 *= tmp;
					
					tmp = Pos.Z;
					
					mptr.m08 *= tmp;
					mptr.m09 *= tmp;
					mptr.m10 *= tmp;
					mptr.m11 *= tmp;
					// -----------------------------------

				}
			}
			else
			{
				joint.LocalAnimatedMatrix = joint.LocalMatrix.clone(); // no copy necessary, reference is ok
			}
		}
	}
	
	public void updateBoundingBox()
	{
		BoundingBox.reset(0,0,0);
		
		if (LocalBuffers != null && LocalBuffers.length > 0)
		{
			MeshBuffer mbuffer = LocalBuffers[0];
			mbuffer.recalculateBoundingBox();
			BoundingBox.MinEdge = mbuffer.Box.MinEdge.clone();
			BoundingBox.MaxEdge = mbuffer.Box.MaxEdge.clone();
			
			for (int i=1; i<LocalBuffers.length; ++i)
			{				
				mbuffer = LocalBuffers[i];
				
				mbuffer.recalculateBoundingBox();
				
				if (mbuffer.Transformation == null)
					BoundingBox.addInternalBox(mbuffer.Box);
				else
				{
					Box3dF newbox = mbuffer.Box.clone();
					mbuffer.Transformation.transformBoxEx(newbox);
					BoundingBox.addInternalBox(newbox);
				}
			}
		}
	}
	
	
	public void buildAll_GlobalAnimatedMatrices(SkinnedMeshJoint joint,SkinnedMeshJoint parentJoint)
	{
		if (joint == null)
		{
			for (int i=0; i<RootJoints.size(); ++i)
			{
				SkinnedMeshJoint root = RootJoints.get(i);
				buildAll_GlobalAnimatedMatrices(root, null);
			}
			return;
		}
		else
		{
			// Find global matrix
			
			if (parentJoint == null || joint.GlobalSkinningSpace)
				joint.GlobalAnimatedMatrix = joint.LocalAnimatedMatrix.clone();
			else
				joint.GlobalAnimatedMatrix = parentJoint.GlobalAnimatedMatrix.multiply(joint.LocalAnimatedMatrix);

		}
		
		for (int j=0; j<joint.Children.size(); ++j)
			buildAll_GlobalAnimatedMatrices(joint.Children.get(j), joint);
	}
	
	
	public void skinMesh(boolean animateNormals)
	{
		if (!HasAnimation)
			return;
					
		this.skinDoesNotMatchJointPositions = false;
		buildAll_GlobalAnimatedMatrices(null, null);
			
		int i = 0;
		int j = 0;
		MeshBuffer mbuffer;
		
		// rigid animation
		
		for (i=0; i<AllJoints.size(); ++i)
		{	
			SkinnedMeshJoint joint = AllJoints.get(i);
			for (j=0; j<joint.AttachedMeshes.size(); ++j)
			{
				mbuffer = LocalBuffers[joint.AttachedMeshes.get(j)];
				mbuffer.Transformation = joint.GlobalAnimatedMatrix.clone();
			}
		}
		
		
		// clear skinning helper array
		
		for (i=0; i<LocalBuffers.length; ++i)
		{
			boolean[] buf = Vertices_Moved[i];
						
			for (j=0; j<buf.length; ++j)
				buf[j] = false;
		}
		
		// start skinning with root joints
		
		for (i=0; i<RootJoints.size(); ++i)
		{
			SkinnedMeshJoint root = RootJoints.get(i);
			skinJoint(root, null, animateNormals);
		}
	}
	
	
	
	private void skinJoint(SkinnedMeshJoint joint,SkinnedMeshJoint parentJoint, boolean animateNormals)
	{
		if (joint.Weights != null)
		{
			//Find this joints pull on vertices...
			Matrix4 jointVertexPull = joint.GlobalAnimatedMatrix.multiply(joint.GlobalInversedMatrix);
			
			final float m00 = (jointVertexPull.m00);
			final float m01 = (jointVertexPull.m01);
			final float m02 = (jointVertexPull.m02);
			final float m04 = (jointVertexPull.m04);
			final float m05 = (jointVertexPull.m05);
			final float m06 = (jointVertexPull.m06);
			final float m08 = (jointVertexPull.m08);
			final float m09 = (jointVertexPull.m09);
			final float m10 = (jointVertexPull.m10);
			final float m12 = (jointVertexPull.m12);
			final float m13 = (jointVertexPull.m13);
			final float m14 = (jointVertexPull.m14);
			
			S3DVertexUnified vtx;
			
			float thisNormalMoveX = 0.0f;
			float thisNormalMoveY = 0.0f;
			float thisNormalMoveZ = 0.0f;

			//Skin Vertices Positions and Normals...
			for (int i=0; i<joint.Weights.length; ++i)
			{
				SkinnedMeshWeight weight = joint.Weights[i];

				// Pull this vertex...
				// below is the same as this:
				//jointVertexPull.transformVect2(thisVertexMove, weight.StaticPos);
				
				float x = weight.StaticPos.X;
				float y = weight.StaticPos.Y;
				float z = weight.StaticPos.Z;
				
				float thisVertexMoveX = x*m00 + y*m04 + z*m08 + m12;
				float thisVertexMoveY = x*m01 + y*m05 + z*m09 + m13;
				float thisVertexMoveZ = x*m02 + y*m06 + z*m10 + m14;

				if (animateNormals)
				{
					// below is the same as this:
					// jointVertexPull.rotateVect2(thisNormalMove, weight.StaticNormal);
				
					x = weight.StaticNormal.X;
					y = weight.StaticNormal.Y;
					z = weight.StaticNormal.Z;
										
					thisNormalMoveX = x*m00 + y*m04 + z*m08;
					thisNormalMoveY = x*m01 + y*m05 + z*m09;
					thisNormalMoveZ = x*m02 + y*m06 + z*m10;					
				}
				
				vtx = LocalBuffers[weight.buffer_id].Vertices[weight.vertex_id];
				
				final float s = weight.strength;

				if ( !Vertices_Moved[weight.buffer_id][weight.vertex_id] )
				{
					Vertices_Moved[weight.buffer_id][weight.vertex_id] = true;

					// below is the same as this:
					//vtx.Pos = thisVertexMove.multiplyWithScal(weight.strength);
					
					vtx.Pos.X = thisVertexMoveX * s;
					vtx.Pos.Y = thisVertexMoveY * s;
					vtx.Pos.Z = thisVertexMoveZ * s;

					if (animateNormals)
					{
						// below is the same as this:
						// 	vtx.Normal = thisNormalMove.multiplyWithScal(weight.strength);
						vtx.Normal.X = thisNormalMoveX * s;
						vtx.Normal.Y = thisNormalMoveY * s;
						vtx.Normal.Z = thisNormalMoveZ * s;
					}
				}
				else
				{
					// below is the same as this:
					//vtx.Pos.addToThis(thisVertexMove.multiplyWithScal(weight.strength));
					
					vtx.Pos.X += thisVertexMoveX * s;
					vtx.Pos.Y += thisVertexMoveY * s;
					vtx.Pos.Z += thisVertexMoveZ * s;

					if (animateNormals)
					{
						// below is the same as this:
						//vtx.Normal.addToThis(thisNormalMove.multiplyWithScal(weight.strength));
						vtx.Normal.X += thisNormalMoveX * s;
						vtx.Normal.Y += thisNormalMoveY * s;
						vtx.Normal.Z += thisNormalMoveZ * s;
					}						
				}
			}
		}
		
		// skin childen
		for (int j=0; j<joint.Children.size(); ++j)
			skinJoint(joint.Children.get(j), joint, animateNormals);
	}

	
	public NamedAnimationRange getNamedAnimationRangeByName(String thename)
	{
		if (thename == null)
			return null;
			
		int count = NamedAnimationRanges.size();
		String lwrname = thename.toLowerCase();
		for (int j=0; j<count; ++j)
		{
			NamedAnimationRange n = NamedAnimationRanges.get(j);
			if (n.Name != null && n.Name.toLowerCase().equals(lwrname))
				return n;
		}
		
		return null;
	}
	
	
	public void addNamedAnimationRange(NamedAnimationRange n)
	{
		NamedAnimationRanges.add(n);
	}
	
}

