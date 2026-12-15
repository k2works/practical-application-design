package com.example.salesmanagement;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * 結合テストの時計（テスト戦略 6.5）。日付の境目でテストが壊れないように固定する。
 * 時間の経過で変わる振る舞いは、{@link #進める} で確かめ、終わりに {@link #戻す}。
 */
@Configuration
public class 固定した時計 {

    /** 移行の SQL の CURRENT_DATE より後になるように、十分に先の日にする。 */
    private static final Instant 基準 = OffsetDateTime.parse("2030-04-01T10:00:00+09:00").toInstant();

    private static final AtomicReference<Instant> 今 = new AtomicReference<>(基準);

    public static void 進める(Duration 時間) {
        今.updateAndGet(時刻 -> 時刻.plus(時間));
    }

    public static void 戻す() {
        今.set(基準);
    }

    @Bean
    @Primary
    Clock テストの時計() {
        return new 進められる時計(ZoneId.of("Asia/Tokyo"));
    }

    private static final class 進められる時計 extends Clock {

        private final ZoneId zone;

        private 進められる時計(ZoneId zone) {
            super();
            this.zone = zone;
        }

        @Override
        public ZoneId getZone() {
            return zone;
        }

        @Override
        public Clock withZone(ZoneId 別のゾーン) {
            return new 進められる時計(別のゾーン);
        }

        @Override
        public Instant instant() {
            return 今.get();
        }
    }
}
