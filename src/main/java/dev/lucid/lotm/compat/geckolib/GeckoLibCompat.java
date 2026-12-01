package dev.lucid.lotm.compat.geckolib;

import dev.lucid.lotm.compat.CompatManager;

public final class GeckoLibCompat implements CompatManager.CompatModule {
    public static final GeckoLibCompat INSTANCE = new GeckoLibCompat();
    @Override public String modId() { return "geckolib"; }
    @Override public boolean isLoaded() { return false; }
    @Override public void init() {}
}