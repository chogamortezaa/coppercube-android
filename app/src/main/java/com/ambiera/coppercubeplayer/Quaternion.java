package com.ambiera.coppercubeplayer;

import android.util.FloatMath;
   
public class Quaternion 
{
	public float X;
	public float Y;
	public float Z;
	public float W;
	
	
	public Quaternion()
	{
		X = 0;
		Y = 0;
		Z = 0;
		W = 1.0f;
	}
	
	public Quaternion(float x,float y,float z,float w)
	{
		X = x;
		Y = y;
		Z = z;
		W = w;
	}
	
	
	public Quaternion clone()
	{
		return new Quaternion(X,Y,Z,W);
	}
	
	
	public void copyTo(Quaternion tgt)
	{
		tgt.X = X;
		tgt.Y = Y;
		tgt.Z = Z;
		tgt.W = W;
	}
	
	public Quaternion multiplyWith(float s)
	{
		return new Quaternion(X*s, Y*s, Z*s, W*s);
	}
	
	public void multiplyThisWith(float s)
	{
		X = X*s;
		Y = Y*s;
		Z = Z*s;
		W = W*s;
	}
	
	public Quaternion addToThis(Quaternion b)
	{
		X += b.X;
		Y += b.Y;
		Z += b.Z;
		W += b.W;
		return this;
	}
	
	// sets from euler coordinates
	public void setFromEuler(float x,float y,float z)
	{
		float angle = x * 0.5f;
		float sr = (float)Math.sin(angle);
		float cr = (float)Math.cos(angle);

		angle = y * 0.5f;
		float sp = (float)Math.sin(angle);
		float cp = (float)Math.cos(angle);

		angle = z * 0.5f;
		float sy = (float)Math.sin(angle);
		float cy = (float)Math.cos(angle);

		float cpcy = cp * cy;
		float spcy = sp * cy;
		float cpsy = cp * sy;
		float spsy = sp * sy;

		X = (sr * cpcy - cr * spsy);
		Y = (cr * spcy + sr * cpsy);
		Z = (cr * cpsy - sr * spcy);
		W = (cr * cpcy + sr * spsy);

		normalize();
	}
	
	// sets from euler coordinates
	public void normalize()
	{
		float n = X*X + Y*Y + Z*Z + W*W;

		if (n == 1)
			return;

		//n = 1.0f / sqrtf(n);
		n = (1.0f / (float)Math.sqrt(n));
		multiplyThisWith(n);
	}
	
	// set this quaternion to the result of the interpolation between two quaternions
	public void slerp(Quaternion q1, Quaternion q2, float time)
	{
		float angle = q1.dotProduct(q2);

		if (angle < 0.0f)
		{
			q1 = q1.multiplyWith(-1.0f);
			angle *= -1.0f;
		}

		float scale;
		float invscale;

		if ((angle + 1.0f) > 0.05f)
		{
			if ((1.0f - angle) >= 0.05f) // spherical interpolation
			{
				float theta = (float)Math.acos(angle);
				float invsintheta = (1.0f / (float)Math.sin(theta)); //(float)(1.0 / Math.sin(theta));
				scale = (float)Math.sin(theta * (1.0f-time)) * invsintheta; //(float)Math.sin(theta * (1.0-time)) * invsintheta;
				invscale = (float)Math.sin(theta * time) * invsintheta; //(float)Math.sin(theta * time) * invsintheta;
			}
			else // linear interploation
			{
				scale = 1.0f - time;
				invscale = time;
			}
		}
		else
		{
			q2 = new Quaternion(-q1.Y, q1.X, -q1.W, q1.Z);
			scale = (float)Math.sin(Core.PI * (0.5f - time)); //(float)Math.sin(Core.PI * (0.5 - time));
			invscale = (float)Math.sin(Core.PI * time); //(float)Math.sin(Core.PI * time);
		}

		// return (*this = (q1*scale) + (q2*invscale));
		Quaternion res = q1.multiplyWith(scale).addToThis(q2.multiplyWith(invscale));
		X = res.X;
		Y = res.Y;
		Z = res.Z;
		W = res.W;
	}


	// calculates the dot product
	public float dotProduct(Quaternion q2)
	{
		return (X * q2.X) + (Y * q2.Y) + (Z * q2.Z) + (W * q2.W);
	}
	
	// Creates a matrix from this quaternion
	public Matrix4 getMatrix()
	{
		Matrix4 m = new Matrix4(false);
		getMatrix_transposed(m);
		return m;
	}
	
	// Creates a matrix from this quaternion
	public void getMatrix_transposed(Matrix4 dest)
	{
		dest.m00 = 1.0f - 2.0f*Y*Y - 2.0f*Z*Z;
		dest.m04 = 2.0f*X*Y + 2.0f*Z*W;
		dest.m08 = 2.0f*X*Z - 2.0f*Y*W;
		dest.m12 = 0.0f;

		dest.m01 = 2.0f*X*Y - 2.0f*Z*W;
		dest.m05 = 1.0f - 2.0f*X*X - 2.0f*Z*Z;
		dest.m09 = 2.0f*Z*Y + 2.0f*X*W;
		dest.m13 = 0.0f;

		dest.m02 = 2.0f*X*Z + 2.0f*Y*W;
		dest.m06 = 2.0f*Z*Y - 2.0f*X*W;
		dest.m10 = 1.0f - 2.0f*X*X - 2.0f*Y*Y;
		dest.m14 = 0.0f;

		dest.m03 = 0.0f;
		dest.m07 = 0.0f;
		dest.m11 = 0.0f;
		dest.m15 = 1.0f;
		
		dest.bIsIdentity = false;
	}
	
	public void toEuler(Vect3dF dest)
	{
		float sqw = W*W;
		float sqx = X*X;
		float sqy = Y*Y;
		float sqz = Z*Z;

		// heading = rotation about z-axis
		dest.Z = (float)(Math.atan2(2.0 * (X*Y +Z*W),(sqx - sqy - sqz + sqw)));

		// bank = rotation about x-axis
		dest.X = (float)(Math.atan2(2.0 * (Y*Z +X*W),(-sqx - sqy + sqz + sqw)));

		// attitude = rotation about y-axis
		dest.Y = (float)Math.asin( Core.clamp(-2.0f * (X*Z - Y*W), -1.0f, 1.0f) );
	}

			
	public String toString()
	{
		return "(x: " + X + " y:" + Y + " z:" + Z + " w:" + W + ")";
	}
}

