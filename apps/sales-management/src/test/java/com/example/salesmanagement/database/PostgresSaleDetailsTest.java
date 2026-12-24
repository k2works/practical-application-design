package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.retail.application.販売ごとの明細の照会;
import com.example.salesmanagement.retail.domain.販売ごとの明細の一覧;
import com.example.salesmanagement.retail.domain.販売ごとの明細の行;
import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.sales.domain.発生元の伝票;
import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.testsupport.販売の仕込み;
import java.time.LocalDate;
import java.time.LocalDateTime;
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

/** 本番と同じ PostgreSQL で、販売ごとの明細が販売・取消・後入力の行を出し、金額の合計が売上の合計と一致する（Q14）。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresSaleDetailsTest {

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 販売ごとの明細の照会 照会;

    @Autowired
    private 売上リポジトリ 売上;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("saledetails");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 販売と取消と後入力の行が日時の順に出て_合計は売上の合計と一致する() {
        LocalDate 日 = LocalDate.of(2045, 3, 5);
        String 商品 = 商品を登録する();
        String 後入力 = 販売の仕込み.仕込む(jdbc, 商品, 日.atTime(9, 0), true);
        String 取り消す = 販売の仕込み.仕込む(jdbc, 商品, 日.atTime(10, 0));
        取り消す(取り消す, 日.plusDays(1).atTime(8, 30));

        var 明細 = 照会.照会する(集計期間.任意(日, 日.plusDays(1)));

        assertThat(明細.行().stream().map(行 -> 行.販売番号().equals(後入力) + ":" + 行.取消() + ":" + 行.後入力()
                + ":" + 行.金額()).toList())
                .containsExactly("true:false:true:864", "false:false:false:864", "false:true:false:-864");
        assertThat(明細.行().stream().mapToLong(販売ごとの明細の行::金額).sum()).isEqualTo(864);
    }

    @Test
    void 取消は取消日時が期間の終了日の最後の1秒までなら入り_翌日の0時なら入らない() {
        LocalDate 日 = LocalDate.of(2045, 5, 5);
        String 商品 = 商品を登録する();
        String 最後の秒 = 販売の仕込み.仕込む(jdbc, 商品, 日.minusDays(30).atTime(9, 0));
        String 翌日の零時 = 販売の仕込み.仕込む(jdbc, 商品, 日.minusDays(30).atTime(9, 1));
        取り消す(最後の秒, 日.atTime(23, 59, 59));
        取り消す(翌日の零時, 日.plusDays(1).atStartOfDay());

        var 明細 = 照会.照会する(集計期間.任意(日, 日));

        assertThat(明細.行().stream().map(行 -> 行.販売番号().equals(最後の秒) + ":" + 行.取消()).toList())
                .containsExactly("true:true");
    }

    @Test
    void 上限を1行超える期間は断る() {
        LocalDate 日 = LocalDate.of(2045, 4, 5);
        String 商品 = 商品を登録する();
        String 番号 = 販売の仕込み.仕込む(jdbc, 商品, 日.atTime(9, 0));
        jdbc.update("INSERT INTO \"店頭販売明細\" (\"店頭販売ID\", \"行番号\", \"商品コード\", \"商品名\","
                + " \"販売単位\", \"数量\", \"単位\", \"単価\", \"金額\", \"税区分\", \"消費税率\", \"消費税額\","
                + " \"作成者\", \"更新者\") SELECT s.\"ID\", g, ?, '仕込みの商品', CAST('個数売り' AS \"販売単位\"),"
                + " 1, '個', 800, 800, CAST('外税' AS \"税区分\"), 8, 64, 't', 't'"
                + " FROM \"店頭販売データ\" s, generate_series(2, ?) g WHERE s.\"店頭販売番号\" = ?",
                商品, 販売ごとの明細の一覧.最大行数 + 1, 番号);

        集計期間 期間 = 集計期間.任意(日, 日);

        assertThatThrownBy(() -> 照会.照会する(期間))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("10,000 行を超えます");
    }

    private void 取り消す(String 販売番号, LocalDateTime 取消日時) {
        long 販売ID = Objects.requireNonNull(jdbc.queryForObject(
                "SELECT \"ID\" FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?", Long.class, 販売番号));
        long 赤伝 = 売上.打ち消す(発生元の伝票.店頭販売(販売番号), 取消日時.toLocalDate(), "EMP-002");
        jdbc.update("INSERT INTO \"店頭販売取消データ\" (\"店頭販売ID\", \"取消理由\", \"取消日時\","
                + " \"取消者コード\", \"赤伝売上ID\", \"作成者\", \"更新者\")"
                + " VALUES (?, '入力の誤り', ?, 'EMP-002', ?, 't', 't')", 販売ID, 取消日時, 赤伝);
    }

    private String 商品を登録する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("PG 販売ごとの商品-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
