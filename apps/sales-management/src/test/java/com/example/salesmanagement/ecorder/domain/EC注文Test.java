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

    @Test
    void 出荷指示済の注文は_自社の商品に直した売上の行を返し_それ以外は断る() {
        EC商品対応の一覧 対応 = 対応("SKU-A", "P-001", "SKU-B", "P-002");
        EC注文 出荷指示済 = 取り込む(対応).引き当てる().出荷を指示する();

        var 行 = 出荷指示済.売上の行(対応).行().toList();

        assertThat(行).hasSize(2);
        assertThat(行.get(0).商品().値()).isEqualTo("P-001");
        assertThat(行.get(0).金額().円()).isEqualTo(1000);
        assertThat(行.get(1).数量()).isEqualTo(1);
        EC注文 取込済 = 取り込む(対応);
        assertThatThrownBy(() -> 取込済.売上の行(対応)).isInstanceOf(業務ルール違反.class).hasMessageContaining("出荷指示済");
    }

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
    void 顧客を結べないのは_保留とキャンセルだけ_結んでも状態は変わらない() {
        EC注文 取込済 = 取り込む(対応("SKU-A", "P-001", "SKU-B", "P-002"));
        EC注文 保留 = 取り込む(対応("SKU-A", "P-001"));
        EC注文 キャンセル済 = 取込済.キャンセルする();

        取込済.顧客を結べるか確かめる();

        assertThat(取込済.状態()).isEqualTo(EC注文の状態.取込済);
        assertThatThrownBy(保留::顧客を結べるか確かめる)
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("保留とキャンセルを除く");
        assertThatThrownBy(キャンセル済::顧客を結べるか確かめる)
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("保留とキャンセルを除く");
    }

    @Test
    void キャンセルは_保留_取込済のどちらからでもでき_終わりの状態になる() {
        EC注文 取込済 = 取り込む(対応("SKU-A", "P-001", "SKU-B", "P-002"));

        assertThat(取り込む(対応("SKU-A", "P-001")).キャンセルする().状態()).isEqualTo(EC注文の状態.キャンセル);
        assertThat(取込済.キャンセルする().状態()).isEqualTo(EC注文の状態.キャンセル);
        EC注文 キャンセル済 = 取込済.キャンセルする();
        assertThatThrownBy(キャンセル済::キャンセルする)
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("キャンセルできるのは");
    }

    private static EC注文 取込済() {
        return 取り込む(対応("SKU-A", "P-001", "SKU-B", "P-002"));
    }

    @Test
    void 引当の行は_明細を自社の商品に直し_同じ商品は数量を足す() {
        EC注文の内容 内容 = EC注文の内容.作る(日時, "東京都千代田区1-1", 顧客,
                List.of(EC注文明細.作る("SKU-A", 2, 1000), EC注文明細.作る("SKU-B", 1, 500),
                        EC注文明細.作る("SKU-C", 3, 300)));
        EC商品対応の一覧 対応 = 対応("SKU-A", "P-001", "SKU-B", "P-002", "SKU-C", "P-001");
        EC注文 注文 = EC注文.取り込む(new EC注文番号("EC-2001"), 内容, 対応);

        assertThat(注文.引当の行(対応, true).行()).containsExactly(
                new EC引当の行(new 商品コード("P-001"), 5), new EC引当の行(new 商品コード("P-002"), 1));
    }

    @Test
    void 顧客を結んでいない注文は_引当に進めない() {
        EC注文 注文 = 取込済();

        EC商品対応の一覧 対応 = 対応("SKU-A", "P-001", "SKU-B", "P-002");

        assertThatThrownBy(() -> 注文.引当の行(対応, false))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("顧客を結んでから");
    }

    @Test
    void 引当に進めるのは_取込済と引当待ちだけ() {
        EC商品対応の一覧 対応 = 対応("SKU-A", "P-001", "SKU-B", "P-002");
        EC注文 保留 = 取り込む(対応("SKU-A", "P-001"));
        EC注文 引当済 = 取込済().引き当てる();

        assertThatThrownBy(() -> 保留.引当の行(対応, true)).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> 引当済.引当の行(対応, true)).isInstanceOf(業務ルール違反.class);
        assertThat(取込済().引当待ちにする().引当の行(対応, true).件数()).isEqualTo(2);
    }

    @Test
    void 引当の状態は_引当待ちから引当済へ進み_出荷指示済までキャンセルできる() {
        EC注文 待ち = 取込済().引当待ちにする();

        assertThat(待ち.状態()).isEqualTo(EC注文の状態.引当待ち);
        assertThat(待ち.引き当てる().状態()).isEqualTo(EC注文の状態.引当済);
        assertThat(待ち.引き当てる().出荷を指示する().状態()).isEqualTo(EC注文の状態.出荷指示済);
        assertThat(待ち.引き当てる().出荷を指示する().キャンセルする().状態()).isEqualTo(EC注文の状態.キャンセル);
        EC注文 まだ引き当てていない = 取込済();
        assertThatThrownBy(まだ引き当てていない::出荷を指示する).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(待ち::出荷を指示する).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 引当を戻すのは_引当済と出荷指示済をキャンセルするときだけ() {
        EC注文 引当済 = 取込済().引き当てる();

        assertThat(取込済().引当を戻す必要がある()).isFalse();
        assertThat(取込済().引当待ちにする().引当を戻す必要がある()).isFalse();
        assertThat(引当済.引当を戻す必要がある()).isTrue();
        assertThat(引当済.出荷を指示する().引当を戻す必要がある()).isTrue();
    }
    @Test
    void 出荷は_出荷指示済からだけ記録でき_出荷済は自動ではキャンセルしない() {
        EC注文 出荷指示済 = 取込済().引き当てる().出荷を指示する();

        EC注文 出荷済 = 出荷指示済.出荷を記録する();

        assertThat(出荷済.状態()).isEqualTo(EC注文の状態.出荷済);
        assertThat(出荷済.引当を戻す必要がある()).isFalse();
        出荷済.顧客を結べるか確かめる();
        assertThatThrownBy(出荷済::キャンセルする).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(取込済().引き当てる()::出荷を記録する).isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("出荷指示済");
    }

    @Test
    void 文字列表現に_個人情報を出さない() {
        EC注文 注文 = 取り込む(対応("SKU-A", "P-001", "SKU-B", "P-002"));

        assertThat(注文.toString()).contains("EC-1001").doesNotContain("山田").doesNotContain("千代田")
                .doesNotContain("taro").doesNotContain("0901234");
    }
}
