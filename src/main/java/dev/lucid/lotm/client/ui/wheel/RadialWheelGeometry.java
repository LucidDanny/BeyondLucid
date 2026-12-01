package dev.lucid.lotm.client.ui.wheel;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure geometry for a fixed-slot annular ability wheel.
 *
 * <p>This class deliberately has no Minecraft or rendering dependencies so the
 * hit-testing and segment geometry can be unit-tested independently. Screen
 * callers must pass GUI-scaled mouse coordinates, not raw window pixels.</p>
 */
public final class RadialWheelGeometry {
    private static final double TAU = Math.PI * 2.0;
    private static final double TOP_ANGLE = -Math.PI / 2.0;

    private RadialWheelGeometry() {
    }

    /**
     * Returns the permanent slot index under the pointer, or {@code -1} if the
     * pointer is in the dead zone or outside the wheel. Slot zero is centred at
     * twelve o'clock and indices increase clockwise.
     *
     * @param mouseX GUI-scaled pointer x
     * @param mouseY GUI-scaled pointer y
     * @param centerX GUI-scaled wheel centre x
     * @param centerY GUI-scaled wheel centre y
     * @param slotCount number of permanent sectors
     * @param innerRadius inner edge of the annular sectors
     * @param outerRadius outer edge of the annular sectors
     */
    public static int slotAt(
            double mouseX,
            double mouseY,
            double centerX,
            double centerY,
            int slotCount,
            double innerRadius,
            double outerRadius
    ) {
        if (slotCount <= 0
                || !Double.isFinite(mouseX)
                || !Double.isFinite(mouseY)
                || !Double.isFinite(centerX)
                || !Double.isFinite(centerY)
                || !Double.isFinite(innerRadius)
                || !Double.isFinite(outerRadius)
                || innerRadius < 0.0
                || outerRadius <= innerRadius) {
            return -1;
        }

        double dx = mouseX - centerX;
        double dy = mouseY - centerY;
        double distanceSquared = dx * dx + dy * dy;
        if (distanceSquared < innerRadius * innerRadius
                || distanceSquared > outerRadius * outerRadius) {
            return -1;
        }

        double angle = Math.atan2(dy, dx);
        double relative = normalize(angle - TOP_ANGLE);
        double sectorSize = TAU / slotCount;
        int index = (int) Math.floor(relative / sectorSize);
        // Protect against floating-point rounding at the TAU wrap boundary.
        return Math.min(index, slotCount - 1);
    }

    /**
     * Builds the polygon for one annular sector. Vertices are ordered around
     * the outer arc, then backwards along the inner arc, making a simple ring
     * wedge suitable for scanline filling or a custom mesh renderer.
     *
     * @param centerX GUI-scaled centre x
     * @param centerY GUI-scaled centre y
     * @param innerRadius inner radius
     * @param outerRadius outer radius
     * @param slotIndex permanent slot index, zero at twelve o'clock
     * @param slotCount number of permanent sectors
     * @param gapRadians angular gap removed from each side of the sector
     * @param arcSteps number of line segments used to approximate each arc
     */
    public static List<Point> annularSector(
            double centerX,
            double centerY,
            double innerRadius,
            double outerRadius,
            int slotIndex,
            int slotCount,
            double gapRadians,
            int arcSteps
    ) {
        if (slotCount <= 0
                || slotIndex < 0
                || slotIndex >= slotCount
                || innerRadius < 0.0
                || outerRadius <= innerRadius
                || gapRadians < 0.0
                || !Double.isFinite(centerX)
                || !Double.isFinite(centerY)
                || !Double.isFinite(innerRadius)
                || !Double.isFinite(outerRadius)
                || !Double.isFinite(gapRadians)) {
            return List.of();
        }

        double sectorSize = TAU / slotCount;
        double gap = Math.min(gapRadians, sectorSize * 0.90);
        double start = TOP_ANGLE + slotIndex * sectorSize + gap / 2.0;
        double end = TOP_ANGLE + (slotIndex + 1) * sectorSize - gap / 2.0;
        int steps = Math.max(2, Math.min(64, arcSteps));

        List<Point> points = new ArrayList<>((steps + 1) * 2);
        for (int step = 0; step <= steps; step++) {
            double angle = interpolate(start, end, step / (double) steps);
            points.add(pointOnCircle(centerX, centerY, outerRadius, angle));
        }
        for (int step = steps; step >= 0; step--) {
            double angle = interpolate(start, end, step / (double) steps);
            points.add(pointOnCircle(centerX, centerY, innerRadius, angle));
        }
        return List.copyOf(points);
    }

    /** Returns a radius that keeps a wheel inside the smaller GUI dimension. */
    public static double fitOuterRadius(int screenWidth, int screenHeight, double preferredRadius, double margin) {
        if (screenWidth <= 0 || screenHeight <= 0
                || !Double.isFinite(preferredRadius)
                || !Double.isFinite(margin)
                || preferredRadius <= 0.0
                || margin < 0.0) {
            return 0.0;
        }
        double available = (Math.min(screenWidth, screenHeight) / 2.0) - margin;
        return Math.max(0.0, Math.min(preferredRadius, available));
    }

    private static Point pointOnCircle(double centerX, double centerY, double radius, double angle) {
        return new Point(centerX + Math.cos(angle) * radius, centerY + Math.sin(angle) * radius);
    }

    private static double interpolate(double start, double end, double amount) {
        return start + (end - start) * amount;
    }

    private static double normalize(double angle) {
        double result = angle % TAU;
        if (result < 0.0) {
            result += TAU;
        }
        return result;
    }

    public record Point(double x, double y) {
    }
}