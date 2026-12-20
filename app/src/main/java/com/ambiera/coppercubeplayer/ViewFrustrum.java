package com.ambiera.coppercubeplayer;
	
public class ViewFrustrum 
{
	public Plane3DF planes[]; // Plane3D
	//public Box3dF boundingBox;
	
	// Far plane of the frustum. That is the plane farest away from the eye.
	public static final int VF_FAR_PLANE = 0;
	
	// Near plane of the frustum. That is the plane nearest to the eye.
	public static final int VF_NEAR_PLANE = 1;
	
	// Left plane of the frustum.
	public static final int VF_LEFT_PLANE = 2;
	
	// Right plane of the frustum.
	public static final int VF_RIGHT_PLANE = 3;
	
	// Bottom plane of the frustum.
	public static final int VF_BOTTOM_PLANE = 4;
	
	// Top plane of the frustum.
	public static final int VF_TOP_PLANE = 5;
	
	// Amount of planes enclosing the view frustum. Should be 6.
	public static final int VF_PLANE_COUNT = 6;
	
	
	
	public ViewFrustrum()
	{
		planes = new Plane3DF[6];
		for (int i=0; i<VF_PLANE_COUNT; ++i)
			planes[i] = new Plane3DF();
			
		//boundingBox = new Box3dF();
	}
	
	
	
	public void setFrom(Matrix4 mat)
	{
		// left clipping plane
		Plane3DF plane;
		
		plane = planes[VF_LEFT_PLANE];
		plane.Normal.X = mat.m03 + mat.m00;
		plane.Normal.Y = mat.m07 + mat.m04;
		plane.Normal.Z = mat.m11 + mat.m08;
		plane.D =        mat.m15 + mat.m12;

		// right clipping plane
		plane = planes[VF_RIGHT_PLANE];
		plane.Normal.X = mat.m03 - mat.m00;
		plane.Normal.Y = mat.m07 - mat.m04;
		plane.Normal.Z = mat.m11 - mat.m08;
		plane.D =        mat.m15 - mat.m12;

		// top clipping plane
		plane = planes[VF_TOP_PLANE];
		plane.Normal.X = mat.m03 - mat.m01;
		plane.Normal.Y = mat.m07 - mat.m05;
		plane.Normal.Z = mat.m11 - mat.m09;
		plane.D =        mat.m15 - mat.m13;

		// bottom clipping plane
		plane = planes[VF_BOTTOM_PLANE];
		plane.Normal.X = mat.m03 + mat.m01;
		plane.Normal.Y = mat.m07 + mat.m05;
		plane.Normal.Z = mat.m11 + mat.m09;
		plane.D =        mat.m15 + mat.m13;

		// far clipping plane
		plane = planes[VF_FAR_PLANE];
		plane.Normal.X = mat.m03 - mat.m02;
		plane.Normal.Y = mat.m07 - mat.m06;
		plane.Normal.Z = mat.m11 - mat.m10;
		plane.D =        mat.m15 - mat.m14;

		// near clipping plane
		plane = planes[VF_NEAR_PLANE];
		plane.Normal.X = mat.m02;
		plane.Normal.Y = mat.m06;
		plane.Normal.Z = mat.m10;
		plane.D =        mat.m14;

		// normalize normals
		int i = 0;
		for ( i=0; i < VF_PLANE_COUNT; ++i)
		{
			plane = planes[i];
			float len = (float)-(1.0 / plane.Normal.getLength());
			plane.Normal = plane.Normal.multiplyWithScal(len);
			plane.D *= len;
		}

		// make bounding box
		recalculateBoundingBox();
	}
	
	
	public Vect3dF getFarLeftUp()
	{
		Vect3dF p = new Vect3dF();
		
		planes[VF_FAR_PLANE].getIntersectionWithPlanes(	planes[VF_TOP_PLANE], planes[VF_LEFT_PLANE], p);

		return p;
	}
	
	public Vect3dF getFarRightUp()
	{
		Vect3dF p = new Vect3dF();
		
		planes[VF_FAR_PLANE].getIntersectionWithPlanes(	planes[VF_TOP_PLANE], planes[VF_RIGHT_PLANE], p);

		return p;
	}
	
	public Vect3dF getFarLeftDown()
	{
		Vect3dF p = new Vect3dF();
		
		planes[VF_FAR_PLANE].getIntersectionWithPlanes(	planes[VF_BOTTOM_PLANE], planes[VF_LEFT_PLANE], p);

		return p;
	}
	
	public void recalculateBoundingBox()
	{
		//boundingBox.reset ( cameraPosition );

		//boundingBox.addInternalPo((int)getFarLeftUp());
		/*boundingBox.addInternalPo((int)getFarRightUp());
		boundingBox.addInternalPo((int)getFarLeftDown());
		boundingBox.addInternalPo((int)getFarRightDown());*/
	}
	
	public boolean isBoxInside(Box3dF box)
	{
		Vect3dF[] edges = box.getEdges();

		for (int p=0; p<6; ++p)
		{
			boolean boxInFrustum = false;
			
			for (int j=0; j<8; ++j)
			{
				Plane3DF plane = planes[p];
				if (plane.classifyPointRelation(edges[j]) != Plane3DF.ISREL3D_FRONT)
				{
					boxInFrustum = true;
					break;
				}
			}
			
			if (!boxInFrustum)
				return false;
		}
		
		return true;
	}
	
}

