package com.example.productionmanagement.metrics.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.sales.domain.受注明細状態;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 受注一覧の条件と、出荷の見込み（US-10）。 */
class 受注状況Test {

    private static final LocalDate 納期 = LocalDate.of(2027, 2, 26);

    @ParameterizedTest
    @CsvSource({
        "受注済,     ,           未計画",
        "計画済,     ,           日程未定",
        "計画済,     2027-02-10, 生産完了予定 2027-02-10",
        "引当済,     2027-02-10, 出荷指示待ち",
        "出荷指示済, 2027-02-10, 出荷予定 2027-02-24",
        "納品済,     2027-02-10, 納品 2027-02-25"
    })
    void 状態に応じて_顧客に答えられる見込みを示す(受注明細状態 状態, LocalDate 生産完了予定日, String 見込み) {
        assertThat(状況(状態, 生産完了予定日).見込み()).isEqualTo(見込み);
    }

    @Test
    void 状態を選ばなければ_納品していない明細に絞る() {
        状態の絞り込み 受注残 = 状態の絞り込み.選ぶ("");

        assertThat(受注明細状態.values()).filteredOn(受注残::含む).containsExactly(
                受注明細状態.受注済, 受注明細状態.計画済, 受注明細状態.引当済, 受注明細状態.出荷指示済);
        assertThat(受注明細状態.values()).allMatch(状態の絞り込み.すべて::含む);
        assertThatThrownBy(() -> 状態の絞り込み.選ぶ("廃棄"))
                .isInstanceOf(業務ルール違反.class).hasMessage("状態を選んでください");
    }

    @Test
    void 納期の範囲は_片方だけでも_同じ日でもよい() {
        assertThat(納期の範囲.読む("", " ")).isEqualTo(new 納期の範囲(null, null));
        assertThat(納期の範囲.読む("2027-02-26", "")).isEqualTo(new 納期の範囲(納期, null));
        assertThat(納期の範囲.読む("2027-02-26", "2027-02-26")).isEqualTo(new 納期の範囲(納期, 納期));
    }

    @ParameterizedTest
    @CsvSource({
        "2027-02-27, 2027-02-26, '納期の終わりには、始まり以後の日付を入力してください'",
        "2027-02-30, '',         納期の始まりを入力してください",
        "'',         26,         納期の終わりを入力してください"
    })
    void 逆の範囲や_読めない日付は断る(String から, String まで, String 理由) {
        assertThatThrownBy(() -> 納期の範囲.読む(から, まで)).isInstanceOf(業務ルール違反.class).hasMessage(理由);
    }

    @Test
    void 上限を超えた分は_続きがあると示して切る() {
        受注状況 一件 = 状況(受注明細状態.受注済, null);
        受注状況一覧 上限まで = new 受注状況一覧(Collections.nCopies(200, 一件));
        受注状況一覧 超えた = new 受注状況一覧(Collections.nCopies(201, 一件));

        assertThat(上限まで.続きがある()).isFalse();
        assertThat(超えた.続きがある()).isTrue();
        assertThat(超えた.表示する分()).isEqualTo(上限まで);
    }

    private static 受注状況 状況(受注明細状態 状態, LocalDate 生産完了予定日) {
        return new 受注状況("SO-202701-0001", 1, "卸売 A 社", "倉庫", "PROD-0001", "両手鍋", 100, 0, 0, 納期, 状態,
                生産完了予定日, LocalDate.of(2027, 2, 24), LocalDate.of(2027, 2, 25));
    }
}
