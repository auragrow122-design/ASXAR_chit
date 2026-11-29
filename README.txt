ASXAR CLIENT — Minecraft 1.20.1 Fabric (.jar yig'ish qo'llanmasi)

MUHIM: Minecraft mod (.jar) fayli haqiqiy o'yinda ishlashi uchun u Java 17 + Fabric Loom orqali yig'ilgan bo'lishi kerak.

1-USUL — O'z kompyuteringizda (Windows / Mac / Linux):
  1) Java 17 (JDK 17) va Gradle 8.7 o'rnating (yoki IntelliJ IDEA ichida ushbu papkani oching).
  2) Shu papka ichida terminal ochib bajaring:
     gradle build
  3) Tayyor fayl paydo bo'ladi:
     build/libs/asxar-1.20.1-1.0.0.jar
  4) Shu .jar faylni .minecraft/mods/ papkasiga tashlang (Fabric Loader 1.20.1 + Fabric API o'rnatilgan bo'lishi kerak).

2-USUL — Kompyuterga Java/Gradle o'rnatmasdan (GitHub Actions):
  1) Arxivdagi barcha fayllarni yangi GitHub repozitoriyasiga yuklang (.github/workflows/build.yml ham ichida bor!).
  2) GitHub -> Actions bo'limiga kiring -> tayyor "asxar-1.20.1-jar" artefaktini (.jar) yuklab oling.
  3) Uni .minecraft/mods/ papkasiga tashlang va Minecraft 1.20.1 (Fabric) ni ishga tushiring.

O'yin ichida:
- O'ng Shift (Right Shift) tugmasi ASXAR menyusini ochadi/yopadi.
