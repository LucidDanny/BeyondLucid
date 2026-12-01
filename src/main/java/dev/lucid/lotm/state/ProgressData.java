package dev.lucid.lotm.state;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Non-canon progression layer (cooldowns, titles, insight, equipped slots, active scenario).
 * Kept separate from PlayerState so canon state stays clean.
 */
public record ProgressData(
        Map<ResourceLocation, Integer> cooldowns,
        List<ResourceLocation> titles,
        int insight,
        List<ResourceLocation> equippedSlots,
        ResourceLocation activeScenario,
        int scenarioTicksLeft,
        boolean scenarioCompleted
) {
    public static final ResourceLocation NONE = ResourceLocation.fromNamespaceAndPath("lotm", "none");
    public static final int QUICK_SLOT_COUNT = 6;

    public static ProgressData empty() {
        return new ProgressData(new HashMap<>(), new ArrayList<>(), 0,
                new ArrayList<>(List.of(NONE, NONE, NONE, NONE, NONE, NONE)), NONE, 0, false);
    }

    public static final Codec<ProgressData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT).optionalFieldOf("cooldowns", new HashMap<>()).forGetter(ProgressData::cooldowns),
            ResourceLocation.CODEC.listOf().optionalFieldOf("titles", new ArrayList<>()).forGetter(ProgressData::titles),
            Codec.INT.optionalFieldOf("insight", 0).forGetter(ProgressData::insight),
            ResourceLocation.CODEC.listOf().optionalFieldOf("equippedSlots", new ArrayList<>(List.of(NONE, NONE, NONE, NONE, NONE, NONE))).forGetter(ProgressData::equippedSlots),
            ResourceLocation.CODEC.optionalFieldOf("activeScenario", NONE).forGetter(ProgressData::activeScenario),
            Codec.INT.optionalFieldOf("scenarioTicksLeft", 0).forGetter(ProgressData::scenarioTicksLeft),
            Codec.BOOL.optionalFieldOf("scenarioCompleted", false).forGetter(ProgressData::scenarioCompleted)
    ).apply(instance, ProgressData::new));

    public ProgressData withCooldown(ResourceLocation id, int ticks) {
        Map<ResourceLocation, Integer> updated = new HashMap<>(cooldowns);
        updated.put(id, ticks);
        return new ProgressData(updated, titles, insight, equippedSlots, activeScenario, scenarioTicksLeft, scenarioCompleted);
    }

    public ProgressData tickCooldowns() {
        Map<ResourceLocation, Integer> updated = new HashMap<>();
        for (var entry : cooldowns.entrySet()) {
            int next = entry.getValue() - 1;
            if (next > 0) updated.put(entry.getKey(), next);
        }
        return new ProgressData(updated, titles, insight, equippedSlots, activeScenario, scenarioTicksLeft, scenarioCompleted);
    }

    public ProgressData addTitle(ResourceLocation title) {
        if (titles.contains(title)) return this;
        List<ResourceLocation> updated = new ArrayList<>(titles);
        updated.add(title);
        return new ProgressData(cooldowns, updated, insight, equippedSlots, activeScenario, scenarioTicksLeft, scenarioCompleted);
    }

    public ProgressData addInsight(int amount) {
        return new ProgressData(cooldowns, titles, insight + amount, equippedSlots, activeScenario, scenarioTicksLeft, scenarioCompleted);
    }

    public ProgressData equip(int slot, ResourceLocation id) {
        List<ResourceLocation> updated = new ArrayList<>(equippedSlots);
        while (updated.size() <= slot) updated.add(NONE);
        updated.set(slot, id);
        return new ProgressData(cooldowns, titles, insight, updated, activeScenario, scenarioTicksLeft, scenarioCompleted);
    }

    public ProgressData unequip(int slot) {
        if (slot < 0 || slot >= equippedSlots.size()) return this;
        return equip(slot, NONE);
    }

    /** Returns all six slot entries (including empty ones) with their index. Used by the radial wheel. */
    public List<Slot> wheelSlots() {
        List<Slot> result = new ArrayList<>();
        for (int i = 0; i < QUICK_SLOT_COUNT; i++) {
            ResourceLocation id = i < equippedSlots.size() ? equippedSlots.get(i) : NONE;
            result.add(new Slot(i, id));
        }
        return result;
    }

    public record Slot(int index, ResourceLocation id) {}

public ProgressData startScenario(ResourceLocation id, int deadlineTicks) {
        return new ProgressData(cooldowns, titles, insight, equippedSlots, id, deadlineTicks, false);
    }

    public ProgressData completeScenario() {
        return new ProgressData(cooldowns, titles, insight, equippedSlots, activeScenario, scenarioTicksLeft, true);
    }

    public ProgressData clearScenario() {
        return new ProgressData(cooldowns, titles, insight, equippedSlots, NONE, 0, false);
    }

    public boolean hasScenario() {
        return !NONE.equals(activeScenario);
    }
}