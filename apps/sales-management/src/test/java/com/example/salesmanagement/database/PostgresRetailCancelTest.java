package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
import com.example.salesmanagement.retail.application.店頭販売の取消;
import com.example.salesmanagement.retail.application.店頭販売の確定;
import com.example.salesmanagement.retail.domain.下書き;
import com.example.salesmanagement.retail.domain.下書きの行;
import com.example.salesmanagement.retail.domain.会計の付帯;
import com.example.salesmanagement.retail.domain.取消の理由;
import com.example.salesmanagement.retail.domain.店頭販売リポジトリ;
import com.example.salesmanagement.retail.domain.記録した販売;
import com.example.salesmanagement.retail.domain.販売の取消;
import com.example.salesmanagement.testsupport.同時に実行する;
import com.example.salesmanagement.固定した時計;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.購買の記録;
import com.example.salesmanagement.shared.購買履歴;
import com.example.salesmanagement.shared.購買履歴の照会;
import com.example.salesmanagement.shared.最終来店日の照会;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.shared.顧客番号;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ PostgreSQL で、販売の取消と売上の打ち消し（赤伝）が動く（US-14、US-19）。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("staff")
class PostgresRetailCancelTest {

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 店頭販売の確定 確定;

    @Autowired
    private 店頭販売の取消 取消;

    @Autowired
    private 店頭販売リポジトリ 販売一覧;

    @Autowired
    private 購買履歴の照会 履歴;

    @Autowired
    private 最終来店日の照会 来店日;

    @Autowired
    private Clock 時計;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("cancel");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 当日の販売を取り消すと元は残り赤伝で売上が打ち消される() {
        String 商品コード = 計量売りの商品を登録する();
        記録した販売 販売 = 確定する(商品コード, 253, null);

        取消.取り消す(販売.番号().値(), new 販売の取消(取消の理由.入力の誤り, null));

        assertThat(数える("店頭販売データ", "店頭販売番号", 販売.番号().値())).isEqualTo(1);
        List<Long> 売上の合計 = jdbc.queryForList(
                "SELECT CAST(u.\"売上合計\" AS BIGINT) FROM \"売上データ\" u"
                        + " JOIN \"店頭販売データ\" s ON s.\"店頭販売番号\" = u.\"発生元の伝票番号\""
                        + " WHERE s.\"店頭販売番号\" = ?", Long.class, 販売.番号().値());
        assertThat(売上の合計).containsExactly(2455L);
        assertThat(jdbc.queryForObject(
                "SELECT CAST(SUM(r.\"売上合計\") AS BIGINT) FROM \"売上データ\" r"
                        + " WHERE r.\"元伝票番号\" = (SELECT u.\"売上番号\" FROM \"売上データ\" u"
                        + " JOIN \"店頭販売データ\" s ON s.\"店頭販売番号\" = u.\"発生元の伝票番号\" WHERE s.\"店頭販売番号\" = ?)"
                        + " AND r.\"伝票区分\" = CAST('赤伝' AS \"伝票区分\")", Long.class, 販売.番号().値()))
                .isEqualTo(-2455L);
        assertThat(jdbc.queryForObject(
                "SELECT c.\"取消理由\" FROM \"店頭販売取消データ\" c JOIN \"店頭販売データ\" s ON s.\"ID\" = c.\"店頭販売ID\""
                        + " WHERE s.\"店頭販売番号\" = ?", String.class, 販売.番号().値())).isEqualTo("入力の誤り");
        // 赤伝の明細は、元の明細の符号を逆にして、元の明細を指す
        assertThat(jdbc.queryForList(
                "SELECT CAST(m.\"売上数量\" AS BIGINT) || ':' || CAST(m.\"金額\" AS BIGINT)"
                        + " || ':' || CAST(m.\"消費税額\" AS BIGINT)"
                        + " FROM \"売上明細\" m JOIN \"売上データ\" r ON r.\"ID\" = m.\"売上ID\""
                        + " JOIN \"売上明細\" o ON o.\"ID\" = m.\"元売上明細ID\" JOIN \"売上データ\" ou ON ou.\"ID\" = o.\"売上ID\""
                        + " JOIN \"店頭販売データ\" s ON s.\"店頭販売番号\" = ou.\"発生元の伝票番号\" WHERE s.\"店頭販売番号\" = ?",
                String.class, 販売.番号().値())).containsExactly("-253:-2274:-181");
    }

    @Test
    void 同じ販売は2回取り消せない() {
        記録した販売 販売 = 確定する(計量売りの商品を登録する(), 100, null);
        取消.取り消す(販売.番号().値(), new 販売の取消(取消の理由.客の都合, null));

        String 番号 = 販売.番号().値();
        販売の取消 内容 = new 販売の取消(取消の理由.客の都合, null);

        assertThatThrownBy(() -> 取消.取り消す(番号, 内容))
                .isInstanceOf(業務ルール違反.class).hasMessage("この販売はすでに取り消されています");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM \"売上データ\" r JOIN \"売上データ\" u"
                + " ON u.\"売上番号\" = r.\"元伝票番号\" JOIN \"店頭販売データ\" s ON s.\"店頭販売番号\" = u.\"発生元の伝票番号\""
                + " WHERE s.\"店頭販売番号\" = ?", Integer.class, 販売.番号().値())).isEqualTo(1);
    }

    @Test
    void 同時に取り消しても取消と赤伝は1回だけ() throws InterruptedException {
        記録した販売 販売 = 確定する(計量売りの商品を登録する(), 100, null);
        String 番号 = 販売.番号().値();
        販売の取消 内容 = new 販売の取消(取消の理由.客の都合, null);

        long 成功 = 同時に実行する.成功した数(2, () -> 取消.取り消す(番号, 内容));

        assertThat(成功).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM \"店頭販売取消データ\" c"
                + " JOIN \"店頭販売データ\" s ON s.\"ID\" = c.\"店頭販売ID\" WHERE s.\"店頭販売番号\" = ?",
                Integer.class, 番号)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM \"売上データ\" r JOIN \"売上データ\" u"
                + " ON u.\"売上番号\" = r.\"元伝票番号\" JOIN \"店頭販売データ\" s ON s.\"店頭販売番号\" = u.\"発生元の伝票番号\""
                + " WHERE s.\"店頭販売番号\" = ?", Integer.class, 番号)).isEqualTo(1);
    }

    @Test
    void 重量の違う複数の明細を含む販売は_明細ごとに赤伝で打ち消される() {
        String 商品コード = 計量売りの商品を登録する();
        String 別の商品 = 計量売りの商品を登録する();
        下書き 内容 = new 下書き(List.of(
                new 下書きの行(new 商品コード(商品コード), 253), new 下書きの行(new 商品コード(別の商品), 147)));
        記録した販売 販売 = 確定.確定する(UUID.randomUUID(), 内容, 会計の付帯.なし);

        取消.取り消す(販売.番号().値(), new 販売の取消(取消の理由.商品の誤り, null));

        assertThat(jdbc.queryForList(
                "SELECT CAST(m.\"売上数量\" AS BIGINT) FROM \"売上明細\" m JOIN \"売上データ\" r ON r.\"ID\" = m.\"売上ID\""
                        + " JOIN \"売上データ\" u ON u.\"売上番号\" = r.\"元伝票番号\""
                        + " JOIN \"店頭販売データ\" s ON s.\"店頭販売番号\" = u.\"発生元の伝票番号\" WHERE s.\"店頭販売番号\" = ?"
                        + " ORDER BY m.\"行番号\"", Long.class, 販売.番号().値()))
                .containsExactly(-253L, -147L);
        assertThat(jdbc.queryForObject(
                "SELECT CAST(SUM(u.\"売上合計\") AS BIGINT) FROM \"売上データ\" u"
                        + " JOIN \"店頭販売データ\" s ON s.\"店頭販売番号\" = u.\"発生元の伝票番号\" WHERE s.\"店頭販売番号\" = ?",
                Long.class, 販売.番号().値()))
                .isEqualTo(jdbc.queryForObject("SELECT CAST(-SUM(r.\"売上合計\") AS BIGINT) FROM \"売上データ\" r"
                        + " JOIN \"売上データ\" u ON u.\"売上番号\" = r.\"元伝票番号\""
                        + " JOIN \"店頭販売データ\" s ON s.\"店頭販売番号\" = u.\"発生元の伝票番号\" WHERE s.\"店頭販売番号\" = ?",
                        Long.class, 販売.番号().値()));
    }

    @Test
    void 存在しない販売は断られる() {
        販売の取消 内容 = new 販売の取消(取消の理由.客の都合, null);

        assertThatThrownBy(() -> 取消.取り消す("TS-00000000-9999", 内容))
                .isInstanceOf(業務ルール違反.class).hasMessage("販売が見つかりません");
    }

    @Test
    void 取り消した販売は回数と最終来店日と初回から除かれ履歴には取消の印が出る() {
        顧客番号 顧客 = 顧客登録.登録する(new 顧客名("取消 PG"),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8)))).顧客番号();
        String 商品コード = 計量売りの商品を登録する();
        LocalDateTime 以降 = LocalDateTime.now(時計).minusMinutes(1);
        記録した販売 残る = 確定する(商品コード, 100, 顧客);
        記録した販売 消す = 確定する(商品コード, 200, 顧客);
        assertThat(販売一覧.販売回数を数える(以降).回数(new 商品コード(商品コード))).isEqualTo(2);

        取消.取り消す(消す.番号().値(), new 販売の取消(取消の理由.その他, "二重に入力した"));

        assertThat(販売一覧.販売回数を数える(以降).回数(new 商品コード(商品コード))).isEqualTo(1);
        購買履歴 結果 = 履歴.照会する(顧客, 10);
        assertThat(結果.記録()).hasSize(2);
        assertThat(結果.記録().stream().filter(購買の記録::取消).map(購買の記録::数量)).containsExactly("200 g");
        assertThat(履歴.初回である(顧客)).isFalse();
        assertThat(残る).isNotNull();

        顧客番号 取消だけ = 顧客登録.登録する(new 顧客名("取消だけ PG"),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8)))).顧客番号();
        記録した販売 だけ = 確定する(商品コード, 50, 取消だけ);
        取消.取り消す(だけ.番号().値(), new 販売の取消(取消の理由.商品の誤り, null));
        assertThat(来店日.照会する(List.of(取消だけ)).顧客の(取消だけ)).isEmpty();
        assertThat(履歴.初回である(取消だけ)).isTrue();
        assertThat(来店日.照会する(List.of(顧客)).顧客の(顧客)).contains(LocalDate.now(時計));
    }

    @Test
    void 直近の枠が取消の明細で埋まっても_古い有効な購買があれば初回にならない() {
        顧客番号 顧客 = 顧客登録.登録する(new 顧客名("枠 PG"),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8)))).顧客番号();
        String 商品コード = 計量売りの商品を登録する();
        確定する(商品コード, 100, 顧客);
        一分後に取り消す(商品コード, 顧客);

        // 直近 1 件の枠には、取り消した販売だけが入る。古い有効な購買は枠の外にある。
        assertThat(履歴.初回である(顧客)).isFalse();
        assertThat(履歴.照会する(顧客, 1).記録()).hasSize(1);
    }

    @Test
    void 取消の表と売上は追記だけで更新も削除もできない() {
        assertThatThrownBy(() -> jdbc.update("UPDATE \"店頭販売取消データ\" SET \"取消理由\" = '客の都合'"))
                .rootCause().hasMessageContaining("permission denied");
        assertThatThrownBy(() -> jdbc.update("DELETE FROM \"店頭販売取消データ\""))
                .rootCause().hasMessageContaining("permission denied");
    }

    /** 古い販売より新しい販売を作り、すぐ取り消す。直近の枠が取消の明細だけになる。 */
    private void 一分後に取り消す(String 商品コード, 顧客番号 顧客) {
        固定した時計.進める(Duration.ofMinutes(1));
        try {
            記録した販売 消す = 確定する(商品コード, 200, 顧客);
            取消.取り消す(消す.番号().値(), new 販売の取消(取消の理由.客の都合, null));
        } finally {
            固定した時計.戻す();
        }
    }

    private 記録した販売 確定する(String 商品コード, int g, 顧客番号 顧客) {
        下書き 内容 = new 下書き(List.of(new 下書きの行(new 商品コード(商品コード), g)));
        return 確定.確定する(UUID.randomUUID(), 内容, 顧客 == null ? 会計の付帯.なし : new 会計の付帯(顧客, null));
    }

    private int 数える(String 表, String 列, String 値) {
        return Objects.requireNonNull(jdbc.queryForObject(
                "SELECT count(*) FROM \"" + 表 + "\" WHERE \"" + 列 + "\" = ?", Integer.class, 値));
    }

    private String 計量売りの商品を登録する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("取消の PG テスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.計量売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(899))).商品コード().値();
    }
}
