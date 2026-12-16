package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.customer.application.ギフト送付先の管理;
import com.example.salesmanagement.customer.application.ギフト送付先の照会;
import com.example.salesmanagement.customer.application.案内可否の変更;
import com.example.salesmanagement.customer.application.顧客の検索;
import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.顧客の検索語;
import com.example.salesmanagement.customer.domain.ギフト送付先;
import com.example.salesmanagement.customer.domain.住所;
import com.example.salesmanagement.customer.domain.宛名;
import com.example.salesmanagement.customer.domain.案内可否;
import com.example.salesmanagement.customer.domain.顧客リポジトリ;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.重複の候補がある;
import com.example.salesmanagement.customer.domain.顧客;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.testsupport.同時に実行する;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ PostgreSQL で、アプリケーション用の利用者が顧客を登録でき、識別キーの制約を DB も守る。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("staff")
class PostgresCustomerTest {

    @Autowired
    private 顧客の登録 登録;

    @Autowired
    private 顧客の検索 検索;

    @Autowired
    private 案内可否の変更 案内の変更;

    @Autowired
    private ギフト送付先の管理 送付先の管理;

    @Autowired
    private ギフト送付先の照会 送付先の照会;

    @Autowired
    private 顧客リポジトリ 顧客一覧;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("customer");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 登録して重複の候補を示し監査に残せる() {
        String 電話 = "090" + String.format("%08d", Math.abs(UUID.randomUUID().getLeastSignificantBits()) % 100_000_000L);

        顧客 登録した = 登録.登録する(new 顧客名("本番と同じ DB の顧客"), new 顧客識別(new 電話番号(電話), null));

        assertThat(登録した.顧客番号().値()).matches("CST\\d{6}");
        顧客名 名前 = new 顧客名("同じ電話番号");
        顧客識別 識別 = new 顧客識別(new 電話番号(電話), null);

        assertThatThrownBy(() -> 登録.登録する(名前, 識別)).isInstanceOf(重複の候補がある.class);
        assertThat(jdbc.queryForObject(
                        "SELECT count(*) FROM \"監査ログデータ\" WHERE \"レコードID\" = ? AND \"テーブル名\" = '顧客マスタ'",
                        Integer.class, 登録した.顧客番号().値()))
                .isEqualTo(1);
    }

    @Test
    void 案内可否を可に変えて読み直せ初期値は不可() {
        String 電話 = "090" + String.format("%08d", Math.abs(UUID.randomUUID().getLeastSignificantBits()) % 100_000_000L);
        顧客 登録した = 登録.登録する(new 顧客名("案内の確認"), new 顧客識別(new 電話番号(電話), null));
        assertThat(顧客一覧.顧客番号で探す(登録した.顧客番号()).orElseThrow().案内()).isEqualTo(案内可否.不可);

        案内の変更.変える(登録した.顧客番号(), 案内可否.可);

        assertThat(顧客一覧.顧客番号で探す(登録した.顧客番号()).orElseThrow().案内()).isEqualTo(案内可否.可);
    }

    @Test
    void ギフト送付先に番号が付き10件を超えると断り無効にした分は数えない() {
        String 電話 = "090" + String.format("%08d", Math.abs(UUID.randomUUID().getLeastSignificantBits()) % 100_000_000L);
        顧客 顧客 = 登録.登録する(new 顧客名("送付先の確認"), new 顧客識別(new 電話番号(電話), null));
        for (int i = 1; i <= 10; i++) {
            送付先の管理.足す(顧客.顧客番号(), 送付先(i));
        }
        assertThat(送付先の照会.開く(顧客.顧客番号()).有効なもの().全部())
                .extracting(ギフト送付先::番号).containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        ギフト送付先 十一件目 = 送付先(11);
        assertThatThrownBy(() -> 送付先の管理.足す(顧客.顧客番号(), 十一件目)).hasMessageContaining("10 件まで");

        送付先の管理.無効にする(顧客.顧客番号(), 3);
        送付先の管理.足す(顧客.顧客番号(), 十一件目);

        assertThat(送付先の照会.開く(顧客.顧客番号()).有効な件数()).isEqualTo(10);
        assertThat(送付先の照会.開く(顧客.顧客番号()).全部()).hasSize(11);
    }

    @Test
    void 有効9件の顧客に同時に足しても10件を超えない() throws InterruptedException {
        // 数えてから足すまでの間に、別の端末が足しても超えない（T36：回数を決めて競わせる）
        for (int 回 = 0; 回 < 5; 回++) {
            String 電話 = "090" + String.format("%08d",
                    Math.abs(UUID.randomUUID().getLeastSignificantBits()) % 100_000_000L);
            顧客 顧客 = 登録.登録する(new 顧客名("送付先の競合"), new 顧客識別(new 電話番号(電話), null));
            for (int i = 1; i <= 9; i++) {
                送付先の管理.足す(顧客.顧客番号(), 送付先(i));
            }

            long 成功 = 同時に実行する.成功した数(4, () -> 送付先の管理.足す(顧客.顧客番号(), 送付先(10)));

            assertThat(成功).isEqualTo(1);
            assertThat(送付先の照会.開く(顧客.顧客番号()).有効な件数()).isEqualTo(10);
        }
    }

    private static ギフト送付先 送付先(int 連番) {
        return new ギフト送付先(0, new 宛名("宛名" + 連番), new 住所("住所" + 連番), new 電話番号("0312345678"), true);
    }

    @Test
    void 顧客が多くても下4桁の検索は2秒以内に候補を出す() {
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\")"
                + " SELECT 'CTB' || LPAD(CAST(g AS VARCHAR), 6, '0'), '大量', CAST('顧客' AS \"取引先区分\"), 't', 't'"
                + " FROM generate_series(1, 20000) g");
        jdbc.update("INSERT INTO \"顧客マスタ\" (\"取引先コード\", \"顧客枝番\", \"顧客区分\", \"顧客名\", \"電話番号\","
                + " \"作成者\", \"更新者\") SELECT 'CTB' || LPAD(CAST(g AS VARCHAR), 6, '0'), '00',"
                + " CAST('最終消費者' AS \"顧客区分\"), '大量 ' || g, '090-' || LPAD(CAST(g AS VARCHAR), 4, '0') || '-1234',"
                + " 't', 't' FROM generate_series(1, 20000) g");
        long 開始 = System.nanoTime();

        int 件数 = 検索.探す(new 顧客の検索語("1234")).候補().size();

        assertThat(件数).isEqualTo(20);
        assertThat(java.time.Duration.ofNanos(System.nanoTime() - 開始)).isLessThan(java.time.Duration.ofSeconds(2));
    }

    @Test
    void 識別キーのない最終消費者と重複した会員番号はDBの制約も断る() {
        String 番号 = "CTP" + UUID.randomUUID().toString().substring(0, 6);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\")"
                + " VALUES (?, 'DB の確認', CAST('顧客' AS \"取引先区分\"), 't', 't')", 番号);

        assertThatThrownBy(() -> jdbc.update("INSERT INTO \"顧客マスタ\" (\"取引先コード\", \"顧客枝番\", \"顧客区分\","
                + " \"顧客名\", \"作成者\", \"更新者\") VALUES (?, '00', CAST('最終消費者' AS \"顧客区分\"), 'x', 't', 't')", 番号))
                .isInstanceOf(DataIntegrityViolationException.class);

        String 会員 = "M-" + UUID.randomUUID().toString().substring(0, 8);
        登録.登録する(new 顧客名("会員 一"), new 顧客識別(null, new 会員番号(会員)));
        assertThatThrownBy(() -> jdbc.update("INSERT INTO \"顧客マスタ\" (\"取引先コード\", \"顧客枝番\", \"顧客区分\","
                + " \"顧客名\", \"会員番号\", \"作成者\", \"更新者\") VALUES (?, '00', CAST('最終消費者' AS \"顧客区分\"), 'x', ?,"
                + " 't', 't')", 番号, 会員))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
