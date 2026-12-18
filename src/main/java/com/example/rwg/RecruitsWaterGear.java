package com.example.rwg;

import net.minecraft.world.entity.PathfinderMob;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@Mod("rwg")
public class RecruitsWaterGear {

    private static final String RECRUIT_CLASS = "com.talhanation.recruits.entities.AbstractRecruitEntity";

    public RecruitsWaterGear(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        NeoForge.EVENT_BUS.addListener(RecruitsWaterGear::onEntityJoin);
    }

    private static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof PathfinderMob mob)) return;
        boolean recruit = false;
        for (Class<?> c = mob.getClass(); c != null; c = c.getSuperclass()) {
            if (RECRUIT_CLASS.equals(c.getName())) {
                recruit = true;
                break;
            }
        }
        if (!recruit) return;

        boolean already = mob.goalSelector.getAvailableGoals().stream()
                .anyMatch(w -> w.getGoal() instanceof WaterGearGoal);
        if (!already) {
            // priority -1: สูงกว่า RecruitFloatGoal (0) ที่ใช้แฟล็ก JUMP เหมือนกัน
            mob.goalSelector.addGoal(-1, new WaterGearGoal(mob));
        }
    }
}
