package com.bapting.domain.matching.service;

import java.time.LocalDateTime;

public final class TimeSlotCalculator {

    private TimeSlotCalculator() {
    }

    public static LocalDateTime toThirtyMinuteSlot(LocalDateTime targetTime) {
        int minute = targetTime.getMinute() < 30 ? 0 : 30;
        return targetTime.withMinute(minute).withSecond(0).withNano(0);
    }
}
