package dev.lucid.lotm;

import dev.lucid.lotm.state.PlayerState;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

public class MasteryCurveTest {
    @Test
    public void masteryLevelFollowsCurve() {
        assertEquals(0, PlayerState.masteryLevel(0));
        assertEquals(1, PlayerState.masteryLevel(1));
        assertEquals(10, PlayerState.masteryLevel(100));
    }

    @Test
    public void advanceSequenceRaisesSpiritualityAndResetsDigestion() {
        PlayerState state = new PlayerState(
                ResourceLocation.fromNamespaceAndPath("lotm", "fool"), 9,
                50.0F, 100.0F, 100.0F, 0.0F, new HashMap<>());
        PlayerState advanced = state.advanceSequence();
        assertEquals(8, advanced.sequence());
        assertEquals(0.0F, advanced.digestion());
        assertEquals(120.0F, advanced.maxSpirituality());
    }

    @Test
    public void lossOfControlAtMadnessLimit() {
        PlayerState state = PlayerState.empty().withMadness(PlayerState.MADNESS_LIMIT);
        assertTrue(state.isLostControl());
        assertFalse(PlayerState.empty().isLostControl());
    }
}