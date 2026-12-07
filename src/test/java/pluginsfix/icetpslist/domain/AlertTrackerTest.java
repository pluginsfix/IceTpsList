package pluginsfix.icetpslist.domain;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

final class AlertTrackerTest {

    @Test
    void allowsFirstAlertAndEnforcesCooldownUntilExpired() {
        AlertTracker tracker = new AlertTracker(60_000L);
        Set<String> alertStatuses = Set.of("low", "critical");

        assertThat(tracker.shouldAlert("excellent", alertStatuses, 1_000L)).isFalse();
        assertThat(tracker.shouldAlert("low", alertStatuses, 1_000L)).isTrue();
        assertThat(tracker.shouldAlert("critical", alertStatuses, 30_000L)).isFalse();
        assertThat(tracker.shouldAlert("critical", alertStatuses, 60_999L)).isFalse();
        assertThat(tracker.shouldAlert("critical", alertStatuses, 61_000L)).isTrue();
    }

    @Test
    void updatesCooldownDynamically() {
        AlertTracker tracker = new AlertTracker(60_000L);
        Set<String> alertStatuses = Set.of("critical");

        assertThat(tracker.shouldAlert("critical", alertStatuses, 1_000L)).isTrue();
        tracker.updateCooldownMillis(5_000L);
        assertThat(tracker.shouldAlert("critical", alertStatuses, 6_000L)).isTrue();
    }

    @Test
    void rejectsNegativeCooldown() {
        assertThatThrownBy(() -> new AlertTracker(-1L))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
