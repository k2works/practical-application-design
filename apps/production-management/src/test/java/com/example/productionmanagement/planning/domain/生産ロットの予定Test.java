package com.example.productionmanagement.planning.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.master.domain.工程と設備の用意;
import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.工程一覧;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.設備コード;
import com.example.productionmanagement.master.domain.設備一覧;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** ロットの工程に、予定日、設備、段取順を決める条件（US-14〜16）。 */
class 生産ロットの予定Test {

    private static final LocalDate 火曜 = LocalDate.of(2027, 1, 5);
    private static final List<工程コード> 工程の並び =
            List.of(new 工程コード("PRESS"), new 工程コード("ASM"), new 工程コード("FINISH"));
    private static final 工程一覧 工程 = new 工程一覧(List.of(
            工程と設備の用意.工程(工程の並び.get(0), "プレス加工"), 工程と設備の用意.工程(工程の並び.get(1), "組付"),
            工程と設備の用意.工程(工程の並び.get(2), "仕上")));
    private static final 設備一覧 設備 = new 設備一覧(工程の並び.stream()
            .map(コード -> 工程と設備の用意.設備(コード.値() + "-1", コード)).toList());

    @Tag("US-04-AC3")
    @Test
    void 三つの工程に_予定日と設備と段取順を決める() {
        生産ロット ロット = 計画中のロット().予定する(1, 予定("2027-01-05", "2027-01-06", "2027-01-07"), 工程, 設備);

        assertThat(ロット.工程().値()).extracting(一工程 -> 一工程.予定().予定日())
                .containsExactly(火曜, 火曜.plusDays(1), 火曜.plusDays(2));
        assertThat(ロット.工程().値()).extracting(一工程 -> 一工程.予定().設備().値())
                .containsExactly("PRESS-1", "ASM-1", "FINISH-1");
        assertThat(ロット.工程().予定がそろっている()).isTrue();
        assertThat(ロット.状態()).isEqualTo(生産ロット状態.計画);
    }

    @Test
    void 無効な設備は_新しく割り当てられないが_割り当ててある工程では使い続けられる() {
        生産ロット 割り当てたロット =
                計画中のロット().予定する(1, 予定("2027-01-05", "2027-01-06", "2027-01-07"), 工程, 設備);
        設備一覧 無効にした後 = new 設備一覧(Stream.concat(設備.値().stream().skip(1),
                Stream.of(工程と設備の用意.無効な設備("PRESS-1", 工程の並び.getFirst()))).toList());

        生産ロット 日を変えたロット = 割り当てたロット.予定する(割り当てたロット.バージョン(),
                予定("2027-01-04", "2027-01-06", "2027-01-07"), 工程, 無効にした後);

        assertThat(日を変えたロット.工程().値().getFirst().予定().予定日()).isEqualTo(火曜.minusDays(1));
        生産ロット 新しいロット = 計画中のロット();
        ロットの予定 予定 = 予定("2027-01-05", "", "");
        断られる(() -> 新しいロット.予定する(1, 予定, 工程, 無効にした後), "プレス加工の設備を選び直してください");
    }

    @Tag("US-14-AC3")
    @Test
    void 同じ日に続けて行う予定も_途中までの予定も決められる() {
        assertThat(計画中のロット().予定する(1, 予定("2027-01-05", "2027-01-05", "2027-01-05"), 工程, 設備)
                .工程().予定がそろっている()).isTrue();
        assertThat(計画中のロット().予定する(1, 予定("2027-01-05", "", ""), 工程, 設備)
                .工程().予定がそろっている()).isFalse();
    }

    @Tag("US-14-AC1")
    @ParameterizedTest
    @CsvSource(textBlock = """
            2027-01-05, 2027-01-04, 2027-01-06, 組付の予定日は、プレス加工の予定日より前にできません
            2027-01-05, 2027-01-06, 2027-01-05, 仕上の予定日は、組付の予定日より前にできません
            2027-01-05, '', 2027-01-04, 仕上の予定日は、プレス加工の予定日より前にできません
            """)
    void 工程の順番に反する予定日は_理由を出して断る(String プレス, String 組付, String 仕上, String 理由) {
        生産ロット ロット = 計画中のロット();
        ロットの予定 逆の予定 = 予定(プレス, 組付, 仕上);

        断られる(() -> ロット.予定する(1, 逆の予定, 工程, 設備), 理由);
    }

    @Test
    void 別の工程の設備や_ない設備は選べない() {
        for (String コード : List.of("ASM-1", "なし")) {
            ロットの予定 違う設備 = new ロットの予定(List.of(new 工程の予定(火曜, new 設備コード(コード), null)));
            生産ロット ロット = 計画中のロット();

            断られる(() -> ロット.予定する(1, 違う設備, 工程, 設備), "プレス加工の設備を選び直してください");
        }
    }

    @Test
    void 段取順だけは決められず_一以上にする() {
        設備コード 一号機 = new 設備コード("PRESS-1");

        assertThatThrownBy(() -> new 工程の予定(null, 一号機, 1)).isInstanceOf(業務ルール違反.class)
                .hasMessage("段取順は、予定日と設備を決めてから入力してください");
        assertThatThrownBy(() -> new 工程の予定(火曜, null, 1)).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> new 工程の予定(火曜, 一号機, 0)).isInstanceOf(業務ルール違反.class)
                .hasMessage("段取順は 1〜999 の整数で入力してください");
        assertThatThrownBy(() -> new 工程の予定(火曜, 一号機, 1000)).isInstanceOf(業務ルール違反.class);
    }

    @ParameterizedTest
    @CsvSource({"1999-12-31", "2100-01-01"})
    void けた違いの予定日は断る(LocalDate 日) {
        assertThatThrownBy(() -> new 工程の予定(日, null, null)).isInstanceOf(業務ルール違反.class)
                .hasMessage("予定日は、2000 年から 2099 年までの日付にしてください");
    }

    @Test
    void 指示を出したロットの予定は_空けられない() {
        生産ロット 指示済 = 予定したロット("2027-01-05", "2027-01-06", "2027-01-07").指示済にする();

        断られる(() -> 指示済.予定する(1, ロットの予定.未定, 工程, 設備), "指示を出したロットは、すべての工程の予定日と設備が必要です");
        断られる(() -> 指示済.予定する(1, 予定("2027-01-05", "", "2027-01-07"), 工程, 設備),
                "指示を出したロットは、すべての工程の予定日と設備が必要です");
    }

    @Test
    void 作り終えたロットの予定は変えられない() {
        生産ロット 作り終えた = 計画中のロット().指示済にする().工程を終える(3, true);

        断られる(() -> 作り終えた.予定する(1, ロットの予定.未定, 工程, 設備), "作り終えたロットや取り消したロットの予定は、変えられません");
    }

    @Test
    void 仕上の残りを続行すると仕掛に戻り_残りを取り消すと検査を待つ状態に戻る() {
        生産ロット 作り終えた = 計画中のロット().指示済にする().工程を終える(3, true);

        生産ロット 続行中 = 作り終えた.続行する(1, 3);

        assertThat(続行中.状態()).isEqualTo(生産ロット状態.仕掛);
        assertThat(続行中.工程().続行中()).isTrue();
        生産ロット 取り消した = 続行中.残りを取り消す(1, 1);
        assertThat(取り消した.状態()).isEqualTo(生産ロット状態.仕上完了);
        assertThat(取り消した.工程().続行中()).isFalse();
        assertThat(続行中.工程を終える(3, true).工程().続行中()).isFalse();
    }

    @Test
    void 先に更新されていたら断る() {
        生産ロット ロット = 計画中のロット();

        断られる(() -> ロット.予定する(0, ロットの予定.未定, 工程, 設備), "他の人が先に更新しました。画面を開き直して、最新の内容を確かめてください");
    }

    @Test
    void 出荷期限は納期から日数を引き_いくつもの明細に対応するロットは最も早い期限にする() {
        生産ロット ロット = 予定したロット("2027-01-04", "2027-01-05", "2027-01-08");
        受注明細番号 番号 = ロット.対応().値().getFirst().番号();
        LocalDate 納期 = LocalDate.of(2027, 1, 9);

        assertThat(出荷期限.逆算する(番号, 納期, null).日()).isEqualTo(納期);
        出荷期限一覧 間に合う = new 出荷期限一覧(List.of(出荷期限.逆算する(番号, 納期, 1)));
        出荷期限一覧 遅れる = new 出荷期限一覧(List.of(出荷期限.逆算する(番号, 納期, 1), 出荷期限.逆算する(番号, 納期, 2)));
        assertThat(ロット.納期を超える(間に合う)).isFalse();
        assertThat(ロット.納期を超える(遅れる)).isTrue();
        assertThat(ロット.納期を超える(new 出荷期限一覧(List.of()))).isFalse();
    }

    @Test
    void 予定日の上限は_後の工程の予定日_なければ出荷期限() {
        生産ロット ロット = 予定したロット("2027-01-04", "2027-01-05");
        LocalDate 期限 = LocalDate.of(2027, 1, 20);

        assertThat(ロット.工程().予定日の上限(1, 期限)).isEqualTo(LocalDate.of(2027, 1, 5));
        assertThat(ロット.工程().予定日の上限(2, 期限)).isEqualTo(期限);
        assertThat(ロット.工程().予定日の上限(3, 期限)).isEqualTo(期限);
    }

    private static void 断られる(Supplier<生産ロット> 操作, String 理由) {
        assertThatThrownBy(操作::get).isInstanceOf(業務ルール違反.class).hasMessage(理由);
    }

    static ロットの予定 予定(String... 日) {
        return new ロットの予定(IntStream.range(0, 日.length).mapToObj(位置 -> 日[位置].isEmpty()
                ? 工程の予定.未定
                : new 工程の予定(LocalDate.parse(日[位置]), new 設備コード(工程の並び.get(位置).値() + "-1"), 1)).toList());
    }

    static 生産ロット 計画中のロット() {
        return new 生産ロット(new ロット番号("LT-20270104-001"), LocalDate.of(2027, 1, 4), new 製品コード("PROD-0001"), 100,
                生産ロット状態.計画, new 対応受注明細一覧(List.of(
                        new 対応受注明細(new 受注明細番号(new 受注番号("SO-202701-0001"), 1), 100))),
                new ロット工程一覧(IntStream.range(0, 工程の並び.size())
                        .mapToObj(位置 -> new ロット工程(位置 + 1, 工程の並び.get(位置), 工程の予定.未定)).toList()), 1);
    }

    static 生産ロット 予定したロット(String... 日) {
        return 計画中のロット().予定する(1, 予定(日), 工程, 設備);
    }
}
