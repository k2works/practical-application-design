package com.example.salesmanagement.security.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** 連続した失敗とロック（US-22、NFR-S-04）。 */
class ログインの失敗Test {

    private static final ロックの規則 規則 = new ロックの規則(5, Duration.ofMinutes(15));
    private static final LocalDateTime 朝 = LocalDateTime.of(2030, 4, 1, 10, 0);

    @Test
    void 連続4回の失敗ではロックしない() {
        assertThat(失敗した(4).ロックされている(朝, 規則)).isFalse();
    }

    @Test
    void 連続5回の失敗から15分ロックする() {
        ログインの失敗 失敗 = 失敗した(5);

        assertThat(失敗.ロックされている(朝.plusMinutes(14), 規則)).isTrue();
        assertThat(失敗.ロックされている(朝.plusMinutes(15), 規則)).isFalse();
    }

    @Test
    void ロック中の失敗はロックを延ばさない() {
        ログインの失敗 失敗 = 失敗した(5).失敗する(朝.plusMinutes(10), 規則);

        assertThat(失敗.ロックされている(朝.plusMinutes(15), 規則)).isFalse();
    }

    @Test
    void ロックが解けた後の失敗は数え直す() {
        ログインの失敗 失敗 = 失敗した(5).失敗する(朝.plusMinutes(20), 規則);

        assertThat(失敗.回数()).isEqualTo(1);
        assertThat(失敗.ロックされている(朝.plusMinutes(20), 規則)).isFalse();
    }

    private static ログインの失敗 失敗した(int 回数) {
        return Stream.iterate(ログインの失敗.なし(), 失敗 -> 失敗.失敗する(朝, 規則))
                .skip(回数)
                .findFirst()
                .orElseThrow();
    }
}
