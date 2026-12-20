package com.ambiera.coppercubeplayer;
    public class Material
	{
		public static final int EMT_SOLID								= 0;
		public static final int EMT_SOLID_2_LAYER						= 1;
		public static final int EMT_LIGHTMAP							= 2;
		public static final int EMT_LIGHTMAP_ADD						= 3;
		public static final int EMT_LIGHTMAP_M2							= 4;
		public static final int EMT_LIGHTMAP_M4							= 5;
		public static final int EMT_LIGHTMAP_LIGHTING					= 6;
		public static final int EMT_LIGHTMAP_LIGHTING_M2				= 7;
		public static final int EMT_LIGHTMAP_LIGHTING_M4				= 8;
		public static final int EMT_DETAIL_MAP							= 9;
		public static final int EMT_SPHERE_MAP							= 10;
		public static final int EMT_REFLECTION_2_LAYER					= 11;
		public static final int EMT_TRANSPARENT_ADD_COLOR				= 12;
		public static final int EMT_TRANSPARENT_ALPHA_CHANNEL			= 13;
		public static final int EMT_TRANSPARENT_ALPHA_CHANNEL_REF		= 14;
		public static final int EMT_TRANSPARENT_VERTEX_ALPHA			= 15;
		public static final int EMT_TRANSPARENT_REFLECTION_2_LAYER		= 16;
		public static final int EMT_NORMAL_MAP_SOLID					= 17;
		public static final int EMT_NORMAL_MAP_TRANSPARENT_ADD_COLOR	= 18;
		public static final int EMT_NORMAL_MAP_TRANSPARENT_VERTEX_ALPHA	= 19;
		public static final int EMT_PARALLAX_MAP_SOLID					= 20;
		public static final int EMT_PARALLAX_MAP_TRANSPARENT_ADD_COLOR	= 21;
		public static final int EMT_PARALLAX_MAP_TRANSPARENT_VERTEX_ALPHA= 22;
		public static final int EMT_ONETEXTURE_BLEND					= 23;
		public static final int EMT_TRANSPARENT_ALPHA_CHANNEL_AND_VERTEX_ALPHA	= 24;
		public static final int EMT_SOLID_VERTEX_ALPHA_TWO_TEXTURE_BLEND	= 25;
		public static final int EMT_TRANSPARENT_ALPHA_CHANNEL_REF_MOVING_GRASS = 26;
		public static final int EMT_COUNT								= 27;
		
	
	
		public int Type;
		
		public FlaceTexture Tex1;
		public FlaceTexture Tex2;
		public boolean ZWriteEnabled = true;
		
		public boolean ClampTexture1;
		public boolean Lighting;
		
		public boolean Backfaceculling = true;
		
		
		public Material()
		{
		}
		
		public void setFrom(Material mat)
		{
			if (mat == null)
				return;
				
			Type = mat.Type;
			Tex1 = mat.Tex1;
			Tex2 = mat.Tex2;
			ClampTexture1 = mat.ClampTexture1;
			Lighting = mat.Lighting;
			Backfaceculling = mat.Backfaceculling;
			ZWriteEnabled = mat.ZWriteEnabled; 
		}
		
		public Material clone()
		{
			Material mat = new Material();
			
			mat.Type = Type;
			mat.Tex1 = Tex1;
			mat.Tex2 = Tex2;
			mat.ClampTexture1 = ClampTexture1;
			mat.Lighting = Lighting;
			mat.Backfaceculling = Backfaceculling;
			mat.ZWriteEnabled = ZWriteEnabled;
			
			return mat;
		}
		
		public boolean isLightmap()
		{
			return Type >= EMT_LIGHTMAP &&
			       Type <= EMT_LIGHTMAP_LIGHTING_M4;
		}
		
		public boolean doesNotUseDepthMap()
		{
			return  Type == EMT_TRANSPARENT_ADD_COLOR ||
					Type == EMT_TRANSPARENT_ALPHA_CHANNEL ||
			        Type == EMT_TRANSPARENT_REFLECTION_2_LAYER;
		}
		
		public boolean isTransparent()
		{
			return  Type == EMT_TRANSPARENT_ADD_COLOR ||
					Type == EMT_TRANSPARENT_ALPHA_CHANNEL ||
			        Type == EMT_TRANSPARENT_REFLECTION_2_LAYER ||
			        Type == EMT_TRANSPARENT_ALPHA_CHANNEL_REF;
		}
    }
    
