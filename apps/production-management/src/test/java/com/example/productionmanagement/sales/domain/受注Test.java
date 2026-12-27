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
import java.util.stream.IntStream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** 受注を登録できる条件（US-06）。 */
class 受注Test {

    private static final LocalDate 今日 = LocalDate.of(2027, 1, 4);
    private static final 納品先 倉庫 = new 納品先(1, new 納品先の内容("倉庫", null));
    private static final 納品先 第二倉庫 = new 納品先(2, new 納品先の内容("第二倉庫", null));
    private static final 受注番号 番号 = new 受注番号("SO-202701-0001");

    @Test
    void 選んだ納品先に届ける_受注済の明細ができる() {
        受注の内容 内容 = new 受注の内容(2, new 明細の内容一覧(List.of(
                明細("PROD-0001", 100, "2027-02-26"), 明細("PROD-0002", 30, "2027-03-05"))));
        受注 登録した受注 = 受注.登録する(番号, 顧客(倉庫, 第二倉庫), 今日, 内容);

        assertThat(登録した受注.番号()).isEqualTo(番号);
        assertThat(登録した受注.顧客コード()).isEqualTo(new 顧客コード("CUS-001"));
        assertThat(登録した受注.受注日()).isEqualTo(今日);
        assertThat(登録した受注.発注方式()).isEqualTo(発注方式.月次依頼);
        assertThat(登録した受注.明細().値()).containsExactly(new 受注明細(new 受注明細番号(番号, 1), new 製品コード("PROD-0001"),
                new 受注数量(100), LocalDate.of(2027, 2, 26), 2, 受注明細状態.受注済, 0),
                new 受注明細(new 受注明細番号(番号, 2), new 製品コード("PROD-0002"),
                        new 受注数量(30), LocalDate.of(2027, 3, 5), 2, 受注明細状態.受注済, 0));
    }

    @Test
    void 納品指定日は今日から受け付ける() {
        assertThat(登録する(顧客(倉庫), "2027-01-04").明細().値()).hasSize(1);
    }

    @Tag("US-06-AC3")
    @Test
    void 過去の納品指定日では登録できない() {
        顧客 顧客 = 顧客(倉庫);

        assertThatThrownBy(() -> 登録する(顧客, "2027-01-03"))
                .isInstanceOf(業務ルール違反.class).hasMessage("1 行目：納品指定日には、今日以降の日付を入力してください");
    }

    @Test
    void 顧客に登録されていない納品先では登録できない() {
        顧客 顧客 = 顧客(第二倉庫);

        assertThatThrownBy(() -> 登録する(顧客, "2027-02-26"))
                .isInstanceOf(業務ルール違反.class).hasMessage("納品先を選んでください");
    }

    @Test
    void 同じ製品と納品指定日の明細は_一つの受注に二行登録できない() {
        List<明細の内容> 二行 = List.of(明細("PROD-0001", 100, "2027-02-26"), 明細("PROD-0001", 30, "2027-02-26"));

        assertThatThrownBy(() -> new 明細の内容一覧(二行)).isInstanceOf(業務ルール違反.class)
                .hasMessage("2 行目：同じ製品と納品指定日の明細があります。1 行にまとめてください");
        assertThat(new 明細の内容一覧(List.of(二行.getFirst(), 明細("PROD-0001", 100, "2027-02-27"))).値()).hasSize(2);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 51})
    void 明細は一行から五十行まで登録できる(int 行数) {
        List<明細の内容> 行 = IntStream.range(0, 行数).mapToObj(番目 -> 明細("PROD-" + 番目, 1, "2027-02-26")).toList();

        assertThatThrownBy(() -> new 明細の内容一覧(行))
                .isInstanceOf(業務ルール違反.class).hasMessage("明細は、1〜50 行で入力してください");
    }

    @Test
    void 確かめていない受注明細が残っていれば_重複を確かめ直す() {
        似た受注明細 似た明細 = new 似た受注明細(登録する(顧客(倉庫), "2027-02-26").明細().値());

        assertThat(似た明細.確かめていないものがある(new 確かめた重複(List.of()))).isTrue();
        assertThat(似た明細.確かめていないものがある(new 確かめた重複(List.of("SO-202701-0001-1")))).isFalse();
        assertThat(似た明細.確かめていないものがある(new 確かめた重複(List.of("SO-202701-0001-2")))).isTrue();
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
    @CsvSource({"0, 0, 受注済, 100", "30, 0, 受注済, 70", "0, 99, 受注済, 1", "0, 100, 計画済, 0", "40, 60, 計画済, 0",
        "99, 1, 計画済, 0", "100, 0, 引当済, 0"})
    void 在庫とロットを割り当てた数で_状態と割り当て待ちの数が決まる(int 引当数, int 計画中の数, 受注明細状態 状態, int 待ちの数) {
        受注明細 反映後 = 登録する(顧客(倉庫), "2027-02-26").明細().値().getFirst().割り当てを反映する(引当数, 計画中の数);

        assertThat(反映後.状態()).isEqualTo(状態);
        assertThat(反映後.割り当て待ちの数(引当数, 計画中の数)).isEqualTo(待ちの数);
        assertThat(反映後.割り当てを反映する(0, 0).状態()).isEqualTo(受注明細状態.受注済);
    }

    @Test
    void 出荷を指示した後は_割り当てで状態を変えない() {
        受注明細 指示済 = 登録する(顧客(倉庫), "2027-02-26").明細().値().getFirst().割り当てを反映する(100, 0).出荷指示済にする();

        assertThat(指示済.割り当てを反映する(0, 0)).isEqualTo(指示済);
        assertThat(指示済.納品済にする().割り当てを反映する(0, 0).状態()).isEqualTo(受注明細状態.納品済);
    }

    @Test
    void 引当済の明細だけが_一度だけ出荷指示済になる() {
        受注明細 計画済 = 登録する(顧客(倉庫), "2027-02-26").明細().値().getFirst().割り当てを反映する(0, 100);
        受注明細 指示済 = 計画済.割り当てを反映する(100, 0).出荷指示済にする();

        assertThat(指示済.状態()).isEqualTo(受注明細状態.出荷指示済);
        assertThatThrownBy(計画済::出荷指示済にする).isInstanceOf(業務ルール違反.class).isNotInstanceOf(登録済み.class)
                .hasMessage("引当済でない受注明細は、出荷を指示できません");
        assertThatThrownBy(指示済::出荷指示済にする).isInstanceOf(登録済み.class)
                .hasMessage("この受注明細は、すでに出荷を指示しています");
    }

    @Test
    void 出荷指示済の明細だけが_一度だけ納品済になり_もう引き当てない() {
        受注明細 引当済 = 登録する(顧客(倉庫), "2027-02-26").明細().値().getFirst().割り当てを反映する(100, 0);
        受注明細 納品済 = 引当済.出荷指示済にする().納品済にする();

        assertThat(納品済.状態()).isEqualTo(受注明細状態.納品済);
        assertThat(納品済.引当の残り(0)).isZero();
        assertThatThrownBy(引当済::納品済にする).isInstanceOf(業務ルール違反.class).isNotInstanceOf(登録済み.class)
                .hasMessage("出荷を指示していない受注明細は、納品を登録できません");
        assertThatThrownBy(納品済::納品済にする).isInstanceOf(登録済み.class)
                .hasMessage("この受注明細は、すでに納品を登録しています");
    }

    private static 明細の内容 明細(String 製品, int 数, String 希望の日) {
        return new 明細の内容(new 製品コード(製品), new 受注数量(数), 納品指定日.読む(希望の日));
    }

    private static 顧客 顧客(納品先... 納品先) {
        return new 顧客(new 顧客コード("CUS-001"), new 顧客の内容("卸売 A 社", 顧客区分.卸売企業,
                発注方式.月次依頼, new 納期条件(納期条件区分.納品指定日, null)), new 納品先一覧(List.of(納品先)), 1, 1);
    }

    private static 受注 登録する(顧客 顧客, String 希望の日) {
        return 受注.登録する(番号, 顧客, 今日,
                new 受注の内容(1, new 明細の内容一覧(List.of(明細("PROD-0001", 100, 希望の日)))));
    }
}
