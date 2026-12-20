package com.ambiera.coppercubeplayer;

import android.util.FloatMath;

public class Vect3dF 
{
	public float X;
	public float Y;
	public float Z;		
	
	public Vect3dF(float x,float y,float z)
	{
		X = x;
		Y = y;
		Z = z;
	}
	
	public Vect3dF()
	{
		X = 0;
		Y = 0;
		Z = 0;
	}
	
	
	public Vect3dF clone()
	{
		return new Vect3dF(X,Y,Z);
	}
	
	
	public void copyTo(Vect3dF tgt)
	{
		tgt.X = X;
		tgt.Y = Y;
		tgt.Z = Z;
	}
	
	
	public Vect3dF substract(Vect3dF other)
	{
		return new Vect3dF(X-other.X, Y-other.Y, Z-other.Z);
	}
	
	public void substractFromThis(Vect3dF other)
	{
		X -= other.X;
		Y -= other.Y;
		Z -= other.Z;
	}
	
	
	public Vect3dF add(Vect3dF other)
	{
		return new Vect3dF(X+other.X, Y+other.Y, Z+other.Z);
	}
	
	
	public void addToThis(Vect3dF other)
	{
		X += other.X;
		Y += other.Y;
		Z += other.Z;
	}
	
	public Vect3dF addToThisReturnMe(Vect3dF other)
	{
		X += other.X;
		Y += other.Y;
		Z += other.Z;
		return this;
	}
	
	
	public void normalize()
	{
		float l = X*X + Y*Y + Z*Z;
		if (l > -0.0000001f && l < 0.0000001f)
			return;
			
		l = (1.0f / (float)Math.sqrt(l));
		X *= l;
		Y *= l;
		Z *= l;
	}
	
	public Vect3dF getNormalized()
	{
		float l = X*X + Y*Y + Z*Z;
		if (l > -0.0000001f && l < 0.0000001f)
			return new Vect3dF(0,0,0);
			
		l = (1.0f / (float)Math.sqrt(l));
		return new Vect3dF(X*l, Y*l, Z*l);
	}
	
	public Vect3dF setLength(float n)
	{
		float l = X*X + Y*Y + Z*Z;
		if (l > -0.0000001f && l < 0.0000001f)
			return this;
			
		l = (n / (float)Math.sqrt(l));
		X *= l;
		Y *= l;
		Z *= l;
		return this;
	}
	
	
	public void set(float x,float y,float z)
	{
		X = x;
		Y = y;
		Z = z;
	}
	
	
	public void setTo(Vect3dF other)
	{
		X = other.X;
		Y = other.Y;
		Z = other.Z;
	}
	
	public boolean equals(Vect3dF other)
	{
		return Core.equals(X, other.X) &&
		       Core.equals(Y, other.Y) &&
			   Core.equals(Z, other.Z);
	}
	
	public boolean equalsZero()
	{
		return Core.iszero(X) && Core.iszero(Y) && Core.iszero(Z);
	}
	
	public boolean equalsBydoubles(float x,float y,float z)
	{
		return Core.equals(X, x) &&
		       Core.equals(Y, y) &&
			   Core.equals(Z, z);
	}
	
	public boolean isZero()
	{
		//return Core.iszero(X) && Core.iszero(Y) && Core.iszero(Z);
		return X == 0 && Y == 0 && Z == 0;
	}
	
	
	public float getLength()
	{
		return (float)Math.sqrt(X*X + Y*Y + Z*Z);
	}
	
	
	public float getDistanceTo(Vect3dF v)
	{
		float x = v.X - X;
		float y = v.Y - Y;
		float z = v.Z - Z;
		
		return (float)Math.sqrt(x*x + y*y + z*z);
	}
	
	public float getDistanceFrom(Vect3dF v)
	{
		float x = v.X - X;
		float y = v.Y - Y;
		float z = v.Z - Z;
		
		return (float)Math.sqrt(x*x + y*y + z*z);
	}
	
	public float getDistanceFromSQ(Vect3dF v)
	{
		float x = v.X - X;
		float y = v.Y - Y;
		float z = v.Z - Z;
		
		return x*x + y*y + z*z;
	}
	
	
	public float getLengthSQ()
	{
		return X*X + Y*Y + Z*Z;
	}
	
	
	public Vect3dF multiplyWithScal(float v)
	{
		return new Vect3dF(X*v, Y*v, Z*v);
	}
	
	public void multiplyThisWithScal(float v)
	{
		X *= v;
		Y *= v;
		Z *= v;
	}
	
	public Vect3dF multiplyThisWithScalReturnMe(float v)
	{
		X *= v;
		Y *= v;
		Z *= v;
		return this;
	}
	
	public void multiplyThisWithVect(Vect3dF v)
	{
		X *= v.X;
		Y *= v.Y;
		Z *= v.Z;
	}
	
	public Vect3dF multiplyWithVect(Vect3dF v)
	{
		return new Vect3dF(X * v.X, Y * v.Y, Z * v.Z);
	}
	
	public void divideThisThroughVect(Vect3dF v)
	{
		X /= v.X;
		Y /= v.Y;
		Z /= v.Z;
	}
	
	public Vect3dF divideThroughVect(Vect3dF v)
	{
		return new Vect3dF(X / v.X, Y / v.Y, Z / v.Z);
	}
			
	
	public Vect3dF crossProduct(Vect3dF p)
	{
		return new Vect3dF(Y * p.Z - Z * p.Y, Z * p.X - X * p.Z, X * p.Y - Y * p.X);
	}
	
	
	public float dotProduct(Vect3dF other)
	{
		return X*other.X + Y*other.Y + Z*other.Z;
	}
	
	
	// Get the rotations that would make a (0,0,1) direction vector point in the same 
	// (this)direction direction vector.
	// This utility method is very useful for
	// orienting scene nodes towards specific targets.  For example, if this vector represents the difference
	// between two scene nodes, then applying the result of getHorizontalAngle() to one scene node will point
	// it at the other one.
	public Vect3dF getHorizontalAngle()
	{
		Vect3dF angle = new Vect3dF();

		angle.Y = Core.radToDeg((float)Math.atan2(X, Z));

		if (angle.Y < 0.0f)
			angle.Y += 360.0f;
		if (angle.Y >= 360.0f)
			angle.Y -= 360.0f;

		float z1 = (float)Math.sqrt(X*X + Z*Z);

		angle.X = Core.radToDeg((float)Math.atan2(z1, Y)) - 90.0f;

		if (angle.X < 0.0f)
			angle.X += 360.0f;
		if (angle.X >= 360.0f)
			angle.X -= 360.0f;

		return angle;
	}
	
	public void rotateXYBy(float degrees)
	{
		degrees *= Core.DEGTORAD;
		float cs = (float)Math.cos(degrees);
		float sn = (float)Math.sin(degrees);
		set((X*cs - Y*sn), (X*sn + Y*cs), Z);
	}
	
	public void rotateYZBy(float degrees)
	{
		degrees *= Core.DEGTORAD;
		float cs = (float)Math.cos(degrees);
		float sn = (float)Math.sin(degrees);
		set(X, Y*cs - Z*sn, Y*sn + Z*cs);
	}
	
	public void rotateXZBy(float degrees)
	{
		degrees *= Core.DEGTORAD;
		float cs = (float)Math.cos(degrees);
		float sn = (float)Math.sin(degrees);
		set(X*cs - Z*sn, Y, X*sn + Z*cs);
	}
	
	public Vect3dF getInterpolated(Vect3dF other,float d)
	{
		float inv = 1.0f - d;
		return new Vect3dF(other.X*inv + X*d, other.Y*inv + Y*d, other.Z*inv + Z*d);
	}
	
	public String toString()
	{
		return "(x: " + X + " y:" + Y + " z:" + Z + ")";
	}
}    
