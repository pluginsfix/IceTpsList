package pluginsfix.icetpslist.domain;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class TpsStatusEvaluator {

    public static final String UNKNOWN_STATUS_KEY = "unknown";
    private static final double MAX_DISPLAY_TPS = 20.0;

    private final List<TpsThreshold> sortedThresholds;

    public TpsStatusEvaluator(List<TpsThreshold> thresholds) {
        if (thresholds == null || thresholds.isEmpty()) {
            throw new IllegalArgumentException("At least one TPS threshold is required");
        }
        this.sortedThresholds = thresholds.stream()
                .sorted(Comparator.comparingDouble(TpsThreshold::minTps).reversed())
                .toList();
    }

    public String evaluateKey(double tps) {
        if (!Double.isFinite(tps) || tps < 0.0) {
            return UNKNOWN_STATUS_KEY;
        }
        for (TpsThreshold threshold : sortedThresholds) {
            if (tps >= threshold.minTps()) {
                return threshold.key();
            }
        }
        return UNKNOWN_STATUS_KEY;
    }

    public String formatTps(double tps) {
        if (!Double.isFinite(tps) || tps < 0.0) {
            return "0.00";
        }
        double clamped = Math.min(tps, MAX_DISPLAY_TPS);
        return String.format(Locale.ROOT, "%.2f", clamped);
    }

    public String formatMspt(double mspt) {
        if (!Double.isFinite(mspt) || mspt < 0.0) {
            return "0.0";
        }
        return String.format(Locale.ROOT, "%.1f", mspt);
    }
}
