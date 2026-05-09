package com.bapting.domain.matching.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class TimeSlotCalculatorTest {

    @Test
    void shouldRoundDownToHalfHourSlot() {
        LocalDateTime input = LocalDateTime.of(2026, 5, 9, 12, 14, 59, 999_999_999);

        LocalDateTime result = TimeSlotCalculator.toThirtyMinuteSlot(input);

        assertThat(result).isEqualTo(LocalDateTime.of(2026, 5, 9, 12, 0, 0, 0));
    }

    @Test
    void shouldRoundDownToThirtyMinuteWhenMinuteIsAfterThirty() {
        LocalDateTime input = LocalDateTime.of(2026, 5, 9, 12, 35, 20);

        LocalDateTime result = TimeSlotCalculator.toThirtyMinuteSlot(input);

        assertThat(result).isEqualTo(LocalDateTime.of(2026, 5, 9, 12, 30, 0, 0));
    }
}
