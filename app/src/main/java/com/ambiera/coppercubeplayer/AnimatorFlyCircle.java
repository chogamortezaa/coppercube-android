package com.ambiera.coppercubeplayer;
	
public class AnimatorFlyCircle extends Animator
{
	public Vect3dF Center;
	public Vect3dF Direction;
	public Vect3dF VecU;
	public Vect3dF VecV;
	
	private int StartTime;
	public float Speed;
	public float Radius;
	
	
	public AnimatorFlyCircle()
	{		
		StartTime = FlaceTimer.getTime();
	}		
	
	public Animator createClone(SceneNode node, SceneManager newManager, int oldNodeId, int newNodeId)
	{
		AnimatorFlyCircle a = new AnimatorFlyCircle();
		a.Center = Center.clone();
		a.Direction = Direction.clone();
		a.VecU = VecU.clone();
		a.VecV = VecV.clone();
		a.Speed = Speed;
		a.Radius = Radius;
		return a;
	}
	
	 public boolean animateNode(SceneNode n,int timeMs)
	{
		int diff = (timeMs-StartTime);

		if (diff != 0)
		{
			float t = diff * Speed;

			Vect3dF v = VecU.multiplyWithScal((float)Math.cos(t)).add( VecV.multiplyWithScal((float)Math.sin(t)));
			v.multiplyThisWithScal( Radius );
			n.Pos = Center.add( v );
			return true;
		}
		
		return false;
	}		
	
	
	public void init()
	{
		Direction.normalize();
		
		if (Direction.Y != 0)
		{
			VecV = new Vect3dF(50,0,0);
			VecV = VecV.crossProduct(Direction);
			VecV.normalize();
		}
		else
		{
			VecV = new Vect3dF(0,50,0);
			VecV = VecV.crossProduct(Direction);
			VecV.normalize();
		}
		
		VecU = VecV.crossProduct(Direction);
		VecU.normalize();
	}
}

