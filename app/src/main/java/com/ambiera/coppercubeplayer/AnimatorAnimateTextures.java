package com.ambiera.coppercubeplayer;

import java.util.ArrayList;

	
public class AnimatorAnimateTextures extends Animator
{
	private static final int ETCT_CHANGE_ALL = 0;
	private static final int ETCT_CHANGE_WITH_INDEX = 1;
	
	public ArrayList<FlaceTexture> Textures; // Textures
	
	public boolean Loop;
	public int TimePerFrame;
	public int TextureChangeType;
	public int TextureIndexToChange;
	
	private int MyStartTime;
		
	public AnimatorAnimateTextures()
	{		
		MyStartTime = 0;
	}
	
	public Animator createClone(SceneNode node, SceneManager newManager, int oldNodeId, int newNodeId)
	{
		AnimatorAnimateTextures a = new AnimatorAnimateTextures();
		a.Textures = Textures;
		a.Loop = Loop;
		a.TimePerFrame = TimePerFrame;
		a.TextureChangeType = TextureChangeType;
		a.TextureIndexToChange = TextureIndexToChange;
		return a;
	}
	
	 public boolean animateNode(SceneNode n,int timeMs)
	{
		if (n == null || Textures == null)
			return false;
			
		boolean changedSomething = false;
		Material mat;
		
		if (Textures.size() > 0)
		{
			int startTime = (MyStartTime == 0) ? n.TheSceneManager.getStartTime() : MyStartTime;
			
			int t = (timeMs - startTime);
			int endTime = startTime + (TimePerFrame * Textures.size());

			int idx = 0;
			if (!Loop && timeMs >= endTime)
				idx = Textures.size() - 1;
			else
			{
				if (TimePerFrame > 0)
	                idx = (t/TimePerFrame) % Textures.size();
				else
					idx = 0;
			}

			if (idx < Textures.size())
			{
				if (TextureChangeType == ETCT_CHANGE_WITH_INDEX)
				{
					// change only the material with the index

					if (TextureIndexToChange >= 0 && TextureIndexToChange < n.getMaterialCount())
					{
						mat = n.getMaterial(TextureIndexToChange);
						if (mat != null && !(mat.Tex1 == Textures.get(idx)))
						{
							mat.Tex1 = Textures.get(idx);
							changedSomething = true;
						}
					}
				}
				else
				{
					// change all materials

					
					int mcount = n.getMaterialCount();
					for (int i=0; i<mcount; ++i)
					{
						mat = n.getMaterial(i);
						if (mat != null && !(mat.Tex1 == Textures.get(idx)))
						{
							mat.Tex1 = Textures.get(idx);
							changedSomething = true;
						}
					}
				}
			}
		}
		
		return changedSomething;
	}
	
	public void reset()
	{
		MyStartTime = FlaceTimer.getTime();
	}
	
	
}

