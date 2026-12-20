package com.ambiera.coppercubeplayer;

public class Triangle3d
{
	public Vect3dF pointA;
	public Vect3dF pointB;
	public Vect3dF pointC;
	
	
	public Triangle3d(Vect3dF a,Vect3dF b,Vect3dF c)
	{
		pointA = a;
		pointB = b;
		pointC = c;
	}
			
	public Triangle3d()
	{
		pointA = new Vect3dF();				
		pointB = new Vect3dF();				
		pointC = new Vect3dF();
	}
	
	public Plane3DF getPlane()
	{
		Plane3DF p = new Plane3DF();
		p.setPlaneFrom3Points(pointA, pointB, pointC);
		return p;
	}
	
	public boolean isFrontFacing(Vect3dF lookDirection)
	{
		Vect3dF n = getNormal();
		n.normalize();
		float d = n.dotProduct(lookDirection);
		return d <= 0;
	}
	
	public boolean isPointInsideFast(Vect3dF p)
	{
		Vect3dF f = pointB.substract(pointA);
		Vect3dF g = pointC.substract(pointA);

		float a = f.dotProduct(f);
		float b = f.dotProduct(g);
		float c = g.dotProduct(g);

		Vect3dF vp = p.substract(pointA);
		float d = vp.dotProduct(f);
		float e = vp.dotProduct(g);

		float x = (d*c)-(e*b);
		float y = (e*a)-(d*b);
		float ac_bb = (a*c)-(b*b);
		float z = x+y-ac_bb;

		// return sign(z) && !(sign(x)||sign(y))
		//return (( (IR(z)) & ~((IR(x))|(IR(y))) ) & 0x80000000)!=0;

		return (z<0) && !((x<0) || (y<0));
	}
	
	
	public boolean isPointInside(Vect3dF p)
	{
		return (isOnSameSide(p, pointA, pointB, pointC) &&
			isOnSameSide(p, pointB, pointA, pointC) &&
			isOnSameSide(p, pointC, pointA, pointB));
	}
	
	public boolean isOnSameSide(Vect3dF p1,Vect3dF p2,Vect3dF a,Vect3dF b)
	{
		Vect3dF bminusa = b.substract(a);
		Vect3dF cp1 = bminusa.crossProduct(p1.substract(a));
		Vect3dF cp2 = bminusa.crossProduct(p2.substract(a));
		return (cp1.dotProduct(cp2) >= 0.0);
	}
	
	public Vect3dF getNormal()
	{
		return pointB.substract(pointA).crossProduct(pointC.substract(pointA));
	}
	
	public Vect3dF getIntersectionOfPlaneWithLine(Vect3dF linePoint,Vect3dF lineVect)
	{
		Vect3dF normal = getNormal();
		normal.normalize();
		float t2 = normal.dotProduct(lineVect);

		if ( Core.iszero ( t2 ) )
			return null;

		float d = pointA.dotProduct(normal);
		float t = -(normal.dotProduct(linePoint) - d) / t2;
		return linePoint.add(lineVect.multiplyWithScal(t));
	}
	
	
	public Vect3dF getIntersectionWithLine(Vect3dF linePoint,Vect3dF lineVect)
	{
		Vect3dF ret = getIntersectionOfPlaneWithLine(linePoint, lineVect);
		if (ret == null)
			return null;
			
		//if (isPointInsideFast(ret))
		//	return ret;
			
		if (isPointInside(ret))
			return ret;
		
		return null;
	}
	
	/**
	 * Returns the the triangle is totally inside a box
	 * @public
	 * @param box {Box3d}
	 */
	public boolean isTotalInsideBox(Box3dF box)
	{
		return box.isPointInside(this.pointA) &&
			   box.isPointInside(this.pointB) &&
			   box.isPointInside(this.pointC);
	}
	
}

