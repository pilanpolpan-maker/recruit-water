package com.example.rwg;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** ตรวจชุดดำน้ำของ Create ที่ recruit สวมอยู่ (อ้างด้วย ID ไอเทม ไม่ต้องมี jar ของ Create ตอน build) */
public final class Gear {

    /** NONE = ไม่มีผล | DROWNED = ดำน้ำแบบ Drowned (ไม่ใส่รองเท้า) | SEABED = เดินใต้น้ำ (ใส่รองเท้า) */
    public enum Tier { NONE, DROWNED, SEABED }

    private static final ResourceLocation COPPER_BACKTANK = ResourceLocation.parse("create:copper_backtank");
    private static final ResourceLocation NETHERITE_BACKTANK = ResourceLocation.parse("create:netherite_backtank");
    private static final ResourceLocation COPPER_HELMET = ResourceLocation.parse("create:copper_diving_helmet");
    private static final ResourceLocation NETHERITE_HELMET = ResourceLocation.parse("create:netherite_diving_helmet");
    private static final ResourceLocation COPPER_BOOTS = ResourceLocation.parse("create:copper_diving_boots");
    private static final ResourceLocation NETHERITE_BOOTS = ResourceLocation.parse("create:netherite_diving_boots");

    private Gear() {}

    private static ResourceLocation id(ItemStack stack) {
        return stack.isEmpty() ? null : BuiltInRegistries.ITEM.getKey(stack.getItem());
    }

    /**
     * ต้องมีถังอากาศ (ทองแดงหรือเนเธอไรต์) ที่อก + หมวกดำน้ำ (ทองแดงหรือเนเธอไรต์) จึงหายใจใต้น้ำได้ แล้วดูที่เท้า:
     *  - ใส่รองเท้าดำน้ำ (ทองแดงหรือเนเธอไรต์) -> SEABED (เดินใต้น้ำ)
     *  - ไม่ใส่รองเท้าดำน้ำ (ว่าง/รองเท้าอื่น) -> DROWNED (ว่ายดำน้ำแบบ Drowned)
     *  - ถังหรือหมวกไม่ครบ -> NONE
     */
    public static Tier tierOf(LivingEntity e) {
        ResourceLocation chest = id(e.getItemBySlot(EquipmentSlot.CHEST));
        if (!COPPER_BACKTANK.equals(chest) && !NETHERITE_BACKTANK.equals(chest)) return Tier.NONE;

        ResourceLocation head = id(e.getItemBySlot(EquipmentSlot.HEAD));
        if (!COPPER_HELMET.equals(head) && !NETHERITE_HELMET.equals(head)) return Tier.NONE;

        ResourceLocation feet = id(e.getItemBySlot(EquipmentSlot.FEET));
        if (COPPER_BOOTS.equals(feet) || NETHERITE_BOOTS.equals(feet)) return Tier.SEABED;
        return Tier.DROWNED;
    }
}
