package dev.sultan.client;

public enum Mod {
    FPS("FPS Counter", true), COORDS("Coordinates", true), KEYS("Keystrokes", true),
    CPS("CPS Counter", true), ARMOR("Armor Status", true), PING("Ping Display", false),
    DIRECTION("Direction HUD", false), CLOCK("Clock", false), POTION("Potion HUD", true),
    STOPWATCH("Stopwatch", false), COOLDOWN("Cooldown", false),
    SPRINT("Toggle Sprint", false), ZOOM("Zoom (hold C)", true);

    public final String title;
    public final boolean defaultOn;

    Mod(String title, boolean defaultOn) { this.title = title; this.defaultOn = defaultOn; }

    public boolean isHud() { return this != SPRINT && this != ZOOM; }
}
