package com.example.rwg.mixin;

import com.example.rwg.Gear;
import com.example.rwg.Tracker;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * goal ของ Recruits หลายตัว (เดินไปจุดหมาย, ติดตาม, โจมตี, เฝ้าที่, ...) สั่ง JumpControl.jump() ตอนอยู่ในน้ำ
 * ซึ่งเป็นแรงที่ดันให้ recruit ลอยขึ้นผิวน้ำ/พยายามขึ้นจากน้ำ ที่นี่ปิดการกระโดดทิ้งทุกกรณี สำหรับตัวที่สวมชุดดำน้ำและอยู่ในน้ำ
 * (ท้าย serverAiStep ก่อนที่เกมจะนำค่า jumping ไปใช้) ตรวจ isInWater ก่อน จึงไม่กระทบม็อบอื่น
 */
@Mixin(Mob.class)
public abstract class MobNoJumpMixin {

    @Inject(method = "serverAiStep", at = @At("TAIL"), remap = false)
    private void rwg$noJumpUnderwater(CallbackInfo ci) {
        Mob self = (Mob) (Object) this;
        if (self.isInWater() && Tracker.get(self) != Gear.Tier.NONE) {
            self.setJumping(false);
        }
    }
}
