package com.ambiera.coppercubeplayer;

import java.io.File;

import android.media.MediaPlayer;
	
public class SoundRef 
{
	public String Name;

	public byte[] DirectDataSource;
	
	public MediaPlayer StreamedMediaPlayer;
	
	public File CacheFileUsed = null;
	
	public boolean Loaded = false;
	public boolean ErrorLoading = false;
	public int SoundPoolStringId = -1;
	
	public int fileoffset = 0;
	public int sizebytes = 0;
			
	public SoundRef()
	{
	}
	
}

