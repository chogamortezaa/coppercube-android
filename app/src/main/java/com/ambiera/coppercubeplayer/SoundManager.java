package com.ambiera.coppercubeplayer;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.net.Uri;

	
public class SoundManager
{
	private ArrayList<SoundRef> Sounds; 
	private ArrayList<PlayingSound> PlayingSounds; 
	
	private SoundPool soundPool;
	private HashMap<Integer, Integer> soundPoolMap;
	private int CacheFileNumber;
	
	private float GlobalVolume;
	
	private static SoundManager LastSoundManager;
	
	public SoundManager()
	{
		Sounds = new ArrayList<SoundRef>();
		PlayingSounds = new ArrayList<PlayingSound>();
		soundPool = new SoundPool(10, AudioManager.STREAM_MUSIC, 0);
		CacheFileNumber = 0;
		LastSoundManager = this;
		GlobalVolume = 1.0f;
	}
	
	static public SoundManager getLastSoundManager()
	{
		return LastSoundManager;
	}
	
	public float getGlobalVolume()
	{
		return GlobalVolume;
	}
	
	public void setGlobalVolume(float v)
	{
		GlobalVolume = v;
		if (GlobalVolume < 0.0f)
			GlobalVolume = 0.0f;
		if (GlobalVolume > 1.0f)
			GlobalVolume = 1.0f;
		
		// adjust volume of all playing sounds
				
		for (int i=0; i<PlayingSounds.size(); ++i)
		{
			PlayingSound t = PlayingSounds.get(i);
			
			float volumeToSet = t.OwnVolume * this.GlobalVolume;
			if (volumeToSet > 0.99f) // work around android bug where 1.0 gets mute again as well
				volumeToSet = 0.99f;
			
			if (t.SoundSource != null)
			{
				if (t.SoundSource.StreamedMediaPlayer != null)
				{
					t.SoundSource.StreamedMediaPlayer.setVolume(volumeToSet, volumeToSet);
				}
				else
				{
					soundPool.setVolume(t.SoundPoolStreamId, volumeToSet, volumeToSet);
				}
			}
		}
	}
	
	// pauses or unpauses all sounds
	public void pauseAllSounds(boolean bPause)
	{
		for (int i=0; i<PlayingSounds.size(); ++i)
		{
			PlayingSound t = PlayingSounds.get(i);
			
			if (t.SoundSource != null)
			{
				if (t.SoundSource.StreamedMediaPlayer != null)
				{
					if (bPause)
						t.SoundSource.StreamedMediaPlayer.pause();
					else
						t.SoundSource.StreamedMediaPlayer.start();
				}
				else
				{
					if (bPause)
						soundPool.pause(t.SoundPoolStreamId);
					else
						soundPool.resume(t.SoundPoolStreamId);
				}
			}
		}
	}
	
	public void stopAllSounds()
	{
		for (int i=0; i<PlayingSounds.size(); ++i)
		{
			PlayingSound t = PlayingSounds.get(i);
			
			if (t.SoundSource != null)
			{
				if (t.SoundSource.StreamedMediaPlayer != null)
				{
					// t.SoundSource.StreamedMediaPlayer.stop();
					// we don't call stop here, because this puts the media player in an unsusable state, and calling anything else to it then
					// will result in an error. So call 'pause' instead here and let it seek
					
					try
					{
						t.SoundSource.StreamedMediaPlayer.pause();
						//t.SoundSource.StreamedMediaPlayer.prepare();
						t.SoundSource.StreamedMediaPlayer.seekTo(0);
					}
					catch(Exception e)
					{
						Debug.print("Problem - Cannot manually reset : " + t.SoundSource.Name);
					}
				}
				else
				{
					soundPool.stop(t.SoundPoolStreamId);
				}
			}
		}
		
		PlayingSounds.clear();
	}
	
	
	public int getCountOfSoundsToLoad()
	{
		int ret = 0;
		
		for (int i=0; i<Sounds.size(); ++i)
		{
			SoundRef t = Sounds.get(i);
			if (t.Loaded == false)
				++ret;
		}
		
		return ret;
	}	
	
			
	public String getNameOfFirstErrorSound()
	{			
		for (int i=Sounds.size()-1; i>=0; --i)
		{
			SoundRef t = Sounds.get(i);
			if (t.ErrorLoading == true)
				return t.Name;
		}
		
		return "(none)";
	}
	
	
	public String getErrorOfFirstErrorSound()
	{
		for (int i=Sounds.size()-1; i>=0; --i)
		{
			SoundRef t = Sounds.get(i);
			if (t.ErrorLoading == true)
				return t.Name;
		}
		
		return "";
	}
	
	
	public boolean wasErrorLoadingSound()
	{			
		for (int i=0; i<Sounds.size(); ++i)
		{
			SoundRef t = Sounds.get(i);
			if (t.ErrorLoading == true)
				return true;
		}
		
		return false;
	}
	
	
	public boolean areAllSoundsLoaded()
	{			
		for (int i=0; i<Sounds.size(); ++i)
		{
			SoundRef t = Sounds.get(i);
			//t.checkLoadingFinished();
			if (t.Loaded == false)
				return false;
		}
		
		return true;
	}
	
	
	public SoundRef getSoundFromName(String name)
	{
		for (int i=0; i<Sounds.size(); ++i)
		{
			SoundRef t = Sounds.get(i);
			if (t.Name.equals(name))
				return t;
		}
		
		return null;
	}
	
	
	public void addSound(SoundRef t)
	{
		if (t != null)
		{
			if (getSoundFromName(t.Name) != null)
				Debug.print("ERROR! Cannot add the sound multiple times: " + t.Name);
								
			Sounds.add(t);
		}
	}
	
	
	public SoundRef getSoundFromSoundName(String name)
	{
		return getSoundFromSoundName(name, false);
	}
	
	
	public SoundRef getSoundFromSoundName(String name, boolean createIfNotFound)
	{
		if (name == null || name.equals(""))
			return null;
			
		SoundRef t = getSoundFromName(name);
		
		if (t != null)
			return t;
		
		if (createIfNotFound)
		{
			t = new SoundRef();
			t.Name = name;
			addSound(t);
			return t;
		}
		
		return null;
	}
	
	
	public SoundRef loadSoundUsingCacheFile(SoundRef sound)
	{
		FileDescriptor descr = null;
		FileInputStream inputstr = null;
		
		if (sound.CacheFileUsed == null)
		{
			try
			{			
				DataInputStream inputstream = new DataInputStream(CopperCubePlayerActivity.lastActitivy.getAssets().open(Config.DefaultAssetName));
				
				inputstream.skip(sound.fileoffset);
				
				byte[] buffer = new byte[sound.sizebytes];
				inputstream.readFully(buffer, 0, sound.sizebytes);
				inputstream.close();
				
				sound.CacheFileUsed = createCacheFile(buffer);
			}
			catch(Exception e)
			{
				Debug.print("Could not open sound file container");
			}
		}
							
		if (sound.CacheFileUsed != null)
		{
			try
			{
				inputstr = new FileInputStream(sound.CacheFileUsed);
				descr = inputstr.getFD();
			} catch(Exception e) {}
		}
		
		if (descr == null)
			return null;
			
		try
		{
			boolean useMediaPlayer = false;
			boolean isCompressedFormat = false;
			
			int extensionPos = sound.Name.lastIndexOf('.');
			if (extensionPos != -1)
			{
				String extension = sound.Name.substring(extensionPos+1);
				isCompressedFormat = (extension.equalsIgnoreCase("ogg") || extension.equalsIgnoreCase("mp3"));
			}			
			 
			useMediaPlayer = (sound.sizebytes > 100000 || (isCompressedFormat && sound.sizebytes > 50000));
			
			if (!useMediaPlayer)
			{
				sound.SoundPoolStringId = soundPool.load(descr, 0, sound.sizebytes, 1);
				sound.Loaded = true;
			}
			else
			{
				sound.StreamedMediaPlayer = MediaPlayer.create(CopperCubePlayerActivity.lastActitivy, Uri.fromFile(sound.CacheFileUsed));
				sound.Loaded = true;
			}
		}
		catch(Exception e)
		{
			Debug.print("Could not load sound" + sound.Name + " e:" + e);
		}
		
		try
		{
			if (inputstr != null)
				inputstr.close();
		} catch(Exception e) {}
		
		if (sound.Loaded)
			Debug.print("Loaded sound " + sound.Name + " id:" + sound.SoundPoolStringId);		
		
		return sound;
	}
	
	
	public SoundRef loadSoundDirectlyFromSource(SoundRef sound)
	{
		// this usually doesn't work, because SoundPool has a bug, not being able to load from the assets directory
		
		FileDescriptor descr = null;
		
		try
		{
			AssetFileDescriptor adescr = CopperCubePlayerActivity.lastActitivy.getAssets().openFd(Config.DefaultAssetName);		
			FileInputStream fis = new FileInputStream(adescr.getFileDescriptor());
			descr = fis.getFD();
		}
		catch(Exception e)
		{
			Debug.print("Could not open sound file container");
		}
		
		if (descr == null)
			return null;
			
		try
		{
			sound.SoundPoolStringId = soundPool.load(descr, sound.fileoffset, sound.sizebytes, 1);
			sound.Loaded = true;
		}
		catch(Exception e)
		{
			Debug.print("Could not load sound" + sound.Name);
		}
				
		if (sound.Loaded)
			Debug.print("Loaded sound " + sound.Name + " id:" + sound.SoundPoolStringId);		
		
		return sound;
	}
	
	
	
	public SoundRef loadSound(SoundRef sound)
	{
		//return loadSoundDirectlyFromSource(sound); // <- this is buggy in Android. Argl.
		return loadSoundUsingCacheFile(sound);
	}
	
	
	
	public SoundRef loadSound(String name, int fileoffset, int sizebytes)
	{
		SoundRef sound = getSoundFromSoundName(name, true);
		
		sound.fileoffset = fileoffset;
		sound.sizebytes = sizebytes;
		
		loadSound(sound);
		
		return sound;
	}
	
	
	public PlayingSound play2D(SoundRef s, boolean looped)
	{
		return play2D(s, looped, 1.0f);
	}
	
	
	public PlayingSound play2D(SoundRef s, boolean looped, float volume)
	{
		if (s == null)
			return null;
				
		if (!s.Loaded)
			return null;
		
		// fix android bug: if the volume == 1.0, then it is mute as well
		if (Core.equals(volume, 1.0f))
			volume = 0.99f;
		
		// clear up existing playing sounds with this id. In Android, 
		// we don't know if the sound has finished playing, so we just assume this here.
		
		for (int i=0; i<PlayingSounds.size(); )
		{
			PlayingSound t = PlayingSounds.get(i);
			
			if (t.SoundSource == s)
			{
				PlayingSounds.remove(i);
			}
			else
				++i;
		}
		
		// start playing
			
		PlayingSound ps = new PlayingSound();
		ps.OwnVolume = volume;
		ps.SoundSource = s;
		
		if (s.StreamedMediaPlayer != null)
		{
			// use media player to play
			
			s.StreamedMediaPlayer.setLooping(looped); 
			s.StreamedMediaPlayer.setVolume(volume, volume);	
			s.StreamedMediaPlayer.seekTo(0); // ensure we are playing it from the start
			s.StreamedMediaPlayer.start();
			
			PlayingSounds.add(ps);
		}
		else
		{
			// use pool to play
		
			int streamid = soundPool.play(s.SoundPoolStringId, volume, volume, 1, looped ? -1 : 0, 1f);
			
			if (streamid == 0)
			{
				// failed. try with reload. or with music stream. or wait until loading has been finished.			
				return null;
			}
			
			if (streamid != 0)
			{
				ps.SoundPoolStreamId = streamid; 
				PlayingSounds.add(ps);
			}
		}
				
		return ps;
	}
	
	
	public void stopSound(SoundRef s)
	{
		if (s == null)
			return;
		
		for (int i=0; i<PlayingSounds.size(); ++i)
		{
			PlayingSound t = PlayingSounds.get(i);
			
			if (t.SoundSource == s)
			{
				PlayingSounds.remove(i);
				
				if (t.SoundSource.StreamedMediaPlayer != null)
				{
					// t.SoundSource.StreamedMediaPlayer.stop();
					// we don't call stop here, because this puts the media player in an unsusable state, and calling anything else to it then
					// will result in an error. So call 'pause' instead here and let it seek
					
					try
					{
						t.SoundSource.StreamedMediaPlayer.pause();
						//t.SoundSource.StreamedMediaPlayer.prepare();
						t.SoundSource.StreamedMediaPlayer.seekTo(0);
					}
					catch(Exception e)
					{
						Debug.print("Problem - Cannot manually reset : " + t.SoundSource.Name);
					}
				}
				else
				{
					soundPool.stop(t.SoundPoolStreamId);
				}
				
				return;
			}
		}
	}
	
	
	private File createCacheFile(byte[] data)
	{
		File cacheFile = null;
		
		try
		{
			++CacheFileNumber;
			
			File outputDir = CopperCubePlayerActivity.lastActitivy.getExternalCacheDir(); //getCacheDir();			
			//cacheFile = File.createTempFile("CopperCube", ".sndtmp", outputDir);
			cacheFile = new File(outputDir, "ccbsound" + CacheFileNumber + ".tmpsnd");
			
			if (cacheFile.createNewFile() == false)
			{
				cacheFile.delete();
				cacheFile.createNewFile();
			}
			
			FileOutputStream fileOutputStream = new FileOutputStream(cacheFile);
			fileOutputStream.write(data, 0, data.length);
		
			fileOutputStream.close();
		}
		catch(Exception e)
		{
			Debug.print("Error caching sound cache file " + e);
		}
		
		return cacheFile;
	}
	
	
	void setVolume(PlayingSound s, float v)
	{
		if (s == null)
			return;
		
		if (s.SoundSource == null)
			return;
		
		
		if (s.SoundSource.StreamedMediaPlayer != null)
		{
			s.SoundSource.StreamedMediaPlayer.setVolume(v,  v);
		}
		else
		{
			if (soundPool != null)
				soundPool.setVolume(s.SoundPoolStreamId, v, v);
		}
	}
	
}

