package com.ambiera.coppercubeplayer;
	import java.util.ArrayList;

	
public class FlaceAnimatedMeshSceneNode extends SceneNode 
{
	public AnimatedMesh Mesh;
	public Box3dF Box;
	public ArrayList<Material> Materials;
	
	public int StartFrame;
	public int EndFrame;
	public float FramesPerSecond;
	public boolean Looping;
	public int BeginFrameTime;
	public float CurrentFrameNr;
	
	public int BlendTimeMs = 0;
	public boolean AnimationBlendingEnabled = true;
	private boolean CurrentlyBlendingAnimation;
	private ArrayList<SStoredJointData> JointStatesBeforeBlendingBegin;
	private int BeginBlendTime;
	
	private int LastLODSkinnedAnimationTime;
	
	private boolean WasAnimatedBefore = false;
	
	public ArrayList<SAnimatedDummySceneNodeChild> AnimatedDummySceneNodes; // list of items of type SAnimatedDummySceneNodeChild to be attached to an animated joint.
	
	public FlaceAnimatedMeshSceneNode()
	{
		LastLODSkinnedAnimationTime = 0;
		Materials = new ArrayList<Material>();
		FramesPerSecond = 25.0f/100.0f;
		BeginFrameTime = FlaceTimer.getTime();
		
		BlendTimeMs = 250;
		AnimationBlendingEnabled = true;
		CurrentlyBlendingAnimation = false;
		JointStatesBeforeBlendingBegin = new ArrayList<SStoredJointData>();
		BeginBlendTime = 0;
		
		AnimatedDummySceneNodes = new ArrayList<SAnimatedDummySceneNodeChild>();
	}
	
	
	 public Box3dF getBoundingBox()
	{
		return Box;
	}
	
	
	 public void OnRegisterSceneNode(SceneManager mgr)
	{
		if (Visible)
		{
			//mgr.registerNodeForRendering(this, SceneManager.REGISTER_MODE_DEFAULT);
			//super.OnRegisterSceneNode(mgr);
			
			boolean hasTransparentMaterials = false;
			boolean hasSolidMaterials = false;
			
			if (Materials != null)
			{
				for (int i=0; i<Materials.size(); ++i)
				{
					Material mat = Materials.get(i);
					if (mat.isTransparent())
						hasTransparentMaterials = true;
					else
						hasSolidMaterials = true;					
				}
			}
			
			if (hasTransparentMaterials)
				mgr.registerNodeForRendering(this, SceneManager.REGISTER_MODE_TRANSPARENT);

			if (hasSolidMaterials)
				mgr.registerNodeForRendering(this, SceneManager.REGISTER_MODE_DEFAULT);
				
			super.OnRegisterSceneNode(mgr);
		}
	}
	
	
	
	 public int getMaterialCount()
	{
		if (Materials != null)
			return Materials.size();
			
		return 0;
	}
	
	
	 public Material getMaterial(int i)
	{
		if (Materials != null)
		{
			if (i>=0 && i<Materials.size())
			{
				return Materials.get(i);
			}
			else
			{
				if (Mesh != null && Mesh.AnimatedMeshesToLink != null &&
				    (i >= 0) && (Materials.size() == i) && (i < 256) )
				{
					// the mesh has not yet been loaded, add (a)this new material and return it.
					// we assume this material is in there
					Material newMat = new Material();
					Materials.add(newMat);
					return newMat;
				}					
			}
		}
		return null;
	}
	
	
	 public SceneNode createClone(SceneNode newparent, int oldNodeId, int newNodeId)
	{
		FlaceAnimatedMeshSceneNode c = new FlaceAnimatedMeshSceneNode();
		cloneMembers(c, newparent, oldNodeId, newNodeId);
			
		c.Mesh = Mesh; // not cloned, using same reference
		
		for (int i = 0; i<Materials.size(); ++i)
			c.Materials.add(Materials.get(i).clone());
			
		if (Box != null)
			c.Box = Box.clone();	
		
		c.Selector = this.Selector;
		c.LastLODSkinnedAnimationTime = this.LastLODSkinnedAnimationTime;
		c.FramesPerSecond = this.FramesPerSecond;
		c.BeginFrameTime = this.BeginFrameTime;
		c.StartFrame = this.StartFrame;
		c.EndFrame = this.EndFrame;
		c.Looping = this.Looping;
		c.CurrentFrameNr = this.CurrentFrameNr;
		
		c.BlendTimeMs = BlendTimeMs;
		c.AnimationBlendingEnabled = AnimationBlendingEnabled;
		c.CurrentlyBlendingAnimation = false;
		c.JointStatesBeforeBlendingBegin = new ArrayList<SStoredJointData>();
		c.BeginBlendTime = 0;
		
		for (int i=0; i<AnimatedDummySceneNodes.size(); ++i)
		{
			SAnimatedDummySceneNodeChild h = new SAnimatedDummySceneNodeChild();
			h.Node = AnimatedDummySceneNodes.get(i).Node; // will be replaced with the correct cloned item later in replaceAllReferencedNodes
			h.JointIdx = AnimatedDummySceneNodes.get(i).JointIdx;
			h.NodeIDToLink = AnimatedDummySceneNodes.get(i).NodeIDToLink;
			
			c.AnimatedDummySceneNodes.add(h);
		}
		
		return c;
	}
	
	
	public void setAnimationSpeed(float speed)
	{
		FramesPerSecond = speed;
	}
	
	public void setLoopMode(boolean loop)
	{
		Looping = loop;
	}
	
	public boolean setFrameLoop(int begin,int end)
	{
		if (Mesh == null)
			return false;

		int maxFrameCount = Mesh.getFrameCount() - 1;
		int oldStart = StartFrame;
		int oldEnd = EndFrame;

		if ( end < begin )
		{
			StartFrame = Core.clamp(end, 0, maxFrameCount);
			EndFrame = Core.clamp(begin, StartFrame, maxFrameCount);
		}
		else
		{
			StartFrame = Core.clamp(begin, 0, maxFrameCount);
			EndFrame = Core.clamp(end, StartFrame, maxFrameCount);
		}
		
		if (oldStart != StartFrame || oldEnd != EndFrame)
			setCurrentFrame ( StartFrame );

		return true;
	}
	
	
	public void setCurrentFrame(float frame)
	{
		float oldFrameNumber = CurrentFrameNr;
	
		CurrentFrameNr = Core.clamp( frame, StartFrame, EndFrame );
		BeginFrameTime = FlaceTimer.getTime() - (int)Math.floor((CurrentFrameNr - StartFrame) / FramesPerSecond);
		
		if (AnimationBlendingEnabled && BlendTimeMs != 0)
			startAnimationBlending(oldFrameNumber);
	}
	
	
	public void setMesh(AnimatedMesh m)
	{
		if (m == null)
			return;
			
		Mesh = m;		
		
		Box = Mesh.getBoundingBox();
		
		// copy materials here. HERE: ignored, animated meshes don't store materials here
		setFrameLoop(0, Mesh.getFrameCount());
	}
	
	public float buildFrameNr(int timeMs)
	{			
		float deltaFrame;
		
		if (StartFrame == EndFrame)
			return StartFrame; //Support for non animated meshes
			
		if (FramesPerSecond == 0.0)
			return StartFrame;
		
		float valueToReturn = 0;

		if (Looping)
		{
			// play animation looped
			
			boolean restartedLoop = false;

			int lenInMs = (int)Math.abs(((int) (EndFrame - StartFrame) / FramesPerSecond));
			if (FramesPerSecond > 0.0) //forwards...
			{
				valueToReturn = StartFrame + ( (timeMs - BeginFrameTime) % lenInMs) * FramesPerSecond;
				
				restartedLoop = valueToReturn < this.CurrentFrameNr;
			}
			else //backwards...
			{
				valueToReturn = EndFrame - ( (timeMs - BeginFrameTime) % lenInMs)* -FramesPerSecond;
				
				restartedLoop = valueToReturn > this.CurrentFrameNr;
			}
			
			if (restartedLoop && AnimationBlendingEnabled) // blend animations on loop end
				startAnimationBlending(CurrentFrameNr);
		}
		else
		{
			// play animation non looped

			if (FramesPerSecond > 0.0f) //forwards...
			{
				deltaFrame = ( timeMs - BeginFrameTime ) * FramesPerSecond;

				valueToReturn = StartFrame + deltaFrame;

				if (valueToReturn > EndFrame)
				{
					valueToReturn = EndFrame;
					//if (LoopCallBack)
					//	LoopCallBack->OnAnimationEnd(this);
				}
			}
			else //backwards... (untested)
			{
				deltaFrame = ( timeMs - BeginFrameTime ) * -FramesPerSecond;

				valueToReturn = EndFrame - deltaFrame;

				if (valueToReturn < StartFrame)
				{
					valueToReturn = StartFrame;
					//if (LoopCallBack)
					//	LoopCallBack->OnAnimationEnd(this);
				}

			}
		}
		
		return valueToReturn;
	}
	
	
	//! Returns the currently displayed frame number.
	public float getFrameNr()
	{
		return CurrentFrameNr;
	}
	
	private boolean hasDynamicLightedMaterials()
	{
		for (int i=0; i<Materials.size(); ++i)
			if (Materials.get(i).Lighting)
				return true;
		
		return false;
	}
	
	
	public void calculateMeshForCurrentFrame()
	{
		// As multiple scene nodes may be sharing the same skinned mesh, we have to
		// re-animated it every frame to ensure that this node gets the mesh that it needs.

		SkinnedMesh skinnedMesh = Mesh instanceof SkinnedMesh ? (SkinnedMesh)Mesh : null;
		if (skinnedMesh == null)
			return;

		boolean animationChanged = false;

		animationChanged = animateJointsWithCurrentBlendingSettings(getFrameNr());
		
		Box = skinnedMesh.getBoundingBox().clone();
			
		// Update the skinned mesh for the current joint transforms.
		if (animationChanged || skinnedMesh.skinDoesNotMatchJointPositions)
		{
			skinnedMesh.skinMesh(hasDynamicLightedMaterials());
			skinnedMesh.updateBoundingBox();
		}
	}
	
	
	// returns true if something was changed
	public boolean OnAnimate(SceneManager mgr,int timeMs)
	{
		boolean framechanged = false;
		int now = FlaceTimer.getCurrentTimeMs();
		
		if (!Config.Runtime_LowPrecisionSkinnedAnimation || 
			LastLODSkinnedAnimationTime == 0 ||
		    now - LastLODSkinnedAnimationTime > 100)
		{
			float newFrameNr = buildFrameNr ( timeMs );
			framechanged = CurrentFrameNr != newFrameNr;
			CurrentFrameNr = newFrameNr;
			LastLODSkinnedAnimationTime = now;
		}
		
		boolean changed = super.OnAnimate(mgr, timeMs) || framechanged;
				
		if (AnimatedDummySceneNodes.size() != 0)
			updatePositionsOfAttachedNodes();
			
		return changed;
	}	
	
	
	public void render(Renderer renderer)
	{
		// skip if the mesh isn't visible in the frustum
			
		if (TheSceneManager != null)
		{
			ViewFrustrum frustrum = TheSceneManager.getCurrentCameraFrustrum();
			if (frustrum != null)
			{
				if (!frustrum.isBoxInside(this.getTransformedBoundingBox()))
					return;
			}
		}
		
		// go drawing
					
		renderer.setWorld(AbsoluteTransformation);
		
		SkinnedMesh skinnedMesh = Mesh instanceof SkinnedMesh ? (SkinnedMesh)Mesh : null;
		if (skinnedMesh != null)
		{
			boolean isStatic = skinnedMesh.isStatic(); 
			if (!isStatic)
				calculateMeshForCurrentFrame();
										
			// draw all buffers of the skinned mesh
			
			int i;
			
			// draw skin
			if (skinnedMesh.LocalBuffers != null)
			{
				for (i=0; i<skinnedMesh.LocalBuffers.length; ++i)
				{
					MeshBuffer buf = skinnedMesh.LocalBuffers[i];			
					if (i<Materials.size())
						buf.Mat = Materials.get(i);
						
					if (TheSceneManager != null &&
					    buf.Mat.isTransparent() == (TheSceneManager.getCurrentRenderMode() == SceneManager.RENDER_MODE_TRANSPARENT))
					{
						if (buf.Transformation != null)
							renderer.setWorld(AbsoluteTransformation.multiply(buf.Transformation)); // rigid transformation of the whole buffer
							
						if (!WasAnimatedBefore || !(isStatic && WasAnimatedBefore))
							buf.update(true, false);
						
						renderer.setMaterial(buf.Mat, true);	
						renderer.drawMeshBuffer(buf, true);
						
						if (buf.Transformation != null)
							renderer.setWorld(AbsoluteTransformation); // set back old transformation
					}
				}	
			}
			
			WasAnimatedBefore = true;
		}
	}
	
	
	

	private void ensureJointCopyArrayHasCorrectSize(ArrayList<SkinnedMeshJoint> joints)
	{	
		int sz1 = joints.size();
		if (sz1 > JointStatesBeforeBlendingBegin.size())
		{
			while(this.JointStatesBeforeBlendingBegin.size() < sz1)
			{
				SStoredJointData o = new SStoredJointData();
				o.Animatedposition = new Vect3dF(0,0,0);
				o.Animatedscale = new Vect3dF(1,1,1);
				o.Animatedrotation = new Quaternion();
				this.JointStatesBeforeBlendingBegin.add(o);
			}
		}	
	}

	
	private void startAnimationBlending(float frameNumberBeforeAnimationChange)
	{
		if (!WasAnimatedBefore)
			return;
				
		SkinnedMesh skinnedMesh = Mesh instanceof SkinnedMesh ? (SkinnedMesh)Mesh : null;
		if (skinnedMesh == null)
			return;
			
		// be sure joints have animations stored before animation was switched

		animateJointsWithCurrentBlendingSettings(frameNumberBeforeAnimationChange);

		// change blending settings

		BeginBlendTime = FlaceTimer.getTime();
		CurrentlyBlendingAnimation = true;

		// copy current joints

		ensureJointCopyArrayHasCorrectSize(skinnedMesh.AllJoints);

		for (int i=0; i<skinnedMesh.AllJoints.size(); ++i)
		{
			SStoredJointData rState = JointStatesBeforeBlendingBegin.get(i);
			SkinnedMeshJoint j = skinnedMesh.AllJoints.get(i);
			
			rState.Animatedposition = j.Animatedposition.clone();
			rState.Animatedscale = j.Animatedscale.clone();
			rState.Animatedrotation = j.Animatedrotation.clone();
		}
	}


	public boolean animateJointsWithCurrentBlendingSettings(float framenumber)
	{
		SkinnedMesh skinnedMesh = Mesh instanceof SkinnedMesh ? (SkinnedMesh)Mesh : null;
		if (skinnedMesh == null)
			return false;

		float blendFactor = 1.0f;

		if (CurrentlyBlendingAnimation)
		{
			int now = FlaceTimer.getTime();
			if ((now - BeginBlendTime) > BlendTimeMs)
				CurrentlyBlendingAnimation = false;
			else
			{
				blendFactor = (now - BeginBlendTime) / (float)BlendTimeMs;

				// copy our saved joint positions so the skinned mesh can interpolate between them

				ensureJointCopyArrayHasCorrectSize(skinnedMesh.AllJoints);

				for (int i=0; i<skinnedMesh.AllJoints.size(); ++i)
				{
					SStoredJointData rState = JointStatesBeforeBlendingBegin.get(i);
					SkinnedMeshJoint j = skinnedMesh.AllJoints.get(i);
					
					j.Animatedposition = rState.Animatedposition.clone();
					j.Animatedscale = rState.Animatedscale.clone();
					j.Animatedrotation = rState.Animatedrotation.clone();
				}
			}
		}

		// animate with the current frame number

		return skinnedMesh.animateMesh(framenumber, blendFactor);
	}
	
	
	public void onDeserializedWithChildren()
	{
		if (TheSceneManager == null)
			return;
			
		for (int i=0; i<AnimatedDummySceneNodes.size();)
		{
			SceneNode node = null;
			int id = AnimatedDummySceneNodes.get(i).NodeIDToLink;

			if (id != -1)
				node = TheSceneManager.getSceneNodeFromIdImpl(this, id);

			if (node != null && node instanceof FlaceDummyTransformationSceneNode)
			{
				AnimatedDummySceneNodes.get(i).Node = (FlaceDummyTransformationSceneNode)node;
				++i;
			}
			else
				AnimatedDummySceneNodes.remove(i);
		}	
	}


	public void updatePositionsOfAttachedNodes ()
	{
		SkinnedMesh skinnedMesh = Mesh instanceof SkinnedMesh ? (SkinnedMesh)Mesh : null;;
		if (skinnedMesh == null || skinnedMesh.isStatic())
			return;
			
		animateJointsWithCurrentBlendingSettings(getFrameNr());
		skinnedMesh.buildAll_GlobalAnimatedMatrices(null, null);

		ArrayList<SkinnedMeshJoint> joints = skinnedMesh.AllJoints;

		for (int i=0; i<AnimatedDummySceneNodes.size(); ++i)
		{
			SAnimatedDummySceneNodeChild rEntry = AnimatedDummySceneNodes.get(i);
			
			if (rEntry.JointIdx >= 0 && rEntry.JointIdx < joints.size() && rEntry.Node != null)
			{
				SkinnedMeshJoint pJoint = joints.get(rEntry.JointIdx);
				if (pJoint != null)
				{
					rEntry.Node.RelativeTransformationMatrix = pJoint.GlobalAnimatedMatrix.clone();			
				}
			}
		}
	}

	public void replaceAllReferencedNodes(SceneNode nodeChildOld, SceneNode nodeChildNew)
	{
		for (int i=0; i<this.AnimatedDummySceneNodes.size(); ++i)
		{
			if (AnimatedDummySceneNodes.get(i).Node == nodeChildOld)
			{
				if (nodeChildNew != null && nodeChildNew instanceof FlaceDummyTransformationSceneNode)
					AnimatedDummySceneNodes.get(i).Node = (FlaceDummyTransformationSceneNode)nodeChildNew;
				else
					AnimatedDummySceneNodes.get(i).Node = null;
			}
		}
	}

	public String getTypeAsString()
	{
		return "animatedmesh";
	}
	
}

