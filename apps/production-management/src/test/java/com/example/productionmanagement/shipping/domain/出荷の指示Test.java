package com.example.productionmanagement.shipping.domain;

import com.example.productionmanagement.shared.登録済み;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.inventory.domain.在庫のロット;
import com.example.productionmanagement.inventory.domain.在庫の鍵;
import com.example.productionmanagement.inventory.domain.引当の残り;
import com.example.productionmanagement.inventory.domain.引当の残り一覧;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 引当済の受注明細に出荷を指示する条件（US-29、ドメインモデル 8.5）。 */
class 出荷の指示Test {

    private static final 製品コード 製品 = new 製品コード("PROD-0001");
    private static final 受注明細番号 番号 = new 受注明細番号(new 受注番号("SO-202702-0001"), 1);
    private static final 確定要求ID 要求 = new 確定要求ID(UUID.randomUUID());
    private static final LocalDate 今日 = LocalDate.of(2027, 2, 10);
    private static final 引当の残り一覧 二つのロット = new 引当の残り一覧(List.of(引当("LT-1", 60), 引当("LT-2", 40)));

    @ParameterizedTest
    @CsvSource(nullValues = "未定", textBlock = """
            2027-02-26, 1, 2027-02-25
            2027-02-26, 0, 2027-02-26
            2027-02-26, 未定, 2027-02-26
            2027-02-11, 1, 2027-02-10
            2027-02-10, 3, 2027-02-10
            """)
    void 出荷日の既定は_納期に間に合う最後の日で_今日より前にはしない(LocalDate 納期, Integer 日数, LocalDate 既定) {
        assertThat(出荷待ち(納期, 日数).出荷日の既定(今日)).isEqualTo(既定);
    }

    @Test
    void 引当ごとに明細ができ_数量は引当の残りになる() {
        出荷 出荷 = 指示する(LocalDate.of(2027, 2, 25), false);

        assertThat(出荷.状態()).isEqualTo(出荷状態.出荷指示);
        assertThat(出荷.番号()).isEqualTo(new 出荷番号("SH-202702-0001"));
        assertThat(出荷.明細().値()).extracting(出荷明細::行番号).containsExactly(1, 2);
        assertThat(出荷.明細().値()).extracting(出荷明細::引当).containsExactlyElementsOf(二つのロット.値());
        assertThat(出荷.明細().合計()).isEqualTo(100);
    }

    @Test
    void 納期に間に合わない日は_承知したときだけ指示できる() {
        LocalDate 遅い日 = LocalDate.of(2027, 2, 26);

        assertThatThrownBy(() -> 指示する(遅い日, false)).isInstanceOf(納期遅れ.class)
                .hasMessage("出荷日 2027-02-26 に納品リードタイム 1 日を足すと 2027-02-27 になり、納期 2027-02-26 を過ぎます");
        assertThat(指示する(遅い日, true).出荷予定日()).isEqualTo(遅い日);
    }

    @Test
    void 過去の日には指示できない() {
        LocalDate 昨日 = 今日.minusDays(1);

        assertThatThrownBy(() -> 指示する(昨日, true)).isInstanceOf(業務ルール違反.class)
                .hasMessage("出荷日には、今日以降の日付を入力してください");
        assertThat(指示する(今日, false).出荷予定日()).isEqualTo(今日);
    }

    @Test
    void 引当がなければ指示できない() {
        出荷待ち 待ち = 出荷待ち(LocalDate.of(2027, 2, 26), 1);
        指示の内容 内容 = new 指示の内容(今日, false, 要求);
        引当の残り一覧 なし = new 引当の残り一覧(List.of());
        出荷の証 証 = new 出荷の証(new 出荷番号("SH-1"), 今日);

        出荷待ち一覧 一つ = まとめる(待ち);

        assertThatThrownBy(() -> 一つ.指示する(内容, 引当先 -> なし, 証)).isInstanceOf(業務ルール違反.class)
                .hasMessage("出荷できる在庫が、引き当てられていません");
    }

    @Test
    void 受注明細と出荷日が同じ指示だけを_送り直しとみなす() {
        LocalDate 出荷日 = LocalDate.of(2027, 2, 25);
        出荷 出荷 = 指示する(出荷日, false);

        assertThat(出荷.同じ指示である(List.of(番号), new 指示の内容(出荷日, true, 要求))).isTrue();
        assertThat(出荷.同じ指示である(List.of(番号), new 指示の内容(出荷日.minusDays(1), false, 要求))).isFalse();
        assertThat(出荷.同じ指示である(List.of(番号, new 受注明細番号(番号.受注番号(), 2)), new 指示の内容(出荷日, false, 要求))).isFalse();
    }

    @Test
    void 納品先の違う明細は_一つの出荷にまとめられない() {
        出荷待ち 相手 = new 出荷待ち(new 受注明細番号(番号.受注番号(), 2), 製品, 10, LocalDate.of(2027, 2, 26),
                new 届け先("C001", 2, "卸売 A 社", "第二倉庫", 納品リードタイム.読む(1)));
        出荷待ち一覧 二つ = new 出荷待ち一覧(List.of(出荷待ち(LocalDate.of(2027, 2, 26), 1), 相手));
        指示の内容 内容 = new 指示の内容(今日, false, 要求);
        出荷の証 証 = new 出荷の証(new 出荷番号("SH-1"), 今日);

        assertThatThrownBy(() -> 二つ.指示する(内容, 引当先 -> 二つのロット, 証)).isInstanceOf(業務ルール違反.class)
                .hasMessage("一つの出荷にまとめられるのは、同じ納品先の明細だけです");
    }

    @Test
    void 取り消せるのは_納品する前の出荷指示だけ() {
        出荷 出荷 = 指示する(LocalDate.of(2027, 2, 25), false);
        出荷 取消後 = 出荷.取り消す();

        assertThat(取消後.状態()).isEqualTo(出荷状態.取消);
        assertThatThrownBy(取消後::取り消す).isInstanceOf(登録済み.class);
    }

    private static 出荷待ち一覧 まとめる(出荷待ち 待ち) {
        return new 出荷待ち一覧(List.of(待ち));
    }

    private static 出荷 指示する(LocalDate 出荷日, boolean 遅れを承知) {
        return まとめる(出荷待ち(LocalDate.of(2027, 2, 26), 1)).指示する(
                new 指示の内容(出荷日, 遅れを承知, 要求), 引当先 -> 二つのロット, new 出荷の証(new 出荷番号("SH-202702-0001"), 今日));
    }

    private static 出荷待ち 出荷待ち(LocalDate 納期, Integer 日数) {
        return new 出荷待ち(番号, 製品, 100, 納期, new 届け先("C001", 1, "卸売 A 社", "倉庫", 納品リードタイム.読む(日数)));
    }

    private static 引当の残り 引当(String ロット, int 数) {
        return new 引当の残り(UUID.randomUUID(), new 在庫の鍵(製品, new 在庫のロット(ロット)), 数);
    }
}
