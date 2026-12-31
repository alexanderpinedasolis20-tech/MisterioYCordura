package com.alexander.misterioycordura.item;
import net.minecraft.entity.player.PlayerEntity;
public final class Sanity {
    private static final String KEY = "myc_sanity";
    private Sanity() {}
    public static int get(PlayerEntity p) { if (!p.getPersistentData().contains(KEY)) p.getPersistentData().putInt(KEY,100); return Math.max(0,Math.min(100,p.getPersistentData().getInt(KEY))); }
    public static int add(PlayerEntity p,int n) { int v=Math.max(0,Math.min(100,get(p)+n)); p.getPersistentData().putInt(KEY,v); return v; }
}
