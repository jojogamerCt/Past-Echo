package com.giuseppeprivitera.pastecho.util;

public final class RateLimiter {
    private final int limit; private final long windowMillis; private int used; private long windowStart;
    public RateLimiter(int limit,long windowMillis){if(limit<1||windowMillis<1)throw new IllegalArgumentException();this.limit=limit;this.windowMillis=windowMillis;}
    public synchronized boolean tryAcquire(long now){if(now-windowStart>=windowMillis||now<windowStart){windowStart=now;used=0;}if(used>=limit)return false;used++;return true;}
}
