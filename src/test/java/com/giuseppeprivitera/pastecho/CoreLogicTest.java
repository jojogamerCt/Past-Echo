package com.giuseppeprivitera.pastecho;

import com.giuseppeprivitera.pastecho.config.PastEchoConfig;
import com.giuseppeprivitera.pastecho.recording.PlayerRecordingState;
import com.giuseppeprivitera.pastecho.recording.EchoState;
import com.giuseppeprivitera.pastecho.util.RateLimiter;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CoreLogicTest {
    @Test void rateLimiterBoundsRequestsAndResetsWindow(){RateLimiter limiter=new RateLimiter(2,100);assertTrue(limiter.tryAcquire(1000));assertTrue(limiter.tryAcquire(1001));assertFalse(limiter.tryAcquire(1002));assertTrue(limiter.tryAcquire(1100));}
    @Test void configValidationClampsUnsafeValues(){PastEchoConfig c=new PastEchoConfig();c.maxRecordingSeconds=999;c.replayCooldownSeconds=-5;c.maxRecordingDistance=1;c.echoOpacity=5;c.maxActiveEchoesPerPlayer=99;c.validate();assertEquals(30,c.maxRecordingSeconds);assertEquals(0,c.replayCooldownSeconds);assertEquals(8,c.maxRecordingDistance);assertEquals(.9f,c.echoOpacity);assertEquals(1,c.maxActiveEchoesPerPlayer);}
    @Test void stateTransitionsRejectInvalidReplay(){PlayerRecordingState state=new PlayerRecordingState();assertEquals(EchoState.IDLE,state.state());assertThrows(IllegalStateException.class,()->state.beginReplay(null));state.clear();assertEquals(EchoState.IDLE,state.state());}
}
