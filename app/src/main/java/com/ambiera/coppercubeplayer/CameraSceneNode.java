package com.ambiera.coppercubeplayer;

public class CameraSceneNode extends SceneNode 
{
	public Vect3dF Target;
	public Vect3dF UpVector;
	
	public Matrix4 Projection;
	public Matrix4 ViewMatrix;

	public float Fovy;		// Field of view, in radians. 
	public float Aspect;	// Aspect ratio. 
	public float ZNear;	// value of the near view-plane. 
	public float ZFar;		// Z-value of the far view-plane.
	public Box3dF Box;
	public boolean TargetAndRotationAreBound;
	public boolean ViewMatrixIsSetByUser;
	
	public CameraSceneNode()
	{
		TargetAndRotationAreBound = true;
		ViewMatrixIsSetByUser = false;
		UpVector = new Vect3dF(0,1,0);
		Target = new Vect3dF(0,0,10);
		Projection = new Matrix4();
		ViewMatrix = new Matrix4();
		
		ZNear = 0.1f;
		ZFar = 3000;
		
		Fovy = Core.PI / 2.5f;	// Field of view, in radians. 
		//Fovy = Core.degToRad(60); //Core.PI / 2.5;	// Field of view, in radians. 

		//final video::IVideoDriver* final d = mgr?mgr->getVideoDriver():0;
		//if (d)
		//	Aspect = (f32)d->getCurrentRenderTargetSize().Width /
		//		(f32)d->getCurrentRenderTargetSize().Height;
		//else
			Aspect = 4.0f / 3.0f;	// Aspect ratio. 

		recalculateProjectionMatrix();
		recalculateViewArea();
	}
	
	
	public void recalculateProjectionMatrix()
	{
		//ViewArea.Matrices [ video::ETS_PROJECTION ].buildProjectionMatrixPerspectiveFovLH(Fovy, Aspect, ZNear, ZFar);
		//ViewArea.setTransformState ( video::ETS_PROJECTION );
		
		Projection.buildProjectionMatrixPerspectiveFovLH(Fovy, Aspect, ZNear, ZFar);
	}
	
	public void setAspectRatio(float a)
	{
		if (!Core.equals(Aspect,a))
		{
			Aspect = a;
			recalculateProjectionMatrix();
		}
	}
	
	public float getFov()
	{
		return Fovy;
	}
	
	public void setFov(float fov)
	{
		if (!Core.equals(Fovy,fov))
		{
			Fovy = fov;
			recalculateProjectionMatrix();
		}
	}
	
	
	public void setTarget(Vect3dF target)
	{
		Target = target.clone();
		
		if (this.TargetAndRotationAreBound)
		{
			updateAbsolutePosition(); // if we don't update the absolute position before, children attached to the camera won't move correctly
			Rot = target.substract(getAbsolutePosition()).getHorizontalAngle();
		}
	}
	
	
	public Vect3dF getTarget()
	{
		return Target;
	}
	
	
	public Vect3dF getUpVector()
	{
		return UpVector;
	}
	
	public float getNearValue()
	{
		return ZNear;
	}
	
	public float getFarValue()
	{
		return ZFar;
	}
		
	
	private void recalculateViewArea()
	{
		// no need to implement yet
	}
	
	
	 public boolean OnAnimate(SceneManager mgr,int timeMs)
	{
		// old, simple version:
		//boolean ret = super.OnAnimate(mgr, timeMs);
		//ViewMatrix.buildCameraLookAtMatrixLH(Pos, Target, UpVector);
		//recalculateViewArea();
		//return ret;
		
		// new, more valid version
		boolean ret = super.OnAnimate(mgr, timeMs);
		
		Vect3dF pos = getAbsolutePosition();
		Vect3dF targetToSet = Target.clone();
		if (pos.equals(targetToSet))
			targetToSet.X += 1;
		
		if (!ViewMatrixIsSetByUser)
		{
			ViewMatrix.buildCameraLookAtMatrixLH(pos, targetToSet, UpVector);
			recalculateViewArea();
		}
		return ret;
	}
	
	
	 public void OnRegisterSceneNode(SceneManager mgr)
	{			
		mgr.registerNodeForRendering(this, SceneManager.REGISTER_MODE_CAMERA);
		super.OnRegisterSceneNode(mgr);
	}
	
	
	 public void render(Renderer renderer)
	{
		// if auto aspect, set now
		if (this.Aspect == 0)
		{
			this.setAutoAspectIfNoFixedSet(renderer.getViewWidth(), renderer.getViewHeight());
			if (this.Aspect == 0) 
				this.setAspectRatio(3.0f / 4.0f);
		}

		renderer.setProjection(Projection);
		renderer.setView(ViewMatrix);
	}
	
	
	public void onMouseDown(int x, int y, int key, int pointerid) 
	{
		for (int i=0; i<Animators.size(); ++i)
		{
			Animator a = Animators.get(i);
			a.onMouseDown(x,y,key, pointerid);
		}
	}
	
	public void onMouseWheel(int delta) 
	{
		for (int i=0; i<Animators.size(); ++i)
		{
			Animator a = Animators.get(i);
			a.onMouseWheel(delta);
		}
	}
	
	public void onMouseUp(int x, int y, int key, int pointerid) 
	{
		for (int i=0; i<Animators.size(); ++i)
		{
			Animator a = Animators.get(i);
			a.onMouseUp(x,y,key, pointerid);
		}
	}
	
	public void onMouseMove(int x, int y, int pointerid)
	{
		for (int i=0; i<Animators.size(); ++i)
		{
			Animator a = Animators.get(i);
			a.onMouseMove(x,y, pointerid);
		}
	}
	
	public void onKeyDown(char key)
	{
		for (int i=0; i<Animators.size(); ++i)
		{
			Animator a = Animators.get(i);
			a.onKeyDown(key);
		}
	}
	
	public void onKeyUp(char key)
	{
		for (int i=0; i<Animators.size(); ++i)
		{
			Animator a = Animators.get(i);
			a.onKeyUp(key);
		}
	}
	
	 public SceneNode createClone(SceneNode newparent, int oldNodeId, int newNodeId)
	{
		CameraSceneNode c = new CameraSceneNode();
		cloneMembers(c, newparent, oldNodeId, newNodeId);
			
		if (Target != null)
			c.Target = Target.clone();
		
		if (UpVector != null)
			c.UpVector = UpVector.clone(); 
		
		if (Projection != null)
			c.Projection = Projection.clone();
		
		if (ViewMatrix != null)
			c.ViewMatrix = ViewMatrix.clone();

		c.Fovy = Fovy;
		c.Aspect = Aspect;
		c.ZNear = ZNear;
		c.ZFar = ZFar;
		
		if (Box != null)
			c.Box = Box.clone();
		
		return c;
	}
	
	public void setAutoAspectIfNoFixedSet(int viewPortWidth,int viewPortHeight)
	{	
		if (viewPortWidth == 0 || viewPortHeight == 0)
			return;
			
		float casp = this.Aspect;
		
		if (!Core.equals(casp, 0))
		{
			// preset aspect ratio in the editor
			return;
		}
		
		float newaspect = viewPortWidth / (float)viewPortHeight;			
		setAspectRatio(newaspect);
	}
	
	public String getTypeAsString()
	{
		return "camera";
	}
}

