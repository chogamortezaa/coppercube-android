package com.ambiera.coppercubeplayer;

import java.io.IOException;
import java.io.InputStream;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
	
public class FlaceTexture 
{
	public String Name;
	
	public byte[] DirectDataSource;
	public Bitmap Bmp;
	public int loadedOpenGLBitmapID;
	public int usedInstanceId;
	
	public boolean Loaded = false;
	public boolean ErrorLoading = false;
	public boolean IsEmbedded = false;
	public boolean IsFor2DBitmapRendering = false;
	public String ErrorString;
	
	public int CachedWidth = 0; // used if the texture was created from a 2d canvas
	public int CachedHeight = 0; // used if the texture was created from a 2d canvas 
	
	public int OriginalWidth = 0; // original with of the texture, before scaling up to power of two
	public int OriginalHeight = 0; // original with of the texture, before scaling up to power of two
	
	public int ReadOffsetStart = 0;
	public int BytesSize = 0;
	
	public int RTTFBOId = 0;
			
	public FlaceTexture()
	{
	}
	
	public void startLoadingFromDirectDataSource()
	{			
		ErrorLoading = false;
		try
		{
			BitmapFactory.Options opts = new BitmapFactory.Options();
			opts.inScaled = false;
				    
			Bmp = BitmapFactory.decodeByteArray(DirectDataSource, 0, DirectDataSource.length, opts);
			
			// flip vertically
		    //  Matrix flip = new Matrix();
		    //  flip.postScale(1f, -1f);
		    			
		 	//Bmp = Bitmap.createBitmap(tmp, 0, 0, tmp.getWidth(), tmp.getHeight(), flip, true);
		    //tmp.recycle();
		}
		catch(Throwable e)
		{
			ErrorLoading = true; 
			Debug.print("Error loading texture " + Name);
		}
		
		if (Bmp != null)
		{
			OriginalWidth = Bmp.getWidth();
			OriginalHeight = Bmp.getHeight();
		}
		
		DirectDataSource = null;
	}
	
	public int getWidth()
	{				
		if (OriginalWidth != 0)
			return OriginalWidth;
		
		return CachedWidth;
	}
	
	public int getHeight()
	{
		if (OriginalHeight != 0)
			return OriginalHeight;
		
		return CachedHeight;
	}
	
	public String getShortName()
	{
		int pos = Math.max(Name.lastIndexOf('/'), Name.lastIndexOf('\\'));
		String shortened;
		
		if (pos != -1)
		{
			shortened = Name.substring(pos+1);
		}
		else
			shortened = Name;
		
		final int maxLen = 20;
		if (shortened.length() > maxLen)
		{
			shortened = "~" + shortened.substring(shortened.length() - maxLen);
		}
		
		return shortened;
	}
}

