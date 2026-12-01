package dev.lucid.lotm.compat.veil;

import dev.lucid.lotm.compat.CompatManager;

public final class VeilCompat implements CompatManager.CompatModule {
    public static final VeilCompat INSTANCE = new VeilCompat();
    @Override public String modId() { return "veil"; }
    @Override public boolean isLoaded() { return false; }
    @Override public void init() {}
}