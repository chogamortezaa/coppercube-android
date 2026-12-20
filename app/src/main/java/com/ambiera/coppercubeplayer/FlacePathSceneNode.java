package com.ambiera.coppercubeplayer;

import java.util.ArrayList;

public class FlacePathSceneNode extends SceneNode 
{
	public Box3dF Box;
	public float Tightness;
	public boolean IsClosedCircle;
	public ArrayList<Vect3dF> Nodes; // Vect3dF
	
	public FlacePathSceneNode()
	{
		Nodes = new ArrayList<Vect3dF>();
	}
	
	
	 public void OnRegisterSceneNode(SceneManager mgr)
	{						
		//mgr.registerNodeForRendering(this, SceneManager.REGISTER_MODE_LIGHTS);
		//super.OnRegisterSceneNode(mgr);
	}
	
	
	 public Box3dF getBoundingBox()
	{
		return Box;
	}
	
			
	 public void render(Renderer renderer)
	{
		
	}
	 
	public int getPathNodeCount()
	{
		return Nodes.size();
	}
	
	public Vect3dF getPathNodePosition(int idx)
	{
		if (idx < 0 || idx >= Nodes.size())
			return new Vect3dF(0,0,0);

		if (AbsoluteTransformation == null)
			updateAbsolutePosition();
				
		Vect3dF pos = Nodes.get(idx);
		pos = pos.clone();
		AbsoluteTransformation.transformVect(pos);

		return pos;
	}
	
	private int clampPathIndex(int idx,int size)
	{
		if (IsClosedCircle)
			return ( idx<0 ? (size+idx) : ( (idx>=size) ? (idx-size) : idx ) );

		return ( (idx<0) ? 0 : ( (idx>=size) ? (size-1) : idx ) );
	} 
	
	// pos on path is a value between 0 and 1
	public Vect3dF getPointOnPath(float posOnPath)
	{
		return getPointOnPath(posOnPath, false);
	}
	
	// pos on path is a value between 0 and 1
	public Vect3dF getPointOnPath(float posOnPath, boolean relative)
	{
	    int pSize = Nodes.size();
		
		if (IsClosedCircle)
			posOnPath *= pSize;
		else
		{
			posOnPath = Core.clamp(posOnPath, 0.0f, 1.0f);
			posOnPath *= pSize - 1;
		}

		Vect3dF finalPos = new Vect3dF();

		if (pSize==0)
			return finalPos;

		if (pSize==1)
			return finalPos;

		float dt = posOnPath;
		float u = Core.fract ( dt );
		int idx = (((int)(Math.floor( dt ))) % pSize);
		
		Vect3dF p0 = Nodes.get( clampPathIndex( idx - 1, pSize ) );
		Vect3dF p1 = Nodes.get( clampPathIndex( idx + 0, pSize ) ); // starting point
		Vect3dF p2 = Nodes.get( clampPathIndex( idx + 1, pSize ) ); // end point
		Vect3dF p3 = Nodes.get( clampPathIndex( idx + 2, pSize ) );

		// hermite polynomials
		float h1 = 2.0f * u * u * u - 3.0f * u * u + 1.0f;
		float h2 = -2.0f * u * u * u + 3.0f * u * u;
		float h3 = u * u * u - 2.0f * u * u + u;
		float h4 = u * u * u - u * u;

		// tangents
		Vect3dF t1 = p2.substract(p0);
		t1.multiplyThisWithScal(Tightness);
		Vect3dF t2 = p3.substract(p1);
		t2.multiplyThisWithScal(Tightness);

		// interpolated point
		finalPos = p1.multiplyWithScal(h1);
		finalPos.addToThis(p2.multiplyWithScal(h2));
		finalPos.addToThis(t1.multiplyWithScal(h3));
		finalPos.addToThis(t2.multiplyWithScal(h4));

		if (!relative)
		{
			if (AbsoluteTransformation != null)
				updateAbsolutePosition();
				
			AbsoluteTransformation.transformVect(finalPos);
		}

		return finalPos;
	}
	
	
	// returns true if something was changed
	 public boolean OnAnimate(SceneManager mgr,int timeMs)
	{
		super.OnAnimate(mgr, timeMs);			
	
		return false;
	}	
	
	
	 public SceneNode createClone(SceneNode newparent, int oldNodeId, int newNodeId)
	{
		FlacePathSceneNode c = new FlacePathSceneNode();
		cloneMembers(c, newparent, oldNodeId, newNodeId);
			
		if (Box != null)
			c.Box = Box.clone();
			
		c.Tightness = Tightness;
		c.IsClosedCircle = IsClosedCircle;	
		c.Nodes = (ArrayList<Vect3dF>) Nodes.clone();
		
		return c;
	}
	
	public String getTypeAsString()
	{
		return "path";
	}
	
}

