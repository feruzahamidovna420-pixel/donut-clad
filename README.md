# Nova Client (Fabric 1.20.1)

Neon binafsha ClickGUI, HUD va singleplayer vositalari.

## Yig'ish
Java 17 va Gradle 8.5+ kerak (internet bilan):

    gradle wrapper --gradle-version 8.5   # bir marta
    ./gradlew build                       # build/libs/novaclient-1.0.0.jar
    ./gradlew runClient                   # sinov uchun o'yinni ishga tushirish

Tayyor jar'ni `.minecraft/mods` ga Fabric Loader 0.15+ va Fabric API 0.92.2+1.20.1 bilan birga qo'ying.

## Boshqaruv
- **F12**: ClickGUI ochish/yopish (Controls'da o'zgartiriladi)
- Chap klik: modulni yoqish; o'ng klik: sozlamalar; sarlavhani sudrab panelni ko'chirish
- **C** (ushlab turish): Zoom

## Modullar
- **ESP** (faqat shaxsiy singleplayer dunyoda; serverda va LAN'da o'chiq):
  Block ESP (Block Selector bilan istalgan bloklar), Bedrock ESP, Diamond ESP,
  Other Blocks ESP (ruda, ancient debris, sandiq, spawner), Entity ESP (mob), Vehicle ESP (minecart, boat, chest boat, boshqa transport; yerdagi itemlar kirmaydi)
- **AUTO** (faqat singleplayer): Auto Eat, Auto Elytra (havoda ochadi, Shift bilan tushadi)
- **HUD:** Watermark, FPS, Coordinates, Direction, Ping, Clock, Keystrokes, Armor HUD
- **Movement:** Toggle Sprint, Zoom

Block ESP sozlamalarida "Block Selector" qatorini bosing: qidiruvli oyna ochiladi, xohlagancha blok tanlanadi.

Sozlamalar `config/novaclient.json` ga saqlanadi.
