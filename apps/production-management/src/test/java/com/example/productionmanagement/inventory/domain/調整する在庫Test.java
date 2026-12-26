package com.example.productionmanagement.inventory.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 棚卸の差異の割り付け（US-28）。 */
class 調整する在庫Test {

    private final 調整する在庫 在庫 = new 調整する在庫(List.of(単位("LT-1", 50, 40), 単位("LT-2", 30, 0)));

    @Test
    void 増える差異は_新しい単位に足す() {
        assertThat(内訳(5)).containsExactly("LT-2 5");
    }

    @Test
    void 減る差異は_古い単位の未引当から引き_足りなければ引当済みからも引く() {
        assertThat(内訳(-8)).containsExactly("LT-1 -8");
        assertThat(内訳(-35)).containsExactly("LT-1 -10", "LT-2 -25");
        assertThat(内訳(-45)).containsExactly("LT-1 -15", "LT-2 -30");
    }

    @Test
    void いまの在庫より多くは引かない() {
        assertThatThrownBy(() -> 在庫.割り付ける(-81)).isInstanceOf(業務ルール違反.class);
    }

    private List<String> 内訳(int 差異) {
        return 在庫.割り付ける(差異).値().stream()
                .map(調整 -> 調整.鍵().ロット().値() + " " + 調整.数())
                .toList();
    }

    private static 製品在庫 単位(String ロット, int 在庫数, int 引当済数) {
        return new 製品在庫(new 在庫の鍵(new 製品コード("P-1"), new 在庫のロット(ロット)), 在庫数, 引当済数);
    }
}
