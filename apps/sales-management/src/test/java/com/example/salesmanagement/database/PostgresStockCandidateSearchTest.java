package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.stock.application.入荷の入力;
import com.example.salesmanagement.stock.application.入荷の記録;
import com.example.salesmanagement.stock.domain.引当リポジトリ;
import java.time.Duration;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ PostgreSQL で、期限内の候補の検索が、SQL の段階で絞られ、1,000 ロットでも速いことを確かめる（Bolt 95-3）。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresStockCandidateSearchTest {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);
    private static final int ロット数 = 1000;
    private static final Duration 上限 = Duration.ofSeconds(3);

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 引当リポジトリ 引当一覧;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("stockcandidate");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 期限内の候補は_指定の日より前に切れるロットを含まない() {
        商品コード 商品 = 食肉を登録する();
        入荷する(商品, "LOT-E1", 5, 1);
        入荷する(商品, "LOT-E2", 5, 5);
        入荷する(商品, "LOT-E3", 5, 20);

        assertThat(引当一覧.期限内の候補を探す(商品, 今日.plusDays(5)).候補())
                .extracting(候補 -> 候補.ロット().値()).containsExactlyInAnyOrder("LOT-E2", "LOT-E3");
        assertThat(引当一覧.候補を探す(商品).候補()).as("期限を問わない検索は、すべて返す").hasSize(3);
    }

    @Test
    void 千ロットあっても_期限内の候補の検索は上限の時間に収まる() {
        商品コード 商品 = 食肉を登録する();
        for (int 日数 = 1; 日数 <= ロット数; 日数++) {
            入荷する(商品, "LOT-" + 日数, 3, 日数);
        }

        long 開始 = System.nanoTime();
        var 候補 = 引当一覧.期限内の候補を探す(商品, 今日.plusDays(ロット数 / 2));
        Duration 所要 = Duration.ofNanos(System.nanoTime() - 開始);

        assertThat(候補.候補()).hasSize(ロット数 / 2 + 1);
        assertThat(所要).as("1,000 ロットの検索の所要時間").isLessThan(上限);
    }

    private void 入荷する(商品コード 商品, String ロット, int 数量, int 期限までの日数) {
        入荷記録.記録する(new 入荷の入力(
                仕入先(), 商品, 今日, 数量, 数量, 今日.plusDays(期限までの日数), null, ロット, "FACTORY-COLD"));
    }

    private String 仕入先() {
        String コード = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '候補検索テストの仕入先', CAST('仕入先' AS \"取引先区分\"), 't', 't')", コード);
        return コード;
    }

    private 商品コード 食肉を登録する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("候補検索テスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード();
    }
}
