package com.ambiera.coppercubeplayer;
	
import java.util.ArrayList;

public class FlaceParticleSystemSceneNode extends SceneNode
{
	public Vect3dF Direction;
	public int MaxParticles;

	public int MinParticlesPerSecond;
	public int MaxParticlesPerSecond;

	public Vect3dF EmittArea;
	public int MaxAngleDegrees;

	public int MinLifeTime;
	public int MaxLifeTime;

	public int MinStartColor;
	public int MaxStartColor;

	public float MinStartSizeX;
	public float MinStartSizeY;
	public float MaxStartSizeX;
	public float MaxStartSizeY;

	// settings
	// for affecting

	public boolean FadeOutAffector;
	public int FadeOutTime;
	public int FadeTargetColor;

	public boolean GravityAffector;
	public int GravityAffectingTime;
	public Vect3dF Gravity;

	public boolean ScaleAffector;
	public float ScaleToX;
	public float ScaleToY;
	
	// runtime

	private MeshBuffer Buffer;
	public ArrayList<Particle> Particles;
	private int LastEmitTime;
	
	private int TimeSinceLastEmitting;
	
	public FlaceParticleSystemSceneNode()
	{
		LastEmitTime = 0;
		Buffer = new MeshBuffer();
		Buffer.Box = new Box3dF();
		Particles = new ArrayList<Particle>();
	}
	
	 public Box3dF getBoundingBox()
	{
		return Buffer.Box;
	}
	
	 public SceneNode createClone(SceneNode newparent, int oldNodeId, int newNodeId)
	{
		FlaceParticleSystemSceneNode c = new FlaceParticleSystemSceneNode();
		cloneMembers(c, newparent, oldNodeId, newNodeId);
		
		if (Buffer.Box != null)
			c.Buffer.Box = Buffer.Box.clone();
			
		c.Direction = this.Direction.clone();				
		c.MaxAngleDegrees = this.MaxAngleDegrees;
		c.EmittArea = this.EmittArea.clone();	
		c.MinLifeTime = this.MinLifeTime;
		c.MaxLifeTime = this.MaxLifeTime;
		c.MaxParticles = this.MaxParticles;
		c.MinParticlesPerSecond = this.MinParticlesPerSecond;
		c.MaxParticlesPerSecond = this.MaxParticlesPerSecond;
		c.MinStartColor = this.MinStartColor;
		c.MaxStartColor = this.MaxStartColor;
		c.MinStartSizeX = this.MinStartSizeX;
		c.MinStartSizeY = this.MinStartSizeY;
		c.MaxStartSizeX = this.MaxStartSizeX;
		c.MaxStartSizeY = this.MaxStartSizeY;
		c.FadeOutAffector = true;
		c.FadeOutTime = this.FadeOutTime;
		c.FadeTargetColor = this.FadeTargetColor;
		c.GravityAffector = this.GravityAffector;
		c.GravityAffectingTime = this.GravityAffectingTime;
		c.Gravity = this.Gravity;	
		c.ScaleAffector = this.ScaleAffector;
		c.ScaleToX = this.ScaleToX;
		c.ScaleToY = this.ScaleToY;
		c.Buffer.Mat = this.Buffer.Mat.clone();
		
		return c;
	}
	
	// returns true if something was changed
	 public boolean OnAnimate(SceneManager mgr,int timeMs)
	{			
		boolean framechanged = false;
		
		if (Visible)
			framechanged = doParticleSystem(timeMs);
			
		return super.OnAnimate(mgr, timeMs) || framechanged;
	}
	
	 public void OnRegisterSceneNode(SceneManager mgr)
	{		
		if (Visible)
		{				
			if (Particles.size() != 0)
				mgr.registerNodeForRendering(this, Buffer.Mat.isTransparent() ? SceneManager.REGISTER_MODE_TRANSPARENT : SceneManager.REGISTER_MODE_DEFAULT);
				
			super.OnRegisterSceneNode(mgr);
		}
	}
	
	
	public void render(Renderer renderer)
	{
		CameraSceneNode cam = TheSceneManager.getActiveCamera();
		if (cam == null)
			return;
							
		// reallocate arrays, if they are too small
		reallocateBuffers();
		
		Matrix4 m = renderer.getView();
		Vect3dF view = new Vect3dF( -m.m02, -m.m06 , -m.m10 );
		
		// create particle vertex data
		int idx = 0;
		S3DVertexUnified v = null;
		
		for (int i=0; i<Particles.size(); ++i) 
		{
			Particle particle = Particles.get(i);

			float f;
			
			int clr = ColorTool.getClr(ColorTool.getAlpha(particle.color), 
				(int)(ColorTool.getRed  (particle.color) / 4.0), 
				(int)(ColorTool.getGreen(particle.color) / 4.0), 
				(int)(ColorTool.getBlue (particle.color) / 4.0));		
			
			f = 0.5f * particle.sizeX;
			Vect3dF horizontal = new Vect3dF ( m.m00 * f, m.m04 * f, m.m08 * f );

			f = -0.5f * particle.sizeY;
			Vect3dF vertical = new Vect3dF(m.m01 * f, m.m05 * f, m.m09 * f );

			v = Buffer.Vertices[0+idx];
			v.Pos = particle.pos.add(horizontal).add(vertical);
			v.Color = clr;
			v.Normal = view; // clone?

			v = Buffer.Vertices[1+idx];
			v.Pos = particle.pos.add(horizontal).substract(vertical);
			v.Color = clr;
			v.Normal = view; // clone?

			v = Buffer.Vertices[2+idx];
			v.Pos = particle.pos.substract(horizontal).substract(vertical);
			v.Color = clr;
			v.Normal = view; // clone?

			v = Buffer.Vertices[3+idx];
			v.Pos = particle.pos.substract(horizontal).add(vertical);
			v.Color = clr;
			v.Normal = view; // clone?

			idx +=4;
		}

		// render all
		Matrix4 mat = new Matrix4(true);
		
		//if (!ParticlesAreGlobal)
		//	mat.setTranslation(AbsoluteTransformation.getTranslation());

		renderer.setWorld(mat);

		//int oldMatType = Buffer.Mat.Type;
		//if (FadeOutAffector && oldMatType == Material.EMT_TRANSPARENT_ALPHA_CHANNEL)
		//	Buffer.Mat.Type = Material.EMT_TRANSPARENT_ALPHA_CHANNEL_AND_VERTEX_ALPHA; // internal material to make it possible to fade out alpha blended materials

		Buffer.update(false, true);
		renderer.setMaterial(Buffer.Mat, true);
		renderer.drawLimitedMeshBuffer(Buffer, Particles.size()*2 * 3, true);

		//Buffer.Mat.Type = oldMatType;
	}
	
	
	 public int getMaterialCount()
	{
		return 1;
	}
	
	 public Material getMaterial(int i)
	{
		return Buffer.Mat;
	}
	
	private boolean doParticleSystem(int time)
	{
		if (LastEmitTime == 0)
		{
			LastEmitTime = time;
			return false;
		}

		int now = time;
		int timediff = time - LastEmitTime;
		LastEmitTime = time;

		if (!Visible)
			return false;
			
		boolean changed = false;
		
		// run emitter

		changed = emit(time, timediff);

		// run affectors
		
		changed = affect(time, timediff) || changed;
		
		// animate all particles

		Buffer.Box.resetByVector(AbsoluteTransformation.getTranslation());

		float scale = timediff;
		
		if (Particles.size() != 0)
			changed = true;

		for (int i=0; i<Particles.size();)
		{
			Particle p = Particles.get(i);
			
			if (now > p.endTime)
				Particles.remove(i);
			else
			{
				p.pos.addToThis(p.vector.multiplyWithScal(scale));
				Buffer.Box.addInternalPointByVector(p.pos);
				++i;
			}
		}	


		// correct bounding box

		double m = MaxStartSizeX * 0.5;

		Buffer.Box.MaxEdge.X += m;
		Buffer.Box.MaxEdge.Y += m;
		Buffer.Box.MaxEdge.Z += m;

		Buffer.Box.MinEdge.X -= m;
		Buffer.Box.MinEdge.Y -= m;
		Buffer.Box.MinEdge.Z -= m;

		//if (true) //ParticlesAreGlobal)
		{
			Matrix4 absinv = new Matrix4(false);
			AbsoluteTransformation.getInverse(absinv);
		
			absinv.transformBoxEx(Buffer.Box);
		}
		
		return changed;
	}
	
	private boolean emit(int time, int diff)
	{		
		float pps = (MaxParticlesPerSecond - MinParticlesPerSecond);
		float perSecond = pps != 0.0f ? (MinParticlesPerSecond + (float)(Math.random() * pps)) : MinParticlesPerSecond;
		float everyWhatMillisecond = 1000.0f / perSecond;

		int oldParticleAmount = Particles.size();

		TimeSinceLastEmitting += diff;

		if (TimeSinceLastEmitting <= everyWhatMillisecond)
			return false;
		
		int amountNewParticles = (int)(((float)TimeSinceLastEmitting / everyWhatMillisecond) + 0.5f);
		
		TimeSinceLastEmitting = 0;

		if (oldParticleAmount + amountNewParticles > MaxParticles)
		{
			int delta = (oldParticleAmount + amountNewParticles) - MaxParticles;
			amountNewParticles -= delta;
		}

		if (amountNewParticles <= 0)
			return false;

		//Particles.set_used(oldParticleAmount + amountNewParticles);
		//Particles.reallocate(oldParticleAmount + amountNewParticles);
		
		Vect3dF rotatedDirection = Direction.clone();
		AbsoluteTransformation.rotateVect(rotatedDirection);
		
		float transScale = AbsoluteTransformation.getScale().X;

		boolean bPointEmitter = EmittArea.equalsZero();
		
		for (int i=oldParticleAmount; i<oldParticleAmount+amountNewParticles; ++i)
		{
			Particle p = new Particle();
			p.pos = new Vect3dF(0,0,0);

			if (!bPointEmitter)
			{
				if (EmittArea.X != 0.0)
					p.pos.X = ((float)Math.random() * EmittArea.X) - EmittArea.X * 0.5f;
				if (EmittArea.Y != 0.0)
					p.pos.Y = ((float)Math.random() * EmittArea.Y) - EmittArea.Y * 0.5f;
				if (EmittArea.Z != 0.0)
					p.pos.Z = ((float)Math.random() * EmittArea.Z) - EmittArea.Z * 0.5f;
			}

			p.startTime = time;
			p.vector = rotatedDirection.clone();

			if (MaxAngleDegrees != 0.0f)
			{
				Vect3dF tgt = rotatedDirection.clone();
				tgt.rotateXYBy((float)(Math.random() * MaxAngleDegrees*2) - MaxAngleDegrees);
				tgt.rotateYZBy((float)(Math.random() * MaxAngleDegrees*2) - MaxAngleDegrees);
				tgt.rotateXZBy((float)(Math.random() * MaxAngleDegrees*2) - MaxAngleDegrees);
				p.vector = tgt;
			}

			if (MaxLifeTime - MinLifeTime == 0)
				p.endTime = time + MinLifeTime;
			else
				p.endTime = (int)(time + MinLifeTime + (Math.random() * (MaxLifeTime - MinLifeTime)));

			p.color = ColorTool.getInterpolatedWithAlpha(MinStartColor, MaxStartColor, (float)(Math.random() * 100.0f) / 100.0f);

			p.startColor = p.color;
			p.startVector = p.vector.clone();

			if (MinStartSizeX == MaxStartSizeX && MinStartSizeY == MaxStartSizeY)
			{
				p.startSizeX = MinStartSizeX;
				p.startSizeY = MinStartSizeY;
			}
			else
			{
				float f = (float)(Math.random() * 100.0f) / 100.0f;
				float inv = 1.0f - f;
				p.startSizeX = MinStartSizeX*f + MaxStartSizeX*inv;
				p.startSizeY = MinStartSizeY*f + MaxStartSizeY*inv;
			}
			
			p.startSizeX *= transScale;
			p.startSizeY *= transScale;

			p.sizeX = p.startSizeX;
			p.sizeY = p.startSizeY;

			//AbsoluteTransformation.rotateVect(p.startVector);

			//if (ParticlesAreGlobal)
				AbsoluteTransformation.transformVect(p.pos);

			//Particles[i] = p;
			Particles.add(0, p); // = push_front 
		}
					
		return true;
	}
	
	private boolean affect(int now,int diff)
	{
		if (!FadeOutAffector && !GravityAffector && !ScaleAffector)
			return false;
					
		int i = 0;
		Particle p = null;

		if (FadeOutAffector)
		{
			for (i=0; i<Particles.size(); ++i)
			{
				p = Particles.get(i);

				if (p.endTime - now < FadeOutTime)
				{
					float d = (p.endTime - now) / (float)FadeOutTime;
					p.color = ColorTool.getInterpolatedWithAlpha(p.startColor, FadeTargetColor, d);
				}
			}	
		}

		if (GravityAffector)
		{
			Vect3dF g = Gravity.multiplyWithVect(AbsoluteTransformation.getScale());
		
			for (i=0; i<Particles.size(); ++i)
			{
				p = Particles.get(i);

				float u = (now - p.startTime) / (float)GravityAffectingTime;
				u = Core.clamp(u, 0.0f, 1.0f);
				u = 1.0f - u;

				p.vector = p.startVector.getInterpolated(g, u);
			}	
		}

		if (ScaleAffector)
		{
			float transScale = AbsoluteTransformation.getScale().X;
		
			for (i=0; i<Particles.size(); ++i)
			{
				p = Particles.get(i);

				float maxdiff = p.endTime - p.startTime;
				float curdiff = now - p.startTime;
				float newscale = curdiff/maxdiff;
				
				p.sizeX = p.startSizeX + ScaleToX * newscale * transScale;
				p.sizeY = p.startSizeY + ScaleToY * newscale * transScale;
			}	
		}
		
		return true;
	}
	
	private void reallocateBuffers()
	{
		int neededVertexCount = Particles.size() * 4;
		int neededIndexCount = Particles.size() * 6;
		
		if (neededVertexCount > Buffer.getVertexCount())
		{
			Buffer.Vertices = new S3DVertexUnified[neededVertexCount];
			for (int i=0; i<neededVertexCount; i+=4)
			{
				S3DVertexUnified v = null;
				
				v = S3DVertexUnified.createInitialized();
				v.TCoords.set(0.0f, 0.0f);
				Buffer.Vertices[i+0] = v;
				
				v = S3DVertexUnified.createInitialized();
				v.TCoords.set(0.0f, 1.0f);
				Buffer.Vertices[i+1] = v;
				
				v = S3DVertexUnified.createInitialized();
				v.TCoords.set(1.0f, 1.0f);
				Buffer.Vertices[i+2] = v;
				
				v = S3DVertexUnified.createInitialized();
				v.TCoords.set(1.0f, 0.0f);
				Buffer.Vertices[i+3] = v;
			}
		}
		
		if (Buffer.Indices == null ||
			neededIndexCount > Buffer.Indices.length)
		{
			Buffer.Indices = new int[neededIndexCount];
			
			int oldvertices = 0;
			
			for (int i=0; i<neededIndexCount; i+=6)
			{
				Buffer.Indices[i] = (0+oldvertices);
				Buffer.Indices[i+1] = (2+oldvertices);
				Buffer.Indices[i+2] = (1+oldvertices);
				Buffer.Indices[i+3] = (0+oldvertices);
				Buffer.Indices[i+4] = (3+oldvertices);
				Buffer.Indices[i+5] = (2+oldvertices);
				
				oldvertices += 4;
			}		
		}
	}
	
	public String getTypeAsString()
	{
		return "particlesystem";
	}
	
} // end class