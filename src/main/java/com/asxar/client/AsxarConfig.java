package com.asxar.client;

public class AsxarConfig {
    // 0 = UZ, 1 = RU, 2 = EN
    public static int language = 0;
    public static int accentColor = 0xFF10B981;

    // Combat (TriggerBot)
    public static boolean triggerBotEnabled = false;
    public static double triggerRange = 3.60;
    public static boolean triggerSpamMode = false;
    public static double triggerTiming = 0.92;
    public static int triggerMinCps = 9;
    public static int triggerMaxCps = 13;
    public static boolean triggerSmartCrit = true;
    public static boolean triggerCritOnly = false;
    public static boolean triggerLegitMiss = true;

    // Movement
    public static boolean autoSprintEnabled = true;

    // Visuals
    public static boolean worldFogEnabled = true;
    public static int worldFogColor = 0x7C3AED;
    public static int worldFogDistance = 64;
    public static boolean targetVisualsEnabled = true;
    public static boolean fullBrightEnabled = false;

    // Client HUD
    public static boolean hudEnabled = true;
    public static boolean targetHudEnabled = true;
}
