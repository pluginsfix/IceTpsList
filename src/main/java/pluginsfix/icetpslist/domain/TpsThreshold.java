package pluginsfix.icetpslist.domain;

public record TpsThreshold(String key, double minTps) {

    public TpsThreshold {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Threshold key must not be blank");
        }
        if (!Double.isFinite(minTps) || minTps < 0.0) {
            throw new IllegalArgumentException("Threshold minTps must be finite and non-negative: " + minTps);
        }
    }
}
