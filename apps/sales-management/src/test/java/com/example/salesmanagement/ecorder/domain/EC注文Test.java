package com.example.salesmanagement.ecorder.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** EC 注文の取込（取込済・保留）と、状態の遷移。 */
class EC注文Test {

    private static final LocalDateTime 日時 = LocalDateTime.of(2030, 4, 1, 10, 0);
    private static final EC顧客 顧客 = EC顧客.作る("山田 太郎", "taro@example.com", "09012345678", true);

    private static EC商品対応の一覧 対応(String... EC商品コードと商品コード) {
        java.util.HashMap<EC商品コード, 商品コード> 対応 = new java.util.HashMap<>();
        for (int i = 0; i < EC商品コードと商品コード.length; i += 2) {
            対応.put(new EC商品コード(EC商品コードと商品コード[i]), new 商品コード(EC商品コードと商品コード[i + 1]));
        }
        return new EC商品対応の一覧(Map.copyOf(対応));
    }

    private static EC注文 取り込む(EC商品対応の一覧 対応) {
        EC注文の内容 内容 = EC注文の内容.作る(日時, "東京都千代田区1-1", 顧客,
                List.of(EC注文明細.作る("SKU-A", 2, 1000), EC注文明細.作る("SKU-B", 1, 500)));
        return EC注文.取り込む(new EC注文番号("EC-1001"), 内容, 対応);
    }

    @Test
    void 全明細の商品が対応づけば_取込済になる() {
        EC注文 注文 = 取り込む(対応("SKU-A", "P-001", "SKU-B", "P-002"));

        assertThat(注文.状態()).isEqualTo(EC注文の状態.取込済);
    }

    @Test
    void 対応が無い明細が1つでもあれば_保留になる() {
        EC注文 注文 = 取り込む(対応("SKU-A", "P-001"));

        assertThat(注文.状態()).isEqualTo(EC注文の状態.保留);
    }

    @Test
    void 明細が無い注文は_取り込めない() {
        List<EC注文明細> 明細なし = List.of();

        assertThatThrownBy(() -> EC注文の内容.作る(日時, "東京都千代田区1-1", 顧客, 明細なし))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("明細が 1 行も");
    }

    @Test
    void 対応表が揃えば_保留は取込済になり_揃わなければ保留のまま断る() {
        EC注文 保留 = 取り込む(対応("SKU-A", "P-001"));
        EC商品対応の一覧 まだ足りない = 対応("SKU-A", "P-001");

        assertThatThrownBy(() -> {
            var _ = 保留.対応を適用する(まだ足りない);
        })
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("対応表に無い商品");
        assertThat(保留.状態()).isEqualTo(EC注文の状態.保留);
        assertThat(保留.対応を適用する(対応("SKU-A", "P-001", "SKU-B", "P-002")).状態()).isEqualTo(EC注文の状態.取込済);
    }

    @Test
    void 取込済は_顧客確定になり_統合を解除すると取込済に戻る() {
        EC注文 取込済 = 取り込む(対応("SKU-A", "P-001", "SKU-B", "P-002"));

        EC注文 確定 = 取込済.顧客を確定する();

        assertThat(確定.状態()).isEqualTo(EC注文の状態.顧客確定);
        assertThat(確定.統合を解除する().状態()).isEqualTo(EC注文の状態.取込済);
    }

    @Test
    void 保留の注文は_顧客を確定できない() {
        EC注文 保留 = 取り込む(対応("SKU-A", "P-001"));

        assertThatThrownBy(保留::顧客を確定する)
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("顧客を確定できるのは、取込済");
    }

    @Test
    void キャンセルは_保留_取込済_顧客確定のどれからでもでき_終わりの状態になる() {
        EC注文 取込済 = 取り込む(対応("SKU-A", "P-001", "SKU-B", "P-002"));

        assertThat(取り込む(対応("SKU-A", "P-001")).キャンセルする().状態()).isEqualTo(EC注文の状態.キャンセル);
        assertThat(取込済.キャンセルする().状態()).isEqualTo(EC注文の状態.キャンセル);
        assertThat(取込済.顧客を確定する().キャンセルする().状態()).isEqualTo(EC注文の状態.キャンセル);
        EC注文 キャンセル済 = 取込済.キャンセルする();
        assertThatThrownBy(キャンセル済::キャンセルする)
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("キャンセルできるのは");
    }

    @Test
    void 文字列表現に_個人情報を出さない() {
        EC注文 注文 = 取り込む(対応("SKU-A", "P-001", "SKU-B", "P-002"));

        assertThat(注文.toString()).contains("EC-1001").doesNotContain("山田").doesNotContain("千代田")
                .doesNotContain("taro").doesNotContain("0901234");
    }
}
