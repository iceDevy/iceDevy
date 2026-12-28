package com.nicvxz.mobsworktogether.team;

/** Added to every mob by a mixin, so looking up its team costs nothing. */
public interface TeamMob {
    Member mobsworktogether$member();

    void mobsworktogether$member(Member member);

    /** A wild animal or villager that is busy helping: its own plans wait until this game time. */
    long mobsworktogether$busyUntil();

    void mobsworktogether$busyUntil(long time);
}
