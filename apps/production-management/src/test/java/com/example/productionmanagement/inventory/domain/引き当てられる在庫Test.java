package com.example.productionmanagement.inventory.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** 引当方針：納期の早い受注明細から、古いロットの順に割り当てる（ドメインモデル 8.4）。 */
class 引き当てられる在庫Test {

    private static final 引当先 急ぎ = new 引当先("SO-1", 1);
    private static final 引当先 後 = new 引当先("SO-2", 1);
    private static final 引き当てられる在庫 在庫 = new 引き当てられる在庫(List.of(
            new 製品在庫(鍵("LT-古い"), 150, 30), new 製品在庫(鍵("LT-新しい"), 50, 0)));

    @Tag("US-12-AC2")
    @Test
    void 古いロットから割り当て_足りない分は次のロットから取る() {
        assertThat(在庫.割り当てる(希望(100, 60)).値()).containsExactly(
                new 引当の割り当て(鍵("LT-古い"), 急ぎ, 100),
                new 引当の割り当て(鍵("LT-古い"), 後, 20),
                new 引当の割り当て(鍵("LT-新しい"), 後, 40));
    }

    @Test
    void 在庫が足りなければ_先の希望から_あるだけを割り当てる() {
        引当の割り当て一覧 結果 = 在庫.割り当てる(希望(160, 100));

        assertThat(結果.先の割り当て(急ぎ).合計()).isEqualTo(160);
        assertThat(結果.先の割り当て(後).合計()).isEqualTo(10);
    }

    @Test
    void 一個も割り当たらない希望があれば断る() {
        引当の希望一覧 多すぎる希望 = 希望(170, 1);

        assertThatThrownBy(() -> 在庫.すべてに割り当てる(多すぎる希望))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("未引当の在庫は 170 個です");
        assertThat(在庫.すべてに割り当てる(希望(169, 5)).先の割り当て(後).合計()).isEqualTo(1);
    }

    private static 引当の希望一覧 希望(int 急ぎの数, int 後の数) {
        return new 引当の希望一覧(List.of(new 引当の希望(急ぎ, 急ぎの数), new 引当の希望(後, 後の数)));
    }

    private static 在庫の鍵 鍵(String ロット) {
        return new 在庫の鍵(new 製品コード("PROD-0001"), new 在庫のロット(ロット));
    }
}
