package com.example.accounting.journal.application;

import static com.example.accounting.testsupport.仕訳の例.仕訳;
import static com.example.accounting.testsupport.仕訳の例.内訳;
import static com.example.accounting.testsupport.仕訳の例.内訳のマスタを用意する;
import static com.example.accounting.testsupport.仕訳の例.内訳付き;
import static com.example.accounting.testsupport.仕訳の例.税込の売上;
import static com.example.accounting.testsupport.仕訳の例.行;
import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.journal.domain.一覧の条件;
import com.example.accounting.journal.domain.一覧の期間;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.仕訳の条件;
import com.example.accounting.journal.domain.仕訳の状態;
import com.example.accounting.journal.domain.仕訳区分;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.内訳;
import com.example.accounting.journal.domain.明細の条件;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.journal.domain.金額の範囲;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.金額;
import com.example.accounting.testsupport.仕訳の準備;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** 仕訳の検索が、H2 と PostgreSQL で同じに動く（US-12）。科目と会計年度は、実装するクラスが用意する。 */
interface 仕訳一覧の照会の契約 {

    操作者 経理 = new 操作者("keiri");

    下書きの保存 保存();

    仕訳の確定 確定();

    仕訳一覧の照会 照会();

    JdbcTemplate jdbcTemplate();

    仕訳の準備 準備();

    @BeforeEach
    default void 仕訳を用意する() {
        準備().用意する();
        内訳のマスタを用意する(jdbcTemplate());
        確定(税込の売上("2027-04-10", 1_000));
        下書き(仕訳("2027-04-20", 内訳付き(行(1, 貸借区分.借方, "11410", 300, "99"), 内訳("C-001", "")),
                行(2, 貸借区分.貸方, "41110", 300, "10")));
        確定(税込の売上("2027-05-10", 2_000));
    }

    @Test
    default void 期間と状態で絞る() {
        assertThat(起票日(期間("2027-04-01", "2027-04-30", false), 条件なし(), 明細なし(), 金額なし()))
                .containsExactly("2027-04-10", "2027-04-20");
        assertThat(起票日(すべての期間(), new 仕訳の条件(Optional.of(仕訳の状態.確定), Optional.empty(), ""), 明細なし(), 金額なし()))
                .containsExactly("2027-04-10", "2027-05-10");
    }

    @Test
    default void 下書きは期間を問わずに足せる() {
        assertThat(起票日(期間("2027-05-01", "2027-05-31", true), 条件なし(), 明細なし(), 金額なし()))
                .containsExactly("2027-04-20", "2027-05-10");
    }

    @Test
    default void 科目と内訳は_どれかの明細が当てはまる仕訳を返し_合計は全部の明細の分になる() {
        明細の条件 仮受消費税 = new 明細の条件(Optional.of(new 勘定科目コード("21510")), 内訳.なし());

        assertThat(起票日(すべての期間(), 条件なし(), 仮受消費税, 金額なし()))
                .containsExactly("2027-04-10", "2027-05-10");
        assertThat(起票日(すべての期間(), 条件なし(), new 明細の条件(Optional.empty(), 内訳("C-001", "")), 金額なし()))
                .containsExactly("2027-04-20");
        assertThat(照会().一覧を見る(new 一覧の条件(すべての期間(), 条件なし(), 仮受消費税, 金額なし())).値().getFirst()
                .借方合計()).isEqualByComparingTo("1100");
    }

    @Test
    default void 摘要の一部と_区分と_金額の範囲で絞る() {
        assertThat(起票日(すべての期間(), new 仕訳の条件(Optional.empty(), Optional.of(仕訳区分.通常), "売"), 明細なし(),
                new 金額の範囲(Optional.of(金額.円(1_100)), Optional.of(金額.円(1_100)))))
                .containsExactly("2027-04-10");
        assertThat(起票日(すべての期間(), new 仕訳の条件(Optional.empty(), Optional.of(仕訳区分.決算整理), ""), 明細なし(), 金額なし()))
                .isEmpty();
        assertThat(起票日(すべての期間(), new 仕訳の条件(Optional.empty(), Optional.empty(), "%"), 明細なし(), 金額なし()))
                .isEmpty();
    }

    @Test
    default void 指定した件数だけを飛ばして返し_全体の件数も返す() {
        一覧の条件 すべて = new 一覧の条件(すべての期間(), 条件なし(), 明細なし(), 金額なし());

        assertThat(照会().件数を見る(すべて)).isEqualTo(3);
        assertThat(照会().一覧を見る(すべて, 1, 1).値()).extracting(一覧 -> 一覧.起票日().toString())
                .containsExactly("2027-04-20");
    }

    private List<String> 起票日(一覧の期間 期間, 仕訳の条件 仕訳, 明細の条件 明細, 金額の範囲 金額) {
        return 照会().一覧を見る(new 一覧の条件(期間, 仕訳, 明細, 金額)).値().stream()
                .map(一覧 -> 一覧.起票日().toString()).toList();
    }

    private static 一覧の期間 期間(String 開始日, String 終了日, boolean 下書きは期間を問わない) {
        return new 一覧の期間(Optional.of(LocalDate.parse(開始日)), Optional.of(LocalDate.parse(終了日)), 下書きは期間を問わない);
    }

    private static 一覧の期間 すべての期間() {
        return new 一覧の期間(Optional.empty(), Optional.empty(), false);
    }

    private static 仕訳の条件 条件なし() {
        return new 仕訳の条件(Optional.empty(), Optional.empty(), "");
    }

    private static 明細の条件 明細なし() {
        return new 明細の条件(Optional.empty(), 内訳.なし());
    }

    private static 金額の範囲 金額なし() {
        return new 金額の範囲(Optional.empty(), Optional.empty());
    }

    private com.example.accounting.journal.domain.仕訳ID 下書き(仕訳の内容 内容) {
        return 保存().保存する(new 保存要求ID(UUID.randomUUID().toString()), 内容, 経理).下書き().番号();
    }

    private void 確定(仕訳の内容 内容) {
        確定().確定する(下書き(内容), 1, new 確定要求ID(UUID.randomUUID().toString()), 経理);
    }
}
