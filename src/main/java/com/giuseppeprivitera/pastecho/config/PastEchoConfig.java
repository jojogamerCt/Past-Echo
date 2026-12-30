package com.giuseppeprivitera.pastecho.config;

public final class PastEchoConfig {
    public int maxRecordingSeconds=10;
    public int replayCooldownSeconds=12;
    public double maxRecordingDistance=96.0;
    public int maxActiveEchoesPerPlayer=1;
    public boolean allowButtons=true,allowLevers=true,allowDoors=true,allowTrapdoors=true,allowFenceGates=true;
    /** Blocks placed by an echo are taken from its owner's inventory (never in creative mode). */
    public boolean echoConsumesItems=true;
    public boolean allowPressurePlates=true,allowTripwire=true,showOwnerName=false,trailParticles=true,reduceEffects=false,debugLogging=false;
    public float echoOpacity=0.45f;
    public void validate(){maxRecordingSeconds=clamp(maxRecordingSeconds,1,30);replayCooldownSeconds=clamp(replayCooldownSeconds,0,300);maxRecordingDistance=Math.max(8,Math.min(512,maxRecordingDistance));maxActiveEchoesPerPlayer=1;echoOpacity=Math.max(.1f,Math.min(.9f,echoOpacity));}
    private static int clamp(int v,int min,int max){return Math.max(min,Math.min(max,v));}
}
