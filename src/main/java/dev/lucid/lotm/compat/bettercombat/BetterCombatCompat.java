package dev.lucid.lotm.compat.bettercombat;

import dev.lucid.lotm.compat.CompatManager;

public final class BetterCombatCompat implements CompatManager.CompatModule {
    public static final BetterCombatCompat INSTANCE = new BetterCombatCompat();
    @Override public String modId() { return "bettercombat"; }
    @Override public boolean isLoaded() { return false; }
    @Override public void init() {}
}