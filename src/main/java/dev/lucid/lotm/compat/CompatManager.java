package dev.lucid.lotm.compat;

import java.util.ArrayList;
import java.util.List;

/**
 * Registry of optional compatibility modules. Each module is an isolated class that must
 * NOT import optional-mod classes from common code paths. Modules are only touched after a
 * presence check. P0: empty registry.
 */
public final class CompatManager {
    private static final List<CompatModule> MODULES = new ArrayList<>();

    private CompatManager() {}

    public interface CompatModule {
        String modId();
        boolean isLoaded();
        void init();
    }

    public static void register(CompatModule module) {
        MODULES.add(module);
    }

    public static void initAll() {
        for (CompatModule module : MODULES) {
            if (module.isLoaded()) {
                module.init();
            }
        }
    }
}