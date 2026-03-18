package com.turboboat994849.app;

public class Constants {

    // World dimensions
    public static final float WORLD_WIDTH  = 480f;
    public static final float WORLD_HEIGHT = 854f;

    // Player boat
    public static final float PLAYER_WIDTH       = 64f;
    public static final float PLAYER_HEIGHT      = 96f;
    public static final float PLAYER_START_X     = WORLD_WIDTH / 2f - 32f;
    public static final float PLAYER_START_Y     = 80f;
    public static final float PLAYER_SPEED       = 320f;  // horizontal movement speed

    // Lane layout (3 lanes)
    public static final int   LANE_COUNT         = 3;
    public static final float LANE_WIDTH         = 140f;
    public static final float LANE_LEFT_X        = 60f;   // left edge of lane 1

    // Obstacle / scroll
    public static final float OBSTACLE_SCROLL_SPEED_BASE  = 300f;  // initial pixels/sec
    public static final float OBSTACLE_SCROLL_SPEED_MAX   = 700f;  // cap
    public static final float OBSTACLE_SPEED_INCREMENT    = 20f;   // increase per level/interval
    public static final float OBSTACLE_SPAWN_INTERVAL     = 1.2f;  // seconds between spawns
    public static final float OBSTACLE_WIDTH               = 60f;
    public static final float OBSTACLE_HEIGHT              = 60f;

    // Fuel / turbo collectible
    public static final float FUEL_WIDTH         = 40f;
    public static final float FUEL_HEIGHT        = 40f;
    public static final float FUEL_SPAWN_INTERVAL = 4f;   // seconds between fuel spawns

    // Turbo meter
    public static final float TURBO_MAX          = 100f;
    public static final float TURBO_DRAIN_RATE   = 20f;   // per second while boosting
    public static final float TURBO_FILL_AMOUNT  = 30f;   // gained per fuel pickup
    public static final float TURBO_SPEED_MULT   = 1.8f;  // scroll speed multiplier when turbo active

    // Scoring
    public static final int   SCORE_PER_SECOND   = 10;    // passive score gain per second
    public static final int   COIN_SCORE_VALUE   = 50;    // score added when coin / fuel collected
    public static final int   COIN_COLLECT_COINS = 5;     // coins awarded per fuel can

    // Coin / currency (garage)
    public static final int   SKIN_2_PRICE       = 100;
    public static final int   SKIN_3_PRICE       = 150;

    // Difficulty levels (obstacle speed multipliers)
    public static final float DIFF_EASY_MULT     = 0.75f;
    public static final float DIFF_NORMAL_MULT   = 1.0f;
    public static final float DIFF_HARD_MULT     = 1.5f;

    // UI button sizes
    public static final float BTN_MAIN_W         = 240f;
    public static final float BTN_MAIN_H         = 56f;
    public static final float BTN_SECONDARY_W    = 200f;
    public static final float BTN_SECONDARY_H    = 48f;
    public static final float BTN_ICON_SIZE      = 60f;
    public static final float BTN_BACK_SIZE      = 48f;

    // Font sizes
    public static final int   FONT_SIZE_SMALL    = 16;
    public static final int   FONT_SIZE_BODY     = 24;
    public static final int   FONT_SIZE_TITLE    = 48;
    public static final int   FONT_SIZE_HUD      = 20;
    public static final int   FONT_SIZE_HEADER   = 36;

    // HUD
    public static final float HUD_TURBO_BAR_W   = 140f;
    public static final float HUD_TURBO_BAR_H   = 16f;
    public static final float HUD_MARGIN         = 16f;

    // Leaderboard
    public static final int   LEADERBOARD_SIZE   = 10;

    // Course ids
    public static final int   COURSE_AMAZON      = 0;
    public static final int   COURSE_ARCTIC      = 1;
    public static final int   COURSE_NEON        = 2;

    // SharedPreferences keys
    public static final String PREFS_NAME        = "GamePrefs";
    public static final String PREF_HIGH_SCORE   = "highScore";
    public static final String PREF_COINS        = "coins";
    public static final String PREF_MUSIC        = "musicEnabled";
    public static final String PREF_SFX          = "sfxEnabled";
    public static final String PREF_SKIN         = "selectedSkin";
    public static final String PREF_DIFFICULTY   = "difficulty";
    public static final String PREF_LB_PREFIX    = "lb_score_";  // append index 0-9
}
