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
import com.example.salesmanagement.stock.application.引当の依頼;
import com.example.salesmanagement.stock.application.引当の記録;
import com.example.salesmanagement.stock.application.期限の確認;
import com.example.salesmanagement.stock.domain.呼び出し元;
import com.example.salesmanagement.stock.domain.期限の閾値の設定;
import com.example.salesmanagement.stock.domain.期限通知リポジトリ;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ PostgreSQL で、期限の通知が、状態が変わったときだけ 1 回だけ追記されることを確かめる（US-35。Bolt 98-1）。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresExpiryNotificationTest {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);
    private static final String 期限間近 = "期限間近";
    private static final String 期限切れ = "期限切れ";
    private static JdbcTemplate owner;

    @Autowired
    private 期限の確認 確認;

    @Autowired
    private 期限通知リポジトリ 通知履歴;

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private 引当の記録 引当記録;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("expirynotice");
        owner = SalesDatabase.所有者のJdbc(url);
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void US35_9b_閾値の初期値は_冷蔵2_冷凍30_常温7() {
        期限の閾値の設定 設定 = 通知履歴.閾値を読む();

        assertThat(設定.日数(温度帯.冷蔵)).isEqualTo(2);
        assertThat(設定.日数(温度帯.冷凍)).isEqualTo(30);
        assertThat(設定.日数(温度帯.常温)).isEqualTo(7);
    }

    @Test
    void US35_9a_9c_閾値以下のロットだけを_状態つきで通知する() {
        商品コード 冷蔵 = 商品(温度帯.冷蔵);
        商品コード 冷凍 = 商品(温度帯.冷凍);
        入荷する(冷蔵, "LOT-N1", 5, 2);
        入荷する(冷蔵, "LOT-N2", 5, 3);
        入荷する(冷凍, "LOT-N3", 5, 30);
        入荷する(冷凍, "LOT-N4", 5, 31);

        確認.今日の状態を調べて通知する();

        assertThat(通知(冷蔵, "LOT-N1")).containsExactly(期限間近);
        assertThat(通知(冷蔵, "LOT-N2")).as("冷蔵の 3 日前は、まだ期限内").isEmpty();
        assertThat(通知(冷凍, "LOT-N3")).containsExactly(期限間近);
        assertThat(通知(冷凍, "LOT-N4")).isEmpty();
    }

    @Test
    void US35_9d_ジョブを2回流しても_通知は増えない() {
        商品コード 商品 = 商品(温度帯.冷蔵);
        入荷する(商品, "LOT-R1", 5, 1);

        確認.今日の状態を調べて通知する();
        int 二回目 = 確認.今日の状態を調べて通知する();

        assertThat(二回目).as("2 回目は、新しく通知するものが無い").isZero();
        assertThat(通知(商品, "LOT-R1")).hasSize(1);
    }

    @Test
    void US35_9c_状態が変われば_もう一度通知する() {
        商品コード 商品 = 商品(温度帯.冷蔵);
        入荷する(商品, "LOT-S1", 5, 1);
        確認.今日の状態を調べて通知する();

        owner.update("UPDATE \"在庫ロット\" SET \"期限\" = ? WHERE \"商品コード\" = ? AND \"ロット番号\" = 'LOT-S1'",
                今日.minusDays(1), 商品.値());
        確認.今日の状態を調べて通知する();

        assertThat(通知(商品, "LOT-S1")).containsExactlyInAnyOrder(期限間近, 期限切れ);
    }

    @Test
    void 残数が0のロットは_通知しない() {
        商品コード 商品 = 商品(温度帯.冷蔵);
        入荷する(商品, "LOT-Z1", 5, 1);
        引当記録.引当を求める(new 引当の依頼(商品, 5, new 呼び出し元("出庫指示", "SHIP-Z1")));

        確認.今日の状態を調べて通知する();

        assertThat(通知(商品, "LOT-Z1")).isEmpty();
    }

    @Test
    void US35_9d_同時に流しても_同じ通知は1件だけ() throws Exception {
        商品コード 商品 = 商品(温度帯.冷蔵);
        入荷する(商品, "LOT-P1", 5, 1);
        SecurityContext 認証 = SecurityContextHolder.getContext();

        List<CompletableFuture<Integer>> 流す = new ArrayList<>();
        for (int 回 = 0; 回 < 6; 回++) {
            流す.add(CompletableFuture.supplyAsync(() -> {
                SecurityContextHolder.setContext(認証);
                return 確認.今日の状態を調べて通知する();
            }));
        }
        for (CompletableFuture<Integer> 結果 : 流す) {
            結果.get(60, TimeUnit.SECONDS);
        }

        assertThat(通知(商品, "LOT-P1")).as("6 つが同時に流れても、通知は 1 件").hasSize(1);
    }

    private List<String> 通知(商品コード 商品, String ロット) {
        return jdbc.queryForList("SELECT n.\"状態\" FROM \"期限通知データ\" n JOIN \"在庫ロット\" l ON l.\"ID\" = n.\"在庫ロットID\" "
                + "WHERE l.\"商品コード\" = ? AND l.\"ロット番号\" = ?", String.class, 商品.値(), ロット);
    }

    private void 入荷する(商品コード 商品, String ロット, int 数量, int 期限までの日数) {
        String 仕入先 = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '期限通知テストの仕入先', CAST('仕入先' AS \"取引先区分\"), 't', 't')", 仕入先);
        入荷記録.記録する(new 入荷の入力(
                仕入先, 商品, 今日, 数量, 数量, 今日.plusDays(期限までの日数), null, ロット, "FACTORY-COLD"));
    }

    private 商品コード 商品(温度帯 温度) {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("期限通知テスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.個数売り, 温度),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード();
    }
}
