package com.example.accounting.journal.application;

import static com.example.accounting.testsupport.仕訳の例.税込の売上;
import static com.example.accounting.testsupport.仕訳の例.内訳;
import static com.example.accounting.testsupport.仕訳の例.内訳付き;
import static com.example.accounting.testsupport.仕訳の例.内訳のマスタを用意する;
import static com.example.accounting.testsupport.仕訳の例.仕訳;
import static com.example.accounting.testsupport.仕訳の例.行;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.保存要求の内容違い;
import com.example.accounting.journal.domain.明細の誤り;
import com.example.accounting.journal.domain.起票日の誤り;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.締めの割り込み;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.jdbc.core.JdbcTemplate;

/** 下書きの保存が、H2 と PostgreSQL で同じに動く（US-08）。科目と会計年度は、実装するクラスが用意する。 */
interface 下書きの保存の契約 {

    操作者 経理 = new 操作者("keiri");

    下書きの保存 保存();

    JdbcTemplate jdbcTemplate();

    Clock 時計();

    @Test
    default void 貸借が一致しなくても保存でき_残高は変わらない() {
        保存の結果 結果 = 保存().保存する(新しい要求(), 不一致の仕訳(), 経理);

        assertThat(結果.新しく保存した()).isTrue();
        assertThat(結果.下書き().内容()).isEqualTo(不一致の仕訳());
        assertThat(jdbcTemplate().queryForObject("""
                SELECT CONCAT_WS('/', j."起票日", j."決算期", j."月度", j."仕訳区分", j."仕訳状態", j."摘要",
                       j."決算仕訳フラグ", u."ログインID", j."作成者", j."更新者")
                FROM "仕訳" j JOIN "利用者マスタ" u ON u."利用者ID" = j."入力者ID"
                WHERE j."仕訳番号" IS NULL AND j."ID" = ?""", String.class, 結果.下書き().番号().値()))
                .isEqualTo("2027-04-10/2027/1/通常/下書き/見本の売上/0/keiri/keiri/keiri");
        assertThat(件数("月次勘定科目残高")).isZero();
    }

    @Test
    default void 明細に_税率と控除割合を保存した時点の値で残す() {
        保存().保存する(新しい要求(), 仕訳("2027-04-10",
                行(1, 貸借区分.借方, "11410", 110_000, "99"), 行(2, 貸借区分.貸方, "41110", 100_000, "13")), 経理);

        assertThat(jdbcTemplate().queryForList("""
                SELECT CONCAT_WS('/', "仕訳行番号", "仕訳行貸借区分", "勘定科目コード", "仕訳金額", "課税取引コード",
                       "消費税率", COALESCE(CAST("控除割合" AS VARCHAR), 'なし'), "作成者")
                FROM "仕訳貸借明細" ORDER BY "仕訳行番号\"""", String.class))
                .containsExactly("1/借方/11410/110000/99/0/なし/keiri", "2/貸方/41110/100000/13/10/50/keiri");
    }

    @Test
    default void 明細の取引先と製品を残し_読み直しても同じになる() {
        内訳のマスタを用意する(jdbcTemplate());
        保存要求ID 要求 = 新しい要求();
        仕訳の内容 内容 = 仕訳("2027-04-10", 内訳付き(行(1, 貸借区分.借方, "11410", 100, "99"), 内訳("C-001", "")),
                内訳付き(行(2, 貸借区分.貸方, "41110", 100, "10"), 内訳("", "P-001")));
        保存().保存する(要求, 内容, 経理);

        assertThat(保存().保存する(要求, 内容, 経理).下書き().内容()).isEqualTo(内容);
    }

    @Test
    default void 同じ保存要求で取引先が違えば_内容違いとして断る() {
        内訳のマスタを用意する(jdbcTemplate());
        保存要求ID 要求 = 新しい要求();
        保存().保存する(要求, 仕訳("2027-04-10", 内訳付き(行(1, 貸借区分.借方, "11410", 100, "99"), 内訳("C-001", ""))), 経理);
        var 保存器 = 保存();
        var 違う内容 = 仕訳("2027-04-10", 内訳付き(行(1, 貸借区分.借方, "11410", 100, "99"), 内訳("C-002", "")));

        assertThatThrownBy(() -> 保存器.保存する(要求, 違う内容, 経理)).isInstanceOf(保存要求の内容違い.class);
    }

    @Test
    default void 入力日は日本の今日になる() {
        保存().保存する(新しい要求(), 不一致の仕訳(), 経理);

        assertThat(jdbcTemplate().queryForObject("SELECT \"入力日\" FROM \"仕訳\"", LocalDate.class))
                .isEqualTo(LocalDate.now(時計()));
        assertThat(時計().getZone().getId()).isEqualTo("Asia/Tokyo");
    }

    @ParameterizedTest
    @CsvSource({"2027-04-01,1", "2027-04-30,1", "2027-05-01,2", "2028-02-29,11", "2028-03-31,12"})
    default void 起票日を含む会計期間に入る(String 日付, int 月度) {
        保存の結果 結果 = 保存().保存する(新しい要求(), 仕訳(日付, 行(1, 貸借区分.借方, "11410", 1, "99")), 経理);

        assertThat(結果.下書き().期間().月度().値()).isEqualTo(月度);
    }

    @ParameterizedTest
    @CsvSource({"2027-03-31", "2029-04-01"})
    default void 会計期間のない日付は保存しない(String 日付) {
        var 保存器 = 保存();
        var 新規要求 = 新しい要求();
        var 期間のない仕訳 = 仕訳(日付, 行(1, 貸借区分.借方, "11410", 1, "99"));
        assertThatThrownBy(() -> 保存器.保存する(新規要求, 期間のない仕訳, 経理))
                .isInstanceOf(起票日の誤り.class).hasMessageContaining(日付 + " の会計期間がありません。");
        assertThat(件数("仕訳")).isZero();
    }

    @ParameterizedTest
    @CsvSource({
            "11420,99,2 行目：科目 11420 は登録されていません。",
            "10000,99,2 行目：科目 10000（資産）は見出しなので、仕訳に使えません。",
            "41110,77,2 行目：税区分 77 は登録されていません。"})
    default void 使えない科目と税区分は行を示して断る(String 科目, String 税区分, String 理由) {
        var 保存器 = 保存();
        var 新規要求 = 新しい要求();
        var 使えない行を含む仕訳 = 仕訳("2027-04-10",
                行(1, 貸借区分.借方, "11410", 1, "99"), 行(2, 貸借区分.貸方, 科目, 1, 税区分));
        assertThatThrownBy(() -> 保存器.保存する(新規要求, 使えない行を含む仕訳, 経理))
                .isInstanceOf(明細の誤り.class).hasMessage(理由);
        assertThat(件数("仕訳")).isZero();
    }

    @Test
    default void 同じ要求の再送は_期間が締まった後でも保存済みの下書きを返す() {
        保存要求ID 要求 = 新しい要求();
        保存の結果 最初 = 保存().保存する(要求, 不一致の仕訳(), 経理);
        jdbcTemplate().update("UPDATE \"会計期間マスタ\" SET \"会計期間状態\" = '締め済' WHERE \"月度\" = 1");

        保存の結果 再送 = 保存().保存する(要求, 不一致の仕訳(), 経理);

        assertThat(再送.新しく保存した()).isFalse();
        assertThat(再送.下書き()).isEqualTo(最初.下書き());
        assertThat(件数("仕訳")).isEqualTo(1);
    }

    @Test
    default void 同じ要求で内容か利用者が違えば断り_元の下書きは変わらない() {
        保存要求ID 要求 = 新しい要求();
        保存().保存する(要求, 不一致の仕訳(), 経理);

        var 保存器 = 保存();
        var 内容が違う仕訳 = 仕訳("2027-04-11", 行(1, 貸借区分.借方, "11410", 1, "99"));
        var 元の仕訳 = 不一致の仕訳();
        var 別の利用者 = new 操作者("sekinin");
        assertThatThrownBy(() -> 保存器.保存する(要求, 内容が違う仕訳, 経理)).isInstanceOf(保存要求の内容違い.class);
        assertThatThrownBy(() -> 保存器.保存する(要求, 元の仕訳, 別の利用者))
                .isInstanceOf(保存要求の内容違い.class);
        assertThat(件数("仕訳")).isEqualTo(1);
        assertThat(件数("仕訳貸借明細")).isEqualTo(2);
    }

    @Test
    default void 同じ要求が同時に届いても_下書きは1件だけ残る() throws InterruptedException {
        保存要求ID 要求 = 新しい要求();
        List<Callable<保存の結果>> 同時の要求 = Stream.generate(
                () -> (Callable<保存の結果>) () -> 保存().保存する(要求, 不一致の仕訳(), 経理)).limit(4).toList();

        try (ExecutorService 実行 = Executors.newFixedThreadPool(同時の要求.size())) {
            List<Future<保存の結果>> 応答 = 実行.invokeAll(同時の要求);

            assertThat(応答).extracting(Future::resultNow).extracting(保存の結果::下書き).hasSize(4)
                    .containsOnly(応答.getFirst().resultNow().下書き());
            assertThat(応答).extracting(Future::resultNow).filteredOn(保存の結果::新しく保存した).hasSize(1);
        }
        assertThat(件数("仕訳")).isEqualTo(1);
        assertThat(件数("仕訳貸借明細")).isEqualTo(2);
    }

    @Test
    default void 締めの申請中に届いた保存は_申請の後に回して断る() {
        var 保存器 = 保存();
        var 要求 = 新しい要求();
        var 内容 = 不一致の仕訳();

        締めの割り込み.申請の後に回って断られる(jdbcTemplate(), 1,
                () -> 保存器.保存する(要求, 内容, 経理), 起票日の誤り.class);

        assertThat(件数("仕訳")).isZero();
    }

    private Integer 件数(String 表) {
        return jdbcTemplate().queryForObject("SELECT COUNT(*) FROM \"" + 表 + "\"", Integer.class);
    }

    private static 保存要求ID 新しい要求() {
        return new 保存要求ID(UUID.randomUUID().toString());
    }

    private static 仕訳の内容 不一致の仕訳() {
        return 仕訳("2027-04-10",
                行(1, 貸借区分.借方, "11410", 110_000, "99"), 行(2, 貸借区分.貸方, "41110", 100_000, "10"));
    }

    @Test
    default void 決算整理の下書きは_区分と決算仕訳の印を残し_区分が違う再送は断る() {
        保存要求ID 要求 = 新しい要求();
        仕訳の内容 内容 = 税込の売上("2027-04-30", 1_000).決算整理にする();

        assertThat(保存().保存する(要求, 内容, 経理).下書き().内容()).isEqualTo(内容);

        assertThat(jdbcTemplate().queryForObject("""
                SELECT CONCAT_WS('/', "仕訳区分", "決算仕訳フラグ") FROM "仕訳\"""", String.class))
                .isEqualTo("決算整理/1");
        assertThat(保存().保存する(要求, 内容, 経理).新しく保存した()).isFalse();
        var 保存器 = 保存();
        var 通常の内容 = 税込の売上("2027-04-30", 1_000);
        assertThatThrownBy(() -> 保存器.保存する(要求, 通常の内容, 経理)).isInstanceOf(保存要求の内容違い.class);
    }

}
