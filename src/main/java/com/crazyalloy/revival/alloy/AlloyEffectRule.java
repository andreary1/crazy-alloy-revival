package com.crazyalloy.revival.alloy;

/**
 * How one material's points become an effect: nothing below {@code minPoints}, then {@code perPoint} for every point,
 * never more than {@code max}. Points are counted separately (see {@link AlloyPoints}); this is only the conversion.
 */
public record AlloyEffectRule(AlloyEffectType type, int minPoints, double perPoint, double max) {
    public static final AlloyEffectRule NONE = new AlloyEffectRule(AlloyEffectType.NONE, 1, 0.0, 0.0);

    public double value(int points) {
        if (type == AlloyEffectType.NONE || points <= 0 || points < minPoints) {
            return 0.0;
        }
        return Math.min(max, perPoint * points);
    }
}
