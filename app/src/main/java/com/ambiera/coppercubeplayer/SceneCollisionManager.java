package com.ambiera.coppercubeplayer;

import java.util.ArrayList;

public class SceneCollisionManager 
{
	public static Vect3dF get3DPositionFrom2DPosition(Renderer r, double x, double y)
	{
		if (r == null)
			return null;
			
		Matrix4 proj = r.getProjection();
		Matrix4 view = r.getView();
		
		if (proj == null || view == null)
			return null;
		
		Matrix4 viewProjection = proj.multiply(view);
		ViewFrustrum frustrum = new ViewFrustrum();
		frustrum.setFrom(viewProjection); // calculate view frustum planes
		
		Vect3dF farLeftUp = frustrum.getFarLeftUp();
		Vect3dF lefttoright = frustrum.getFarRightUp().substract(farLeftUp);
		Vect3dF uptodown = frustrum.getFarLeftDown().substract(farLeftUp);

		int w = r.getViewWidth();
		int h = r.getViewHeight();

		double dx = x / w;
		double dy = y / h;

		Vect3dF ret = farLeftUp.add(lefttoright.multiplyWithScal((float)dx)).add(uptodown.multiplyWithScal((float)dy)); 
		return ret;
	}
	
	
	private static final double FLT_MAX = 99999999.9f; //double.MAX_VALUE; //3.402823466e+38F;
	
	public static Vect3dF getCollisionPointOfWorldWithLine(TriangleSelector selector, Vect3dF start, Vect3dF end, boolean bIgnoreBackFaces, boolean ignoreInvisibleItems)
	{
		if (selector == null || start == null || end == null)
			return null;
			
		Box3dF box = new Box3dF();
		box.resetByVector(start);
		box.addInternalPointByVector(end);
		
		ArrayList<Triangle3d> triangles = new ArrayList<Triangle3d>();
		
		selector.getTrianglesInBox(box, null, triangles, ignoreInvisibleItems);

		Vect3dF linevect = end.substract(start);
		linevect.normalize();
		
		Vect3dF intersection;
		double nearest = FLT_MAX;
		double raylength = end.substract(start).getLengthSQ();

		double minX = Math.min(start.X, end.X);
		double maxX = Math.max(start.X, end.X);
		double minY = Math.min(start.Y, end.Y);
		double maxY = Math.max(start.Y, end.Y);
		double minZ = Math.min(start.Z, end.Z);
		double maxZ = Math.max(start.Z, end.Z);
		
		Vect3dF returnPoint = null;

		for (int i=0; i<triangles.size(); ++i)
		{
			Triangle3d triangle = triangles.get(i);

			if (bIgnoreBackFaces && !triangle.isFrontFacing(linevect))
				continue;

			if(minX > triangle.pointA.X && minX > triangle.pointB.X && minX > triangle.pointC.X)
				continue;
			if(maxX < triangle.pointA.X && maxX < triangle.pointB.X && maxX < triangle.pointC.X)
				continue;
			if(minY > triangle.pointA.Y && minY > triangle.pointB.Y && minY > triangle.pointC.Y)
				continue;
			if(maxY < triangle.pointA.Y && maxY < triangle.pointB.Y && maxY < triangle.pointC.Y)
				continue;
			if(minZ > triangle.pointA.Z && minZ > triangle.pointB.Z && minZ > triangle.pointC.Z)
				continue;
			if(maxZ < triangle.pointA.Z && maxZ < triangle.pointB.Z && maxZ < triangle.pointC.Z)
				continue;

			if(start.getDistanceFromSQ(triangle.pointA) >= nearest &&
				start.getDistanceFromSQ(triangle.pointB) >= nearest &&
				start.getDistanceFromSQ(triangle.pointC) >= nearest)
				continue;

			intersection = triangle.getIntersectionWithLine(start, linevect);
			if (intersection != null)
			{
				double tmp = intersection.getDistanceFromSQ(start);
				double tmp2 = intersection.getDistanceFromSQ(end);

				if (tmp < raylength && tmp2 < raylength && tmp < nearest)
				{
					nearest = tmp;
					//outTriangle = triangle;
					returnPoint = intersection;
				}
			}
		}

		return returnPoint;
	}
	
	public static Vect3dF getCollisionResultPosition(TriangleSelector selector,Vect3dF position,Vect3dF radius,Vect3dF velocity,Triangle3d triout,FloatRef outFalling,double slidingSpeed,Vect3dF gravity)	
	{
		if (selector == null || radius.X == 0 || radius.Y == 0 || radius.Z == 0)
			return position;
			
		// now collide ellipsoid with world
		
		CollisionData colData = new CollisionData();
		colData.R3Position = position.clone();
		colData.R3Velocity = velocity.clone();
		colData.eRadius = radius.clone();
		colData.nearestDistance = FLT_MAX;
		colData.selector = selector;
		colData.slidingSpeed = slidingSpeed;
		colData.triangleHits = 0;
		colData.intersectionPoint = new Vect3dF();
		
		Vect3dF eSpacePosition = colData.R3Position.divideThroughVect(colData.eRadius);
		Vect3dF eSpaceVelocity = colData.R3Velocity.divideThroughVect(colData.eRadius);
		
		// iterate until we have our final position
		
		Vect3dF finalPos = collideWithWorld(0, colData, eSpacePosition, eSpaceVelocity);
		outFalling.N = 0;
		
		// add gravity
		
		if (!gravity.equalsZero())
		{
			colData.R3Position = finalPos.multiplyWithVect(colData.eRadius);
			colData.R3Velocity = gravity.clone();
			colData.triangleHits = 0;

			eSpaceVelocity = gravity.divideThroughVect(colData.eRadius);

			finalPos = collideWithWorld(0, colData,	finalPos, eSpaceVelocity);

			outFalling.N = (colData.triangleHits == 0) ? 1 : 0;
			
			if (outFalling.N < 0.5 && colData.intersectionTriangle != null)
			{
				// collision thinks we are not falling because we collided with a poly.
				// now test if that poly has its normal vector up, so this is right.
				Vect3dF normal = colData.intersectionTriangle.getNormal();
				normal.normalize();
				if  (!(Math.abs(normal.Y) > Math.abs(normal.X) &&
					  Math.abs(normal.Y) > Math.abs(normal.Z)))
				{
					outFalling.N = 1.0f;
				}
			}
		}
		
		if (colData.triangleHits > 0 && colData != null && colData.intersectionTriangle != null && triout != null)
		{
			// note: be careful to keep the reference and only overwrite the points
			//instead of this triout = colData.intersectionTriangle; we do this:			
			triout.pointA = colData.intersectionTriangle.pointA.clone();
			triout.pointB = colData.intersectionTriangle.pointB.clone();
			triout.pointC = colData.intersectionTriangle.pointC.clone();
			
			triout.pointA.multiplyThisWithVect(colData.eRadius);
			triout.pointB.multiplyThisWithVect(colData.eRadius);
			triout.pointC.multiplyThisWithVect(colData.eRadius);
		}

		finalPos.multiplyThisWithVect(colData.eRadius);
		return finalPos;
	}		
	
	
	private static Vect3dF collideWithWorld(int recursionDepth,CollisionData colData,Vect3dF pos,Vect3dF vel)	
	{
		double veryCloseDistance = colData.slidingSpeed;

		// original code:
		//if (recursionDepth > 5)
		//	return pos.clone();
		
		// new, sloppy collision detection, preventing getting stuck:
		if (recursionDepth > 5)
		{
			Vect3dF velshort = vel.clone();
			velshort.setLength((float)veryCloseDistance);
			return pos.add(velshort); 
		}
			
		colData.velocity = vel.clone();
		colData.normalizedVelocity = vel.clone();
		colData.normalizedVelocity.normalize();
		colData.basePoint = pos.clone();
		colData.foundCollision = false;
		colData.nearestDistance = FLT_MAX;
		
		//------------------ collide with world

		// get all triangles with which we might collide
		Box3dF box = new Box3dF();
		box.resetByVector(colData.R3Position);
		box.addInternalPointByVector(colData.R3Position.add(colData.R3Velocity));
		box.MinEdge.substractFromThis(colData.eRadius);
		box.MaxEdge.addToThis(colData.eRadius);

		ArrayList<Triangle3d> triangles = new ArrayList<Triangle3d>();
		
		Matrix4 scaleMatrix = new Matrix4();
		scaleMatrix.setScaleXYZ(1.0f / colData.eRadius.X, 1.0f / colData.eRadius.Y, 1.0f / colData.eRadius.Z);

		colData.selector.getTrianglesInBox(box, scaleMatrix, triangles, false);

		for (int i=0; i<triangles.size(); ++i)
			testTriangleIntersection(colData, triangles.get(i));

		//---------------- end collide with world

		if (!colData.foundCollision)
			return pos.add(vel);

		// original destination point
		Vect3dF destinationPoint = pos.add(vel);
		Vect3dF newBasePoint = pos.clone();

		// only update if we are not already very close
		// and if so only move very close to intersection, not to the
		// exact point
		if (colData.nearestDistance >= veryCloseDistance)
		{
			Vect3dF v = vel.clone();
			v.setLength( (float)(colData.nearestDistance - veryCloseDistance) );
			newBasePoint = colData.basePoint.add(v);

			v.normalize();
			colData.intersectionPoint.substractFromThis(v.multiplyWithScal((float)veryCloseDistance));
		}

		// calculate sliding plane

		Vect3dF slidePlaneOrigin = colData.intersectionPoint.clone();
		Vect3dF slidePlaneNormal = newBasePoint.substract(colData.intersectionPoint);
		slidePlaneNormal.normalize();
		Plane3DF slidingPlane = new Plane3DF();
		slidingPlane.setPlane(slidePlaneOrigin, slidePlaneNormal);

		Vect3dF newDestinationPoint =
			destinationPoint.substract(slidePlaneNormal.multiplyWithScal(slidingPlane.getDistanceTo(destinationPoint)));

		// generate slide vector

		Vect3dF newVelocityVector = newDestinationPoint.substract(colData.intersectionPoint);

		if (newVelocityVector.getLength() < veryCloseDistance)
			return newBasePoint;

		return collideWithWorld(recursionDepth+1, colData, newBasePoint, newVelocityVector);
	}
	
	
	private static void testTriangleIntersection(CollisionData colData,Triangle3d triangle)
	{
		Plane3DF trianglePlane = triangle.getPlane();

		// only check front facing polygons
		if ( !trianglePlane.isFrontFacing(colData.normalizedVelocity) )
			return;

		// get interval of plane intersection

		double t1;
		double t0;
		boolean embeddedInPlane = false;
		double f;

		// calculate signed distance from sphere position to triangle plane
		double signedDistToTrianglePlane = trianglePlane.getDistanceTo(colData.basePoint);

		double normalDotVelocity = trianglePlane.Normal.dotProduct(colData.velocity);

		if ( Core.iszero ( (float)normalDotVelocity ) )
		{
			// sphere is traveling parallel to plane

			if (Math.abs(signedDistToTrianglePlane) >= 1.0)
				return; // no collision possible
			else
			{
				// sphere is embedded in plane
				embeddedInPlane = true;
				t0 = 0.0f;
				t1 = 1.0f;
			}
		}
		else
		{
			normalDotVelocity = 1.0f / normalDotVelocity;

			// N.D is not 0. Calculate intersection interval
			t0 = (-1.0f - signedDistToTrianglePlane) * normalDotVelocity;
			t1 = (1.0f - signedDistToTrianglePlane) * normalDotVelocity;

			// Swap so t0 < t1
			if (t0 > t1) 
			{ 
				double tmp = t1; 
				t1 = t0; 
				t0 = tmp;	
			}

			// check if at least one value is within the range
			if (t0 > 1.0 || t1 < 0.0)
				return; // both t values are outside 1 and 0, no collision possible

			// clamp to 0 and 1
			t0 = Core.clamp ( t0, 0.0f, 1.0f );
			t1 = Core.clamp ( t1, 0.0f, 1.0f );
		}

		// at this point we have t0 and t1, if there is any intersection, it
		// is between this interval
		Vect3dF collisionPoint = new Vect3dF();
		boolean foundCollision = false;
		double t = 1.0f;

		// first check the easy case: Collision within the triangle;
		// if this happens, it must be at t0 and this is when the sphere
		// rests on the front side of the triangle plane. This can only happen
		// if the sphere is not embedded in the triangle plane.

		if (!embeddedInPlane)
		{
			Vect3dF planeIntersectionPoint = 
				(colData.basePoint.substract(trianglePlane.Normal)).add(colData.velocity.multiplyWithScal((float)t0));

			if (triangle.isPointInsideFast(planeIntersectionPoint))
			{
				foundCollision = true;
				t = t0;
				collisionPoint = planeIntersectionPoint.clone();
			}
		}

		// if we havent found a collision already we will have to sweep
		// the sphere against points and edges of the triangle. Note: A
		// collision inside the triangle will always happen before a
		// vertex or edge collision.

		if (!foundCollision)
		{
			Vect3dF velocity = colData.velocity.clone();
			Vect3dF base = colData.basePoint.clone();

			double velocitySqaredLength = velocity.getLengthSQ();
			double a;
			double b;
			double c;
			FloatRef newTObj = new FloatRef();
			newTObj.N = 0;

			// for each edge or vertex a quadratic equation has to be solved:
			// a*t^2 + b*t + c = 0. We calculate a,b, and c for each test.

			// check against points
			a = velocitySqaredLength;

			// p1
			b = 2.0f * (velocity.dotProduct(base.substract(triangle.pointA)));
			c = (triangle.pointA.substract(base)).getLengthSQ() - 1.0f;
			if (getLowestRoot(a,b,c,t, newTObj))
			{
				t = newTObj.N;
				foundCollision = true;
				collisionPoint = triangle.pointA.clone();
			}

			// p2
			if (!foundCollision)
			{
				b = 2.0f * (velocity.dotProduct(base.substract(triangle.pointB)));
				c = (triangle.pointB.substract(base)).getLengthSQ() - 1.0f;
				if (getLowestRoot(a,b,c,t, newTObj))
				{
					t = newTObj.N;
					foundCollision = true;
					collisionPoint = triangle.pointB.clone();
				}
			}

			// p3
			if (!foundCollision)
			{
				b = 2.0f * (velocity.dotProduct(base.substract(triangle.pointC)));
				c = (triangle.pointC.substract(base)).getLengthSQ() - 1.0f;
				if (getLowestRoot(a,b,c,t, newTObj))
				{
					t = newTObj.N;
					foundCollision = true;
					collisionPoint = triangle.pointC.clone();
				}
			}

			// check against edges:

			// p1 --- p2
			Vect3dF edge = triangle.pointB.substract(triangle.pointA);
			Vect3dF baseToVertex = triangle.pointA.substract(base);
			double edgeSqaredLength = edge.getLengthSQ();
			double edgeDotVelocity = edge.dotProduct(velocity);
			double edgeDotBaseToVertex = edge.dotProduct(baseToVertex);

			// calculate parameters for equation
			a = edgeSqaredLength* -velocitySqaredLength +
				edgeDotVelocity*edgeDotVelocity;
			b = edgeSqaredLength* (2.0f *velocity.dotProduct(baseToVertex)) -
				2.0f*edgeDotVelocity*edgeDotBaseToVertex;
			c = edgeSqaredLength* (1.0f -baseToVertex.getLengthSQ()) +
				edgeDotBaseToVertex*edgeDotBaseToVertex;

			// does the swept sphere collide against infinite edge?
			if (getLowestRoot(a,b,c,t, newTObj))
			{
				f = (edgeDotVelocity * newTObj.N - edgeDotBaseToVertex) / edgeSqaredLength;
				if (f >=0.0 && f <= 1.0)
				{
					// intersection took place within segment
					t = newTObj.N;
					foundCollision = true;
					collisionPoint = triangle.pointA.add(edge.multiplyWithScal((float)f));
				}
			}

			// p2 --- p3
			edge = triangle.pointC.substract(triangle.pointB);
			baseToVertex = triangle.pointB.substract(base);
			edgeSqaredLength = edge.getLengthSQ();
			edgeDotVelocity = edge.dotProduct(velocity);
			edgeDotBaseToVertex = edge.dotProduct(baseToVertex);

			// calculate parameters for equation
			a = edgeSqaredLength* -velocitySqaredLength +
				edgeDotVelocity*edgeDotVelocity;
			b = edgeSqaredLength* (2.0f*velocity.dotProduct(baseToVertex)) -
				2.0f*edgeDotVelocity*edgeDotBaseToVertex;
			c = edgeSqaredLength* (1.0f-baseToVertex.getLengthSQ()) +
				edgeDotBaseToVertex*edgeDotBaseToVertex;

			// does the swept sphere collide against infinite edge?
			if (getLowestRoot(a,b,c,t,newTObj))
			{
				f = (edgeDotVelocity*newTObj.N-edgeDotBaseToVertex) / edgeSqaredLength;
				if (f >=0.0 && f <= 1.0)
				{
					// intersection took place within segment
					t = newTObj.N;
					foundCollision = true;
					collisionPoint = triangle.pointB.add(edge.multiplyWithScal((float)f));
				}
			}


			// p3 --- p1
			edge = triangle.pointA.substract(triangle.pointC);
			baseToVertex = triangle.pointC.substract(base);
			edgeSqaredLength = edge.getLengthSQ();
			edgeDotVelocity = edge.dotProduct(velocity);
			edgeDotBaseToVertex = edge.dotProduct(baseToVertex);

			// calculate parameters for equation
			a = edgeSqaredLength* -velocitySqaredLength +
				edgeDotVelocity*edgeDotVelocity;
			b = edgeSqaredLength* (2.0f*velocity.dotProduct(baseToVertex)) -
				2.0f*edgeDotVelocity*edgeDotBaseToVertex;
			c = edgeSqaredLength* (1.0f-baseToVertex.getLengthSQ()) +
				edgeDotBaseToVertex*edgeDotBaseToVertex;

			// does the swept sphere collide against infinite edge?
			if (getLowestRoot(a,b,c,t,newTObj))
			{
				f = (edgeDotVelocity*newTObj.N-edgeDotBaseToVertex) / edgeSqaredLength;
				if (f >=0.0 && f <= 1.0)
				{
					// intersection took place within segment
					t = newTObj.N;
					foundCollision = true;
					collisionPoint = triangle.pointC.add(edge.multiplyWithScal((float)f));
				}
			}
		}// end no collision found

		// set result:  
		if (foundCollision)
		{
			// distance to collision is t
			double distToCollision = t*colData.velocity.getLength();

			// does this triangle qualify for closest hit?
			if (!colData.foundCollision ||
				distToCollision	< colData.nearestDistance)
			{
				colData.nearestDistance = distToCollision;
				colData.intersectionPoint = collisionPoint.clone();
				colData.foundCollision = true;
				colData.intersectionTriangle = triangle;
				++colData.triangleHits;
			}

		}// end found collision 
	} 
	
	
	
	//
	private static boolean getLowestRoot(double a,double b,double c,double maxR,FloatRef outRoot)
	{
		// check if solution exists
		double determinant = b*b - (4.0f*a*c);
		
		// if determinant is negative, no solution
		if (determinant < 0.0) return false;

		// calculate two roots: (if det==0 then x1==x2
		// but lets disregard that slight optimization)
		// burningwater: sqrt( 0) is an illegal operation.... smth should be done...

		double sqrtD = (double)Math.sqrt(determinant);

		double r1 = (-b - sqrtD) / (2*a);
		double r2 = (-b + sqrtD) / (2*a);

		// sort so x1 <= x2
		if (r1 > r2) 
		{ 
			double tmp=r2; 
			r2=r1; 
			r1=tmp; 
		}

		// get lowest root
		if (r1 > 0 && r1 < maxR)
		{
			outRoot.N = r1;
			return true;
		}

		// its possible that we want x2, this can happen if x1 < 0
		if (r2 > 0 && r2 < maxR)
		{
			outRoot.N = r2;
			return true;
		}

		return false;
	}
	
}

