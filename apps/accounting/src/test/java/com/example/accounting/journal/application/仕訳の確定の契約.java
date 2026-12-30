package com.example.accounting.journal.application;

import static com.example.accounting.testsupport.仕訳の例.仕訳;
import static com.example.accounting.testsupport.仕訳の例.内訳;
import static com.example.accounting.testsupport.仕訳の例.内訳付き;
import static com.example.accounting.testsupport.仕訳の例.内訳のマスタを用意する;
import static com.example.accounting.testsupport.仕訳の例.税込の売上;
import static com.example.accounting.testsupport.仕訳の例.行;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.仕訳の確定済み;
import com.example.accounting.journal.domain.仕訳明細;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.明細の誤り;
import com.example.accounting.journal.domain.確定できない仕訳;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.journal.domain.確定要求の重複;
import com.example.accounting.journal.domain.起票日の誤り;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.testsupport.監査の読み取り;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.jdbc.core.JdbcTemplate;

/** 仕訳の確定が、H2 と PostgreSQL で同じに動く（US-10）。科目と会計年度は、実装するクラスが用意する。 */
interface 仕訳の確定の契約 {

    操作者 経理 = new 操作者("keiri");
    操作者 責任者 = new 操作者("sekinin");

    下書きの保存 保存();

    仕訳の確定 確定();

    JdbcTemplate jdbcTemplate();

    @Test
    default void 確定すると_仕訳番号が付き_残高に反映される() {
        仕訳ID 番号 = 下書き(税込の売上("2027-04-10", 100_000));

        確定仕訳 結果 = 確定().確定する(番号, 1, 新しい要求(), 責任者);

        assertThat(結果.通し番号().値()).isEqualTo("J-2027-000001");
        assertThat(jdbcTemplate().queryForObject("""
                SELECT CONCAT_WS('/', j."仕訳状態", j."仕訳番号", u."ログインID", i."ログインID", j."更新者", j."バージョン")
                FROM "仕訳" j JOIN "利用者マスタ" u ON u."利用者ID" = j."確定者ID"
                JOIN "利用者マスタ" i ON i."利用者ID" = j."入力者ID"
                WHERE j."確定日時" IS NOT NULL AND j."ID" = ?""", String.class, 番号.値()))
                .isEqualTo("確定/J-2027-000001/sekinin/keiri/sekinin/2");
        assertThat(残高()).containsExactly("2027/1/11410/110000/0", "2027/1/21510/0/10000", "2027/1/41110/0/100000");
    }

    @Test
    default void 確定すると_取引先と製品ごとの残高に分かれる() {
        内訳のマスタを用意する(jdbcTemplate());

        確定().確定する(下書き(仕訳("2027-04-10",
                内訳付き(行(1, 貸借区分.借方, "11410", 300, "99"), 内訳("C-001", "")),
                内訳付き(行(2, 貸借区分.貸方, "41110", 100, "10"), 内訳("", "P-001")),
                内訳付き(行(3, 貸借区分.貸方, "41110", 200, "10"), 内訳("C-002", "P-002")))), 1, 新しい要求(), 経理);

        assertThat(内訳の残高()).containsExactly("2027/1/11410/C-001//300/0",
                "2027/1/41110//P-001/0/100", "2027/1/41110/C-002/P-002/0/200");
        残高が仕訳と一致する();
    }

    /** 恒等式：どの科目・取引先・製品を混ぜても、残高は仕訳と一致し、借方と貸方の合計が等しい。 */
    @ParameterizedTest
    @ValueSource(longs = {1, 2, 3, 4, 5})
    default void 取引先と製品を混ぜて確定しても_残高の恒等式が保たれる(long 種) {
        内訳のマスタを用意する(jdbcTemplate());
        Random 乱数 = new Random(種);

        IntStream.range(0, 4).forEach(件 -> 確定().確定する(下書き(乱数の仕訳(乱数)), 1, 新しい要求(), 経理));

        残高が仕訳と一致する();
        assertThat(jdbcTemplate().queryForObject(
                "SELECT SUM(\"借方金額\") - SUM(\"貸方金額\") FROM \"月次勘定科目残高\"", Long.class)).isZero();
    }

    private static 仕訳の内容 乱数の仕訳(Random 乱数) {
        List<仕訳明細> 明細 = new ArrayList<>();
        IntStream.range(0, 1 + 乱数.nextInt(6)).forEach(組 -> {
            long 円 = 1 + 乱数.nextInt(100_000);
            明細.add(内訳付き(行(明細.size() + 1, 貸借区分.借方, "11410", 円, "99"), 内訳(乱数の取引先(乱数), "")));
            明細.add(内訳付き(行(明細.size() + 1, 貸借区分.貸方, "41110", 円, "10"),
                    内訳(乱数の取引先(乱数), List.of("", "P-001", "P-002").get(乱数.nextInt(3)))));
        });
        return 仕訳("2027-04-10", 明細.toArray(仕訳明細[]::new));
    }

    /** 製品を選べるのは収益と費用だけなので、製品は売上高の行だけに付ける。 */
    private static String 乱数の取引先(Random 乱数) {
        return List.of("", "C-001", "C-002").get(乱数.nextInt(3));
    }

    @Test
    default void 確定した人と仕訳番号が_再送しても1件だけ監査に残る() {
        仕訳ID 番号 = 下書き(税込の売上("2027-04-10", 1_000));
        確定要求ID 要求 = 新しい要求();
        確定().確定する(番号, 1, 要求, 責任者);
        確定().確定する(番号, 1, 要求, 責任者);

        assertThat(監査の読み取り.すべて(jdbcTemplate())).filteredOn(行 -> 行.contains("/確定/"))
                .containsExactly("sekinin/確定/成功/仕訳/J-2027-000001");
    }

    @Test
    default void 番号は年度ごとの連番になり_残高は期間ごとに積み上がる() {
        List<String> 番号 = Stream.of("2027-05-10", "2027-04-10", "2028-04-10", "2028-02-10", "2028-04-20")
                .map(日付 -> 確定().確定する(下書き(税込の売上(日付, 1_000)), 1, 新しい要求(), 経理).通し番号().値()).toList();

        assertThat(番号).containsExactly(
                "J-2027-000001", "J-2027-000002", "J-2028-000001", "J-2027-000003", "J-2028-000002");
        assertThat(残高()).filteredOn(行 -> 行.contains("11410")).containsExactly(
                "2027/1/11410/1100/0", "2027/2/11410/1100/0", "2027/11/11410/1100/0", "2028/1/11410/2200/0");
        残高が仕訳と一致する();
    }

    @Test
    default void 同じ確定の再送は_期間が締まった後でも同じ結果を返す() {
        仕訳ID 番号 = 下書き(税込の売上("2027-04-10", 1_000));
        確定要求ID 要求 = 新しい要求();
        確定仕訳 最初 = 確定().確定する(番号, 1, 要求, 経理);
        期間の状態を変える("締め済");

        assertThat(確定().確定する(番号, 1, 要求, 経理)).isEqualTo(最初);
        残高が仕訳と一致する();
    }

    @Test
    default void 確定済みの仕訳を別の要求で確定すると_付いている番号を示して断る() {
        仕訳ID 番号 = 下書き(税込の売上("2027-04-10", 1_000));
        確定().確定する(番号, 1, 新しい要求(), 経理);

        var 確定器 = 確定();
        var 新規要求 = 新しい要求();
        assertThatThrownBy(() -> 確定器.確定する(番号, 1, 新規要求, 経理))
                .isInstanceOf(仕訳の確定済み.class).hasMessageContaining("J-2027-000001");
        残高が仕訳と一致する();
    }

    @Test
    default void 同じ要求でほかの仕訳は確定できない() {
        確定要求ID 要求 = 新しい要求();
        確定().確定する(下書き(税込の売上("2027-04-10", 1_000)), 1, 要求, 経理);
        仕訳ID ほか = 下書き(税込の売上("2027-04-10", 2_000));

        var 確定器 = 確定();
        assertThatThrownBy(() -> 確定器.確定する(ほか, 1, 要求, 経理)).isInstanceOf(確定要求の重複.class);

        assertThat(確定().確定する(ほか, 1, 新しい要求(), 経理).通し番号().値()).isEqualTo("J-2027-000002");
        残高が仕訳と一致する();
    }

    @Test
    default void 貸借が一致しなければ_番号も残高も変わらない() {
        仕訳ID 番号 = 下書き(仕訳("2027-04-10", 行(1, 貸借区分.借方, "11410", 100, "99")));

        var 確定器 = 確定();
        var 新規要求 = 新しい要求();
        assertThatThrownBy(() -> 確定器.確定する(番号, 1, 新規要求, 経理)).isInstanceOf(確定できない仕訳.class);

        何も確定していない();
    }

    @ParameterizedTest
    @ValueSource(strings = {"締め申請中", "締め済"})
    default void 記帳できない期間の仕訳は確定できない(String 状態) {
        仕訳ID 番号 = 下書き(税込の売上("2027-04-10", 1_000));
        期間の状態を変える(状態);

        var 確定器 = 確定();
        var 新規要求 = 新しい要求();
        assertThatThrownBy(() -> 確定器.確定する(番号, 1, 新規要求, 経理))
                .isInstanceOf(起票日の誤り.class).hasMessageContaining(状態);

        何も確定していない();
    }

    @Test
    default void 保存した後に使えなくなった科目の仕訳は確定できない() {
        仕訳ID 番号 = 下書き(税込の売上("2027-04-10", 1_000));
        jdbcTemplate().update("UPDATE \"勘定科目マスタ\" SET \"集計区分\" = '見出科目' WHERE \"勘定科目コード\" = '41110'");

        var 確定器 = 確定();
        var 新規要求 = 新しい要求();
        assertThatThrownBy(() -> 確定器.確定する(番号, 1, 新規要求, 経理))
                .isInstanceOf(明細の誤り.class).hasMessageContaining("2 行目：科目 41110");

        何も確定していない();
    }

    @Test
    default void 下書きの後に無効にした科目の仕訳は確定できない() {
        仕訳ID 番号 = 下書き(税込の売上("2027-04-10", 1_000));
        科目を無効にする("41110");

        var 確定器 = 確定();
        var 新規要求 = 新しい要求();
        assertThatThrownBy(() -> 確定器.確定する(番号, 1, 新規要求, 経理))
                .isInstanceOf(明細の誤り.class).hasMessageContaining("無効にされている");

        何も確定していない();
    }

    @Test
    default void 科目を無効にしても_確定した仕訳と残高は残る() {
        確定().確定する(下書き(税込の売上("2027-04-10", 1_000)), 1, 新しい要求(), 経理);
        String 残高 = "SELECT SUM(\"貸方金額\") FROM \"月次勘定科目残高\" WHERE \"勘定科目コード\" = '41110'";
        String 明細 = "SELECT COUNT(*) FROM \"仕訳貸借明細\" WHERE \"勘定科目コード\" = '41110'";
        Long 前の残高 = jdbcTemplate().queryForObject(残高, Long.class);
        Integer 前の明細 = jdbcTemplate().queryForObject(明細, Integer.class);

        科目を無効にする("41110");

        assertThat(前の残高).isPositive();
        assertThat(jdbcTemplate().queryForObject(残高, Long.class)).isEqualTo(前の残高);
        assertThat(jdbcTemplate().queryForObject(明細, Integer.class)).isEqualTo(前の明細);
    }

    private void 科目を無効にする(String コード) {
        jdbcTemplate().update("UPDATE \"勘定科目マスタ\" SET \"有効\" = FALSE WHERE \"勘定科目コード\" = ?", コード);
    }

    @Test
    default void 残高の桁を超える仕訳は_理由を示して断る() {
        long 上限額 = 99_999_999_999_999L;
        仕訳ID 番号 = 下書き(仕訳("2027-04-10", IntStream.rangeClosed(1, 11).boxed()
                .flatMap(番 -> Stream.of(行(番, 貸借区分.借方, "11410", 上限額, "99"),
                        行(番 + 11, 貸借区分.貸方, "41110", 上限額, "99"))).toArray(仕訳明細[]::new)));

        var 確定器 = 確定();
        var 新規要求 = 新しい要求();
        assertThatThrownBy(() -> 確定器.確定する(番号, 1, 新規要求, 経理)).isInstanceOf(業務ルール違反.class)
                .hasMessage("残高が、記録できる大きさ（15 桁）を超えます。金額を確かめてください。");

        何も確定していない();
    }

    @Test
    default void ない仕訳は確定できない() {
        var 確定器 = 確定();
        var 新規要求 = 新しい要求();
        var ない仕訳 = new 仕訳ID(-1);
        assertThatThrownBy(() -> 確定器.確定する(ない仕訳, 1, 新規要求, 経理)).isInstanceOf(仕訳の不在.class);
    }

    /** 8 件を 2 つの期間に分け、それぞれを 2 回ずつ同時に送る。最初の番号の取り合いも含む。 */
    @Test
    default void 同時に確定しても_番号に欠番と重複がなく_残高が合う() throws InterruptedException {
        List<Callable<確定仕訳>> 要求 = IntStream.range(0, 8).boxed()
                .flatMap(件 -> 二回送る(下書き(税込の売上(LocalDate.of(2027, 4 + 件 % 2, 10).toString(), 1_000)))).toList();

        try (ExecutorService 実行 = Executors.newFixedThreadPool(8)) {
            List<Future<確定仕訳>> 応答 = 実行.invokeAll(要求);

            assertThat(応答).extracting(Future::resultNow).extracting(仕訳 -> 仕訳.通し番号().値()).hasSize(16)
                    .containsOnly(IntStream.rangeClosed(1, 8)
                            .mapToObj("J-2027-%06d"::formatted).toArray(String[]::new));
        }
        assertThat(件数("仕訳", "\"仕訳状態\" = '確定'")).isEqualTo(8);
        assertThat(残高()).contains("2027/1/11410/4400/0", "2027/2/11410/4400/0");
        残高が仕訳と一致する();
    }

    private Stream<Callable<確定仕訳>> 二回送る(仕訳ID 番号) {
        確定要求ID 要求 = 新しい要求();
        Callable<確定仕訳> 送る = () -> 確定().確定する(番号, 1, 要求, 経理);
        return Stream.of(送る, 送る);
    }

    private 仕訳ID 下書き(仕訳の内容 内容) {
        return 保存().保存する(new 保存要求ID(UUID.randomUUID().toString()), 内容, 経理).下書き().番号();
    }

    private void 期間の状態を変える(String 状態) {
        jdbcTemplate().update("UPDATE \"会計期間マスタ\" SET \"会計期間状態\" = CAST('" + 状態
                + "' AS \"会計期間状態\") WHERE \"月度\" = 1");
    }

    @Test
    default void 決算整理の仕訳は_通常の仕訳と別の残高の行に入る() {
        仕訳ID 通常 = 下書き(税込の売上("2027-04-10", 1_000));
        仕訳ID 整理 = 下書き(税込の売上("2027-04-30", 2_000));
        jdbcTemplate().update("UPDATE \"仕訳\" SET \"仕訳区分\" = CAST('決算整理' AS \"仕訳区分\"), "
                + "\"決算仕訳フラグ\" = 1 WHERE \"ID\" = ?", 整理.値());

        確定().確定する(通常, 1, 新しい要求(), 経理);
        確定().確定する(整理, 1, 新しい要求(), 経理);

        assertThat(jdbcTemplate().queryForList("""
                SELECT CONCAT_WS('/', "決算仕訳フラグ", "借方金額") FROM "月次勘定科目残高"
                WHERE "勘定科目コード" = '11410' ORDER BY "決算仕訳フラグ\"""", String.class))
                .containsExactly("0/1100", "1/2200");
    }

    private void 何も確定していない() {
        assertThat(件数("仕訳", "\"仕訳状態\" = '確定'")).isZero();
        assertThat(件数("採番履歴データ", "1 = 1")).isZero();
        assertThat(残高()).isEmpty();
    }

    private Integer 件数(String 表, String 条件) {
        return jdbcTemplate().queryForObject(
                "SELECT COUNT(*) FROM \"" + 表 + "\" WHERE " + 条件, Integer.class);
    }

    private List<String> 残高() {
        return jdbcTemplate().queryForList("""
                SELECT CONCAT_WS('/', "決算期", "月度", "勘定科目コード", "借方金額", "貸方金額")
                FROM "月次勘定科目残高" ORDER BY "決算期", "月度", "勘定科目コード\"""", String.class);
    }

    /** 確定した仕訳だけから、科目・取引先・製品ごとに計算し直した残高と比べる。 */
    private void 残高が仕訳と一致する() {
        assertThat(内訳の残高()).isNotEmpty().isEqualTo(jdbcTemplate().queryForList("""
                SELECT CONCAT("決算期", '/', "月度", '/', "勘定科目コード", '/', "取引先", '/', "製品", '/',
                       "借", '/', "貸")
                FROM (SELECT j."決算期", j."月度", d."勘定科目コード",
                        COALESCE(d."取引先コード", '') AS "取引先", COALESCE(d."製品コード", '') AS "製品",
                        SUM(CASE WHEN d."仕訳行貸借区分" = '借方' THEN d."仕訳金額" ELSE 0 END) AS "借",
                        SUM(CASE WHEN d."仕訳行貸借区分" = '貸方' THEN d."仕訳金額" ELSE 0 END) AS "貸"
                      FROM "仕訳" j JOIN "仕訳貸借明細" d ON d."仕訳ID" = j."ID"
                      WHERE j."仕訳状態" = '確定'
                      GROUP BY j."決算期", j."月度", d."勘定科目コード",
                        COALESCE(d."取引先コード", ''), COALESCE(d."製品コード", '')) m
                ORDER BY "決算期", "月度", "勘定科目コード", "取引先", "製品\"""", String.class));
    }

    private List<String> 内訳の残高() {
        return jdbcTemplate().queryForList("""
                SELECT CONCAT("決算期", '/', "月度", '/', "勘定科目コード", '/', "取引先コード", '/', "製品コード", '/',
                       "借方金額", '/', "貸方金額")
                FROM "月次勘定科目残高"
                ORDER BY "決算期", "月度", "勘定科目コード", "取引先コード", "製品コード\"""", String.class);
    }

    private static 確定要求ID 新しい要求() {
        return new 確定要求ID(UUID.randomUUID().toString());
    }
}
