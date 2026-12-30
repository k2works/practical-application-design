package com.example.accounting.journal.application;

import static com.example.accounting.testsupport.仕訳の例.内訳;
import static com.example.accounting.testsupport.仕訳の例.内訳付き;
import static com.example.accounting.testsupport.仕訳の例.内訳のマスタを用意する;
import static com.example.accounting.testsupport.仕訳の例.税込の売上;
import static com.example.accounting.testsupport.仕訳の例.仕訳;
import static com.example.accounting.testsupport.仕訳の例.行;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.testsupport.締めの割り込み;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.仕訳訂正;
import com.example.accounting.journal.domain.保存要求の内容違い;
import com.example.accounting.ledger.application.総勘定元帳の照会;
import com.example.accounting.ledger.application.試算表の照会;
import com.example.accounting.ledger.domain.元帳の条件;
import com.example.accounting.ledger.domain.照会する期間;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.journal.domain.訂正の日付;
import com.example.accounting.journal.domain.訂正理由;
import com.example.accounting.journal.domain.訂正要求ID;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.testsupport.監査の読み取り;
import com.example.accounting.journal.domain.内訳;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.stream.IntStream;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** 確定した仕訳の打ち消しが、H2 と PostgreSQL で同じに動く（US-11）。 */
interface 仕訳の訂正の契約 {

    操作者 経理 = new 操作者("keiri");

    int 確定する = 0;

    int 打ち消すだけ = 1;

    int 操作の種類 = 3;

    下書きの保存 保存();

    仕訳の確定 確定();

    仕訳の訂正 訂正();

    試算表の照会 試算表();

    総勘定元帳の照会 元帳();

    JdbcTemplate jdbcTemplate();

    @Test
    default void 打ち消すと_貸借を逆にした赤伝が確定し_元は変わらない() {
        内訳のマスタを用意する(jdbcTemplate());
        仕訳ID 元 = 確定した仕訳を作る(仕訳("2027-05-10",
                内訳付き(行(1, 貸借区分.借方, "11410", 300, "99"), 内訳("C-001", "")),
                内訳付き(行(2, 貸借区分.貸方, "41110", 300, "10"), 内訳("", "P-001"))));
        List<String> 元の内容 = 明細(元);

        仕訳訂正 結果 = 訂正().訂正する(指示(元, "2027-06-01", 新しい訂正要求()), 経理);

        assertThat(明細(元)).isEqualTo(元の内容);
        assertThat(明細(結果.赤伝())).containsExactly("1/貸方/11410/300/99/C-001/", "2/借方/41110/300/10//P-001");
        assertThat(jdbcTemplate().queryForObject("""
                SELECT CONCAT_WS('/', "仕訳番号", "起票日", "仕訳区分", "仕訳状態", "赤伝フラグ", "決算仕訳フラグ")
                FROM "仕訳" WHERE "ID" = ?""", String.class, 結果.赤伝().値()))
                .isEqualTo("J-2027-000002/2027-06-01/訂正/確定/1/0");
        assertThat(jdbcTemplate().queryForObject("""
                SELECT CONCAT_WS('/', "元仕訳ID", "赤伝仕訳ID", "訂正理由") FROM "仕訳訂正データ\"""", String.class))
                .isEqualTo(元.値() + "/" + 結果.赤伝().値() + "/金額の誤り");
        assertThat(監査の読み取り.すべて(jdbcTemplate()))
                .contains("keiri/訂正/成功/仕訳/J-2027-000001", "keiri/確定/成功/仕訳/J-2027-000002");
        assertThat(残高の差引()).containsOnly("0");
    }

    @Test
    default void 訂正は1回だけで_赤伝と下書きは訂正できない() {
        仕訳ID 元 = 確定した仕訳を作る(税込の売上("2027-05-10", 1_000));
        仕訳ID 下書き = 下書き(税込の売上("2027-05-10", 1_000));
        仕訳ID 赤伝 = 訂正().訂正する(指示(元, "2027-06-01", 新しい訂正要求()), 経理).赤伝();

        断る(元, "この仕訳は訂正済みです。");
        断る(赤伝, "赤伝は訂正できません。");
        断る(下書き, "下書きは訂正せず、直してください。");
        assertThat(訂正の件数()).isOne();
    }

    @Test
    default void 同じ要求の再送は_記録した結果を返し_ほかの仕訳には使えない() {
        仕訳ID 元 = 確定した仕訳を作る(税込の売上("2027-05-10", 1_000));
        仕訳ID ほか = 確定した仕訳を作る(税込の売上("2027-05-11", 2_000));
        訂正要求ID 要求 = 新しい訂正要求();
        仕訳の訂正 訂正器 = 訂正();
        訂正の指示 同じ指示 = 指示(元, "2027-06-01", 要求);
        訂正の指示 ほかの指示 = 指示(ほか, "2027-06-01", 要求);

        仕訳訂正 最初 = 訂正器.訂正する(同じ指示, 経理);

        assertThat(訂正器.訂正する(同じ指示, 経理).赤伝()).isEqualTo(最初.赤伝());
        assertThatThrownBy(() -> 訂正器.訂正する(ほかの指示, 経理))
                .isInstanceOf(業務ルール違反.class).hasMessage("同じ訂正要求で、ほかの仕訳を訂正しています。");
        assertThat(訂正の件数()).isOne();
    }

    @Test
    default void 同時に訂正しても_赤伝は1件だけ() throws InterruptedException {
        仕訳ID 元 = 確定した仕訳を作る(税込の売上("2027-05-10", 1_000));

        try (ExecutorService 実行 = Executors.newFixedThreadPool(4)) {
            List<Callable<仕訳訂正>> 要求 = Stream.generate(() -> (Callable<仕訳訂正>) () ->
                    訂正().訂正する(指示(元, "2027-06-01", 新しい訂正要求()), 経理)).limit(4).toList();
            assertThat(実行.invokeAll(要求)).filteredOn(一つ -> 一つ.state() == Future.State.SUCCESS).hasSize(1);
        }

        assertThat(訂正の件数()).isOne();
        assertThat(残高の差引()).containsOnly("0");
    }

    @Test
    default void 記帳できない日付では_何も残さない() {
        仕訳ID 元 = 確定した仕訳を作る(税込の売上("2027-05-10", 1_000));
        jdbcTemplate().update("UPDATE \"会計期間マスタ\" SET \"会計期間状態\" = '締め済' WHERE \"決算期\" = 2027 AND \"月度\" = 3");

        断る(元, "2027-06-01", "締め済");

        assertThat(訂正の件数()).isZero();
        assertThat(jdbcTemplate().queryForObject("SELECT COUNT(*) FROM \"仕訳\"", Integer.class)).isOne();
    }

    @Test
    default void 締めの申請中に届いた訂正は_申請の後に回して断る() {
        仕訳ID 元 = 確定した仕訳を作る(税込の売上("2027-05-10", 1_000));
        仕訳の訂正 訂正器 = 訂正();
        訂正の指示 依頼 = 指示(元, "2027-06-01", 新しい訂正要求());

        締めの割り込み.申請の後に回って断られる(jdbcTemplate(), 3,
                () -> 訂正器.訂正する(依頼, 経理), 業務ルール違反.class);

        assertThat(訂正の件数()).isZero();
    }

    @Test
    default void 元の仕訳より前の日付では訂正できない() {
        仕訳ID 元 = 確定した仕訳を作る(税込の売上("2027-05-10", 1_000));

        断る(元, "2027-05-09", "より前にできません");

        assertThat(訂正の件数()).isZero();
    }

    @Test
    default void 黒伝を付けると_赤伝と黒伝が確定し_残高は直した金額になる() {
        仕訳ID 元 = 確定した仕訳を作る(税込の売上("2027-05-10", 1_000));

        仕訳訂正 結果 = 訂正().訂正する(指示(元, 税込の売上("2027-06-01", 1_100)), 経理);

        assertThat(見出し(結果.赤伝())).isEqualTo("J-2027-000002/訂正/確定/1");
        assertThat(見出し(結果.黒伝().orElseThrow())).isEqualTo("J-2027-000003/訂正/確定/0");
        assertThat(jdbcTemplate().queryForObject(
                "SELECT \"黒伝仕訳ID\" FROM \"仕訳訂正データ\"", Integer.class))
                .isEqualTo(結果.黒伝().orElseThrow().値());
        assertThat(科目の残高("11410")).isEqualTo("1210");
    }

    @Test
    default void 決算整理の仕訳の訂正は_赤伝も黒伝も決算整理の残高を直す() {
        仕訳ID 元 = 保存().保存する(new 保存要求ID(UUID.randomUUID().toString()), 税込の売上("2027-04-30", 1_000).決算整理にする(), 経理)
                .下書き().番号();
        確定().確定する(元, 1, new 確定要求ID(UUID.randomUUID().toString()), 経理);

        訂正().訂正する(指示(元, 税込の売上("2027-06-01", 3_000)), 経理);

        assertThat(jdbcTemplate().queryForList("""
                SELECT CONCAT_WS('/', "月度", "決算仕訳フラグ", "借方金額", "貸方金額") FROM "月次勘定科目残高"
                WHERE "勘定科目コード" = '11410' ORDER BY "月度", "決算仕訳フラグ\"""", String.class))
                .containsExactly("1/1/1100/0", "3/1/3300/1100");
    }

    @Test
    default void 黒伝が確定できなければ_赤伝も残らず_番号も使わない() {
        仕訳ID 元 = 確定した仕訳を作る(税込の売上("2027-05-10", 1_000));
        仕訳の訂正 訂正器 = 訂正();
        訂正の指示 不一致 = 指示(元, 仕訳("2027-06-01", 行(1, 貸借区分.借方, "11410", 300, "99")));

        assertThatThrownBy(() -> 訂正器.訂正する(不一致, 経理)).isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("貸借が一致していません");

        assertThat(訂正の件数()).isZero();
        assertThat(jdbcTemplate().queryForList("SELECT \"ID\" FROM \"仕訳\"", Integer.class)).hasSize(1);
        assertThat(科目の残高("11410")).isEqualTo("1100");
        仕訳ID 次 = 確定した仕訳を作る(税込の売上("2027-05-11", 1_000));
        assertThat(見出し(次)).startsWith("J-2027-000002/");
    }

    @Test
    default void 黒伝は訂正でき_黒伝の日付が赤伝と違えば断る() {
        仕訳ID 元 = 確定した仕訳を作る(税込の売上("2027-05-10", 1_000));
        仕訳ID 黒伝 = 訂正().訂正する(指示(元, 税込の売上("2027-06-01", 1_100)), 経理).黒伝().orElseThrow();
        仕訳の内容 別の日 = 税込の売上("2027-06-02", 1_200);

        assertThatThrownBy(() -> 指示(黒伝, 別の日)).hasMessage("黒伝の日付は、赤伝と同じにしてください。");

        訂正().訂正する(指示(黒伝, 税込の売上("2027-06-01", 1_200)), 経理);
        assertThat(訂正の件数()).isEqualTo(2);
        assertThat(科目の残高("11410")).isEqualTo("1320");
    }

    @Test
    default void 同じ要求で内容を変えて送り直すと断る() {
        仕訳ID 元 = 確定した仕訳を作る(税込の売上("2027-05-10", 1_000));
        訂正要求ID 要求 = 新しい訂正要求();
        仕訳の訂正 訂正器 = 訂正();
        訂正器.訂正する(黒伝付きの指示(元, 要求, "金額の誤り", 1_100), 経理);

        List.of(黒伝付きの指示(元, 要求, "金額の誤り", 1_200), 黒伝付きの指示(元, 要求, "科目の誤り", 1_100),
                        指示(元, "2027-06-01", 要求))
                .forEach(違う指示 -> assertThatThrownBy(() -> 訂正器.訂正する(違う指示, 経理))
                        .isInstanceOf(保存要求の内容違い.class));
        assertThat(科目の残高("11410")).isEqualTo("1210");
    }

    /** 乱数で確定と訂正を重ねても、試算表と元帳の終了残高は、有効な仕訳の合計と一致する。 */
    @Test
    default void 訂正を重ねても_元帳と試算表は有効な仕訳の合計になる() {
        Random 乱数 = new Random(20_261_229L);
        Map<仕訳ID, Long> 有効 = new LinkedHashMap<>();
        IntStream.range(0, 30).forEach(回 -> 操作する(乱数, 有効));

        long 期待 = 有効.values().stream().mapToLong(税抜 -> 税抜 + 税抜 / 10).sum();
        照会する期間 期間 = 照会する期間.選ぶ(試算表().選べる期間(),
                LocalDate.parse("2027-04-01"), LocalDate.parse("2027-06-30"));
        assertThat(試算表().照会する(期間).試算表().行())
                .filteredOn(行 -> "11410".equals(行.コード().値()))
                .singleElement()
                .satisfies(行 -> assertThat(行.終了残高().値()).isEqualByComparingTo(BigDecimal.valueOf(期待)));
        assertThat(元帳().照会する(期間, new 元帳の条件(new 勘定科目コード("11410"), 内訳.なし())).終了残高().値())
                .isEqualByComparingTo(BigDecimal.valueOf(期待));
    }

    /** 確定、打ち消しだけ、打ち消して直す、のどれかを 1 つ行う。 */
    private void 操作する(Random 乱数, Map<仕訳ID, Long> 有効) {
        long 税抜 = (乱数.nextInt(100) + 1) * 10L;
        int 種類 = 有効.isEmpty() ? 確定する : 乱数.nextInt(操作の種類);
        if (種類 == 確定する) {
            有効.put(確定した仕訳を作る(税込の売上("2027-0" + (4 + 乱数.nextInt(2)) + "-10", 税抜)), 税抜);
            return;
        }
        仕訳ID 元 = new ArrayList<>(有効.keySet()).get(乱数.nextInt(有効.size()));
        有効.remove(元);
        if (種類 == 打ち消すだけ) {
            訂正().訂正する(指示(元, "2027-06-01", 新しい訂正要求()), 経理);
            return;
        }
        仕訳訂正 結果 = 訂正().訂正する(指示(元, 税込の売上("2027-06-01", 税抜)), 経理);
        有効.put(結果.黒伝().orElseThrow(), 税抜);
    }

    default 訂正の指示 黒伝付きの指示(仕訳ID 元, 訂正要求ID 要求, String 理由, long 税抜) {
        return new 訂正の指示(元, new 訂正の日付(LocalDate.parse("2027-06-01")), new 訂正理由(理由), 要求,
                Optional.of(税込の売上("2027-06-01", 税抜)));
    }

    default 訂正の指示 指示(仕訳ID 元, 仕訳の内容 黒伝) {
        return new 訂正の指示(元, new 訂正の日付(LocalDate.parse("2027-06-01")), new 訂正理由("金額の誤り"), 新しい訂正要求(),
                Optional.of(黒伝));
    }

    default String 見出し(仕訳ID 番号) {
        return jdbcTemplate().queryForObject("""
                SELECT CONCAT_WS('/', "仕訳番号", "仕訳区分", "仕訳状態", "赤伝フラグ") FROM "仕訳" WHERE "ID" = ?""",
                String.class, 番号.値());
    }

    default String 科目の残高(String 科目) {
        return jdbcTemplate().queryForObject("""
                SELECT CAST(SUM("借方金額" - "貸方金額") AS VARCHAR(20)) FROM "月次勘定科目残高"
                WHERE "勘定科目コード" = ?""", String.class, 科目);
    }

    default void 断る(仕訳ID 元, String 理由) {
        断る(元, "2027-06-01", 理由);
    }

    default void 断る(仕訳ID 元, String 日付, String 理由) {
        仕訳の訂正 訂正器 = 訂正();
        訂正の指示 指示 = 指示(元, 日付, 新しい訂正要求());
        assertThatThrownBy(() -> 訂正器.訂正する(指示, 経理))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining(理由);
    }

    private List<String> 明細(仕訳ID 番号) {
        return jdbcTemplate().queryForList("""
                SELECT CONCAT("仕訳行番号", '/', "仕訳行貸借区分", '/', "勘定科目コード", '/', "仕訳金額", '/', "課税取引コード",
                    '/', COALESCE("取引先コード", ''), '/', COALESCE("製品コード", ''))
                FROM "仕訳貸借明細" WHERE "仕訳ID" = ? ORDER BY "仕訳行番号\"""", String.class, 番号.値());
    }

    /** 打ち消した仕訳と赤伝だけなら、どの科目も差し引きはゼロになる。 */
    private List<String> 残高の差引() {
        return jdbcTemplate().queryForList("""
                SELECT CAST(SUM("借方金額" - "貸方金額") AS VARCHAR(20)) FROM "月次勘定科目残高"
                GROUP BY "勘定科目コード", "取引先コード", "製品コード\"""", String.class);
    }

    private int 訂正の件数() {
        return jdbcTemplate().queryForList("SELECT \"ID\" FROM \"仕訳訂正データ\"", Integer.class).size();
    }

    default 仕訳ID 下書き(仕訳の内容 内容) {
        return 保存().保存する(new 保存要求ID(UUID.randomUUID().toString()), 内容, 経理).下書き().番号();
    }

    default 仕訳ID 確定した仕訳を作る(仕訳の内容 内容) {
        仕訳ID 番号 = 下書き(内容);
        確定().確定する(番号, 1, new 確定要求ID(UUID.randomUUID().toString()), 経理);
        return 番号;
    }

    default 訂正の指示 指示(仕訳ID 元, String 日付, 訂正要求ID 要求) {
        return new 訂正の指示(元, new 訂正の日付(LocalDate.parse(日付)), new 訂正理由("金額の誤り"), 要求, Optional.empty());
    }

    default 訂正要求ID 新しい訂正要求() {
        return new 訂正要求ID(UUID.randomUUID().toString());
    }
}
