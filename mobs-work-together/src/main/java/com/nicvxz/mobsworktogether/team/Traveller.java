//#if MC < 12101
package com.nicvxz.mobsworktogether.team;

import net.minecraft.world.phys.Vec3;

/** Two things about players that the game itself does not remember in this version. */
public interface Traveller {
    /** How far they went in the last tick. */
    Vec3 mobsworktogether$movement();

    String mobsworktogether$language();
}
//#endif
