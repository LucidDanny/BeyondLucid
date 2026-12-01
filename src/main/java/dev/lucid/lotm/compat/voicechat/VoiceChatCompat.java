package dev.lucid.lotm.compat.voicechat;

import dev.lucid.lotm.compat.CompatManager;

public final class VoiceChatCompat implements CompatManager.CompatModule {
    public static final VoiceChatCompat INSTANCE = new VoiceChatCompat();
    @Override public String modId() { return "voicechat"; }
    @Override public boolean isLoaded() { return false; }
    @Override public void init() {}
}