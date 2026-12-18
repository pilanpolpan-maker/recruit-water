Recruits Water Gear (NeoForge 1.21.1)  [modId rwg]

ชุดที่ตรวจ (ID ไอเทมของ Create):
  ถังอากาศ (อก) : create:copper_backtank หรือ create:netherite_backtank
  หมวก          : create:copper_diving_helmet หรือ create:netherite_diving_helmet
  รองเท้า       : create:copper_diving_boots หรือ create:netherite_diving_boots
  ต้องมี "ถังอากาศ + หมวก" จึงหายใจใต้น้ำได้ และดูที่เท้า:
    ไม่ใส่รองเท้าดำน้ำ -> DROWNED  ว่ายดำน้ำแบบ Drowned
    ใส่รองเท้าดำน้ำ     -> SEABED   เดินใต้น้ำแบบบนบก ไม่พยายามขึ้นจากน้ำ
    ถังหรือหมวกไม่ครบ   -> ไม่มีผล

สิ่งที่แก้ (รอบนี้):
  - ตัด "แรงกระโดดขึ้นผิวน้ำ" ทิ้ง (MobNoJumpMixin): goal ของ Recruits หลายตัว (เดินไปจุดหมาย, ติดตาม, โจมตี, เฝ้าที่, ...)
    สั่งกระโดดตอนอยู่ในน้ำ ซึ่งดันให้ลอยขึ้น ตอนนี้ปิดการกระโดดทั้งหมดสำหรับตัวที่สวมชุดและอยู่ในน้ำ
    และ WaterGearGoal (priority -1) บล็อก RecruitFloatGoal ที่ดันตัวขึ้นผิวน้ำ
  - เขียนการเคลื่อนที่ใต้น้ำใหม่ที่ MoveControl (MoveControlMixin) จึงคุมทิศทางได้ตามที่สั่ง:
      DROWNED : ดึงเข้าหาจุดหมายแบบ 3 มิติเหมือน Drowned (ดำลง/ลอยขึ้นตามเส้นทาง) หันหน้าไปทางที่ว่าย
      SEABED  : จมลงพื้น แล้วเดินตามจุดหมายด้วยความเร็วแบบบนบก ก้าวขึ้นที่สูงเมื่อชน
      ทั้งคู่ : เบรกแนวนอนทันทีเมื่อไม่มีจุดหมาย ไม่ไถลต่อ ไม่ใช้แรงเดินหน้าปกติของน้ำซ้อน
  - ตัวหาทางของ Recruits มองน้ำเป็นพื้นที่เดินได้ และเริ่มเส้นทางจากตำแหน่งจริงใต้น้ำ (pathingTweak)

หมายเหตุ: อากาศเติมให้เต็มโดยมอดนี้ ไม่ได้หักอากาศในถังของ Create
ตั้งค่า: config/rwg-common.toml (enableDrownedSwim, enableSeabedWalk, breatheUnderwater, pathingTweak,
        drownedSwimFactor, seabedSinkSpeed, seabedWalkFactor)
ต้องมี: Recruits 1.15.2+   (Create เป็นตัวเลือก มอดนี้อ้างแค่ ID ไอเทม)
Build: push ขึ้น GitHub แล้วดูแท็บ Actions -> Artifacts   ยังไม่ได้ compile/ทดสอบในเกม
ถ้าไม่ทำงาน: ดู latest.log (ข้อความ mixin ของ rwg ล้มเหลว) หรือปิดแต่ละส่วนใน config
