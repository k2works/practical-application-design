package com.example.salesmanagement.stock.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class 棚卸の残数Test {

    @Test
    void 棚卸増は足し_棚卸減と廃棄は引く() {
        残数 残数 = 在庫の残数.導く(List.of(
                動き(移動区分.入荷入庫, 10), 動き(移動区分.棚卸減, 3), 動き(移動区分.棚卸増, 1), 動き(移動区分.廃棄, 2)));

        assertThat(残数.値()).isEqualTo(6);
    }

    @Test
    void 移動区分の影響の向きは_棚卸増が正_棚卸減と廃棄が負() {
        assertThat(移動区分.棚卸増.残数への影響(4)).isEqualTo(4);
        assertThat(移動区分.棚卸減.残数への影響(4)).isEqualTo(-4);
        assertThat(移動区分.廃棄.残数への影響(4)).isEqualTo(-4);
    }

    private static 在庫の動き 動き(移動区分 区分, int 数量) {
        return new 在庫の動き(区分, 数量);
    }
}
