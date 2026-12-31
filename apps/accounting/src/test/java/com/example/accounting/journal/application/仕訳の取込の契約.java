package com.example.accounting.journal.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.取込の誤り;
import com.example.accounting.journal.domain.取込種別;
import com.example.accounting.journal.domain.取込状態;
import com.example.accounting.journal.domain.取込番号;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.仕訳の例;
import com.example.accounting.testsupport.監査の読み取り;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** 売上・給与の CSV 取込（US-13）。H2 と PostgreSQL で同じことを確かめる。 */
interface 仕訳の取込の契約 {

    String 見出し = "伝票番号,起票日,貸借,勘定科目コード,金額,税区分コード,取引先コード,製品コード,摘要\r\n";

    操作者 経理 = new 操作者("keiri");

    仕訳の取込 取込();

    取込の管理 管理();

    下書きの変更 変更();

    仕訳の確定 確定();

    JdbcTemplate jdbcTemplate();

    String 誤りの多いファイル = 見出し
            + "S-1,2027-04-10,借方,11410,100,99,C-001,,締めた月\r\n"
            + "S-2,2027-05-10,借方,99999,100,99,,,科目がない\r\n"
            + "S-3,2027-05-10,借方,11410,100,99,C-999,,取引先がない\r\n"
            + "S-4,2027-05-10,貸方,41110,100,10,,P-999,製品がない\r\n"
            + "S-5,2027-05-10,借方,11410,200,99,C-001,,貸借が合わない\r\n"
            + "S-5,2027-05-10,貸方,41110,100,10,,,\r\n"
            + "S-6,2027-05-10,借方,11410,abc,99,C-001,,金額\r\n"
            + "S-7,5月,借方,11410,100,99,C-001,,日付\r\n"
            + ",2027-05-10,右,11410,100,99,C-001,,番号がない\r\n"
            + "S-8,2027-05-10,借方,11410,100,99,C-001\r\n"
            + "S-9,2027-05-10,借方,11410,100,99,C-001,,片側だけ\r\n";

    String 二伝票 = 見出し
            + "S-1,2027-04-10,借方,11410,110000,99,C-001,,4 月の売上\r\n"
            + "S-2,2027/5/10,借方,11410,22000,99,C-002,,5 月の売上\r\n"
            + "S-1,2027-04-10,貸方,41110,100000,10,,P-001,\r\n"
            + "S-1,2027-04-10,貸方,21510,10000,99,,,\r\n"
            + "S-2,2027/5/10,貸方,41110,22000,10,,,\r\n";

    @Test
    default void 検証は_件数と合計金額を答えて_何も残さない() {
        内訳のマスタ();

        var 結果 = 取込().確かめる(取込種別.売上, "売上.csv", バイト(二伝票));

        assertThat(結果.誤り().値()).isEmpty();
        assertThat(結果.伝票().件数()).isEqualTo(2);
        assertThat(結果.伝票().合計金額().値()).isEqualByComparingTo("132000");
        assertThat(件数("仕訳")).isZero();
        assertThat(件数("取込データ")).isZero();
    }

    @Test
    default void 取り込むと_取込の区分の下書きと_取り込みの記録と_監査が残る() {
        内訳のマスタ();

        var 結果 = 取込().取り込む(取込種別.売上, "売上.csv", バイト(二伝票), 経理);

        String 番号 = 結果.番号().orElseThrow().値();
        assertThat(番号).matches("IM-\\d{6}-001");
        assertThat(jdbcTemplate().queryForList("""
                SELECT CONCAT_WS('/', CAST(j."仕訳区分" AS VARCHAR), CAST(j."仕訳状態" AS VARCHAR), j."外部伝票番号", j."摘要",
                    i."取込番号", i."ファイル名", i."取込件数", i."合計金額")
                FROM "仕訳" j JOIN "取込データ" i ON i."ID" = j."取込ID" ORDER BY j."外部伝票番号\"""", String.class))
                .containsExactly("取込/下書き/S-1/4 月の売上/" + 番号 + "/売上.csv/2/132000",
                        "取込/下書き/S-2/5 月の売上/" + 番号 + "/売上.csv/2/132000");
        assertThat(件数("仕訳貸借明細")).isEqualTo(5);
        assertThat(監査の読み取り.すべて(jdbcTemplate())).contains("keiri/取込/成功/取込データ/" + 番号);
    }

    @Test
    default void 誤りが1件でもあれば_理由を行ごとに示して_何も取り込まない() {
        内訳のマスタ();
        最初の月を締める();

        var 結果 = 取込().取り込む(取込種別.売上, "誤り.csv", バイト(誤りの多いファイル), 経理);

        assertThat(結果.番号()).isEmpty();
        assertThat(結果.検証().誤り().値()).extracting(取込の誤り::行).containsExactly(2, 3, 4, 5, 6, 8, 9, 10, 11, 12);
        assertThat(結果.検証().誤り().値()).extracting(取込の誤り::理由).satisfies(理由 -> {
            assertThat(理由.get(0)).contains("2027-04-10", "締め済");
            assertThat(理由.get(1)).isEqualTo("科目 99999 は登録されていません。");
            assertThat(理由.get(2)).isEqualTo("取引先 C-999 は登録されていません。");
            assertThat(理由.get(3)).isEqualTo("製品 P-999 は登録されていません。");
            assertThat(理由.get(4)).isEqualTo("伝票 S-5 の借方と貸方の合計が一致しません（借方 200、貸方 100）。");
            assertThat(理由.get(5)).isEqualTo("金額は、1 以上の整数で入力してください。");
            assertThat(理由.get(6)).isEqualTo("起票日は、2027-04-01 の形の日付で入力してください。");
            assertThat(理由.get(7)).isEqualTo("伝票番号を、30 文字までで入力してください。");
            assertThat(理由.get(8)).isEqualTo("列の数が違います（9 列にしてください）。");
            assertThat(理由.get(9)).isEqualTo("伝票 S-9 は、借方と貸方の行が 1 件ずつ以上要ります。");
        });
        assertThat(件数("仕訳")).isZero();
        assertThat(件数("取込データ")).isZero();
    }

    @Test
    default void 同じ伝票の起票日が違えば断る() {
        内訳のマスタ();

        var 結果 = 取込().確かめる(取込種別.給与, "給与.csv", バイト(見出し
                + "K-1,2027-05-10,借方,11410,100,99,C-001,,給与\r\n"
                + "K-1,2027-05-11,貸方,41110,100,10,,,\r\n"));

        assertThat(結果.誤り().値()).containsExactly(new 取込の誤り(3, "伝票 K-1 の起票日がそろっていません。"));
    }

    @Test
    default void 同じ内容のファイルは_二重に取り込めない() {
        内訳のマスタ();
        String 番号 = 取込().取り込む(取込種別.売上, "売上.csv", バイト(二伝票), 経理).番号().orElseThrow().値();

        var 二度目 = 取込().取り込む(取込種別.売上, "名前を変えた.csv", バイト(二伝票), 経理);

        assertThat(二度目.番号()).isEmpty();
        assertThat(二度目.検証().誤り().値())
                .containsExactly(new 取込の誤り(0, "同じ内容のファイルは取り込み済みです（" + 番号 + "）。"));
        assertThat(取込().確かめる(取込種別.売上, "売上.csv", バイト(二伝票)).誤り().値()).hasSize(1);
        assertThat(件数("仕訳")).isEqualTo(2);
    }

    @Test
    default void 取り込んだ下書きは_直しても取込の区分のままで_確定できる() {
        内訳のマスタ();
        取込().取り込む(取込種別.売上, "売上.csv", バイト(二伝票), 経理);
        仕訳ID 番号 = 伝票の仕訳("S-2");
        var 前 = 変更().読む(番号);

        var 後 = 変更().直す(番号, 前.版(), 直した内容(), 経理);
        確定().確定する(番号, 後.版(), new 確定要求ID("import-1"), 経理);

        assertThat(jdbcTemplate().queryForObject(
                "SELECT CAST(\"仕訳区分\" AS VARCHAR) FROM \"仕訳\" WHERE \"ID\" = ?", String.class, 番号.値()))
                .isEqualTo("取込");
    }

    private static com.example.accounting.journal.domain.仕訳の内容 直した内容() {
        return 仕訳の例.仕訳("2027-05-11",
                仕訳の例.内訳付き(仕訳の例.行(1, com.example.accounting.master.domain.貸借区分.借方, "11410", 22_000, "99"),
                        仕訳の例.内訳("C-002", "")),
                仕訳の例.行(2, com.example.accounting.master.domain.貸借区分.貸方, "41110", 22_000, "10"));
    }

    @Test
    default void 取り込みの一覧は_新しい順に件数と状態を示す() {
        内訳のマスタ();
        String 番号 = 取り込む二伝票();

        assertThat(管理().一覧().値()).singleElement().satisfies(記録 -> {
            assertThat(記録.番号().値()).isEqualTo(番号);
            assertThat(記録.ファイル名()).isEqualTo("売上.csv");
            assertThat(記録.件数()).isEqualTo(2);
            assertThat(記録.合計金額().値()).isEqualByComparingTo("132000");
            assertThat(記録.取込者()).isEqualTo("keiri");
            assertThat(記録.取り消せる()).isTrue();
        });
    }

    @Test
    default void 取り消すと_下書きが消え_同じファイルを取り込み直せる() {
        内訳のマスタ();
        String 番号 = 取り込む二伝票();

        管理().取り消す(new 取込番号(番号), 経理);

        assertThat(件数("仕訳")).isZero();
        assertThat(件数("仕訳貸借明細")).isZero();
        assertThat(管理().一覧().値()).singleElement()
                .satisfies(記録 -> assertThat(記録.状態()).isEqualTo(取込状態.取消));
        assertThat(監査の読み取り.すべて(jdbcTemplate())).contains("keiri/取込取消/成功/取込データ/" + 番号);
        取込番号 取り消した番号 = new 取込番号(番号);
        取込の管理 管理の窓口 = 管理();
        assertThatThrownBy(() -> 管理の窓口.取り消す(取り消した番号, 経理))
                .isInstanceOf(業務ルール違反.class).hasMessage("この取り込みは、取り消し済みです。");
        assertThat(取り込む二伝票()).isNotEqualTo(番号);
    }

    @Test
    default void 確定した仕訳があれば_取り消せない() {
        内訳のマスタ();
        String 番号 = 取り込む二伝票();
        仕訳ID 仕訳 = 伝票の仕訳("S-1");
        確定().確定する(仕訳, 変更().読む(仕訳).版(), new 確定要求ID("import-2"), 経理);

        取込番号 確定のある番号 = new 取込番号(番号);
        取込の管理 管理の窓口 = 管理();
        assertThatThrownBy(() -> 管理の窓口.取り消す(確定のある番号, 経理))
                .isInstanceOf(業務ルール違反.class).hasMessage("確定した仕訳があるので、取り消せません。");
        assertThat(件数("仕訳")).isEqualTo(2);
        assertThat(管理().一覧().値()).singleElement()
                .satisfies(記録 -> assertThat(記録.取り消せる()).isFalse());
    }

    private String 取り込む二伝票() {
        return 取込().取り込む(取込種別.売上, "売上.csv", バイト(二伝票), 経理).番号().orElseThrow().値();
    }

    private 仕訳ID 伝票の仕訳(String 伝票番号) {
        return new 仕訳ID(Objects.requireNonNull(jdbcTemplate().queryForObject(
                "SELECT \"ID\" FROM \"仕訳\" WHERE \"外部伝票番号\" = ?", Integer.class, 伝票番号)));
    }

    private void 最初の月を締める() {
        jdbcTemplate().update("UPDATE \"会計期間マスタ\" SET \"会計期間状態\" = CAST('締め済' AS \"会計期間状態\") "
                + "WHERE \"決算期\" = 2027 AND \"月度\" = 1");
    }

    private void 内訳のマスタ() {
        仕訳の例.内訳のマスタを用意する(jdbcTemplate());
    }

    private Integer 件数(String 表) {
        return jdbcTemplate().queryForObject("SELECT COUNT(*) FROM \"" + 表 + "\"", Integer.class);
    }

    private static byte[] バイト(String 本文) {
        return 本文.getBytes(StandardCharsets.UTF_8);
    }
}
