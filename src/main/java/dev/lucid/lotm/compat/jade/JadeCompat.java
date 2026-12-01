package dev.lucid.lotm.compat.jade;

import dev.lucid.lotm.compat.CompatManager;

public final class JadeCompat implements CompatManager.CompatModule {
    public static final JadeCompat INSTANCE = new JadeCompat();
    @Override public String modId() { return "jade"; }
    @Override public boolean isLoaded() { return false; }
    @Override public void init() {}
}