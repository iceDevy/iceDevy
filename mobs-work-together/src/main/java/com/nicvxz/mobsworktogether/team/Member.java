package com.nicvxz.mobsworktogether.team;

import com.nicvxz.mobsworktogether.Compat;
import com.nicvxz.mobsworktogether.play.Play;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** One mob in a team, and what it was told to do. */
public final class Member {
    public final Mob mob;
    public final Team team;
    public Role role;
    /** the play this mob takes part in, if any */
    public Play play;
    /** in a play, but free to follow its own instincts for this part of it */
    public boolean ownWill;
    final long joinedAt;
    /** free to walk up and hit; the others keep the ring closed */
    boolean attacker = true;
    /** last time a player's hit landed on it */
    long hurtAt = -1000;
    /** left out of plays until then */
    long restUntil;
    /** friends were in the way since it last looked for a better spot */
    int blockedShots;
    int shotsHeld;
    long nextStepBack;
    /** a creeper holds back until then */
    long waitsUntil;
    /** running from a creeper that is about to blow */
    long fleesUntil;
    private final TeamGoal goal;
    private Vec3 goTo;
    private double speed;
    private double reach;
    private boolean lookAtTarget;
    private long orderUntil;
    final Walker walker;

    Member(Team team, Mob mob, Role role) {
        this.team = team;
        this.mob = mob;
        this.role = role;
        this.joinedAt = team.now();
        this.goal = new TeamGoal(this);
        this.walker = new Walker(mob, team.manager);
        Compat.goals(mob).addGoal(-1, this.goal);
        ((TeamMob) mob).mobsworktogether$member(this);
    }

    public static Member of(Object mob) {
        return mob instanceof TeamMob t ? t.mobsworktogether$member() : null;
    }

    void leave() {
        this.play = null;
        this.orderUntil = 0;
        Compat.goals(this.mob).removeGoal(this.goal);
        Compat.knowsTheWay(this.mob, false);
        if (((TeamMob) this.mob).mobsworktogether$member() == this) {
            ((TeamMob) this.mob).mobsworktogether$member(null);
        }
    }

    public boolean hasOrders() {
        return this.play != null ? !this.ownWill : this.team.now() < this.orderUntil;
    }

    /** Leave this one out of plays for a while. */
    public void restFromPlays(int ticks) {
        this.restUntil = this.team.now() + ticks;
    }

    /** A creeper that does not wait for the others. */
    public void goAhead() {
        this.waitsUntil = 1;
    }

    /** Free: no play, not riding or carrying anybody. */
    public boolean isFree() {
        return this.play == null && this.team.now() >= this.restUntil && !this.mob.isPassenger() && !this.mob.isVehicle() && this.mob.isAlive() && !this.mob.isNoAi();
    }

    public boolean sees(LivingEntity target) {
        return this.mob.getSensing().hasLineOfSight(target);
    }

    // ---- walking orders

    /** Walk there and keep looking at the target. The order ends by itself after some ticks. */
    public void order(Vec3 to, double speed, double reach, int ticks) {
        this.goTo = to;
        this.speed = speed;
        this.reach = reach;
        this.lookAtTarget = true;
        this.orderUntil = this.team.now() + ticks;
        this.walk(to, speed, reach);
    }

    void orderSearch(Vec3 to, double speed, int ticks) {
        this.order(to, speed, 1.5, ticks);
        this.lookAtTarget = false;
    }

    public void clearOrder() {
        this.orderUntil = 0;
    }

    void tickOrder() {
        if (this.play != null || this.team.now() >= this.orderUntil) {
            return;
        }
        this.walk(this.goTo, this.speed, this.reach);
        if (this.lookAtTarget && this.team.player != null) {
            this.lookAt(this.team.player);
        }
    }

    public void lookAt(LivingEntity target) {
        this.mob.getLookControl().setLookAt(target, 30, 30);
    }

    /** Sets off for a place, or keeps walking if already on the way. Returns true once there. */
    public boolean walk(Vec3 to, double speed, double reach) {
        return this.walker.walk(to, speed, reach);
    }

    public void stopWalking() {
        this.walker.stop();
    }

    /** How often in a row no way was found. */
    public int failedPaths() {
        return this.walker.failedPaths;
    }

    public double distanceTo(LivingEntity e) {
        return this.mob.distanceTo(e);
    }
}
