package com.ambiera.coppercubeplayer;

import android.util.FloatMath;

public class Matrix4 
{
	public float m00;	// = mat(0, 0)
	public float m01;  // = mat(0, 1)
	public float m02;  // = mat(0, 2)
	public float m03;  // = mat(0, 3)
	public float m04;  // = mat(1, 0)
	public float m05;  // = mat(1, 1)
	public float m06;  // = mat(1, 2)
	public float m07;  // = mat(1, 3)
	public float m08;  // = mat(2, 0)
	public float m09;  // = mat(2, 1)
	public float m10;  // = mat(2, 2)
	public float m11;  // = mat(2, 3)
	public float m12;  // = mat(3, 0)
	public float m13;  // = mat(3, 1)
	public float m14;  // = mat(3, 2)
	public float m15;  // = mat(3, 3)
	
	public boolean bIsIdentity=false;
	
	public Matrix4()
	{
			makeIdentity();
	}
	
	public Matrix4(boolean bMakeIdentity)
	{
		if (bMakeIdentity)
			makeIdentity();
	}
	
	public void makeIdentity()
	{
		m00 = 1;  m01 = 0;  m02 = 0;  m03 = 0;
		m04 = 0;  m05 = 1;  m06 = 0;  m07 = 0;
		m08 = 0;  m09 = 0;  m10 = 1;  m11 = 0;
		m12 = 0;  m13 = 0;  m14 = 0;  m15 = 1;
		bIsIdentity = true;
	}
	
	
	public boolean isIdentity()
	{
		if (bIsIdentity)
			return true;
			
		bIsIdentity =  	(Core.isone(m00)  &&  Core.iszero(m01) &&  Core.iszero(m02) &&  Core.iszero(m03) &&
						 Core.iszero(m04) &&  Core.isone(m05)  &&  Core.iszero(m06) &&  Core.iszero(m07) &&
						 Core.iszero(m08) &&  Core.iszero(m09) &&  Core.isone(m10)  &&  Core.iszero(m11) &&
						 Core.iszero(m12) &&  Core.iszero(m13) &&  Core.iszero(m14) &&  Core.isone(m15) );
								 
		return bIsIdentity;
	}
	
	
	// returns if only the translation is set in the matrix
	public boolean isTranslateOnly()
	{
		if (bIsIdentity)
			return true;
			
		return     	(Core.isone(m00)  &&  Core.iszero(m01) &&  Core.iszero(m02) &&  Core.iszero(m03) &&
						 Core.iszero(m04) &&  Core.isone(m05)  &&  Core.iszero(m06) &&  Core.iszero(m07) &&
						 Core.iszero(m08) &&  Core.iszero(m09) &&  Core.isone(m10)  &&  Core.iszero(m11) &&
						 Core.isone(m15) );
	}
	
	
	public boolean equals(Matrix4 mat)
	{
		return Core.equals(m00, mat.m00)  && 
		       Core.equals(m01, mat.m01)  && 
			   Core.equals(m02, mat.m02)  && 
			   Core.equals(m03, mat.m03)  && 
			   Core.equals(m04, mat.m04)  && 
			   Core.equals(m05, mat.m05)  && 
			   Core.equals(m06, mat.m06)  && 
			   Core.equals(m07, mat.m07)  && 
			   Core.equals(m08, mat.m08)  && 
			   Core.equals(m09, mat.m09)  && 
			   Core.equals(m10, mat.m10)  && 
			   Core.equals(m11, mat.m11)  && 
			   Core.equals(m12, mat.m12)  &&
			   Core.equals(m13, mat.m13)  && 
			   Core.equals(m14, mat.m14)  && 
			   Core.equals(m15, mat.m15);			
	}

	
	public Vect3dF getTranslation()
	{
		return new Vect3dF(m12, m13, m14);
	}

	
	public Vect3dF getScale()
	{
		return new Vect3dF(m00, m05, m10);
	}
	
	
	public void rotateVect(Vect3dF v)
	{
		Vect3dF tmp = v.clone();
		v.X = tmp.X*m00 + tmp.Y*m04 + tmp.Z*m08;
		v.Y = tmp.X*m01 + tmp.Y*m05 + tmp.Z*m09;
		v.Z = tmp.X*m02 + tmp.Y*m06 + tmp.Z*m10;
	}
	
	public void rotateVect2(Vect3dF out,Vect3dF inp)
	{
		out.X = inp.X*m00 + inp.Y*m04 + inp.Z*m08;
		out.Y = inp.X*m01 + inp.Y*m05 + inp.Z*m09;
		out.Z = inp.X*m02 + inp.Y*m06 + inp.Z*m10;
	}
	
	public void inverseRotateVect(Vect3dF v)
	{
		Vect3dF tmp = v.clone();
		v.X = tmp.X*m00 + tmp.Y*m01 + tmp.Z*m02;
		v.Y = tmp.X*m04 + tmp.Y*m05 + tmp.Z*m06;
		v.Z = tmp.X*m08 + tmp.Y*m09 + tmp.Z*m10;
	}
	
	public Vect3dF getRotatedVect(Vect3dF v)
	{
		return new Vect3dF( v.X*m00 + v.Y*m04 + v.Z*m08,
							v.X*m01 + v.Y*m05 + v.Z*m09,
						    v.X*m02 + v.Y*m06 + v.Z*m10);
	}
	
	
	public Vect3dF getTransformedVect(Vect3dF v)
	{
		return new Vect3dF(v.X*m00 + v.Y*m04 + v.Z*m08 + m12,
						   v.X*m01 + v.Y*m05 + v.Z*m09 + m13,
						   v.X*m02 + v.Y*m06 + v.Z*m10 + m14);
	}
	
	public void transformVect(Vect3dF v)
	{
		float tmpx = v.X*m00 + v.Y*m04 + v.Z*m08 + m12;
		float tmpy = v.X*m01 + v.Y*m05 + v.Z*m09 + m13;
		float tmpz = v.X*m02 + v.Y*m06 + v.Z*m10 + m14;
		
		v.X = tmpx;
		v.Y = tmpy;
		v.Z = tmpz;
	}
	
	public void transformVect2(Vect3dF out,Vect3dF inp)
	{
		out.X = inp.X*m00 + inp.Y*m04 + inp.Z*m08 + m12;
		out.Y = inp.X*m01 + inp.Y*m05 + inp.Z*m09 + m13;
		out.Z = inp.X*m02 + inp.Y*m06 + inp.Z*m10 + m14;
	}
	
	
	public Vect3dF getTranslatedVect(Vect3dF v)
	{
		return new Vect3dF(v.X + m12,
						   v.Y + m13,
						   v.Z + m14);
	}
	
	public void translateVect(Vect3dF v)
	{
		v.X = v.X + m12;
		v.Y = v.Y + m13;
		v.Z = v.Z + m14;
	}		
	
	public void transformPlane(Plane3DF plane)
	{	
		
		// this works with all matrices except those with a scale:
		 
		/*Vect3dF member = plane.getMemberPoint();
		transformVect(member);
		
		Vect3dF origin = new Vect3dF();
		transformVect(plane.Normal);
		transformVect(origin);

		plane.Normal = plane.Normal.substract(origin);
		plane.D = - member.dotProduct(plane.Normal);
		
		plane.Normal.normalize();*/		

		// this (well)works, bit without scale:
		/*Vect3dF member = plane.getMemberPoint();
		transformVect(member);
		
		Vect3dF normal = plane.Normal.clone();
		rotateVect(normal);
		
		plane.setPlane(member, normal);*/
		
		
		Vect3dF member = plane.getMemberPoint();
		
		// Fully transform the plane member point, i.e. rotate, translate and scale it.
		
		transformVect(member);

		Vect3dF normal = plane.Normal.clone();
		normal.normalize();

		// The normal needs to be rotated and inverse scaled, but not translated.
		Vect3dF scale = getScale();

		if(!Core.equals(scale.X, 0.0f) && !Core.equals(scale.Y, 0.0f) && !Core.equals(scale.Z, 0.0f)
			&& (!Core.equals(scale.X, 1.0f) || !Core.equals(scale.Y, 1.0f) || !Core.equals(scale.Z, 1.0f)))
		{
			// Rotating the vector will also apply the scale, so we have to invert it twice.
			normal.X *= 1.0 / (scale.X * scale.X);
			normal.Y *= 1.0 / (scale.Y * scale.Y);
			normal.Z *= 1.0 / (scale.Z * scale.Z);
		}

		rotateVect(normal);

		normal.normalize();
		plane.setPlane(member, normal);
	}
	
	
	public Matrix4 multiply(Matrix4 m2)
	{
		Matrix4 mat = new Matrix4(false);
		
		if (bIsIdentity)
		{
			m2.copyTo(mat);
			return mat;
		}
		
		if (m2.bIsIdentity)
		{
			copyTo(mat);
			return mat;
		}
					
		mat.m00 = m00*m2.m00 + m04*m2.m01 + m08*m2.m02 + m12*m2.m03;
		mat.m01 = m01*m2.m00 + m05*m2.m01 + m09*m2.m02 + m13*m2.m03;
		mat.m02 = m02*m2.m00 + m06*m2.m01 + m10*m2.m02 + m14*m2.m03;
		mat.m03 = m03*m2.m00 + m07*m2.m01 + m11*m2.m02 + m15*m2.m03;

		mat.m04 = m00*m2.m04 + m04*m2.m05 + m08*m2.m06 + m12*m2.m07;
		mat.m05 = m01*m2.m04 + m05*m2.m05 + m09*m2.m06 + m13*m2.m07;
		mat.m06 = m02*m2.m04 + m06*m2.m05 + m10*m2.m06 + m14*m2.m07;
		mat.m07 = m03*m2.m04 + m07*m2.m05 + m11*m2.m06 + m15*m2.m07;

		mat.m08 = m00*m2.m08 + m04*m2.m09 + m08*m2.m10 + m12*m2.m11;
		mat.m09 = m01*m2.m08 + m05*m2.m09 + m09*m2.m10 + m13*m2.m11;
		mat.m10 = m02*m2.m08 + m06*m2.m09 + m10*m2.m10 + m14*m2.m11;
		mat.m11 = m03*m2.m08 + m07*m2.m09 + m11*m2.m10 + m15*m2.m11;

		mat.m12 = m00*m2.m12 + m04*m2.m13 + m08*m2.m14 + m12*m2.m15;
		mat.m13 = m01*m2.m12 + m05*m2.m13 + m09*m2.m14 + m13*m2.m15;
		mat.m14 = m02*m2.m12 + m06*m2.m13 + m10*m2.m14 + m14*m2.m15;
		mat.m15 = m03*m2.m12 + m07*m2.m13 + m11*m2.m14 + m15*m2.m15;
		
		return mat;
	}
	
	public void multiplyWith1x4Matrix(Vect4dF v)
	{
		Vect4dF tmp = v.clone();
		
		v.X = tmp.X*m00 + tmp.Y*m04 + tmp.Z*m08 + tmp.W*m12;
		v.Y = tmp.X*m01 + tmp.Y*m05 + tmp.Z*m09 + tmp.W*m13;
		v.Z = tmp.X*m02 + tmp.Y*m06 + tmp.Z*m10 + tmp.W*m14;
		v.W = tmp.X*m03 + tmp.Y*m07 + tmp.Z*m11 + tmp.W*m15;
	}
	
	// (multiplyWith1x4Matrix)same, but faster and returns (value)w
	public float multiplyWith1x4Matrix2(Vect3dF v)
	{
		float tmpX = v.X;
		float tmpY = v.Y;
		float tmpZ = v.Z;
		
		v.X = tmpX*m00 + tmpY*m04 + tmpZ*m08 + m12;
		v.Y = tmpX*m01 + tmpY*m05 + tmpZ*m09 + m13;
		v.Z = tmpX*m02 + tmpY*m06 + tmpZ*m10 + m14;
		
		return tmpX*m03 + tmpY*m07 + tmpZ*m11 + m15;
	}
	
	public boolean getInverse(Matrix4 out)
	{
		if (bIsIdentity)
		{
			copyTo(out);
			return true;
		}
		
		float d =  (m00 * m05 - m01 * m04) * (m10 * m15 - m11 * m14) -
						(m00 * m06 - m02 * m04) * (m09 * m15 - m11 * m13) +
						(m00 * m07 - m03 * m04) * (m09 * m14 - m10 * m13) +
						(m01 * m06 - m02 * m05) * (m08 * m15 - m11 * m12) -
						(m01 * m07 - m03 * m05) * (m08 * m14 - m10 * m12) +
						(m02 * m07 - m03 * m06) * (m08 * m13 - m09 * m12);
									
		if (d > -0.0000001 && d < 0.0000001)
			return false;
			
		d = 1.0f / d;
		
		out.m00 = d * (m05 * (m10 * m15 - m11 * m14) + m06 * (m11 * m13 - m09 * m15) + m07 * (m09 * m14 - m10 * m13));
		out.m01 = d * (m09 * (m02 * m15 - m03 * m14) + m10 * (m03 * m13 - m01 * m15) + m11 * (m01 * m14 - m02 * m13));
		out.m02 = d * (m13 * (m02 * m07 - m03 * m06) + m14 * (m03 * m05 - m01 * m07) + m15 * (m01 * m06 - m02 * m05));
		out.m03 = d * (m01 * (m07 * m10 - m06 * m11) + m02 * (m05 * m11 - m07 * m09) + m03 * (m06 * m09 - m05 * m10));
		out.m04 = d * (m06 * (m08 * m15 - m11 * m12) + m07 * (m10 * m12 - m08 * m14) + m04 * (m11 * m14 - m10 * m15));
		out.m05 = d * (m10 * (m00 * m15 - m03 * m12) + m11 * (m02 * m12 - m00 * m14) + m08 * (m03 * m14 - m02 * m15));
		out.m06 = d * (m14 * (m00 * m07 - m03 * m04) + m15 * (m02 * m04 - m00 * m06) + m12 * (m03 * m06 - m02 * m07));
		out.m07 = d * (m02 * (m07 * m08 - m04 * m11) + m03 * (m04 * m10 - m06 * m08) + m00 * (m06 * m11 - m07 * m10));
		out.m08 = d * (m07 * (m08 * m13 - m09 * m12) + m04 * (m09 * m15 - m11 * m13) + m05 * (m11 * m12 - m08 * m15));
		out.m09 = d * (m11 * (m00 * m13 - m01 * m12) + m08 * (m01 * m15 - m03 * m13) + m09 * (m03 * m12 - m00 * m15));
		out.m10 = d * (m15 * (m00 * m05 - m01 * m04) + m12 * (m01 * m07 - m03 * m05) + m13 * (m03 * m04 - m00 * m07));
		out.m11 = d * (m03 * (m05 * m08 - m04 * m09) + m00 * (m07 * m09 - m05 * m11) + m01 * (m04 * m11 - m07 * m08));
		out.m12 = d * (m04 * (m10 * m13 - m09 * m14) + m05 * (m08 * m14 - m10 * m12) + m06 * (m09 * m12 - m08 * m13));
		out.m13 = d * (m08 * (m02 * m13 - m01 * m14) + m09 * (m00 * m14 - m02 * m12) + m10 * (m01 * m12 - m00 * m13));
		out.m14 = d * (m12 * (m02 * m05 - m01 * m06) + m13 * (m00 * m06 - m02 * m04) + m14 * (m01 * m04 - m00 * m05));
		out.m15 = d * (m00 * (m05 * m10 - m06 * m09) + m01 * (m06 * m08 - m04 * m10) + m02 * (m04 * m09 - m05 * m08));
			
		out.bIsIdentity = bIsIdentity;
		
		return true;
	}
	
	
	public boolean makeInverse()
	{
		Matrix4 mat = new Matrix4(false);
		if (getInverse(mat))
		{
			mat.copyTo(this);
			return true;
		}

		return false;			
	}
	
	
	public static float accessAsArray(float[] arr, int row, int col)
	{
		return arr[row*4 + col];
	}
	
	
	public float[] asArray()
	{
		float arr[] = new float[16];
		arr[0] = (m00);
		arr[1] = (m01);
		arr[2] = (m02);
		arr[3] = (m03);
		arr[4] = (m04);
		arr[5] = (m05);
		arr[6] = (m06);
		arr[7] = (m07);
		arr[8] = (m08);
		arr[9] = (m09);
		arr[10] = (m10);
		arr[11] = (m11);
		arr[12] = (m12);
		arr[13] = (m13);
		arr[14] = (m14);
		arr[15] = (m15);
		return arr;
	}
	
	public void setByIndex(int i,float n)
	{
		bIsIdentity = false;
		
		switch(i)
		{
		case 0: m00 = n; break;
		case 1: m01 = n; break;
		case 2: m02 = n; break;
		case 3: m03 = n; break;
		case 4: m04 = n; break;
		case 5: m05 = n; break;
		case 6: m06 = n; break;
		case 7: m07 = n; break;
		case 8: m08 = n; break;
		case 9: m09 = n; break;
		case 10: m10 = n; break;
		case 11: m11 = n; break;
		case 12: m12 = n; break;
		case 13: m13 = n; break;
		case 14: m14 = n; break;			
		case 15: m15 = n; break;			
		}
	}
	
	public Matrix4 clone()
	{
		Matrix4 m = new Matrix4(false);
		copyTo(m);
		return m;
	}
	
	
	public void copyTo(Matrix4 mat)
	{
		mat.m00 = m00;  mat.m01 = m01;  mat.m02 = m02;  mat.m03 = m03;
		mat.m04 = m04;  mat.m05 = m05;  mat.m06 = m06;  mat.m07 = m07;
		mat.m08 = m08;  mat.m09 = m09;  mat.m10 = m10;  mat.m11 = m11;
		mat.m12 = m12;  mat.m13 = m13;  mat.m14 = m14;  mat.m15 = m15;
		mat.bIsIdentity = bIsIdentity;
	}
	
	
	public void buildProjectionMatrixPerspectiveFovLH(float fieldOfViewRadians,float aspectRatio,float zNear,float zFar)
	{
		float h = 1.0f / (float)Math.tan(fieldOfViewRadians/2.0);
		float w = (h / aspectRatio);

		m00 = w;
		m01 = 0;
		m02 = 0;
		m03 = 0;

		m04 = 0;
		m05 = h;
		m06 = 0;
		m07 = 0;

		m08 = 0;
		m09 = 0;
		m10 = (zFar/(zFar-zNear));
		m11 = 1;

		m12 = 0;
		m13 = 0;
		m14 = (-zNear*zFar/(zFar-zNear));
		m15 = 0;
		
		bIsIdentity = false;
	}
	
	
	public void buildCameraLookAtMatrixLH(Vect3dF position,Vect3dF target,Vect3dF upVector)
	{
		Vect3dF zaxis = target.substract(position);
		zaxis.normalize();

		Vect3dF xaxis = upVector.crossProduct(zaxis);
		xaxis.normalize();

		Vect3dF yaxis = zaxis.crossProduct(xaxis);

		m00 = xaxis.X;
		m01 = yaxis.X;
		m02 = zaxis.X;
		m03 = 0;

		m04 = xaxis.Y;
		m05 = yaxis.Y;
		m06 = zaxis.Y;
		m07 = 0;

		m08 = xaxis.Z;
		m09 = yaxis.Z;
		m10 = zaxis.Z;
		m11 = 0;

		m12 = -xaxis.dotProduct(position);
		m13 = -yaxis.dotProduct(position);
		m14 = -zaxis.dotProduct(position);
		m15 = 1;
		
		bIsIdentity = false;
	}
	
	
	public void setRotationDegrees(Vect3dF v)
	{
		setRotationRadians(v.multiplyWithScal(Core.DEGTORAD));
	}
	
	
	public void setRotationRadians(Vect3dF rotation)
	{
		/*float cr = (float)Math.cos( rotation.X );
		float sr = (float)Math.sin( rotation.X );
		float cp = (float)Math.cos( rotation.Y );
		float sp = (float)Math.sin( rotation.Y );
		float cy = (float)Math.cos( rotation.Z );
		float sy = (float)Math.sin( rotation.Z );*/
		
		float cr = (float)Math.cos( rotation.X );
		float sr = (float)Math.sin( rotation.X );
		float cp = (float)Math.cos( rotation.Y );
		float sp = (float)Math.sin( rotation.Y );
		float cy = (float)Math.cos( rotation.Z );
		float sy = (float)Math.sin( rotation.Z );

		m00 = ( cp*cy );
		m01 = ( cp*sy );
		m02 = ( -sp );

		final float srsp = sr*sp;
		final float crsp = cr*sp;

		m04 = ( srsp*cy-cr*sy );
		m05 = ( srsp*sy+cr*cy );
		m06 = ( sr*cp );

		m08 = ( crsp*cy+sr*sy );
		m09 = ( crsp*sy-sr*cy );
		m10 = ( cr*cp );
		
		bIsIdentity = false;
	}
	
	public Vect3dF getRotationDegrees()
	{
		float Y = -(float)Math.asin(m02);
		float C = (float)Math.cos(Y);
		Y *= Core.RADTODEG;

		float rotx;
		float roty;
		float X;
		float Z;

		if (Math.abs(C)>Core.TOLERANCE)
		{
			float invC = (1.0f/C);
			rotx = m10 * invC;
			roty = m06 * invC;
			X = (float)Math.atan2( roty, rotx ) * Core.RADTODEG;
			rotx = m00 * invC;
			roty = m01 * invC;
			Z = (float)Math.atan2( roty, rotx ) * Core.RADTODEG;
		}
		else
		{
			X = 0.0f;
			rotx = m05;
			roty = -m04;
			Z = (float)Math.atan2( roty, rotx ) * Core.RADTODEG;
		}

		// fix values that get below zero
		// before it would set (!) values to 360
		// that where above 360:
		if (X < 0.0) X += 360.0;
		if (Y < 0.0) Y += 360.0;
		if (Z < 0.0) Z += 360.0;

		return new Vect3dF(X,Y,Z);
	}
	
	
	public void setTranslation(Vect3dF v)
	{
		m12 = v.X;
		m13 = v.Y;
		m14 = v.Z;
		
		bIsIdentity = false;
	}
	
	
	public void setScale(Vect3dF v)
	{
		m00 = v.X;
		m05 = v.Y;
		m10 = v.Z;
		
		bIsIdentity = false;
	}
	
	public void setScaleXYZ(float x,float y,float z)
	{
		m00 = x;
		m05 = y;
		m10 = z;
		
		bIsIdentity = false;
	}
	
	public void transformBoxEx(Box3dF box)
	{
		Vect3dF[] edges = box.getEdges();

		int i;
		for (i=0; i<8; ++i)
			transformVect(edges[i]);

		Vect3dF v = edges[0];
		box.resetByVector(v);

		for (i=1; i<8; ++i)
			box.addInternalPointByVector(edges[i]);
	}
	
	public Matrix4 getTransposed()
	{
		Matrix4 mat = new Matrix4(false);
		mat.m00 = this.m00;
		mat.m01 = this.m04;
		mat.m02 = this.m08;
		mat.m03 = this.m12;

		mat.m04 = this.m01;
		mat.m05 = this.m05;
		mat.m06 = this.m09;
		mat.m07 = this.m13;

		mat.m08 = this.m02;
		mat.m09 = this.m06;
		mat.m10 = this.m10;
		mat.m11 = this.m14;

		mat.m12 = this.m03;
		mat.m13 = this.m07;
		mat.m14 = this.m11;
		mat.m15 = this.m15;
		
		mat.bIsIdentity = this.bIsIdentity;

		return mat;			
	}

}

