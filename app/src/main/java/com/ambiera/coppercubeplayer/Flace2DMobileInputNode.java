package com.ambiera.coppercubeplayer;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.DisplayMetrics;
	
public class Flace2DMobileInputNode extends Flace2DOverlaySceneNode 
{		
	public FlaceTexture CursorTex;
	public int InputMode = 0;
	public int KeyCode = 0;
	
	protected float CursorPosX;
	protected float CursorPosY;
	
	protected float RealWidth = 0;
	protected float RealHeight = 0;
	protected float RealPosX = 0;
	protected float RealPosY = 0;
	
	protected boolean MouseOverButton = false;
	
	protected Rectangle CachedControlRect;
	
	public int LastMultiTouchInputX;
	public int LastMultiTouchInputY;
	
	public Flace2DMobileInputNode(ICursorControl control, SceneManager mgr)
	{
		super(control);
		
		LastMultiTouchInputX = -1;
		LastMultiTouchInputY = -1;
		
		CursorPosX = 0.0f;
		CursorPosY = 0.0f;
		
		this.addAnimator(new AnimatorMobileInput(mgr, this));
	}
	
	public SceneNode createClone(SceneNode newparent, int oldNodeId, int newNodeId)
	{
		Flace2DMobileInputNode c = new Flace2DMobileInputNode(CursorControl, null);
		cloneMembers(c, newparent, oldNodeId, newNodeId);
		
		return c;
	}
	
	public boolean blocksCameraInput()
	{
		return true;
	}
	
	public boolean isInsideControl(int x, int y)
	{
		if (CachedControlRect == null)
			return false;
		
		return (CachedControlRect.x <= x && CachedControlRect.y <= y &&
				CachedControlRect.x + CachedControlRect.width >= x &&
						CachedControlRect.y + CachedControlRect.height >= y);
	}
		
	public void render(Renderer renderer)
	{
		Rectangle rctTarget = getScreenCoordinatesRect(renderer);
		CachedControlRect = rctTarget;
		Rectangle rctDrawText = rctTarget;
		
		// test for hovering

		boolean bHovering = false;

		if (CursorControl != null)
		{
			// don't take global mpos, this is for fps cameras and similar, we have a locked
			// touch input animator to us providing us with the 'real' position interesting for us,
			// enabling multitouch
			// int mposx = CursorControl.getMouseX();
			// int mposy = CursorControl.getMouseY();
			int mposx = LastMultiTouchInputX;
			int mposy = LastMultiTouchInputY;
		
			// is point inside rect
			MouseOverButton = (rctTarget.x <= mposx && rctTarget.y <= mposy &&
					     rctTarget.x + rctTarget.width >= mposx &&
					     rctTarget.y + rctTarget.height >= mposy);
			
			if (this.AnimateOnHover)
				bHovering = MouseOverButton;
		}
		
		// draw background

		if (bHovering && this.OnHoverSetBackgroundColor)
			renderer.draw2DRectangle(rctTarget.x, rctTarget.y, rctTarget.width, rctTarget.height, this.HoverBackgroundColor, true);
		else
		if (this.ShowBackGround)
			renderer.draw2DRectangle(rctTarget.x, rctTarget.y, rctTarget.width, rctTarget.height, this.BackGroundColor, true);
		
		// draw texture

		FlaceTexture tex = Tex;
		if (bHovering && TexHover != null && OnHoverDrawTexture)
			tex = TexHover;
		
		int usedWidth = 0;
		int usedHeight = 0;

		if (tex != null)
		{
			renderer.ensureTextureIsLoaded(tex);
			
			int w = tex.getWidth();
			int h = tex.getHeight();
					
			if (!this.RetainAspectRatio)
			{
				// ignore aspect ratio
				renderer.draw2DImage((float)rctTarget.x, (float)rctTarget.y, (float)rctTarget.width, (float)rctTarget.height, tex, true, null, 1.0f, 1.0f);
				
				usedWidth = rctTarget.width;
				usedHeight = rctTarget.height;
			}
			else
			{
				//rctTarget = this.getScreenCoordinatesRect(false, renderer);

				if (w != 0 && h != 0 && rctTarget.height != 0 && rctTarget.width != 0)
				{
					float aspectRatio = h / (float)w;
					int width = rctTarget.width;
					int height = (int)(width * aspectRatio);

					if (height > rctTarget.height)
					{
						// height to big with this scale, scale by height then
						float fact = rctTarget.height / (float)height;
						width *= fact;
						height *= fact;
					}

					rctTarget.width = width;
					rctTarget.height = height;

					rctDrawText = rctTarget;

					renderer.draw2DImage((float)rctTarget.x, (float)rctTarget.y, (float)rctTarget.width, (float)rctTarget.height, tex, true, null, 1.0f, 1.0f);
					
					usedWidth = rctTarget.width;
					usedHeight = rctTarget.height;
				}
			}
		}
		
		RealWidth = usedWidth;
		RealHeight = usedHeight;
		RealPosX = rctTarget.x;
		RealPosY = rctTarget.y;
		
		if (InputMode == 0 && CursorTex != null && tex != null)
		{
			renderer.ensureTextureIsLoaded(CursorTex);
			
			// map square coordinates to the visual circle
			float xCircle = this.CursorPosX * (float)Math.sqrt(1.0 - 0.5*(this.CursorPosY*this.CursorPosY));
			float yCircle = this.CursorPosY * (float)Math.sqrt(1.0 - 0.5*(this.CursorPosX*this.CursorPosX));

			// move from -1..1 to 0..1 range
			xCircle = (xCircle + 1.0f) * 0.5f;
			yCircle = (yCircle + 1.0f) * 0.5f;

			float sizeDeltaX = 1.0f / (tex.getWidth() / (float)this.CursorTex.getWidth());
			float sizeDeltaY = 1.0f / (tex.getHeight() / (float)this.CursorTex.getHeight());
			float cursorImgWidth = sizeDeltaX * usedWidth;
			float cursorImgHeight = sizeDeltaY * usedHeight;
			float xPos = rctTarget.x + (xCircle * (usedWidth)) - (cursorImgWidth * 0.5f);
			float yPos = rctTarget.y + (yCircle * (usedHeight)) - (cursorImgHeight * 0.5f);
			
			renderer.draw2DImage(xPos, yPos, cursorImgWidth, cursorImgHeight, this.CursorTex, true, null, 1.0f, 1.0f);
		}
	}
	
	
	// ----------------------------------------------------------------------------------------------
	// Animator for moving cursor position of Mobile2DInputSceneNode
	// ----------------------------------------------------------------------------------------------
	
	public class AnimatorMobileInput extends Animator
	{
		protected SceneManager SMGr;
		protected Flace2DMobileInputNode Obj;
		protected boolean MouseDown = false;
		protected Vect2dF[] CoordArray;
		protected boolean[] KeyDown;
		protected int LastPointerIdWeLookedAt = -1;
		
		public AnimatorMobileInput(SceneManager mgr, Flace2DMobileInputNode obj)
		{			
			Obj = obj;
			SMGr = mgr;
			SMGr.registerSceneNodeAnimatorForEvents(this, true);
			
			KeyDown = new boolean[255];
			for (int i=0; i<255; ++i)
				KeyDown[i] = false;
			
			CoordArray = new Vect2dF[4];
			CoordArray[0] = new Vect2dF(-1,0); // left
			CoordArray[1] = new Vect2dF(0,-1); // up
			CoordArray[2] = new Vect2dF(1,0); // right
			CoordArray[3] = new Vect2dF(0,1); // down
		}	
					
			
		public boolean animateNode(SceneNode n,int timeMs)
		{
			boolean ret = true;
			
			if (InputMode == 1)
			{
				// single key mode 
				
				postKey(MouseDown && Obj.MouseOverButton, this.Obj.KeyCode);
			}
			else
			{
				// cursor keys
				
				float len = (float)Math.sqrt(this.Obj.CursorPosX*this.Obj.CursorPosX + this.Obj.CursorPosY*this.Obj.CursorPosY);
				float minLen = 0.3f;
				
				if (len < minLen || !this.MouseDown)
				{
					if (!this.MouseDown)
					{
						ret = (this.Obj.CursorPosX != 0 && this.Obj.CursorPosY != 0);
						this.Obj.CursorPosX = 0;
						this.Obj.CursorPosY = 0;					
					}
	
					postKey(false, 37);
					postKey(false, 38);
					postKey(false, 39);
					postKey(false, 40);
				}
				else
				{
					for (int i=0; i<4; ++i)
					{
						float distanceX = this.CoordArray[i].X-this.Obj.CursorPosX;
						float distanceY = this.CoordArray[i].Y-this.Obj.CursorPosY;
					
						boolean isPointInside = Math.sqrt(distanceX*distanceX + distanceY*distanceY) < 1;
						this.postKey(isPointInside, 37 + i);
					}
				}
			}
			
			// reset pointer id if necessary (could have been lost in the meantime by android)
			
			if (LastPointerIdWeLookedAt != -1 &&
				this.Obj != null && this.Obj.CursorControl != null &&
				!this.Obj.CursorControl.isPointerIdStillValid(LastPointerIdWeLookedAt) )
			{
				LastPointerIdWeLookedAt = -1;
			}

			return ret;
		}		
		
		
		protected void postKey(boolean down, int key)
		{
			if (this.KeyDown[key]  == down)
				return;
				
			this.KeyDown[key] = down;
			
			
			if (down)
			{
				if (TheSceneManager.getActiveCamera() != null)
					TheSceneManager.getActiveCamera().onKeyDown((char)key);
				this.SMGr.postKeyDownToAnimators((char)key);
			}
			else
			{
				if (TheSceneManager.getActiveCamera() != null)
					TheSceneManager.getActiveCamera().onKeyUp((char)key);				
				this.SMGr.postKeyUpToAnimators((char)key);
			}
		}
		
		// multitouch support looks for pointer ids		
		public boolean onMouseDown(int x, int y, int key, int pointerid) 
		{	
			if (Obj.isInsideControl(x,y))
			{
				MouseDown = true;
				LastPointerIdWeLookedAt = pointerid;
				Obj.LastMultiTouchInputX = x;
				Obj.LastMultiTouchInputY = y;
				return true;
			}
			
			return false;
		}
		
				
		public boolean onMouseUp(int x, int y, int key, int pointerid) 
		{		
			if (LastPointerIdWeLookedAt == pointerid)
			{
				MouseDown = false;
				Obj.LastMultiTouchInputX = x;
				Obj.LastMultiTouchInputY = y;
				return true;
			}
			
			return false;
		}
		
		
		public boolean onMouseMove(int mx, int my, int pointerid)
		{	
			if (pointerid == LastPointerIdWeLookedAt)
			{
				Obj.LastMultiTouchInputX = mx;
				Obj.LastMultiTouchInputY = my;
				
				if (MouseDown && Obj.MouseOverButton && 
					Obj.RealWidth != 0 && Obj.RealHeight != 0)
				{
					float x = mx - this.Obj.RealPosX;
					float y = my - this.Obj.RealPosY;
				
					Obj.CursorPosX = x / Obj.RealWidth; 
					Obj.CursorPosY = y / Obj.RealHeight; 
					
					Obj.CursorPosX = Core.clamp(Obj.CursorPosX, 0.0f, 1.0f);
					Obj.CursorPosY = Core.clamp(Obj.CursorPosY, 0.0f, 1.0f);
	
					// move to -1..1 range
	
					Obj.CursorPosX = (Obj.CursorPosX * 2.0f) - 1.0f;
					Obj.CursorPosY = (Obj.CursorPosY * 2.0f) - 1.0f;
					
					return Obj.isInsideControl(mx,my);
				}
			}
			
			return false;
		}
		
		
		// handling with single touch interface would work like this:
		/*
		public void onMouseDown(int x, int y, int key, int pointerid) 
		{	
			MouseDown = true;
		}
		
				
		public void onMouseUp(int x, int y, int key, int pointerid) 
		{			
			MouseDown = false;
		}
		
		public void onMouseMove(int mx, int my, int pointerid)
		{
			if (MouseDown && Obj.MouseOverButton && 
				Obj.RealWidth != 0 && Obj.RealHeight != 0)
			{
				float x = mx - this.Obj.RealPosX;
				float y = my - this.Obj.RealPosY;
			
				Obj.CursorPosX = x / Obj.RealWidth; 
				Obj.CursorPosY = y / Obj.RealHeight; 
				
				Obj.CursorPosX = Core.clamp(Obj.CursorPosX, 0.0f, 1.0f);
				Obj.CursorPosY = Core.clamp(Obj.CursorPosY, 0.0f, 1.0f);

				// move to -1..1 range

				Obj.CursorPosX = (Obj.CursorPosX * 2.0f) - 1.0f;
				Obj.CursorPosY = (Obj.CursorPosY * 2.0f) - 1.0f;
			}
		}*/	
	

	} // end class AnimatorMobileInput

	public String getTypeAsString()
	{
		return "mobile2dinput";
	}


} // end class Flace2DMobileInputNode

