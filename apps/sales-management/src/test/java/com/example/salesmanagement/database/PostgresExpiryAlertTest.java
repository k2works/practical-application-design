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
import com.example.salesmanagement.stock.application.期限の確認;
import com.example.salesmanagement.stock.application.期限の閾値の変更;
import com.example.salesmanagement.stock.domain.期限通知リポジトリ;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ PostgreSQL で、通知の既読が利用者ごとに 1 回だけ追記され、閾値の変更が効くことを確かめる（US-35。Bolt 98-2）。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresExpiryAlertTest {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);

    @Autowired
    private 期限の確認 確認;

    @Autowired
    private 期限の閾値の変更 閾値の変更;

    @Autowired
    private 期限通知リポジトリ 通知履歴;

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("expiryalert");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void US35_既読は_通知と利用者の組で1回だけ_ほかの利用者の未読は変わらない() {
        long 通知ID = 通知を作る("LOT-A1");
        long 未読の前 = 通知履歴.未読の件数("goro");

        boolean 一回目 = 通知履歴.既読にする(通知ID, "senmu");
        boolean 二回目 = 通知履歴.既読にする(通知ID, "senmu");

        assertThat(一回目).isTrue();
        assertThat(二回目).as("同じ利用者の 2 回目は、追記しない").isFalse();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM \"期限通知の既読データ\" WHERE \"期限通知ID\" = ?",
                Integer.class, 通知ID)).isEqualTo(1);
        assertThat(通知履歴.未読の件数("goro")).as("別の利用者の未読は減らない").isEqualTo(未読の前);
    }

    @Test
    void 存在しない通知は既読にできない() {
        assertThat(通知履歴.既読にする(Integer.MAX_VALUE, "senmu")).isFalse();
    }

    @Test
    void US35_閾値を変えると_状態の判定に効き_元に戻せる() {
        商品コード 商品 = 商品(温度帯.冷蔵);
        入荷する(商品, "LOT-T1", 4);

        assertThat(確認.今日の状態を調べて通知する()).as("閾値 2 日では、4 日先は期限内").isZero();
        閾値の変更.変更する("冷蔵", "4");

        assertThat(確認.今日の状態を調べて通知する()).as("閾値 4 日では、4 日先は期限間近").isEqualTo(1);
    }

    @AfterEach
    void 閾値を初期値に戻す() {
        閾値の変更.変更する("冷蔵", "2");
        assertThat(閾値の変更.現在の設定().日数(温度帯.冷蔵)).isEqualTo(2);
    }

    private long 通知を作る(String ロット) {
        入荷する(商品(温度帯.冷蔵), ロット, 1);
        確認.今日の状態を調べて通知する();
        return Objects.requireNonNull(jdbc.queryForObject(
                "SELECT n.\"ID\" FROM \"期限通知データ\" n JOIN \"在庫ロット\" l ON l.\"ID\" = n.\"在庫ロットID\" WHERE l.\"ロット番号\" = ?",
                Long.class, ロット));
    }

    private void 入荷する(商品コード 商品, String ロット, int 期限までの日数) {
        String 仕入先 = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '期限通知の既読テストの仕入先', CAST('仕入先' AS \"取引先区分\"), 't', 't')", 仕入先);
        入荷記録.記録する(new 入荷の入力(
                仕入先, 商品, 今日, 5, 5, 今日.plusDays(期限までの日数), null, ロット, "FACTORY-COLD"));
    }

    private 商品コード 商品(温度帯 温度) {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("期限通知の既読テスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.個数売り, 温度),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード();
    }
}
