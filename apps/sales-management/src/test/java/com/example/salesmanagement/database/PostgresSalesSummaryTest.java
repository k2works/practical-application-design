package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.sales.application.売上の明細の照会;
import com.example.salesmanagement.sales.application.売上の集計の照会;
import com.example.salesmanagement.sales.application.顧客別の購入状況の照会;
import com.example.salesmanagement.sales.domain.表の顧客の内訳;
import com.example.salesmanagement.sales.domain.記録の開始日;
import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.sales.domain.売上の集計;
import com.example.salesmanagement.sales.domain.商品の売上;
import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.sales.domain.顧客紐づけの実績;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.testsupport.販売の仕込み;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.stubbing.Answer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ PostgreSQL で、売上の集計が取消を打ち消し、区分別・商品別の合計が売上の合計と一致する（US-20）。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresSalesSummaryTest {

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 売上の集計の照会 照会;

    @Autowired
    private 売上の明細の照会 明細照会;

    @Autowired
    private 顧客別の購入状況の照会 購入状況照会;

    @Autowired
    private 顧客の登録 顧客登録;

    @MockitoSpyBean
    private 売上リポジトリ 売上;

    @Autowired
    private JdbcTemplate jdbc;

    @Value("${spring.datasource.url}")
    private String 専用のURL;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("salessummary");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 集計の照会は_PostgreSQL_の接続で_REPEATABLE_READ_で読む() {
        List<String> 読んだときの分離レベル = new ArrayList<>();
        doAnswer(呼び出し -> {
            読んだときの分離レベル.add(jdbc.queryForObject("SHOW transaction_isolation", String.class));
            return 呼び出し.callRealMethod();
        }).when(売上).直営小売の合計(any());

        照会.照会する(集計期間.任意(LocalDate.of(2040, 6, 1), LocalDate.of(2040, 6, 7)));

        assertThat(読んだときの分離レベル).isNotEmpty().allMatch("repeatable read"::equals);
    }

    @Test
    void 顧客別の購入状況の照会は_上位と11位以下と内訳の3つを_同じ_REPEATABLE_READ_の中で読む() {
        List<String> 読んだときの分離レベル = new ArrayList<>();
        List<String> 読んだときの取引 = new ArrayList<>();
        Supplier<String> 分離レベル = () -> {
            読んだときの取引.add(jdbc.queryForObject("SELECT txid_current()::text", String.class));
            return jdbc.queryForObject("SHOW transaction_isolation", String.class);
        };
        Answer<Object> 記録して読む = 呼び出し -> {
            読んだときの分離レベル.add(分離レベル.get());
            return 呼び出し.callRealMethod();
        };
        doAnswer(記録して読む).when(売上).直営小売の顧客別の上位(any());
        doAnswer(記録して読む).when(売上).直営小売の顧客別の十一位以下(any());
        doAnswer(記録して読む).when(売上).直営小売の表の顧客の内訳(any());
        購入状況照会.照会する(集計期間.任意(LocalDate.of(2040, 7, 1), LocalDate.of(2040, 7, 7)));

        assertThat(読んだときの分離レベル).hasSize(3).allMatch("repeatable read"::equals);
        assertThat(読んだときの取引).hasSize(3).containsOnly(読んだときの取引.get(0));
    }

    @Test
    void 取消を打ち消した合計と内訳が一致し_前期と比べられる() {
        LocalDate 日 = LocalDate.of(2040, 5, 8);
        String 食肉 = 商品を登録する(商品区分.食肉, 販売単位.計量売り);
        String 加工品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        仕込む(食肉, 日);
        仕込む(加工品, 日);
        String 取り消す = 仕込む(加工品, 日);
        仕込む(食肉, 日.minusWeeks(1));
        取り消す(取り消す, 日);

        売上の集計 集計 = 照会.照会する(集計期間.日(日));

        assertThat(集計.合計()).isEqualTo(1728);
        assertThat(集計.前期の合計()).isEqualTo(864);
        assertThat(集計.前期比().割合()).contains(new java.math.BigDecimal("100.0"));
        assertThat(集計.一致している()).isTrue();
        assertThat(集計.区分別().件数()).isEqualTo(2);
        assertThat(集計.商品別().stream().map(商品の売上::金額).toList()).containsExactlyInAnyOrder(864L, 864L);
    }

    @Test
    void 取消だけの日は負の合計になり_内訳も負になる() {
        LocalDate 販売日 = LocalDate.of(2040, 5, 15);
        String 商品 = 商品を登録する(商品区分.総菜, 販売単位.個数売り);
        取り消す(仕込む(商品, 販売日), 販売日.plusDays(1));

        売上の集計 集計 = 照会.照会する(集計期間.日(販売日.plusDays(1)));

        assertThat(集計.合計()).isEqualTo(-864);
        assertThat(集計.一致している()).isTrue();
    }

    @Test
    void 明細は日ごとに出て_取消は取り消した日に負で入り_金額の合計は売上の合計と一致する() {
        LocalDate 販売日 = LocalDate.of(2040, 6, 3);
        String 商品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        仕込む(商品, 販売日);
        取り消す(仕込む(商品, 販売日), 販売日.plusDays(1));

        var 明細 = 明細照会.照会する(集計期間.任意(販売日, 販売日.plusDays(1)));

        assertThat(明細.stream().map(日別 -> 日別.日().toString() + ":" + 日別.商品().金額()).toList())
                .containsExactly("2040-06-03:1728", "2040-06-04:-864");
        assertThat(明細.stream().mapToLong(日別 -> 日別.商品().金額()).sum())
                .isEqualTo(照会.照会する(集計期間.任意(販売日, 販売日.plusDays(1))).合計());
    }

    @Test
    void 顧客の紐づけは_元の販売をたどり_取消の赤伝は負で数える() {
        LocalDate 販売日 = LocalDate.of(2042, 3, 3);
        String 商品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        String 顧客 = 顧客登録.登録する(new 顧客名("PG 紐づけ"),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8)))).顧客番号().値();
        String 取り消す = 販売の仕込み.顧客つきで仕込む(jdbc, 商品, 販売日.atTime(10, 0), 顧客);
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 販売日.atTime(11, 0), 顧客);
        仕込む(商品, 販売日);
        取り消す(取り消す, 販売日.plusDays(1));

        assertThat(売上.直営小売の顧客紐づけ(集計期間.日(販売日))).isEqualTo(new 顧客紐づけの実績(3, 2, 2592, 1728));
        assertThat(売上.直営小売の顧客紐づけ(集計期間.日(販売日.plusDays(1)))).isEqualTo(new 顧客紐づけの実績(-1, -1, -864, -864));
    }

    @Test
    void 顧客別の上位は_金額と回数と顧客番号の順で_10人までに絞り_取消した分は打ち消す() {
        LocalDate 販売日 = LocalDate.of(2042, 4, 3);
        String 商品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        List<String> 顧客 = IntStream.range(0, 12).mapToObj(番 -> 顧客を登録する()).toList();
        顧客.forEach(番号 -> 販売の仕込み.顧客つきで仕込む(jdbc, 商品, 販売日.atTime(10, 0), 番号));
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 販売日.atTime(11, 0), 顧客.get(5));
        取り消す(販売の仕込み.顧客つきで仕込む(jdbc, 商品, 販売日.atTime(12, 0), 顧客.get(0)), 販売日);
        取り消す(販売の仕込み.顧客つきで仕込む(jdbc, 商品, 販売日.atTime(13, 0), 顧客.get(1)), 販売日);

        var 上位 = 売上.直営小売の顧客別の上位(集計期間.日(販売日));

        assertThat(上位.stream().count()).isEqualTo(10);
        assertThat(上位.stream().findFirst().orElseThrow().顧客().値()).isEqualTo(顧客.get(5));
        assertThat(上位.stream().map(実績 -> 実績.顧客().値()).skip(1).toList())
                .containsExactly(顧客.get(0), 顧客.get(1), 顧客.get(2), 顧客.get(3), 顧客.get(4), 顧客.get(6),
                        顧客.get(7), 顧客.get(8), 顧客.get(9));
    }

    @Test
    void 顧客別の上位は_ちょうど10人なら_10人とも出る() {
        LocalDate 販売日 = LocalDate.of(2042, 5, 3);
        String 商品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        IntStream.range(0, 10).mapToObj(番 -> 顧客を登録する())
                .forEach(番号 -> 販売の仕込み.顧客つきで仕込む(jdbc, 商品, 販売日.atTime(10, 0), 番号));

        assertThat(売上.直営小売の顧客別の上位(集計期間.日(販売日)).人数()).isEqualTo(10);
    }

    @Test
    void 顧客別の十一位以下は_上位の次から数え_10人なら出ない() {
        LocalDate 十人の日 = LocalDate.of(2048, 1, 3);
        LocalDate 十二人の日 = LocalDate.of(2048, 1, 4);
        String 商品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        IntStream.range(0, 10).mapToObj(番 -> 顧客を登録する())
                .forEach(番号 -> 販売の仕込み.顧客つきで仕込む(jdbc, 商品, 十人の日.atTime(10, 0), 番号));
        IntStream.range(0, 12).mapToObj(番 -> 顧客を登録する())
                .forEach(番号 -> 販売の仕込み.顧客つきで仕込む(jdbc, 商品, 十二人の日.atTime(10, 0), 番号));

        assertThat(売上.直営小売の顧客別の十一位以下(集計期間.日(十人の日)).あるか()).isFalse();
        var 以下 = 売上.直営小売の顧客別の十一位以下(集計期間.日(十二人の日));
        assertThat(以下.人数()).isEqualTo(2);
        assertThat(以下.合計金額()).isEqualTo(864L * 2);
        assertThat(以下.購入回数()).isEqualTo(2);
        assertThat(以下.平均金額()).isEqualTo(864);
    }
    @Test
    void 繰り返し購入の人数は_期間に2回以上購入した顧客を数え_取り消した顧客は数えない() {
        LocalDate 販売日 = LocalDate.of(2048, 2, 3);
        String 商品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        List<String> 顧客 = IntStream.range(0, 12).mapToObj(番 -> 顧客を登録する()).toList();
        顧客.forEach(番号 -> 販売の仕込み.顧客つきで仕込む(jdbc, 商品, 販売日.atTime(10, 0), 番号));
        顧客.subList(0, 5).forEach(番号 -> 販売の仕込み.顧客つきで仕込む(jdbc, 商品, 販売日.atTime(11, 0), 番号));
        取り消す(販売の仕込み.顧客つきで仕込む(jdbc, 商品, 販売日.atTime(12, 0), 顧客.get(11)), 販売日);

        assertThat(売上.直営小売の表の顧客の内訳(集計期間.日(販売日)).二回以上()).isEqualTo(5);
    }

    @Test
    void 初めて購入した顧客の人数は_期間より前に売上の行がない顧客だけを数える() {
        LocalDate 販売日 = LocalDate.of(2048, 3, 3);
        String 商品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        String 前にもある = 顧客を登録する();
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 販売日.minusDays(1).atTime(10, 0), 前にもある);
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 販売日.atTime(10, 0), 前にもある);
        IntStream.range(0, 3).mapToObj(番 -> 顧客を登録する())
                .forEach(番号 -> 販売の仕込み.顧客つきで仕込む(jdbc, 商品, 販売日.atTime(10, 0), 番号));

        assertThat(売上.直営小売の表の顧客の内訳(集計期間.日(販売日)).初めて()).isEqualTo(3);
    }

    @Test
    void 顧客がいない期間の内訳は_どちらも0人() {
        LocalDate 販売日 = LocalDate.of(2048, 4, 3);
        販売の仕込み.仕込む(jdbc, 商品を登録する(商品区分.加工品, 販売単位.個数売り), 販売日.atTime(10, 0));

        assertThat(売上.直営小売の表の顧客の内訳(集計期間.日(販売日))).isEqualTo(new 表の顧客の内訳(0, 0));
    }

    @Test
    void 期間の前に2回買った顧客は_PostgreSQLでも1人と数える() {
        LocalDate 販売日 = LocalDate.of(2048, 5, 3);
        String 商品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        String 顧客 = 顧客を登録する();
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 販売日.minusDays(2).atTime(10, 0), 顧客);
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 販売日.minusDays(1).atTime(10, 0), 顧客);
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 販売日.atTime(10, 0), 顧客);
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 販売日.atTime(11, 0), 顧客);

        assertThat(売上.直営小売の表の顧客の内訳(集計期間.日(販売日))).isEqualTo(new 表の顧客の内訳(1, 0));
    }

    @Test
    @Transactional
    void 記録の開始日は_PostgreSQLでも最も早い売上日() {
        LocalDate 早い日 = LocalDate.of(1900, 1, 5);
        販売の仕込み.仕込む(jdbc, 商品を登録する(商品区分.加工品, 販売単位.個数売り), 早い日.atTime(10, 0));

        assertThat(売上.直営小売の記録の開始日()).contains(new 記録の開始日(早い日));
    }

    @Test
    void マイグレーションは_空の顧客コードを元の販売と元の売上から埋め_更新者を残す() {
        LocalDate 販売日 = LocalDate.of(2042, 6, 3);
        String 商品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        String 販売 = 販売の仕込み.顧客つきで仕込む(jdbc, 商品, 販売日.atTime(10, 0), 顧客を登録する());
        取り消す(販売, 販売日.plusDays(1));
        仕込む(商品, 販売日);
        顧客コードを空にする(販売日, 販売日.plusDays(1));
        assertThat(売上.直営小売の顧客紐づけ(集計期間.日(販売日)).紐づけた販売件数()).isZero();

        マイグレーションを流す();

        assertThat(売上.直営小売の顧客紐づけ(集計期間.日(販売日))).isEqualTo(new 顧客紐づけの実績(2, 1, 1728, 864));
        assertThat(売上.直営小売の顧客紐づけ(集計期間.日(販売日.plusDays(1)))).isEqualTo(new 顧客紐づけの実績(-1, -1, -864, -864));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM \"売上データ\" WHERE \"売上日\" BETWEEN ? AND ?"
                + " AND \"顧客コード\" IS NOT NULL AND \"顧客枝番\" = '00' AND \"更新者\" = 'migration:V20270702090000'",
                Long.class, 販売日, 販売日.plusDays(1))).isEqualTo(2L);
    }

    /** 追記だけの表を書き換えられるのは所有者（Flyway）だけ。移行は本番でも所有者の権限で流れる。 */
    private void 顧客コードを空にする(LocalDate 開始, LocalDate 終了) {
        try (Connection connection = SalesDatabase.connectAsOwner(専用のURL);
                PreparedStatement statement = connection.prepareStatement(
                        "UPDATE \"売上データ\" SET \"顧客コード\" = NULL, \"顧客枝番\" = NULL WHERE \"売上日\" BETWEEN ? AND ?")) {
            statement.setObject(1, 開始);
            statement.setObject(2, 終了);
            statement.executeUpdate();
        } catch (SQLException 失敗) {
            throw new IllegalStateException(失敗);
        }
    }

    private static final String 対象の移行の版 = "20270702090000";

    private void 所有者で実行する(String sql) {
        try (Connection connection = SalesDatabase.connectAsOwner(専用のURL);
                Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * 対象の移行を、Flyway の経路で流し直す。適用の履歴から対象の版の 1 行を消し、Flyway に未適用として流させる
     * （SQL を文に分けて流す代わり。置き換え・コールバック・実行の単位が、本番と同じになる）。
     */
    private void マイグレーションを流す() {
        所有者で実行する("DELETE FROM flyway_schema_history WHERE version = '" + 対象の移行の版 + "'");
        SalesDatabase.migrate(専用のURL);
    }
    private String 顧客を登録する() {
        return 顧客登録.登録する(new 顧客名("PG 別実績"),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8)))).顧客番号().値();
    }

    private String 仕込む(String 商品, LocalDate 日) {
        return 販売の仕込み.仕込む(jdbc, 商品, 日.atTime(10, 0));
    }

    private void 取り消す(String 販売番号, LocalDate 取消日) {
        long 販売ID = Objects.requireNonNull(jdbc.queryForObject(
                "SELECT \"ID\" FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?", Long.class, 販売番号));
        売上.打ち消す(販売ID, 取消日, "EMP-002");
    }

    private String 商品を登録する(商品区分 区分, 販売単位 単位) {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("PG 集計の商品-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(区分, 単位, 区分 == 商品区分.総菜 ? 温度帯.常温 : 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
