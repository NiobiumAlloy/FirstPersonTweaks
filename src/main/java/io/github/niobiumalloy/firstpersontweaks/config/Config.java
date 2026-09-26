package io.github.niobiumalloy.firstpersontweaks.config;

public class Config {
    public static Config INSTANCE = new Config();

    public boolean customFovEnabled = true;
    public int customFov = 130;

    public boolean customSwingSpeedEnabled = true;
    public float swingSpeedMultiplier = 2.0f;

    public boolean customHandOffsetEnabled = false;
    public float handOffsetX = 0.0f;
    public float handOffsetY = 0.0f;
    public float handOffsetZ = 0.0f;

    public boolean hideEmptyHandEnabled = false;
}