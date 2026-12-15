package com.example.salesmanagement.security.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;

/** 無操作で切るまでの時間（NFR-S-05、IT2 の決定 Q5）。 */
class セッションの長さTest {

    private final セッションの長さ 長さ = new セッションの長さ(Duration.ofHours(8), Duration.ofMinutes(30));

    @Test
    void 店舗スタッフだけの利用者は店頭の長さ() {
        assertThat(長さ.長さ(役割の集まり.of(役割.店舗スタッフ))).isEqualTo(Duration.ofHours(8));
    }

    @Test
    void ほかの役割を持つ利用者は事務の長さ() {
        assertThat(長さ.長さ(役割の集まり.of(役割.店舗スタッフ, 役割.経営))).isEqualTo(Duration.ofMinutes(30));
        assertThat(長さ.長さ(役割の集まり.of(役割.経理))).isEqualTo(Duration.ofMinutes(30));
    }
}
