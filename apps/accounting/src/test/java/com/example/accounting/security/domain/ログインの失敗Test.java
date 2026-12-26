package com.example.accounting.security.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 続けて失敗したときのロック（US-23、NFR-S-04）。 */
class ログインの失敗Test {

    private static final ロックの規則 規則 = new ロックの規則(5, Duration.ofMinutes(15));
    private static final LocalDateTime 今 = LocalDateTime.of(2027, 4, 1, 9, 0);

    @Test
    void 五回目の失敗でロックする() {
        assertThat(続けて失敗する(4)).isEqualTo(new ログインの失敗(4, Optional.empty()));
        assertThat(続けて失敗する(5)).isEqualTo(new ログインの失敗(5, Optional.of(今)));
    }

    @ParameterizedTest
    @CsvSource({"0, true", "899, true", "900, false"})
    void ロックは十五分が過ぎると解ける(long 秒, boolean ロックされている) {
        assertThat(続けて失敗する(5).ロックされている(今.plusSeconds(秒), 規則)).isEqualTo(ロックされている);
    }

    @Test
    void ロックの間の失敗は_ロックを延ばさない() {
        ログインの失敗 ロック中 = 続けて失敗する(5);

        assertThat(ロック中.もう一度失敗する(今.plusMinutes(14), 規則)).isEqualTo(ロック中);
    }

    @Test
    void ロックが解けた後の失敗は_一回目から数え直す() {
        assertThat(続けて失敗する(5).もう一度失敗する(今.plusMinutes(15), 規則))
                .isEqualTo(new ログインの失敗(1, Optional.empty()));
    }

    @Test
    void 回数と長さは_正の値だけにする() {
        Duration 長さ = Duration.ofMinutes(1);
        assertThatThrownBy(() -> new ロックの規則(0, 長さ)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ロックの規則(1, Duration.ZERO)).isInstanceOf(IllegalArgumentException.class);
    }

    private static ログインの失敗 続けて失敗する(int 回数) {
        return Stream.iterate(ログインの失敗.なし(), 失敗 -> 失敗.もう一度失敗する(今, 規則))
                .skip(回数).findFirst().orElseThrow();
    }
}
