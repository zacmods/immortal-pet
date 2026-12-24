package com.zacmods.immortalpetcollar.client;

/** Added to every animal's render state (see LivingEntityRenderStateMixin): whether it wears the collar right now. */
public interface CollaredRenderState {
	boolean zacs_immortal_pet_collar$isCollared();

	void zacs_immortal_pet_collar$setCollared(boolean collared);
}
