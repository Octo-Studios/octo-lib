package it.hurts.shatterbyte.shatterlib.module.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShatterRenderManagerTest {
    private Minecraft minecraft;
    private ClientLevel first;
    private ClientLevel second;
    private MockedStatic<Minecraft> access;

    @BeforeEach
    void setup() {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
        minecraft = mock(Minecraft.class);
        first = mock(ClientLevel.class);
        second = mock(ClientLevel.class);
        when(first.getGameTime()).thenReturn(100L);
        when(second.getGameTime()).thenReturn(100L);
        minecraft.level = first;
        access = mockStatic(Minecraft.class);
        access.when(Minecraft::getInstance).thenReturn(minecraft);
        ShatterRenderManager.worldExit();
        ShatterRenderManager.clientTick(first);
    }

    @AfterEach
    void teardown() {
        ShatterRenderManager.worldExit();
        access.close();
    }

    private abstract static class Probe implements RenderProvider<Probe, ProbeBuffer> {}
    private interface ProbeBuffer extends RenderBuffer<Probe, ProbeBuffer> {}

    private Probe provider() {
        Probe provider = mock(Probe.class);
        when(provider.createBuffer()).thenReturn(mock(ProbeBuffer.class));
        when(provider.shouldRender(any())).thenReturn(true);
        when(provider.getUpdateFrequency()).thenReturn(1);
        return provider;
    }

    @Test
    void discardsOldWorldProvidersEvenWhenTheNewWorldHasTheSameTick() {
        ShatterRenderManager.registerProvider(provider());
        minecraft.level = second;
        ShatterRenderManager.clientTick(second);
        assertTrue(ShatterRenderManager.getProviders().isEmpty());
        assertTrue(ShatterRenderManager.map.isEmpty());
    }

    @Test
    void discardsOldProvidersBeforeRenderingWithoutWaitingForAClientTick() {
        ShatterRenderManager.registerProvider(provider());
        minecraft.level = second;
        assertTrue(ShatterRenderManager.getProviders().isEmpty());
        assertTrue(ShatterRenderManager.map.isEmpty());
    }

    @Test
    void preservesAProviderRegisteredInTheNewWorldBeforeItsFirstTick() {
        Probe old = provider();
        ShatterRenderManager.registerProvider(old);
        minecraft.level = second;
        Probe fresh = provider();
        ShatterRenderManager.registerProvider(fresh);
        ShatterRenderManager.clientTick(second);
        assertEquals(1, ShatterRenderManager.getProviders().size());
        assertSame(fresh, ShatterRenderManager.getProviders().element());
        assertFalse(ShatterRenderManager.map.containsKey(old));
    }

    @Test
    void stillUpdatesProvidersWithinTheSameWorld() {
        Probe provider = provider();
        ShatterRenderManager.registerProvider(provider);
        ProbeBuffer buffer = ShatterRenderManager.getOrCreateBuffer(provider);
        when(first.getGameTime()).thenReturn(101L);
        ShatterRenderManager.clientTick(first);
        verify(buffer).tick(provider);
        assertSame(provider, ShatterRenderManager.getProviders().element());
    }
}
