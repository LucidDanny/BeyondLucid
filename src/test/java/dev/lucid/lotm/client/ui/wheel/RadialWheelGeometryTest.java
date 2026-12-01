package dev.lucid.lotm.client.ui.wheel;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RadialWheelGeometryTest {
    private static final int SLOT_COUNT = 6;
    private static final double CX = 200.0;
    private static final double CY = 150.0;
    private static final double INNER = 45.0;
    private static final double OUTER = 120.0;

    @Test
    void slotZeroIsAtTwelveOClockAndIndicesIncreaseClockwise() {
        assertEquals(0, slotAt(200, 50));
        assertEquals(1, slotAt(300, 150));
        assertEquals(3, slotAt(200, 250));
        assertEquals(4, slotAt(100, 150));
    }

    @Test
    void eachOfTheSixSectorCentersMapsToItsOwnIndex() {
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            double centerAngle = -Math.PI / 2.0 + (slot + 0.5) * (Math.PI * 2.0 / SLOT_COUNT);
            double radius = 80.0;
            double x = CX + Math.cos(centerAngle) * radius;
            double y = CY + Math.sin(centerAngle) * radius;
            assertEquals(slot, RadialWheelGeometry.slotAt(x, y, CX, CY, SLOT_COUNT, INNER, OUTER));
        }
    }

    @Test
    void deadZoneAndOutsideTheRingReturnNoSelection() {
        assertEquals(-1, slotAt(200, 150));
        assertEquals(-1, slotAt(210, 150));
        assertEquals(-1, slotAt(340, 150));
    }

    @Test
    void malformedInputsReturnNoSelection() {
        assertEquals(-1, RadialWheelGeometry.slotAt(Double.NaN, 0, 0, 0, 6, 20, 100));
        assertEquals(-1, RadialWheelGeometry.slotAt(0, 0, 0, 0, 0, 20, 100));
        assertEquals(-1, RadialWheelGeometry.slotAt(0, 0, 0, 0, 6, 100, 20));
    }

    @Test
    void annularSectorHasOuterAndInnerArcsAndIsDeterministic() {
        List<RadialWheelGeometry.Point> sector = RadialWheelGeometry.annularSector(
                CX, CY, INNER, OUTER, 0, SLOT_COUNT, Math.toRadians(3), 12);

        assertEquals(26, sector.size());
        assertTrue(sector.stream().anyMatch(point -> Math.hypot(point.x() - CX, point.y() - CY) > OUTER - 0.001));
        assertTrue(sector.stream().anyMatch(point -> Math.abs(Math.hypot(point.x() - CX, point.y() - CY) - INNER) < 0.001));
        assertFalse(sector.isEmpty());
    }

    @Test
    void wheelRadiusFitsSmallWindows() {
        assertEquals(90.0, RadialWheelGeometry.fitOuterRadius(240, 220, 120.0, 20.0));
        assertEquals(120.0, RadialWheelGeometry.fitOuterRadius(1280, 720, 120.0, 20.0));
        assertEquals(0.0, RadialWheelGeometry.fitOuterRadius(0, 720, 120.0, 20.0));
    }

    private static int slotAt(double x, double y) {
        return RadialWheelGeometry.slotAt(x, y, CX, CY, SLOT_COUNT, INNER, OUTER);
    }
}