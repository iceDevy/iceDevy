package com.nicvxz.mobsworktogether;

import com.nicvxz.mobsworktogether.play.PlayType;
import com.nicvxz.mobsworktogether.team.Playbook;
import com.nicvxz.mobsworktogether.team.TeamManager;
import com.nicvxz.mobsworktogether.wild.Wild;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Everything here runs on the server only, so players can join with a normal game. */
public final class MobsWorkTogether {
    public static final String ID = "mobs_work_together";
    public static final Logger LOG = LoggerFactory.getLogger("Mobs Work Together");

    private MobsWorkTogether() {}

    /** Settings are read again whenever a world opens. */
    public static void serverStarting() {
        Config.load(Platform.configDir());
    }

    public static Identifier id(String path) {
        //#if MC >= 12101
        return Identifier.fromNamespaceAndPath(ID, path);
        //#else
        //$$ return new ResourceLocation(ID, path);
        //#endif
    }

    // ---- hooks, called from the mixins

    public static void levelTick(ServerLevel level) {
        if (Config.enabled && !Compat.isFrozen(level)) {
            TeamManager.of(level).tick();
            Wild.of(level).tick();
        }
    }

    public static void hurt(LivingEntity victim, DamageSource source, float amount) {
        if (Config.enabled && victim.level() instanceof ServerLevel level) {
            TeamManager.of(level).hurt(victim, source, amount);
            Wild.of(level).hurt(victim, source);
        }
    }

    /** Everything that makes a noise in the game. Called very often, so most of it has to be ruled out right here. */
    public static void noise(ServerLevel level, Object event, Vec3 at, Entity source, BlockState block) {
        if (Config.enabled && (source != null || event == GameEvent.EXPLODE) && Config.on(PlayType.HEARING)) {
            TeamManager.of(level).ears.gameEvent(event, at, source, block);
            if (event == GameEvent.EXPLODE) {
                Wild.of(level).bang(at);
            }
        }
    }

    public static void died(LivingEntity victim, DamageSource source) {
        if (Config.enabled && victim.level() instanceof ServerLevel level) {
            TeamManager.of(level).died(victim, source);
        }
    }

    public static void blocked(ServerPlayer player, DamageSource source) {
        if (Config.enabled) {
            TeamManager.of(Compat.level(player)).blocked(player, source);
        }
    }

    public static void playerDied(ServerPlayer player) {
        if (Config.enabled) {
            TeamManager.of(Compat.level(player)).playerDied(player);
        }
    }

    /** Puts everything back the way the game knows it: nobody sits on anybody, no web is left. */
    public static void letEverybodyGo() {
        TeamManager.closeAll();
        Wild.closeAll();
    }

    public static void serverStopping() {
        letEverybodyGo();
        Playbook.forget();
    }
}
