package com.example.productionmanagement.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

/** 現場の共用端末は、終業まで切れない（NFR-S-05）。 */
class 共用端末の決まりTest {

    private static final 共用端末の決まり 決まり = new 共用端末の決まり(LocalTime.of(20, 30), Duration.ofHours(12));

    @Test
    void 終業の時刻まで使える() {
        assertThat(決まり.期限(時刻(8, 30))).contains(時刻(20, 30));
    }

    @Test
    void 早い時刻に始めても_十二時間を超えない() {
        assertThat(決まり.期限(時刻(6, 0))).contains(時刻(18, 0));
    }

    @Test
    void 終業の後のログインは_共用端末の扱いにしない() {
        assertThat(決まり.期限(時刻(20, 29))).contains(時刻(20, 30));
        assertThat(決まり.期限(時刻(20, 30))).isEmpty();
    }

    private static LocalDateTime 時刻(int 時, int 分) {
        return LocalDateTime.of(2027, 1, 5, 時, 分);
    }
}
