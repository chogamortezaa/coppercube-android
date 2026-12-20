package com.ambiera.coppercubeplayer;

public class Plane3DF 
{
	public float D;
	public Vect3dF Normal;
			
	public static final int ISREL3D_FRONT 		= 0;
	public static final int ISREL3D_BACK 		= 1;
	public static final int ISREL3D_PLANAR 		= 2;
	public static final int ISREL3D_SPANNING 	= 3;
	public static final int ISREL3D_CLIPPED 	= 4;
	
	
	public Plane3DF()
	{
		Normal = new Vect3dF(0,1,0);
		recalculateD(new Vect3dF(0,0,0));
	}
	
	public Plane3DF clone()
	{
		Plane3DF pl = new Plane3DF();
		pl.Normal = Normal.clone();
		pl.D = D;
		return pl;			
	}
	
	
	// Recalculates the distance from origin by applying a new member point to the plane.
	public void recalculateD(Vect3dF mpoint)
	{
		D = - mpoint.dotProduct(Normal);
	}
	
	
	// Gets a member point of the plane.
	public Vect3dF getMemberPoint()
	{
		return Normal.multiplyWithScal(-D);
	}
	
	
	public void setPlane(Vect3dF point,Vect3dF nvector)
	{
		Normal = nvector.clone();
		recalculateD(point);
	}
	
	// creates a plane from 3 points
	public void setPlaneFrom3Points(Vect3dF point1,Vect3dF point2,Vect3dF point3)
	{
		// creates the plane from 3 memberpoints
		Normal = (point2.substract(point1)).crossProduct(point3.substract(point1));
		Normal.normalize();

		recalculateD(point1);
	}
	
	
	// normalizes the plane
	public void normalize()
	{
		float len = (1.0f / Normal.getLength());
		Normal = Normal.multiplyWithScal(len);
		D *= len;
	}
	
	
	// Classifies the relation of a point to this plane.
	// \param point Point to classify its relation.
	// \return ISREL3D_FRONT if the point is in front of the plane,
	// ISREL3D_BACK if the point is behind of the plane, and
	// ISREL3D_PLANAR if the point is within the plane. */
	public int classifyPointRelation(Vect3dF point)
	{
		float d = Normal.dotProduct(point) + D;

		if (d < -0.000001)
			return ISREL3D_BACK;

		if (d > 0.000001)
			return ISREL3D_FRONT;

		return ISREL3D_PLANAR;
	}
	
	
	// Get the intersection point with two other planes if there is one.
	public boolean getIntersectionWithPlanes(Plane3DF o1,Plane3DF o2,Vect3dF outPoint)
	{
		Vect3dF linePoint = new Vect3dF();
		Vect3dF lineVect = new Vect3dF();
		
		if (getIntersectionWithPlane(o1, linePoint, lineVect))
			return o2.getIntersectionWithLine(linePoint, lineVect, outPoint);

		return false;
	}
	
	
	// Intersects this plane with another.
	// \param other Other plane to intersect with.
	// \param outLinePoint Base point of intersection line.
	// \param outLineVect Vector of intersection.
	// \return True if there is a intersection, false if not. */
	public boolean getIntersectionWithPlane(Plane3DF other,Vect3dF outLinePoint,Vect3dF outLineVect)
	{
		float fn00 = Normal.getLength();
		float fn01 = Normal.dotProduct(other.Normal);
		float fn11 = other.Normal.getLength();
		float det = fn00*fn11 - fn01*fn01;

		if (Math.abs(det) < 0.00000001 )
			return false;

		float invdet = 1.0f / det;
		float fc0 = (fn11*-D + fn01*other.D) * invdet;
		float fc1 = (fn00*-other.D + fn01*D) * invdet;

		Normal.crossProduct(other.Normal).copyTo(outLineVect);
		
		Vect3dF tmp1 = Normal.multiplyWithScal(fc0);
		Vect3dF tmp2 = other.Normal.multiplyWithScal(fc1);
		tmp1.add(tmp2).copyTo(outLinePoint);
		return true;
	}
	
	
	// Get an intersection with a 3d line.
	// \param lineVect Vector of the line to intersect with.
	// \param linePoint Point of the line to intersect with.
	// \param outIntersection Place to store the intersection point, if there is one.
	// \return True if there was an intersection, false if there was not.
	public boolean getIntersectionWithLine(Vect3dF linePoint,Vect3dF lineVect,Vect3dF outIntersection)
	{
		float t2 = Normal.dotProduct(lineVect);

		if (t2 == 0)
			return false;

		float t =- (Normal.dotProduct(linePoint) + D) / t2;
		linePoint.add((lineVect.multiplyWithScal(t))).copyTo(outIntersection);
		return true;
	}
	
	
	// Get the distance to a point.
	// Note that this only works if the normal is normalized. *
	public float getDistanceTo(Vect3dF point)
	{
		return point.dotProduct(Normal) + D;
	}
	
	
	public boolean isFrontFacing(Vect3dF lookDirection)
	{
		float d = Normal.dotProduct(lookDirection);
		return d <= 0;
	}
}

