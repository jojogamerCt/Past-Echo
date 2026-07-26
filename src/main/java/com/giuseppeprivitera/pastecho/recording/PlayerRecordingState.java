package com.giuseppeprivitera.pastecho.recording;

import com.giuseppeprivitera.pastecho.echo.EchoEntity;
import com.giuseppeprivitera.pastecho.util.RateLimiter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class PlayerRecordingState {
    private EchoState state=EchoState.IDLE; private boolean tutorialShown; private RecordedTimeline timeline; private Vec3 origin; private ResourceKey<Level> dimension;
    private int replayTick; private long cooldownUntil; private EchoEntity echo; private final RateLimiter limiter=new RateLimiter(8,1000);
    public EchoState state(){return state;} public boolean markTutorialShown(){if(tutorialShown)return false;tutorialShown=true;return true;} public RecordedTimeline timeline(){return timeline;} public Vec3 origin(){return origin;}
    public ResourceKey<Level> dimension(){return dimension;} public int replayTick(){return replayTick;} public EchoEntity echo(){return echo;}
    public boolean requestAllowed(long now){return limiter.tryAcquire(now);} public boolean cooldownComplete(long gameTime){return gameTime>=cooldownUntil;}
    public void start(ResourceKey<Level> dim,Vec3 start){if(state==EchoState.REPLAYING)throw new IllegalStateException();timeline=new RecordedTimeline(dim);dimension=dim;origin=start;state=EchoState.RECORDING;}
    public void finish(){if(state!=EchoState.RECORDING)throw new IllegalStateException();state=timeline!=null&&timeline.isValid()?EchoState.READY:EchoState.IDLE;if(state==EchoState.IDLE)timeline=null;}
    public void beginReplay(EchoEntity value){if(state!=EchoState.READY)throw new IllegalStateException();echo=value;replayTick=0;state=EchoState.REPLAYING;}
    public int advanceReplay(){return replayTick++;}
    public void finishReplay(long gameTime,int cooldownTicks){echo=null;cooldownUntil=gameTime+Math.max(0,cooldownTicks);state=cooldownTicks>0?EchoState.COOLDOWN:EchoState.READY;}
    public void refresh(long gameTime){if(state==EchoState.COOLDOWN&&cooldownComplete(gameTime))state=timeline!=null?EchoState.READY:EchoState.IDLE;}
    public void resetCooldown(){cooldownUntil=0;if(state==EchoState.COOLDOWN)state=timeline!=null?EchoState.READY:EchoState.IDLE;}
    public void clear(){if(echo!=null&&!echo.isRemoved())echo.discard();echo=null;timeline=null;origin=null;dimension=null;replayTick=0;cooldownUntil=0;state=EchoState.IDLE;}
}
