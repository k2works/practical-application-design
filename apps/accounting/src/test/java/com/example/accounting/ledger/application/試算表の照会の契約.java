package com.example.accounting.ledger.application;

import static com.example.accounting.testsupport.仕訳の例.仕訳;
import static com.example.accounting.testsupport.仕訳の例.内訳;
import static com.example.accounting.testsupport.仕訳の例.内訳付き;
import static com.example.accounting.testsupport.仕訳の例.内訳のマスタを用意する;
import static com.example.accounting.testsupport.仕訳の例.税込の売上;
import static com.example.accounting.testsupport.仕訳の例.行;
import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.ledger.domain.照会する期間;
import com.example.accounting.ledger.domain.試算表の行;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.操作者;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** 試算表の照会が、H2 と PostgreSQL で同じに動く（US-15）。科目と会計年度は、実装するクラスが用意する。 */
interface 試算表の照会の契約 {

    操作者 経理 = new 操作者("keiri");

    下書きの保存 保存();

    仕訳の確定 確定();

    試算表の照会 照会();

    JdbcTemplate jdbcTemplate();

    @Test
    default void 開始残高と期間の合計と終了残高が_仕訳から計算し直した金額と一致する() {
        確定(税込の売上("2027-04-10", 100_000));
        確定(税込の売上("2027-05-10", 20_000));
        確定(税込の売上("2027-06-10", 3_000));
        確定(仕訳("2027-06-11", 行(1, 貸借区分.借方, "41110", 500, "10"), 行(2, 貸借区分.貸方, "11410", 500, "99")));
        確定(税込の売上("2027-07-10", 400));

        試算表の照会結果 結果 = 照会する("2027-05-01", "2027-06-30");

        assertThat(残高の並び(結果)).containsExactly(
                "11410/110000/25300/500/134800", "21510/10000/0/2300/12300", "41110/100000/500/23000/122500");
        assertThat(残高の並び(結果)).isEqualTo(仕訳から計算し直した並び("2027-05-01", "2027-06-30"));
        assertThat(結果.試算表().貸借が一致する()).isTrue();
    }

    @Test
    default void 取引先や製品が違う明細は_科目ごとにまとめる() {
        内訳のマスタを用意する(jdbcTemplate());
        確定(仕訳("2027-05-10", 内訳付き(行(1, 貸借区分.借方, "11410", 300, "99"), 内訳("C-001", "")),
                内訳付き(行(2, 貸借区分.貸方, "41110", 100, "10"), 内訳("", "P-001")),
                内訳付き(行(3, 貸借区分.貸方, "41110", 200, "10"), 内訳("", "P-002"))));

        assertThat(残高の並び(照会する("2027-05-01", "2027-05-31")))
                .containsExactly("11410/0/300/0/300", "41110/0/0/300/300");
    }

    @Test
    default void 下書きは金額に入らず_期間に残る件数だけを返す() {
        下書き(税込の売上("2027-04-30", 1_000));
        下書き(税込の売上("2027-05-01", 1_000));
        下書き(税込の売上("2027-05-31", 1_000));
        下書き(税込の売上("2027-06-01", 1_000));
        確定(税込の売上("2027-05-10", 100));

        試算表の照会結果 結果 = 照会する("2027-05-01", "2027-05-31");

        assertThat(結果.下書きの件数()).isEqualTo(2);
        assertThat(残高の並び(結果)).containsExactly("11410/0/110/0/110", "21510/0/0/10/10", "41110/0/0/100/100");
    }

    @Test
    default void ほかの会計年度の同じ月の動きは_入らない() {
        確定(税込の売上("2027-04-10", 100_000));
        確定(税込の売上("2028-04-10", 2_000));

        assertThat(残高の並び(照会する("2028-04-01", "2028-04-30")))
                .containsExactly("11410/0/2200/0/2200", "21510/0/0/200/200", "41110/0/0/2000/2000");
        assertThat(残高の並び(照会する("2027-04-01", "2027-04-30")))
                .containsExactly("11410/0/110000/0/110000", "21510/0/0/10000/10000", "41110/0/0/100000/100000");
    }

    private 試算表の照会結果 照会する(String 開始日, String 終了日) {
        return 照会().照会する(照会する期間.選ぶ(照会().選べる期間(), LocalDate.parse(開始日), LocalDate.parse(終了日)));
    }

    private 仕訳ID 下書き(仕訳の内容 内容) {
        return 保存().保存する(new 保存要求ID(UUID.randomUUID().toString()), 内容, 経理).下書き().番号();
    }

    private void 確定(仕訳の内容 内容) {
        確定().確定する(下書き(内容), 1, new 確定要求ID(UUID.randomUUID().toString()), 経理);
    }

    private static List<String> 残高の並び(試算表の照会結果 結果) {
        return 結果.試算表().行().stream().map(試算表の照会の契約::残高の並び).toList();
    }

    private static String 残高の並び(試算表の行 行) {
        return String.join("/", 行.コード().値(), 行.開始残高().値().toString(),
                行.期間中().借方().値().toString(), 行.期間中().貸方().値().toString(), 行.終了残高().値().toString());
    }

    /** 月次の残高を使わず、確定した仕訳の明細だけから求める。売掛金だけが借方の科目。 */
    private List<String> 仕訳から計算し直した並び(String 開始日, String 終了日) {
        return jdbcTemplate().queryForList("""
                SELECT CONCAT_WS('/', "科目",
                  CAST(SUM("符号" * CASE WHEN "日" < CAST(? AS DATE) THEN "借" - "貸" ELSE 0 END) AS INTEGER),
                  CAST(SUM(CASE WHEN "日" >= CAST(? AS DATE) THEN "借" ELSE 0 END) AS INTEGER),
                  CAST(SUM(CASE WHEN "日" >= CAST(? AS DATE) THEN "貸" ELSE 0 END) AS INTEGER),
                  CAST(SUM("符号" * ("借" - "貸")) AS INTEGER))
                FROM (SELECT d."勘定科目コード" AS "科目", j."起票日" AS "日",
                        CASE WHEN d."勘定科目コード" = '11410' THEN 1 ELSE -1 END AS "符号",
                        CASE WHEN d."仕訳行貸借区分" = '借方' THEN d."仕訳金額" ELSE 0 END AS "借",
                        CASE WHEN d."仕訳行貸借区分" = '貸方' THEN d."仕訳金額" ELSE 0 END AS "貸"
                      FROM "仕訳貸借明細" d JOIN "仕訳" j ON j."ID" = d."仕訳ID"
                      WHERE j."仕訳状態" = '確定' AND j."起票日" <= CAST(? AS DATE)) m
                GROUP BY "科目" ORDER BY 1
                """, String.class, 開始日, 開始日, 開始日, 終了日);
    }
}
