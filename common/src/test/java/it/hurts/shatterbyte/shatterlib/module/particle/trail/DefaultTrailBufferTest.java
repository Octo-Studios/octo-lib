package it.hurts.shatterbyte.shatterlib.module.particle.trail;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class DefaultTrailBufferTest {
    private Minecraft minecraft;
    private ClientLevel level;
    private TrailProvider provider;
    private MockedStatic<Minecraft> access;

    @BeforeEach
    void setup() {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
        minecraft = mock(Minecraft.class);
        level = mock(ClientLevel.class);
        minecraft.level = level;
        access = mockStatic(Minecraft.class);
        access.when(Minecraft::getInstance).thenReturn(minecraft);
        provider = mock(TrailProvider.class);
        when(provider.getTrailLifetimeTicks()).thenReturn(2.0);
    }

    @AfterEach
    void teardown() {
        access.close();
    }

    @Test
    void expiresInOldWorldsWhereFloatTimeCannotAdvanceEveryTick() {
        DefaultTrailBuffer buffer = new DefaultTrailBuffer(10);
        buffer.write(Vec3.ZERO);
        long start = 1L << 27;
        for (int tick = 0; tick <= 4; tick++) {
            when(level.getGameTime()).thenReturn(start + tick);
            buffer.renderTick(provider, 0);
        }
        assertEquals(0, buffer.size());
    }

    @Test
    void expiresAfterAFrameGapLongerThanFiveTicks() {
        DefaultTrailBuffer buffer = new DefaultTrailBuffer(10);
        buffer.write(Vec3.ZERO);
        when(level.getGameTime()).thenReturn(100L);
        buffer.renderTick(provider, 0);
        when(level.getGameTime()).thenReturn(120L);
        buffer.renderTick(provider, 0);
        assertEquals(0, buffer.size());
    }

    @Test
    void keepsFreshPointsAndExpiresThemAtTheirNormalLifetime() {
        DefaultTrailBuffer buffer = new DefaultTrailBuffer(10);
        buffer.write(Vec3.ZERO);
        when(level.getGameTime()).thenReturn(100L);
        buffer.renderTick(provider, 0);
        when(level.getGameTime()).thenReturn(101L);
        buffer.renderTick(provider, 0);
        assertEquals(1, buffer.size());
        when(level.getGameTime()).thenReturn(103L);
        buffer.renderTick(provider, 0);
        assertEquals(0, buffer.size());
    }

    @Test
    void clearsWhenNoWorldIsLoaded() {
        DefaultTrailBuffer buffer = new DefaultTrailBuffer(10);
        buffer.write(Vec3.ZERO);
        minecraft.level = null;
        buffer.renderTick(provider, 0);
        assertEquals(0, buffer.size());
    }
}
