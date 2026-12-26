package com.example.productionmanagement.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** 続けて失敗した回数と、ロックの規則（NFR-S-04）。 */
class ログインの失敗Test {

    private static final LocalDateTime 今 = LocalDateTime.of(2027, 1, 5, 9, 0);
    private static final ロックの決まり 決まり = new ロックの決まり(5, Duration.ofMinutes(15));

    @Test
    void 四回まではロックしない() {
        ログインの失敗 四回 = 続ける(ログインの失敗.なし, 4, 今);

        assertThat(四回.回数()).isEqualTo(4);
        assertThat(四回.ロック中(決まり, 今)).isFalse();
    }

    @Test
    void 五回目から十五分の間はロックする() {
        ログインの失敗 五回 = 続ける(ログインの失敗.なし, 5, 今);

        assertThat(五回.ロック中(決まり, 今)).isTrue();
        assertThat(五回.ロック中(決まり, 今.plusMinutes(15).minusSeconds(1))).isTrue();
        assertThat(五回.ロック中(決まり, 今.plusMinutes(15))).isFalse();
    }

    @Test
    void ロックの間の失敗は数えず_期間も延ばさない() {
        ログインの失敗 五回 = 続ける(ログインの失敗.なし, 5, 今);

        assertThat(五回.続ける(決まり, 今.plusMinutes(14))).isEqualTo(五回);
    }

    @Test
    void ロックが終わった後の失敗は一回目から数え直す() {
        ログインの失敗 五回 = 続ける(ログインの失敗.なし, 5, 今);

        assertThat(五回.続ける(決まり, 今.plusMinutes(15))).isEqualTo(new ログインの失敗(1, null));
    }

    private static ログインの失敗 続ける(ログインの失敗 はじめ, int 回数, LocalDateTime 日時) {
        ログインの失敗 失敗 = はじめ;
        for (int i = 0; i < 回数; i++) {
            失敗 = 失敗.続ける(決まり, 日時);
        }
        return 失敗;
    }
}
