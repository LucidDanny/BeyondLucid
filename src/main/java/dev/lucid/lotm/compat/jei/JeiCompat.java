package dev.lucid.lotm.compat.jei;

import dev.lucid.lotm.compat.CompatManager;

public final class JeiCompat implements CompatManager.CompatModule {
    public static final JeiCompat INSTANCE = new JeiCompat();
    @Override public String modId() { return "jei"; }
    @Override public boolean isLoaded() { return false; }
    @Override public void init() {}
}