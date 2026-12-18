package com.example.rwg.mixin;

import com.example.rwg.Config;
import com.example.rwg.Gear;
import com.example.rwg.Tracker;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * การเคลื่อนที่ใต้น้ำของ recruit ที่สวมชุดดำน้ำ (Recruits ใช้ MoveControl ปกติของเกม)
 * ตรวจก่อนเสมอว่าอยู่ในน้ำหรือไม่ (ถ้าไม่อยู่ในน้ำ ออกทันที ไม่กระทบม็อบอื่น)
 *
 *  DROWNED : ว่ายแบบ Drowned ของเกม ดึงเข้าหาจุดหมายแบบ 3 มิติ (ดำลง/ลอยขึ้นตามเส้นทาง) หันหน้าไปทางที่ว่าย
 *  SEABED  : เดินบนพื้นใต้น้ำแบบบนบก จมลงพื้น ไม่ลอยขึ้น เดินตามจุดหมายด้วยความเร็วแบบบนบก
 *  ทั้งคู่: ไม่มีแรงเฉื่อยไถลต่อเมื่อหยุด (เบรกแนวนอนทันที) และไม่ใช้แรงเดินหน้าปกติของเกมซ้อนอีกชั้น
 */
@Mixin(MoveControl.class)
public abstract class MoveControlMixin {

    @Shadow @Final protected Mob mob;
    @Shadow protected Enum<?> operation;
    @Shadow protected double wantedX;
    @Shadow protected double wantedY;
    @Shadow protected double wantedZ;
    @Shadow protected double speedModifier;

    @Shadow
    protected abstract float rotlerp(float current, float target, float max);

    @Unique
    private boolean rwg$isMoveTo() {
        return operation != null && "MOVE_TO".equals(operation.name());
    }

    @Unique
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void rwg$setWait() {
        if (operation != null) {
            operation = Enum.valueOf((Class<Enum>) operation.getDeclaringClass(), "WAIT");
        }
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, remap = false)
    private void rwg$underwaterTick(CallbackInfo ci) {
        if (!mob.isInWater()) return;
        Gear.Tier tier = Tracker.get(mob);
        if (tier == Gear.Tier.NONE) return;

        mob.setZza(0.0F); // ไม่ใช้แรงเดินหน้าปกติของน้ำซ้อนกับแรงที่เราคุมเอง
        if (tier == Gear.Tier.DROWNED) {
            rwg$swim();
        } else {
            rwg$walk();
        }
        ci.cancel();
    }

    /** ว่ายแบบ Drowned: เร่งเข้าหาจุดหมายแบบ 3 มิติ แนวตั้งใช้ค่าทิศที่ทำให้เป็นหน่วย */
    @Unique
    private void rwg$swim() {
        if (!rwg$isMoveTo() || mob.getNavigation().isDone()) {
            mob.setSpeed(0.0F);
            rwg$brake();
            if (rwg$isMoveTo()) rwg$setWait();
            return;
        }
        double dx = wantedX - mob.getX();
        double dy = wantedY - mob.getY();
        double dz = wantedZ - mob.getZ();
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist < 1.0E-4) {
            rwg$setWait();
            rwg$brake();
            return;
        }
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
        mob.setYRot(rotlerp(mob.getYRot(), yaw, 90.0F));
        mob.yBodyRot = mob.getYRot();

        float target = (float) (speedModifier * mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
        float speed = Mth.lerp(0.125F, mob.getSpeed(), target);
        mob.setSpeed(speed);

        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double clamp = horizontal > 4.0 ? 4.0 / horizontal : 1.0; // จุดไกลไม่ทำให้พุ่งแรงเกิน
        double gain = 0.005 * Config.swimFactor();
        Vec3 dm = mob.getDeltaMovement();
        mob.setDeltaMovement(
                dm.x + speed * dx * clamp * gain,
                dm.y + speed * (dy / dist) * 0.1,
                dm.z + speed * dz * clamp * gain);
    }

    /** เดินใต้น้ำแบบบนบก: จมลงพื้น ตั้งความเร็วแนวนอนตรงไปยังจุดหมาย ก้าวขึ้นที่สูงเมื่อชน */
    @Unique
    private void rwg$walk() {
        Vec3 dm = mob.getDeltaMovement();
        double ny = dm.y;
        if (!mob.onGround()) {
            ny = Math.max(ny - Config.sinkSpeed(), -0.3); // จมลงพื้น ไม่ลอยขึ้นผิวน้ำ
        }

        if (!rwg$isMoveTo()) {
            mob.setDeltaMovement(dm.x * 0.3, ny, dm.z * 0.3);
            return;
        }
        double dx = wantedX - mob.getX();
        double dy = wantedY - mob.getY();
        double dz = wantedZ - mob.getZ();
        double h2 = dx * dx + dz * dz;
        if (h2 + dy * dy < 2.5000003E-7) {
            rwg$setWait();
            mob.setDeltaMovement(dm.x * 0.3, ny, dm.z * 0.3);
            return;
        }
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
        mob.setYRot(rotlerp(mob.getYRot(), yaw, 90.0F));

        double vx = 0.0;
        double vz = 0.0;
        if (h2 > 0.04) {
            double len = Math.sqrt(h2);
            double v = mob.getAttributeValue(Attributes.MOVEMENT_SPEED) * speedModifier * Config.walkFactor();
            v = Math.min(v, len); // ไม่พุ่งเกินจุดหมายใน tick เดียว
            vx = dx / len * v;
            vz = dz / len * v;
        }
        // ชนที่สูงขึ้นไปข้างหน้า (ขั้นบันได/ขอบ) ให้ก้าวขึ้น (ปิดการกระโดดขึ้นผิวน้ำไปแล้ว)
        if (dy > 0.5 && mob.horizontalCollision) ny = 0.25;
        mob.setDeltaMovement(vx, ny, vz);
    }

    @Unique
    private void rwg$brake() {
        Vec3 dm = mob.getDeltaMovement();
        mob.setDeltaMovement(dm.x * 0.3, dm.y, dm.z * 0.3);
    }
}
