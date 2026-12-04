package it.hurts.shatterbyte.shatterlib.module.particle;

import it.hurts.shatterbyte.shatterlib.client.shake.ShakeSystem;
//import it.hurts.shatterbyte.byteapi.module.config.ConfigManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.apache.logging.log4j.util.Cast;

import java.util.*;

public class ShatterRenderManager {

    static long lastTick = Long.MIN_VALUE;
    private static ClientLevel currentLevel;
    static Queue<RenderProvider<?, ?>> providers = new ArrayDeque<>();
    static WeakHashMap<RenderProvider<?, ?>, RenderBuffer<?, ?>> map = new WeakHashMap<>();

    public static void worldExit() {
        map.clear();
        providers.clear();
        currentLevel = null;
        lastTick = Long.MIN_VALUE;
        //ConfigManager.reloadAll();
    }

    public static void clientTick(ClientLevel level) {
        ensureLevel(level);
        long time = level.getGameTime();
        if (time == lastTick) return;
        lastTick = time;

        // 2. process all providers as before
        var iterator = providers.iterator();
        while (iterator.hasNext()) {
            var p = iterator.next();
            RenderBuffer buffer = getOrCreateBuffer(Cast.cast(p));

            if (!p.shouldRender(Cast.cast(buffer))) {
                map.remove(p);
                iterator.remove();
                continue;
            }

            if (time % p.getUpdateFrequency() == 0) {
                buffer.tick(p);
            }
        }
    }

    public static void clientRenderTick() {
        ShakeSystem.updateAll();
    }

    public static <B extends RenderBuffer<P, B>, P extends RenderProvider<P, B>> B getOrCreateBuffer(P provider) {
        ensureLevel(Minecraft.getInstance().level);
        if (map.containsKey(provider))
            return (B) map.get(provider);

        var buffer = provider.createBuffer();
        map.put(provider, buffer);
        return buffer;
    }

    public static <B extends RenderBuffer<P, B>, P extends RenderProvider<P, B>> void registerProvider(P provider) {
        ensureLevel(Minecraft.getInstance().level);
        if (map.containsKey(provider))
            return;

        providers.add(provider);
        map.put(provider, provider.createBuffer());
    }

    public static Queue<RenderProvider<?, ?>> getProviders() {
        ensureLevel(Minecraft.getInstance().level);
        return providers;
    }

    private static void ensureLevel(ClientLevel level) {
        if (currentLevel != level) {
            worldExit();
            currentLevel = level;
        }
    }
}
