package com.nicvxz.mobsworktogether.team;

import com.nicvxz.mobsworktogether.Config;
import com.nicvxz.mobsworktogether.mixin.MobInvoker;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;

/** Mobs do not talk. They growl, groan and hiss like they always do, a little higher, when they start something together. */
public final class Voice {
    private Voice() {}

    /** Meant to be heard: something is about to happen. */
    public static void call(Mob mob) {
        make(mob, 1.4F);
    }

    /** Only for those close by. */
    static void mutter(Mob mob) {
        make(mob, 0.7F);
    }

    private static void make(Mob mob, float volume) {
        if (!Config.sounds || mob.isSilent() || !mob.isAlive()) {
            return;
        }
        SoundEvent sound = ((MobInvoker) mob).mwt$ambientSound();
        if (sound == null) {
            if (!(mob instanceof Creeper)) {
                return;
            }
            sound = SoundEvents.CREEPER_HURT;
            volume *= 0.4F;
        }
        float pitch = (mob.isBaby() ? 1.5F : 1.2F) + mob.getRandom().nextFloat() * 0.18F;
        mob.level().playSound(null, mob, sound, mob.getSoundSource(), volume, pitch);
    }
}
