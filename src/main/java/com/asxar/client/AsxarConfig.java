package com.asxar.client;

public class AsxarConfig {
    // 0 = UZ, 1 = RU, 2 = EN
    public static int language = 0;
    public static int accentColor = 0xFF10B981;

    // Premium tizimi (Parol: azamvaumar)
    public static boolean isPremium = true;

    // Combat
    public static boolean triggerBotEnabled = true;
    public static double triggerRange = 3.10;
    public static boolean triggerSpamMode = true;
    public static double triggerTiming = 0.92;
    public static int triggerMinCps = 14;
    public static int triggerMaxCps = 18;
    public static boolean triggerSmartCrit = true;
    public static boolean triggerSprintReset = true;
    public static boolean triggerCritOnly = false;
    public static boolean reachEnabled = false;
    public static double reachDistance = 5.50;

    // Movement
    public static boolean autoSprintEnabled = true;

    // Visuals
    public static boolean worldFogEnabled = true;
    public static int worldFogColor = 0x7C3AED;
    public static int worldFogDistance = 77;
    public static boolean targetVisualsEnabled = true;
    public static boolean aspectRatioEnabled = false;
    public static float aspectRatioValue = 1.3333f;
    public static boolean fullBrightEnabled = false;

    // Player & ESP
    public static boolean playerEspEnabled = true;
    public static boolean chestEspEnabled = false;
    public static boolean armorInfoEnabled = false;

    // Misc / Optimization
    public static boolean optimizedEnabled = false;
    public static boolean hudEnabled = true;
    public static boolean targetHudEnabled = true;
}
