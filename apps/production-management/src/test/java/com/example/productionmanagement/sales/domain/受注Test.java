package com.example.productionmanagement.sales.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.master.domain.発注方式;
import com.example.productionmanagement.master.domain.納品先;
import com.example.productionmanagement.master.domain.納品先の内容;
import com.example.productionmanagement.master.domain.納品先一覧;
import com.example.productionmanagement.master.domain.納期条件;
import com.example.productionmanagement.master.domain.納期条件区分;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.master.domain.顧客の内容;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.master.domain.顧客区分;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** 受注を登録できる条件（US-06）。 */
class 受注Test {

    private static final LocalDate 今日 = LocalDate.of(2027, 1, 4);
    private static final 納品先 倉庫 = new 納品先(1, new 納品先の内容("倉庫", null));
    private static final 受注番号 番号 = new 受注番号("SO-202701-0001");

    @Test
    void 既定の納品先に届ける_受注済の明細が一行できる() {
        受注 受注 = 登録する(顧客(new 納品先(2, new 納品先の内容("倉庫", null))), "2027-02-26");

        assertThat(受注.番号()).isEqualTo(番号);
        assertThat(受注.顧客コード()).isEqualTo(new 顧客コード("CUS-001"));
        assertThat(受注.受注日()).isEqualTo(今日);
        assertThat(受注.発注方式()).isEqualTo(発注方式.月次依頼);
        assertThat(受注.明細().値()).containsExactly(new 受注明細(new 受注明細番号(番号, 1), new 製品コード("PROD-0001"),
                new 受注数量(100), LocalDate.of(2027, 2, 26), 2, 受注明細状態.受注済));
    }

    @Test
    void 納品指定日は今日から受け付ける() {
        assertThat(登録する(顧客(倉庫), "2027-01-04").明細().値()).hasSize(1);
    }

    @Test
    void 過去の納品指定日では登録できない() {
        顧客 顧客 = 顧客(倉庫);

        assertThatThrownBy(() -> 登録する(顧客, "2027-01-03"))
                .isInstanceOf(業務ルール違反.class).hasMessage("納品指定日には、今日以降の日付を入力してください");
    }

    @Test
    void 既定の納品先が決まっていない顧客では登録できない() {
        顧客 顧客 = 顧客(納品先.未定);

        assertThatThrownBy(() -> 登録する(顧客, "2027-02-26"))
                .isInstanceOf(業務ルール違反.class).hasMessage("この顧客には、既定の納品先が登録されていません");
    }

    @ParameterizedTest
    @CsvSource({"1, 1", "999999, 999999", "' 100 ', 100", "１００, 100"})
    void 数量は一から九十九万九千九百九十九までの整数で入力する(String 入力, int 数) {
        assertThat(受注数量.読む(入力)).isEqualTo(new 受注数量(数));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "0", "-1", "1.5", "1000000", "99999999999", "百"})
    void 範囲外や整数でない数量は受け付けない(String 入力) {
        assertThatThrownBy(() -> 受注数量.読む(入力))
                .isInstanceOf(業務ルール違反.class).hasMessage("数量は、1〜999,999 の整数で入力してください");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "2027-02-30", "2027/02/26", "+12027-02-26", "0027-02-26", "2100-01-01"})
    void 日付として読めない納品指定日は受け付けない(String 入力) {
        assertThatThrownBy(() -> 納品指定日.読む(入力))
                .isInstanceOf(業務ルール違反.class).hasMessage("納品指定日を入力してください");
    }

    @ParameterizedTest
    @CsvSource({"0, 100, 計画済", "60, 40, 計画済", "100, 0, 引当済"})
    void 全量に引当がそろうと_引当済になる(int 引当数, int 残り, 受注明細状態 状態) {
        受注明細 明細 = 登録する(顧客(倉庫), "2027-02-26").明細().値().getFirst().計画済にする();

        assertThat(明細.引当の残り(引当数)).isEqualTo(残り);
        assertThat(明細.引当を反映する(引当数).状態()).isEqualTo(状態);
    }

    @Test
    void 引当済の明細だけが_一度だけ出荷指示済になる() {
        受注明細 計画済 = 登録する(顧客(倉庫), "2027-02-26").明細().値().getFirst().計画済にする();
        受注明細 指示済 = 計画済.引当を反映する(100).出荷指示済にする();

        assertThat(指示済.状態()).isEqualTo(受注明細状態.出荷指示済);
        assertThatThrownBy(計画済::出荷指示済にする).isInstanceOf(業務ルール違反.class).isNotInstanceOf(登録済み.class)
                .hasMessage("引当済でない受注明細は、出荷を指示できません");
        assertThatThrownBy(指示済::出荷指示済にする).isInstanceOf(登録済み.class)
                .hasMessage("この受注明細は、すでに出荷を指示しています");
    }

    @Test
    void 出荷指示済の明細だけが_一度だけ納品済になり_もう引き当てない() {
        受注明細 引当済 = 登録する(顧客(倉庫), "2027-02-26").明細().値().getFirst().計画済にする()
                .引当を反映する(100);
        受注明細 納品済 = 引当済.出荷指示済にする().納品済にする();

        assertThat(納品済.状態()).isEqualTo(受注明細状態.納品済);
        assertThat(納品済.引当の残り(0)).isZero();
        assertThatThrownBy(引当済::納品済にする).isInstanceOf(業務ルール違反.class).isNotInstanceOf(登録済み.class)
                .hasMessage("出荷を指示していない受注明細は、納品を登録できません");
        assertThatThrownBy(納品済::納品済にする).isInstanceOf(登録済み.class)
                .hasMessage("この受注明細は、すでに納品を登録しています");
    }

    private static 顧客 顧客(納品先 既定の納品先) {
        return new 顧客(new 顧客コード("CUS-001"), new 顧客の内容("卸売 A 社", 顧客区分.卸売企業,
                発注方式.月次依頼, new 納期条件(納期条件区分.納品指定日, null)), new 納品先一覧(List.of(既定の納品先)), 既定の納品先.番号(), 1);
    }

    private static 受注 登録する(顧客 顧客, String 希望の日) {
        return 受注.登録する(番号, 顧客, 今日,
                new 受注の内容(new 製品コード("PROD-0001"), new 受注数量(100), 納品指定日.読む(希望の日)));
    }
}
