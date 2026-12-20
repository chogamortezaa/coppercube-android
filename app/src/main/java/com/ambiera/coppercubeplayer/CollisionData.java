package com.ambiera.coppercubeplayer;
    public class CollisionData 
	{
		public Vect3dF eRadius;	
		public Vect3dF R3Velocity;	
		public Vect3dF R3Position;	
		public Vect3dF velocity;	
		public Vect3dF normalizedVelocity;	
		public Vect3dF basePoint;	
		
		public boolean foundCollision;
		public double nearestDistance;
		
		public Vect3dF intersectionPoint;	
		public Triangle3d intersectionTriangle;	
		public int triangleHits;
		public double slidingSpeed;
		
		public TriangleSelector selector;		
    }
    
