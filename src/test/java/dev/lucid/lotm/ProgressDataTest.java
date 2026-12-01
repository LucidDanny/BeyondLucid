package dev.lucid.lotm;

import dev.lucid.lotm.state.ProgressData;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ProgressDataTest {
    private static final ResourceLocation A = ResourceLocation.fromNamespaceAndPath("lotm", "a");
    private static final ResourceLocation B = ResourceLocation.fromNamespaceAndPath("lotm", "b");

    @Test
    public void cooldownTicksDownAndExpires() {
        ProgressData progress = ProgressData.empty().withCooldown(A, 3);
        assertEquals(3, progress.cooldowns().get(A));
        progress = progress.tickCooldowns();
        assertEquals(2, progress.cooldowns().get(A));
        progress = progress.tickCooldowns().tickCooldowns();
        assertFalse(progress.cooldowns().containsKey(A));
    }

    @Test
    public void addTitleDeduplicates() {
        ProgressData progress = ProgressData.empty().addTitle(A).addTitle(A).addTitle(B);
        assertEquals(2, progress.titles().size());
    }

    @Test
    public void equipReplacesSlot() {
        ProgressData progress = ProgressData.empty().equip(0, A).equip(0, B);
        assertEquals(B, progress.equippedSlots().get(0));
    }

    @Test
    public void scenarioLifecycle() {
        ProgressData progress = ProgressData.empty().startScenario(A, 100);
        assertTrue(progress.hasScenario());
        assertEquals(100, progress.scenarioTicksLeft());
        progress = progress.completeScenario();
        assertTrue(progress.scenarioCompleted());
        progress = progress.clearScenario();
        assertFalse(progress.hasScenario());
    }
}