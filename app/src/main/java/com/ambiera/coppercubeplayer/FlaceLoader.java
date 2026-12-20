package com.ambiera.coppercubeplayer;
	
import java.io.DataInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Locale;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.graphics.BitmapFactory;
	
public class FlaceLoader
{	
	//private RandomAccessFile Data;
	private DataInputStream DataStream;
	private int BytesRead;
	private int BytesInFile;
	
	private int CurrentTagSize;
	private int NextTagPos;
	
	private FlaceDocument Document;
	private TextureManager TheTextureManager;
	private SoundManager TheSoundManager;
	private ICursorControl CursorControl;
	private MeshCache TheMeshCache;
			
	// embedded file flags
	private static final int EFEF_NONE							= 0x00000000;
	private static final int EFEF_TEXTURE						= 0x00000001;
	private static final int EFEF_SOUND							= 0x00000002;
	private static final int EFEF_SKINNED_MESH					= 0x00000004;
	private static final int EFEF_JS_EXTENSION_SCRIPT			= 0x00000008;
	
	// video finalants
	private static final int MATERIAL_MAX_TEXTURES				= 4;
	
	// scene types
	private static final int EFST_FREE_3D 						= 0;
	private static final int EFST_PANORAMA_CUBE					= 1;
	
	// scene node types
	private static final int EFSNT_HOTSPOT           			= 0x74707368; //MAKE_FLACE_ID('h','s','p','t'),
	private static final int EFSNT_FLACE_MESH				    = 0x68736d66; //MAKE_FLACE_ID('f','m','s','h')
	private static final int EFSNT_FLACE_SKY_BOX				= 0x796b7366; //MAKE_FLACE_ID('f','s','k','y')
	private static final int EFSNT_FLACE_BILLBOARD				= 0x6c6c6266;
	private static final int EFSNT_FLACE_CAMERA					= 0x6d616366;
	private static final int EFSNT_FLACE_LIGHT					= 0x68676c66;
	private static final int EFSNT_FLACE_3D_SOUND				= 0x73643366;
	private static final int EFSNT_FLACE_PATH					= 0x68747066;
	private static final int EFSNT_FLACE_DUMMY_TRANS			= 0x74796466;
	private static final int EFSNT_FLACE_ANIMATED_MESH			= 0x6d6e6166;
	private static final int EFSNT_FLACE_2D_OVERLAY             = 0x6f643266;
	private static final int EFSNT_FLACE_PARTICLE_SYSTEM		= 0x63747066;
	private static final int EFSNT_FLACE_2D_MOBILEINPUT			= 0x6d643266;
	private static final int EFSNT_FLACE_TERRAIN				= 0x72727466;
	private static final int EFSNT_FLACE_WATER					= 0x72747766;
	
	// tag types
	private static final int EFFT_FLACE_INVALID_TAG				= -1;
	private static final int EFFT_FLACE_DOCUMENT				= 1;
	private static final int EFFT_SCENE							= 2;
	private static final int EFFT_HOTSPOT						= 3;
	private static final int EFFT_SIMPLE_ACTION_GOTOSCENE		= 4;
	private static final int EFFT_SIMPLE_ACTION_OPENSITE		= 5;
	private static final int EFFT_SIMPLE_ACTION_JSCRIPT			= 6;
	//private static final EFFT_6_SWFFILES					= 7;
	private static final int EFFT_SCENE_GRAPH					= 8;
	private static final int EFFT_SCENE_NODE					= 9;
	private static final int EFFT_SCENE_NODE_SPECIFIC_DATA		= 10;
	private static final int EFFT_MATERIAL						= 11;
	private static final int EFFT_EMBEDDED_FILES				= 12;
	private static final int EFFT_EMBEDDED_FILE					= 13;
	private static final int EFFT_MESH							= 14;
	private static final int EFFT_MESH_BUFFER					= 15;
	private static final int EFFT_INDICES						= 16;
	private static final int EFFT_VERTICES_STANDARD				= 17;
	private static final int EFFT_VERTICES_2TCOORDS				= 18;
	private static final int EFFT_VERTICES_TANGENTS				= 19;
	private static final int EFFT_PUBLISH_SETTINGS				= 20;
	private static final int EFFT_PUBLISH_SETTINGS_WIN32		= 21;
	private static final int EFFT_PUBLISH_SETTINGS_FLASH		= 22;
	private static final int EFFT_ANIMATOR						= 25;
	private static final int EFFT_SCENE_BASE_DATA				= 26;
	private static final int EFFT_ACTION_HANDLER				= 29;
	private static final int EFFT_ACTION						= 30;
	private static final int EFFT_JOINT							= 33;
	private static final int EFFT_ANIMATION_RANGE				= 34;
	private static final int EFFT_PUBLISH_SETTINGS_WEBGL		= 35;
	private static final int EFFT_PUBLISH_SETTINGS_MACOSX		= 36;
	private static final int EFFT_PUBLISH_SETTINGS_GENERIC		= 37;
	private static final int EFFT_PUBLISH_SETTINGS_ANDROID		= 38;
	
	private static final int EFFT_ATTR_SIZE						= 1001;
	private static final int EFFT_ATTR_HOTSPOT_SIZE				= 1002;
	private static final int EFFT_ATTR_FILE_NAME				= 1003;
	private static final int EFFT_ATTR_CURRENT_SCENE			= 1004;
	private static final int EFFT_ATTR_ZOOM_SETTINGS			= 1005;
	private static final int EFFT_ATTR_INTERFACETEXTURE			= 1006;
	private static final int EFFT_ATTR_DEFAULT_CAMERA_POS		= 1007;
	private static final int EFFT_ATTR_GRAVITY_VALUE			= 1008;
	private static final int EFFT_ATTR_FOG_DATA					= 1009;
	private static final int EFFT_ATTR_WIND_VALUES				= 1010;
	
	private static final int EATF_HIGH_CHARACTER_ANIMATION_PRECISION = 0x00000001;
	
	private static final String COPPERCUBE_TMP_FILE				= "CopperCubeTmpFile.ccb";
	
	public FlaceLoader(TextureManager textureManager,SoundManager soundManager,ICursorControl cursorControl,MeshCache meshCache)
	{
		TheTextureManager = textureManager;
		TheSoundManager = soundManager;
		CursorControl = cursorControl;
		TheMeshCache = meshCache;
		
		// ensure scripting manager is initialized
		if (TheTextureManager != null)
		{
			ScriptingInterface sc = ScriptingInterface.getScriptingInterface();
			sc.setTextureManager(TheTextureManager);
		}
	}
	
	
	private void openFile(Context context)
	{
		try 
		{
			DataStream = new DataInputStream(context.getAssets().open(Config.DefaultAssetName));
			BytesInFile = DataStream.available();			
		} 
		catch (Exception e) 
		{
			Debug.print("Could not load file " + e);
		}
	}
	
	
	public FlaceDocument loadFile(Context context)
	{			
		openFile(context);
    
		Document = new FlaceDocument();
		
		try 
		{
			if (DataStream != null)
			{
				if (!parseFile())
					return null;
			}
		}
		catch(IOException eio)
		{
			Debug.print("Error reading file " + eio.getMessage());
			if (Config.isDebugCompilation)
				eio.printStackTrace();
		}
		
		return Document;
	}
	
	
	public FlaceScene reloadScene(Context context, int sceneindex)
	{
		openFile(context);
		
		if (DataStream == null)
			return null;
        			
		Document = new FlaceDocument();		

		// we don't do any error checks here because this is a reload, so we are sure this was possible to be loaded.
		// it also reduces the size of the javascript library.
		try 
		{
			readInt();
			readInt();
			readInt();		
			
			int loadedSceneCount = -1;
			
			int tag = readTag();
			if (tag != EFFT_FLACE_DOCUMENT)
				return null; // not a flace document
				
			int nextPosAfterDocumentTag = NextTagPos;
					
			while(dataAvailable()  &&  
				  getBytesRead() < nextPosAfterDocumentTag)
			{
				tag = readTag();
				
				switch(tag)
				{
				case EFFT_SCENE:
					{
						int scenetype = readInt();
						
						++loadedSceneCount;
						FlaceScene flacescene = null;
						
						if (loadedSceneCount == sceneindex)
						{
							switch(scenetype)
							{
							case EFST_FREE_3D:
								flacescene = new FlaceFree3dScene();
								readFreeFlaceScene((FlaceFree3dScene)flacescene);
								break;
							case EFST_PANORAMA_CUBE:
								flacescene = new FlacePanoramaScene();
								readPanoramaFlaceScene((FlacePanoramaScene)flacescene);
								break;
							default:
								// unknown scene type
								SkipToNextTag();
							}
							
							return flacescene;
						}
						else
							SkipToNextTag();						
					}
					break;
				default:
					// unknown tag
					SkipToNextTag();
				}
			}
			
			DataStream.close();
		}
		catch(Exception eio)
		{
			Debug.print("Exception while reloading" + eio);
		}				
		
		return null;
	}
	
	
	public void quicklyOnlyReadAndroidConfig(Context context)
	{
		openFile(context);
		
		if (DataStream == null)
			return;
		
		Document = new FlaceDocument();
		
		// we don't do any error checks here because this is a reload, so we are sure this was possible to be loaded.
		// it also reduces the size of the javascript library.
		try 
		{
			readInt();
			readInt();
			readInt();		
			
			int loadedSceneCount = -1;
			
			int tag = readTag();
			if (tag != EFFT_FLACE_DOCUMENT)
				return; // not a flace document
				
			int nextPosAfterDocumentTag = NextTagPos;
					
			while(dataAvailable()  &&  
				  getBytesRead() < nextPosAfterDocumentTag)
			{
				tag = readTag();
				
				switch(tag)
				{
				case EFFT_PUBLISH_SETTINGS:
				{
					readPublishSettings();
				}
				break;
				default:
					// unknown tag
					SkipToNextTag();
				}
			}
			
			DataStream.close();
		}
		catch(Exception eio)
		{
			Debug.print("Exception while reloading" + eio);
		}
		
		return;
	}
	
	
	public byte[] getBytesFromFile(int pos, int size)
	{
		try
		{
			openFile(CopperCubePlayerActivity.lastActitivy);			
			
			if (DataStream == null)
				return null;
			
			DataStream.skipBytes(pos);
			byte[] b = new byte[size];
			DataStream.readFully(b, 0, size);
			
			return b;
		}
		catch(Exception e)
		{
			
		}
		
		return null;
	}
	
	
	private boolean parseFile() throws IOException
	{
		// read header
		int magic = readInt();
		int version = readInt();
		int len = readInt();
		
		Debug.print("Magic:" + magic + " version:" + version + " len:" + len);
		
		
		int tagCount = 0;
		
		while(dataAvailable())
		{
			int tag = readTag();
			
			++tagCount;
			if (tagCount == 1 && tag != EFFT_FLACE_DOCUMENT)
			{
				//Debug.print("Not a flace document, tag read:" + tag.toString());
				return false; // not a flace document
			}
		
			switch(tag)
			{
			case EFFT_FLACE_DOCUMENT:
				readDocument();
				break;
			case EFFT_EMBEDDED_FILES:
				readEmbeddedFiles();
				break;
			default:
				// unknown tag
				SkipToNextTag();
			}
		}
		
		Debug.print("Reading done.");
		DataStream.close();
		DataStream = null;
		return true;
	}
	
	
	private void readDocument() throws IOException
	{
		Debug.print("reading document.");
		
		int nextPosAfterDocumentTag = NextTagPos;
		
		while(dataAvailable() && 
			  getBytesRead() < nextPosAfterDocumentTag)
		{
			int tag = readTag();
			
			switch(tag)
			{
			case EFFT_ATTR_CURRENT_SCENE:
				Document.CurrentScene = readInt();
				break;
			case EFFT_PUBLISH_SETTINGS:
				{
					readPublishSettings();
				}
				break;
			case EFFT_SCENE:
				{
					int scenetype = readInt();
					FlaceScene flacescene = null;

					switch(scenetype)
					{
					case EFST_FREE_3D:
						flacescene = new FlaceFree3dScene();
						readFreeFlaceScene((FlaceFree3dScene)flacescene);
						break;
					case EFST_PANORAMA_CUBE:
						flacescene = new FlacePanoramaScene();
						readPanoramaFlaceScene((FlacePanoramaScene)flacescene);
						break;
					default:
						// unknown scene type
						SkipToNextTag();
					}

					Document.addScene(flacescene);
				}
				break;
			default:
				// unknown tag
				SkipToNextTag();
			}
		}
	}
	
	
	private void readPublishSettings() throws IOException
	{	
		readInt(); // Target
		Config.ApplicationTitle = ReadString(); // application title
		
		int nextPosAfterDocumentTag = NextTagPos;
		
		while(dataAvailable() && 
			  getBytesRead() < nextPosAfterDocumentTag)
		{
			int tag = readTag();
			
			switch(tag)
			{
			case EFFT_PUBLISH_SETTINGS_WIN32:
				SkipToNextTag();
				break;
			case EFFT_PUBLISH_SETTINGS_GENERIC:
				{					 
					int flags = readInt();
					readInt(); // future use
					if (!Config.ShowFPSCounter)
						Config.ShowFPSCounter = (flags & 0x00000001) != 0;
						
					if ((flags & 0x00000002) != 0)
					{
						// loading screen settings
						
						Config.Runtime_LoadingBackgroundColor = readInt(); 					
						Config.Runtime_LoadingText = ReadString();
					}
					
					if ((flags & 0x00000004) != 0)
					{
						ReadString();
					}
				}
				break;
			case EFFT_PUBLISH_SETTINGS_ANDROID:
				{
					int flags = readInt(); // flags
					Document.AndroidDocumentUpdateMode     = readInt();
					Config.Runtime_PreferredOrientationModeIsPortrait = readInt() == 1;
					readInt(); // reserved
					readInt(); // version code 
					
					ReadString(); // app name
					ReadString(); // icon file
					ReadString(); // version name
					
					if ((flags & EATF_HIGH_CHARACTER_ANIMATION_PRECISION) != 0)
						Config.Runtime_LowPrecisionSkinnedAnimation = false;
					
				}
				break;
			default:
				// unknown tag
				SkipToNextTag();
			}
		}
	}
	
	
	private void readEmbeddedFiles() throws IOException
	{
		Debug.print("reading embedded files.");
		
		int nextPosAfterDocumentTag = NextTagPos;
		
		while(dataAvailable() && 
			  getBytesRead() < nextPosAfterDocumentTag)
		{
			int tag = readTag();
			
			switch(tag)
			{
			case EFFT_EMBEDDED_FILE:
				{
					int flags = readInt();
					String name = ReadString();
					int filesize = readInt();
					
					Debug.print("reading embedded file " + name + " size: " + filesize);
					
					if ((flags & EFEF_TEXTURE) != 0)
					{							
						FlaceTexture texture =  TheTextureManager.getTextureFromTextureReference(name, true);
						texture.DirectDataSource = new byte[filesize];
						texture.IsEmbedded = true;
						texture.ReadOffsetStart = BytesRead;
						texture.BytesSize = filesize;
						
						boolean bLazyLoading = true;// to increase loading speed, and to load textures only on demand, we load textures later.
						
						if (bLazyLoading)
						{
							texture.Loaded = true;
							texture.usedInstanceId = -2;
							
							DataStream.skipBytes(filesize);
							this.BytesRead += filesize;
						}
						else
						{
							// load now
							this.BytesRead += filesize;
							DataStream.readFully(texture.DirectDataSource, 0, filesize);
									
							texture.startLoadingFromDirectDataSource();
						}
					}
					else
					if ((flags & EFEF_SOUND) != 0)
					{
						//SoundRef sound = TheSoundManager.getSoundFromSoundName(name, true);						
						//sound.fileoffset = this.BytesRead;
						//sound.sizebytes = filesize;
						
						SoundRef sound = TheSoundManager.loadSound(name, this.BytesRead, filesize);
												
						DataStream.skipBytes(filesize);
						this.BytesRead += filesize;
						
						// sound.DirectDataSource = new byte[filesize];
						//this.BytesRead += filesize;
						//Data.readFully(sound.DirectDataSource, 0, filesize);
					}
					else
					if ((flags & EFEF_SKINNED_MESH) != 0)
					{
						AnimatedMesh m = TheMeshCache.getMeshFromName(name);
						SkinnedMesh skinned = (m instanceof SkinnedMesh) ? (SkinnedMesh)m : null;
						if (skinned != null)
							readSkinnedMesh(skinned, filesize);
					}
					else
					if ((flags & EFEF_JS_EXTENSION_SCRIPT) != 0)
					{						
						String scriptContent = null;
						
						try
						{
							scriptContent = readUTFBytes(filesize);
						}
						catch(Exception err)
						{
							System.out.println("error reading embedded script" + err);
						}		
						
						if (scriptContent != null)
						{
							ScriptingInterface sc = ScriptingInterface.getScriptingInterface();
							sc.executeCode(scriptContent, name);
						}
					}
				
					SkipToNextTag();
				}
				break;
			default:
				// unknown tag
				SkipToNextTag();
			}
		}
	}
	
	
	private void readFlaceScene(FlaceScene scene) throws IOException
	{
		int tag = readTag();
		if (tag == EFFT_SCENE_BASE_DATA)
		{
			scene.Name = ReadString();
			scene.BackgroundColor = readInt(); 
		}
		else
		{
			// to be correct, we would have to skip now here.
			// with this call:
			// JumpBackFromTagReading();
			// But in android, seeking isn't possible unless you create RandomAccessFile, and this is the only place. So throw out error.
			Debug.print("Error reading 3D scene");
			SkipToNextTag();
		}
	}

	
	private void readFreeFlaceScene(FlaceFree3dScene scene) throws IOException
	{
		Debug.print("reading free3d scene.");
		
		int nextPosAfterDocumentTag = NextTagPos;
		
		readFlaceScene(scene);			
		
		while(dataAvailable() && 
			  getBytesRead() < nextPosAfterDocumentTag)
		{
			int tag = readTag();
			
			switch(tag)
			{
			case EFFT_ATTR_DEFAULT_CAMERA_POS:
				{
					// read default pos
					scene.DefaultCameraPos = Read3DVectF();
					scene.DefaultCameraTarget = Read3DVectF();
				}
				break;
			case EFFT_SCENE_GRAPH:
				{
					ReadSceneGraph(scene);		
				}
				break;
			case EFFT_ATTR_GRAVITY_VALUE:
				{
					scene.TheSceneManager.Gravity = readFloat();
				}
				break;
			case EFFT_ATTR_FOG_DATA:
				{
					scene.TheSceneManager.FogEnabled = readBoolean();
					scene.TheSceneManager.FogDensity = readFloat();
					scene.TheSceneManager.FogColor = readInt(); 
				}
				break;
			case EFFT_ATTR_WIND_VALUES:
				{
					readBoolean();
					scene.TheSceneManager.WindSpeed = readFloat();
					scene.TheSceneManager.WindStrength = readFloat(); 
				}				
				break;			
			default:
				// unknown tag
				Debug.print("unknown tag in free3d scene:" + tag);
				SkipToNextTag();
			}
		}
		
		//SkipToNextTag();
	}
	
	
	private void readPanoramaFlaceScene(FlacePanoramaScene scene) throws IOException
	{
		Debug.print("reading panorama scene.");
		
		int nextPosAfterDocumentTag = NextTagPos;
		
		readFlaceScene(scene);			
		
		while(dataAvailable() && 
			  getBytesRead() < nextPosAfterDocumentTag)
		{
			int tag = readTag();
			
			switch(tag)
			{
			case EFFT_ATTR_INTERFACETEXTURE:
				scene.InterfaceTexture = ReadTextureRef();
				break;
			case EFFT_ATTR_HOTSPOT_SIZE:
				scene.DefaultHotspotWidth = readInt();
				scene.DefaultHotspotHeight = readInt();
				break;
			case EFFT_ATTR_ZOOM_SETTINGS:
				scene.MinZoom = readInt();
				scene.MaxZoom = readInt();
				scene.ZoomEnabled = readBoolean();
				break;
			case EFFT_SCENE_GRAPH:
				{
					ReadSceneGraph(scene);		
				}
				break;
			default:
				// unknown tag
				Debug.print("unknown tag in panorama scene:" + tag);
				SkipToNextTag();
			}
		}
		
		//SkipToNextTag();
	}
	
	
	private void ReadSceneGraph(FlaceScene scene) throws IOException
	{
		Debug.print("reading scene graph.");
		
		int nextPosAfterDocumentTag = NextTagPos;
		
		while(dataAvailable() && 
			  getBytesRead() < nextPosAfterDocumentTag)
		{
			int tag = readTag();
			
			switch(tag)
			{
			case EFFT_SCENE_NODE:
				{
					ReadSceneNode(scene, scene.RootNode, scene.TheSceneManager, 0);		
				}
				break;
			default:
				// unknown tag
				SkipToNextTag();
			}
		}
	}
	
	
	private void ReadSceneNode(FlaceScene scene,SceneNode node,SceneManager mgr,int depth) throws IOException
	{
		if (node == null)
		{
			Debug.print("error, node was null.");
			return;
		}
		
		int nextPosAfterDocumentTag = NextTagPos;

		int nodeType = readInt();
		int nodeId = readInt();
		String name= ReadString();
		Vect3dF pos = Read3DVectF();
		Vect3dF rot = Read3DVectF();
		Vect3dF scale = Read3DVectF();
		boolean bIsVisible = readBoolean();
		int culling = readInt();
		
		SceneNode lastCreatedSceneNode = null;
		int materialCountRead = 0;

		if (depth == 0)
		{
			// if this is the root, set attributes at least

			node.Visible = bIsVisible;
			node.Name = name;
			node.Culling = culling;
		}
		
		while(dataAvailable() && 
			  getBytesRead() < nextPosAfterDocumentTag)
		{
			int tag = readTag();
			
			switch(tag)
			{
			case EFFT_SCENE_NODE:
				{
					ReadSceneNode(scene, (lastCreatedSceneNode != null) ? lastCreatedSceneNode : node, node.TheSceneManager, depth+1);		
				}
				break;
			case EFFT_SCENE_NODE_SPECIFIC_DATA:
				{
					switch(nodeType)
					{
					case EFSNT_FLACE_SKY_BOX:
						{
							FlaceSkyBoxSceneNode flaceSkyNode = new FlaceSkyBoxSceneNode();

							flaceSkyNode.Type = nodeType;
							flaceSkyNode.Pos = pos;
							flaceSkyNode.Rot = rot;
							flaceSkyNode.Scale = scale;
							flaceSkyNode.Visible = bIsVisible;
							flaceSkyNode.Name = name;
							flaceSkyNode.Culling = culling;
							flaceSkyNode.TheSceneManager = mgr;
							flaceSkyNode.Id = nodeId;

							readFlaceMeshNode(flaceSkyNode);

							node.addChild(flaceSkyNode);
							lastCreatedSceneNode = flaceSkyNode;
							lastCreatedSceneNode.updateAbsolutePosition();
						}
						break;
					case EFSNT_FLACE_MESH:
						{							
							FlaceMeshSceneNode flaceMeshNode = new FlaceMeshSceneNode();

							flaceMeshNode.Type = nodeType;
							flaceMeshNode.Pos = pos;
							flaceMeshNode.Rot = rot;
							flaceMeshNode.Scale = scale;
							flaceMeshNode.Visible = bIsVisible;
							flaceMeshNode.Name = name;
							flaceMeshNode.Culling = culling;
							flaceMeshNode.TheSceneManager = mgr;
							flaceMeshNode.Id = nodeId;

							readFlaceMeshNode(flaceMeshNode);

							node.addChild(flaceMeshNode);
							lastCreatedSceneNode = flaceMeshNode;
							lastCreatedSceneNode.updateAbsolutePosition();
						}
						break;
					case EFSNT_FLACE_ANIMATED_MESH:
						{
							FlaceAnimatedMeshSceneNode flaceAnimatedMeshNode = new FlaceAnimatedMeshSceneNode();

							flaceAnimatedMeshNode.Type = nodeType;
							flaceAnimatedMeshNode.Pos = pos;
							flaceAnimatedMeshNode.Rot = rot;
							flaceAnimatedMeshNode.Scale = scale;
							flaceAnimatedMeshNode.Visible = bIsVisible;
							flaceAnimatedMeshNode.Name = name;
							flaceAnimatedMeshNode.Culling = culling;
							flaceAnimatedMeshNode.TheSceneManager = mgr;
							flaceAnimatedMeshNode.Id = nodeId;

							readFlaceAnimatedMeshNode(flaceAnimatedMeshNode);

							node.addChild(flaceAnimatedMeshNode);
							lastCreatedSceneNode = flaceAnimatedMeshNode;
							lastCreatedSceneNode.updateAbsolutePosition();
						}
						break;
					case EFSNT_HOTSPOT:
						{
							FlaceHotspotSceneNode flaceHotspotSceneNode = new FlaceHotspotSceneNode(CursorControl, null);
							
							flaceHotspotSceneNode.Type = nodeType;
							flaceHotspotSceneNode.Pos = pos;
							flaceHotspotSceneNode.Rot = rot;
							flaceHotspotSceneNode.Scale = scale;
							flaceHotspotSceneNode.Visible = bIsVisible;
							flaceHotspotSceneNode.Name = name;
							flaceHotspotSceneNode.Culling = culling;
							flaceHotspotSceneNode.TheSceneManager = mgr;
							flaceHotspotSceneNode.Id = nodeId;
							
							readFlaceHotspotNode(flaceHotspotSceneNode);
							
							node.addChild(flaceHotspotSceneNode);
							lastCreatedSceneNode = flaceHotspotSceneNode;
							lastCreatedSceneNode.updateAbsolutePosition();
						}
						break;
					case EFSNT_FLACE_BILLBOARD:
						{
							FlaceBillBoardSceneNode flaceBillBoardSceneNode = new FlaceBillBoardSceneNode();
							
							flaceBillBoardSceneNode.Type = nodeType;
							flaceBillBoardSceneNode.Pos = pos;
							flaceBillBoardSceneNode.Rot = rot;
							flaceBillBoardSceneNode.Scale = scale;
							flaceBillBoardSceneNode.Visible = bIsVisible;
							flaceBillBoardSceneNode.Name = name;
							flaceBillBoardSceneNode.Culling = culling;
							flaceBillBoardSceneNode.TheSceneManager = mgr;
							flaceBillBoardSceneNode.Id = nodeId;
							
							readFlaceBillBoardNode(flaceBillBoardSceneNode);
							
							node.addChild(flaceBillBoardSceneNode);
							lastCreatedSceneNode = flaceBillBoardSceneNode;
							lastCreatedSceneNode.updateAbsolutePosition();
						}
						break;
					case EFSNT_FLACE_CAMERA:
						{
							FlaceCameraSceneNode flaceCameraSceneNode = new FlaceCameraSceneNode();
							
							flaceCameraSceneNode.Type = nodeType;
							flaceCameraSceneNode.Pos = pos;
							flaceCameraSceneNode.Rot = rot;
							flaceCameraSceneNode.Scale = scale;
							flaceCameraSceneNode.Visible = bIsVisible;
							flaceCameraSceneNode.Name = name;
							flaceCameraSceneNode.Culling = culling;
							flaceCameraSceneNode.TheSceneManager = mgr;
							flaceCameraSceneNode.Id = nodeId;
							
							readFlaceCameraNode(flaceCameraSceneNode);
							
							node.addChild(flaceCameraSceneNode);
							lastCreatedSceneNode = flaceCameraSceneNode;
							lastCreatedSceneNode.updateAbsolutePosition();
						}
						break;
					case EFSNT_FLACE_LIGHT:
						{
							FlaceLightSceneNode flaceLightSceneNode = new FlaceLightSceneNode();
							
							flaceLightSceneNode.Type = nodeType;
							flaceLightSceneNode.Pos = pos;
							flaceLightSceneNode.Rot = rot;
							flaceLightSceneNode.Scale = scale;
							flaceLightSceneNode.Visible = bIsVisible;
							flaceLightSceneNode.Name = name;
							flaceLightSceneNode.Culling = culling;
							flaceLightSceneNode.TheSceneManager = mgr;
							flaceLightSceneNode.Id = nodeId;
							
							readFlaceLightNode(flaceLightSceneNode);
							
							node.addChild(flaceLightSceneNode);
							lastCreatedSceneNode = flaceLightSceneNode;
							lastCreatedSceneNode.updateAbsolutePosition();
						}
						break;
					case EFSNT_FLACE_3D_SOUND:
						{
							Flace3DSoundSceneNode flace3DSoundSceneNode = new Flace3DSoundSceneNode(TheSoundManager);
							
							flace3DSoundSceneNode.Type = nodeType;
							flace3DSoundSceneNode.Pos = pos;
							flace3DSoundSceneNode.Rot = rot;
							flace3DSoundSceneNode.Scale = scale;
							flace3DSoundSceneNode.Visible = bIsVisible;
							flace3DSoundSceneNode.Name = name;
							flace3DSoundSceneNode.Culling = culling;
							flace3DSoundSceneNode.TheSceneManager = mgr;
							flace3DSoundSceneNode.Id = nodeId;
							
							readFlace3DSoundNode(flace3DSoundSceneNode);
							
							node.addChild(flace3DSoundSceneNode);
							lastCreatedSceneNode = flace3DSoundSceneNode;
							lastCreatedSceneNode.updateAbsolutePosition();
						}
						break;
					case EFSNT_FLACE_PATH:
						{
							FlacePathSceneNode flacePathSceneNode = new FlacePathSceneNode();
							
							flacePathSceneNode.Type = nodeType;
							flacePathSceneNode.Pos = pos;
							flacePathSceneNode.Rot = rot;
							flacePathSceneNode.Scale = scale;
							flacePathSceneNode.Visible = bIsVisible;
							flacePathSceneNode.Name = name;
							flacePathSceneNode.Culling = culling;
							flacePathSceneNode.TheSceneManager = mgr;
							flacePathSceneNode.Id = nodeId;
							
							readFlacePathNode(flacePathSceneNode);
							
							node.addChild(flacePathSceneNode);
							lastCreatedSceneNode = flacePathSceneNode;
							lastCreatedSceneNode.updateAbsolutePosition();
						}
						break;
					case EFSNT_FLACE_DUMMY_TRANS:
						{
							FlaceDummyTransformationSceneNode flaceTransformationSceneNode = new FlaceDummyTransformationSceneNode();
							
							flaceTransformationSceneNode.Type = nodeType;
							flaceTransformationSceneNode.Pos = pos;
							flaceTransformationSceneNode.Rot = rot;
							flaceTransformationSceneNode.Scale = scale;
							flaceTransformationSceneNode.Visible = bIsVisible;
							flaceTransformationSceneNode.Name = name;
							flaceTransformationSceneNode.Culling = culling;
							flaceTransformationSceneNode.TheSceneManager = mgr;
							flaceTransformationSceneNode.Id = nodeId;
							
							readFlaceTransformationNode(flaceTransformationSceneNode);
							
							node.addChild(flaceTransformationSceneNode);
							lastCreatedSceneNode = flaceTransformationSceneNode;
						}
						break;
					case EFSNT_FLACE_2D_OVERLAY:
						{
							Flace2DOverlaySceneNode flace2dnode = new Flace2DOverlaySceneNode(CursorControl);
							
							flace2dnode.Type = nodeType;
							flace2dnode.Pos = pos;
							flace2dnode.Rot = rot;
							flace2dnode.Scale = scale;
							flace2dnode.Visible = bIsVisible;
							flace2dnode.Name = name;
							flace2dnode.Culling = culling;
							flace2dnode.TheSceneManager = mgr;
							flace2dnode.Id = nodeId;
							
							readFlace2DOverlay(flace2dnode);
							
							node.addChild(flace2dnode);
							lastCreatedSceneNode = flace2dnode;
						}
						break;
					case EFSNT_FLACE_PARTICLE_SYSTEM:
						{
							FlaceParticleSystemSceneNode flaceparticlenode = new FlaceParticleSystemSceneNode();
							
							flaceparticlenode.Type = nodeType;
							flaceparticlenode.Pos = pos;
							flaceparticlenode.Rot = rot;
							flaceparticlenode.Scale = scale;
							flaceparticlenode.Visible = bIsVisible;
							flaceparticlenode.Name = name;
							flaceparticlenode.Culling = culling;
							flaceparticlenode.TheSceneManager = mgr;
							flaceparticlenode.Id = nodeId;
							
							readFlaceParticleSceneNode(flaceparticlenode);
							
							node.addChild(flaceparticlenode);
							lastCreatedSceneNode = flaceparticlenode;
						}
						break;
					case EFSNT_FLACE_2D_MOBILEINPUT:
						{
							Flace2DMobileInputNode flace2dnode = new Flace2DMobileInputNode(CursorControl, mgr);
							
							flace2dnode.Type = nodeType;
							flace2dnode.Pos = pos;
							flace2dnode.Rot = rot;
							flace2dnode.Scale = scale;
							flace2dnode.Visible = bIsVisible;
							flace2dnode.Name = name;
							flace2dnode.Culling = culling;
							flace2dnode.TheSceneManager = mgr;
							flace2dnode.Id = nodeId;
							
							readFlace2DMobileInput(flace2dnode);
							
							node.addChild(flace2dnode);
							lastCreatedSceneNode = flace2dnode;
						}
						break;
					case EFSNT_FLACE_TERRAIN:
						{
							FlaceTerrainSceneNode terrainscenenode = new FlaceTerrainSceneNode();
						
							terrainscenenode.Type = nodeType;
							terrainscenenode.Pos = pos;
							terrainscenenode.Rot = rot;
							terrainscenenode.Scale = scale;
							terrainscenenode.Visible = bIsVisible;
							terrainscenenode.Name = name;
							terrainscenenode.Culling = culling;
							terrainscenenode.Id = nodeId;
							terrainscenenode.TheSceneManager = mgr;
														
							terrainscenenode.Box = Read3DBoxF();
										
							node.addChild(terrainscenenode);
							lastCreatedSceneNode = terrainscenenode;
							lastCreatedSceneNode.updateAbsolutePosition();
							
							SkipToNextTag(); // ignore all data of terrain node
						}
						break;
					case EFSNT_FLACE_WATER:
						{
							WaterSurfaceSceneNode waterNode = new WaterSurfaceSceneNode();
	
							waterNode.Type = nodeType;
							waterNode.Pos = pos;
							waterNode.Rot = rot;
							waterNode.Scale = scale;
							waterNode.Visible = bIsVisible;
							waterNode.Name = name;
							waterNode.Culling = culling;
							waterNode.Id = nodeId;
							waterNode.TheSceneManager = mgr;
	
							readWaterNode(waterNode);
	
							node.addChild(waterNode);
							lastCreatedSceneNode = waterNode;
							lastCreatedSceneNode.updateAbsolutePosition();
						}
						break;
					default: 
						{
							if (depth == 0)
							{
								// root scene node, read ambient color
								mgr.setAmbientLight(ReadColorF());
							}
							
							// unknown node type
							SkipToNextTag();
						}
						break;
					}
				}
				break;
			case EFFT_MATERIAL:
				{
					Material readMat = ReadMaterial();
					
					//Debug.print("Read additional mat" + readMat.Tex1.Name);
											
					if (lastCreatedSceneNode != null && lastCreatedSceneNode.getMaterial(materialCountRead) != null)
						lastCreatedSceneNode.getMaterial(materialCountRead).setFrom(readMat);
					
					++materialCountRead;
				}
				break;
			case EFFT_ANIMATOR:
				{
					SceneNode nodeForAnimator = lastCreatedSceneNode;
					if (nodeForAnimator == null && depth == 0)
						nodeForAnimator = mgr.getRootSceneNode();
					
					ReadAnimator(nodeForAnimator, mgr);
				}
				break;
			default:
				// unknown tag
				SkipToNextTag();
			}
		}
		
		if (lastCreatedSceneNode != null)
			lastCreatedSceneNode.onDeserializedWithChildren();
	}
	
	private void readWaterNode(WaterSurfaceSceneNode waterNode) throws IOException
	{
		readInt(); // flags
		waterNode.Details = readInt();
		waterNode.WaterFlowDirection.X = readFloat();
		waterNode.WaterFlowDirection.Y = readFloat();
		waterNode.WaveLength = readFloat();
		waterNode.WaveHeight = readFloat();
		waterNode.WaterColor = readInt();
		waterNode.ColorWhenUnderwater = readBoolean();
		waterNode.UnderWaterColor = readInt();
						
		readFlaceMeshNode(waterNode);
	}
	
	private void readFlaceParticleSceneNode(FlaceParticleSystemSceneNode node) throws IOException
	{
		node.Direction = Read3DVectF();
		
		node.MaxAngleDegrees = readInt();

		node.EmittArea = Read3DVectF();

		node.MinLifeTime = readInt();
		node.MaxLifeTime = readInt();

		node.MaxParticles = readInt();
		node.MinParticlesPerSecond = readInt();
		node.MaxParticlesPerSecond = readInt();

		node.MinStartColor = readInt();
		node.MaxStartColor = readInt();

		node.MinStartSizeX = readFloat();
		node.MinStartSizeY = readFloat();
		node.MaxStartSizeX = readFloat();
		node.MaxStartSizeY = readFloat();

		int flags = readInt();

		if ((flags & 0x00000001) != 0)
		{
			node.FadeOutAffector = true;
			node.FadeOutTime = readInt();
			node.FadeTargetColor = readInt();
		}
		else
			node.FadeOutAffector = false;

		if ((flags & 0x00000002) != 0)
		{
			node.GravityAffector = true;
			node.GravityAffectingTime = readInt();
			node.Gravity = Read3DVectF();
		}
		else
			node.GravityAffector = false;

		if ((flags & 0x00000004) != 0)
		{
			node.ScaleAffector = true;
			node.ScaleToX = readFloat();
			node.ScaleToY = readFloat();
		}
		else
			node.ScaleAffector = false;
	}		
	
	
	private void readFlace2DMobileInput(Flace2DMobileInputNode node) throws IOException
	{
		readInt();  // for future use
		node.SizeModeIsAbsolute = readBoolean();

		if (node.SizeModeIsAbsolute)
		{
			node.PosAbsoluteX = readInt();
			node.PosAbsoluteY = readInt();
			node.SizeAbsoluteWidth = readInt();
			node.SizeAbsoluteHeight = readInt();
		}
		else
		{
			node.PosRelativeX = readFloat();
			node.PosRelativeY = readFloat();
			node.SizeRelativeWidth = readFloat();
			node.SizeRelativeHeight = readFloat();
		}

		node.ShowBackGround = readBoolean();
		node.BackGroundColor = readInt();

		node.Tex = ReadTextureRef();
		node.TexHover = ReadTextureRef();
		node.RetainAspectRatio = readBoolean();
		
		node.CursorTex = ReadTextureRef();
		node.InputMode = readInt();
		
		if (node.InputMode == 1) // specific key
		{
			node.KeyCode = readInt();
		}
	}
	
	private void readFlace2DOverlay(Flace2DOverlaySceneNode node) throws IOException
	{
		readInt();  // for future use
		
		node.SizeModeIsAbsolute = readBoolean();

		if (node.SizeModeIsAbsolute)
		{
			node.PosAbsoluteX = readInt();
			node.PosAbsoluteY = readInt();
			node.SizeAbsoluteWidth = readInt();
			node.SizeAbsoluteHeight = readInt();
		}
		else
		{
			node.PosRelativeX = readFloat();
			node.PosRelativeY = readFloat();
			node.SizeRelativeWidth = readFloat();
			node.SizeRelativeHeight = readFloat();
		}

		node.ShowBackGround = readBoolean();
		node.BackGroundColor = readInt();

		node.Tex = ReadTextureRef();
		node.TexHover = ReadTextureRef();
		node.RetainAspectRatio = readBoolean();

		node.DrawText = readBoolean();
		node.TextAlignment = readByte(); 
		node.Text = ReadString();
		node.FontName = ReadString();
		node.TextColor = readInt();

		node.AnimateOnHover = readBoolean();
		node.OnHoverSetFontColor = readBoolean();
		node.HoverFontColor = readInt();
		node.OnHoverSetBackgroundColor = readBoolean();
		node.HoverBackgroundColor = readInt();
		node.OnHoverDrawTexture = readBoolean();
	}
	
	private void readFlaceTransformationNode(FlaceDummyTransformationSceneNode flaceTransformationSceneNode) throws IOException
	{
		flaceTransformationSceneNode.Box = Read3DBoxF();
		
		for (int i=0; i<16; ++i)
		{
			flaceTransformationSceneNode.RelativeTransformationMatrix.setByIndex(i, readFloat());
		}
	}
	
	private void readFlacePathNode(FlacePathSceneNode flacePathNode) throws IOException
	{
		flacePathNode.Box = Read3DBoxF();
		flacePathNode.Tightness = readFloat();
		flacePathNode.IsClosedCircle = readBoolean();	
		readInt(); // for future use
		
		int countNodes = readInt(); 
		
		for (int i=0; i<countNodes; ++i)
			flacePathNode.Nodes.add(Read3DVectF());
	}
	
	
	private void readFlace3DSoundNode(Flace3DSoundSceneNode flace3DSoundNode) throws IOException
	{
		flace3DSoundNode.Box = Read3DBoxF();
		flace3DSoundNode.TheSound = ReadSoundRef();
		flace3DSoundNode.MinDistance = readFloat();
		flace3DSoundNode.MaxDistance = readFloat();
		flace3DSoundNode.PlayMode = readInt();
		flace3DSoundNode.DeleteWhenFinished = readBoolean();	
		flace3DSoundNode.MaxTimeInterval = readInt();
		flace3DSoundNode.MinTimeInterval = readInt();
		flace3DSoundNode.Volume = readFloat();
		flace3DSoundNode.PlayAs2D = readBoolean();	
		readInt(); // for future use
	}
	
	private void readFlaceLightNode(FlaceLightSceneNode flaceLightSceneNode) throws IOException
	{
		flaceLightSceneNode.Box = Read3DBoxF();	

		int t = readInt(); // type
		if (t == 2)
			flaceLightSceneNode.LightData.IsDirectional = true;
		
		//flaceLightSceneNode.LightData.color = ReadColorFAsInt();
		flaceLightSceneNode.LightData.color = ReadColorF();
		ReadColorFAsInt(); // specular color
		readBoolean(); // cast shadows
		flaceLightSceneNode.LightData.Direction = Read3DVectF();
		float radius = readFloat();
		
		flaceLightSceneNode.LightData.radius = radius;
		if (radius != 0.0)
			flaceLightSceneNode.LightData.attenuation = 1.0f / radius;
	}
	
	
	private void readFlaceCameraNode(FlaceCameraSceneNode flaceCameraSceneNode) throws IOException
	{
		flaceCameraSceneNode.Box = Read3DBoxF();	
		flaceCameraSceneNode.Target = Read3DVectF();			
		flaceCameraSceneNode.UpVector = Read3DVectF();			
		flaceCameraSceneNode.Fovy = readFloat();			
		flaceCameraSceneNode.Aspect = readFloat();			
		flaceCameraSceneNode.ZNear = readFloat();			
		flaceCameraSceneNode.ZFar = readFloat();			
		flaceCameraSceneNode.Active = readBoolean();	

		flaceCameraSceneNode.recalculateProjectionMatrix();
	}
	
	private void readFlaceBillBoardNode(FlaceBillBoardSceneNode billboardsceneNode) throws IOException
	{
		billboardsceneNode.Box = Read3DBoxF();			
		billboardsceneNode.SizeX = readFloat();
		billboardsceneNode.SizeY = readFloat();
		
		int flags = readByte(); 
		billboardsceneNode.IsVertical = (flags & 0x02) != 0;
	}
	
	
	private void readFlaceHotspotNode(FlaceHotspotSceneNode hotspotsceneNode) throws IOException
	{
		//Debug.print("reading flace hotspot scene node.");
		
		int nextPosAfterDocumentTag = NextTagPos;
		
		hotspotsceneNode.Box = Read3DBoxF();
		hotspotsceneNode.Width = readInt();
		hotspotsceneNode.Height = readInt();
		
		while(dataAvailable() && 
			  getBytesRead() < nextPosAfterDocumentTag)
		{
			int tag = readTag();
			
			switch(tag)
			{
			case EFFT_HOTSPOT:
				{
					hotspotsceneNode.HotspotData = readHotspotData();
				}
				break;
			default:
				// unknown tag
				SkipToNextTag();
			}
		}
	}
	
	
	private Hotspot readHotspotData() throws IOException
	{
		//Debug.print("reading hotspot data.");
		
		int nextPosAfterDocumentTag = NextTagPos;
		
		Hotspot ret = new Hotspot();
		
		ret.caption = ReadString();
		ret.TheTexture = ReadTextureRef();
		Read2DVectF(); // rel pos 2d
		readInt(); // HotspotRelObjectID
		ret.dateLimit = ReadString();
		ret.useDateLimit = readBoolean();
		
		while(dataAvailable() && 
			  getBytesRead() < nextPosAfterDocumentTag)
		{
			int tag = readTag();
			
			switch(tag)
			{
			case EFFT_SIMPLE_ACTION_JSCRIPT:
				{
					ret.bExecuteJavaScript = true;
					ret.executeJavaScript = ReadString();
				}
				break;
			case EFFT_SIMPLE_ACTION_GOTOSCENE:
				{
					ret.bGotoScene = true;
					ret.gotoScene = ReadString();
				}
				break;
			case EFFT_SIMPLE_ACTION_OPENSITE:
				{
					ret.bOpenWebsite = true;
					ret.website = ReadString();
					ret.websiteTarget = ReadString();
				}
				break;
			default:
				// unknown tag
				SkipToNextTag();
			}
		}
		
		return ret;
	}
	
	
	private void readFlaceAnimatedMeshNode(FlaceAnimatedMeshSceneNode flaceAnimatedMeshNode) throws IOException
	{
		//Debug.print("reading flace animated mesh scene node.");
		
		flaceAnimatedMeshNode.Box = Read3DBoxF();
		readBoolean(); // read only materials
		readInt(); // for future use
		
		int startFrame = readInt();
		int endFrame = readInt();
		flaceAnimatedMeshNode.FramesPerSecond = readFloat();
		readByte(); // joint mode
		flaceAnimatedMeshNode.Looping = readBoolean();
		int flags = readInt(); // flags
		
		if (flags == 0)
		{
			// 0 == saved pre coppercube 5, enable animation blending by default (it wasn't existing before)
			
			flaceAnimatedMeshNode.BlendTimeMs = 250;
			flaceAnimatedMeshNode.AnimationBlendingEnabled = true;
		}
		else 
		if ((flags & 0x00000001) != 0)
		{
			// saved with coppercube 5 or later, read animation blending settings
			
			flaceAnimatedMeshNode.BlendTimeMs = readInt();
			flaceAnimatedMeshNode.AnimationBlendingEnabled = flaceAnimatedMeshNode.BlendTimeMs > 0;
		}
	
		// in android and flash, the skinned mesh will be readed afterwards only. So link this later
		flaceAnimatedMeshNode.setMesh(ReadAnimatedMeshRef(flaceAnimatedMeshNode));
		//flaceAnimatedMeshNode.setFrameLoop(startFrame, endFrame);
		flaceAnimatedMeshNode.StartFrame = startFrame;
		flaceAnimatedMeshNode.EndFrame = endFrame;
		
		if ((flags & 0x00000002) != 0)
		{
			int animatedDummySceneNodeCount = readInt();
			for (int i=0; i<animatedDummySceneNodeCount; ++i)
			{
				SAnimatedDummySceneNodeChild d = new SAnimatedDummySceneNodeChild();
				d.NodeIDToLink = readInt();
				d.JointIdx = readInt();				
				flaceAnimatedMeshNode.AnimatedDummySceneNodes.add(d);
			}
		}
	}
	
	
	private void readFlaceMeshNode(FlaceMeshSceneNode flaceMeshNode) throws IOException
	{			
		//Debug.print("reading flace mesh scene node.");
		
		int nextPosAfterDocumentTag = NextTagPos;
		
		flaceMeshNode.Box = Read3DBoxF();
		readBoolean(); // read only materials
		readBoolean(); // shadows
		flaceMeshNode.DoesCollision = readBoolean(); // collision
		readBoolean(); // occludes light
		
		while(dataAvailable() && 
			  getBytesRead() < nextPosAfterDocumentTag)
		{
			int tag = readTag();
			
			switch(tag)
			{
			case EFFT_MESH:
				{
					Mesh m = ReadMesh();		
					flaceMeshNode.OwnedMesh = m;
				}
				break;
			default:
				// unknown tag
				SkipToNextTag();
			}
		}
	}
	
	
	private Mesh ReadMesh() throws IOException
	{
		//Debug.print("reading mesh.");
		
		Mesh m = new Mesh();
		
		m.Box = Read3DBoxF();
		
		int nextPosAfterDocumentTag = NextTagPos;
		
		while(dataAvailable() && 
			  getBytesRead() < nextPosAfterDocumentTag)
		{
			int tag = readTag();
			
			switch(tag)
			{
			case EFFT_MESH_BUFFER:
				{
					MeshBuffer buffer = ReadMeshBuffer();		
					if (buffer != null)
					{
						m.AddMeshBuffer(buffer);
					}
				}
				break;
			default:
				// unknown tag
				SkipToNextTag();
			}
		}
		
		return m;			
	}
	
	
	private MeshBuffer ReadMeshBuffer() throws IOException
	{
		//Debug.print("reading mesh buffer.");
		
		MeshBuffer mbuffer = new MeshBuffer();
		
		mbuffer.Box = Read3DBoxF();
		
		int nextPosAfterDocumentTag = NextTagPos;
		
		while(dataAvailable() && 
			  getBytesRead() < nextPosAfterDocumentTag)
		{
			int tag = readTag();
			
			switch(tag)
			{
			case EFFT_MATERIAL:
				{
					mbuffer.Mat = ReadMaterial();
				}
				break;
			case EFFT_INDICES:
				{
					// index count
					int indexCount = CurrentTagSize / 2;
					mbuffer.Indices = new int[indexCount];
					
					//Debug.print("Loaded " + indexCount + " indices");
					
					for (int iidx=0; iidx<indexCount; ++iidx)
						mbuffer.Indices[iidx] = readUnsignedShort();
				}
				break;
			case EFFT_VERTICES_STANDARD:
				{
					int stdvertexCount = CurrentTagSize / 36;
					mbuffer.VertexType = MeshBuffer.EVT_STANDARD;
					mbuffer.Vertices = new S3DVertexUnified[stdvertexCount];
					
					//Debug.print("Loaded " + stdvertexCount + " vertices");
					
					for (int vstdidx=0; vstdidx<stdvertexCount; ++vstdidx)
					{
						S3DVertexUnified vtxstd = new S3DVertexUnified();
						
						vtxstd.Pos = Read3DVectF();
						vtxstd.Normal = Read3DVectF();
						vtxstd.Color = readInt();
						vtxstd.TCoords = Read2DVectF();
						vtxstd.TCoords2 = new Vect2dF();
						
						mbuffer.Vertices[vstdidx] = vtxstd;
					}
				}
				break;
			case EFFT_VERTICES_2TCOORDS:
				{
					int tcordsvertexCount = CurrentTagSize / 44;
					mbuffer.VertexType = MeshBuffer.EVT_2TCOORDS;
					mbuffer.Vertices = new S3DVertexUnified[tcordsvertexCount];
					
					//Debug.print("Loaded " + tcordsvertexCount + " vertices");
					
					for (int vstdtcrd=0; vstdtcrd<tcordsvertexCount; ++vstdtcrd)
					{
						S3DVertexUnified vtxtan = new S3DVertexUnified(); //S3DVertex2TCoords();
						
						vtxtan.Pos = Read3DVectF();
						vtxtan.Normal = Read3DVectF();
						vtxtan.Color = readInt();
						vtxtan.TCoords = Read2DVectF();
						vtxtan.TCoords2 = Read2DVectF();
						
						mbuffer.Vertices[vstdtcrd] = vtxtan;
					}
				}
				break;
			case EFFT_VERTICES_TANGENTS:
				{
					int tangentvertexCount = CurrentTagSize / 60;
					mbuffer.VertexType = MeshBuffer.EVT_TANGENTS;
					mbuffer.Vertices = new S3DVertexUnified[tangentvertexCount];
					
					mbuffer.Binormals = new Vect3dF[tangentvertexCount];
					mbuffer.Tangents = new Vect3dF[tangentvertexCount];
					
					//Debug.print("Loaded " + tangentvertexCount + " vertices");
					
					for (int vtangtcrd=0; vtangtcrd<tangentvertexCount; ++vtangtcrd)
					{
						S3DVertexUnified vtxtang = new S3DVertexUnified(); //S3DVertexTangents();
						
						vtxtang.Pos = Read3DVectF();
						vtxtang.Normal = Read3DVectF();
						vtxtang.Color = readInt();
						vtxtang.TCoords = Read2DVectF();
						vtxtang.TCoords2 = new Vect2dF();	
						
						mbuffer.Binormals[vtangtcrd] = Read3DVectF();
						mbuffer.Tangents[vtangtcrd] = Read3DVectF();
						
						mbuffer.Vertices[vtangtcrd] = vtxtang;
					}
				}
				break;
			default:
				// unknown tag
				SkipToNextTag();
			}
		}
		
		return mbuffer;			
	}
	
	
	private void ReadAnimator(SceneNode node,SceneManager mgr) throws IOException
	{
		if (node == null)
		{
			SkipToNextTag();
			return;
		}
		
		int actionHandlerSaved; // common dummy var
		ActionHandler ahandler; // common dummy var
		
		int animtype = readInt();
		Animator animator = null;
		int flags = 0;
		
		switch(animtype)
		{
		case 100: // rotation animator
			{
				AnimatorRotation rotanim = new AnimatorRotation();
				rotanim.Rotation = Read3DVectF();	
				animator = rotanim;	
			}
			break;
		case 101: // AnimatorFlyStraight
			{
				AnimatorFlyStraight flysanim = new AnimatorFlyStraight();
				flysanim.Start = Read3DVectF();	
				flysanim.End = Read3DVectF();	
				flysanim.TimeForWay = readInt();	
				flysanim.Loop = readBoolean();	
				flysanim.recalculateImidiateValues();
				animator = flysanim;	
			}
			break;
		case 102: // fly circle
			{
				AnimatorFlyCircle flycircle = new AnimatorFlyCircle();
				flycircle.Center = Read3DVectF();	
				flycircle.Direction = Read3DVectF();	
				flycircle.Radius = readFloat();	
				flycircle.Speed = readFloat();	
				flycircle.init();
				animator = flycircle;	
			}
			break;
		case 103: // collision response
			{
				AnimatorCollisionResponse coll = new AnimatorCollisionResponse();
				coll.Radius = Read3DVectF();	
				readFloat();	
				coll.AffectedByGravity = !Core.equals(readFloat(), 0.0f);	
				readFloat();
				coll.Translation = Read3DVectF();	

				flags = this.readInt();
				this.readInt();
				this.readInt();
				
				if ((flags & 0x00000001) != 0) 
					coll.UseInclination = true;
				
				coll.SlidingSpeed = readFloat();
				animator = coll;	
			}
			break;
		case 104: // camera fps
			{
				CameraSceneNode cam = (CameraSceneNode)node;
				AnimatorCameraFPS fps = new AnimatorCameraFPS(cam, CursorControl);
				fps.MaxVerticalAngle = readFloat();
				fps.moveSpeed = readFloat();
				fps.rotateSpeed = readFloat();
				fps.jumpSpeed = readFloat();
				fps.NoVerticalMovement = readBoolean();
				flags = readInt();	 // flags
				
				if ((flags & 0x00000001) != 0) // MovementOnlyWhenMouseDown
				{
					fps.moveByMouseMove = false;
					fps.moveByMouseDown = true;						
				}
				else
				{
					fps.moveByMouseMove = true;
					fps.moveByMouseDown = false;
				}
				
				// move smoothing
				if ((flags & 0x00000002) != 0)
					fps.MoveSmoothing = readInt();
					
				animator = fps;	
				
				// additionally, ensure the zoom feature will not  the set FoV
				if (cam != null)
				{
					fps.targetZoomValue = Core.radToDeg(cam.Fovy);
					fps.maxZoom = fps.targetZoomValue + 10;
					fps.zoomSpeed = (fps.maxZoom - fps.minZoom) / 50.0f;
					//if (fps.mayZoom)
					//	cam.setFov(Core.degToRad(fps.minZoom));
				}
			}
			break;
		case 105: // model viewer
			{
				AnimatorCameraModelViewer viewer = new AnimatorCameraModelViewer((CameraSceneNode)node, CursorControl);
				viewer.Radius = readFloat();
				viewer.RotateSpeed = readFloat();
				viewer.NoVerticalMovement = readBoolean();
				flags = readInt();	 // reserved for key map
				
				if ((flags & 0x00000002) != 0) // SlideAfterMovementEnd
				{
					viewer.SlideAfterMovementEnd = true;
					viewer.SlidingSpeed = readFloat();
				}
				
				if ((flags & 0x00000004) != 0) // AllowZooming
				{
					viewer.AllowZooming = true;
					viewer.MinZoom = readFloat();
					viewer.MaxZoom = readFloat();
					viewer.ZoomSpeed = readFloat();
				}
				
				animator = viewer;	
			}
			break;
		case 106: // follow path
			{
				AnimatorFollowPath pathFollower = new AnimatorFollowPath(mgr);
				pathFollower.TimeNeeded = readInt();
				pathFollower.LookIntoMovementDirection = readBoolean();
				pathFollower.PathToFollow = ReadString();
				pathFollower.OnlyMoveWhenCameraActive = readBoolean();
				pathFollower.AdditionalRotation = Read3DVectF();
				pathFollower.EndMode = readByte();
				pathFollower.CameraToSwitchTo = ReadString();
				flags = readInt();	
				
				if ((flags & 0x00000001) != 0) // time displacement
					pathFollower.TimeDisplacement = readInt();
				
				if (pathFollower.EndMode == 3 || pathFollower.EndMode == 4)
					pathFollower.TheActionHandler = ReadActionHandlerSection(mgr);
				
				animator = pathFollower;	
			}
			break;
		case 107: // on click do action
			{
				AnimatorOnClick onclickanim = new AnimatorOnClick(mgr, CursorControl);
				onclickanim.BoundingBoxTestOnly = readBoolean();
				onclickanim.CollidesWithWorld = readBoolean();
				readInt(); // for future use
				
				onclickanim.TheActionHandler = ReadActionHandlerSection(mgr);
				
				animator = onclickanim;	
			}
			break;
		case 108: // collision
			{
				AnimatorOnCollide oncollanim = new AnimatorOnCollide(mgr);
				oncollanim.EnterType = readInt();
				oncollanim.ProximityType = readInt();
				oncollanim.Range = readFloat();
				oncollanim.SceneNodeToTest = readInt();
				flags = readInt(); 
				
				if ((flags & 0x00000001) != 0) //  box area
				{
						oncollanim.AreaType = 1;
						oncollanim.RangeBox = Read3DVectF();
				}
					
				oncollanim.TheActionHandler = ReadActionHandlerSection(mgr);
				
				animator = oncollanim;						
			}
			break;
		case 109: // animate textures
			{
				AnimatorAnimateTextures animtexanim = new AnimatorAnimateTextures();
				animtexanim.TextureChangeType = readInt();
				animtexanim.TimePerFrame = readInt();
				animtexanim.TextureIndexToChange = readInt();
				animtexanim.Loop = readBoolean();
				
				int tanimcount = readInt();
				animtexanim.Textures = new ArrayList<FlaceTexture>();
				for (int i =0; i<tanimcount; ++i)
					animtexanim.Textures.add(ReadTextureRef());	

				animator = animtexanim;	
			}
			break;
		case 110: // on mouse move animation
			{					
				AnimatorOnMove onmoveanim = new AnimatorOnMove(mgr, CursorControl);
				onmoveanim.BoundingBoxTestOnly = readBoolean();
				onmoveanim.CollidesWithWorld = readBoolean();
				readInt(); // for future use
								
				onmoveanim.ActionHandlerOnLeave = ReadActionHandlerSection(mgr);
				onmoveanim.ActionHandlerOnEnter = ReadActionHandlerSection(mgr);
				
				animator = onmoveanim;	
			}
			break;
		case 111: // timer animator
			{
				AnimatorTimer timeranim = new AnimatorTimer(mgr);
				timeranim.TickEverySeconds = readInt();
				readInt(); // reserved
				
				timeranim.TheActionHandler = ReadActionHandlerSection(mgr);
				
				animator = timeranim;
			}
			break;
		case 112: // key press animator
			{
				AnimatorOnKeyPress keypressanim = new AnimatorOnKeyPress(mgr);
				keypressanim.KeyPressType = readInt();
				keypressanim.KeyCode = readInt();
				keypressanim.IfCameraOnlyDoIfActive = readBoolean();
				readInt(); // reserved
				
				keypressanim.TheActionHandler = ReadActionHandlerSection(mgr);
									
				animator = keypressanim;
			}
			break;
		case 113: // game aI
			{
				AnimatorGameAI aianim = new AnimatorGameAI(mgr);
				aianim.AIType = readInt();
				aianim.MovementSpeed = readFloat();
				aianim.ActivationRadius = readFloat();
				aianim.CanFly = readBoolean();
				aianim.Health = readInt();
				aianim.Tags = ReadString();
				aianim.AttacksAIWithTags = ReadString();
				aianim.PatrolRadius = (int)readFloat();
				aianim.RotationSpeedMs = readInt();
				aianim.AdditionalRotationForLooking = Read3DVectF();	
				aianim.StandAnimation = ReadString();
				aianim.WalkAnimation = ReadString();
				aianim.DieAnimation = ReadString();
				aianim.AttackAnimation = ReadString();
				
				if (aianim.AIType == 3) //EMT_FOLLOW_PATH_ROUTE
					aianim.PathIdToFollow = readInt();
				
				flags = readInt(); // reserved
				
				if ((flags & 0x00000001) != 0) // patrol wait time is stored
					aianim.PatrolWaitTimeMs = readInt();
				else
				{
					aianim.PatrolWaitTimeMs = 10000;
					if (aianim.MovementSpeed != 0)
						aianim.PatrolWaitTimeMs = (int)(aianim.PatrolRadius / (aianim.MovementSpeed / 1000.0));
				}
				
				aianim.ActionHandlerOnAttack = ReadActionHandlerSection(mgr);
				aianim.ActionHandlerOnActivate = ReadActionHandlerSection(mgr);
				aianim.ActionHandlerOnHit = ReadActionHandlerSection(mgr);
				aianim.ActionHandlerOnDie = ReadActionHandlerSection(mgr);
								
				animator = aianim;
			}
			break;
		case 114: // 3rd person camera
			{
				Animator3rdPersonCamera trdpc = new Animator3rdPersonCamera();
				trdpc.SceneNodeIDToFollow = readInt();
				trdpc.AdditionalRotationForLooking = Read3DVectF();
				trdpc.FollowMode = readInt();
				trdpc.FollowSmoothingSpeed = readFloat();
				trdpc.TargetHeight = readFloat();
				flags = readInt();
				
				if ((flags & 0x00000001) != 0) // collides with world
					trdpc.CollidesWithWorld = true;
				
				animator = trdpc;
			}
			break;
		case 115: // keyboard controlled
			{					
				AnimatorKeyboardControlled keyboardcontrl = new AnimatorKeyboardControlled(mgr, true);
				readInt();
				
				keyboardcontrl.RunSpeed = readFloat();
				keyboardcontrl.MoveSpeed = readFloat();
				keyboardcontrl.RotateSpeed = readFloat();
				keyboardcontrl.JumpSpeed = readFloat();
				
				keyboardcontrl.AdditionalRotationForLooking = Read3DVectF();
				keyboardcontrl.StandAnimation = ReadString();
				keyboardcontrl.WalkAnimation = ReadString();
				keyboardcontrl.JumpAnimation = ReadString();					
				keyboardcontrl.RunAnimation = ReadString();
				
				flags = readInt();	 // flags
				
				if ((flags & 0x00000001) != 0) // DisableWithoutActiveCamera
				{
					keyboardcontrl.DisableWithoutActiveCamera = true;
				}
				
				if ((flags & 0x00000002) != 0) // UseAcceleration
				{
					keyboardcontrl.UseAcceleration = true;
					keyboardcontrl.AccelerationSpeed = this.readFloat();
					keyboardcontrl.DecelerationSpeed = this.readFloat();
				}
				
				if ((flags & 0x00000004) != 0) // PauseAfterJump
				{
					keyboardcontrl.PauseAfterJump = true;
				}
														
				animator = keyboardcontrl;
			}
			break;
		case 116: // AnimatorOnFirstFrame
			{
				AnimatorOnFirstFrame aonfirstframe = new AnimatorOnFirstFrame(mgr);
				aonfirstframe.AlsoOnReload = readBoolean();
				readInt(); // reserved
				
				aonfirstframe.TheActionHandler = ReadActionHandlerSection(mgr);
			
				animator = aonfirstframe;
			}
			break;
		case 117: // ExtensionScript behavior
			{
				AnimatorExtensionScript aextension = new AnimatorExtensionScript(mgr);
				aextension.JsClassName = ReadString();
				readInt(); // reserved
				
				ReadExtensionScriptProperties(aextension.Properties, mgr);
			
				animator = aextension;
			}
			break;
		default:
			SkipToNextTag();
			return;
		}
		
		if (animator != null)
		{
			node.addAnimator(animator);
		}
	}
	
	
	private void ReadExtensionScriptProperties(ArrayList<ExtensionScriptProperty> propArray,SceneManager mgr)  throws IOException
	{			
		int propCount = readInt();
		for (int p=0; p<propCount; ++p)
		{
			ExtensionScriptProperty prop = new ExtensionScriptProperty();
			
			prop.Type = readInt();
			prop.Name = ReadString();
			
			switch(prop.Type)
			{
			case 1: // float
				prop.FloatValue = readFloat();
				break;				
			case 2: // string
				prop.StringValue = ReadString();
				break;
			case 6: // vector
				prop.VectorValue = Read3DVectF();
				break;
			case 7: // texture
				prop.TextureValue = ReadTextureRef();
				break;
			case 9: // action
				prop.ActionHandlerValue = ReadActionHandlerSection(mgr);
				break;
			case 0: // int
			case 4: // enum
			case 5: // color
			case 8: // scene node
			case 3: // bool
			default:
				prop.IntValue = readInt();
				break;
			}
			
			propArray.add(prop);
		}
	}
	
	
	private ActionHandler ReadActionHandlerSection(SceneManager mgr) throws IOException
	{
		int actionHandlerSaved = readInt();
		if (actionHandlerSaved != 0)
		{
			ActionHandler ahandler = new ActionHandler(mgr);
			ReadActionHandler(ahandler, mgr);
			return ahandler;
		}	
		
		return null;
	}
	
	private void ReadActionHandler(ActionHandler ahandler,SceneManager mgr) throws IOException
	{
		int tag = readTag();
		if (tag != EFFT_ACTION_HANDLER)
		{
			SkipToNextTag();
			return;
		}
		
		int nextPosAfterHandlerTag = NextTagPos;
		
		while(dataAvailable() && 
			  getBytesRead() < nextPosAfterHandlerTag)
		{
			tag = readTag();
			
			if (tag == EFFT_ACTION)
			{
				int actiontype = readInt();
				Action action = ReadAction(actiontype, mgr);
				if (action != null)
					ahandler.addAction(action);
			}
			else
				SkipToNextTag();
		}
	}
	
	
	private Action ReadAction(int actiontype,SceneManager mgr) throws IOException
	{
		int flags = 0;
		
		switch(actiontype)
		{
		case 0:
			{
				ActionMakeSceneNodeInvisible amsni = new ActionMakeSceneNodeInvisible();
				amsni.InvisibleMakeType = readInt();
				amsni.SceneNodeToMakeInvisible = readInt();
				amsni.ChangeCurrentSceneNode = readBoolean();
				readInt(); // future use
				return amsni;
			}
		case 1:
			{
				ActionChangeSceneNodePosition acsnp = new ActionChangeSceneNodePosition();
				acsnp.PositionChangeType = readInt();
				acsnp.SceneNodeToChangePosition = readInt();
				acsnp.ChangeCurrentSceneNode = readBoolean();
				acsnp.Vector = Read3DVectF();
				
				if (acsnp.PositionChangeType == 4) // EIT_RANDOM_POSITION
					acsnp.Area3DEnd = Read3DVectF();
				
				acsnp.RelativeToCurrentSceneNode = readBoolean();
				acsnp.SceneNodeRelativeTo = readInt();
				flags = readInt(); 
				
				if ((flags & 0x00000001) != 0) // EADSF_USE_ANIMATED_MOVEMENT
				{
					acsnp.UseAnimatedMovement = true;
					acsnp.TimeNeededForMovementMs = readInt();						 
				}
				
				return acsnp;
			}
		case 2:
			{
				ActionChangeSceneNodeRotation acsnr = new ActionChangeSceneNodeRotation();
				acsnr.RotationChangeType = readInt();
				acsnr.SceneNodeToChangeRotation = readInt();
				acsnr.ChangeCurrentSceneNode = readBoolean();
				acsnr.Vector = Read3DVectF();
				flags = readInt(); // future use
				
				if ((flags & 0x00000001) != 0) 
				{
					// animated movement
					acsnr.RotateAnimated = true;
					acsnr.TimeNeededForRotationMs = readInt();
				}
				
				return acsnr;
			}
		case 3:
			{
				ActionChangeSceneNodeScale acsns = new ActionChangeSceneNodeScale();
				acsns.ScaleChangeType = readInt();
				acsns.SceneNodeToChangeScale = readInt();
				acsns.ChangeCurrentSceneNode = readBoolean();
				acsns.Vector = Read3DVectF();
				readInt(); // future use
				return acsns;
			}
		case 4:
			{
				ActionChangeSceneNodeTexture acsnt = new ActionChangeSceneNodeTexture();
				acsnt.TextureChangeType = readInt();
				acsnt.SceneNodeToChange = readInt();
				acsnt.ChangeCurrentSceneNode = readBoolean();
				acsnt.TheTexture = ReadTextureRef();
				if (acsnt.TextureChangeType == 1)
					acsnt.IndexToChange = readInt();
				readInt(); // future use
				return acsnt;
			}
		case 5:
			{
				ActionPlaySound acps = new ActionPlaySound(TheSoundManager);
				flags = readInt(); // future use
				acps.PlayLooped = ((flags & 0x00000001) != 0); 
				acps.TheSound = ReadSoundRef();
				acps.MinDistance = readFloat();
				acps.MaxDistance = readFloat();
				acps.Volume = readFloat();
				acps.PlayAs2D = readBoolean();
				acps.SceneNodeToPlayAt = readInt();
				acps.PlayAtCurrentSceneNode = readBoolean();
				acps.Position3D = Read3DVectF();
				return acps;
			}
		case 6:
			{
				ActionStopSound acss = new ActionStopSound(TheSoundManager);
				acss.SoundChangeType = readInt(); 
				return acss;
			}
		case 7:
			{
				ActionExecuteJavaScript aejs = new ActionExecuteJavaScript();
				readInt(); // future use
				aejs.JScript = ReadString();
				
				return aejs;
			}
		case 8:
			{
				ActionOpenWebpage aowp = new ActionOpenWebpage();
				readInt(); // future use
				aowp.Webpage = ReadString();
				aowp.Target = ReadString();
				
				return aowp;
			}
		case 9:
			{
				ActionSetSceneNodeAnimation assna = new ActionSetSceneNodeAnimation();
				assna.SceneNodeToChangeAnim = readInt();
				assna.ChangeCurrentSceneNode = readBoolean();
				assna.Loop = readBoolean();
				assna.AnimName = ReadString();
				readInt(); // for future use
				
				return assna;
			}
		case 10:
			{
				// switch to scene
				ActionSwitchToScene asts = new ActionSwitchToScene();
				asts.SceneName = ReadString();
				readInt(); // for future use
				
				return asts;
			}
		case 11:
			{
				// switch active camera
				ActionSetActiveCamera sac = new ActionSetActiveCamera();
				sac.CameraToSetActive = readInt();
				readInt(); // for future use
				
				return sac;
			}
		case 12:
			{
				// set camera target
				ActionSetCameraTarget asct = new ActionSetCameraTarget();
				asct.PositionChangeType = readInt();
				asct.SceneNodeToChangePosition = readInt();
				asct.ChangeCurrentSceneNode = readBoolean();
				asct.Vector = Read3DVectF();
				asct.RelativeToCurrentSceneNode = readBoolean();
				asct.SceneNodeRelativeTo = readInt();
				flags = readInt(); 
				
				if ((flags & 0x00000001) != 0) // EADSF_USE_ANIMATED_MOVEMENT
				{
					asct.UseAnimatedMovement = true;
					asct.TimeNeededForMovementMs = readInt();	
				}					
				
				return asct;
			}
		case 13:
			{	
				// shoot action
				ActionShoot asshoot = new ActionShoot();
				asshoot.ShootType = readInt();
				asshoot.Damage = readInt();
				asshoot.BulletSpeed = readFloat();
				asshoot.SceneNodeToUseAsBullet = readInt();
				asshoot.WeaponRange = readFloat();
				flags = readInt(); // flags
				
				if ((flags & 0x00000001) != 0)
				{
					asshoot.SceneNodeToShootFrom = readInt();
					asshoot.ShootToCameraTarget = readBoolean();
					asshoot.AdditionalDirectionRotation = Read3DVectF();
				}
				
				if ((flags & 0x00000002) != 0)
					asshoot.ActionHandlerOnImpact = ReadActionHandlerSection(mgr);
				
				if ((flags & 0x00000004) != 0)
					asshoot.ShootDisplacement = Read3DVectF();
				
				return asshoot;
			}
		case 14:
			{
				// quit application
				
				ActionQuit asquit = new ActionQuit(CursorControl);
				readInt(); // For future use
				
				return asquit;
			}				
		case 15:
			{
				// set overlay text
				ActionSetOverlayText assetoverlay = new ActionSetOverlayText();
				readInt(); // for future use
				assetoverlay.SceneNodeToChange = readInt();
				assetoverlay.ChangeCurrentSceneNode = readBoolean();
				assetoverlay.Text = ReadString();
				
				return assetoverlay;
			}
		case 16:
			{
				// set or change a variable
				ActionSetOrChangeAVariable assetvariable = new ActionSetOrChangeAVariable();
				readInt(); // for future use
				assetvariable.VariableName = ReadString();
				assetvariable.Operation = readInt();
				assetvariable.ValueType = readInt();
				assetvariable.Value = ReadString();
				
				return assetvariable;
			}
		case 17:
			{
				// if
				ActionIf asactionif = new ActionIf();
				flags = readInt(); // for future use
				asactionif.VariableName = ReadString();
				asactionif.ComparisonType = readInt();
				asactionif.ValueType = readInt();
				asactionif.Value = ReadString();
				asactionif.TheActionHandler = ReadActionHandlerSection(mgr);
				
				if ((flags & 0x00000001) != 0)
					asactionif.TheElseActionHandler = ReadActionHandlerSection(mgr);
				
				return asactionif;
			}
		case 18:
			{
				// restart behavior
				ActionRestartBehaviors asrestartbehavior = new ActionRestartBehaviors();
				asrestartbehavior.SceneNodeToRestart = readInt();
				asrestartbehavior.ChangeCurrentSceneNode = readBoolean();
				readInt(); // for future use
				return asrestartbehavior;
				
			}
		case 19:
			{
				// store load variable
				
				ActionStoreLoadVariable asstoreload = new ActionStoreLoadVariable();
				readInt(); // for future use
				asstoreload.VariableName = ReadString();
				asstoreload.Load = readBoolean();
				
				return asstoreload;
			}
		case 20:
			{
				// reload scene action
				
				ActionReloadScene asreloadscene = new ActionReloadScene();
				readInt(); // for future use
				asreloadscene.SceneName = ReadString();
				
				return asreloadscene;
			}
		case 22: 
			{
				// clone node
				
				ActionCloneSceneNode asclonenode = new ActionCloneSceneNode();
				asclonenode.SceneNodeToClone = readInt();
				asclonenode.CloneCurrentSceneNode = readBoolean();
				readInt(); // for future use
				asclonenode.TheActionHandler = ReadActionHandlerSection(mgr);
				
				return asclonenode;
			}
		case 23:
			{
				// delete node
				
				ActionDeleteSceneNode asdeletenode = new ActionDeleteSceneNode();
				asdeletenode.SceneNodeToDelete = readInt();
				asdeletenode.DeleteCurrentSceneNode = readBoolean();
				asdeletenode.TimeAfterDelete = readInt();
				readInt(); // for future use
				
				return asdeletenode;
			}
		case 24: 
		{
			ActionExtensionScript asextensionscript = new ActionExtensionScript();
			asextensionscript.JsClassName = ReadString();
			readInt(); // reserved
			
			ReadExtensionScriptProperties(asextensionscript.Properties, mgr);
			
			return asextensionscript;
		}
		case 26:
		{
			ActionStopSpecificSound acsss = new ActionStopSpecificSound(TheSoundManager);
			flags = readInt(); // future use
			acsss.TheSound = ReadSoundRef();
			return acsss;
		}
		default:
			SkipToNextTag();
		}
		
		return null;
	}
	
	
	private Material ReadMaterial() throws IOException
	{
		Material mat = new Material();
		
		mat.Type = readInt();
		
		//if (mat.Type == Material.EMT_TRANSPARENT_ALPHA_CHANNEL_REF_MOVING_GRASS)
		//	mat.Type = Material.EMT_TRANSPARENT_ALPHA_CHANNEL_REF;
		
		readInt(); //mat.AmbientColor.color = ReadS32();
		readInt(); //mat.DiffuseColor.color = ReadS32();
		readInt(); //mat.EmissiveColor.color = ReadS32();
		readInt(); //mat.SpecularColor.color = ReadS32();
		readFloat(); // mat.Shininess = ReadF32();
		readInt(); //mat.MaterialTypeParam = ReadF32();
		readInt(); //mat.MaterialTypeParam2 = ReadF32();

		readBoolean(); //mat.Wireframe = ReadBool();
		readBoolean(); //mat.GouraudShading = ReadBool();
		mat.Lighting = readBoolean(); 
		mat.ZWriteEnabled = readBoolean(); 
		readByte(); //mat.ZBuffer = ReadByte();
		mat.Backfaceculling = readBoolean(); //mat.BackfaceCulling = ReadBool();
		readBoolean(); //mat.FrontfaceCulling = ReadBool();
		readBoolean(); //mat.FogEnable = ReadBool();
		readBoolean(); //mat.NormalizeNormals = ReadBool();

		for (int i=0; i<MATERIAL_MAX_TEXTURES; ++i)
		{
			FlaceTexture tex = ReadTextureRef(); //mat.setTexture(i, ReadTextureRef());
			
			//Debug.print("mat type: " + mat.Type + " tex " + i + " name:" + (tex ? tex.Name : "(none)"));
			
			switch(i)
			{
				case 0:	mat.Tex1 = tex; break;
				case 1: mat.Tex2 = tex; break;
			}

			readBoolean();  // mat.TextureLayer[i].BilinearFilter = ReadBool();
			readBoolean();  // mat.TextureLayer[i].TrilinearFilter = ReadBool();
			readBoolean();  // mat.TextureLayer[i].AnisotropicFilter = ReadBool();
			int clamp = readShort(); // mat.TextureLayer[i].TextureWrap = (irr::video::E_TEXTURE_CLAMP)Reads16();		
			
			if (clamp != 0)
			{
				switch(i)
				{
				case 0: mat.ClampTexture1 = true; break;
				case 1: break;
				}
			}
		}
		
		return mat;
	}
	
	private SoundRef ReadSoundRef() throws IOException
	{
		String name = ReadFileStrRef();
		
		return TheSoundManager.getSoundFromSoundName(name, true);
	}
	
	private FlaceTexture ReadTextureRef() throws IOException
	{
		String name = ReadFileStrRef();
		
		return TheTextureManager.getTextureFromTextureReference(name, true);
	}
	
	private AnimatedMesh ReadAnimatedMeshRef(FlaceAnimatedMeshSceneNode nodeToLink /* = null */) throws IOException
	{
		String name = ReadFileStrRef();
		
		AnimatedMesh am = TheMeshCache.getMeshFromName(name);
		if (am == null)
		{
			// add dummy entry for this mesh
			
			SkinnedMesh sm = new SkinnedMesh();
			sm.Name = name;
			TheMeshCache.addMesh(sm);
			am = sm;
		}
		
		if (nodeToLink != null && am != null)
		{
			// record node for linking later
			
			if (am.AnimatedMeshesToLink == null)
				am.AnimatedMeshesToLink = new ArrayList<FlaceAnimatedMeshSceneNode>();
				
			am.AnimatedMeshesToLink.add(nodeToLink);
		}
		
		return am;
	}
	
	private String ReadFileStrRef() throws IOException
	{
		return ReadString();
	}
	
	private void JumpBackFromTagReading() throws IOException
	{
		// Not used anymore
		// In android, seeking isn't possible unless you create RandomAccessFile, and this is the only place. So throw out error.
		//Data.seek(Data.getFilePointer()-10);
		
		Debug.print("Should have jumped back, but not possible!");
	}
	
	
	private void SkipToNextTag() throws IOException
	{
		//Data.seek(NextTagPos);
		
		int toSkip = NextTagPos - BytesRead;	
		DataStream.skipBytes(toSkip);
		BytesRead += toSkip;
	}
	
	private Box3dF Read3DBoxF() throws IOException
	{
		Box3dF b = new Box3dF();
		b.MinEdge = Read3DVectF();
		b.MaxEdge = Read3DVectF();
		return b;
	}
	
	private ColorF ReadColorF() throws IOException
	{
		ColorF c = new ColorF();
		c.r = readFloat();
		c.g = readFloat();
		c.b = readFloat();
		c.a = readFloat();
		return c;
	}
	
	private int ReadColorFAsInt() throws IOException
	{
		float r = readFloat();
		float g = readFloat();
		float b = readFloat();
		float a = readFloat();

		if (r > 1.0) r = 1.0f;
		if (g > 1.0) g = 1.0f;
		if (b > 1.0) b = 1.0f;
		if (a > 1.0) a = 1.0f;

		return ColorTool.getClr((int)(a * 255), (int)(r * 255), (int)(g * 255), (int)(b * 255));
	}
	
	private Vect3dF Read3DVectF() throws IOException
	{
		Vect3dF v = new Vect3dF();
		v.X = readFloat();
		v.Y = readFloat();
		v.Z = readFloat();
		return v;			
	}
	
	private Vect2dF Read2DVectF() throws IOException
	{
		Vect2dF v = new Vect2dF();
		v.X = readFloat();
		v.Y = readFloat();
		return v;			
	}
	
	private Matrix4 ReadMatrix() throws IOException
	{
		Matrix4 m = new Matrix4(false);
		ReadIntoExistingMatrix(m);
		return m;
	}
	
	private Quaternion ReadQuaternion() throws IOException
	{
		Quaternion q = new Quaternion();
		q.W = readFloat();
		q.X = readFloat();
		q.Y = readFloat();
		q.Z = readFloat();			
		return q;			
	}
	
	private void ReadIntoExistingMatrix(Matrix4 m) throws IOException
	{
		for (int i=0; i<16; ++i)
			m.setByIndex(i, readFloat());	
	}
	
	
	private static byte[] trailingUTF8Bytes = {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,
	              			0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,
	              			0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,
	              			0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,
	              			0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,
	              			0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,
	              			1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1, 1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,
	              			2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2, 3,3,3,3,3,3,3,3,4,4,4,4,5,5,5,5};
	
	private String readUTFBytes(int sz) throws IOException
	{
		// read all utf characters and construct our java string from it
		
		int sourceRead = 0;
		int sourceEnd = sz;
		ArrayList<Character> chars = new ArrayList<Character>();
		int[] offsetsFromUTF8 = { 0x00000000, 0x00003080, 0x000E2080, 
	                              0x03C82080, 0xFA082080, 0x82082080 };								  
								  
		int[] bytes = new int[sz];
		for (int i=0; i<sz; ++i)
			bytes[i] = readUnsignedByte(); //readByte();
		
		while (sourceRead < sourceEnd) 
		{
			int ch = 0;			
			int extraBytesToRead = trailingUTF8Bytes[bytes[sourceRead]];
			
			if (sourceRead + extraBytesToRead >= sourceEnd)
				break;
				
			for (int z=extraBytesToRead; z>=0; --z)
			{
				ch += bytes[sourceRead]; 
				++sourceRead;
				
				if (z != 0)
					ch = ch << 6;
			}
			
			if (sourceRead > sz)
				break; // overread string
			
			ch -= offsetsFromUTF8[extraBytesToRead];
			
			if (ch < 0x0010FFFF)
				chars.add((char)ch);
			else
				break;
		}
		
		StringBuffer buf = new StringBuffer();
		for (int i=0; i<chars.size(); ++i)
			buf.append(chars.get(i));
		
		return buf.toString();
	}
	
	private String ReadString() throws IOException
	{
		int sz = readInt(); // this should be Data.readUnsignedInt(), but java doesn't support unsigned ints. Since there will probably not 2 BG sized strings, this is ok 
		
		if (sz < 0 || sz > 1024*1024*100)
			return "";
			
		return readUTFBytes(sz);
	}
	
	
	private int readTag() throws IOException
	{
		// Read tag type

		int tagAsU16 = 0;
		tagAsU16 = readUnsignedShort();

		// Read size of tag

		int len = 0;
		//len = Data.readUnsignedInt();
		len = readInt(); 

		CurrentTagSize = len;
		NextTagPos = (int)(this.getBytesRead() + len);
		
		// update progress
		updateProgressIfUseful();
		
		return tagAsU16;
	}
	
	
	private float lastReportedPct = 0;
	
	private void updateProgressIfUseful()
	{
		if (CursorControl == null) // probably just reloading or reading the config
			return;
		
		float pct = (BytesRead / (float)BytesInFile) * 100.0f;
		if (pct > 99.999f) pct = 99.0f;
		if (pct - lastReportedPct > 5.0f)
		{
			lastReportedPct = pct;
			//DecimalFormat decimalFormat = new DecimalFormat("0.##");
			DecimalFormat df = (DecimalFormat)DecimalFormat.getInstance(Locale.US);
			df.applyPattern("0.##");
			CopperCubePlayerActivity.lastActitivy.updateLoadingText(false, df.format(pct) + "%");
		}
	}
	
	
	private void readSkinnedMesh(SkinnedMesh mesh,int size) throws IOException
	{
		if (mesh == null)
			return;
			
		//Debug.print("reading skinned mesh " + mesh.Name + " size: " + size);
		
		int flags = readInt(); 
		mesh.DefaultFPS = readFloat(); // default frames per second
		
		if ((flags & 0x00000001) != 0)
			mesh.StaticCollisionBoundingBox = Read3DBoxF();
				
		int nextPosAfterHandlerTag = NextTagPos;
		int endSkinnedMeshPos = (int)(getBytesRead() + size);
		ArrayList<SkinnedMeshJoint> loadedJoints = new ArrayList<SkinnedMeshJoint>();
		int i = 0;
		
		while(dataAvailable() && 
			  getBytesRead() < nextPosAfterHandlerTag &&
			  getBytesRead() < endSkinnedMeshPos)
		{
			int tag = readTag();
			
			if (tag == EFFT_JOINT)
			{
				SkinnedMeshJoint j = new SkinnedMeshJoint();
				j.Name = ReadString();
				j.LocalMatrix = ReadMatrix();
				j.GlobalInversedMatrix = ReadMatrix();
				mesh.AllJoints.add(j);
				
				// read parent
				
				int parentIndex = readInt();
				loadedJoints.add(j);
				
				if (parentIndex >= 0 && parentIndex < loadedJoints.size())
				{
					SkinnedMeshJoint parentJoint = loadedJoints.get(parentIndex);
					parentJoint.Children.add(j);
				}
				
				// read rigid body indices
				
				int attachedMeshesCount = readInt();
				for (int amc =0; amc<attachedMeshesCount; ++amc)
					j.AttachedMeshes.add(readInt());
					
				// read position keys
				
				int keycount = readInt();
				for (i=0; i<keycount; ++i)
				{
					SkinnedMeshPositionKey poskey = new SkinnedMeshPositionKey();
					poskey.frame = readFloat();
					poskey.position = Read3DVectF();	
					j.PositionKeys.add(poskey);
				}
				
				// read scale keys
				keycount = readInt();
				for (i=0; i<keycount; ++i)
				{
					SkinnedMeshScaleKey scalekey = new SkinnedMeshScaleKey();
					scalekey.frame = readFloat();
					scalekey.scale = Read3DVectF();	
					j.ScaleKeys.add(scalekey);
				}
				
				// read rotation keys
				keycount = readInt();
				for (i=0; i<keycount; ++i)
				{
					SkinnedMeshRotationKey rotkey = new SkinnedMeshRotationKey();
					rotkey.frame = readFloat();
					rotkey.rotation = ReadQuaternion();	
					j.RotationKeys.add(rotkey);
				}
				
				// read weights
				
				keycount = readInt();
				if (keycount > 0)
				{
					j.Weights = new SkinnedMeshWeight[keycount];
					for (i=0; i<keycount; ++i)
					{
						SkinnedMeshWeight weight = new SkinnedMeshWeight();
						weight.buffer_id = readUnsignedShort();
						weight.vertex_id = readInt();
						weight.strength = readFloat();
						j.Weights[i] = weight;
					}
				}
				
				//Debug.print("read joint " + j.Name);
			}
			else
			if (tag == EFFT_MESH_BUFFER)
			{
				MeshBuffer buffer = ReadMeshBuffer();		
				if (buffer != null)
				{
					mesh.AddMeshBuffer(buffer);
					
					//Debug.print("added mesh buffer to skinned mesh");
				}
			}
			else
			if (tag == EFFT_ANIMATION_RANGE)
			{
				NamedAnimationRange range = new NamedAnimationRange();
				range.Name = ReadString();
				range.Begin = readFloat();
				range.End = readFloat();
				range.FPS = readFloat();
				
				mesh.addNamedAnimationRange(range);
			}
			else
				SkipToNextTag();
		}
		
		// finalize the mesh
		try
		{
			mesh.finalize();
		}
		catch(Exception e)
		{
			Debug.print("error finalizing skinned mesh " + e);
		}		
		
		// now link all recorded scene nodes with this mesh			
		
		if (mesh.AnimatedMeshesToLink != null && mesh.AnimatedMeshesToLink.size() > 0)
		{
			for (i=0; i<mesh.AnimatedMeshesToLink.size(); ++i)
			{
				FlaceAnimatedMeshSceneNode anode = mesh.AnimatedMeshesToLink.get(i);
				if (anode != null)
					anode.setFrameLoop(anode.StartFrame, anode.EndFrame);
			}
			
			mesh.AnimatedMeshesToLink = null;
		}
	}
		
	// Java uses Big endian as default (wtf). So we need to implement our conversion methods here
	public int readInt() throws IOException
	{
		BytesRead += 4;
		try
		{
			return swapInteger(DataStream.readInt());
		}
		catch(IOException e) 
		{
			return 0;
		}
	}
	
	// Java uses Big endian as default (wtf). So we need to implement our conversion methods here
	public boolean readBoolean() throws IOException
	{
		BytesRead += 1;
		try
		{
			return DataStream.readBoolean();
		}
		catch(IOException e) 
		{
			return false;
		}
	}
	
	// Java uses Big endian as default (wtf). So we need to implement our conversion methods here
	public byte readByte() throws IOException
	{
		BytesRead += 1;
		try 
		{
			return DataStream.readByte();
		}
		catch(IOException e) 
		{
			return 0;
		}
	}
	
	public int readUnsignedByte() throws IOException
	{
		BytesRead += 1;
		try 
		{
			return DataStream.readUnsignedByte();
		}
		catch(IOException e) 
		{
			return 0;
		}
	}
	
	
	
	// Java uses Big endian as default (wtf). So we need to implement our conversion methods here
	public short readShort() throws IOException
	{
		BytesRead += 2;
		
		try 
		{			
			return swapShort(DataStream.readShort());
		} 
		catch(IOException e) 
		{
			return 0;
		}
	}
	
	static byte[] smallstaticreadbuffer = new byte[2];
	
	// Java uses Big endian as default (wtf). So we need to implement our conversion methods here
	public int readUnsignedShort() throws IOException
	{		
		BytesRead += 2;
		
		try 
		{			
			DataStream.readFully(smallstaticreadbuffer, 0, 2);
			return ((smallstaticreadbuffer[1]&0xff) << 8 |
			        (smallstaticreadbuffer[0]&0xff));
		} 
		catch(IOException e) 
		{
			return 0;
		}
	}
	
	// Java uses Big endian as default (wtf). So we need to implement our conversion methods here
	public float readFloat() throws IOException
	{
		/*BytesRead += 4;
		
		try 
		{	
			return swapFloat(Data.readFloat());
		} 
		catch(IOException e) 
		{
			return 0.0f;
		}*/
		
		return Float.intBitsToFloat(readInt());
	}
	
	private int getBytesRead()
	{
		return BytesRead;
	}
	
	private boolean dataAvailable() throws IOException
	{
		return DataStream.available() > 0;

		//return BytesRead <= BytesInFile;
	}
	
	// support routine for endianess
	public static short swapShort( short value )
	{
		return (short)( ( ( ( value >> 0 ) & 0xff ) << 8 ) +
				        ( ( ( value >> 8 ) & 0xff ) << 0 ) );
	}
	
	// support routine for endianess
	public static int swapInteger( int value )
	{
		return
			( ( ( value >> 0 ) & 0xff ) << 24 ) +
			( ( ( value >> 8 ) & 0xff ) << 16 ) +
			( ( ( value >> 16 ) & 0xff ) << 8 ) +
			( ( ( value >> 24 ) & 0xff ) << 0 );
	}
	
	// support routine for endianess
	public static float swapFloat( float value )
	{
		return Float.intBitsToFloat( swapInteger( Float.floatToIntBits( value ) ) );
	}
	
	// support routine for endianess
	public static double swapDouble( double value )
	{
		return Double.longBitsToDouble( swapLong( Double.doubleToLongBits( value ) ) );
	}
	
	// support routine for endianess
	public static long swapLong( long value )
	{
		return
		( ( ( value >> 0 ) & 0xff ) << 56 ) +
		( ( ( value >> 8 ) & 0xff ) << 48 ) +
		( ( ( value >> 16 ) & 0xff ) << 40 ) +
		( ( ( value >> 24 ) & 0xff ) << 32 ) +
		( ( ( value >> 32 ) & 0xff ) << 24 ) +
		( ( ( value >> 40 ) & 0xff ) << 16 ) +
		( ( ( value >> 48 ) & 0xff ) << 8 ) +
		( ( ( value >> 56 ) & 0xff ) << 0 );
	}
	
	
	private File createCacheFile(Context context, int resourceId, String filename)
	{
		File cacheFile = null;
		
		try
		{
			//cacheFile = new File(context.getCacheDir(), filename);
			cacheFile = File.createTempFile("CopperCube", ".cbb");
			
			if (cacheFile.createNewFile() == false)
			{
				cacheFile.delete();
				cacheFile.createNewFile();
			}
			
			InputStream inputStream = context.getResources().openRawResource(resourceId);
			FileOutputStream fileOutputStream = new FileOutputStream(cacheFile);
			
			int bufferSize = 1024 * 512;
			byte[] buffer = new byte[bufferSize];
			while (true) 
			{
				int read = inputStream.read(buffer, 0, bufferSize);
				if (read <= 0)
					break;
				
				fileOutputStream.write(buffer, 0, read);
			}
		
			fileOutputStream.close();
			inputStream.close();
		}
		catch(Exception e)
		{
			Debug.print("Error caching .ccb file " + e);
		}
		
		return cacheFile;
	}
	
	
} // end class
