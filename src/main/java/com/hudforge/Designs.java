package com.hudforge;

/** Nombres de los diseños de cada elemento (los originales + los 10 nuevos). */
public final class Designs {
    private Designs() {}

    public static String[] names(String key) {
        switch (key) {
            case "hotbar": return HotbarRenderer.STYLES;
            case "inventory": return InventoryStyles.INV_STYLES;
            case "quickbar": return InventoryStyles.QUICK_STYLES;
            case "crosshair": return CrosshairRenderer.STYLES;
            case "effects": return EffectsRenderer.STYLES;
            default: return BarsRenderer.STYLES;
        }
    }

    public static int count(String key) { return names(key).length; }
}
