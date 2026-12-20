package com.ambiera.coppercubeplayer;
	
    public class Light 
	{	
		public Vect3dF position; 
		public ColorF color;
		
		public float attenuation;
		public float radius;
		
		public Vect3dF Direction = null;
		public Boolean IsDirectional = false;
		
		public Light clone()
		{
			Light l = new Light();
			
			if (l.position != null)
				l.position = position.clone();
				
			l.color = color;
			l.attenuation = attenuation;
			l.radius = radius;
			
			l.IsDirectional = IsDirectional;
			l.Direction = Direction != null ? this.Direction.clone() : null;
			
			return l;
		}
    }
    
