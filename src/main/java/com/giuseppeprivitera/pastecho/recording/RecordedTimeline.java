package com.giuseppeprivitera.pastecho.recording;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public final class RecordedTimeline {
    public static final int HARD_MAX_FRAMES = 20 * 30;
    private final ResourceKey<Level> dimension;
    private final List<RecordedFrame> frames = new ArrayList<>();
    private final List<RecordedAction> actions = new ArrayList<>();
    public RecordedTimeline(ResourceKey<Level> dimension) { this.dimension = dimension; }
    public boolean addFrame(RecordedFrame frame, int configuredMaximum) {
        int maximum=Math.min(HARD_MAX_FRAMES,Math.max(1,configuredMaximum));
        if(frames.size()>=maximum || frame.dimension()!=dimension) return false;
        frames.add(frame); return true;
    }
    public boolean addAction(RecordedAction action) {
        if(action.dimension()!=dimension || action.tick()<0 || action.tick()>=HARD_MAX_FRAMES) return false;
        actions.add(action); return true;
    }
    public ResourceKey<Level> dimension(){return dimension;}
    public List<RecordedFrame> frames(){return Collections.unmodifiableList(frames);}
    public List<RecordedAction> actions(){return Collections.unmodifiableList(actions);}
    public int durationTicks(){return frames.size();}
    public boolean isValid(){return frames.size()>=2;}
}
