package com.example.productionmanagement.production.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.設備コード;
import com.example.productionmanagement.planning.domain.ロット一覧;
import com.example.productionmanagement.planning.domain.ロット工程;
import com.example.productionmanagement.planning.domain.ロット工程一覧;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.対応受注明細;
import com.example.productionmanagement.planning.domain.対応受注明細一覧;
import com.example.productionmanagement.planning.domain.工程の予定;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロット状態;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** 工程の完了を受け付ける条件と、ロットの状態の進み方（US-20、22、23）。 */
class 工程の完了Test {

    private static final LocalDate 月曜 = LocalDate.of(2027, 1, 4);
    private static final List<String> 工程の並び = List.of("PRESS", "ASM", "FINISH");
    private static final 工程実績一覧 実績なし = new 工程実績一覧(List.of());

    @Test
    void 三つの工程を順に終えると_仕掛を経て仕上完了になる() {
        生産ロット 指示済 = ロット("LT-1", 生産ロット状態.指示済, 1);

        生産ロット 仕掛 = 指示済.工程を終える(1, true);

        assertThat(仕掛.状態()).isEqualTo(生産ロット状態.仕掛);
        assertThat(仕掛.工程を終える(2, true).状態()).isEqualTo(生産ロット状態.仕掛);
        assertThat(仕掛.工程を終える(2, true).工程を終える(3, true).状態()).isEqualTo(生産ロット状態.仕上完了);
    }

    @ParameterizedTest
    @ValueSource(strings = {"計画", "仕上完了"})
    void 確定前と_仕上が済んだロットは_工程を進めない(生産ロット状態 状態) {
        生産ロット ロット = ロット("LT-1", 状態, 1);

        断られる(() -> ロット.工程を終える(1, true), "このロットには、いま実績を登録できません");
    }

    @Test
    void 仕上完了のロットは_検査を終えると検査済になる() {
        assertThat(ロット("LT-1", 生産ロット状態.仕上完了, 1).検査を終える().状態()).isEqualTo(生産ロット状態.検査済);
    }

    @ParameterizedTest
    @ValueSource(strings = {"計画", "指示済", "仕掛"})
    void 仕上完了の前のロットは検査できない(生産ロット状態 状態) {
        断られる(() -> ロット("LT-1", 状態, 1).検査を終える(), "検査待ちのロットではありません");
    }

    @Tag("US-23-AC1")
    @Test
    void 検査済のロットは_もう一度検査できない() {
        断られる(() -> ロット("LT-1", 生産ロット状態.検査済, 1).検査を終える(), "このロットの検査は、すでに登録されています");
    }

    @Test
    void プレス加工は段取時間を_組付は加工数だけを記録する() {
        生産ロット ロット = ロット("LT-1", 生産ロット状態.指示済, 1);
        工程実績 プレス = 実績なし.完了する(ロット, 1, 内容(100, 30), 証("PR-1"));

        assertThat(プレス.番号().値()).isEqualTo("PR-1");
        assertThat(プレス.ロット()).isEqualTo(ロット.番号());
        assertThat(プレス.内容().段取時間().分()).isEqualTo(30);
        assertThat(記録(プレス).完了する(ロット, 2, 内容(100, null), 証("PR-2")).工順()).isEqualTo(2);
    }

    @Test
    void 残りを分けてロット数量が減ると_後の工程の残りはロット数量までで数える() {
        生産ロット ロット = ロット("LT-1", 生産ロット状態.仕掛, 1);
        工程実績 一 = 実績なし.完了する(ロット, 1, 内容(100, 30), 証("PR-1"));
        工程実績 二 = 記録(一).完了する(ロット, 2,
                new 完了の内容(new 加工数(90), null, new 担当者コード("WK-1"), new 確定要求ID(UUID.randomUUID()),
                        不足理由.不良), 証("PR-2"));
        生産ロット 縮めた = new 生産ロット(ロット.番号(), 月曜, ロット.製品コード(), 90, ロット.状態(), ロット.対応(),
                ロット.工程(), 2);

        assertThat(記録(一, 二).残数(ロット, 2)).isEqualTo(10);
        assertThat(記録(一, 二).残数(縮めた, 2)).isZero();
    }

    @Tag("US-23-AC2")
    @Test
    void 当日の訂正かは_経った時間ではなく日付で決める() {
        生産ロット ロット = ロット("LT-1", 生産ロット状態.仕掛, 1);
        工程実績 元 = 実績なし.完了する(ロット, 1, 内容(100, 30),
                new 実績の証(new 実績番号("PR-1"), LocalDateTime.of(2027, 1, 3, 17, 0)));
        // 1/3 に作業した分を、1/4 の終業間際に後から入れた。当日は、入力した日で数える。
        実績の訂正 訂正 = new 実績の訂正(記録(元), new 実績の履歴一覧(List.of(new 実績の履歴(元.番号(), 100,
                new 担当者コード("WK-1"), "", LocalDateTime.of(2027, 1, 4, 23, 59), "admin", "", false,
                LocalDateTime.of(2027, 1, 3, 17, 0)))));
        訂正の依頼 依頼 = new 訂正の依頼(new 訂正の元(new 実績番号("PR-1"), "数え違い"), 1, 内容(100, 40), false, false);

        assertThatCode(() -> 訂正.訂正する(ロット, 依頼, new 実績番号("PR-2"), LocalDateTime.of(2027, 1, 4, 23, 59)))
                .doesNotThrowAnyException();
        断られる(() -> 訂正.訂正する(ロット, 依頼, new 実績番号("PR-2"), LocalDateTime.of(2027, 1, 5, 0, 0)),
                "前の日の実績は、生産管理課だけが訂正できます");
    }

    @Test
    void 前の工程が終わるまで_次の工程は登録できない() {
        生産ロット ロット = ロット("LT-1", 生産ロット状態.指示済, 1);
        工程実績一覧 別のロットの実績 =
                記録(実績なし.完了する(ロット("LT-2", 生産ロット状態.指示済, 1), 1, 内容(100, 0), 証("PR-1")));

        断られる(() -> 別のロットの実績.完了する(ロット, 2, 内容(100, null), 証("PR-2")), "前の工程が完了していないので、登録できません");
    }

    @Test
    void 完了した工程は_もう一度登録できない() {
        生産ロット ロット = ロット("LT-1", 生産ロット状態.指示済, 1);
        工程実績一覧 これまで = 記録(実績なし.完了する(ロット, 1, 内容(100, 0), 証("PR-1")));

        断られる(() -> これまで.完了する(ロット, 1, 内容(100, 0), 証("PR-2")), "この工程の完了は、すでに登録されています");
    }

    @Test
    void 再送は_登録した内容とすべて同じときだけ_同じ登録とみなす() {
        生産ロット ロット = ロット("LT-1", 生産ロット状態.指示済, 1);
        完了の内容 内容 = 内容(100, 30);
        工程実績 実績 = 実績なし.完了する(ロット, 1, 内容, 証("PR-1"));

        assertThat(実績.同じ登録である(ロット.番号(), 1, 内容)).isTrue();
        assertThat(実績.同じ登録である(new ロット番号("LT-2"), 1, 内容)).isFalse();
        assertThat(実績.同じ登録である(ロット.番号(), 2, 内容)).isFalse();
        assertThat(Stream.of(
                new 完了の内容(new 加工数(99), 内容.段取時間(), 内容.担当者(), 内容.要求()),
                new 完了の内容(内容.加工数(), null, 内容.担当者(), 内容.要求()),
                new 完了の内容(内容.加工数(), 内容.段取時間(), new 担当者コード("WK-2"), 内容.要求())))
                .noneMatch(違う内容 -> 実績.同じ登録である(ロット.番号(), 1, 違う内容));
    }

    @Test
    void ロットにない工程は登録できない() {
        生産ロット ロット = ロット("LT-1", 生産ロット状態.指示済, 1);

        断られる(() -> 実績なし.完了する(ロット, 4, 内容(100, null), 証("PR-1")), "工程を選び直してください");
    }

    @Tag("US-22-AC4")
    @Test
    void 予定より少ない加工数は_理由があれば一部完了になり_次の工程はその数を予定にする() {
        生産ロット ロット = ロット("LT-1", 生産ロット状態.指示済, 1);
        完了の内容 少ない = 理由つき(90, 不足理由.材料不足);

        断られる(() -> 実績なし.完了する(ロット, 1, 内容(90, 0), 証("PR-1")),
                "加工数が予定の 100 個より 10 個少なくなっています。不足の理由を選んで登録してください");
        断られる(() -> 実績なし.完了する(ロット, 1, 理由つき(100, 不足理由.不良), 証("PR-1")),
                "不足の理由は、加工数が予定より少ないときだけ選びます");
        assertThat(実績なし.完了する(ロット, 1, 理由つき(0, 不足理由.不良), 証("PR-1")).内容().加工数().値()).isZero();
        工程実績一覧 後 = 記録(実績なし.完了する(ロット, 1, 少ない, 証("PR-1")));
        assertThat(後.進み(ロット, 1)).isEqualTo(工程の進み.一部完了);
        assertThat(後.残数(ロット, 1)).isEqualTo(10);
        assertThat(後.期待数量(ロット, 2)).isEqualTo(90);
    }

    @Test
    void 予定より多い加工数は_確認してから受け付け_次の工程の予定の数になる() {
        生産ロット ロット = ロット("LT-1", 生産ロット状態.指示済, 1);
        完了の内容 多い = 内容(101, 0);
        String 理由 = "加工数が予定の 100 個より 1 個多くなっています。超えた分は見込在庫になります。"
                + "よければ、確認にチェックを付けて登録してください";

        assertThatThrownBy(() -> 実績なし.超過を確かめる(ロット, 1, 多い, false))
                .isInstanceOf(超過の確認待ち.class).hasMessage(理由);
        assertThatCode(() -> 実績なし.超過を確かめる(ロット, 1, 多い, true)).doesNotThrowAnyException();
        assertThat(記録(実績なし.完了する(ロット, 1, 多い, 証("PR-1"))).期待数量(ロット, 2)).isEqualTo(101);
    }

    @Test
    void 段取時間は_段取のある設備では必ず入れ_ほかの設備では入れない() {
        完了の内容 段取を入れた = 内容(100, 10);
        完了の内容 段取を入れない = 内容(100, null);

        assertThatCode(() -> 段取を入れた.段取時間を確かめる(true)).doesNotThrowAnyException();
        assertThatCode(() -> 段取を入れない.段取時間を確かめる(false)).doesNotThrowAnyException();
        assertThatThrownBy(() -> 段取を入れない.段取時間を確かめる(true))
                .isInstanceOf(業務ルール違反.class).hasMessage("段取時間を入力してください");
        assertThatThrownBy(() -> 段取を入れた.段取時間を確かめる(false))
                .isInstanceOf(業務ルール違反.class).hasMessage("段取時間は、段取のある設備だけに入力できます");
    }

    @ParameterizedTest
    @CsvSource({"0, 0", "' 1440 ', 1440"})
    void 段取時間は_一日までの分を入れる(String 入力, int 分) {
        assertThat(段取時間.読む(入力).分()).isEqualTo(分);
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "1441", "1.5", "x", "99999999999"})
    void 範囲の外の段取時間は断る(String 入力) {
        assertThatThrownBy(() -> 段取時間.読む(入力)).isInstanceOf(業務ルール違反.class)
                .hasMessage("段取時間は、0〜1,440 分の整数で入力してください");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "-1", "1000000", "1.5", "x"})
    void 数でない加工数は断る(String 入力) {
        assertThatThrownBy(() -> 加工数.読む(入力)).isInstanceOf(業務ルール違反.class)
                .hasMessage("加工数は、0〜999,999 の整数で入力してください");
    }

    @Test
    void 生産指示は_その日の確定した工程を_設備ごとに段取順で並べる() {
        ロット一覧 ロット = new ロット一覧(List.of(ロット("LT-1", 生産ロット状態.指示済, 2), ロット("LT-2", 生産ロット状態.仕掛, 1),
                ロット("LT-3", 生産ロット状態.計画, 3)));

        assertThat(実績なし.生産指示(ロット, 月曜).値()).extracting(指示 -> 指示.ロット().値())
                .containsExactly("LT-2", "LT-1");
        assertThat(実績なし.生産指示(ロット, 月曜.plusDays(1)).値())
                .allMatch(指示 -> 指示.工順() == 2 && 指示.進み() == 工程の進み.前工程未完了);
        assertThat(実績なし.生産指示(ロット, 月曜.plusDays(3)).値()).isEmpty();
    }

    @Test
    void 工程の進みは_前の工程の完了で変わる() {
        生産ロット ロット = ロット("LT-1", 生産ロット状態.指示済, 1);
        工程実績一覧 プレスの後 = 記録(実績なし.完了する(ロット, 1, 内容(100, 0), 証("PR-1")));

        assertThat(実績なし.進み(ロット, 1)).isEqualTo(工程の進み.着手できる);
        assertThat(プレスの後.進み(ロット, 1)).isEqualTo(工程の進み.完了);
        assertThat(プレスの後.進み(ロット, 2)).isEqualTo(工程の進み.着手できる);
        assertThat(プレスの後.進み(ロット, 3)).isEqualTo(工程の進み.前工程未完了);
    }

    private static void 断られる(Supplier<?> 操作, String 理由) {
        assertThatThrownBy(操作::get).isInstanceOf(業務ルール違反.class).hasMessage(理由);
    }

    private static 完了の内容 理由つき(int 数, 不足理由 理由) {
        完了の内容 元 = 内容(数, 0);
        return new 完了の内容(元.加工数(), 元.段取時間(), 元.担当者(), 元.要求(), 理由);
    }

    private static 工程実績一覧 記録(工程実績... 実績) {
        return new 工程実績一覧(List.of(実績));
    }

    private static 実績の証 証(String 番号) {
        return new 実績の証(new 実績番号(番号), LocalDateTime.of(2027, 1, 4, 9, 0));
    }

    private static 完了の内容 内容(int 数, Integer 分) {
        return new 完了の内容(new 加工数(数), 分 == null ? null : new 段取時間(分), new 担当者コード("WK-1"),
                new 確定要求ID(UUID.randomUUID()));
    }

    /** 月曜から 1 日ずつ、3 つの工程を予定したロット。 */
    private static 生産ロット ロット(String 番号, 生産ロット状態 状態, int 段取順) {
        return new 生産ロット(new ロット番号(番号), 月曜, new 製品コード("PROD-0001"), 100, 状態,
                new 対応受注明細一覧(List.of(
                        new 対応受注明細(new 受注明細番号(new 受注番号("SO-1"), 1), 100))),
                new ロット工程一覧(IntStream.range(0, 工程の並び.size()).mapToObj(位置 -> new ロット工程(位置 + 1,
                        new 工程コード(工程の並び.get(位置)),
                        new 工程の予定(月曜.plusDays(位置), new 設備コード(工程の並び.get(位置) + "-1"), 段取順))).toList()), 1);
    }
}
