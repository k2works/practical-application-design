package com.example.accounting.testsupport;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

/** 「15 分が過ぎると」を待たずに確かめるための時計。進めた分だけ、今の時刻より先を指す。 */
public final class 進められる時計 extends Clock {

    private final Clock 元;
    private Duration 進み = Duration.ZERO;

    public 進められる時計(Clock 元) {
        super();
        this.元 = 元;
    }

    public void 進める(Duration 長さ) {
        進み = 進み.plus(長さ);
    }

    public void 戻す() {
        進み = Duration.ZERO;
    }

    @Override
    public ZoneId getZone() {
        return 元.getZone();
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return Clock.offset(元.withZone(zone), 進み);
    }

    @Override
    public Instant instant() {
        return 元.instant().plus(進み);
    }
}
