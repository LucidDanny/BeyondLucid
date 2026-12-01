package dev.lucid.lotm.compat.curios;

import dev.lucid.lotm.compat.CompatManager;

public final class CuriosCompat implements CompatManager.CompatModule {
    public static final CuriosCompat INSTANCE = new CuriosCompat();
    @Override public String modId() { return "curios"; }
    @Override public boolean isLoaded() { return false; }
    @Override public void init() {}
}