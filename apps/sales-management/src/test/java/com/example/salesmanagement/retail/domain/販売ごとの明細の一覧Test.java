package com.example.salesmanagement.retail.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** 販売ごとの明細の一覧。出せる行数の上限を越えたかを答える。 */
class 販売ごとの明細の一覧Test {

    @Test
    void 上限ちょうどは越えていない() {
        assertThat(一覧(販売ごとの明細の一覧.最大行数).上限を超えた()).isFalse();
    }

    @Test
    void 上限より1行多いと越えている() {
        assertThat(一覧(販売ごとの明細の一覧.最大行数 + 1).上限を超えた()).isTrue();
    }

    @Test
    void 出す行は上限までになる() {
        assertThat(一覧(販売ごとの明細の一覧.最大行数 + 1).出す行().count())
                .isEqualTo(販売ごとの明細の一覧.最大行数);
    }

    private static 販売ごとの明細の一覧 一覧(int 行数) {
        return new 販売ごとの明細の一覧(IntStream.range(0, 行数)
                .mapToObj(番号 -> new 販売ごとの明細の行("S-" + 番号, null, LocalDateTime.of(2030, 4, 1, 10, 0),
                        false, false, 1, "PD1", "ハム", BigDecimal.ONE, "個", 864))
                .toList());
    }
}
