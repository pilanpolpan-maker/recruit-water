package com.example.rwg.mixin;

import com.example.rwg.Config;
import com.example.rwg.Gear;
import com.example.rwg.Tracker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.Node;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * ตัวประเมินเส้นทางบนบกของ Recruits (RecruitsPathNodeEvaluator) มีโหมด "amphibious" (isAmphibious) แต่ตั้งไว้เป็น false เสมอ
 * recruit ที่สวมชุดดำน้ำครบ: เปิดโหมดนี้ให้มองน้ำเป็นพื้นที่เดินได้ และเริ่มเส้นทางจากตำแหน่งจริงใต้น้ำ
 * (ของเดิมเมื่ออยู่ในน้ำจะเริ่มจากผิวน้ำเหนือหัว)
 * ตัวหาทางทำงานบน thread แยก จึงอ่านผลตรวจชุดจาก Tracker (เธรดหลักเขียนไว้) ตอน prepare ครั้งเดียวต่อการหาทาง
 */
@Mixin(targets = "com.talhanation.recruits.entities.ai.navigation.RecruitsPathNodeEvaluator", remap = false)
public abstract class RecruitPathEvaluatorMixin {

    @Unique
    private Mob rwg$mob;
    @Unique
    private boolean rwg$gear;

    @Shadow
    protected abstract Node getStartNode(BlockPos pos);

    @Inject(method = "prepare(Lnet/minecraft/world/level/PathNavigationRegion;Lnet/minecraft/world/entity/Mob;)V",
            at = @At("HEAD"), remap = false)
    private void rwg$capture(PathNavigationRegion region, Mob mob, CallbackInfo ci) {
        rwg$mob = mob;
        rwg$gear = Config.pathingTweak() && Tracker.get(mob) != Gear.Tier.NONE;
    }

    @Inject(method = "isAmphibious", at = @At("HEAD"), cancellable = true, remap = false)
    private void rwg$amphibious(CallbackInfoReturnable<Boolean> cir) {
        if (rwg$gear) cir.setReturnValue(true);
    }

    @Inject(method = "getStart", at = @At("HEAD"), cancellable = true, remap = false)
    private void rwg$start(CallbackInfoReturnable<Node> cir) {
        if (rwg$gear && rwg$mob != null && rwg$mob.isInWater()) {
            cir.setReturnValue(getStartNode(BlockPos.containing(rwg$mob.getX(), rwg$mob.getY() + 0.5, rwg$mob.getZ())));
        }
    }
}
