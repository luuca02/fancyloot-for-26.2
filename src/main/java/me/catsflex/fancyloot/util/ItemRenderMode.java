package me.catsflex.fancyloot.util;

public enum ItemRenderMode {
	
	VANILLA(BillboardMode.NONE, true),
	FACING_3D(BillboardMode.SPHERICAL, true),
	STANDING_3D(BillboardMode.CYLINDRICAL, true),
	SPINNING_2D(BillboardMode.NONE, false),
	FACING_2D(BillboardMode.SPHERICAL, false),
	STANDING_2D(BillboardMode.CYLINDRICAL, false);
	
	public final BillboardMode billboardMode;
	public final boolean is3D;
	
	ItemRenderMode(BillboardMode billboardMode, boolean is3D) {
		this.billboardMode = billboardMode;
		this.is3D = is3D;
	}
}
