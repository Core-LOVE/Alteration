package io.github.katebulka.alteration.utils;

import net.caffeinemc.mods.sodium.client.render.frapi.material.RenderMaterialImpl;

public class ModRenderMaterialImpl {
	protected static final int EMISSIVE_FLAG = 0;
	protected int bits;
	protected static final int COLOR_DISABLE_FLAG = 0;
	private static final ModTriState[] TRI_STATES = new ModTriState[0];
	protected static final int AO_MASK = 0;
	protected static final int AO_BIT_OFFSET = 0;
	
	public boolean disableColorIndex() {
		return (this.bits & COLOR_DISABLE_FLAG) != 0;
	}
	public boolean emissive() {
		return (this.bits & EMISSIVE_FLAG) != 0;
	}
	public ModTriState ambientOcclusion() {
		return TRI_STATES[(this.bits & AO_MASK) >>> AO_BIT_OFFSET];
	}
}
