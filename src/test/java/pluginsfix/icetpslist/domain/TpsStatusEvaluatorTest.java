package pluginsfix.icetpslist.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

final class TpsStatusEvaluatorTest {

    private final TpsStatusEvaluator evaluator = new TpsStatusEvaluator(List.of(
            new TpsThreshold("critical", 0.0),
            new TpsThreshold("excellent", 18.0),
            new TpsThreshold("low", 13.0),
            new TpsThreshold("normal", 16.5)
    ));

    @Test
    void evaluatesThresholdsInDescendingOrderRegardlessOfInputOrder() {
        assertThat(evaluator.evaluateKey(20.0)).isEqualTo("excellent");
        assertThat(evaluator.evaluateKey(18.0)).isEqualTo("excellent");
        assertThat(evaluator.evaluateKey(17.99)).isEqualTo("normal");
        assertThat(evaluator.evaluateKey(16.5)).isEqualTo("normal");
        assertThat(evaluator.evaluateKey(16.49)).isEqualTo("low");
        assertThat(evaluator.evaluateKey(13.0)).isEqualTo("low");
        assertThat(evaluator.evaluateKey(12.99)).isEqualTo("critical");
        assertThat(evaluator.evaluateKey(0.0)).isEqualTo("critical");
    }

    @Test
    void returnsUnknownForNegativeOrNonFiniteTps() {
        assertThat(evaluator.evaluateKey(-0.1)).isEqualTo(TpsStatusEvaluator.UNKNOWN_STATUS_KEY);
        assertThat(evaluator.evaluateKey(Double.NaN)).isEqualTo(TpsStatusEvaluator.UNKNOWN_STATUS_KEY);
        assertThat(evaluator.evaluateKey(Double.POSITIVE_INFINITY)).isEqualTo(TpsStatusEvaluator.UNKNOWN_STATUS_KEY);
    }

    @Test
    void formatsAndClampsTpsToTwenty() {
        assertThat(evaluator.formatTps(20.05)).isEqualTo("20.00");
        assertThat(evaluator.formatTps(18.5)).isEqualTo("18.50");
        assertThat(evaluator.formatTps(0.0)).isEqualTo("0.00");
        assertThat(evaluator.formatTps(-1.0)).isEqualTo("0.00");
        assertThat(evaluator.formatTps(Double.NaN)).isEqualTo("0.00");
    }

    @Test
    void formatsMsptWithOneDecimalPlace() {
        assertThat(evaluator.formatMspt(12.34)).isEqualTo("12.3");
        assertThat(evaluator.formatMspt(0.0)).isEqualTo("0.0");
        assertThat(evaluator.formatMspt(-5.0)).isEqualTo("0.0");
        assertThat(evaluator.formatMspt(Double.NaN)).isEqualTo("0.0");
    }

    @Test
    void rejectsEmptyThresholdsAndInvalidValues() {
        assertThatThrownBy(() -> new TpsStatusEvaluator(List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new TpsThreshold(" ", 10.0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new TpsThreshold("low", -1.0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new TpsThreshold("low", Double.NaN))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
