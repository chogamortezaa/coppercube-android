package com.ambiera.coppercubeplayer;

import java.util.ArrayList;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.DisplayMetrics;
	
public class Flace2DOverlaySceneNode extends SceneNode 
{
	private static final int ETA_TOP_LEFT = 0;
	private static final int ETA_CENTER = 1;
	private static final int ETA_MULTILINE = 2;
	
	public Box3dF Box;
	
	public boolean SizeModeIsAbsolute;

	public int PosAbsoluteX;
	public int PosAbsoluteY;
	public int SizeAbsoluteWidth;
	public int SizeAbsoluteHeight;

	public float PosRelativeX;
	public float PosRelativeY;
	public float SizeRelativeWidth;
	public float SizeRelativeHeight;

	public boolean ShowBackGround;
	public int BackGroundColor;

	public FlaceTexture Tex;
	public FlaceTexture TexHover;
	public boolean RetainAspectRatio;

	public boolean DrawText;
	public int TextAlignment;
	public String Text;
	public String FontName;
	public int TextColor;

	public boolean AnimateOnHover;
	public boolean OnHoverSetFontColor;
	public int HoverFontColor;
	public boolean OnHoverSetBackgroundColor;
	public int HoverBackgroundColor;
	public boolean OnHoverDrawTexture;

	protected ICursorControl CursorControl;
	
	protected FlaceTexture TextTexture = null;
	protected FlaceTexture TextHoverTexture = null;
	protected String CreatedTextTextureText = "";
	protected String CreatedTextTextureFontName = "";
	protected int CreatedTextForcedWidth = -1;
		
	public Flace2DOverlaySceneNode(ICursorControl control)
	{
		CursorControl = control;
		Box = new Box3dF();
		Box.reset(0,0,0);
		Text = "";
	}
	
	
	public Box3dF getBoundingBox()
	{
		return Box;
	}
	
	 public SceneNode createClone(SceneNode newparent, int oldNodeId, int newNodeId)
	{
		Flace2DOverlaySceneNode c = new Flace2DOverlaySceneNode(CursorControl);
		cloneMembers(c, newparent, oldNodeId, newNodeId);
		
		c.Box = Box;
		
		c.SizeModeIsAbsolute = SizeModeIsAbsolute;

		c.PosAbsoluteX = PosAbsoluteX;
		c.PosAbsoluteY = PosAbsoluteY;
		c.SizeAbsoluteWidth = SizeAbsoluteWidth;
		c.SizeAbsoluteHeight = SizeAbsoluteHeight;

		c.PosRelativeX = PosRelativeX;
		c.PosRelativeY = PosRelativeY;
		c.SizeRelativeWidth = SizeRelativeWidth;
		c.SizeRelativeHeight = SizeRelativeHeight;

		c.ShowBackGround = ShowBackGround;
		c.BackGroundColor = BackGroundColor;

		c.Tex = Tex;
		c.TexHover = TexHover;
		c.RetainAspectRatio = RetainAspectRatio;

		c.DrawText = DrawText;
		c.TextAlignment = TextAlignment;
		c.Text = Text;
		c.FontName = FontName;
		c.TextColor = TextColor;

		c.AnimateOnHover = AnimateOnHover;
		c.OnHoverSetFontColor = OnHoverSetFontColor;
		c.HoverFontColor = HoverFontColor;
		c.OnHoverSetBackgroundColor = OnHoverSetBackgroundColor;
		c.HoverBackgroundColor = HoverBackgroundColor;
		c.OnHoverDrawTexture = OnHoverDrawTexture;
			
		return c;
	}
	
	public boolean blocksCameraInput()
	{
		return false;
	}
	
	 public void OnRegisterSceneNode(SceneManager mgr)
	{		
		if (Visible)
		{				
			mgr.registerNodeForRendering(this, SceneManager.REGISTER_MODE_2DOVERLAY);
			super.OnRegisterSceneNode(mgr);
		}
	}
	
	
	
	public void render(Renderer renderer)
	{
		Rectangle rctTarget = getScreenCoordinatesRect(renderer);
		Rectangle rctDrawText = rctTarget;
		
		// test for hovering

		boolean bHovering = false;

		if (CursorControl != null && this.AnimateOnHover)
		{
			int mposx = CursorControl.getMouseX();
			int mposy = CursorControl.getMouseY();
		
			// is point inside rect
			bHovering = (rctTarget.x <= mposx && rctTarget.y <= mposy &&
					     rctTarget.x + rctTarget.width >= mposx &&
					     rctTarget.y + rctTarget.height >= mposy);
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

		if (tex != null)
		{
			renderer.ensureTextureIsLoaded(tex);
			
			int w = tex.getWidth();
			int h = tex.getHeight();
					
			if (!this.RetainAspectRatio)
			{
				// ignore aspect ratio
				renderer.draw2DImage((float)rctTarget.x, (float)rctTarget.y, (float)rctTarget.width, (float)rctTarget.height, tex, true, null, 1.0f, 1.0f);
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
				}
			}
		}

		// draw text

		if (DrawText && FontName != null && !Text.equals(""))
		{
			createNewTextTexturesIfNecessary(renderer, rctTarget.width);
			
			FlaceTexture textureToUse = TextTexture;
			int colorToUse = TextColor;
			
			if (bHovering)
			{
				if (TextHoverTexture != null)
					textureToUse = TextHoverTexture;
					
				colorToUse = this.HoverFontColor;
			}
						
			if (textureToUse != null)
			{
				int fw = textureToUse.OriginalWidth;
				int fh = textureToUse.OriginalHeight;
				
				float scale = 1.0f; //CopperCubePlayerActivity.lastActitivy.getResources().getDisplayMetrics().density;
								
				if (TextAlignment == 1) // center
				{					
					renderer.draw2DFontImage(rctTarget.x + ((rctTarget.width - (fw * scale)) / 2.0f), 
	                         rctTarget.y + ((rctTarget.height - (fh * scale)) / 2.0f), 
							 fw, fh, textureToUse, colorToUse);
				}
				else
				{
					// top left or multiline
					renderer.draw2DFontImage(rctTarget.x, rctTarget.y, fw, fh, textureToUse, colorToUse);
				}			
			}
		}
		else
			destroyTextTextures(renderer);
	}
	
	
	public void destroyTextTextures(Renderer renderer)
	{
		renderer.deleteTexture(TextTexture);
		renderer.deleteTexture(TextHoverTexture);
		TextTexture = null;
		TextHoverTexture = null;
	}
	
	
	//! Calculates 2d screen position from a 3d position, including displacement from view ports drawn in editors
	public Rectangle getScreenCoordinatesRect(Renderer renderer)
	{
		Rectangle ret = new Rectangle();

		if (SizeModeIsAbsolute)
		{
			// use absolute coordinates
			ret.x = PosAbsoluteX;
			ret.y = PosAbsoluteY;
			ret.width = SizeAbsoluteWidth; 
			ret.height = SizeAbsoluteHeight;
		}
		else
		{
			Renderer r = renderer;
			if (r == null)
				r = TheSceneManager.getLastUsedRenderer();
				
			if (r != null)
			{
				int w = r.getViewWidth();
				int h = r.getViewHeight();
				
				// use relative coordinates
				ret.x = (int)(PosRelativeX * w);
				ret.y = (int)(PosRelativeY * h);
				ret.width = (int)(SizeRelativeWidth * w);
				ret.height = (int)(SizeRelativeHeight * h);
			}
		}

		return ret;
	}
	
	private void createNewTextTexturesIfNecessary(Renderer renderer, int forcedWidth)
	{
		boolean needsDifferentHoverTexture = false;
		boolean createNewTexture = TextTexture == null || (needsDifferentHoverTexture && TextHoverTexture == null);
			
		if (!createNewTexture)
		{
			// also check for text content
			createNewTexture = !CreatedTextTextureText.equals(Text) ||
			                   !CreatedTextTextureFontName.equals(FontName) ||
			                   CreatedTextForcedWidth != forcedWidth;
							   //this.TextColor != this.CreatedTextColor ||
							   //this.HoverFontColor != this.CreatedTextHoverColor;
		}
		
		if (!createNewTexture)
			return;
		
		// delete old textures
		this.destroyTextTextures(renderer);
		
		// get font settings
		
		int[] fntsize = {10};
		boolean[] fntItalic = { false };
		boolean[] fntBold = { false };		
		String fontFaceName = parseCopperCubeFontString(this.FontName, fntsize, fntItalic, fntBold);
					
		Paint textPaint = new Paint();
		int fntTf = Typeface.NORMAL;
		
		if (fntBold[0] && fntItalic[0])
			fntTf = Typeface.BOLD_ITALIC;
		else
		if (fntBold[0])
			fntTf = Typeface.BOLD_ITALIC;
		else
		if (fntItalic[0])
			fntTf = Typeface.ITALIC;
		
		textPaint.setTypeface(Typeface.create(fontFaceName, fntTf));
		textPaint.setTextSize(fntsize[0]);
		textPaint.setAntiAlias(true);
					
		//float scale = CopperCubePlayerActivity.lastActitivy.getResources().getDisplayMetrics().density;
		//int oldDensity = bmp.getDensity();
		//bmp.setDensity((int)(oldDensity * scale));
		
		Bitmap bmp = null;
		float textHeightWithFooter = fntsize[0] * 1.3f;
		float textHeightWithoutFooter = fntsize[0];
		
	    		
		if (this.TextAlignment == 2) // multiline
		{
			// multiline 
			
			ArrayList<String> brokenText = new ArrayList<String>();
			breakText(brokenText, forcedWidth, this.Text, textPaint);
			
			int lineCount = brokenText.size();
			float y = 0;
						
			int bmpHeight = (int)(textHeightWithFooter * lineCount);
			
			if (bmpHeight < 1 || forcedWidth < 1)
				return;
			
			bmp = Bitmap.createBitmap(forcedWidth, bmpHeight, Bitmap.Config.ARGB_4444);
			Canvas canvas = new Canvas(bmp);
			
			textPaint.setARGB(0xff, 0xff, 0xff, 0xff);
			
			for (int i=0; i<brokenText.size(); ++i)
			{
				canvas.drawText(brokenText.get(i), 0, y + textHeightWithoutFooter, textPaint);
				y += textHeightWithFooter;
			}
		}
		else
		{
			// single line
			
			float textWidth = textPaint.measureText(Text);
			
			// create bitmap filled with text
			
			if (textWidth < 1.0f || textHeightWithoutFooter < 1.0f)
				return;
			
			bmp = Bitmap.createBitmap((int)Math.ceil(textWidth), (int)Math.ceil(textHeightWithFooter), Bitmap.Config.ARGB_4444);
			Canvas canvas = new Canvas(bmp);
					
			textPaint.setARGB(0xff, 0xff, 0xff, 0xff);
			canvas.drawText(Text, 0, textHeightWithoutFooter, textPaint);
		}
		
		if (bmp == null)
			return;
						
		// convert bitmap to texture
		
		FlaceTexture tex = renderer.createTextureFrom2DBitmap(bmp, true);
		TextTexture = tex;
		TextHoverTexture = tex;
		
		CreatedTextTextureText = Text;
		CreatedTextTextureFontName = FontName;
		CreatedTextForcedWidth = forcedWidth;
		
		bmp.recycle();
	}
	
	private void breakText(ArrayList<String> brokenText, int forcedWidth, String text, Paint textPaint) 
	{
		String line = "";
		String word = "";
		String whitespace = "";

		int lastLineStart = 0;
		int size = text.length();
		int length = 0;
		int elWidth = forcedWidth - 6;
		char c = 'c';
		boolean WordWrap = true;

		for (int i=0; i<size; ++i)
		{
			c = text.charAt(i);
			boolean lineBreak = false;

			if (c == '\r') // Mac or Windows breaks
			{
				lineBreak = true;
				c = ' ';
				if (text.charAt(i+1) == '\n') // Windows breaks
				{
					text = text.substring(0, i).concat(text.substring(i+2)); // == text.erase(i+1);
					--size;
				}
			}
			else if (c == '\n') // Unix breaks
			{
				lineBreak = true;
				c = ' ';
			}

			if (c == ' ' || c == 0 || i == (size-1))
			{
				if (word.length() != 0)
				{
					// here comes the next whitespace, look if
					// we can break the last word to the next line.
					
					int whitelgth = (int)textPaint.measureText(whitespace);
					int worldlgth = (int)textPaint.measureText(word);

					if (WordWrap && length + worldlgth + whitelgth > elWidth)
					{
						// break to next line
						length = worldlgth;
						brokenText.add(line);

						lastLineStart = i - word.length();
						line = word;
					}
					else
					{
						// add word to line
						line = line.concat(whitespace);
						line = line.concat(word);
						length += whitelgth + worldlgth;
					}

					word = "";
					whitespace = "";
				}

				whitespace = new StringBuilder(whitespace).append(c).toString();
				
				// compute line break
				if (lineBreak)
				{
					line = line.concat(whitespace);
					line = line.concat(word);
					
					brokenText.add(line);
					
					lastLineStart = i+1;
					line = "";
					word = "";
					whitespace = "";
					length = 0;
				}
			}
			else
			{
				// yippee this is a word..
				word = new StringBuilder(word).append(c).toString();
			}
		}

		line = line.concat(whitespace);
		line = line.concat(word);
		brokenText.add(line);		
	}


	/** 
	 * Sets the text which should be shown on the overlay 2D node
	 * @public
	 * @param text {String}
	 */
	public void setText(String text)
	{
		Text = text;
		DrawText = this.Text != null && this.Text != "";
	}
	
	
	public void setTexture(FlaceTexture tex)
	{
		Tex = tex;
	}
	
	
	private String parseCopperCubeFontString(String fontStr, int outSizeRef[], boolean outItalicRef[], boolean outBoldRef[])
	{
		// we only need to return something like  
		// italic 12pt Arial; 

		// input format:
		// example format: #fnt_23;default;arial;normal;bold;true
		// with parameters:
		//Point Size
		//Family (Default|Decorative|Roman|Script|Swiss|Modern)
		//Face Name (Arial etc)
		//Style (Normal|Slant|Italic)
		//Weight (Normal|Light|Bold)
		//Underlined (True|false)
		
		int outSize = 12;
		String outName = "Arial";
		boolean outItalic = false;
		boolean outBold = false;
			
		if (fontStr.indexOf("#fnt_") == 0)
			fontStr = fontStr.substring(5);
		
		String[] res = fontStr.split(";", 10);
		for (int i=0; i<res.length; ++i)
		{
			String value = res[i];
			String valuelwr = value.toLowerCase();
								
			if (i == 0) // point size
			{
				int ptSize = 0;
				try {
					ptSize = Integer.parseInt(valuelwr);
				} catch(Exception e) {}
				outSize = ptSize;						
			}
			else
			if (i == 2) // face name
				outName = value;
			else
			if (i == 3) // style
			{
				if (valuelwr.indexOf("italic") != -1)
					outItalic = true;
			}
			else
			if (i == 4) // weight
			{
				if (valuelwr.indexOf("bold") != -1)
					outBold = true;
			}
		}
			
		//ret += outSize + "pt ";
		// in 96dpi: (we assume this for the display here)
		// points = pixels * 72 / 96
		// pixels = (points * 96) / 72		
		//this.CurrentFontPixelHeight = (outSize * 96 / 72);
				
		if (outSizeRef != null)
			outSizeRef[0] = (int)(outSize * Config.Runtime_FontScaleFactor);
				
		if (outItalicRef != null)
			outItalicRef[0] = outItalic;
		
		if (outBoldRef != null)
			outBoldRef[0] = outBold;
		
		return outName;
	}
	
	public String getTypeAsString()
	{
		return "2doverlay";
	}

}

