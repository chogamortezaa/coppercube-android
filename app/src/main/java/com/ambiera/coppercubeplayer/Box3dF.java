package com.ambiera.coppercubeplayer;

public class Box3dF 
{
	public Vect3dF MinEdge;
	public Vect3dF MaxEdge;
	
	public Box3dF()
	{
		MinEdge = new Vect3dF();
		MaxEdge = new Vect3dF();
	}
	
	public void reset(float x,float y,float z)
	{
		MaxEdge.set(x,y,z);
		MinEdge.set(x,y,z);
	}
	
	public void resetByVector(Vect3dF v)
	{
		MaxEdge.set(v.X, v.Y, v.Z);
		MinEdge.set(v.X, v.Y, v.Z);
	}
	
	public void addInternalBox(Box3dF b)
	{
		addInternalPoint((int)b.MaxEdge.X, b.MaxEdge.Y, b.MaxEdge.Z);
		addInternalPoint((int)b.MinEdge.X, b.MinEdge.Y, b.MinEdge.Z);
	}
	
	public void addInternalPoint(float x, float y,float z)
	{
		if (x>MaxEdge.X) MaxEdge.X = x;
		if (y>MaxEdge.Y) MaxEdge.Y = y;
		if (z>MaxEdge.Z) MaxEdge.Z = z;

		if (x<MinEdge.X) MinEdge.X = x;
		if (y<MinEdge.Y) MinEdge.Y = y;
		if (z<MinEdge.Z) MinEdge.Z = z;
	}
	
	public void addInternalPointByVector(Vect3dF v)
	{
		if (v.X>MaxEdge.X) MaxEdge.X = v.X;
		if (v.Y>MaxEdge.Y) MaxEdge.Y = v.Y;
		if (v.Z>MaxEdge.Z) MaxEdge.Z = v.Z;

		if (v.X<MinEdge.X) MinEdge.X = v.X;
		if (v.Y<MinEdge.Y) MinEdge.Y = v.Y;
		if (v.Z<MinEdge.Z) MinEdge.Z = v.Z;
	}
	
	public Box3dF clone()
	{
		Box3dF b = new Box3dF();
		b.MaxEdge = MaxEdge.clone();
		b.MinEdge = MinEdge.clone();
		return b;
	}
	
	public Vect3dF getCenter()
	{
		Vect3dF ret = MinEdge.add(MaxEdge);
		ret.multiplyThisWithScal(0.5f);
		return ret;
	}
	
	public Vect3dF getExtent()
	{
		return MaxEdge.substract(MinEdge);
	}
	
	public Vect3dF[] getEdges()
	{
		Vect3dF middle = getCenter();
		Vect3dF diag = middle.substract(MaxEdge);

		/*
		Edges are stored in this way:
		Hey, am I an ascii artist, or what? :) niko.
              /3--------/7
             /  |      / |
            /   |     /  |
            1---------5  |
            |   2- - -| -6
            |  /      |  /
            |/        | /
            0---------4/
		*/

		Vect3dF[] edges = new Vect3dF[8];
		
		edges[0] = (new Vect3dF(middle.X + diag.X, middle.Y + diag.Y, middle.Z + diag.Z));
		edges[1] = (new Vect3dF(middle.X + diag.X, middle.Y - diag.Y, middle.Z + diag.Z));
		edges[2] = (new Vect3dF(middle.X + diag.X, middle.Y + diag.Y, middle.Z - diag.Z));
		edges[3] = (new Vect3dF(middle.X + diag.X, middle.Y - diag.Y, middle.Z - diag.Z));
		edges[4] = (new Vect3dF(middle.X - diag.X, middle.Y + diag.Y, middle.Z + diag.Z));
		edges[5] = (new Vect3dF(middle.X - diag.X, middle.Y - diag.Y, middle.Z + diag.Z));
		edges[6] = (new Vect3dF(middle.X - diag.X, middle.Y + diag.Y, middle.Z - diag.Z));
		edges[7] = (new Vect3dF(middle.X - diag.X, middle.Y - diag.Y, middle.Z - diag.Z));
		
		return edges;
	}
	
	public boolean intersectsWithBox(Box3dF other)
	{
		return MinEdge.X <= other.MaxEdge.X && 
		       MinEdge.Y <= other.MaxEdge.Y &&
			   MinEdge.Z <= other.MaxEdge.Z &&
			   MaxEdge.X >= other.MinEdge.X &&
			   MaxEdge.Y >= other.MinEdge.Y &&
			   MaxEdge.Z >= other.MinEdge.Z;
	}
	
	public boolean intersectsWithLine(Vect3dF lineStart,Vect3dF lineEnd)
	{
		Vect3dF vect = lineEnd.substract(lineStart);
		float len = vect.getLength();
		
		vect.normalize();			
		
		Vect3dF middle = lineStart.add(lineEnd).multiplyWithScal(0.5f);
		
		return intersectsWithLineImpl(middle, vect, len * 0.5f);
	}
	
	public boolean intersectsWithLineImpl(Vect3dF linemiddle,Vect3dF linevect,float halflength)
	{
		Vect3dF e = getExtent().multiplyWithScal(0.5f);
		Vect3dF t = getCenter().substract(linemiddle);

		if ((Math.abs(t.X) > e.X + halflength * Math.abs(linevect.X)) ||
			(Math.abs(t.Y) > e.Y + halflength * Math.abs(linevect.Y)) ||
			(Math.abs(t.Z) > e.Z + halflength * Math.abs(linevect.Z)) )
			return false;

		float r = e.Y * Math.abs(linevect.Z) + e.Z * Math.abs(linevect.Y);
		if (Math.abs(t.Y*linevect.Z - t.Z*linevect.Y) > r )
			return false;

		r = e.X * Math.abs(linevect.Z) + e.Z * Math.abs(linevect.X);
		if (Math.abs(t.Z*linevect.X - t.X*linevect.Z) > r )
			return false;

		r = e.X * Math.abs(linevect.Y) + e.Y * Math.abs(linevect.X);
		if (Math.abs(t.X*linevect.Y - t.Y*linevect.X) > r)
			return false;

		return true;
	}
	
	/**
	 * Returns if a point is inside this box
	 * @param p {Vect3d} point to test
	 * @public
	 */
	public boolean isPointInside(Vect3dF p)
	{
		return      p.X >= this.MinEdge.X && p.X <= this.MaxEdge.X &&
					p.Y >= this.MinEdge.Y && p.Y <= this.MaxEdge.Y &&
					p.Z >= this.MinEdge.Z && p.Z <= this.MaxEdge.Z;
	}
	
	public Boolean isEmpty()
	{
		return this.MaxEdge.equals(this.MinEdge);
	}
}

