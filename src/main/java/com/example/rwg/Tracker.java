package com.example.rwg;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.world.entity.Mob;

/**
 * เก็บผลตรวจชุดของ recruit แต่ละตัว ให้ตัวหาทางของ Recruits (ทำงานบน thread แยกแบบ async) อ่านได้อย่างปลอดภัย
 * เธรดหลักเป็นคนเขียน (ทุก 20 tick) ตัวหาทางอ่านอย่างเดียว ไม่ต้องไปแตะอุปกรณ์ของเอนทิตีโดยตรง
 */
public final class Tracker {
    private static final Map<Mob, Gear.Tier> TIERS = Collections.synchronizedMap(new WeakHashMap<>());

    private Tracker() {}

    public static void set(Mob mob, Gear.Tier tier) {
        if (tier == Gear.Tier.NONE) TIERS.remove(mob);
        else TIERS.put(mob, tier);
    }

    public static Gear.Tier get(Mob mob) {
        Gear.Tier t = TIERS.get(mob);
        return t == null ? Gear.Tier.NONE : t;
    }
}
