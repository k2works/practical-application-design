package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.retail.domain.店頭販売リポジトリ;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.最終来店日の照会;
import com.example.salesmanagement.shared.最終来店日の集まり;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.購買履歴;
import com.example.salesmanagement.shared.購買履歴の照会;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ PostgreSQL で、retail の履歴・最終来店日・販売回数の SQL が動く。履歴の件数は明細の行で数える。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("staff")
class PostgresRetailHistoryTest {

    private static final int 履歴の件数 = 10;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 購買履歴の照会 履歴;

    @Autowired
    private 最終来店日の照会 来店日;

    @Autowired
    private 店頭販売リポジトリ 販売一覧;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("history");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 履歴は新しい順に明細の行で最大10件を返し最終来店日と販売回数も求まる() {
        顧客番号 番号 = 顧客登録.登録する(new 顧客名("履歴 PG"),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8)))).顧客番号();
        String 商品コード = 商品登録.登録する(
                new 商品の内容(
                        new 商品名("履歴の PG テスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.計量売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(1200))).商品コード().値();
        LocalDateTime 基準 = LocalDateTime.now().minusDays(1);
        for (int i = 1; i <= 6; i++) {
            販売を記録する(番号.値(), 商品コード, i, 基準.plusMinutes(i));
        }

        購買履歴 結果 = 履歴.照会する(番号, 履歴の件数);

        assertThat(結果.記録()).hasSize(履歴の件数);
        assertThat(結果.記録().getFirst().数量()).isEqualTo("6 g");
        assertThat(来店日.照会する(List.of(番号)).顧客の(番号)).contains(基準.toLocalDate());
        assertThat(販売一覧.販売回数を数える(基準.minusDays(1)).回数(new com.example.salesmanagement.shared.商品コード(商品コード)))
                .isEqualTo(6);
    }

    @Test
    void 最終来店日は複数の顧客をまとめて照会できる_販売のない顧客は含まれない() {
        顧客番号 最近 = 会員で登録する("最近");
        顧客番号 昔 = 会員で登録する("昔");
        顧客番号 未購入 = 会員で登録する("未購入");
        String 商品コード = 計量売りの商品を登録する();
        LocalDateTime 基準 = LocalDateTime.now().minusDays(1);
        販売を記録する(最近.値(), 商品コード, 1, 基準);
        販売を記録する(最近.値(), 商品コード, 2, 基準.minusDays(3));
        販売を記録する(昔.値(), 商品コード, 3, 基準.minusDays(20));

        最終来店日の集まり 結果 = 来店日.照会する(List.of(最近, 昔, 未購入));

        assertThat(結果.顧客の(最近)).contains(基準.toLocalDate());
        assertThat(結果.顧客の(昔)).contains(基準.minusDays(20).toLocalDate());
        assertThat(結果.顧客の(未購入)).isEmpty();
        assertThat(来店日.照会する(List.of()).顧客の(最近)).isEmpty();
    }

    @Test
    void 販売回数は以降の時刻ちょうどを含み_その直前は含まない() {
        顧客番号 番号 = 会員で登録する("境界");
        String 商品コード = 計量売りの商品を登録する();
        LocalDateTime 以降 = LocalDateTime.now().minusDays(30).withNano(0);
        販売を記録する(番号.値(), 商品コード, 1, 以降);
        販売を記録する(番号.値(), 商品コード, 2, 以降.minusSeconds(1));

        // 1 回の販売に明細が 2 行あっても、販売の件数で数える
        assertThat(販売一覧.販売回数を数える(以降).回数(new com.example.salesmanagement.shared.商品コード(商品コード)))
                .isEqualTo(1);
    }

    private 顧客番号 会員で登録する(String 氏名) {
        return 顧客登録.登録する(new 顧客名(氏名 + " PG"),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8)))).顧客番号();
    }

    private String 計量売りの商品を登録する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("来店日の PG テスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.計量売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(1200))).商品コード().値();
    }

    /** 1 回の販売に 2 行の明細を持たせる。履歴の件数は、販売ではなく明細の行で数える。 */
    private void 販売を記録する(String 顧客番号, String 商品コード, int g, LocalDateTime 日時) {
        String 販売番号 = "TP" + UUID.randomUUID().toString().substring(0, 12);
        jdbc.update("INSERT INTO \"店頭販売データ\" (\"店頭販売番号\", \"販売日\", \"販売日時\", \"担当者コード\", \"顧客コード\","
                + " \"顧客枝番\", \"販売金額\", \"消費税額\", \"販売合計\", \"確定要求ID\", \"作成者\", \"更新者\")"
                + " VALUES (?, CAST(? AS DATE), ?, (SELECT MIN(\"社員コード\") FROM \"社員マスタ\"), ?, '00',"
                + " 200, 16, 216, ?, 't', 't')",
                販売番号, 日時.toLocalDate().toString(), 日時, 顧客番号, UUID.randomUUID());
        for (int 行 = 1; 行 <= 2; 行++) {
            jdbc.update("INSERT INTO \"店頭販売明細\" (\"店頭販売ID\", \"行番号\", \"商品コード\", \"商品名\", \"販売単位\","
                    + " \"数量\", \"単位\", \"単価\", \"金額\", \"税区分\", \"消費税率\", \"消費税額\", \"作成者\", \"更新者\")"
                    + " VALUES ((SELECT \"ID\" FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?), ?, ?, '履歴の商品',"
                    + " CAST('計量売り' AS \"販売単位\"), ?, 'g', 100, 100, CAST('外税' AS \"税区分\"), 8, 8, 't', 't')",
                    販売番号, 行, 商品コード, g);
        }
    }
}
