package com.mssys.retail.command.common;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

public final class TestClock extends Clock {
    private Instant instant;
    private final ZoneId zone;

    public TestClock(Instant instant, ZoneId zone) {
        this.instant = instant;
        this.zone = zone;
    }

    public void plusSeconds(long s) {
        this.instant = this.instant.plusSeconds(s);
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return new TestClock(instant, zone);
    }

    @Override
    public Instant instant() {
        return instant;
    }
}
