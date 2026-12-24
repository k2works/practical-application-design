package com.example.salesmanagement.stock.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.List;
import org.junit.jupiter.api.Test;

class 在庫の残数Test {

    @Test
    void US32_残数は_入庫から引当を引き_引当取消を戻す() {
        List<在庫の動き> 履歴 = List.of(
                new 在庫の動き(移動区分.入荷入庫, 10),
                new 在庫の動き(移動区分.引当, 4),
                new 在庫の動き(移動区分.引当取消, 1));

        assertThat(在庫の残数.導く(履歴)).isEqualTo(new 残数(7));
    }

    @Test
    void US32_3a_出庫は残数を変えない_引当で減っているから() {
        List<在庫の動き> 履歴 = List.of(
                new 在庫の動き(移動区分.入荷入庫, 10),
                new 在庫の動き(移動区分.引当, 4),
                new 在庫の動き(移動区分.出庫, 4));

        assertThat(在庫の残数.導く(履歴)).isEqualTo(new 残数(6));
    }

    @Test
    void US31_製造入庫は増やし_製造使用は減らす() {
        List<在庫の動き> 履歴 = List.of(
                new 在庫の動き(移動区分.製造入庫, 8), new 在庫の動き(移動区分.製造使用, 3));

        assertThat(在庫の残数.導く(履歴)).isEqualTo(new 残数(5));
    }

    @Test
    void US32_2a_残数が0になると_引当済みとして候補に出ない() {
        assertThat(new 残数(0).使い切った()).isTrue();
        assertThat(new 残数(1).使い切った()).isFalse();
    }

    @Test
    void US32_残数が負になる履歴は_業務ルール違反() {
        List<在庫の動き> 過剰 = List.of(new 在庫の動き(移動区分.入荷入庫, 2), new 在庫の動き(移動区分.引当, 3));

        assertThatThrownBy(() -> 在庫の残数.導く(過剰)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void US32_動きの数量は1以上() {
        assertThatThrownBy(() -> new 在庫の動き(移動区分.引当, 0)).isInstanceOf(業務ルール違反.class);
    }
}
