package com.ambiera.coppercubeplayer;

import java.util.ArrayList;
	
	
public class TextureManager
{
	private ArrayList<FlaceTexture> Textures; // texure
	
	
	public TextureManager()
	{
		Textures = new ArrayList<FlaceTexture>();
	}
	
	public int getTextureCount()
	{
		return Textures.size();
	}
	
	public FlaceTexture getTextureByIndex(int idx)
	{
		return Textures.get(idx);
	}
	
	
	public int getCountOfTexturesToLoad()
	{
		int ret = 0;
		
		for (int i=0; i<Textures.size(); ++i)
		{
			FlaceTexture t = Textures.get(i);
			if (t.Loaded == false)
				++ret;
		}
		
		return ret;
	}
	
	
	public String getErrorOfFirstErrorTexture()
	{
		for (int i=Textures.size()-1; i>=0; --i)
		{
			FlaceTexture t = Textures.get(i);
			if (t.ErrorLoading == true)
				return t.ErrorString;
		}
		
		return "";
	}
	
	public String getNameOfFirstErrorTexture()
	{			
		for (int i=Textures.size()-1; i>=0; --i)
		{
			FlaceTexture t = Textures.get(i);
			if (t.ErrorLoading == true)
				return t.Name;
		}
		
		return "(none)";
	}
	
	
	public boolean wasErrorLoadingTexture()
	{			
		for (int i=0; i<Textures.size(); ++i)
		{
			FlaceTexture t = Textures.get(i);
			if (t.ErrorLoading == true)
				return true;
		}
		
		return false;
	}
	
	public boolean areAllTexturesLoaded()
	{			
		for (int i=0; i<Textures.size(); ++i)
		{
			FlaceTexture t = Textures.get(i);
			if (t.Loaded == false)
				return false;
		}
		
		return true;
	}
	
	public FlaceTexture getTextureFromName(String name)
	{
		for (int i=0; i<Textures.size(); ++i)
		{
			FlaceTexture t = Textures.get(i);
			if (t.Name.equals(name))
				return t;
		}
		
		return null;
	}
	
	
	public void addTexture(FlaceTexture t)
	{
		if (t != null)
		{
			if (getTextureFromName(t.Name) != null)
				Debug.print("ERROR! Cannot add the texture multiple times: " + t.Name);
				
			Textures.add(t);
		}
	}
	
	
	public FlaceTexture getTextureFromTextureReference(String name, boolean createIfNotFound)
	{
		if (name == null || name == "")
			return null;
			
		FlaceTexture t = getTextureFromName(name);
		
		if (t != null)
			return t;
		
		if (createIfNotFound)
		{
			t = new FlaceTexture();
			t.Name = name;
			addTexture(t);
			return t;
		}
		
		return null;
	}
}

