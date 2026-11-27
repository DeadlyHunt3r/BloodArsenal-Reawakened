package com.deadlyhunter.bloodarsenalreawakened.combat;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BloodMarks {
    private static final DustParticleOptions MARK = new DustParticleOptions(new Vector3f(0.85F, 0.02F, 0.05F), 1.1F);
    private static final Map<LivingEntity, Mark> MARKS = new WeakHashMap<>();

    private record Mark(UUID owner, int count, long expires) {}

    public static int add(LivingEntity target, Player owner) {
        long now = target.level().getGameTime();
        Mark old = MARKS.get(target);
        int count = old == null || old.expires() < now ? 1 : old.count() + 1;
        MARKS.put(target, new Mark(owner.getUUID(), count, now + Config.EXECUTIONER_MARK_SECONDS.get() * 20L));
        return count;
    }

    public static int take(LivingEntity target) {
        Mark mark = MARKS.remove(target);
        if (mark == null || mark.expires() < target.level().getGameTime()) return 0;
        return mark.count();
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        int max = Config.EXECUTIONER_MARKS.get();
        Iterator<Map.Entry<LivingEntity, Mark>> it = MARKS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<LivingEntity, Mark> entry = it.next();
            LivingEntity target = entry.getKey();
            if (target.level() != level) continue;
            if (!target.isAlive() || entry.getValue().expires() < now) {
                it.remove();
                continue;
            }
            if (now % 3 != 0) continue;
            int count = entry.getValue().count();
            double y = target.getY() + target.getBbHeight() + 0.45D;
            double radius = Math.max(0.35D, target.getBbWidth() * 0.6D);
            for (int i = 0; i < count; i++) {
                double a = now * 0.12D + i * Math.PI * 2.0D / max;
                level.sendParticles(MARK, target.getX() + Math.cos(a) * radius, y, target.getZ() + Math.sin(a) * radius,
                        1, 0, 0, 0, 0);
            }
        }
    }

    private BloodMarks() {}
}
