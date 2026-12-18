package com.example.rwg;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/rwg-common.toml (แก้ได้โดยไม่ต้อง build ใหม่ รีสตาร์ตเกม/เซิร์ฟเวอร์เพื่อให้มีผล) */
public final class Config {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLE_DROWNED = B
            .comment("ไม่ใส่รองเท้าดำน้ำ (มีถังอากาศ + หมวก): ว่ายดำน้ำแบบ Drowned (ปิดได้)")
            .define("enableDrownedSwim", true);

    public static final ModConfigSpec.BooleanValue ENABLE_SEABED = B
            .comment("ใส่รองเท้าดำน้ำ (มีถังอากาศ + หมวก): เดินใต้น้ำแบบบนบก ไม่พยายามขึ้นจากน้ำ (ปิดได้)")
            .define("enableSeabedWalk", true);

    public static final ModConfigSpec.BooleanValue BREATHE = B
            .comment("สวมชุดแล้วหายใจใต้น้ำได้ไม่จม (เติมอากาศให้เต็มทุก tick) ไม่ได้หักอากาศจากถังของ Create")
            .define("breatheUnderwater", true);

    public static final ModConfigSpec.BooleanValue PATHING_TWEAK = B
            .comment("ให้ตัวหาทางของ Recruits มองน้ำเป็นพื้นที่เดินได้ และเริ่มเส้นทางจากตำแหน่งจริงใต้น้ำ (ไม่ใช่ผิวน้ำ) ปิดถ้าเจอปัญหาหาทาง")
            .define("pathingTweak", true);

    public static final ModConfigSpec.DoubleValue SWIM_FACTOR = B
            .comment("โหมด Drowned: ตัวคูณความเร็วว่ายแนวนอน (1.0 = ความเร็วแบบ Drowned ของเกม) ยิ่งมากยิ่งเร็ว")
            .defineInRange("drownedSwimFactor", 3.0, 0.5, 10.0);

    public static final ModConfigSpec.DoubleValue SINK_SPEED = B
            .comment("โหมดเดินใต้น้ำ: แรงดึงลงสู่พื้นต่อ tick (บล็อก) ยิ่งมากยิ่งจมเร็ว")
            .defineInRange("seabedSinkSpeed", 0.04, 0.0, 0.2);

    public static final ModConfigSpec.DoubleValue WALK_FACTOR = B
            .comment("โหมดเดินใต้น้ำ: ตัวคูณความเร็วเดิน (ความเร็วบนบกของ recruit ≈ 2.15 เท่าของค่า movement speed ต่อ tick) ลดถ้าอยากเดินช้ากว่าบนบก")
            .defineInRange("seabedWalkFactor", 2.15, 0.3, 6.0);

    public static final ModConfigSpec SPEC = B.build();

    private Config() {}

    public static boolean drowned() { try { return ENABLE_DROWNED.get(); } catch (Throwable t) { return true; } }
    public static boolean seabed() { try { return ENABLE_SEABED.get(); } catch (Throwable t) { return true; } }
    public static boolean breathe() { try { return BREATHE.get(); } catch (Throwable t) { return true; } }
    public static boolean pathingTweak() { try { return PATHING_TWEAK.get(); } catch (Throwable t) { return true; } }
    public static double swimFactor() { try { return SWIM_FACTOR.get(); } catch (Throwable t) { return 3.0; } }
    public static double sinkSpeed() { try { return SINK_SPEED.get(); } catch (Throwable t) { return 0.04; } }
    public static double walkFactor() { try { return WALK_FACTOR.get(); } catch (Throwable t) { return 2.15; } }
}
