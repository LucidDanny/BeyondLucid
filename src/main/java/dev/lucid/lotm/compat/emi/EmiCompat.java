package dev.lucid.lotm.compat.emi;

import dev.lucid.lotm.compat.CompatManager;

public final class EmiCompat implements CompatManager.CompatModule {
    public static final EmiCompat INSTANCE = new EmiCompat();
    @Override public String modId() { return "emi"; }
    @Override public boolean isLoaded() { return false; }
    @Override public void init() {}
}