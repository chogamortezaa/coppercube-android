package com.ambiera.coppercubeplayer;

import java.util.ArrayList;
	
public class SceneNode 
{
	public String Name;
	public boolean Visible;
	public int Culling;
	public Vect3dF Pos;
	public Vect3dF Rot;
	public Vect3dF Scale;
	public int Type;
	public SceneNode Parent;
	public int Id;
	
	public ArrayList<SceneNode> Children;
	public ArrayList<Animator> Animators;
	
	public Matrix4 AbsoluteTransformation;
	public SceneManager TheSceneManager;		
	public TriangleSelector Selector;
	
	public SceneNode()
	{		
		Visible = true;
		
		Pos = new Vect3dF();
		Rot = new Vect3dF();
		
		Scale = new Vect3dF();
		Scale.X = 1;
		Scale.Y = 1;
		Scale.Z = 1;
		
		AbsoluteTransformation = new Matrix4();
		Children = new ArrayList<SceneNode>();
		Animators = new ArrayList<Animator>();
	}
	
	public Box3dF getBoundingBox()
	{
		return new Box3dF();
	}
	
	public Box3dF getTransformedBoundingBox()
	{
		Box3dF b = getBoundingBox().clone();
		AbsoluteTransformation.transformBoxEx(b);
		return b;
	}
	
	protected void cloneMembers(SceneNode b,SceneNode newparent, int oldNodeId, int newNodeId)
	{
		b.Name = new String(Name);
		b.Visible = Visible;
		b.Culling = Culling;
		b.Pos = Pos.clone();
		b.Rot = Rot.clone();
		b.Scale = Scale.clone();
		b.Type = Type;
		b.Parent = newparent;
		b.TheSceneManager = TheSceneManager;
		
		for (int i=0; i<Children.size(); ++i)
		{
			SceneNode c = Children.get(i);
			if (c != null)
			{
				int newId = -1;
				if (newparent != null && newparent.TheSceneManager != null)
					newId = newparent.TheSceneManager.getUnusedSceneNodeId();
			
				SceneNode nc = c.createClone(b, c.Id, newId);
				if (nc != null)
				{
					nc.Id = newId;
					b.addChild(nc);
				}
			}
		}
		
		//b.Animators = (ArrayList<Animator>) Animators.clone();
		
		for (int a = 0; a<Animators.size(); ++a)
		{
			Animator an = Animators.get(a);
			b.addAnimator(an.createClone(this, TheSceneManager, oldNodeId, newNodeId));
		}


		if (AbsoluteTransformation != null)
			b.AbsoluteTransformation = AbsoluteTransformation.clone();
	}
	
	public SceneManager getSceneManager()
	{
		return TheSceneManager;
	}
	
	public SceneNode createClone(SceneNode newparent, int oldNodeId, int newNodeId)
	{
		return null;
	}
	
	public void addAnimator(Animator a)
	{
		if (a != null)
			Animators.add(a);
	}
	
	public void removeAnimator(Animator a)
	{
		if (a == null)
			return;
			
		int i;
			
		for (i = 0; i<Animators.size(); ++i)
		{
			Animator oa = Animators.get(i);
			if (oa == a)
			{
				Animators.remove(i);
				return;
			}				
		}
	}
	
	public Animator findAnimator(Class<?> c)
	{
		for (int i = 0; i<Animators.size(); ++i)
		{
			if (Animators.get(i).getClass() == c)
				return Animators.get(i);
		}
		
		return null;
	}
	
	public Action findAction(Class<?> c)
	{
		for (int i = 0; i<Animators.size(); ++i)
		{
			Animator an = Animators.get(i);
			Action ac = an.findAction(c);
			if (ac != null && (ac.getClass() == c))
				return ac;
		}
		
		return null;
	}
	
	
	public void addChild(SceneNode n)
	{
		if (n != null)
		{
			n.Parent = this;
			Children.add(n);
		}
	}
	
	public void removeChild(SceneNode n)
	{
		for (int i = 0; i<Children.size(); ++i)
		{
			if (Children.get(i) == n)
			{
				n.Parent = null;
				Children.remove(i);
				return;
			}
		}
	}
	
	public void OnRegisterSceneNode(SceneManager mgr)
	{
		if (Visible)
		{
			for (int i = 0; i<Children.size(); ++i)
			{				
				SceneNode c = Children.get(i);
				c.OnRegisterSceneNode(mgr);
			}
		}
	}
	
	
	// returns true if something was changed
	public boolean OnAnimate(SceneManager mgr,int timeMs)
	{
		boolean modified = false;
		
		if (Visible)
		{
			int i;
			int animcount = Animators.size();
			for (i = 0; i<animcount; )
			{
				Animator a = Animators.get(i);
				modified = a.animateNode(this, timeMs) || modified;
				
				// if the animator deleted itself, don't move forward
				int oldanimcount = animcount;
				animcount = Animators.size();
				if (oldanimcount >= animcount)					
					++i;
			}
			
			updateAbsolutePosition();
			
			for (i = 0; i<Children.size(); ++i)
			{					
				SceneNode c = Children.get(i);
				modified = c.OnAnimate(mgr, timeMs) || modified;
			}
		}
		
		return modified;
	}
	
	
	public Matrix4 getRelativeTransformation()
	{
		Matrix4 mat = new Matrix4();
		
		mat.setRotationDegrees(Rot);
		mat.setTranslation(Pos);

		if (Scale.X != 1 || Scale.Y != 1 || Scale.Z != 1)
		{
			Matrix4 smat = new Matrix4();
			smat.setScale(Scale);
			mat = mat.multiply(smat);
		}
		
		return mat;
	}
	
	
	public void updateAbsolutePosition()
	{
		if (Parent != null)
		{
			AbsoluteTransformation =
				Parent.AbsoluteTransformation.multiply(getRelativeTransformation());
		}
		else
			AbsoluteTransformation = getRelativeTransformation();
	}
	
	
	public void render(Renderer renderer)
	{
		// implement in sub scene nodes
	}
	
	
	public Vect3dF getAbsolutePosition()
	{
		return AbsoluteTransformation.getTranslation();
	}
	
	public int getMaterialCount()
	{
		return 0;
	}
	
	public Material getMaterial(int i)
	{
		return null;
	}
	
	public boolean isActuallyVisible()
	{
		SceneNode node = this;

		while(node != null)
		{
			if (!node.Visible)
				return false;

			node = node.Parent;
		}

		return true;
	}
	
	public void onDeserializedWithChildren()
	{
		// to be implemented in a specific node if at all.
	}

	public void replaceAllReferencedNodes(SceneNode nodeChildOld, SceneNode nodeChildNew)
	{
		// to be implemented in a specific node if at all.
	}
	
	public String getTypeAsString()
	{
		return "unknown";
	}
}

