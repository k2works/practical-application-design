package com.example.accounting.ledger.application;

import static com.example.accounting.testsupport.仕訳の例.仕訳;
import static com.example.accounting.testsupport.仕訳の例.内訳;
import static com.example.accounting.testsupport.仕訳の例.内訳のマスタを用意する;
import static com.example.accounting.testsupport.仕訳の例.内訳付き;
import static com.example.accounting.testsupport.仕訳の例.税込の売上;
import static com.example.accounting.testsupport.仕訳の例.行;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.内訳;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.ledger.domain.元帳の条件;
import com.example.accounting.ledger.domain.元帳の行;
import com.example.accounting.ledger.domain.照会する期間;
import com.example.accounting.ledger.domain.総勘定元帳;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** 総勘定元帳の照会が、H2 と PostgreSQL で同じに動く（US-14）。科目と会計年度は、実装するクラスが用意する。 */
interface 総勘定元帳の照会の契約 {

    操作者 経理 = new 操作者("keiri");

    下書きの保存 保存();

    仕訳の確定 確定();

    総勘定元帳の照会 照会();

    JdbcTemplate jdbcTemplate();

    @Test
    default void 開始残高と明細と残高の推移を_起票日の順に返し_下書きは含めない() {
        確定(税込の売上("2027-04-10", 100_000));
        確定(税込の売上("2027-05-20", 2_000));
        確定(仕訳("2027-05-10", 行(1, 貸借区分.借方, "41110", 500, "10"), 行(2, 貸借区分.貸方, "11410", 500, "99")));
        下書き(税込の売上("2027-05-15", 9_000));

        総勘定元帳 元帳 = 照会する("11410", 内訳.なし());

        assertThat(元帳.開始残高().値()).isEqualByComparingTo("110000");
        assertThat(並び(元帳)).containsExactly(
                "2027-05-10/41110/0/500/109500", "2027-05-20/諸口/2200/0/111700");
        assertThat(元帳.終了残高().値()).isEqualByComparingTo("111700");
    }

    @Test
    default void 取引先で絞ると_開始残高も明細も絞った分だけになる() {
        内訳のマスタを用意する(jdbcTemplate());
        確定(仕訳("2027-04-10", 内訳付き(行(1, 貸借区分.借方, "11410", 300, "99"), 内訳("C-001", "")),
                行(2, 貸借区分.貸方, "41110", 300, "10")));
        確定(仕訳("2027-05-10", 内訳付き(行(1, 貸借区分.借方, "11410", 200, "99"), 内訳("C-001", "")),
                行(2, 貸借区分.貸方, "41110", 200, "10")));
        確定(税込の売上("2027-05-11", 1_000));

        総勘定元帳 元帳 = 照会する("11410", 内訳("C-001", ""));

        assertThat(元帳.開始残高().値()).isEqualByComparingTo("300");
        assertThat(並び(元帳)).containsExactly("2027-05-10/41110/200/0/500");
    }

    @Test
    default void ない科目は_理由を示して断る() {
        照会する期間 五月 = 五月();
        元帳の条件 ない科目 = new 元帳の条件(new 勘定科目コード("99999"), 内訳.なし());

        総勘定元帳の照会 窓口 = 照会();

        assertThatThrownBy(() -> 窓口.照会する(五月, ない科目))
                .isInstanceOf(業務ルール違反.class).hasMessage("勘定科目を選んでください。");
    }

    private 総勘定元帳 照会する(String 科目, 内訳 内訳) {
        return 照会().照会する(五月(), new 元帳の条件(new 勘定科目コード(科目), 内訳));
    }

    private 照会する期間 五月() {
        return 照会する期間.選ぶ(照会().選べる期間(), LocalDate.parse("2027-05-01"), LocalDate.parse("2027-05-31"));
    }

    private static List<String> 並び(総勘定元帳 元帳) {
        return 元帳.行().値().stream().map(総勘定元帳の照会の契約::並び).toList();
    }

    private static String 並び(元帳の行 行) {
        return String.join("/", 行.動き().起票日().toString(),
                行.動き().相手科目().map(勘定科目コード::値).orElse("諸口"),
                行.動き().借方().値().toBigInteger().toString(), 行.動き().貸方().値().toBigInteger().toString(),
                行.残高().値().toBigInteger().toString());
    }

    private com.example.accounting.journal.domain.仕訳ID 下書き(仕訳の内容 内容) {
        return 保存().保存する(new 保存要求ID(UUID.randomUUID().toString()), 内容, 経理).下書き().番号();
    }

    private void 確定(仕訳の内容 内容) {
        確定().確定する(下書き(内容), 1, new 確定要求ID(UUID.randomUUID().toString()), 経理);
    }
}
