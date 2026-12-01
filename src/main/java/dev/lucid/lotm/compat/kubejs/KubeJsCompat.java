package dev.lucid.lotm.compat.kubejs;

import dev.lucid.lotm.compat.CompatManager;

public final class KubeJsCompat implements CompatManager.CompatModule {
    public static final KubeJsCompat INSTANCE = new KubeJsCompat();
    @Override public String modId() { return "kubejs"; }
    @Override public boolean isLoaded() { return false; }
    @Override public void init() {}
}