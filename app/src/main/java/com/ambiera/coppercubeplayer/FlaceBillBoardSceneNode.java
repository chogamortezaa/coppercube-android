package com.ambiera.coppercubeplayer;

public class FlaceBillBoardSceneNode extends SceneNode
{
	private Material Mat;
	
	private S3DVertexUnified Vtx1;
	private S3DVertexUnified Vtx2;
	private S3DVertexUnified Vtx3;
	private S3DVertexUnified Vtx4;
	
	private MeshBuffer Buffer;
	
	public float SizeX;
	public float SizeY;
	public Box3dF Box;
	
	public boolean IsVertical;
	
	public FlaceBillBoardSceneNode()
	{
		Mat = new Material();
		Buffer = new MeshBuffer();
		
		Buffer.Indices = new int[6];
		Buffer.Indices[0] = 0;
		Buffer.Indices[1] = 2;
		Buffer.Indices[2] = 1;
		Buffer.Indices[3] = 0;
		Buffer.Indices[4] = 3;
		Buffer.Indices[5] = 2;
		
		Vtx1 = S3DVertexUnified.createInitialized();
		Vtx2 = S3DVertexUnified.createInitialized();
		Vtx3 = S3DVertexUnified.createInitialized();
		Vtx4 = S3DVertexUnified.createInitialized();
		
		Vtx1.TCoords.X = 1;
		Vtx1.TCoords.Y = 1;
		
		Vtx2.TCoords.X = 1;
		Vtx2.TCoords.Y = 0;
		
		Vtx3.TCoords.X = 0;
		Vtx3.TCoords.Y = 0;
		
		Vtx4.TCoords.X = 0;
		Vtx4.TCoords.Y = 1;
				
		Buffer.Vertices = new S3DVertexUnified[4];
		Buffer.Vertices[0] = Vtx1;
		Buffer.Vertices[1] = Vtx2;
		Buffer.Vertices[2] = Vtx3;
		Buffer.Vertices[3] = Vtx4;
	}
	
	 public Box3dF getBoundingBox()
	{
		return Box;
	}
	
	 public SceneNode createClone(SceneNode newparent, int oldNodeId, int newNodeId)
	{
		FlaceBillBoardSceneNode c = new FlaceBillBoardSceneNode();
		cloneMembers(c, newparent, oldNodeId, newNodeId);
		
		c.SizeX = SizeX;
		c.SizeY = SizeY;
		c.IsVertical = IsVertical;
		
		if (Mat != null)
			c.Mat = Mat.clone();
		
		if (Box != null)
			c.Box = Box.clone();
		
		return c;
	}
	
	 public void OnRegisterSceneNode(SceneManager mgr)
	{
		if (Visible)
		{
			mgr.registerNodeForRendering(this, Mat.isTransparent() ? SceneManager.REGISTER_MODE_TRANSPARENT : SceneManager.REGISTER_MODE_DEFAULT);
			super.OnRegisterSceneNode(mgr);
		}
	}
	
	
	 public void render(Renderer renderer)
	{
		CameraSceneNode cam = TheSceneManager.getActiveCamera();
		if (cam == null)
			return;
		
		Vect3dF pos = getAbsolutePosition();

		Vect3dF campos = cam.getAbsolutePosition();
		Vect3dF target = cam.getTarget();
		Vect3dF up = cam.getUpVector();
		Vect3dF view = target.substract(campos);
		view.normalize();

		Vect3dF horizontal = up.crossProduct(view);
		if ( horizontal.getLength() == 0 )
			horizontal.set(up.Y,up.X,up.Z);

		horizontal.normalize();
		horizontal.multiplyThisWithScal(0.5f * SizeX);

		Vect3dF vertical = horizontal.crossProduct(view);
		vertical.normalize();
		vertical.multiplyThisWithScal(0.5f * SizeY);
		
		if (IsVertical)
			vertical.set(0.0f, -0.5f * SizeY, 0); 

		view.multiplyThisWithScal(1.0f);

		//for (s32 i=0; i<4; ++i)
		//	vertices[i].Normal = view;

		Vtx1.Pos.setTo(pos);
		Vtx1.Pos.addToThis(horizontal);
		Vtx1.Pos.addToThis(vertical);
		
		Vtx2.Pos.setTo(pos);
		Vtx2.Pos.addToThis(horizontal);
		Vtx2.Pos.substractFromThis(vertical);
		
		Vtx3.Pos.setTo(pos);
		Vtx3.Pos.substractFromThis(horizontal);
		Vtx3.Pos.substractFromThis(vertical);
		
		Vtx4.Pos.setTo(pos);
		Vtx4.Pos.substractFromThis(horizontal);
		Vtx4.Pos.addToThis(vertical);
		
		Buffer.update(true, false);

		// draw

		Matrix4 identity = new Matrix4();
		renderer.setWorld(identity);

		//renderer.drawIndexedTriangleList(Mat, Indices, Vertices);
		
		Buffer.Mat = Mat;
		renderer.setMaterial(Buffer.Mat, true);
		renderer.drawMeshBuffer(Buffer, true);
	}
	
	
	 public int getMaterialCount()
	{
		return 1;
	}
	
	 public Material getMaterial(int i)
	{
		return Mat;
	}
	
	public String getTypeAsString()
	{
		return "billboard";
	}
}

