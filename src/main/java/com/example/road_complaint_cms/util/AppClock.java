package com.example.road_complaint_cms.util;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public final class AppClock {
    private AppClock() {
    }

    public static LocalDateTime nowUtc() {
        return LocalDateTime.now(ZoneOffset.UTC);
    }
}
