package com.example.salesmanagement.stock.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class 引当ポリシーTest {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);

    private static 引当候補の一覧 候補(int... 残数) {
        var 一覧 = new java.util.ArrayList<引当候補>();
        for (int i = 0; i < 残数.length; i++) {
            一覧.add(new 引当候補(new ロット番号("L-" + (i + 1)), new 期限(今日.plusDays(i + 1)), new 残数(残数[i])));
        }
        return new 引当候補の一覧(List.copyOf(一覧));
    }

    @Test
    void US32_2a_1つのロットで足りるとき_その数量だけ引き当てる() {
        引当の計画 計画 = 引当ポリシー.引き当てる(候補(10, 10), 4);

        assertThat(計画.確定できる()).isTrue();
        assertThat(計画.明細().明細()).containsExactly(new 引当明細(new ロット番号("L-1"), 4));
    }

    @Test
    void US32_2b_期限の早いロットを使い切り_次のロットへまたがる() {
        引当の計画 計画 = 引当ポリシー.引き当てる(候補(3, 5, 9), 7);

        assertThat(計画.明細().明細()).containsExactly(
                new 引当明細(new ロット番号("L-1"), 3), new 引当明細(new ロット番号("L-2"), 4));
        assertThat(計画.不足数量()).isZero();
        assertThat(計画.明細().合計()).isEqualTo(7);
    }

    @Test
    void US32_4a_足りないとき_不足数量を返し_確定できない() {
        引当の計画 計画 = 引当ポリシー.引き当てる(候補(3, 2), 8);

        assertThat(計画.確定できる()).isFalse();
        assertThat(計画.不足数量()).isEqualTo(3);
    }

    @Test
    void US32_候補が無いとき_数量の全部が不足() {
        引当の計画 計画 = 引当ポリシー.引き当てる(候補(), 5);

        assertThat(計画.不足数量()).isEqualTo(5);
        assertThat(計画.明細().明細()).isEmpty();
    }

    @Test
    void US32_ちょうど使い切ると不足は0() {
        引当の計画 計画 = 引当ポリシー.引き当てる(候補(3, 2), 5);

        assertThat(計画.確定できる()).isTrue();
    }

    @Test
    void US32_数量は1以上_0と負の数は断る() {
        引当候補の一覧 候補5 = 候補(5);
        assertThatThrownBy(() -> 引当ポリシー.引き当てる(候補5, 0))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("1 以上");
        assertThatThrownBy(() -> 引当ポリシー.引き当てる(候補5, -1))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("1 以上");
    }
}
