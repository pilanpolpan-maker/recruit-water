package com.example.rwg;

import java.util.EnumSet;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * ตรวจชุดดำน้ำของ recruit ทุก 20 tick (เก็บผลใน Tracker ให้ MoveControl / ตัวหาทางอ่าน) และเติมอากาศให้หายใจใต้น้ำ
 * ล็อกแฟล็ก JUMP ที่ priority -1 เพื่อบล็อก RecruitFloatGoal (ที่ดันตัวขึ้นผิวน้ำ) ส่วนการเคลื่อนที่ใต้น้ำอยู่ใน MoveControlMixin
 * ไม่มีชุด/ไม่อยู่ในน้ำ: canUse คืนเท็จทันที ไม่มีภาระ
 */
public class WaterGearGoal extends Goal {

    private final PathfinderMob mob;
    private Gear.Tier tier = Gear.Tier.NONE;
    private int refreshTimer;

    public WaterGearGoal(PathfinderMob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.JUMP));
    }

    private void refreshGear() {
        if (--refreshTimer > 0) return;
        refreshTimer = 20;
        Gear.Tier t = Gear.tierOf(mob);
        if (t == Gear.Tier.DROWNED && !Config.drowned()) t = Gear.Tier.NONE;
        if (t == Gear.Tier.SEABED && !Config.seabed()) t = Gear.Tier.NONE;
        if (t != tier) {
            tier = t;
            Tracker.set(mob, t);
        }
    }

    @Override
    public boolean canUse() {
        refreshGear();
        return tier != Gear.Tier.NONE && mob.isInWater();
    }

    @Override
    public boolean canContinueToUse() {
        refreshGear();
        return tier != Gear.Tier.NONE && mob.isInWater();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (Config.breathe() && mob.isEyeInFluid(FluidTags.WATER)) {
            mob.setAirSupply(mob.getMaxAirSupply());
        }
    }
}
